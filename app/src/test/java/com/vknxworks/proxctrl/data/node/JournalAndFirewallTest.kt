package com.vknxworks.proxctrl.data.node

import com.vknxworks.proxctrl.data.guests.Guest
import com.vknxworks.proxctrl.data.guests.GuestType
import com.vknxworks.proxctrl.ui.guests.GuestFilter
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JournalAndFirewallTest {
    private fun json(s: String) = Json.parseToJsonElement(s)
    private val c1 = "s=0123abcd;i=1f;b=aa11;m=5;t=6;x=7"
    private val c2 = "s=0123abcd;i=2f;b=aa11;m=8;t=9;x=a"

    @Test fun journalBookmarksAreNotLogLines() {
        val chunk = JournalApi.parse(json("""["$c1","Dec 22 04:00:01 pve systemd[1]: Started x.","Dec 22 04:00:02 pve pvedaemon[9]: ok","$c2"]"""))
        assertEquals(2, chunk.lines.size)
        assertEquals(c1, chunk.startCursor)
        assertEquals(c2, chunk.endCursor)
    }

    @Test fun journalWithNothingNewKeepsItsBookmark() {
        val chunk = JournalApi.parse(json("""["$c2"]"""))
        assertTrue(chunk.lines.isEmpty())
        assertEquals(c2, chunk.endCursor)
    }

    @Test fun journalWithoutBookmarksOrOfAnotherShape() {
        assertEquals(listOf("a", "b"), JournalApi.parse(json("""["a","b"]""")).lines)
        assertNull(JournalApi.parse(json("""["a","b"]""")).endCursor)
        assertTrue(JournalApi.parse(json("""{"x":1}""")).lines.isEmpty())
        assertTrue(JournalApi.parse(null).lines.isEmpty())
    }

    @Test fun appendLeavesOutWhatIsAlreadyThere() {
        assertEquals(listOf("a", "b", "c"), JournalApi.append(listOf("a", "b"), listOf("b", "c")))
        assertEquals(listOf("a", "b", "c"), JournalApi.append(listOf("a", "b"), listOf("c")))
        assertEquals(listOf("a", "b"), JournalApi.append(listOf("a", "b"), emptyList()))
        // Two equal lines in a row are both kept when the node sends them as new.
        assertEquals(listOf("a", "b", "c", "c"), JournalApi.append(listOf("a", "b"), listOf("b", "c", "c")))
        val many = (1..JournalApi.KEEP).map { "l$it" }
        val out = JournalApi.append(many, listOf("new"))
        assertEquals(JournalApi.KEEP, out.size)
        assertEquals("new", out.last())
        assertEquals("l2", out.first())
    }

    @Test fun filterNeedsEveryWord() {
        val lines = listOf("pve pveproxy[1]: worker exited", "pve sshd[2]: Accepted key", "pve PVEPROXY[3]: starting")
        assertEquals(2, JournalApi.filter(lines, "pveproxy").size)
        assertEquals(1, JournalApi.filter(lines, " pveproxy  exited ").size)
        assertEquals(3, JournalApi.filter(lines, "  ").size)
    }

    @Test fun problemLines() {
        assertTrue(JournalApi.isProblem("pve systemd[1]: Failed to start backup.service"))
        assertTrue(JournalApi.isProblem("kernel: Out of memory: oom killer"))
        assertFalse(JournalApi.isProblem("pve systemd[1]: Started Session 4 of user root."))
    }

    @Test fun firewallScopesPointAtTheRightPaths() {
        assertEquals("/cluster/firewall/rules", FirewallScope.Datacenter.rulesPath)
        assertEquals("/nodes/pve/firewall/rules", FirewallScope.Node("pve").rulesPath)
        assertEquals("/nodes/pve", FirewallScope.Node("pve").aclPath)
        // A security group's rules have no "rules" part and no on/off of their own.
        assertEquals("/cluster/firewall/groups/web", FirewallScope.SecurityGroup("web").rulesPath)
        assertNull(FirewallScope.SecurityGroup("web").optionsPath)
    }

    @Test fun datacenterIsOffAndANodeIsOnUnlessSaidOtherwise() {
        assertFalse(HostFirewallApi.parseOptions(json("{}"), FirewallScope.Datacenter).enabled)
        assertTrue(HostFirewallApi.parseOptions(json("{}"), FirewallScope.Node("pve")).enabled)
        assertTrue(HostFirewallApi.parseOptions(json("""{"enable":1,"policy_in":"DROP"}"""), FirewallScope.Datacenter).enabled)
        assertFalse(HostFirewallApi.parseOptions(json("""{"enable":"0"}"""), FirewallScope.Node("pve")).enabled)
        val o = HostFirewallApi.parseOptions(json("""{"enable":1,"policy_in":"DROP","ebtables":1,"digest":"x"}"""), FirewallScope.Datacenter)
        assertEquals("DROP", o.policyIn)
        assertEquals(listOf("ebtables"), o.other.map { it.key })
    }

    @Test fun aliasesIpSetsAndGroupsAreReadLeniently() {
        val a = HostFirewallApi.parseAliases(json("""[{"name":"lan","cidr":"192.168.0.0/24","digest":"d"},{"cidr":"x"},{"name":"Gw","cidr":"192.168.0.1","comment":"router"}]"""))
        assertEquals(listOf("Gw", "lan"), a.map { it.name })
        assertEquals("router", a[0].comment)
        assertEquals(listOf("mgmt"), HostFirewallApi.parseIpSets(json("""[{"name":"mgmt","digest":"d"},7]""")).map { it.name })
        val e = HostFirewallApi.parseIpSetEntries(json("""[{"cidr":"10.0.0.0/8"},{"cidr":"10.1.0.0/16","nomatch":1,"comment":"lab"}]"""))
        assertFalse(e[0].noMatch)
        assertTrue(e[1].noMatch)
        assertEquals(listOf("web"), HostFirewallApi.parseGroups(json("""[{"group":"web","comment":"80+443"}]""")).map { it.name })
        assertTrue(HostFirewallApi.parseGroups(json("null")).isEmpty())
    }

    @Test fun namesAndParams() {
        assertTrue(HostFirewallApi.validName("web-servers_1"))
        assertFalse(HostFirewallApi.validName("1web"))
        assertFalse(HostFirewallApi.validName("a"))
        assertFalse(HostFirewallApi.validName("web servers"))
        assertEquals(mapOf("name" to "lan", "cidr" to "10.0.0.0/8"), HostFirewallApi.aliasParams("lan", "10.0.0.0/8", " "))
        assertEquals("10.0.0.0%2F8", HostFirewallApi.entryPath("10.0.0.0/8"))
    }

    private fun guest(vmid: Int, pool: String) = Guest(
        type = GuestType.QEMU, vmid = vmid, name = "g$vmid", node = "pve", status = "running", isTemplate = false, cpu = 0.0, maxCpu = 1.0,
        mem = 0, maxMem = 0, disk = 0, maxDisk = 0, uptime = 0, tags = emptyList(), haState = "", lock = "", pool = pool,
    )

    @Test fun poolFilter() {
        val all = listOf(guest(100, "prod"), guest(101, ""), guest(102, "lab"))
        assertEquals(listOf(100), all.filter(GuestFilter(pool = "prod")::matches).map { it.vmid })
        assertEquals(3, all.filter(GuestFilter()::matches).size)
        assertTrue(GuestFilter(pool = "lab").isActive)
        // The search also finds a guest by its pool.
        assertEquals(listOf(102), all.filter(GuestFilter(query = "lab")::matches).map { it.vmid })
    }
}
