package com.vknxworks.proxctrl.data.api

import com.vknxworks.proxctrl.data.server.AuthMethod
import com.vknxworks.proxctrl.data.server.Server
import com.vknxworks.proxctrl.data.server.ServerSecrets
import com.vknxworks.proxctrl.data.server.Tls
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager

/** Lenient JSON for Proxmox responses: unknown fields ignored, nulls fall back to defaults. */
val PveJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
}

/**
 * OkHttp client for one server: normal certificate checks, or only the pinned certificate when the
 * user confirmed a self-signed one (never "trust all").
 */
fun httpFor(base: OkHttpClient, host: String, certPin: String): OkHttpClient {
    if (certPin.isBlank()) return base
    val tm = Tls.PinnedTrustManager(certPin, Tls.systemTrustManager())
    val ctx = SSLContext.getInstance("TLS").apply { init(null, arrayOf<TrustManager>(tm), null) }
    return base.newBuilder()
        .sslSocketFactory(ctx.socketFactory, tm)
        .hostnameVerifier(Tls.pinnedHostnameVerifier(certPin, host))
        .build()
}

/**
 * Proxmox VE REST client (https://<host>:8006/api2/json). Signs requests with the API token, or with
 * the PVEAuthCookie ticket plus CSRFPreventionToken on writes. Tickets last two hours: they are renewed
 * after an hour, and re-created from the saved password when needed (accounts with two-factor sign-in
 * have to sign in again instead).
 */
