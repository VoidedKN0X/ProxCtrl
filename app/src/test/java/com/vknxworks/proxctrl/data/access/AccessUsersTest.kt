package com.vknxworks.proxctrl.data.access

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessUsersTest {
    @Test
    fun `reads users with their tokens`() {
        val list = AccessApi.parseUsers(
            Json.parseToJsonElement(
                """[{"userid":"sam@pve","enable":0,"expire":1700000000,"firstname":"Sam","lastname":"Example","groups":"admins,ops",
                   "tokens":[{"tokenid":"phone","privsep":0,"expire":0,"comment":"Phone"},{"tokenid":"backup"}]},
                   {"userid":"alice@pam"},{"comment":"no id"}]""",
            ),
        )
        assertEquals(listOf("alice@pam", "sam@pve"), list.map { it.id })
        assertTrue("on unless it says otherwise", list[0].enabled)
        val sam = list[1]
        assertFalse(sam.enabled)
        assertEquals("Sam Example", sam.name)
        assertEquals(listOf("admins", "ops"), sam.groups)
        assertEquals(listOf("backup" to true, "phone" to false), sam.tokens.map { it.id to it.separate })
        assertTrue(AccessApi.expired(sam.expire))
        assertFalse("0 never expires", AccessApi.expired(0))
    }

    @Test
    fun `reads the access list and survives other answers`() {
        val r = AccessApi.parseRules(Json.parseToJsonElement("""[{"path":"/vms","ugid":"ops","type":"group","roleid":"PVEVMAdmin","propagate":1},{"path":"/","ugid":"sam@pve","type":"user","roleid":"PVEAuditor","propagate":0}]"""))
        assertEquals(listOf("/", "/vms"), r.map { it.path })
        assertFalse(r[0].propagate)
        assertTrue(AccessApi.parseRules(null).isEmpty() && AccessApi.parseUsers(Json.parseToJsonElement("{}")).isEmpty())
    }

    @Test
    fun `never offers to lock out root or the app itself`() {
        assertTrue(AccessApi.isProtected("root@pam", "sam@pve"))
        assertTrue(AccessApi.isProtected("sam@pve", "sam@pve"))
        assertTrue(AccessApi.isProtected("sam@pve", "sam@pve!phone"))
        assertFalse(AccessApi.isProtected("alice@pve", "sam@pve!phone"))
        assertTrue(AccessApi.isOwnToken("sam@pve", "phone", "sam@pve!phone"))
        assertFalse(AccessApi.isOwnToken("sam@pve", "backup", "sam@pve!phone"))
    }
}
