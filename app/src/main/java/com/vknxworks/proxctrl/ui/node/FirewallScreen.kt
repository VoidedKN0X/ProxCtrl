package com.vknxworks.proxctrl.ui.node

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.proxctrl.R
import com.vknxworks.proxctrl.container
import com.vknxworks.proxctrl.data.api.PveClient
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.data.guests.FirewallApi
import com.vknxworks.proxctrl.data.guests.FirewallOptions
import com.vknxworks.proxctrl.data.guests.FirewallRule
import com.vknxworks.proxctrl.data.node.FirewallAlias
import com.vknxworks.proxctrl.data.node.FirewallIpSet
import com.vknxworks.proxctrl.data.node.FirewallScope
import com.vknxworks.proxctrl.data.node.HostFirewallApi
import com.vknxworks.proxctrl.data.node.IpSetEntry
import com.vknxworks.proxctrl.data.node.SecurityGroupInfo
import com.vknxworks.proxctrl.ui.components.ChoiceSheet
import com.vknxworks.proxctrl.ui.components.ConfirmDialog
import com.vknxworks.proxctrl.ui.components.ConnectionBanner
import com.vknxworks.proxctrl.ui.components.CtrlDialog
import com.vknxworks.proxctrl.ui.components.CtrlTextField
import com.vknxworks.proxctrl.ui.components.Group
import com.vknxworks.proxctrl.ui.components.GroupRow
import com.vknxworks.proxctrl.ui.components.GroupSwitch
import com.vknxworks.proxctrl.ui.components.ScreenTopBar
import com.vknxworks.proxctrl.ui.components.TaskCard
import com.vknxworks.proxctrl.ui.components.errorMessage
import com.vknxworks.proxctrl.ui.components.rememberTaskTracker
import com.vknxworks.proxctrl.ui.guests.RuleAction
import com.vknxworks.proxctrl.ui.guests.RuleEditorDialog
import com.vknxworks.proxctrl.ui.guests.RuleRow
import com.vknxworks.proxctrl.ui.nav.LocalNavigator
import com.vknxworks.proxctrl.ui.theme.Gutter

/** What the page asks before it does it. */
private sealed interface Ask {
    data class Power(val on: Boolean) : Ask
    data class DeleteRule(val rule: FirewallRule) : Ask
    data class DeleteAlias(val alias: FirewallAlias) : Ask
    data class DeleteEntry(val entry: IpSetEntry) : Ask
    data object DeleteThis : Ask
}

/** What is being typed in. */
private enum class Adding { RULE, ALIAS, IP_SET, GROUP, ENTRY }

/**
 * The firewall of the datacenter ([kind] "dc"), of a node ("node"), the rules of a security group ("group") or the
 * addresses of an IP set ("ipset"). Reading needs Sys.Audit, every change Sys.Modify; in read-only mode nothing can
 * be changed. Turning a firewall on or off always asks first.
 */
