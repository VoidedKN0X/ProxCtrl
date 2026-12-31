package com.vknxworks.proxctrl.data.settings

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vknxworks.proxctrl.R
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

/** App-wide preferences (not per server). Server settings and secrets live elsewhere, encrypted. */
private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "proxctrl")

enum class ThemeChoice(@StringRes val label: Int) {
    SYSTEM(R.string.theme_system),
    DARK(R.string.theme_dark),
    LIGHT(R.string.theme_light),
    BLACK(R.string.theme_black),
}

enum class GuestSort(@StringRes val label: Int) {
    ID(R.string.sort_id),
    NAME(R.string.sort_name),
    CPU(R.string.sort_cpu),
    MEMORY(R.string.sort_memory),
    DISK(R.string.sort_disk),
    UPTIME(R.string.sort_uptime),
}

/** When the app lock asks again after you leave the app. */
enum class LockTimeout(@StringRes val label: Int, val millis: Long) {
    IMMEDIATELY(R.string.lock_again_immediately, 0L),
    MINUTE_1(R.string.lock_again_1_min, 60_000L),
    MINUTES_5(R.string.lock_again_5_min, 5 * 60_000L),
    MINUTES_15(R.string.lock_again_15_min, 15 * 60_000L),
    HOUR_1(R.string.lock_again_1_hour, 60 * 60_000L),
    RESTART(R.string.lock_again_restart, -1L),
}

data class AppSettings(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val dynamicColor: Boolean = false,
    val guestSort: GuestSort = GuestSort.ID,
    val guestSortDescending: Boolean = false,
    /** One line per guest instead of the detailed rows. */
    val guestCompact: Boolean = false,
    /** Disk use (percent) from which a guest or storage is flagged. */
    val diskWarnPercent: Int = 80,
    /** Node memory use (percent) from which it's flagged. */
    val memWarnPercent: Int = 85,
    /** A guest's newest backup older than this many days is flagged. */
    val backupMaxAgeDays: Int = 7,
    /** "Hide in screenshots": FLAG_SECURE on every window (also blanks the recent-apps preview). */
    val hideScreenshots: Boolean = false,
    /** "Hide in recent apps": the recent-apps view shows a blank card. Screenshots still work. */
    val hideRecents: Boolean = false,
    /** The old app lock (phone's screen lock). Only read to move people to the app PIN. */
    val lockOnOpen: Boolean = false,
    /** App lock: ask for the fingerprint or PIN before anything that changes something on a server. */
    val lockChanges: Boolean = false,
    /** How long the app may be in the background before the app lock asks again. */
    val lockTimeout: LockTimeout = LockTimeout.IMMEDIATELY,
)

class SettingsRepository(private val context: Context, scope: CoroutineScope) {
    private object K {
        val theme = stringPreferencesKey("theme")
        val dynamic = booleanPreferencesKey("dynamic_color")
        val guestSort = stringPreferencesKey("guest_sort")
        val guestDesc = booleanPreferencesKey("guest_sort_desc")
        val guestCompact = booleanPreferencesKey("guest_compact")
        val diskWarn = intPreferencesKey("disk_warn_percent")
        val memWarn = intPreferencesKey("mem_warn_percent")
        val backupAge = intPreferencesKey("backup_max_age_days")
        val hideScreenshots = booleanPreferencesKey("hide_screenshots")
        val hideRecents = booleanPreferencesKey("hide_recents")
        /**
         * The old combined switch, on by default and written with every settings change, so a stored
         * "on" can't tell a choice from the default: it isn't carried over (both new switches start off).
         */
        val legacyHideContent = booleanPreferencesKey("hide_content")
        val lockOnOpen = booleanPreferencesKey("lock_on_open")
        val lockChanges = booleanPreferencesKey("lock_changes")
        val lockTimeout = stringPreferencesKey("lock_timeout")
    }

    /**
     * The settings file, for the background checks' settings too. While it can't be read: hidden in screenshots and recent
     * apps, "Confirm changes" on, and no background checks or push.
     */
    val safe = SafePrefs(context.appDataStore, File(context.filesDir, "datastore/proxctrl.preferences_pb")) {
        it[K.hideScreenshots] = true
        it[K.hideRecents] = true
        it[K.lockChanges] = true
    }

