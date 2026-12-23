package com.vknxworks.proxctrl.ui.node

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

/** A node's services (systemd units Proxmox manages). */
@Serializable data class NodeServicesRoute(val node: String)

/** A node's available package updates. */
@Serializable data class NodeUpdatesRoute(val node: String)

/** A node's network interfaces and the cluster's SDN zones and VNets. */
@Serializable data class NodeNetworkRoute(val node: String)

/** A node's graphics cards and PCI devices, and which guest each is given to. */
@Serializable data class NodePciRoute(val node: String)

/** The cluster: members, quorum, high availability, replication and Ceph. Only reachable on servers with more than one node. */
@Serializable data class ClusterRoute(val node: String)

/** A node's system log (journal). */
@Serializable data class NodeJournalRoute(val node: String)

/** The firewall of the datacenter ("dc") or of a node ("node", with its [name]). */
@Serializable data class FirewallRoute(val kind: String, val name: String = "")

/** A security group's rules ("group") or an IP set's addresses ("ipset"): a page of its own on top of the datacenter firewall, so Back returns there. */
@Serializable data class FirewallPartRoute(val kind: String, val name: String)

/** Users, API tokens and permissions of the datacenter. */
@Serializable data object UsersRoute

/** The Node tab's own screens, registered in the app's navigation graph. */
fun NavGraphBuilder.nodeDestinations() {
    composable<NodeServicesRoute> { NodeServicesScreen(it.toRoute<NodeServicesRoute>().node) }
    composable<NodeUpdatesRoute> { NodeUpdatesScreen(it.toRoute<NodeUpdatesRoute>().node) }
    composable<NodeNetworkRoute> { NodeNetworkScreen(it.toRoute<NodeNetworkRoute>().node) }
    composable<NodePciRoute> { NodePciScreen(it.toRoute<NodePciRoute>().node) }
    composable<NodeJournalRoute> { NodeJournalScreen(it.toRoute<NodeJournalRoute>().node) }
    composable<FirewallRoute> {
        val r = it.toRoute<FirewallRoute>()
        FirewallScreen(r.kind, r.name)
    }
    composable<FirewallPartRoute> {
        val r = it.toRoute<FirewallPartRoute>()
        FirewallScreen(r.kind, r.name)
    }
    composable<UsersRoute> { com.vknxworks.proxctrl.ui.access.UsersScreen() }
    composable<ClusterRoute> { ClusterScreen(it.toRoute<ClusterRoute>().node) }
}