@Composable
fun FirewallScreen(kind: String, name: String) {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val access by c.sessions.access.collectAsStateWithLifecycle()
    val server = active?.server
    val client = active?.client
    val tracker = rememberTaskTracker()
    val ipSet = kind == "ipset"
    val scope: FirewallScope = remember(kind, name) {
        when (kind) {
            "node" -> FirewallScope.Node(name)
            "group" -> FirewallScope.SecurityGroup(name)
            else -> FirewallScope.Datacenter
        }
    }
    val datacenter = kind == "dc"

    var options by remember { mutableStateOf<FirewallOptions?>(null) }
    var rules by remember { mutableStateOf<List<FirewallRule>?>(null) }
    var groups by remember { mutableStateOf<List<SecurityGroupInfo>>(emptyList()) }
    var aliases by remember { mutableStateOf<List<FirewallAlias>>(emptyList()) }
    var ipSets by remember { mutableStateOf<List<FirewallIpSet>>(emptyList()) }
    var entries by remember { mutableStateOf<List<IpSetEntry>?>(null) }
    var error by remember { mutableStateOf<PveError?>(null) }
    var refreshing by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }
    var adding by remember { mutableStateOf<Adding?>(null) }
    var editing by remember { mutableStateOf<FirewallRule?>(null) }
    var acting by remember { mutableStateOf<FirewallRule?>(null) }
    var ask by remember { mutableStateOf<Ask?>(null) }
    var gone by remember { mutableStateOf(false) }

    val canModify = c.sessions.canWrite(if (ipSet) "/" else scope.aclPath, HostFirewallApi.PRIV_MODIFY)
    val readOnly = server?.readOnly != false
    val on = options?.enabled == true

    fun change(label: String, after: () -> Unit = {}, action: suspend (PveClient) -> Unit) {
        val cl = client ?: return
        tracker.run(label, cl, server?.host.orEmpty(), server?.auth, { ok -> reload++; if (ok) after() }) {
            action(cl)
            null
        }
    }

    LaunchedEffect(kind, name, server?.id, reload) {
        val cl = client ?: return@LaunchedEffect
        try {
            if (ipSet) {
                entries = HostFirewallApi.ipSetEntries(cl, name)
            } else {
                options = HostFirewallApi.options(cl, scope)
                rules = HostFirewallApi.rules(cl, scope)
                if (datacenter) {
                    groups = HostFirewallApi.groups(cl)
                    aliases = HostFirewallApi.aliases(cl)
                    ipSets = HostFirewallApi.ipSets(cl)
                }
            }
            error = null
        } catch (e: PveError) {
            error = e
        }
        refreshing = false
    }
    // A deleted group or IP set has no page any more.
    LaunchedEffect(gone) { if (gone) nav.back() }

    val title = when (kind) {
        "node" -> stringResource(R.string.hfw_title_node, name)
        "group" -> stringResource(R.string.hfw_title_group, name)
        "ipset" -> stringResource(R.string.hfw_title_ipset, name)
        else -> stringResource(R.string.hfw_title_dc)
    }
    val notAllowed = if (!readOnly && !canModify) stringResource(R.string.hfw_not_allowed) else null

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(title)
        PullToRefreshBox(isRefreshing = refreshing, onRefresh = { refreshing = true; reload++ }, modifier = Modifier.fillMaxSize()) {
            val page = rememberScrollState()
            // What a change is doing, and how it ended, is said at the top of the page: go there when one starts.
            LaunchedEffect(tracker.current) { if (tracker.current != null) page.animateScrollTo(0) }
            Column(Modifier.fillMaxSize().verticalScroll(page).navigationBarsPadding().padding(bottom = 24.dp)) {
                if (access.error != null) ConnectionBanner()
                TaskCard(tracker)
                val err = error
                val loaded = if (ipSet) entries != null else rules != null
                when {
                    !loaded && err == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    !loaded && err != null -> Text(errorMessage(context, err, server?.host.orEmpty(), server?.auth), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(Gutter))
                    ipSet -> {
                        val list = entries.orEmpty()
                        Group(stringResource(R.string.hfw_entries), footer = notAllowed ?: stringResource(R.string.hfw_entries_footer)) {
                            if (list.isEmpty()) GroupRow(stringResource(R.string.hfw_entries_none))
                            list.forEach { e ->
                                GroupRow(
                                    title = e.cidr,
                                    subtitle = listOfNotNull(if (e.noMatch) stringResource(R.string.hfw_entry_nomatch) else null, e.comment.ifBlank { null }).joinToString("\n").ifBlank { null },
                                    onClick = if (canModify && !tracker.busy) ({ ask = Ask.DeleteEntry(e) }) else null,
                                )
                            }
                            if (canModify) AddRow(stringResource(R.string.hfw_entry_add), !tracker.busy) { adding = Adding.ENTRY }
                        }
                        if (canModify) DeleteThisRow(stringResource(R.string.hfw_ipset_delete), list.isEmpty(), stringResource(R.string.hfw_ipset_delete_first), !tracker.busy) { ask = Ask.DeleteThis }
                    }
                    else -> {
                        val fw = options
                        if (fw != null) {
                            Group(
                                stringResource(R.string.firewall_group),
                                footer = stringResource(if (datacenter) R.string.hfw_dc_footer else R.string.hfw_node_footer),
                            ) {
                                if (canModify) {
                                    GroupSwitch(
                                        title = stringResource(R.string.hfw_enabled),
                                        subtitle = stringResource(if (fw.enabled) R.string.hfw_enabled_on else R.string.hfw_enabled_off),
                                        checked = fw.enabled,
                                        onChange = { want -> if (!tracker.busy) ask = Ask.Power(want) },
                                    )
                                } else {
                                    GroupRow(stringResource(R.string.hfw_enabled), stringResource(if (fw.enabled) R.string.yes else R.string.no))
                                }
                                if (datacenter) {
                                    GroupRow(stringResource(R.string.firewall_policy_in), fw.policyIn ?: "DROP")
                                    GroupRow(stringResource(R.string.firewall_policy_out), fw.policyOut ?: "ACCEPT")
                                }
                                fw.other.forEach { o -> GroupRow(o.key, o.value) }
                            }
                        }
                        val list = rules.orEmpty()
                        val footer = listOfNotNull(
                            notAllowed,
                            if (kind == "group") stringResource(R.string.hfw_group_rules_footer) else null,
                            if (canModify && list.isNotEmpty()) stringResource(R.string.fw_rules_hint) else null,
                        ).joinToString("\n").ifBlank { null }
                        Group(stringResource(R.string.firewall_rules), footer = footer) {
                            if (list.isEmpty()) GroupRow(stringResource(R.string.firewall_no_rules))
                            list.forEach { r ->
                                RuleRow(
                                    r = r,
                                    canEdit = canModify && !tracker.busy,
                                    onClick = { acting = r },
                                    onToggle = { want ->
                                        change(context.getString(if (want) R.string.fw_task_enable else R.string.fw_task_disable, r.pos)) { cl -> FirewallApi.setEnabled(cl, scope.rulesPath, r, want) }
                                    },
                                )
                            }
                            if (canModify) AddRow(stringResource(R.string.fw_rule_add), !tracker.busy) { adding = Adding.RULE }
                        }
                        if (kind == "group" && canModify) {
                            DeleteThisRow(stringResource(R.string.hfw_group_delete), list.isEmpty(), stringResource(R.string.hfw_group_delete_first), !tracker.busy) { ask = Ask.DeleteThis }
                        }
                        if (datacenter) {
                            Group(stringResource(R.string.hfw_groups), footer = stringResource(R.string.hfw_groups_footer)) {
                                if (groups.isEmpty()) GroupRow(stringResource(R.string.hfw_none))
                                groups.forEach { g ->
                                    GroupRow(g.name, g.comment.ifBlank { null }, showChevron = true, onClick = { nav.navigate(FirewallPartRoute("group", g.name)) })
                                }
                                if (canModify) AddRow(stringResource(R.string.hfw_group_add), !tracker.busy) { adding = Adding.GROUP }
                            }
                            Group(stringResource(R.string.hfw_ipsets), footer = stringResource(R.string.hfw_ipsets_footer)) {
                                if (ipSets.isEmpty()) GroupRow(stringResource(R.string.hfw_none))
                                ipSets.forEach { s ->
                                    GroupRow(s.name, s.comment.ifBlank { null }, showChevron = true, onClick = { nav.navigate(FirewallPartRoute("ipset", s.name)) })
                                }
                                if (canModify) AddRow(stringResource(R.string.hfw_ipset_add), !tracker.busy) { adding = Adding.IP_SET }
                            }
                            Group(stringResource(R.string.hfw_aliases), footer = stringResource(R.string.hfw_aliases_footer)) {
                                if (aliases.isEmpty()) GroupRow(stringResource(R.string.hfw_none))
                                aliases.forEach { a ->
                                    GroupRow(
                                        title = a.name,
                                        subtitle = listOf(a.cidr, a.comment).filter { it.isNotBlank() }.joinToString("\n"),
                                        onClick = if (canModify && !tracker.busy) ({ ask = Ask.DeleteAlias(a) }) else null,
                                    )
                                }
                                if (canModify) AddRow(stringResource(R.string.hfw_alias_add), !tracker.busy) { adding = Adding.ALIAS }
                            }
                        }
                    }
                }
            }
        }
    }

    val rulesNow = rules.orEmpty()
    when (adding) {
        Adding.RULE -> RuleEditorDialog(
            original = null,
            firewallOn = on || kind == "group",
            onDismiss = { adding = null },
            onSave = { draft ->
                adding = null
                change(context.getString(R.string.fw_task_add)) { cl -> FirewallApi.create(cl, scope.rulesPath, draft) }
            },
            guest = false,
        )
        Adding.ALIAS -> EntryDialog(
            title = stringResource(R.string.hfw_alias_add),
            firstLabel = stringResource(R.string.hfw_name),
            firstHint = stringResource(R.string.hfw_name_hint),
            firstValid = HostFirewallApi::validName,
            secondLabel = stringResource(R.string.hfw_address),
            secondHint = stringResource(R.string.hfw_address_hint),
            onDismiss = { adding = null },
        ) { n, cidr, comment ->
            adding = null
            change(context.getString(R.string.hfw_task_alias_add, n)) { cl -> HostFirewallApi.createAlias(cl, n, cidr, comment) }
        }
        Adding.IP_SET -> EntryDialog(
            title = stringResource(R.string.hfw_ipset_add),
            firstLabel = stringResource(R.string.hfw_name),
            firstHint = stringResource(R.string.hfw_name_hint),
            firstValid = HostFirewallApi::validName,
            onDismiss = { adding = null },
        ) { n, _, comment ->
            adding = null
            change(context.getString(R.string.hfw_task_ipset_add, n)) { cl -> HostFirewallApi.createIpSet(cl, n, comment) }
        }
        Adding.GROUP -> EntryDialog(
            title = stringResource(R.string.hfw_group_add),
            firstLabel = stringResource(R.string.hfw_name),
            firstHint = stringResource(R.string.hfw_name_hint),
            firstValid = HostFirewallApi::validName,
            onDismiss = { adding = null },
        ) { n, _, comment ->
            adding = null
            change(context.getString(R.string.hfw_task_group_add, n)) { cl -> HostFirewallApi.createGroup(cl, n, comment) }
        }
        Adding.ENTRY -> EntryDialog(
            title = stringResource(R.string.hfw_entry_add),
            firstLabel = stringResource(R.string.hfw_address),
            firstHint = stringResource(R.string.hfw_address_hint),
            firstValid = { it.isNotBlank() },
            onDismiss = { adding = null },
        ) { cidr, _, comment ->
            adding = null
            change(context.getString(R.string.hfw_task_entry_add, cidr)) { cl -> HostFirewallApi.addIpSetEntry(cl, name, cidr, comment) }
        }
        null -> Unit
    }
    editing?.let { rule ->
        RuleEditorDialog(
            original = rule,
            firewallOn = on || kind == "group",
            onDismiss = { editing = null },
            onSave = { draft ->
                editing = null
                change(context.getString(R.string.fw_task_edit, rule.pos)) { cl -> FirewallApi.update(cl, scope.rulesPath, rule, draft) }
            },
            guest = false,
        )
    }
    acting?.let { rule ->
        val choices = buildList {
            if (!rule.isGroup) add(RuleAction.EDIT to stringResource(R.string.fw_rule_edit))
            if (rule.pos > 0) add(RuleAction.MOVE_UP to stringResource(R.string.fw_rule_move_up))
            if (rule.pos < rulesNow.size - 1) add(RuleAction.MOVE_DOWN to stringResource(R.string.fw_rule_move_down))
            add(RuleAction.DELETE to stringResource(R.string.fw_rule_delete))
        }
        ChoiceSheet<RuleAction>(title = stringResource(R.string.fw_rule_title, rule.pos), options = choices, selected = null, onDismiss = { acting = null }) { picked ->
            acting = null
            when (picked) {
                RuleAction.EDIT -> editing = rule
                RuleAction.MOVE_UP -> change(context.getString(R.string.fw_task_move, rule.pos)) { cl -> FirewallApi.move(cl, scope.rulesPath, rule, up = true) }
                RuleAction.MOVE_DOWN -> change(context.getString(R.string.fw_task_move, rule.pos)) { cl -> FirewallApi.move(cl, scope.rulesPath, rule, up = false) }
                RuleAction.DELETE -> ask = Ask.DeleteRule(rule)
            }
        }
    }
    when (val a = ask) {
        is Ask.Power -> ConfirmDialog(
            title = stringResource(if (a.on) R.string.hfw_on_title else R.string.hfw_off_title),
            body = stringResource(
                when {
                    a.on && datacenter -> R.string.hfw_on_body_dc
                    a.on -> R.string.hfw_on_body_node
                    datacenter -> R.string.hfw_off_body_dc
                    else -> R.string.hfw_off_body_node
                },
            ),
            confirmLabel = stringResource(if (a.on) R.string.hfw_turn_on else R.string.hfw_turn_off),
            onDismiss = { ask = null },
            onConfirm = {
                ask = null
                change(context.getString(if (a.on) R.string.hfw_task_on else R.string.hfw_task_off)) { cl -> HostFirewallApi.setEnabled(cl, scope, a.on) }
            },
        )
        is Ask.DeleteRule -> ConfirmDialog(
            title = stringResource(R.string.fw_rule_delete_title, a.rule.pos),
            body = stringResource(if (on) R.string.hfw_rule_delete_body_on else R.string.hfw_rule_delete_body),
            confirmLabel = stringResource(R.string.delete),
            onDismiss = { ask = null },
            onConfirm = {
                ask = null
                change(context.getString(R.string.fw_task_delete, a.rule.pos)) { cl -> FirewallApi.delete(cl, scope.rulesPath, a.rule) }
            },
        )
        is Ask.DeleteAlias -> ConfirmDialog(
            title = stringResource(R.string.hfw_alias_delete_title, a.alias.name),
            body = stringResource(R.string.hfw_alias_delete_body),
            confirmLabel = stringResource(R.string.delete),
            onDismiss = { ask = null },
            onConfirm = {
                ask = null
                change(context.getString(R.string.hfw_task_alias_delete, a.alias.name)) { cl -> HostFirewallApi.deleteAlias(cl, a.alias) }
            },
        )
        is Ask.DeleteEntry -> ConfirmDialog(
            title = stringResource(R.string.hfw_entry_delete_title, a.entry.cidr),
            body = stringResource(R.string.hfw_entry_delete_body, name),
            confirmLabel = stringResource(R.string.hfw_remove),
            onDismiss = { ask = null },
            onConfirm = {
                ask = null
                change(context.getString(R.string.hfw_task_entry_delete, a.entry.cidr)) { cl -> HostFirewallApi.removeIpSetEntry(cl, name, a.entry.cidr) }
            },
        )
        Ask.DeleteThis -> ConfirmDialog(
            title = stringResource(if (ipSet) R.string.hfw_ipset_delete_title else R.string.hfw_group_delete_title, name),
            body = stringResource(R.string.hfw_delete_this_body),
            confirmLabel = stringResource(R.string.delete),
            onDismiss = { ask = null },
            onConfirm = {
                ask = null
                change(context.getString(if (ipSet) R.string.hfw_task_ipset_delete else R.string.hfw_task_group_delete, name), after = { gone = true }) { cl ->
                    if (ipSet) HostFirewallApi.deleteIpSet(cl, name) else HostFirewallApi.deleteGroup(cl, name)
                }
            },
        )
        null -> Unit
    }
}

