package com.vknxworks.proxctrl.data.api

import com.vknxworks.proxctrl.data.server.AuthMethod
import com.vknxworks.proxctrl.data.server.Server
import com.vknxworks.proxctrl.data.server.ServerSecrets
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test

/** Only what Proxmox itself answers says something about the saved sign-in. Nothing goes on the network. */
class OwnAnswerTest {
    private var kept = emptySet<String>()
    private val asked = mutableListOf<String>()
    /** Another answer to the small request that goes first. */
    private var first: Triple<Int, String, String>? = null
    private var answer = Triple(200, "", "{\"data\":[]}")

    private val http = OkHttpClient.Builder().addInterceptor { chain ->
        val path = chain.request().url.encodedPath.removePrefix("/api2/json")
        val (code, header, body) = if (path == "/version") first ?: answer else answer
        asked += path
        Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("authentication failure")
            .apply { if (header.isNotEmpty()) header("WWW-Authenticate", header) }.body(body.toResponseBody("text/html".toMediaType())).build()
    }.build()
    private fun client() = PveClient(
        Server(id = "s1", name = "pve", url = "https://pve.example.org:8006", auth = AuthMethod.TOKEN, tokenId = "root@pam!app"),
        http, ServerSecrets(tokenSecret = "made-up"), signIn = SignIns({ kept }, { kept = it }).of("s1"),
    )

    private fun ask(client: PveClient): String = runBlocking {
        runCatching { client.get("/nodes") }.fold({ "ok" }, { it.javaClass.simpleName })
    }

    @Test fun aPageInBetweenDoesNotStopTheChecks() {
        val client = client()
        for (page in listOf(
            Triple(401, "", "<html>Sign in to continue</html>"), Triple(401, "", "Unauthorized"), Triple(401, "", "\"login\""),
            Triple(401, "Basic realm=\"home\"", ""), Triple(401, "Bearer", "{\"error\":\"login\"}"),
        )) {
            answer = page
            repeat(2) { assertEquals("NotProxmox", ask(client)) }
            assertEquals(emptySet<String>(), kept)
            answer = Triple(200, "", "{\"data\":[]}")
            assertEquals("ok", ask(client))
        }
    }

    /** A token that may not read the small one, or a server that doesn't know it: that is an answer, and the page goes on. */
    @Test fun aNoToTheSmallRequestIsAnAnswer() {
        for (code in listOf(403, 404, 500, 501)) {
            first = Triple(code, "", "{\"data\":null}")
            asked.clear()
            val client = client()
            repeat(3) { assertEquals("ok", ask(client)) }
            assertEquals(listOf("/version", "/nodes", "/nodes", "/nodes"), asked)
            assertEquals(emptySet<String>(), kept)
        }
    }

    @Test fun proxmoxsOwnNoIsNotAskedAgain() {
        for (own in listOf("", "{\"data\":null}", "{\"data\":null,\"message\":\"no such token\"}")) {
            kept = emptySet()
            asked.clear()
            val client = client()
            answer = Triple(401, "", own)
            repeat(3) { assertEquals("Unauthorized", ask(client)) }
            assertEquals(listOf("/version"), asked)
            assertEquals(setOf("s1"), kept)
        }
    }

    /** What takes "can't reach" away: an answer and a refusal, not a page in between and not silence. */
    @Test fun whatCountsAsAnAnswer() {
        var heard = 0
        val server = Server(id = "s1", name = "pve", url = "https://pve.example.org:8006", auth = AuthMethod.TOKEN, tokenId = "root@pam!app")
        fun with(http: OkHttpClient) = PveClient(server, http, ServerSecrets(tokenSecret = "made-up"), onAnswer = { heard++ })
        assertEquals("ok", ask(with(http)))
        assertEquals(1, heard)
        answer = Triple(401, "", "")
        assertEquals("Unauthorized", ask(with(http)))
        assertEquals(2, heard)
        answer = Triple(401, "", "<html>Sign in to continue</html>")
        assertEquals("NotProxmox", ask(with(http)))
        val silent = OkHttpClient.Builder().addInterceptor { throw java.net.ConnectException("made up") }.build()
        assertEquals("Unreachable", ask(with(silent)))
        assertEquals(2, heard)
    }
}
