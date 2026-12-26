package com.vknxworks.proxctrl.data.api

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Which saved sign-ins the server refused. Many servers block somebody after a few wrong tries, so no timer, tab or
 * background check sends a refused one again by itself: it fails here, with the same error, without a request. That ends
 * with a sign-in saved anew ([savedAnew]), and one request may ask again after a tap on Retry ([tryAgain]) or when the app
 * is opened ([newStart]). Everything else waits for the answer to that one.
 *
 * A page asks for several things at once. So that a sign-in that stopped being valid doesn't go out with each of them, one
 * small request ([First]) goes alone after half a minute without an answer, and the others wait for how it ends.
 *
 * Kept on the phone (only the app's own IDs), because Android starts the background checks in a new process each time.
 */
class SignIns(
    private val load: () -> Set<String> = { emptySet() },
    private val save: (Set<String>) -> Unit = {},
    private val now: () -> Long = System::nanoTime,
) {
    /** The small request that goes first; [isNoAnswer] tells an error that says nothing, not even that somebody is there. */
    class First(val isNoAnswer: (Exception) -> Boolean, val request: suspend () -> Unit)

    private val refused by lazy { load().toMutableSet() }
    private val tries = mutableSetOf<String>()
    private val changes = mutableMapOf<String, Int>()
    private val gates = mutableMapOf<String, Mutex>()
    private val goodAt = mutableMapOf<String, Long>()

    /** How often the one that went first got no answer, and why the last time. */
    private val unanswered = mutableMapOf<String, Pair<Int, Exception>>()

    /** A sign-in that had been refused works after all; with the ID it was saved under. */
    @Volatile
    var onAccepted: (String) -> Unit = {}

    /** The next request may send the refused sign-in once more. */
    @Synchronized
    fun tryAgain(id: String) {
        if (id in refused) tries += id
    }

    /** The app was opened: each refused sign-in may be sent once more. */
    @Synchronized
    fun newStart() {
        tries += refused
    }

    /** Another sign-in was saved, or the server was removed. */
    @Synchronized
    fun savedAnew(id: String) {
        changes[id] = changesOf(id) + 1
        tries -= id
        goodAt -= id
        if (refused.remove(id)) save(refused.toSet())
    }

    /** The sign-in saved for [id] now, for one client. What an older client hears about an older sign-in doesn't count. */
    fun of(id: String) = SignIn(id, synchronized(this) { changesOf(id) })

    private fun changesOf(id: String) = changes[id] ?: 0

    @Synchronized
    private fun takeTry(id: String) = tries.remove(id)

    @Synchronized
    private fun gate(id: String) = gates.getOrPut(id) { Mutex() }

    inner class SignIn internal constructor(private val id: String, private val madeAt: Int) {
        /** Whether it was refused and nothing may send it now. */
        val isRefused: Boolean get() = synchronized(this@SignIns) { marked() && id !in tries }

        /**
         * Runs [request], which sends the sign-in. Refused before: throws [refusal] without running it, unless this is the
         * one that may ask again. Never something that [writes]: that waits for the answer to a request that only reads.
         * [first] goes before it when nothing is known about the sign-in.
         */
        suspend fun <T> send(refusal: () -> Exception, isRefusal: (Exception) -> Boolean, writes: Boolean = false, first: First? = null, request: suspend () -> T): T {
            if (first != null) goFirst(first, isRefusal)
            if (!marked()) return judged(isRefusal, again = false, request)
            gate(id).withLock {
                if (marked()) {
                    if (writes || !takeTry(id)) throw refusal()
                    // To its end, also when the page that asked is left: its answer decides for all the others.
                    return withContext(NonCancellable) { judged(isRefusal, again = true, request) }
                }
            }
            return judged(isRefusal, again = false, request)
        }

        /** Only one at a time asks, and only when nothing is known. Throws when there is no answer: the same for all who waited. */
        suspend fun goFirst(first: First, isRefusal: (Exception) -> Boolean) {
            if (marked() || known()) return
            val before = noAnswer()?.first
            gate(id).withLock {
                if (marked() || known()) return
                noAnswer()?.let { (n, e) -> if (n != before) throw e }
                try {
                    judged(isRefusal, again = false, first.request)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Refused is remembered by now. Any other answer: the sign-in isn't what is wrong.
                    if (!first.isNoAnswer(e)) return answered()
                    synchronized(this@SignIns) { unanswered[id] = (before ?: 0) + 1 to e }
                    throw e
                }
            }
        }

        private fun known() = synchronized(this@SignIns) { madeAt == changesOf(id) && goodAt[id]?.let { now() - it < KNOWN_NANOS } == true }

        /** Something, and not no: nothing more goes first for a while. */
        private fun answered() = synchronized(this@SignIns) { if (madeAt == changesOf(id) && id !in refused) goodAt[id] = now() }

        private fun noAnswer() = synchronized(this@SignIns) { unanswered[id] }

        private fun marked() = synchronized(this@SignIns) { madeAt == changesOf(id) && id in refused }

        private suspend fun <T> judged(isRefusal: (Exception) -> Boolean, again: Boolean, request: suspend () -> T): T {
            val answer = try {
                request()
            } catch (e: Exception) {
                if (isRefusal(e)) refused() else if (again) tryAgain(id) // No answer about the sign-in: it may still ask.
                throw e
            }
            if (again) accepted()
            answered()
            return answer
        }

        /** The server said no to it. */
        fun refused() = synchronized(this@SignIns) {
            if (madeAt == changesOf(id)) {
                goodAt -= id
                if (refused.add(id)) save(refused.toSet())
            }
        }

        private fun accepted() {
            val was = synchronized(this@SignIns) {
                (madeAt == changesOf(id) && refused.remove(id)).also { if (it) save(refused.toSet()) }
            }
            if (was) onAccepted(id)
        }
    }

    companion object {
        const val PREFS = "refused_sign_ins"
        const val KEY = "ids"
        private const val KNOWN_NANOS = 30_000_000_000L
    }
}
