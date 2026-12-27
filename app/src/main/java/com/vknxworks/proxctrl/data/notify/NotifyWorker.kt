package com.vknxworks.proxctrl.data.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vknxworks.proxctrl.container
import com.vknxworks.proxctrl.data.api.PveJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/** Saved [CheckState] per server, in no-backup storage, encrypted at rest ([com.vknxworks.proxctrl.data.crypto.SealedCache]). */
object CheckStore {
    private val _lastCheck = MutableStateFlow<Map<String, CheckState>>(emptyMap())

    /** The last check of each server, for the notification settings page. */
    val lastCheck: StateFlow<Map<String, CheckState>> = _lastCheck.asStateFlow()

    private fun file(context: Context, serverId: String) =
        File(File(context.noBackupFilesDir, "notify").apply { mkdirs() }, "$serverId.json")

    suspend fun read(context: Context, serverId: String): CheckState = withContext(Dispatchers.IO) {
        val s = runCatching {
            context.container.sealedCache.readText(file(context, serverId))?.let { PveJson.decodeFromString(CheckState.serializer(), it) }
        }.getOrNull() ?: CheckState()
        _lastCheck.value = _lastCheck.value + (serverId to s)
        s
    }

    suspend fun write(context: Context, serverId: String, state: CheckState) = withContext(Dispatchers.IO) {
        runCatching { context.container.sealedCache.writeText(file(context, serverId), PveJson.encodeToString(CheckState.serializer(), state)) }
        _lastCheck.value = _lastCheck.value + (serverId to state)
    }

    fun forget(context: Context, serverId: String) {
        runCatching { context.container.sealedCache.delete(file(context, serverId)) }
        _lastCheck.value = _lastCheck.value - serverId
    }
}

/**
 * Background check of every saved server. Runs every 15, 30 or 60 minutes while polling is on
 * (Android doesn't allow less than 15), only with a network connection, and once right away when
 * a push from Proxmox arrives or "Check now" is tapped.
 */
class NotifyWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Before you signed in there nothing can be reached, and that says nothing about the server.
        if (CheckNetwork.asksToSignIn(applicationContext)) return Result.success()
        val c = applicationContext.container
        // App lock on with background checks off: the logins stay sealed until ProxCtrl is unlocked.
        if (c.backgroundBlocked()) return Result.success()
        val notify = c.notifySettings.current()
        if (!notify.polling && !inputData.getBoolean(KEY_FORCE, false)) return Result.success()
        // The saved settings, not the flow: on a cold start in the background it may still hold the defaults.
        val app = c.settings.stored.first().first
        val servers = c.sessions.servers.value
        val checker = Checker(applicationContext)
        val config = CheckConfig(notify, app.diskWarnPercent, app.memWarnPercent, manyServers = servers.size > 1)
        for (server in servers) {
            val prev = CheckStore.read(applicationContext, server.id)
            val result = runCatching { checker.check(server, c.sessions.clientFor(server), config, prev) { c.refusedNotice.isRefused(server.id) } }.getOrNull()
            c.refusedNotice.tell(server.id) { Notifier.postRefused(applicationContext, server.id, server.name) }
            if (result == null) continue
            result.cancel.forEach { Notifier.cancel(applicationContext, it) }
            result.post.forEach { Notifier.post(applicationContext, it) }
            CheckStore.write(applicationContext, server.id, result.state)
        }
        return Result.success()
    }

    companion object {
        private const val PERIODIC = "proxctrl-check"
        private const val ONCE = "proxctrl-check-now"
        const val KEY_FORCE = "force"

        /** Starts, changes or stops the periodic check to match [settings]. */
        fun schedule(context: Context, settings: NotifySettings) {
            val wm = WorkManager.getInstance(context)
            if (!settings.polling) {
                wm.cancelUniqueWork(PERIODIC)
                return
            }
            val request = PeriodicWorkRequestBuilder<NotifyWorker>(settings.intervalMinutes.toLong(), TimeUnit.MINUTES)
                .setConstraints(CheckNetwork.constraints)
                .addTag(PERIODIC)
                .build()
            wm.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        /** One check now (from "Check now" or after a push), even when polling is off. */
        fun runNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<NotifyWorker>()
                .setConstraints(CheckNetwork.constraints)
                .setInputData(androidx.work.workDataOf(KEY_FORCE to true))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(ONCE, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
