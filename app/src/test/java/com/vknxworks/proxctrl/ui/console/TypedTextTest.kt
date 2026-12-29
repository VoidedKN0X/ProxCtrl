package com.vknxworks.proxctrl.ui.console

import org.junit.Assert.assertEquals
import org.junit.Test

/** Regression: a word and its space, given by the keyboard before the screen was drawn again, reached the server twice. */
class TypedTextTest {
    private val filler = "    "
    private val typed = TypedText(filler)
    private val shell = StringBuilder()

    private fun field(text: String, composing: Boolean = false) {
        val c = typed.changed(text, composing) ?: return
        shell.setLength(shell.length - c.takenBack.coerceAtMost(shell.length))
        shell.append(c.added)
    }

    @Test
    fun severalChangesBeforeTheFieldIsDrawnAgain() {
        for (n in 1..6) field(filler + "uptime".take(n))
        field("${filler}uptime ")
        assertEquals("uptime ", shell.toString())
        typed.cleared()
        field("${filler}now")
        assertEquals("uptime now", shell.toString())
    }

    @Test
    fun aWordIsSentWhenItIsDone() {
        field("${filler}l", composing = true)
        field("${filler}ls", composing = true)
        assertEquals("", shell.toString())
        field("${filler}ls")
        field("${filler}ls t", composing = true)
        field("${filler}ls tmp")
        assertEquals("ls tmp", shell.toString())
    }

    @Test
    fun aWordIsReplaced() {
        field("${filler}uptmie ")
        field("${filler}uptime ")
        assertEquals("uptime ", shell.toString())
        // After the field was drawn again the keyboard takes the word out of the filler text.
        typed.cleared()
        field("")
        field("new")
        assertEquals("uptnew", shell.toString())
    }

    @Test
    fun nothingTypedBehindTheLockIsSentLater() {
        typed.ignored("${filler}secret")
        field("${filler}secretx")
        assertEquals("x", shell.toString())
        typed.cleared()
        field("${filler}y")
        assertEquals("xy", shell.toString())
    }
}
