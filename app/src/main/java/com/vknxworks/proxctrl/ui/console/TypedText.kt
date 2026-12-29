package com.vknxworks.proxctrl.ui.console

/**
 * What the phone keyboard changed in the console's hidden field, as typing for the server: letters to send and
 * how many to take back.
 *
 * The field goes back to its filler text after every change, but only when the screen is drawn next. A keyboard
 * can change it several times before that (a word and its space, a scanner), and then it still holds what was
 * already sent. So each change is compared with what the field held after the one before, not with the filler.
 */
class TypedText(private val filler: String) {
    /** What the field holds of which the server already knows. */
    private var known = filler

    class Change(val takenBack: Int, val added: String)

    /** The field now holds [text]. Null: a word is still being put together, and is sent once it's done. */
    fun changed(text: String, composing: Boolean): Change? {
        if (composing && text.startsWith(known)) return null
        val same = known.commonPrefixWith(text).length
        val change = Change(known.length - same, text.substring(same))
        known = text
        return change
    }

    /** The field holds [text], and none of the change is for the server (the app lock covers the console). */
    fun ignored(text: String) {
        known = text
    }

    /** The field holds its filler text again. */
    fun cleared() {
        known = filler
    }
}
