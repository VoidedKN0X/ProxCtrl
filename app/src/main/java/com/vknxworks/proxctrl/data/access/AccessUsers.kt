package com.vknxworks.proxctrl.data.access

import com.vknxworks.proxctrl.data.api.PveClient
import com.vknxworks.proxctrl.data.guests.long
import com.vknxworks.proxctrl.data.guests.str
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/** An API token of a user. Its secret is only shown by Proxmox once, when it's made: it's never part of this. */
data class AccessToken(
    val id: String,
    val comment: String,
    /** Seconds since 1970; 0 never expires. */
    val expire: Long,
    /** With its own permissions; without, it may do everything its user may. */
    val separate: Boolean,
)

/** A Proxmox user, from GET /access/users?full=1. */
data class AccessUser(
    /** name@realm. */
    val id: String,
    val name: String,
    val email: String,
    val comment: String,
    val enabled: Boolean,
    val expire: Long,
    val groups: List<String>,
    /** Two-factor sign-in is blocked after too many wrong codes. */
    val locked: Boolean,
    val tokens: List<AccessToken>,
)

/** One line of the access list: [who] (a user, a group or a token) has [role] on [path]. */
data class AccessRule(val path: String, val who: String, val kind: String, val role: String, val propagate: Boolean)

/** Users, their API tokens and who may do what (Datacenter > Permissions). */
object AccessApi {
    const val PRIV_MODIFY = "User.Modify"
    private const val USERS = "/access/users"

    suspend fun users(client: PveClient): List<AccessUser> = parseUsers(client.get(USERS, mapOf("full" to "1")))

    fun parseUsers(data: JsonElement?): List<AccessUser> =
        (data as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }.mapNotNull { o ->
            AccessUser(
                id = o.str("userid") ?: return@mapNotNull null,
                name = listOfNotNull(o.str("firstname"), o.str("lastname")).filter { it.isNotBlank() }.joinToString(" "),
                email = o.str("email").orEmpty(),
                comment = o.str("comment").orEmpty(),
                // Left out means on.
                enabled = (o.long("enable") ?: 1L) != 0L,
                expire = o.long("expire") ?: 0L,
                groups = o.str("groups").orEmpty().split(',', ' ').filter { it.isNotBlank() },
                locked = (o.long("totp-locked") ?: 0L) != 0L || (o.long("tfa-locked-until") ?: 0L) > System.currentTimeMillis() / 1000,
                tokens = (o["tokens"] as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }.mapNotNull { t ->
                    AccessToken(
                        id = t.str("tokenid") ?: return@mapNotNull null,
                        comment = t.str("comment").orEmpty(),
                        expire = t.long("expire") ?: 0L,
                        separate = (t.long("privsep") ?: 1L) != 0L,
                    )
                }.sortedBy { it.id.lowercase() },
            )
        }.sortedBy { it.id.lowercase() }

    suspend fun rules(client: PveClient): List<AccessRule> = parseRules(client.get("/access/acl"))

    fun parseRules(data: JsonElement?): List<AccessRule> =
        (data as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }.mapNotNull { o ->
            AccessRule(
                path = o.str("path") ?: return@mapNotNull null,
                who = o.str("ugid") ?: return@mapNotNull null,
                kind = o.str("type").orEmpty(),
                role = o.str("roleid").orEmpty(),
                propagate = (o.long("propagate") ?: 1L) != 0L,
            )
        }.sortedWith(compareBy({ it.path }, { it.who.lowercase() }))

    /** Turns a user on or off; Proxmox leaves everything else about the user as it is. */
    suspend fun setEnabled(client: PveClient, user: String, enabled: Boolean) {
        client.put("$USERS/$user", mapOf("enable" to if (enabled) "1" else "0"))
    }

    /** Removes an API token: whatever signs in with it stops working at once. */
    suspend fun removeToken(client: PveClient, user: String, token: String) {
        client.delete("$USERS/$user/token/$token")
    }

    /**
     * Whether [user] must keep working: root@pam is Proxmox's own way back in, and the user this app signs in as
     * (or whose token it uses, "user@realm!token") would lock the app out.
     */
    fun isProtected(user: String, signedInAs: String): Boolean =
        user.equals("root@pam", ignoreCase = true) || user.equals(signedInAs.substringBefore('!'), ignoreCase = true)

    fun isOwnToken(user: String, token: String, signedInAs: String): Boolean = "$user!$token".equals(signedInAs, ignoreCase = true)

    fun expired(expire: Long, nowSeconds: Long = System.currentTimeMillis() / 1000): Boolean = expire in 1..nowSeconds
}
