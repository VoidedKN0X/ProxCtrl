package com.vknxworks.proxctrl.data.server

import com.vknxworks.proxctrl.data.api.LookAgain
import com.vknxworks.proxctrl.data.api.Permissions
import com.vknxworks.proxctrl.data.api.PveClient
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.data.api.PveVersion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.UUID
import com.vknxworks.proxctrl.data.api.SignIns

/** The active server and its API client. */
class ActiveServer(val server: Server, val client: PveClient)

/** What the signed-in user or token may do, and the Proxmox version, for the active server. */
data class Access(
    val permissions: Permissions = Permissions.NONE,
    val version: PveVersion? = null,
    val loading: Boolean = true,
    val error: PveError? = null,
)

/**
 * Keeps the list of servers, which one is active, an API client for it and what it's allowed to do.
 * Switching servers rebuilds the client; any change to a server (certificate, read-only) does too.
 */
class Sessions(
    private val store: ServerStore,
    private val baseHttp: OkHttpClient,
    private val scope: CoroutineScope,
    private val signIns: SignIns,
    initiallyLocked: Boolean = false,
) {
    val servers: StateFlow<List<Server>> = store.servers

    /** True while the app is locked and the logins are sealed: no client exists until the next unlock. */
    private val locked = MutableStateFlow(initiallyLocked)

    fun setLocked(value: Boolean) {
        locked.value = value
    }

    /** Bumped when secrets change outside the client (signing in again), so the client is rebuilt. */
    private val revision = MutableStateFlow(0)

    /**
     * The client made for the first value of [active]. The flow below hands out this same object for its
     * first result when nothing changed in between, so the client isn't built twice at start and the
     * access check doesn't run twice.
     */
    private val initialActive: ActiveServer? =
        if (initiallyLocked) null else store.servers.value.firstOrNull { it.id == store.activeId.value }?.let { ActiveServer(it, clientFor(it)) }

    @Volatile
    private var initialUnused: ActiveServer? = initialActive

    val active: StateFlow<ActiveServer?> = combine(store.servers, store.activeId, revision, locked) { list, id, rev, isLocked ->
        (if (isLocked) null else list.firstOrNull { it.id == id }) to rev
    }
        .distinctUntilChanged()
        .map { (server, rev) ->
            val first = initialUnused
            initialUnused = null
            if (first != null && rev == 0 && server != null && first.server == server) first
            else server?.let { ActiveServer(it, clientFor(it)) }
        }
        .stateIn(scope, SharingStarted.Eagerly, initialActive)

    private val _access = MutableStateFlow(Access())
    val access: StateFlow<Access> = _access.asStateFlow()
    private var accessJob: Job? = null

    /** Counts how often the active server could be used again after an error: the pages on screen then ask at once. */
    private val _usableAgain = MutableStateFlow(0)
    val usableAgain: StateFlow<Int> = _usableAgain.asStateFlow()

    @Volatile
    private var hadError = false

    /** Retry was tapped: a login the active server refused may be sent once more. */
    fun tryAgain() {
        active.value?.server?.id?.let(signIns::tryAgain)
    }

    /**
     * The app was opened: an error from before is looked at again. Android can have started the program hours ago for a
     * background check, when there was no connection.
     */
    fun newStart() {
        signIns.newStart()
        if (_access.value.error != null) refreshAccess()
    }

    /** The active server answered a request: "can't reach" from before isn't true any more. */
    private fun heard(id: String) {
        if (!unreachable(id)) return
        // Answers come on several threads at once; one after the other, the second sees that the first already looks.
        scope.launch(Dispatchers.Main) { lookAgain.heard(unreachable(id)) { refreshAccess() } }
    }

    private val lookAgain = LookAgain()

    init {
        signIns.onAccepted = { id -> if (id == active.value?.server?.id && _access.value.error is PveError.Unauthorized) refreshAccess() }
        scope.launch {
            active.collect { refreshAccess() }
        }
    }

    private fun unreachable(id: String) = id == active.value?.server?.id && _access.value.error is PveError.Unreachable

    fun clientFor(server: Server): PveClient =
        PveClient(
            server,
            baseHttp,
            ServerSecrets(),
            // The saved setting, not this copy of the server: a client made before read-only was
            // switched on must not keep writing.
            isReadOnly = { store.servers.value.firstOrNull { it.id == server.id }?.readOnly ?: server.readOnly },
            // Not saved (the phone's secure storage failed, or locked): what was saved before stays, and this client goes on.
            onSecretsChanged = { updated -> runCatching { store.renewSecrets(server.id, updated) } },
            // Read (decrypted) on the client's first request, not here: this runs on the main thread at app start.
            loadSecrets = { store.secrets(server.id, wait = true) },
            signIn = signIns.of(server.id),
            onAnswer = { heard(server.id) },
        )

    /** Reloads permissions and version of the active server. */
    fun refreshAccess() {
        accessJob?.cancel()
        val current = active.value
        if (current == null) {
            _access.value = Access(loading = false)
            return
        }
        _access.value = _access.value.copy(loading = true, error = null)
        accessJob = scope.launch {
            try {
                val version = current.client.get("/version", PveVersion.serializer())
                val perms = Permissions.parse(current.client.get("/access/permissions"))
                if (version.version.isNotBlank() && version.version != current.server.pveVersion) {
                    store.update(current.server.id) { it.copy(pveVersion = version.version) }
                }
                _access.value = Access(perms, version, loading = false)
                if (hadError) {
                    hadError = false
                    _usableAgain.value++
                }
            } catch (e: PveError) {
                hadError = true
                _access.value = _access.value.copy(loading = false, error = e)
            }
        }
    }

    /** True when the active server allows [priv] on [path] and isn't in read-only mode. */
    fun canWrite(path: String, priv: String): Boolean {
        val server = active.value?.server ?: return false
        return !server.readOnly && access.value.permissions.has(path, priv)
    }

    fun add(server: Server, secrets: ServerSecrets): Server {
        val saved = if (server.id.isBlank()) server.copy(id = UUID.randomUUID().toString()) else server
        store.saveSecrets(saved.id, secrets)
        signIns.savedAnew(saved.id)
        store.save(saved)
        store.setActive(saved.id)
        // Editing a server can leave its settings unchanged but its secrets new: rebuild the client either way.
        revision.value++
        return saved
    }

    fun switchTo(id: String) = store.setActive(id)

    fun remove(id: String): Boolean {
        val gone = store.remove(id)
        signIns.savedAnew(id)
        return gone
    }

    fun setReadOnly(id: String, readOnly: Boolean) = store.update(id) { it.copy(readOnly = readOnly) }

    /** Saves a new password session for a server whose ticket expired (after signing in again). */
    fun updateSecrets(id: String, secrets: ServerSecrets) {
        store.saveSecrets(id, secrets)
        signIns.savedAnew(id)
        // Rebuild the client so it picks up the new ticket; that also reloads permissions.
        revision.value++
    }

    fun updatePin(id: String, pin: String) = store.update(id) { it.copy(certPin = pin) }
}
