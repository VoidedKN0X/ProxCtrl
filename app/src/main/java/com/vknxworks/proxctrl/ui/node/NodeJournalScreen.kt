package com.vknxworks.proxctrl.ui.node

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.proxctrl.R
import com.vknxworks.proxctrl.container
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.data.node.JournalApi
import com.vknxworks.proxctrl.ui.components.ConnectionBanner
import com.vknxworks.proxctrl.ui.components.CtrlTextField
import com.vknxworks.proxctrl.ui.components.PollWhileVisible
import com.vknxworks.proxctrl.ui.components.ScreenTopBar
import com.vknxworks.proxctrl.ui.components.errorMessage
import com.vknxworks.proxctrl.ui.components.roomFor
import com.vknxworks.proxctrl.ui.theme.CtrlColors
import com.vknxworks.proxctrl.ui.theme.Gutter

private const val FOLLOW_MS = 3_000L

/**
 * The node's system log (journal): the newest lines, new ones added every few seconds while "follow" is on and the
 * page is open, a word filter and a "problems only" switch. Nothing is asked for while the page isn't visible.
 */
@Composable
fun NodeJournalScreen(node: String) {
    val context = LocalContext.current
    val c = context.container
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val access by c.sessions.access.collectAsStateWithLifecycle()
    val server = active?.server
    val client = active?.client

    var lines by remember { mutableStateOf<List<String>?>(null) }
    var cursor by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<PveError?>(null) }
    var asked by remember { mutableIntStateOf(JournalApi.PAGE) }
    var loadingEarlier by remember { mutableStateOf(false) }
    var follow by rememberSaveable { mutableStateOf(true) }
    var query by rememberSaveable { mutableStateOf("") }
    var problemsOnly by rememberSaveable { mutableStateOf(false) }

    // While following: every few seconds. Paused: the first load only (the key changes when follow is switched).
    PollWhileVisible(listOf(server?.id, node, asked, follow), FOLLOW_MS) {
        val cl = client ?: return@PollWhileVisible false
        val have = lines
        val at = cursor
        try {
            if (have == null || at == null || loadingEarlier) {
                val chunk = JournalApi.latest(cl, node, asked)
                lines = chunk.lines
                cursor = chunk.endCursor
                loadingEarlier = false
            } else if (follow) {
                val chunk = JournalApi.after(cl, node, at)
                if (chunk.lines.isNotEmpty()) lines = JournalApi.append(have, chunk.lines)
                chunk.endCursor?.let { cursor = it }
            }
            error = null
            // Paused: nothing more to ask; wait for the longest interval until follow is switched on again.
            if (!follow) kotlinx.coroutines.awaitCancellation()
            true
        } catch (e: PveError) {
            error = e
            loadingEarlier = false
            false
        }
    }

    val shown = remember(lines, query, problemsOnly) {
        val all = lines.orEmpty()
        JournalApi.filter(if (problemsOnly) all.filter(JournalApi::isProblem) else all, query)
    }
    val list = rememberLazyListState()
    // Stay at the newest line while following, unless the reader scrolled up to read.
    // "At the end" is noted when a scroll stops, not when lines arrive: by then the list has already grown.
    var stick by remember { mutableStateOf(true) }
    LaunchedEffect(list.isScrollInProgress) { if (!list.isScrollInProgress && list.layoutInfo.totalItemsCount > 1) stick = !list.canScrollForward }
    LaunchedEffect(shown.size, shown.lastOrNull()) {
        if (shown.isNotEmpty() && stick) list.scrollToItem(shown.size + 1)
    }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(stringResource(R.string.node_journal_title, node)) {
            IconButton(onClick = { follow = !follow }) {
                Icon(
                    if (follow) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    stringResource(if (follow) R.string.node_journal_pause else R.string.node_journal_follow),
                )
            }
        }
        if (access.error != null) ConnectionBanner()
        CtrlTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.node_journal_filter_hint), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = if (query.isNotEmpty()) {
                { IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, stringResource(R.string.node_journal_filter_clear)) } }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter),
        )
        // With large text the words beside the filter took all its room: they go under it.
        FlowRow(Modifier.fillMaxWidth().padding(horizontal = Gutter), itemVerticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = problemsOnly,
                onClick = { problemsOnly = !problemsOnly },
                label = { Text(stringResource(R.string.node_journal_problems), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
            )
            Text(
                when {
                    lines == null -> ""
                    !follow -> stringResource(R.string.node_journal_paused)
                    else -> pluralStringResource(R.plurals.node_journal_count, shown.size, shown.size)
                },
                style = MaterialTheme.typography.bodySmall,
                color = CtrlColors.Muted,
                maxLines = roomFor(1),
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        val all = lines
        val err = error
        when {
            all == null && err == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            all == null && err != null -> Text(
                errorMessage(context, err, server?.host.orEmpty(), server?.auth),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(Gutter),
            )
            all != null -> SelectionContainer(Modifier.fillMaxSize()) {
                LazyColumn(
                    Modifier.fillMaxSize().navigationBarsPadding(),
                    state = list,
                    contentPadding = PaddingValues(start = Gutter, end = Gutter, top = 4.dp, bottom = 24.dp),
                ) {
                    item(key = "earlier") {
                        when {
                            // Everything the node gave is shown, or the page holds as much as it keeps.
                            all.size < asked || asked >= JournalApi.KEEP -> Unit
                            loadingEarlier -> Text(stringResource(R.string.node_journal_loading), style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted, modifier = Modifier.padding(vertical = 12.dp))
                            else -> TextButton(onClick = { loadingEarlier = true; asked = (asked * 2).coerceAtMost(JournalApi.KEEP) }) {
                                Text(stringResource(R.string.node_journal_earlier))
                            }
                        }
                    }
                    if (shown.isEmpty()) {
                        item(key = "none") {
                            Text(
                                stringResource(if (all.isEmpty()) R.string.node_journal_empty else R.string.node_journal_no_match),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CtrlColors.Muted,
                                modifier = Modifier.padding(vertical = 16.dp),
                            )
                        }
                    }
                    itemsIndexed(shown) { _, line ->
                        Text(
                            line.ifEmpty { " " },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = if (JournalApi.isProblem(line)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                        )
                    }
                    if (err != null) {
                        item(key = "error") {
                            Text(
                                errorMessage(context, err, server?.host.orEmpty(), server?.auth),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
