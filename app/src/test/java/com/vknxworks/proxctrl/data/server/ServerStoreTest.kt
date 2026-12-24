package com.vknxworks.proxctrl.data.server

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Saved servers and logins must survive a secure storage that fails, byte for byte. */
class ServerStoreTest {
    private class Box : SecretBox {
        var failing = 0
        var dead = setOf<String>()
        override fun encrypt(plain: String) = "new:$plain"
        override fun decrypt(encoded: String): Secret = when {
            encoded.isEmpty() -> Secret.Text("")
            failing > 0 -> { failing--; Secret.Unreadable(busy = true) }
            encoded.substringBefore(':') in dead -> Secret.Unreadable(busy = false)
            else -> Secret.Text(encoded.substringAfter(':'))
        }
        override fun isOld(encoded: String) = encoded.startsWith("old:")
        override fun pause() = Unit
    }

    private class Lock(override var isOpen: Boolean = true) : Sealer {
        override fun isSealed(plain: String) = plain.startsWith("<")
        override fun seal(plain: String) = if (isOpen) "<$plain" else null
        override fun open(sealed: String) = if (isOpen) sealed.removePrefix("<") else null
    }

    private val list = """[{"id":"a","name":"Home","url":"https://pve.example:8006","auth":"TICKET","username":"root@pam"}]"""
    private val map = mutableMapOf<String, Any?>(
        "servers" to list, "secret_a_password" to "old:secret", "secret_a_ticket" to "old:t1", "secret_a_csrf" to "old:c1", "secret_a_ticket_at" to 5L,
    )
    private val box = Box()
    private val lock = Lock()
    private var seal = false
    private fun store() = ServerStore(FakePrefs(map), box, lock) { seal }

    @Test fun oneFailureAtTheStartChangesNothing() {
        val before = map.toMap()
        for (sealed in listOf(true, false)) {
            box.failing = 1
            assertThrows(StorageBusyException::class.java) { store().resealAll(sealed) }
            assertEquals(before, map)
        }
        box.failing = 1
        assertEquals("secret", store().secrets("a", wait = true).password)
    }

    @Test fun deadKeysLeaveEveryLoginAsItWas() {
        box.dead = setOf("old")
        val before = map.toMap()
        val s = store()
        s.resealAll(true)
        assertEquals(before, map)
        val login = s.secrets("a")
        assertEquals(setOf("password", "ticket", "csrf"), login.unreadable)
        assertFalse(login.busy)
        assertEquals("Home", s.servers.value.single().name)
    }

    @Test fun aNewTicketDoesNotEraseAPasswordThatCannotBeOpened() {
        map["secret_a_ticket"] = "new:t1"
        map["secret_a_csrf"] = "new:c1"
        box.dead = setOf("old")
        val s = store()
        s.saveSecrets("a", s.secrets("a").copy(ticket = "t2", csrf = "c2", ticketIssuedAt = 9))
        assertEquals("old:secret", map["secret_a_password"])
        assertEquals("new:t2", map["secret_a_ticket"])
    }

    @Test fun signingInAgainReplacesALostLogin() {
        box.dead = setOf("old")
        store().saveSecrets("a", ServerSecrets(password = "other", ticket = "t2", csrf = "c2"))
        assertEquals("new:other", map["secret_a_password"])
    }

    @Test fun lockedNothingIsWritten() {
        val s = store()
        s.resealAll(true)
        seal = true
        lock.isOpen = false
        val before = map.toMap()
        assertThrows(LockedException::class.java) { s.saveSecrets("a", ServerSecrets(ticket = "t2")) }
        assertThrows(LockedException::class.java) { s.resealAll(false) }
        assertEquals(before, map)
    }

    @Test fun aDamagedListIsSaidAndKept() {
        map["servers"] = "x$list"
        val s = store()
        assertTrue(s.damaged)
        assertTrue(s.servers.value.isEmpty())
        assertEquals("x$list", map["servers"])
        s.save(Server(id = "b", name = "New", url = "https://other.example:8006", auth = AuthMethod.TOKEN))
        assertFalse(s.damaged)
        assertEquals("x$list", map.entries.single { it.key.startsWith("servers_unreadable_") }.value)
        assertEquals("old:secret", map["secret_a_password"])
    }
}

private class FakePrefs(private val map: MutableMap<String, Any?>) : SharedPreferences {
    override fun getAll() = map.toMap()
    override fun getString(k: String, d: String?) = map[k] as String? ?: d
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(k: String, d: Set<String>?) = map[k] as Set<String>? ?: d
    override fun getInt(k: String, d: Int) = d
    override fun getLong(k: String, d: Long) = map[k] as Long? ?: d
    override fun getFloat(k: String, d: Float) = d
    override fun getBoolean(k: String, d: Boolean) = d
    override fun contains(k: String) = k in map
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun edit() = object : SharedPreferences.Editor {
        val next = map.toMutableMap()
        private fun put(k: String, v: Any?) = apply { next[k] = v }
        override fun putString(k: String, v: String?) = put(k, v)
        override fun putStringSet(k: String, v: Set<String>?) = put(k, v)
        override fun putInt(k: String, v: Int) = put(k, v)
        override fun putLong(k: String, v: Long) = put(k, v)
        override fun putFloat(k: String, v: Float) = put(k, v)
        override fun putBoolean(k: String, v: Boolean) = put(k, v)
        override fun remove(k: String) = apply { next.remove(k) }
        override fun clear() = apply { next.clear() }
        override fun commit(): Boolean { map.clear(); map.putAll(next); return true }
        override fun apply() { commit() }
    }
}
