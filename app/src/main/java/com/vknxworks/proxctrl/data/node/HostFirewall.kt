package com.vknxworks.proxctrl.data.node

import com.vknxworks.proxctrl.data.api.PveClient
import com.vknxworks.proxctrl.data.guests.FirewallOptions
import com.vknxworks.proxctrl.data.guests.FirewallRule
import com.vknxworks.proxctrl.data.guests.GuestOption
import com.vknxworks.proxctrl.data.guests.ResourcesApi
import com.vknxworks.proxctrl.data.guests.long
import com.vknxworks.proxctrl.data.guests.str
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/** Whose firewall a page shows: the whole datacenter's, one node's, or the rules of a security group. */
sealed interface FirewallScope {
    /** Where the rules are read and changed. */
    val rulesPath: String
    /** Where on/off and the policies live; a security group has none. */
    val optionsPath: String?
    /** The path Sys.Audit / Sys.Modify is checked on. */
    val aclPath: String

    data object Datacenter : FirewallScope {
        override val rulesPath = "/cluster/firewall/rules"
        override val optionsPath = "/cluster/firewall/options"
        override val aclPath = "/"
    }

    data class Node(val node: String) : FirewallScope {
        override val rulesPath = "/nodes/$node/firewall/rules"
        override val optionsPath = "/nodes/$node/firewall/options"
        override val aclPath = "/nodes/$node"
    }

    /** A security group's rules sit directly under the group, without a "rules" part. */
    data class SecurityGroup(val group: String) : FirewallScope {
        override val rulesPath = "/cluster/firewall/groups/$group"
        override val optionsPath: String? = null
        override val aclPath = "/"
    }
}

/** A named address or network (GET /cluster/firewall/aliases). */
data class FirewallAlias(val name: String, val cidr: String, val comment: String, val digest: String?)

/** A named list of addresses (GET /cluster/firewall/ipset). */
data class FirewallIpSet(val name: String, val comment: String)

/** One address or network in an IP set; [noMatch] entries are exceptions. */
data class IpSetEntry(val cidr: String, val comment: String, val noMatch: Boolean)

/** A named set of rules that guests and nodes can pull in (GET /cluster/firewall/groups). */
data class SecurityGroupInfo(val name: String, val comment: String)

/**
 * The datacenter's and a node's firewall (pve-firewall: PVE::API2::Firewall::Cluster, ::Host, ::Aliases, ::IPSet,
 * ::Groups). Reading needs Sys.Audit, every change Sys.Modify, on "/" for the datacenter and on /nodes/{node} for
 * a node.
 */
object HostFirewallApi {
    const val PRIV_AUDIT = "Sys.Audit"
    const val PRIV_MODIFY = "Sys.Modify"

    private const val ALIASES = "/cluster/firewall/aliases"
    private const val IPSETS = "/cluster/firewall/ipset"
    private const val GROUPS = "/cluster/firewall/groups"

    /** Names Proxmox accepts for aliases, IP sets and security groups: a letter first, then letters, digits, - and _. */
    private val NAME = Regex("[A-Za-z][A-Za-z0-9\\-_]+")

    fun validName(name: String): Boolean = NAME.matches(name) && name.length <= 64

    suspend fun options(client: PveClient, scope: FirewallScope): FirewallOptions? =
        scope.optionsPath?.let { parseOptions(client.get(it), scope) }

    /**
     * The datacenter's firewall is off unless "enable" says otherwise; a node's is on unless it says 0 (as pve-firewall
     * reads host.fw).
     */
    fun parseOptions(data: JsonElement?, scope: FirewallScope): FirewallOptions {
        val o = data as? JsonObject ?: JsonObject(emptyMap())
        val shown = setOf("enable", "policy_in", "policy_out", "digest")
        val default = if (scope is FirewallScope.Node) 1L else 0L
        return FirewallOptions(
            enabled = (o.long("enable") ?: default) != 0L,
            policyIn = o.str("policy_in"),
            policyOut = o.str("policy_out"),
            other = o.keys.filter { it !in shown }.sorted().mapNotNull { k -> o.str(k)?.let { GuestOption(k, it) } },
        )
    }

