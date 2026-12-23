package com.vknxworks.proxctrl.ui.access

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.proxctrl.R
import com.vknxworks.proxctrl.container
import com.vknxworks.proxctrl.data.access.AccessApi
import com.vknxworks.proxctrl.data.access.AccessRule
import com.vknxworks.proxctrl.data.access.AccessUser
import com.vknxworks.proxctrl.data.api.PveClient
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.ui.components.ConfirmDialog
import com.vknxworks.proxctrl.ui.components.ConnectionBanner
import com.vknxworks.proxctrl.ui.components.Group
import com.vknxworks.proxctrl.ui.components.GroupRow
import com.vknxworks.proxctrl.ui.components.GroupSwitch
import com.vknxworks.proxctrl.ui.components.ScreenTopBar
import com.vknxworks.proxctrl.ui.components.TaskCard
import com.vknxworks.proxctrl.ui.components.errorMessage
import com.vknxworks.proxctrl.ui.components.rememberTaskTracker
import com.vknxworks.proxctrl.ui.theme.Gutter
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private sealed interface Ask {
    data class Enable(val user: String, val on: Boolean) : Ask
    data class Remove(val user: String, val token: String) : Ask
}

/** The question stays on screen when the phone is turned. */
private val askSaver = androidx.compose.runtime.saveable.listSaver<Ask?, String>(
    save = { a ->
        when (a) {
            is Ask.Enable -> listOf(a.user, if (a.on) "on" else "off")
            is Ask.Remove -> listOf(a.user, "remove", a.token)
            null -> emptyList()
        }
    },
    restore = { l -> if (l.size < 2) null else if (l.size == 3) Ask.Remove(l[0], l[2]) else Ask.Enable(l[0], l[1] == "on") },
)

/**
 * Users, their API tokens and permissions. Proxmox only sends what this sign-in may see. A user can be turned off and
 * a token removed (a lost phone, somebody who left); making users or tokens stays on Proxmox's own page, where the new
 * token's secret is shown once.
 */