@Composable
private fun AddRow(title: String, enabled: Boolean, onClick: () -> Unit) {
    GroupRow(title = title, icon = Icons.Outlined.Add, titleColor = MaterialTheme.colorScheme.primary, onClick = if (enabled) onClick else null)
}

/** "Delete this group / IP set": only once it is empty, as Proxmox refuses otherwise; says so instead of failing. */
@Composable
private fun DeleteThisRow(title: String, empty: Boolean, notEmptyNote: String, enabled: Boolean, onClick: () -> Unit) {
    Group {
        GroupRow(
            title = title,
            subtitle = if (empty) null else notEmptyNote,
            icon = Icons.Outlined.DeleteOutline,
            iconTint = MaterialTheme.colorScheme.error,
            titleColor = if (empty) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = if (empty && enabled) onClick else null,
        )
    }
}

/** A name or address, optionally a second value, and a comment. Proxmox checks addresses itself and says what is wrong. */
@Composable
private fun EntryDialog(
    title: String,
    firstLabel: String,
    firstHint: String,
    firstValid: (String) -> Boolean,
    onDismiss: () -> Unit,
    secondLabel: String? = null,
    secondHint: String? = null,
    onSave: (first: String, second: String, comment: String) -> Unit,
) {
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    val plain = KeyboardOptions(autoCorrectEnabled = false, capitalization = KeyboardCapitalization.None, keyboardType = KeyboardType.Ascii)
    val ok = firstValid(first) && (secondLabel == null || second.isNotBlank())
    CtrlDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CtrlTextField(
                    value = first,
                    onValueChange = { first = it.trim() },
                    label = { Text(firstLabel) },
                    supportingText = { Text(firstHint) },
                    isError = first.isNotEmpty() && !firstValid(first),
                    singleLine = true,
                    keyboardOptions = plain,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (secondLabel != null) {
                    CtrlTextField(
                        value = second,
                        onValueChange = { second = it.trim() },
                        label = { Text(secondLabel) },
                        supportingText = secondHint?.let { { Text(it) } },
                        singleLine = true,
                        keyboardOptions = plain,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                CtrlTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text(stringResource(R.string.fw_rule_comment)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(first, second, comment.trim()) }, enabled = ok) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
