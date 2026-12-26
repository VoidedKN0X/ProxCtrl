package com.vknxworks.proxctrl

import android.app.Application
import com.vknxworks.proxctrl.data.notify.Notifier
import com.vknxworks.proxctrl.data.notify.NotifyWorker
import com.vknxworks.proxctrl.data.notify.Push
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class ProxCtrlApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.finishReset()
        Notifier.createChannels(this)
        val c = container
        // The home-screen widgets and Quick Settings tiles were removed: stop their background refresh
        // and delete what they kept on the phone (last node state, pinned guests, the tile's guest).
        c.appScope.launch {
            runCatching {
                val wm = androidx.work.WorkManager.getInstance(this@ProxCtrlApp)
                wm.cancelUniqueWork("proxctrl-widgets")
                wm.cancelUniqueWork("proxctrl-widgets-now")
            }
            runCatching { java.io.File(noBackupFilesDir, "widgets").deleteRecursively() }
            runCatching { deleteSharedPreferences("guest_tile") }
            runCatching { deleteSharedPreferences("widget_internal") }
        }
        // Encryption at rest: seal the offline copies and check notes that were saved before it existed.
        c.appScope.launch(Dispatchers.IO) { runCatching { c.sealStoredFiles() } }
        c.appScope.launch {
            // Keep the background check and the registration with ntfy in line with the settings.
            // While those can't be read this waits: the planned check stays, and does nothing meanwhile.
            var first = true
            c.notifySettings.saved.distinctUntilChanged().collect { s ->
                NotifyWorker.schedule(this@ProxCtrlApp, s)
                if (first) {
                    first = false
                    // Push used another push app before, and ntfy isn't installed: off until it is.
                    if (!Push.start(this@ProxCtrlApp, s.push)) runCatching { c.notifySettings.update { it.copy(push = false) } }
                } else if (!s.push && Push.status.value !is com.vknxworks.proxctrl.data.notify.PushStatus.Off) Push.unregister(this@ProxCtrlApp)
            }
        }
    }
}