    val settings: StateFlow<AppSettings> = safe.dataOrCautious
        .map { it.toSettings() }
        .stateIn(scope, SharingStarted.Eagerly, safe.cautious.toSettings())

    /**
     * True once [settings] holds the saved settings (or it's known that they can't be read) rather than a placeholder. Until then the
     * windows stay hidden from screenshots and Recents, so "Hide in…" can't lapse for a moment at start-up.
     */
    val loaded: StateFlow<Boolean> = safe.dataOrCautious
        .map { true }
        .stateIn(scope, SharingStarted.Eagerly, false)

    /** The settings as they're read and changed, and whether they are the saved ones: not while those can't be read. */
    val stored: Flow<Pair<AppSettings, Boolean>> = safe.dataOrCautious.map { it.toSettings() to (it !== safe.cautious) }

    /** The saved settings, or null while they can't be read. */
    suspend fun saved(): AppSettings? = stored.first().let { (s, real) -> s.takeIf { real } }

    private fun Preferences.toSettings() = AppSettings(
        theme = enumOr(this[K.theme], ThemeChoice.SYSTEM),
        dynamicColor = this[K.dynamic] ?: false,
        guestSort = enumOr(this[K.guestSort], GuestSort.ID),
        guestSortDescending = this[K.guestDesc] ?: false,
        guestCompact = this[K.guestCompact] ?: false,
        diskWarnPercent = (this[K.diskWarn] ?: 80).coerceIn(50, 99),
        memWarnPercent = (this[K.memWarn] ?: 85).coerceIn(50, 99),
        backupMaxAgeDays = (this[K.backupAge] ?: 7).coerceIn(1, 90),
        hideScreenshots = this[K.hideScreenshots] ?: false,
        hideRecents = this[K.hideRecents] ?: false,
        lockOnOpen = this[K.lockOnOpen] ?: false,
        lockChanges = this[K.lockChanges] ?: false,
        lockTimeout = enumOr(this[K.lockTimeout], LockTimeout.IMMEDIATELY),
    )

    private val _notSaved = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** A change that couldn't be saved although the settings can be read: the app says so ([com.vknxworks.proxctrl.ui.components.NotSavedNotice]). */
    val notSaved: SharedFlow<Unit> = _notSaved

    init {
        // Versions before 1.0.2 stored the choice for the old opt-in stats under keys starting with
        // "usage_". Nothing uses them any more, so they're deleted from the phone.
        scope.launch {
            // Only when they can be read: this isn't a change you asked for, so it isn't one to complain about.
            safe.data.first().asMap().keys.filter { it.name.startsWith("usage_") }.takeIf { it.isNotEmpty() }?.let { old ->
                runCatching { safe.edit { p -> old.forEach { p.remove(it) } } }
            }
        }
    }

    /** Throws an IOException, with nothing changed, when that isn't possible. [quiet]: whoever asks says so itself. */
    suspend fun update(quiet: Boolean = false, transform: (AppSettings) -> AppSettings) {
        try {
            safe.edit { p ->
                val s = transform(p.toSettings())
                p[K.theme] = s.theme.name
                p[K.dynamic] = s.dynamicColor
                p[K.guestSort] = s.guestSort.name
                p[K.guestDesc] = s.guestSortDescending
                p[K.guestCompact] = s.guestCompact
                p[K.diskWarn] = s.diskWarnPercent
                p[K.memWarn] = s.memWarnPercent
                p[K.backupAge] = s.backupMaxAgeDays
                p[K.hideScreenshots] = s.hideScreenshots
                p[K.hideRecents] = s.hideRecents
                p.remove(K.legacyHideContent)
                p[K.lockOnOpen] = s.lockOnOpen
                p[K.lockChanges] = s.lockChanges
                p[K.lockTimeout] = s.lockTimeout.name
            }
        } catch (e: IOException) {
            if (!quiet && !safe.unreadable.value) _notSaved.tryEmit(Unit)
            throw e
        }
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: default
}