class PveClient(
    val server: Server,
    base: OkHttpClient,
    private val initialSecrets: ServerSecrets,
    /**
     * Whether the server is in read-only mode right now. Read on every request (not copied from
     * [server] once), so switching read-only on also stops clients a screen is still holding.
     */
    private val isReadOnly: () -> Boolean = { server.readOnly },
    /** Called when a ticket is renewed, so it can be saved (encrypted). */
    private val onSecretsChanged: (ServerSecrets) -> Unit = {},
    /**
     * When set, the saved login is read (and decrypted with the Android Keystore) the first time it's
     * needed, instead of using [initialSecrets]. That first use is a request, which never runs on the
     * main thread, so building a client costs nothing at app start.
     */
    private val loadSecrets: (() -> ServerSecrets)? = null,
    /** Whether the server refused the saved login: then it isn't sent again by itself. Null while setting up, where you type one. */
    private val signIn: SignIns.SignIn? = null,
    /** The server answered a request, or refused the sign-in for it. */
    private val onAnswer: () -> Unit = {},
) {
    /** Built on first use: setting up TLS for a pinned certificate is slow, and requests run off the main thread. */
    val http: OkHttpClient by lazy { httpFor(base, server.host, server.certPin) }
    private val apiBase: HttpUrl = "${server.url}/api2/json".toHttpUrl()
    private val ticketLock = Mutex()

    @Volatile
    private var loadedSecrets: ServerSecrets? = if (loadSecrets == null) initialSecrets else null
    private val secretsLock = Any()

    var secrets: ServerSecrets
        get() = loadedSecrets ?: synchronized(secretsLock) {
            loadedSecrets ?: (loadSecrets?.invoke() ?: initialSecrets)
                // Not kept when the secure storage only didn't answer: the next request asks again.
                .also { if (!it.busy) loadedSecrets = it }
        }
        private set(value) {
            loadedSecrets = value
        }

    fun url(path: String, query: Map<String, String> = emptyMap()): HttpUrl {
        val b = apiBase.newBuilder()
        // "%2F" inside one part of the path is a slash that belongs to that part (a network like 10.0.0.0/8 in an IP set).
        path.trim('/').split('/').filter { it.isNotEmpty() }.forEach { b.addPathSegment(it.replace("%2F", "/")) }
        query.forEach { (k, v) -> b.addQueryParameter(k, v) }
        return b.build()
    }

    suspend fun get(path: String, query: Map<String, String> = emptyMap()): JsonElement = call("GET", path, query, emptyList())
    suspend fun post(path: String, params: Map<String, String> = emptyMap()): JsonElement = call("POST", path, emptyMap(), params.toList())
    suspend fun put(path: String, params: Map<String, String> = emptyMap()): JsonElement = call("PUT", path, emptyMap(), params.toList())
    suspend fun delete(path: String, query: Map<String, String> = emptyMap()): JsonElement = call("DELETE", path, query, emptyList())

    /**
     * POST with form fields that may repeat. Proxmox reads a field sent several times as a list, which
     * is how list parameters (a command and its arguments, a list of paths) are sent in a form.
     */
    suspend fun postForm(path: String, fields: List<Pair<String, String>>): JsonElement = call("POST", path, emptyMap(), fields)

    /** PUT with form fields that may repeat; see [postForm]. */
    suspend fun putForm(path: String, fields: List<Pair<String, String>>): JsonElement = call("PUT", path, emptyMap(), fields)

    /**
     * POSTs a multipart [body] (file uploads such as ISO images). Same checks as every other change:
     * read-only mode, the app lock, and a fresh ticket.
     *
     * Leaving the screen cancels the coroutine, and that really stops the upload: the request is cancelled
     * (its connection closed), so Proxmox never gets a whole file and stores nothing. A plain blocking
     * `execute()` would carry on streaming in the background. Sending gives up after [UPLOAD_STALL_SECONDS]
     * without any progress; waiting for the answer has no limit, because Proxmox only answers once it has
     * received and checked the whole file.
     */
    suspend fun postMultipart(path: String, body: okhttp3.RequestBody): JsonElement {
        if (isReadOnly()) throw PveError.ReadOnly()
        if (!WriteGuard.check()) throw PveError.Cancelled()
        if (server.auth == AuthMethod.TICKET) ensureFreshTicket()
        return withToken(writes = true) { upload(path, body) }
    }

    private suspend fun upload(path: String, body: okhttp3.RequestBody): JsonElement {
        // Off the main thread: the saved login may need the Keystore, and the client sets up TLS on first use.
        val whole = Whole(body)
        val call = withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url(path)).post(Once(whole)).also { authorize(it, "POST") }.build()
            val uploadHttp = http.forChanges().newBuilder()
                .readTimeout(0, java.util.concurrent.TimeUnit.MILLISECONDS)
                .writeTimeout(UPLOAD_STALL_SECONDS, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            uploadHttp.newCall(request)
        }
        return try {
            suspendCancellableCoroutine<JsonElement> { cont ->
                cont.invokeOnCancellation { call.cancel() }
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        // Ignored when the coroutine was already cancelled.
                        cont.resumeWithException(e)
                    }

                    override fun onResponse(call: Call, response: Response) {
                        val result = runCatching { response.use { parse(it) } }
                        result.fold({ cont.resume(it) }, { cont.resumeWithException(it) })
                    }
                })
            }
        } catch (e: IOException) {
            // Also a connection that breaks while the answer is read: always a PveError, never a crash.
            // Broken off before the end of the file, Proxmox stores nothing: that one simply failed.
            throw if (whole.written && e !is PveError) PveError.NoAnswer(e) else PveError.fromIo(e)
        }
    }

    /** An upload that knows whether it was sent to its end. */
    private class Whole(private val body: okhttp3.RequestBody) : okhttp3.RequestBody() {
        @Volatile var written = false
            private set

        override fun contentType() = body.contentType()
        override fun contentLength() = body.contentLength()
        override fun writeTo(sink: okio.BufferedSink) {
            body.writeTo(sink)
            written = true
        }
    }

    suspend fun <T> get(path: String, strategy: DeserializationStrategy<T>, query: Map<String, String> = emptyMap()): T {
        val data = get(path, query)
        // An answer of an unexpected shape is an error the screens show, not a crash.
        return try {
            PveJson.decodeFromJsonElement(strategy, data)
        } catch (e: IllegalArgumentException) {
            throw PveError.NotProxmox(null)
        }
    }

    private suspend fun call(method: String, path: String, query: Map<String, String>, params: List<Pair<String, String>>): JsonElement {
        // Read-only mode is enforced here, for every request that could change something (power
        // actions, notes, consoles and anything added later), not only by hiding buttons.
        if (method != "GET" && isReadOnly()) throw PveError.ReadOnly()
        if (method != "GET" && !WriteGuard.check()) throw PveError.Cancelled()
        if (server.auth == AuthMethod.TOKEN) return withToken(writes = method != "GET") { execute(method, path, query, params) }
        ensureFreshTicket()
        val ticket = secrets.ticket
        return try {
            execute(method, path, query, params)
        } catch (e: PveError.Unauthorized) {
            // A ticket can be revoked or expire early (e.g. the node rebooted with a new auth key): sign in once more.
            endedTicket = ticket
            relogin(ticket)
            execute(method, path, query, params)
        }
    }

    /** Sends something signed with the API token, unless the server refused that before. */
    private suspend fun <T> withToken(writes: Boolean, request: suspend () -> T): T =
        if (signIn == null || server.auth != AuthMethod.TOKEN) request()
        else signIn.send({ PveError.Unauthorized(null) }, { it is PveError.Unauthorized }, writes, first, request)

    /** A page asks for several things at once: this small question goes first when nothing is known about the token. */
    private val first = SignIns.First({ it is PveError.Unreachable }) { execute("GET", "/version", emptyMap(), emptyList()) }

    private suspend fun execute(method: String, path: String, query: Map<String, String>, params: List<Pair<String, String>>): JsonElement =
        withContext(Dispatchers.IO) {
            // Everything that changes something goes out once, a deletion as well: a second one would answer that it isn't there.
            val once = when (method) {
                "GET" -> null
                "DELETE" -> Once()
                else -> Once(FormBody.Builder().apply { params.forEach { (k, v) -> add(k, v) } }.build())
            }
            val request = Request.Builder().url(url(path, query)).method(method, once).also { authorize(it, method) }.build()
            try {
                (if (once != null) http.forChanges() else http).newCall(request).execute().use { parse(it) }.also { onAnswer() }
            } catch (e: IOException) {
                if (e is PveError.Unauthorized) onAnswer()
                // Also a connection that breaks while the answer is read: always a PveError, never a crash.
                throw if (once?.sent == true && e !is PveError) PveError.NoAnswer(e) else PveError.fromIo(e)
            }
        }

    private fun authorize(b: Request.Builder, method: String) {
        val s = secrets
        when (server.auth) {
            AuthMethod.TOKEN -> {
                if (s.tokenSecret.isEmpty() && "token" in s.unreadable) throw PveError.LoginLost(s.busy)
                b.header("Authorization", "PVEAPIToken=${server.tokenId}=${s.tokenSecret}")
            }
            AuthMethod.TICKET -> {
                b.header("Cookie", "PVEAuthCookie=${s.ticket}")
                if (method != "GET") b.header("CSRFPreventionToken", s.csrf)
            }
        }
    }

    /**
     * Headers that sign a WebSocket upgrade (consoles). WebSockets are always opened with GET, so no
     * CSRF token is needed; a ticket is renewed first if it's getting old.
     */
    suspend fun webSocketHeaders(): Map<String, String> {
        if (server.auth == AuthMethod.TICKET) ensureFreshTicket()
        if (server.auth == AuthMethod.TOKEN && signIn?.isRefused == true) throw PveError.Unauthorized(null)
        val s = secrets
        return when (server.auth) {
            AuthMethod.TOKEN -> if (s.tokenSecret.isEmpty() && "token" in s.unreadable) throw PveError.LoginLost(s.busy) else mapOf("Authorization" to "PVEAPIToken=${server.tokenId}=${s.tokenSecret}")
            AuthMethod.TICKET -> mapOf("Cookie" to "PVEAuthCookie=${s.ticket}")
        }
    }

    // --- Tickets ---

    /** The last ticket the server refused: not sent again, only the password can help. */
    @Volatile
    private var endedTicket: String? = null

    private suspend fun ensureFreshTicket() {
        fun ended(s: ServerSecrets) = s.ticket.isEmpty() || s.ticket == endedTicket
        fun age(s: ServerSecrets) = System.currentTimeMillis() - s.ticketIssuedAt
        if (!ended(secrets) && age(secrets) < RENEW_AFTER_MS) return
        ticketLock.withLock {
            val s = secrets
            if (!ended(s) && age(s) < RENEW_AFTER_MS) return
            if (!ended(s) && age(s) < TICKET_LIFETIME_MS) {
                // A valid ticket can be exchanged for a new one by sending it as the password.
                val renewed = try {
                    Auth.requestTicket(http, server.url, server.username, s.ticket)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (e is PveError.Unauthorized) endedTicket = s.ticket
                    null
                }
                if (renewed != null && renewed.needTfa == 0 && renewed.ticket.isNotEmpty()) {
                    store(renewed)
                    return
                }
            }
            reloginLocked()
        }
    }

    /** Unless another request already got a new ticket while this one waited. */
    private suspend fun relogin(ended: String) = ticketLock.withLock { if (secrets.ticket == ended) reloginLocked() }

    private suspend fun reloginLocked() {
        val s = secrets
        if (!server.usesTfa && s.password.isEmpty() && "password" in s.unreadable) throw PveError.LoginLost(s.busy)
        if (server.usesTfa || s.password.isEmpty()) throw PveError.NeedsSignIn()
        val ask = suspend { Auth.requestTicket(http, server.url, server.username, s.password) }
        val res = if (signIn == null) ask() else signIn.send({ PveError.Unauthorized(null) }, { it is PveError.Unauthorized }, request = ask)
        if (res.needTfa != 0 || res.ticket.isEmpty()) throw PveError.NeedsSignIn()
        store(res)
    }

    private fun store(res: TicketResponse) {
        val updated = secrets.copy(ticket = res.ticket, csrf = res.csrf, ticketIssuedAt = System.currentTimeMillis())
        secrets = updated
        onSecretsChanged(updated)
    }

    companion object {
        /** Proxmox tickets are valid for 2 hours; renew well before that. */
        const val TICKET_LIFETIME_MS = 2 * 60 * 60 * 1000L
        const val RENEW_AFTER_MS = 60 * 60 * 1000L

        /** An upload that sends nothing for this long is given up (the connection has stalled). */
        const val UPLOAD_STALL_SECONDS = 60L

        /** Reads a Proxmox response: the `data` member on success, a [PveError] otherwise. */
        fun parse(response: Response): JsonElement {
            val text = response.body?.string().orEmpty()
            // Proxmox puts its error text in the JSON "message" member and in the HTTP status line
            // ("Permission check failed (…)"); the status line is lost through HTTP/2 proxies.
            val reason = messageFrom(text) ?: response.message.takeIf { it.isNotBlank() }
            if (!response.isSuccessful) {
                val detail = reason ?: errorsFrom(text)
                throw when (response.code) {
                    401 -> if (isProxmoxs(response, text)) PveError.Unauthorized(detail) else PveError.NotProxmox(detail)
                    403 -> PveError.Forbidden(detail)
                    else -> {
                        val json = runCatching { PveJson.parseToJsonElement(text) }.getOrNull()
                        if (json == null && text.isNotBlank()) PveError.NotProxmox(detail) else PveError.Server(response.code, errorsFrom(text) ?: detail)
                    }
                }
            }
            val root = runCatching { PveJson.parseToJsonElement(text) }.getOrNull() as? JsonObject
                ?: throw PveError.NotProxmox(reason)
            return root["data"] ?: JsonNull
        }

        /**
         * Whether Proxmox itself said no to the sign-in: it answers with nothing or with a JSON object, and never sends this
         * header (pve-http-server, AnyEvent.pm). Anything else is a login page or a proxy on the way.
         */
        private fun isProxmoxs(response: Response, text: String): Boolean = response.header("WWW-Authenticate") == null &&
            (text.isBlank() || runCatching { PveJson.parseToJsonElement(text) }.getOrNull() is JsonObject)

        private fun messageFrom(text: String): String? = runCatching {
            (PveJson.parseToJsonElement(text).jsonObject["message"] as? kotlinx.serialization.json.JsonPrimitive)?.content
        }.getOrNull()?.trim()?.takeIf { it.isNotBlank() }

        /** Parameter errors come back as {"errors": {"field": "message"}}. */
        private fun errorsFrom(text: String): String? = runCatching {
            PveJson.parseToJsonElement(text).jsonObject["errors"]?.jsonObject
                ?.entries?.joinToString("; ") { (k, v) -> "$k: ${v.toString().trim('"')}" }
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }
}
