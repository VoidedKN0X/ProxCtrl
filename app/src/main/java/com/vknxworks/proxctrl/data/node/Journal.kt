package com.vknxworks.proxctrl.data.node

import com.vknxworks.proxctrl.data.api.PveClient
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/** A piece of the node's system log, with the journal's own bookmarks for "what came before" and "what comes next". */
data class JournalChunk(val lines: List<String>, val startCursor: String?, val endCursor: String?)

/**
 * The node's system log: GET /nodes/{node}/journal (pve-manager, PVE::API2::Nodes, read with mini-journalreader).
 * Needs Sys.Syslog on /nodes/{node}. The answer is a list of text lines; the first and the last one are bookmarks
 * (journal cursors), not log lines.
 */
object JournalApi {
    const val PRIV = "Sys.Syslog"

    /** How many lines one request asks for. */
    const val PAGE = 500

    /** The most lines the page keeps; older ones are dropped while following. */
    const val KEEP = 5000

    /** A journal cursor: "s=<hex>;i=<hex>;b=<hex>;m=…;t=…;x=…". */
    private val CURSOR = Regex("^s=[0-9a-f]+;i=[0-9a-f]+;.*")

    fun isCursor(line: String): Boolean = CURSOR.matches(line)

    /** The newest [count] lines. */
    suspend fun latest(client: PveClient, node: String, count: Int = PAGE): JournalChunk =
        parse(client.get("/nodes/$node/journal", mapOf("lastentries" to count.toString())))

    /** What was written after [cursor] (the end bookmark of what is already shown). */
    suspend fun after(client: PveClient, node: String, cursor: String): JournalChunk =
        parse(client.get("/nodes/$node/journal", mapOf("startcursor" to cursor)))

    fun parse(data: JsonElement?): JournalChunk {
        val all = (data as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.content }
        val start = all.firstOrNull()?.takeIf(::isCursor)
        val end = all.lastOrNull()?.takeIf { all.size > 1 && isCursor(it) }
        return JournalChunk(all.filterNot(::isCursor), start, end ?: start.takeIf { all.size == 1 })
    }

    /**
     * [old] with [new] added. The journal may repeat the line the bookmark points at: lines [old] already ends with
     * are left out. At most [KEEP] lines stay.
     */
    fun append(old: List<String>, new: List<String>): List<String> {
        if (new.isEmpty()) return old
        var skip = 0
        val max = minOf(old.size, new.size)
        for (n in max downTo 1) {
            if (old.subList(old.size - n, old.size) == new.subList(0, n)) { skip = n; break }
        }
        return (old + new.drop(skip)).takeLast(KEEP)
    }

    /** The lines that contain every word of [query], whatever the case. */
    fun filter(lines: List<String>, query: String): List<String> {
        val words = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return lines
        return lines.filter { line -> words.all { line.contains(it, ignoreCase = true) } }
    }

    /** Lines that report a problem, by the words systemd and the kernel use. */
    private val PROBLEM = Regex("\\b(error|failed|failure|fatal|panic|segfault|denied|oom|timed out|cannot|unable to)\\b", RegexOption.IGNORE_CASE)

    fun isProblem(line: String): Boolean = PROBLEM.containsMatchIn(line)
}
