package com.vknxworks.proxctrl.data

import com.vknxworks.proxctrl.data.api.Auth
import com.vknxworks.proxctrl.data.api.PveClient
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.data.server.AuthMethod
import com.vknxworks.proxctrl.data.server.Server
import com.vknxworks.proxctrl.data.server.ServerSecrets
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/** A stand-in Proxmox (this computer only) that takes a change and hangs up without an answer: it must have come once. */
class OnceTest {
    private val taken = CopyOnWriteArrayList<String>()

    @Test fun everyChangeWithoutAnAnswerGoesOutOnce() {
        ServerSocket(0, 20, InetAddress.getLoopbackAddress()).use { listener ->
            thread(isDaemon = true) {
                runCatching {
                    while (true) {
                        val s = listener.accept()
                        thread(isDaemon = true) { runCatching { s.use(::serve) } }
                    }
                }
            }
            val server = Server(id = "s1", name = "Home", url = "http://127.0.0.1:${listener.localPort}", auth = AuthMethod.TOKEN, tokenId = "proxctrl@pve!phone")
            val client = PveClient(server, OkHttpClient(), ServerSecrets(tokenSecret = "made-up"))
            val changes = mapOf<String, suspend () -> Unit>(
                "POST exec" to { client.postForm("/exec", listOf("command" to "uptime")) },
                "POST reboot" to { client.post("/reboot") },
                "PUT config" to { client.put("/config", mapOf("cores" to "2")) },
                "DELETE snapshot" to { client.delete("/snapshot") },
                "POST upload" to { client.postMultipart("/upload", "made-up file".toRequestBody()) },
            )
            runBlocking {
                for ((name, change) in changes) {
                    // Answered first: the connection is kept, which is when the library repeats a request.
                    client.get("/version")
                    val e = runCatching { change() }.exceptionOrNull()
                    assertTrue("$name: $e", e is PveError.NoAnswer)
                }
            }
            assertEquals(changes.keys.toList(), taken)
        }
    }

    /** Many servers end a kept connection after a few idle seconds without a word: a change must not get lost on it. */
    @Test fun aChangeDoesNotGoOutOnAConnectionTheServerHasEnded() {
        ServerSocket(0, 20, InetAddress.getLoopbackAddress()).use { listener ->
            thread(isDaemon = true) { runCatching { while (true) listener.accept().use { serve(it, one = true) } } }
            val http = OkHttpClient()
            val url = "http://127.0.0.1:${listener.localPort}"
            val client = PveClient(Server(id = "s1", name = "Home", url = url, auth = AuthMethod.TOKEN, tokenId = "proxctrl@pve!phone"), http, ServerSecrets(tokenSecret = "made-up"))
            val changes = mapOf<String, suspend () -> Unit>(
                "POST reboot" to { client.post("/reboot") },
                "PUT config" to { client.put("/config", mapOf("cores" to "2")) },
                "DELETE snapshot" to { client.delete("/snapshot") },
                "POST upload" to { client.postMultipart("/upload", "made-up file".toRequestBody()) },
                "POST ticket" to { Auth.requestTicket(http, url, "root@pam", "made-up") },
            )
            runBlocking {
                for (change in changes.values) {
                    client.get("/version")
                    Thread.sleep(200)
                    change()
                }
            }
            assertEquals(changes.keys.toList(), taken)
        }
    }

    /** With [one] it answers one request, a change too, and ends the connection without having said so. */
    private fun serve(s: Socket, one: Boolean = false) {
        val input = s.getInputStream()
        while (true) {
            val head = StringBuilder()
            while (!head.endsWith("\r\n\r\n")) { val b = input.read(); if (b < 0) return; head.append(b.toChar()) }
            input.readNBytes(Regex("(?i)content-length: (\\d+)").find(head)?.groupValues?.get(1)?.toInt() ?: 0)
            if (!head.startsWith("GET")) {
                taken += "$head".substringBefore(" ") + " " + "$head".substringBefore(" HTTP/").substringAfterLast("/")
                if (!one) return
            }
            s.getOutputStream().apply { write("HTTP/1.1 200 OK\r\nContent-Length: 11\r\n\r\n{\"data\":{}}".toByteArray()); flush() }
            if (one) return
        }
    }
}
