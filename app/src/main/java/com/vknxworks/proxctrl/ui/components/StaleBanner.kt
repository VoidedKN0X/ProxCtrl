package com.vknxworks.proxctrl.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.proxctrl.R
import com.vknxworks.proxctrl.container
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.data.server.AuthMethod
import com.vknxworks.proxctrl.ui.nav.EditServerRoute
import com.vknxworks.proxctrl.ui.nav.LocalNavigator
import com.vknxworks.proxctrl.ui.theme.Gutter

/**
 * The "stale" marker: the last refresh failed, so what's on screen is the last known state from
 * [updatedAt]. Says why and offers a retry.
 */
@Composable
fun StaleBanner(updatedAt: Long, error: Throwable, host: String, auth: AuthMethod?, onRetry: () -> Unit) {
    val context = LocalContext.current
    val sessions = context.container.sessions
    val nav = LocalNavigator.current
    // A login the server refused: Retry sends the same one, so the way to enter another one is here too.
    val signInAgain = if (error is PveError.Unauthorized || error is PveError.NeedsSignIn || (error is PveError.LoginLost && !error.busy)) {
        sessions.active.collectAsStateWithLifecycle().value?.server?.id
    } else {
        null
    }
    val reason = errorMessage(context, error, host, auth)
    val text = if (updatedAt > 0) {
        stringResource(R.string.stale_banner, relativeTimeInline(updatedAt), reason)
    } else {
        reason
    }
    Surface(
        shape = MaterialTheme.shapes.large,
        border = androidx.compose.foundation.BorderStroke(1.dp, com.vknxworks.proxctrl.ui.theme.CtrlColors.Outline),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 2.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.History, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
                Spacer(Modifier.width(12.dp))
                Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.weight(1f).padding(end = 8.dp))
            }
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                if (signInAgain != null) {
                    TextButton(onClick = { nav.navigate(EditServerRoute(signInAgain)) }) { Text(stringResource(R.string.sign_in_again)) }
                }
                TextButton(onClick = { sessions.tryAgain(); onRetry() }) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}