    suspend fun setEnabled(client: PveClient, scope: FirewallScope, enabled: Boolean) {
        val path = scope.optionsPath ?: return
        client.put(path, mapOf("enable" to if (enabled) "1" else "0"))
    }

    suspend fun rules(client: PveClient, scope: FirewallScope): List<FirewallRule> = ResourcesApi.parseRules(client.get(scope.rulesPath))

    suspend fun aliases(client: PveClient): List<FirewallAlias> = parseAliases(client.get(ALIASES))

    fun parseAliases(data: JsonElement?): List<FirewallAlias> =
        (data as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }.mapNotNull { o ->
            FirewallAlias(o.str("name") ?: return@mapNotNull null, o.str("cidr").orEmpty(), o.str("comment").orEmpty(), o.str("digest"))
        }.sortedBy { it.name.lowercase() }

    suspend fun createAlias(client: PveClient, name: String, cidr: String, comment: String) {
        client.post(ALIASES, aliasParams(name, cidr, comment))
    }

    fun aliasParams(name: String, cidr: String, comment: String): Map<String, String> = buildMap {
        put("name", name)
        put("cidr", cidr)
        if (comment.isNotBlank()) put("comment", comment)
    }

    suspend fun deleteAlias(client: PveClient, alias: FirewallAlias) {
        client.delete("$ALIASES/${alias.name}", alias.digest?.let { mapOf("digest" to it) } ?: emptyMap())
    }

    suspend fun ipSets(client: PveClient): List<FirewallIpSet> = parseIpSets(client.get(IPSETS))

    fun parseIpSets(data: JsonElement?): List<FirewallIpSet> =
        (data as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }.mapNotNull { o ->
            FirewallIpSet(o.str("name") ?: return@mapNotNull null, o.str("comment").orEmpty())
        }.sortedBy { it.name.lowercase() }

    suspend fun createIpSet(client: PveClient, name: String, comment: String) {
        client.post(IPSETS, named("name", name, comment))
    }

    /** Proxmox only deletes an IP set that has no entries left. */
    suspend fun deleteIpSet(client: PveClient, name: String) {
        client.delete("$IPSETS/$name")
    }

    suspend fun ipSetEntries(client: PveClient, name: String): List<IpSetEntry> = parseIpSetEntries(client.get("$IPSETS/$name"))

    fun parseIpSetEntries(data: JsonElement?): List<IpSetEntry> =
        (data as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }.mapNotNull { o ->
            IpSetEntry(o.str("cidr") ?: return@mapNotNull null, o.str("comment").orEmpty(), (o.long("nomatch") ?: 0L) != 0L)
        }

    suspend fun addIpSetEntry(client: PveClient, set: String, cidr: String, comment: String) {
        client.post("$IPSETS/$set", named("cidr", cidr, comment))
    }

    /** The address is part of the path: a network's "/" has to be escaped there. */
    suspend fun removeIpSetEntry(client: PveClient, set: String, cidr: String) {
        client.delete("$IPSETS/$set/${entryPath(cidr)}")
    }

    fun entryPath(cidr: String): String = cidr.replace("/", "%2F")

    suspend fun groups(client: PveClient): List<SecurityGroupInfo> = parseGroups(client.get(GROUPS))

    fun parseGroups(data: JsonElement?): List<SecurityGroupInfo> =
        (data as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }.mapNotNull { o ->
            SecurityGroupInfo(o.str("group") ?: return@mapNotNull null, o.str("comment").orEmpty())
        }.sortedBy { it.name.lowercase() }

    suspend fun createGroup(client: PveClient, name: String, comment: String) {
        client.post(GROUPS, named("group", name, comment))
    }

    /** Proxmox only deletes a security group that has no rules left. */
    suspend fun deleteGroup(client: PveClient, name: String) {
        client.delete("$GROUPS/$name")
    }

    private fun named(key: String, value: String, comment: String): Map<String, String> = buildMap {
        put(key, value)
        if (comment.isNotBlank()) put("comment", comment)
    }
}
