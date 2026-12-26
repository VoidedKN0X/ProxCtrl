package com.vknxworks.proxctrl.data.notify

import com.vknxworks.proxctrl.R
import com.vknxworks.proxctrl.data.api.PveError
import com.vknxworks.proxctrl.data.server.AuthMethod
import com.vknxworks.proxctrl.data.server.Server
import org.junit.Assert.assertEquals
import org.junit.Test

class UnreadTest {
    private val server = Server(id = "a", name = "Home", url = "http://127.0.0.1:1", auth = AuthMethod.TICKET)
    private val config = CheckConfig(NotifySettings(), 90, 90, manyServers = false)

    private fun check(prev: CheckState, refused: Boolean, e: PveError = PveError.Unauthorized(null)) =
        unread(server, config, prev, e, 1, refused) { id, _ -> "text $id" }

    @Test
    fun aNoThatIsntMarkedStillSaysThatYouCantSignIn() {
        val r = check(CheckState(), refused = false)
        assertEquals(listOf("text ${R.string.nt_signin_title}"), r.post.map { it.title })
        assertEquals(emptyList<Alert>(), check(r.state, refused = false).post)
    }

    @Test
    fun aRefusalIsLeftToItsNoticeAndCantReachGoes() {
        val r = check(CheckState(active = setOf("a:unreachable"), unreachableCount = 3), refused = true)
        assertEquals(emptyList<Alert>(), r.post)
        assertEquals(setOf("a:unreachable"), r.cancel)
        assertEquals(emptySet<String>(), r.state.active)
        assertEquals(emptyList<Alert>(), check(r.state, refused = true).post)
    }
}
