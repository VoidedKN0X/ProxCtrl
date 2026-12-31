package com.vknxworks.proxctrl.ui.guests

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import com.vknxworks.proxctrl.ui.components.CtrlMenuItem
import com.vknxworks.proxctrl.ui.components.CtrlDropdownMenu
import com.vknxworks.proxctrl.ui.components.CtrlDialog
import com.vknxworks.proxctrl.ui.components.CtrlSecondaryButton
import com.vknxworks.proxctrl.ui.components.CtrlTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MoveUp
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.proxctrl.R
import com.vknxworks.proxctrl.container
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.data.guests.Guest
import com.vknxworks.proxctrl.data.guests.GuestAddress
import com.vknxworks.proxctrl.data.guests.GuestApi
import com.vknxworks.proxctrl.data.guests.GuestConfig
import com.vknxworks.proxctrl.data.guests.GuestRef
import com.vknxworks.proxctrl.data.guests.GuestStatus
import com.vknxworks.proxctrl.data.guests.GuestType
import com.vknxworks.proxctrl.data.guests.PowerAction
import com.vknxworks.proxctrl.data.guests.RrdPoint
import com.vknxworks.proxctrl.data.guests.Timeframe
import com.vknxworks.proxctrl.data.guests.GuestDisk
import com.vknxworks.proxctrl.data.guests.GuestResources
import com.vknxworks.proxctrl.data.guests.ResourcesApi
import com.vknxworks.proxctrl.data.guests.CreateApi
import com.vknxworks.proxctrl.ui.components.TaskCard
import com.vknxworks.proxctrl.ui.components.TitleAndValue
import com.vknxworks.proxctrl.ui.components.TypedConfirmDialog
import com.vknxworks.proxctrl.ui.components.ShieldScreen
import com.vknxworks.proxctrl.ui.components.rememberTaskTracker
import com.vknxworks.proxctrl.ui.tasks.GuestTasksRoute
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Tune
import com.vknxworks.proxctrl.data.guests.BackupApi
import com.vknxworks.proxctrl.data.guests.SnapshotApi
import com.vknxworks.proxctrl.ui.nav.BackupsRoute
import com.vknxworks.proxctrl.ui.nav.SnapshotsRoute
import com.vknxworks.proxctrl.ui.components.relativeTime
import com.vknxworks.proxctrl.ui.components.relativeTimeInline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PhotoCamera
import com.vknxworks.proxctrl.data.guests.power
import com.vknxworks.proxctrl.ui.components.ChartSeries
import com.vknxworks.proxctrl.ui.components.ConnectionBanner
import com.vknxworks.proxctrl.ui.components.Group
import com.vknxworks.proxctrl.ui.components.GroupRow
import com.vknxworks.proxctrl.ui.components.LineChart
import com.vknxworks.proxctrl.ui.components.MarkdownText
import com.vknxworks.proxctrl.ui.components.PollWhileVisible
import com.vknxworks.proxctrl.ui.components.ScreenTopBar
import com.vknxworks.proxctrl.ui.components.StaleBanner
import com.vknxworks.proxctrl.ui.components.StatusDot
import com.vknxworks.proxctrl.ui.components.TagRow
import com.vknxworks.proxctrl.ui.components.UsageBar
import com.vknxworks.proxctrl.ui.components.errorMessage
import com.vknxworks.proxctrl.ui.components.formatBytes
import com.vknxworks.proxctrl.ui.components.formatCores
import com.vknxworks.proxctrl.ui.components.formatUptime
import com.vknxworks.proxctrl.ui.components.percent
import com.vknxworks.proxctrl.ui.components.usageColor
import com.vknxworks.proxctrl.ui.components.rememberMessages
import com.vknxworks.proxctrl.ui.nav.ConsoleRoute
import com.vknxworks.proxctrl.ui.nav.LocalNavigator
import com.vknxworks.proxctrl.ui.theme.Gutter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val STATUS_POLL_MS = 3_000L
private const val SLOW_POLL_MS = 30_000L
private const val RRD_POLL_MS = 60_000L
private const val PROTECTION_POLL_MS = 120_000L
private const val NOTES_PRIV = "VM.Config.Options"

/**
 * A guest's page: status and live usage, power controls, IP addresses, OS, HA, start-at-boot and
 * order, notes (Markdown, editable), and CPU / memory / network / disk IO graphs.
 */
