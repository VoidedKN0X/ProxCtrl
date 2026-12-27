package com.vknxworks.proxctrl

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.fragment.app.FragmentActivity
import com.vknxworks.proxctrl.data.lock.AppLock
import com.vknxworks.proxctrl.ui.lock.LockOverlays
import com.vknxworks.proxctrl.ui.lock.LockScreen
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.proxctrl.data.DeepLinks
import com.vknxworks.proxctrl.ui.components.ScreenPrivacy
import com.vknxworks.proxctrl.ui.nav.AppRoot
import com.vknxworks.proxctrl.ui.theme.ProxCtrlTheme
import com.vknxworks.proxctrl.ui.theme.SignalSystemBars
import com.vknxworks.proxctrl.ui.theme.isSystemDark
import com.vknxworks.proxctrl.ui.theme.signalBarStyle
import com.vknxworks.proxctrl.ui.components.WindowPrivacy
import com.vknxworks.proxctrl.ui.components.LocalAppCovered

/**
 * Whether this process has shown the app before. Opened from the recent apps after Android ended it, the app comes back
 * with its saved state: that is opening it too, turning the phone isn't.
 */
private var openedBefore = false

/** A FragmentActivity (not just a ComponentActivity) because the fingerprint prompt needs one. */
class MainActivity : FragmentActivity() {
    private val handledIntents = HandledIntents()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        handledIntents.save(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Debug builds only (QA on a phone with a password manager): no autofill pop-ups over the test's fields.
        // Release builds keep the normal autofill behaviour.
        if (BuildConfig.DEBUG) window.decorView.importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        // Secure from the first frame (the lock is still being checked); lifted below once it's known.
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        isSystemDark().let { dark -> enableEdgeToEdge(statusBarStyle = signalBarStyle(dark), navigationBarStyle = signalBarStyle(dark)) }
        // A link like proxctrl://guest/103; not again when the activity is recreated (rotation).
        if (handledIntents.shouldTake(savedInstanceState, intent)) {
            handledIntents.taken(intent)
            handleLink(intent)
        }
        val c = container
        AppLock.attach(this, c)
        if (savedInstanceState == null || !openedBefore) c.sessions.newStart()
        openedBefore = true
        setContent {
            val settings by c.settings.settings.collectAsStateWithLifecycle()
            val lock by AppLock.state.collectAsStateWithLifecycle()
            // A lock or PIN screen covers the app (also "Confirm changes" and choosing a PIN).
            val covered = lock != AppLock.State.UNLOCKED || AppLock.legacy || AppLock.request != null || AppLock.confirm != null
            // "Hide in screenshots" and "Hide in recent apps" (both off by default). FLAG_SECURE is always on
            // for sign-in, consoles and the lock and PIN screens, and with the app lock on Recents always
            // shows a blank card (a preview there would show your servers without the PIN).
            // Until the saved settings are read, both stay on (the defaults would briefly lift them).
            val loaded by c.settings.loaded.collectAsStateWithLifecycle()
            val secure = !loaded || settings.hideScreenshots || covered || ScreenPrivacy.forced > 0
            WindowPrivacy(this, secure, hideRecents = !loaded || settings.hideRecents || c.vault.enabled || AppLock.legacy)
            // Bars in the background colour, icons light in dark mode and dark in light mode.
            SignalSystemBars(this)
            ProxCtrlTheme(settings.theme, settings.dynamicColor) {
                Box(Modifier.fillMaxSize()) {
                    // The app stays underneath the lock (so nothing you typed is lost), but hidden from
                    // TalkBack and other accessibility services, which could otherwise read or tap it.
                    val hidden = lock != AppLock.State.UNLOCKED
                    // Closing (Back on the first screen, or swiped away): no new windows from here on.
                    val closing = isFinishing || isDestroyed
                    // Dialogs, sheets and menus of the app wait while the lock or a PIN screen covers it,
                    // instead of staying on top of it (where they could still be tapped).
                    CompositionLocalProvider(LocalAppCovered provides (covered || closing)) {
                        // Nor can it be typed into: a hardware or Bluetooth keyboard (or the phone keyboard
                        // left open) must never reach a field or an open console behind the lock. Key
                        // presses are swallowed, nothing in it can take focus, and locking drops the focus
                        // and closes the keyboard. Unlocking gives everything back as it was.
                        val focusManager = LocalFocusManager.current
                        val keyboard = LocalSoftwareKeyboardController.current
                        LaunchedEffect(hidden) {
                            if (hidden) {
                                runCatching { focusManager.clearFocus(force = true) }
                                keyboard?.hide()
                            }
                        }
                        Box(
                            if (hidden) {
                                Modifier.fillMaxSize()
                                    .clearAndSetSemantics { }
                                    .focusProperties { canFocus = false }
                                    // Back still reaches the lock screen (it sends ProxCtrl to the background).
                                    .onPreviewKeyEvent { it.key != Key.Back }
                            } else {
                                Modifier.fillMaxSize()
                            },
                        ) { AppRoot() }
                        // Not while a PIN screen covers the app: this is a window of its own.
                        if (!covered && !closing) com.vknxworks.proxctrl.ui.components.SettingsNotice(c.settings.safe)
                        com.vknxworks.proxctrl.ui.components.NotSavedNotice(c.settings.notSaved)
                    }
                    CompositionLocalProvider(LocalAppCovered provides closing) {
                        if (lock == AppLock.State.UNLOCKED) {
                            // Choosing or changing the app PIN, and "Confirm changes".
                            LockOverlays(this@MainActivity)
                        } else {
                            // Covers everything until unlocked (and while the lock setting is read at start-up).
                            LockScreen(this@MainActivity)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handledIntents.taken(intent)
        setIntent(intent)
        handleLink(intent)
    }

    /**
     * MainActivity can be opened by any app: an intent with extras that can't be read (a broken or
     * unknown parcel) is ignored instead of crashing ProxCtrl.
     */
    private fun handleLink(intent: Intent?) {
        runCatching { DeepLinks.handle(intent?.data) }
    }
}