@Composable
fun UsersScreen() {
    val context = LocalContext.current
    val c = context.container
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val access by c.sessions.access.collectAsStateWithLifecycle()
    val server = active?.server
    val client = active?.client
    val tracker = rememberTaskTracker()
    var users by remember { mutableStateOf<List<AccessUser>?>(null) }
    var rules by remember { mutableStateOf<List<AccessRule>>(emptyList()) }
    var error by remember { mutableStateOf<PveError?>(null) }
    var refreshing by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }
    // A key of its own: turned to landscape the page is somewhere else in the layout (beside the rail).
    var ask by androidx.compose.runtime.saveable.rememberSaveable(stateSaver = askSaver, key = "users-ask") { mutableStateOf(null) }
    val canModify = c.sessions.canWrite("/access/groups", AccessApi.PRIV_MODIFY)
    val me = server?.authId.orEmpty()

    LaunchedEffect(server?.id, reload) {
        val cl = client ?: return@LaunchedEffect
        try {
            users = AccessApi.users(cl)
            // The list of permissions needs more rights than the users: without them, only that part is missing.
            rules = try { AccessApi.rules(cl) } catch (e: PveError) { emptyList() }
            error = null
        } catch (e: PveError) {
            error = e
        }
        refreshing = false
    }

    fun change(label: String, action: suspend (PveClient) -> Unit) {
        val cl = client ?: return
        tracker.run(label, cl, server?.host.orEmpty(), server?.auth, { reload++ }) {
            action(cl)
            null
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(stringResource(R.string.users_title))
        PullToRefreshBox(isRefreshing = refreshing, onRefresh = { refreshing = true; reload++ }, modifier = Modifier.fillMaxSize()) {
            val page = rememberScrollState()
            LaunchedEffect(tracker.current) { if (tracker.current != null) page.animateScrollTo(0) }
            Column(Modifier.fillMaxSize().verticalScroll(page).navigationBarsPadding().padding(bottom = 24.dp)) {
                if (access.error != null) ConnectionBanner()
                TaskCard(tracker)
                val list = users
                val err = error
                when {
                    list == null && err != null -> Text(errorMessage(context, err, server?.host.orEmpty(), server?.auth), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(Gutter))
                    list == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    else -> {
                        list.forEach { u ->
                            val own = AccessApi.isProtected(u.id, me)
                            Group(u.id, footer = if (canModify && own) stringResource(R.string.users_protected) else null) {
                                val about = listOfNotNull(
                                    u.name.ifBlank { null },
                                    u.email.ifBlank { null },
                                    u.comment.ifBlank { null },
                                    if (u.groups.isNotEmpty()) stringResource(R.string.users_groups, u.groups.joinToString(", ")) else null,
                                    expiry(u.expire),
                                    if (u.locked) stringResource(R.string.users_locked) else null,
                                ).joinToString("\n").ifBlank { null }
                                if (canModify && !own) {
                                    GroupSwitch(
                                        title = stringResource(R.string.users_can_sign_in),
                                        subtitle = about,
                                        checked = u.enabled,
                                        onChange = { on -> if (!tracker.busy) ask = Ask.Enable(u.id, on) },
                                    )
                                } else {
                                    GroupRow(stringResource(if (u.enabled) R.string.users_can_sign_in else R.string.users_off), about, if (u.enabled) Icons.Outlined.Person else Icons.Outlined.PersonOff)
                                }
                                u.tokens.forEach { t ->
                                    val mine = AccessApi.isOwnToken(u.id, t.id, me)
                                    GroupRow(
                                        title = t.id,
                                        subtitle = listOfNotNull(
                                            stringResource(if (mine) R.string.users_token_mine else R.string.users_token),
                                            t.comment.ifBlank { null },
                                            stringResource(if (t.separate) R.string.users_token_separate else R.string.users_token_full),
                                            expiry(t.expire),
                                        ).joinToString("\n"),
                                        icon = Icons.Outlined.VpnKey,
                                        onClick = if (canModify && !mine && !tracker.busy) ({ ask = Ask.Remove(u.id, t.id) }) else null,
                                    )
                                }
                            }
                        }
                        if (rules.isNotEmpty()) {
                            Group(stringResource(R.string.users_permissions), footer = stringResource(R.string.users_permissions_footer)) {
                                rules.groupBy { it.path }.forEach { (path, on) ->
                                    GroupRow(path, on.map { r -> if (r.propagate) "${r.who}: ${r.role}" else stringResource(R.string.users_only_here, "${r.who}: ${r.role}") }.joinToString("\n"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    when (val a = ask) {
        is Ask.Enable -> ConfirmDialog(
            title = stringResource(if (a.on) R.string.users_enable_title else R.string.users_disable_title, a.user),
            body = stringResource(if (a.on) R.string.users_enable_body else R.string.users_disable_body),
            confirmLabel = stringResource(if (a.on) R.string.users_enable else R.string.users_disable),
            danger = !a.on,
            onDismiss = { ask = null },
            onConfirm = {
                ask = null
                change(context.getString(if (a.on) R.string.users_enable_title else R.string.users_disable_title, a.user).trimEnd('?', ' ', '\u00a0', '\u202f')) { cl -> AccessApi.setEnabled(cl, a.user, a.on) }
            },
        )
        is Ask.Remove -> ConfirmDialog(
            title = stringResource(R.string.users_token_remove_title, a.token),
            body = stringResource(R.string.users_token_remove_body, a.user),
            confirmLabel = stringResource(R.string.users_token_remove),
            onDismiss = { ask = null },
            onConfirm = {
                ask = null
                change(context.getString(R.string.users_token_remove_title, a.token).trimEnd('?', ' ', '\u00a0', '\u202f')) { cl -> AccessApi.removeToken(cl, a.user, a.token) }
            },
        )
        null -> Unit
    }
}

/** "Expires 5 Nov 2026" or "Expired …"; null when it never does. */
@Composable
private fun expiry(seconds: Long): String? {
    if (seconds <= 0) return null
    val date = Instant.ofEpochSecond(seconds).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    return stringResource(if (AccessApi.expired(seconds)) R.string.users_expired else R.string.users_expires, date)
}