@Composable
fun GuestScreen(node: String, type: String, vmid: Int) {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val ref = remember(node, type, vmid) { GuestRef(node, GuestType.of(type) ?: GuestType.QEMU, vmid) }
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val access by c.sessions.access.collectAsStateWithLifecycle()
    val list by c.guests.state.collectAsStateWithLifecycle()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val server = active?.server
    val client = active?.client
    val listGuest = list.guests.firstOrNull { it.vmid == vmid && it.type == ref.type }

    var status by remember { mutableStateOf<GuestStatus?>(null) }
    var statusError by remember { mutableStateOf<PveError?>(null) }
    var statusAt by remember { mutableStateOf(0L) }
    var config by remember { mutableStateOf<GuestConfig?>(null) }
    var configVersion by remember { mutableStateOf(0) }
    var addresses by remember { mutableStateOf<List<GuestAddress>?>(null) }
    var addressesFailed by remember { mutableStateOf(false) }
    var osName by remember { mutableStateOf<String?>(null) }
    var timeframe by rememberSaveable { mutableStateOf(Timeframe.HOUR) }
    var rrd by remember { mutableStateOf<List<RrdPoint>>(emptyList()) }
    var pending by remember { mutableStateOf<PowerAction?>(null) }
    var editingNotes by remember { mutableStateOf(false) }
    var snapshotCount by remember { mutableStateOf<Int?>(null) }
    /** Newest backup time in seconds; 0 when there's none, null while unknown. */
    var lastBackup by remember { mutableStateOf<Long?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val messages = rememberMessages(snackbar)
    val tracker = rememberTaskTracker()
    var resources by remember { mutableStateOf<GuestResources?>(null) }
    var editingResources by remember { mutableStateOf(false) }
    var editingTags by remember { mutableStateOf(false) }
    var growing by remember { mutableStateOf<GuestDisk?>(null) }
    var moving by remember { mutableStateOf<GuestDisk?>(null) }
    var cloning by remember { mutableStateOf(false) }
    var templating by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var migrating by remember { mutableStateOf(false) }
    // Other nodes of the cluster that are online; empty on a single node, where Migrate isn't offered.
    val overviewState by c.overview.state.collectAsStateWithLifecycle()
    val migrateTargets = overviewState.nodes.filter { it.isOnline && it.node != ref.node }.map { it.node }.sorted()
    var deletePurge by remember { mutableStateOf(true) }
    var deleteUnreferenced by remember { mutableStateOf(false) }

    PollWhileVisible(ref to server?.id, STATUS_POLL_MS) {
        val cl = client ?: return@PollWhileVisible false
        try {
            status = GuestApi.status(cl, ref)
            statusAt = System.currentTimeMillis()
            statusError = null
            true
        } catch (e: PveError) {
            statusError = e
            false
        }
    }
    LaunchedEffect(ref, server?.id, configVersion) {
        val cl = client ?: return@LaunchedEffect
        runCatching { GuestApi.config(cl, ref) }.onSuccess { config = it }
        runCatching { ResourcesApi.resources(cl, ref).first }.onSuccess { resources = it }
    }
    val running = status?.status == "running"
    // Addresses and OS change rarely: read them while running, every 30 s.
    PollWhileVisible(Triple(ref, server?.id, running), SLOW_POLL_MS) {
        val cl = client ?: return@PollWhileVisible false
        if (!running) {
            addresses = null
            return@PollWhileVisible true
        }
        try {
            addresses = GuestApi.addresses(cl, ref)
            addressesFailed = false
        } catch (e: PveError) {
            addressesFailed = true
        }
        if (ref.type == GuestType.QEMU && osName == null) osName = runCatching { GuestApi.osName(cl, ref) }.getOrNull()
        true
    }
    // Snapshot count and the newest backup, for the rows that open those screens. Read each time the
    // page is shown, so they're current after coming back from them.
    PollWhileVisible(ref to server?.id, PROTECTION_POLL_MS) {
        val cl = client ?: return@PollWhileVisible false
        runCatching { SnapshotApi.list(cl, ref) }.onSuccess { list -> snapshotCount = list.count { !it.isCurrent } }
        runCatching { BackupApi.list(cl, ref) }.onSuccess { b -> lastBackup = b.backups.maxOfOrNull { it.time } ?: 0L }
        true
    }
    PollWhileVisible(Triple(ref, server?.id, timeframe), RRD_POLL_MS) {
        val cl = client ?: return@PollWhileVisible false
        runCatching { GuestApi.rrd(cl, ref, timeframe) }.onSuccess { rrd = it }.isSuccess
    }

    // The guest as the list knows it, with the live status and lock from this page.
    val guest: Guest? = listGuest?.let { g ->
        val st = status ?: return@let g
        g.copy(status = st.status, lock = st.lock.orEmpty(), uptime = st.uptime, name = st.name ?: g.name)
    }
    val title = guest?.let { "${it.vmid}  ${it.name}" } ?: vmid.toString()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenTopBar(title) {
                val g = guest
                if (g != null && server?.readOnly == false) {
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, stringResource(R.string.more_actions)) }
                        CtrlDropdownMenu(expanded = menu && !com.vknxworks.proxctrl.ui.components.LocalAppCovered.current, onDismissRequest = { menu = false }) {
                            CtrlMenuItem(
                                text = { Text(stringResource(R.string.clone)) },
                                leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                                enabled = !tracker.busy && c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_CLONE),
                                onClick = { menu = false; cloning = true },
                            )
                            if (!g.isTemplate) {
                                CtrlMenuItem(
                                    text = { Text(stringResource(R.string.template_convert)) },
                                    leadingIcon = { Icon(Icons.Outlined.Description, null) },
                                    enabled = !tracker.busy && g.isStopped && c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_ALLOCATE),
                                    onClick = { menu = false; templating = true },
                                )
                            }
                            if (overviewState.isClustered) {
                                CtrlMenuItem(
                                    text = { Text(stringResource(R.string.migrate)) },
                                    leadingIcon = { Icon(Icons.Outlined.MoveUp, null) },
                                    enabled = !tracker.busy && !g.isTemplate && migrateTargets.isNotEmpty() &&
                                        c.sessions.canWrite(ref.aclPath, com.vknxworks.proxctrl.data.cluster.ClusterApi.PRIV_MIGRATE),
                                    onClick = { menu = false; migrating = true },
                                )
                            }
                            // Deleting: only a stopped guest without protection, and only with VM.Allocate.
                            CtrlMenuItem(
                                text = {
                                    Column {
                                        val why = when {
                                            !c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_ALLOCATE) -> R.string.guest_delete_not_allowed
                                            !g.isStopped -> R.string.guest_delete_stop_first
                                            config?.isProtected == true -> R.string.guest_delete_protected
                                            else -> null
                                        }
                                        Text(stringResource(R.string.guest_delete), color = if (why == null && !tracker.busy) MaterialTheme.colorScheme.error else androidx.compose.ui.graphics.Color.Unspecified)
                                        if (why != null) Text(stringResource(why), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                leadingIcon = { Icon(Icons.Outlined.DeleteForever, null) },
                                enabled = !tracker.busy && g.isStopped && config?.isProtected != true &&
                                    c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_ALLOCATE),
                                onClick = { menu = false; deletePurge = true; deleteUnreferenced = false; deleting = true },
                            )
                        }
                    }
                }
            }
            TaskCard(tracker)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 24.dp),
            ) {
                val err = statusError
                if (access.error != null) {
                    ConnectionBanner()
                } else if (err != null) {
                    if (err is PveError.Server && guest == null) {
                        Text(
                            stringResource(R.string.guest_not_found, server?.name.orEmpty()),
                            modifier = Modifier.padding(Gutter),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        StaleBanner(statusAt, err, server?.host.orEmpty(), server?.auth) {
                            scope.launch { client?.let { cl -> runCatching { status = GuestApi.status(cl, ref); statusError = null } } }
                        }
                    }
                }
                if (guest == null && status == null) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                Header(guest, status, ref, list.tagColors)

                if (guest != null && !guest.isTemplate && server?.readOnly == false) {
                    PowerRow(
                        guest = guest,
                        runState = status?.runState,
                        allowed = c.sessions.canWrite(ref.aclPath, PowerAction.PRIV),
                        onAction = { pending = it },
                    )
                    if (status?.status == "running" && c.sessions.canWrite(ref.aclPath, "VM.Console")) {
                        CtrlSecondaryButton(
                            onClick = {
                                nav.navigate(
                                    ConsoleRoute(
                                        kind = ref.type.api,
                                        node = ref.node,
                                        vmid = ref.vmid,
                                        serial = if (ref.type == GuestType.QEMU) config?.serialConsole else null,
                                        title = "${guest.vmid} ${guest.name}".trim(),
                                    ),
                                )
                            },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter),
                        ) {
                            Icon(Icons.Outlined.Terminal, null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.open_console))
                        }
                    }
                }

                UsageGroup(guest, status, settings.diskWarnPercent)

                ProtectionGroup(
                    snapshots = snapshotCount,
                    lastBackup = lastBackup,
                    isTemplate = guest?.isTemplate == true,
                    onSnapshots = { nav.navigate(SnapshotsRoute(ref.node, ref.type.api, ref.vmid, guest?.name.orEmpty())) },
                    onBackups = { nav.navigate(BackupsRoute(ref.node, ref.type.api, ref.vmid, guest?.name.orEmpty())) },
                )

                DetailsGroup(ref, status, config, addresses, addressesFailed, osName)

                resources?.let { res ->
                    val writable = server?.readOnly == false && guest?.isTemplate != true
                    val canCpu = writable && c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_CPU)
                    val canMem = writable && c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_MEMORY)
                    ResourcesGroup(
                        type = ref.type,
                        res = res,
                        canEditHardware = (canCpu || canMem) && !tracker.busy,
                        canEditTags = server?.readOnly == false && c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_OPTIONS),
                        canResize = writable && !tracker.busy && c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_DISK),
                        onEdit = { editingResources = true },
                        onTags = { editingTags = true },
                        onResize = { growing = it },
                        // VMs move disks while running; containers must be stopped first.
                        canMove = writable && !tracker.busy && c.sessions.canWrite(ref.aclPath, CreateApi.PRIV_DISK) &&
                            (ref.type == GuestType.QEMU || guest?.isStopped == true),
                        onMove = { moving = it },
                        running = ref.type == GuestType.QEMU && guest?.isRunning == true,
                    )
                    if (ref.type == GuestType.LXC && guest?.isRunning == true && writable &&
                        c.sessions.canWrite(ref.aclPath, CreateApi.PRIV_DISK) && res.disks.any { it.movable() }
                    ) {
                        Text(
                            stringResource(R.string.move_lxc_stop_first),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = Gutter + 4.dp),
                        )
                    }
                }

                Group {
                    GroupRow(
                        title = stringResource(R.string.options_title_short),
                        icon = Icons.Outlined.Tune,
                        showChevron = true,
                        onClick = { nav.navigate(GuestOptionsRoute(ref.node, ref.type.api, ref.vmid, guest?.name.orEmpty())) },
                    )
                    // The guest agent's actions all change something, so the row is left out in read-only mode.
                    if (ref.type == GuestType.QEMU && guest?.isRunning == true && config?.agentEnabled == true && server?.readOnly == false) {
                        GroupRow(
                            title = stringResource(R.string.agent_row),
                            icon = Icons.Outlined.SupportAgent,
                            showChevron = true,
                            onClick = { nav.navigate(GuestAgentRoute(ref.node, ref.vmid, guest?.name.orEmpty())) },
                        )
                    }
                    if (ref.type == GuestType.QEMU && config?.hasCloudInit == true) {
                        GroupRow(
                            title = stringResource(R.string.ci_row),
                            icon = Icons.Outlined.CloudQueue,
                            showChevron = true,
                            onClick = { nav.navigate(CloudInitRoute(ref.node, ref.vmid, guest?.name.orEmpty())) },
                        )
                    }
                    GroupRow(
                        title = stringResource(R.string.guest_task_history),
                        icon = Icons.Outlined.History,
                        showChevron = true,
                        onClick = { nav.navigate(GuestTasksRoute(ref.node, ref.vmid, guest?.name.orEmpty())) },
                    )
                }

                NotesGroup(
                    notes = config?.description.orEmpty(),
                    canEdit = config != null && c.sessions.canWrite(ref.aclPath, NOTES_PRIV),
                    onEdit = { editingNotes = true },
                )

                GraphsGroup(rrd, timeframe, onTimeframe = { timeframe = it; rrd = emptyList() })
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 8.dp))
    }

    pending?.let { action ->
        val g = guest ?: return@let
        PowerConfirmDialog(
            action = action,
            name = "${g.vmid} ${g.name}",
            onDismiss = { pending = null },
            onConfirm = {
                pending = null
                val cl = client ?: return@PowerConfirmDialog
                scope.launch {
                    val result = cl.power(g, action)
                    val label = context.getString(action.label())
                    val e = result.error
                    val message =
                        if (e == null) context.getString(R.string.power_started, g.name.ifBlank { g.vmid.toString() }, label)
                        else if (e is PveError.NoAnswer) errorMessage(context, e, server?.host.orEmpty())
                        else context.getString(R.string.power_failed, label) + ": " + errorMessage(context, e, server?.host.orEmpty(), server?.auth)
                    // On its own: the new state doesn't wait until the message is gone.
                    messages.say(message)
                    // Pick up the new state quickly instead of waiting for the next poll.
                    repeat(3) {
                        delay(1_500)
                        runCatching { status = GuestApi.status(cl, ref) }
                    }
                    c.guests.refresh()
                }
            },
        )
    }

    fun afterChange(ok: Boolean) {
        configVersion++
        scope.launch { c.guests.refresh() }
    }

    resources?.let { res ->
        if (editingResources) {
            EditResourcesDialog(
                type = ref.type,
                res = res,
                running = guest?.isRunning == true,
                canCpu = c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_CPU),
                canMemory = c.sessions.canWrite(ref.aclPath, ResourcesApi.PRIV_MEMORY),
                onDismiss = { editingResources = false },
                onSave = { cores, mem, swap ->
                    editingResources = false
                    val cl = client ?: return@EditResourcesDialog
                    tracker.run(context.getString(R.string.res_task_edit), cl, server?.host.orEmpty(), server?.auth, ::afterChange) {
                        ResourcesApi.setCpuMemory(cl, ref, res, cores, mem, swap)
                        null
                    }
                },
            )
        }
        if (editingTags) {
            TagsDialog(
                initial = res.tags,
                colors = list.tagColors,
                onDismiss = { editingTags = false },
                onSave = { tags ->
                    editingTags = false
                    val cl = client ?: return@TagsDialog
                    tracker.run(context.getString(R.string.res_task_tags), cl, server?.host.orEmpty(), server?.auth, ::afterChange) {
                        ResourcesApi.setTags(cl, ref, tags, res.digest)
                        null
                    }
                },
            )
        }
        growing?.let { disk ->
            GrowDiskDialog(
                vmid = vmid,
                disk = disk,
                onDismiss = { growing = null },
                onGrow = { gib ->
                    growing = null
                    val cl = client ?: return@GrowDiskDialog
                    tracker.run(context.getString(R.string.res_task_grow, disk.key, gib), cl, server?.host.orEmpty(), server?.auth, ::afterChange) {
                        ResourcesApi.growDisk(cl, ref, disk, gib, res.digest)
                    }
                },
            )
        }
    }

    resources?.let { res ->
        moving?.let { disk ->
            MoveDiskDialog(
                ref = ref,
                disk = disk,
                hasSnapshots = (snapshotCount ?: 0) > 0,
                onDismiss = { moving = null },
                onMove = { choice ->
                    moving = null
                    val cl = client ?: return@MoveDiskDialog
                    tracker.run(context.getString(R.string.move_task, disk.key, choice.storage), cl, server?.host.orEmpty(), server?.auth, ::afterChange) {
                        when (ref.type) {
                            GuestType.QEMU -> CreateApi.moveVmDisk(cl, ref, disk.key, choice.storage, choice.format, choice.deleteSource, choice.bwLimitMiB, res.digest)
                            GuestType.LXC -> CreateApi.moveLxcVolume(cl, ref, disk.key, choice.storage, choice.deleteSource, choice.bwLimitMiB, res.digest)
                        }
                    }
                },
            )
        }
    }

    if (cloning) {
        val g = guest
        CloneDialog(
            ref = ref,
            sourceName = g?.name.orEmpty(),
            isTemplate = g?.isTemplate == true,
            onDismiss = { cloning = false },
            onClone = { newId, cloneName, full, storage ->
                cloning = false
                val cl = client ?: return@CloneDialog
                tracker.run(context.getString(R.string.clone_task, ref.vmid, newId), cl, server?.host.orEmpty(), server?.auth, ::afterChange) {
                    ResourcesApi.clone(cl, ref, newId, cloneName, full, storage)
                }
            },
        )
    }

    if (templating) {
        TypedConfirmDialog(
            title = stringResource(R.string.template_convert_title, guest?.name?.ifBlank { null } ?: vmid.toString()),
            body = stringResource(R.string.template_convert_body),
            expected = vmid.toString(),
            confirmLabel = stringResource(R.string.template_convert),
            icon = Icons.Outlined.Description,
            onDismiss = { templating = false },
            onConfirm = {
                templating = false
                val cl = client ?: return@TypedConfirmDialog
                tracker.run(context.getString(R.string.template_task, vmid), cl, server?.host.orEmpty(), server?.auth, ::afterChange) {
                    ResourcesApi.convertToTemplate(cl, ref)
                }
            },
        )
    }

    if (migrating) {
        val isRunning = guest?.isRunning == true
        MigrateDialog(
            label = guest?.name?.ifBlank { null } ?: vmid.toString(),
            type = ref.type,
            running = isRunning,
            targets = migrateTargets,
            onDismiss = { migrating = false },
            onMigrate = { target, withLocalDisks ->
                migrating = false
                val cl = client ?: return@MigrateDialog
                tracker.run(
                    context.getString(R.string.migrate_task, vmid, target),
                    cl,
                    server?.host.orEmpty(),
                    server?.auth,
                    onFinished = { ok ->
                        scope.launch { c.guests.refresh() }
                        // The guest now lives on another node, so this page's address is stale.
                        if (ok) {
                            android.widget.Toast.makeText(context, context.getString(R.string.migrate_done, vmid, target), android.widget.Toast.LENGTH_LONG).show()
                            nav.close(com.vknxworks.proxctrl.ui.nav.GuestRoute::class)
                        }
                    },
                ) {
                    com.vknxworks.proxctrl.data.cluster.ClusterApi.migrate(cl, ref, target, isRunning, withLocalDisks)
                }
            },
        )
    }

    if (deleting) {
        val label = guest?.name?.ifBlank { null } ?: vmid.toString()
        TypedConfirmDialog(
            title = stringResource(R.string.guest_delete_title, label),
            body = stringResource(if (ref.type == GuestType.LXC) R.string.guest_delete_body_lxc else R.string.guest_delete_body_vm, vmid),
            expected = vmid.toString(),
            confirmLabel = stringResource(R.string.guest_delete_confirm),
            icon = Icons.Outlined.DeleteForever,
            extra = {
                Column {
                    com.vknxworks.proxctrl.ui.components.GroupSwitch(
                        title = stringResource(R.string.guest_delete_purge),
                        subtitle = stringResource(R.string.guest_delete_purge_hint),
                        checked = deletePurge,
                        onChange = { deletePurge = it },
                    )
                    com.vknxworks.proxctrl.ui.components.GroupSwitch(
                        title = stringResource(R.string.guest_delete_unreferenced),
                        subtitle = stringResource(R.string.guest_delete_unreferenced_hint),
                        checked = deleteUnreferenced,
                        onChange = { deleteUnreferenced = it },
                    )
                }
            },
            onDismiss = { deleting = false },
            onConfirm = {
                deleting = false
                val cl = client ?: return@TypedConfirmDialog
                val purge = deletePurge
                val unreferenced = deleteUnreferenced
                tracker.run(
                    context.getString(R.string.guest_delete_task, vmid),
                    cl,
                    server?.host.orEmpty(),
                    server?.auth,
                    onFinished = { ok ->
                        scope.launch { c.guests.refresh() }
                        if (ok) {
                            // The guest is gone: its page has nothing left to show.
                            android.widget.Toast.makeText(context, context.getString(R.string.guest_deleted, vmid), android.widget.Toast.LENGTH_LONG).show()
                            nav.close(com.vknxworks.proxctrl.ui.nav.GuestRoute::class)
                        }
                    },
                ) {
                    ResourcesApi.destroy(cl, ref, purge, unreferenced)
                }
            },
        )
    }

    if (editingNotes) {
        NotesDialog(
            initial = config?.description.orEmpty(),
            onDismiss = { editingNotes = false },
            onSave = { text ->
                val cl = client ?: return@NotesDialog
                scope.launch {
                    try {
                        GuestApi.setNotes(cl, ref, text, config?.digest)
                        editingNotes = false
                        configVersion++
                        messages.say(context.getString(R.string.notes_saved))
                    } catch (e: PveError) {
                        editingNotes = false
                        val conflict = (e as? PveError.Server)?.detail?.contains("modified", ignoreCase = true) == true
                        messages.say(
                            if (conflict) context.getString(R.string.notes_conflict)
                            else errorMessage(context, e, server?.host.orEmpty(), server?.auth),
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun Header(guest: Guest?, status: GuestStatus?, ref: GuestRef, tagColors: com.vknxworks.proxctrl.data.guests.TagColors) {
    val state = status?.runState ?: guest?.status ?: "unknown"
    val hibernated = guest?.lock == "suspended" && state == "stopped"
    val stateLabel = when {
        hibernated -> stringResource(R.string.status_hibernated)
        state == "running" -> stringResource(R.string.status_running)
        state == "stopped" -> stringResource(R.string.status_stopped)
        state == "paused" || state == "suspended" -> stringResource(R.string.status_paused)
        else -> stringResource(R.string.status_unknown)
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)) {
        TitleAndValue({ m ->
            Row(m, verticalAlignment = Alignment.CenterVertically) {
                StatusDot(if (hibernated) "paused" else state, size = 12.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.guest_status_line, stateLabel, ref.node),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }) {
            if (state == "running" && status != null) {
                Text(stringResource(R.string.uptime_value, formatUptime(status.uptime)), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            stringResource(if (ref.type == GuestType.LXC) R.string.lxc else R.string.qemu) +
                if (guest?.isTemplate == true) "  ·  " + stringResource(R.string.template) else "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 22.dp),
        )
        if (!guest?.tags.isNullOrEmpty()) {
            Spacer(Modifier.height(8.dp))
            TagRow(guest!!.tags, tagColors)
        }
    }
}

@Composable
private fun PowerRow(guest: Guest, runState: String?, allowed: Boolean, onAction: (PowerAction) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)) {
        // With large text the words don't fit four in a row: each button as wide as its word, on as many rows as that takes.
        val large = LocalDensity.current.fontScale > 1.3f
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            PowerAction.BULK.forEach { action ->
                CtrlSecondaryButton(
                    onClick = { onAction(action) },
                    enabled = allowed && action.appliesTo(guest, runState),
                    modifier = (if (large) Modifier else Modifier.weight(1f)).heightIn(min = 56.dp),
                    contentPadding = PaddingValues(horizontal = if (large) 16.dp else 4.dp, vertical = 8.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(action.icon(), null, Modifier.size(20.dp))
                        Text(stringResource(action.label()), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (guest.type == GuestType.QEMU) {
                Box {
                    IconButton(onClick = { menu = true }, enabled = allowed) { Icon(Icons.Outlined.MoreVert, stringResource(R.string.more_actions)) }
                    CtrlDropdownMenu(expanded = menu && !com.vknxworks.proxctrl.ui.components.LocalAppCovered.current, onDismissRequest = { menu = false }) {
                        listOf(PowerAction.SUSPEND, PowerAction.RESUME, PowerAction.HIBERNATE).forEach { action ->
                            CtrlMenuItem(
                                text = { Text(stringResource(action.label())) },
                                leadingIcon = { Icon(action.icon(), null) },
                                enabled = action.appliesTo(guest, runState),
                                onClick = { menu = false; onAction(action) },
                            )
                        }
                    }
                }
            }
        }
        if (!allowed) {
            Text(
                stringResource(R.string.not_allowed_action),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun UsageGroup(guest: Guest?, status: GuestStatus?, diskWarn: Int) {
    val st = status ?: return
    val running = st.status == "running"
    val accent = MaterialTheme.colorScheme.primary
    val diskUsed: Long = if (guest?.type == GuestType.LXC) st.disk else guest?.disk ?: 0L
    val diskTotal: Long = if (guest?.type == GuestType.LXC) st.maxDisk else guest?.maxDisk?.takeIf { it > 0 } ?: st.maxDisk
    val diskFraction = if (diskUsed > 0 && diskTotal > 0) diskUsed.toDouble() / diskTotal else null
    Group(stringResource(R.string.group_overview)) {
        UsageLine(
            stringResource(R.string.label_cpu),
            if (running) stringResource(R.string.row_cpu_detail, percent(st.cpu), formatCores(st.cpus)) else stringResource(R.string.no_value),
            if (running) st.cpu else null,
            accent,
        )
        val memFraction = if (running && st.maxMem > 0) st.mem.toDouble() / st.maxMem else null
        UsageLine(
            stringResource(R.string.label_mem),
            if (running) stringResource(R.string.row_mem_detail, formatBytes(st.mem), formatBytes(st.maxMem)) else formatBytes(st.maxMem),
            memFraction,
            accent,
        )
        UsageLine(
            stringResource(R.string.label_disk),
            if (diskFraction != null) stringResource(R.string.row_disk_detail, formatBytes(diskUsed), formatBytes(diskTotal))
            else if (guest?.type == GuestType.QEMU) stringResource(R.string.row_disk_unknown) else formatBytes(diskTotal),
            diskFraction,
            usageColor(diskFraction, diskWarn, accent),
        )
    }
}

@Composable
private fun UsageLine(label: String, value: String, fraction: Double?, color: androidx.compose.ui.graphics.Color) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        TitleAndValue({ Text(label, it, style = MaterialTheme.typography.labelLarge) }, Alignment.Top) {
            Row {
                Text(value, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (fraction != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.percent, percent(fraction)), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        UsageBar(fraction, color, height = 6.dp)
    }
}

@Composable
private fun DetailsGroup(
    ref: GuestRef,
    status: GuestStatus?,
    config: GuestConfig?,
    addresses: List<GuestAddress>?,
    addressesFailed: Boolean,
    osName: String?,
) {
    val running = status?.status == "running"
    Group(stringResource(R.string.group_details)) {
        val ipText = when {
            !running -> stringResource(R.string.ip_not_running)
            addresses == null && addressesFailed && ref.type == GuestType.QEMU -> stringResource(R.string.ip_needs_agent)
            addresses == null -> "…"
            addresses.isEmpty() -> stringResource(R.string.ip_none_running)
            else -> addresses.joinToString("\n") { a -> "${a.iface}  ${a.address}${a.prefix?.let { "/$it" }.orEmpty()}" }
        }
        GroupRow(stringResource(R.string.row_ip_addresses), ipText)
        val os = osName ?: config?.osType
        if (!os.isNullOrBlank()) GroupRow(stringResource(R.string.row_os), os)
        config?.hostname?.let { GroupRow(stringResource(R.string.row_hostname), it) }
        GroupRow(
            stringResource(R.string.row_ha),
            if (status?.haManaged == true) status.haState ?: stringResource(R.string.status_unknown) else stringResource(R.string.ha_not_managed),
        )
        if (config != null) {
            GroupRow(stringResource(R.string.row_onboot), stringResource(if (config.onBoot) R.string.yes else R.string.no))
            val order = listOfNotNull(
                config.startOrder?.let { stringResource(R.string.start_order_value, it.toString()) } ?: stringResource(R.string.start_order_any),
                config.startUpDelay?.let { stringResource(R.string.start_up_delay, it) },
                config.startDownDelay?.let { stringResource(R.string.start_down_delay, it) },
            ).joinToString("\n")
            GroupRow(stringResource(R.string.row_start_order), order)
        }
        status?.lock?.takeIf { it.isNotBlank() }?.let { GroupRow(stringResource(R.string.row_lock), it) }
    }
}

@Composable
private fun ProtectionGroup(
    snapshots: Int?,
    lastBackup: Long?,
    isTemplate: Boolean,
    onSnapshots: () -> Unit,
    onBackups: () -> Unit,
) {
    Group(stringResource(R.string.group_protection)) {
        if (!isTemplate) {
            GroupRow(
                title = stringResource(R.string.snapshots),
                subtitle = when (snapshots) {
                    null -> "…"
                    0 -> stringResource(R.string.snapshots_none)
                    else -> pluralStringResource(R.plurals.snapshots_count, snapshots, snapshots)
                },
                icon = Icons.Outlined.PhotoCamera,
                showChevron = true,
                onClick = onSnapshots,
            )
        }
        GroupRow(
            title = stringResource(R.string.backups),
            subtitle = when (lastBackup) {
                null -> "…"
                0L -> stringResource(R.string.backups_none)
                else -> stringResource(R.string.backups_last, relativeTimeInline(lastBackup * 1000))
            },
            icon = Icons.Outlined.Inventory2,
            showChevron = true,
            onClick = onBackups,
        )
    }
}

@Composable
private fun NotesGroup(notes: String, canEdit: Boolean, onEdit: () -> Unit) {
    Group(stringResource(R.string.group_notes)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            if (notes.isBlank()) {
                Text(stringResource(R.string.notes_empty), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                MarkdownText(notes)
            }
            if (canEdit) {
                TextButton(onClick = onEdit, modifier = Modifier.align(Alignment.End)) {
                    Icon(Icons.Outlined.Edit, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(if (notes.isBlank()) R.string.notes_add else R.string.notes_edit))
                }
            }
        }
    }
}

@Composable
private fun NotesDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    var saving by remember { mutableStateOf(false) }
    CtrlDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.notes_edit)) },
        text = {
            CtrlTextField(
                value = text,
                onValueChange = { text = it },
                minLines = 6,
                maxLines = 14,
                supportingText = { Text(stringResource(R.string.notes_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { saving = true; onSave(text) }, enabled = !saving && text != initial) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun PowerConfirmDialog(action: PowerAction, name: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    // Shut down, stop, reboot and the rest: no other app's floating window over the confirmation.
    ShieldScreen(sensitiveData = false)
    val (title, body) = when (action) {
        PowerAction.START -> R.string.confirm_start_title to null
        PowerAction.SHUTDOWN -> R.string.confirm_shutdown_title to R.string.confirm_shutdown_body
        PowerAction.REBOOT -> R.string.confirm_reboot_title to R.string.confirm_reboot_body
        PowerAction.STOP -> R.string.confirm_stop_title to R.string.confirm_stop_body
        PowerAction.SUSPEND -> R.string.confirm_suspend_title to R.string.confirm_suspend_body
        PowerAction.RESUME -> R.string.confirm_resume_title to null
        PowerAction.HIBERNATE -> R.string.confirm_hibernate_title to R.string.confirm_hibernate_body
    }
    val danger = action == PowerAction.STOP
    CtrlDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(action.icon(), null, tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) },
        title = { Text(stringResource(title, name)) },
        text = if (body != null) {
            { Text(stringResource(body), color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            null
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(action.label()), color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun GraphsGroup(rrd: List<RrdPoint>, timeframe: Timeframe, onTimeframe: (Timeframe) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)) {
        Text(
            stringResource(R.string.group_graphs),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                Timeframe.HOUR to R.string.tf_hour,
                Timeframe.DAY to R.string.tf_day,
                Timeframe.WEEK to R.string.tf_week,
                Timeframe.MONTH to R.string.tf_month,
                Timeframe.YEAR to R.string.tf_year,
            ).forEach { (tf, label) ->
                FilterChip(selected = tf == timeframe, onClick = { onTimeframe(tf) }, label = { Text(stringResource(label)) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (rrd.isEmpty()) {
            Text(stringResource(R.string.chart_no_data), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
        } else {
            val times = rrd.map { it.time }
            fun col(key: String, scale: Double = 1.0) = rrd.map { p -> p.values[key]?.let { it * scale } }
            // "%s/s" in the user's language, filled with a byte size.
            val rateTemplate = stringResource(R.string.per_second, "%s")
            val rate: (Double) -> String = { v -> rateTemplate.replace("%s", formatBytes(v.toLong())) }
            val maxMem = rrd.mapNotNull { it.values["maxmem"] }.maxOrNull()

            ChartCard(stringResource(R.string.chart_cpu)) {
                LineChart(times, listOf(ChartSeries(stringResource(R.string.series_cpu), col("cpu", 100.0))), format = { "${it.toInt()}%" }, yMax = 100.0)
            }
            ChartCard(stringResource(R.string.chart_memory)) {
                LineChart(times, listOf(ChartSeries(stringResource(R.string.series_used), col("mem"))), format = { formatBytes(it.toLong()) }, yMax = maxMem)
            }
            ChartCard(stringResource(R.string.chart_network)) {
                LineChart(
                    times,
                    listOf(ChartSeries(stringResource(R.string.series_in), col("netin")), ChartSeries(stringResource(R.string.series_out), col("netout"))),
                    format = rate,
                )
            }
            ChartCard(stringResource(R.string.chart_disk_io)) {
                LineChart(
                    times,
                    listOf(ChartSeries(stringResource(R.string.series_read), col("diskread")), ChartSeries(stringResource(R.string.series_write), col("diskwrite"))),
                    format = rate,
                )
            }
        }
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        border = androidx.compose.foundation.BorderStroke(1.dp, com.vknxworks.proxctrl.ui.theme.CtrlColors.Outline),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            com.vknxworks.proxctrl.ui.components.CtrlSectionLabel(title)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
