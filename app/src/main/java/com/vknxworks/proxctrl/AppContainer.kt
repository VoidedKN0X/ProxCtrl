package com.vknxworks.proxctrl

import android.content.Context
import com.vknxworks.proxctrl.data.api.SignIns
import com.vknxworks.proxctrl.data.crypto.DataKeyStore
import com.vknxworks.proxctrl.data.crypto.KeystoreWrapper
import com.vknxworks.proxctrl.data.crypto.SealedCache
import com.vknxworks.proxctrl.data.guests.GuestRepository
import com.vknxworks.proxctrl.data.lock.AppLock
import com.vknxworks.proxctrl.data.lock.LockPrefs
import com.vknxworks.proxctrl.data.lock.LockReset
import com.vknxworks.proxctrl.data.lock.LockVault
import com.vknxworks.proxctrl.data.lock.SealNow
import com.vknxworks.proxctrl.data.notify.CheckStore
import com.vknxworks.proxctrl.data.notify.Notifier
import com.vknxworks.proxctrl.data.notify.NotifySettingsRepository
import com.vknxworks.proxctrl.data.notify.RefusedNotice
import com.vknxworks.proxctrl.data.overview.OverviewRepository
import com.vknxworks.proxctrl.data.server.CleartextPolicy
import com.vknxworks.proxctrl.data.server.ServerStore
import com.vknxworks.proxctrl.data.server.Sessions
import com.vknxworks.proxctrl.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Manual dependency container; one per process. */
class AppContainer(val context: Context) {
    /**
     * Work that outlives a screen (saving settings, refreshes, push). A failure in one of these
     * (a server that went away, storage that can't be read right now) must never take the app down, also
     * not while it's closing: the next refresh tries again.
     */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })

    val settings = SettingsRepository(context, appScope)

    /**
     * Shared HTTP client. Each server gets a copy with its own certificate pin (see httpFor), so a
     * pinned certificate is only ever accepted for the server it belongs to. Redirects are not
     * followed: the Proxmox API never redirects, and following one could send the token or ticket
     * to another host. Plain HTTP only goes to server addresses the user accepted it for
     * ([CleartextPolicy]), checked on every request, console and upload.
     */
    val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        // Both: WebSocket upgrades (consoles) skip network interceptors, and network interceptors see every hop.
        .addInterceptor(CleartextPolicy.interceptor)
        .addNetworkInterceptor(CleartextPolicy.interceptor)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "ProxCtrl/${BuildConfig.VERSION_NAME} (Android)")
                    .build(),
            )
        }
        .build()

    /** The app lock's PIN, fingerprint key and the key that seals server logins while locked. */
    val vault = LockVault(context, "proxctrl")
    val lockPrefs = LockPrefs(context)

    /** Server logins are sealed with the app PIN: the lock is on and background checks are off. */
    fun sealing(): Boolean = vault.enabled && !lockPrefs.backgroundChecks

    /** Background work (notifications) can't read the logins right now. */
    fun backgroundBlocked(): Boolean = sealing() && !vault.isOpen

    /** The same for whoever writes a login, also while the lock is being turned off. */
    private val sealNow = SealNow(::sealing)
    val serverStore = ServerStore(context, vault) { sealNow() }
    /** Which saved sign-ins were refused: those aren't sent again by themselves. */
    private val refusals by lazy { context.getSharedPreferences(SignIns.PREFS, Context.MODE_PRIVATE) }
    val refusedNotice = RefusedNotice(
        refused = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        told = { refusals.getStringSet(RefusedNotice.KEY, null).orEmpty() },
        keep = { refusals.edit().putStringSet(RefusedNotice.KEY, it).apply() },
        cancel = { Notifier.cancel(context, RefusedNotice.key(it)) },
    )
    private val signIns = SignIns(
        load = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        save = {
            refusals.edit().putStringSet(SignIns.KEY, it).apply()
            refusedNotice.changed(it)
        },
    )
    val sessions = Sessions(serverStore, http, appScope, signIns, initiallyLocked = sealing())

    /** Removes a server and everything ProxCtrl keeps about it on the phone. What to say about it, with the server's name, or null. */
    suspend fun removeServer(id: String): Int? = withContext(Dispatchers.IO) {
        val all = runCatching { sessions.remove(id) }.getOrNull() ?: return@withContext R.string.remove_not_saved
        guests.forget(id)
        overview.forget(id)
        CheckStore.forget(context, id)
        Notifier.cancelServer(context, id)
        if (all) null else R.string.remove_aside_left
    }

    /** Turns the app lock on with [pin]. [backgroundChecks]: keep notifications working while locked. */
    suspend fun enableLock(pin: String, backgroundChecks: Boolean) {
        // Unlocked first, so the lock screen doesn't flash up while the PIN is being saved.
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) {
            lockPrefs.backgroundChecks = backgroundChecks
            vault.setUp(pin)
            // The PIN counts from here on; what fails now is done at the next unlock.
            runCatching { serverStore.resealAll() }
        }
        // The old lock (phone's screen lock) is replaced by the PIN; "Confirm changes" stays as it was.
        // Only the old lock's switch, which no longer counts once there is a PIN: the PIN is on, whether this is saved or not.
        runCatching { settings.update(quiet = true) { it.copy(lockOnOpen = false) } }
    }

    /** Turns the app lock off (after the PIN was confirmed): logins go back to Keystore-only encryption. */
    suspend fun disableLock() {
        // Without its settings nothing changes: "Confirm changes" would stay on in them, and look like the old lock.
        val was = settings.saved() ?: throw IOException("the settings can't be read")
        withContext(Dispatchers.Default) {
            sealNow.turnOff(
                vault,
                sealAgain = {
                    // Still on: sealed again at once, and "Confirm changes" as it was. What can't be saved now either is sealed at the next unlock.
                    withContext(NonCancellable) {
                        runCatching { serverStore.resealAll() }
                        runCatching { settings.update(quiet = true) { it.copy(lockOnOpen = was.lockOnOpen, lockChanges = was.lockChanges) } }
                    }
                },
            ) {
                serverStore.resealAll()
                settings.update(quiet = true) { it.copy(lockOnOpen = false, lockChanges = false) }
            }
        }
        lockPrefs.backgroundChecks = false
        sessions.setLocked(false)
    }

    /**
     * Switches "Background checks while locked" (only while unlocked, so every login can be re-encrypted). False when the
     * logins couldn't be written the other way just now; nothing changed then.
     */
    suspend fun setBackgroundChecks(on: Boolean): Boolean = withContext(Dispatchers.Default) {
        val was = lockPrefs.backgroundChecks
        // First, so that a login renewed meanwhile is already written the new way.
        lockPrefs.backgroundChecks = on
        runCatching { serverStore.resealAll() }.onFailure { lockPrefs.backgroundChecks = was }.isSuccess
    }

    /**
     * The PIN chosen after resetting a lock whose key was lost. It takes the place of the old one in one step. Servers and
     * settings stay; logins sealed with the lost lock can't be opened any more, and ProxCtrl asks for them again.
     */
    suspend fun resetLostLock(pin: String) {
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
        if (vault.isOpen) onUnlocked() else AppLock.lock()
    }

    /**
     * "Forgot PIN?": the PIN can't be recovered, and skipping it would make the lock pointless, so everything the app
     * keeps in its own storage is erased with it (Android does that in one go and closes the app). Nothing outside
     * that storage is touched.
     * It is written down before anything goes and finished at the next start when it is cut off ([LockReset]).
     */
    fun resetLock() {
        appScope.launch { runReset() }
    }

    /** At the start, before anything is shown: finishes a reset that was cut off. */
    fun finishReset() {
        if (vault.unfinishedReset != null) appScope.launch { runReset() }
    }

    private suspend fun runReset() {
        // The push address stops working before it's forgotten here.
        // Can't be written down (a full phone): nothing is touched, and the lock stays on.
        if (runCatching { vault.startReset(LockReset.ERASE) }.isFailure) return LockReset.tellFailed(context)
        runCatching { com.vknxworks.proxctrl.data.notify.Push.unregister(context) }
        val ok = LockReset.run(vault, LockReset.ERASE, eraseAll = { LockReset.eraseApp(context) }) { error("ProxCtrl erases everything") }
        if (!ok) LockReset.tellFailed(context)
    }

    /** Locked: wipe the key from memory and drop the clients that hold the logins. */
    fun onLocked() {
        vault.close()
        if (sealing()) sessions.setLocked(true)
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
        sessions.setLocked(false)
        // Seal any login left unsealed (ProxCtrl stopped between setting up the lock and sealing them).
        if (vault.enabled) appScope.launch(Dispatchers.Default) { runCatching { serverStore.resealAll() } }
    }

    /**
     * Encryption at rest for the offline copies (guest list, Overview) and the background checks' notes.
     * Its own data key in `data.key`, wrapped by its own Keystore key: nothing to do with the app lock or
     * with the key of the saved logins. Nothing is read here; the Keystore is first asked on a background
     * thread, when a file is read or saved.
     */
    val sealedCache = SealedCache { DataKeyStore(context.filesDir, KeystoreWrapper(DATA_KEY_ALIAS)) }

    /** Seals the copies and notes saved before encryption (and those of servers that aren't open). Slow: off the main thread. */
    fun sealStoredFiles() {
        sealedCache.sealAll(listOf(File(context.noBackupFilesDir, "cache"), File(context.noBackupFilesDir, "notify")))
    }

    val guests = GuestRepository(context, sessions, appScope, sealedCache)
    val overview = OverviewRepository(context, sessions, guests, appScope, sealedCache)
    val notifySettings = NotifySettingsRepository(settings.safe, appScope)

    init {
        // Without the lock's seal nothing else moves the logins to a new Keystore key, while the old one still works.
        if (!sealing()) appScope.launch(Dispatchers.IO) { runCatching { serverStore.resealAll() } }
    }

    private companion object {
        const val DATA_KEY_ALIAS = "proxctrl_data_at_rest"
    }
}

val Context.container: AppContainer
    get() = (applicationContext as ProxCtrlApp).container
