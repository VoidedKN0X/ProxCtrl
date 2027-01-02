# ProxCtrl

**Manage your Proxmox VE server from your phone.**

[![Latest release](https://img.shields.io/github/v/release/VoidedKN0X/ProxCtrl?label=download)](https://github.com/VoidedKN0X/ProxCtrl/releases/latest) ![Android 15+](https://img.shields.io/badge/Android-15%2B-3DDC84?logo=android&logoColor=white) [![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE) ![Telemetry-free](https://img.shields.io/badge/telemetry-none-brightgreen) [![Sponsor](https://img.shields.io/badge/sponsor-GitHub-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/VoidedKN0X)

ProxCtrl is an Android app for [Proxmox VE](https://www.proxmox.com/en/proxmox-virtual-environment) 8 and 9: a fast, touch-first alternative to the web UI for monitoring your node and managing your containers and VMs day to day.

Part of the [Ctrl series](#the-ctrl-series) by VKNXWorks.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/VoidedKN0X/ProxCtrl"><img src=".github/assets/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a> <a href="https://voidedkn0x.github.io/CtrlF-Droid/"><img src=".github/assets/badge_ctrlf-droid.png" alt="Get it from our F-Droid repo" height="80"></a>

## Screenshots

<p>
<img src=".github/assets/screenshots/1-guests.png" width="200" alt="Guests">
<img src=".github/assets/screenshots/2-guest.png" width="200" alt="Guest">
<img src=".github/assets/screenshots/3-node.png" width="200" alt="Node">
<img src=".github/assets/screenshots/4-storage.png" width="200" alt="Storage">
</p>

## Features

- **Overview** of your node, with live CPU, memory and network graphs and an attention list for full disks, high memory, failed backups and more
- **Guests**: all your containers and VMs with CPU, memory and disk use, tags, search, sorting, a compact view and bulk start/stop
- **Create guests** from the + button on Guests: a new container (template, password or SSH key, unprivileged, nesting, disk, CPU, memory, network with DHCP or static IPv4/IPv6 and VLAN, DNS) or a new VM (ISO, SeaBIOS or UEFI with Secure Boot and TPM, q35 or i440fx, SCSI controller, disk, CPU, memory, ballooning, network, guest agent), or a full or linked clone of a template, with the task log right after
- **Guest pages** with live status, graphs, power controls, IP addresses, notes, console, snapshots, backups and restore
- **Firewall rules** of a guest: add, edit, switch on or off, reorder and delete
- **Datacenter and node firewall**: on or off (always asked first), rules, security groups, IP sets and aliases
- **Users and access**: who can sign in, their API tokens and the permissions. Turn a user off or on and remove an API token (always asked first; never root@pam, or the user and token ProxCtrl itself signs in with)
- **System log** of a node: the newest lines, follow along, filter by words, problems only
- **Resource pools** as a filter on Guests
- **Guest agent** actions for VMs: freeze and thaw the file systems, a clean shutdown through the agent, and running a command with its output
- **Cloud-init** settings for VMs: user, password, SSH keys, DNS, IP settings, and regenerating the image
- **Delete a guest**, with the guest ID typed in first
- **Console text**: a terminal's output as text you can select, copy or share
- **Move disks** of VMs (also while running) and containers to another storage, with format, delete-original and speed-limit options
- **Node shell** from the node's card on the Overview
- **Notifications**: background checks, plus instant push from Proxmox through [ntfy](https://f-droid.org/packages/io.heckel.ntfy/) and your own ntfy server
- **Storage**: storages and their content, backup deletion, ISO upload (also from the share menu), container templates, OCI images from a registry (Proxmox VE 9.1+), disks with SMART health, ZFS pools, LVM, and backup jobs you can run and edit
- **Tasks** with live logs, history filters and Stop
- **Node**: status and graphs, services, updates with changelogs, network and SDN, GPU and PCI passthrough (which card is given to which guest), reboot and shutdown, Wake-on-LAN
- **Clusters** (only shown when your server has more than one node): members and quorum, high availability, storage replication and Ceph status, and **Migrate** to move a guest to another node
- **Export and import** of the app's own settings to a file (never logins, certificates or the app lock)
- **Short vibrations** when you switch tabs, flip a switch or type your PIN; a firmer one after a wrong PIN. They are Android's own touch feedback, which has its setting in Android
- **Follows your phone's language**: English, Dutch, French and German (or pick one for ProxCtrl alone under Android's Settings › Apps › ProxCtrl › Language)
- **App lock** with its own PIN and optional fingerprint, on opening and before changes; your server logins can be encrypted with the PIN while locked
- **Several servers**, signed in with an API token or a password (two-factor codes work too), with a list of what each sign-in is allowed to do
- **Works offline**: the last state stays on screen, marked as out of date, when the server can't be reached
- **Open a guest from other apps** with a `proxctrl://guest/<id>` link (TrueCtrl uses it); a link never changes anything
- **Safe by design**: read-only mode that blocks every change at the connection level, confirmation before bulk actions, the guest ID typed in before rolling back or deleting a snapshot, restoring a backup, growing a disk, making a template or deleting a guest, the node name typed in before a reboot or shutdown, an optional app lock with its own PIN, certificate pinning, HTTPS by default (plain HTTP only for your own server after a warning), **Hide in screenshots** and **Hide in recent apps** switches, sign-in always kept out of screenshots, and token secrets and passwords encrypted with the Android Keystore (in the phone's secure hardware)

## Requirements

- Android 15 or newer, on a 64-bit ARM phone (nearly every phone from the last several years)
- Proxmox VE 8 or 9
- **Google-free and de-Googled:** no Google Play services, Firebase or other Google services, and the app never contacts Google. It works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps).

## Install

1. Open the [latest release](https://github.com/VoidedKN0X/ProxCtrl/releases/latest) on your phone, scroll down to **Assets** and tap the file that ends in `.apk` (for example `ProxCtrl-v1.4.3.apk`) to download it. The "Source code" zip and tar.gz files are not the app.
2. Open it on your phone. Android may ask you to allow installing apps from your browser or file manager.
3. Updates install over the old version. Your settings and login are kept.

**Automatic updates:** on your phone, tap one of the buttons below.

- **Obtainium:** install [Obtainium](https://github.com/ImranR98/Obtainium) first. The button adds ProxCtrl and installs every new release for you.
- **F-Droid:** adds the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) to F-Droid, Droid-ify or Neo Store, with every Ctrl app and automatic updates.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/VoidedKN0X/ProxCtrl"><img src=".github/assets/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a> <a href="https://voidedkn0x.github.io/CtrlF-Droid/"><img src=".github/assets/badge_ctrlf-droid.png" alt="Get it from our F-Droid repo" height="80"></a>

If the Obtainium button doesn't open the app, add `https://github.com/VoidedKN0X/ProxCtrl` in Obtainium by hand.

## Is it safe to install?

- **Open source:** all of ProxCtrl's code is in this repo, under the GPL-3.0 licence. You can read every line.
- **Built by GitHub, not on a personal computer:** every APK on the Releases page is built from this code by [the build workflow](.github/workflows/build.yml) on GitHub Actions. The signing key is kept away from the build: one job builds the APK without any secrets, and a separate job that runs no code from this repo signs it and checks the signature against the fingerprint below.
- **Always signed with the same key:** every release is signed with the same release key. Android refuses to install an update signed with a different key over the app you have, and the CtrlF-Droid repo only accepts APKs signed with this key. Its SHA-256 certificate fingerprint is:

  ```
  14:22:8B:A9:36:0F:A2:93:AC:20:CF:9D:32:76:50:E3:2C:51:86:34:F8:05:67:68:23:91:C5:EC:25:9E:6D:FE
  ```

  Advanced users can compare it with [AppVerifier](https://github.com/soupslurpr/AppVerifier).
- **Check a download:** the release notes list the APK's SHA-256 checksum, so you can compare it with the file you downloaded. With the [GitHub CLI](https://cli.github.com/), `gh attestation verify <apk> -R VoidedKN0X/ProxCtrl` proves the APK was built by this repo's build workflow from the tagged commit. The signing-certificate fingerprint above stays the check that matters for updates.

**Permissions** ProxCtrl asks for:

| Permission | What it's for |
| --- | --- |
| Internet (`INTERNET`) | Talking to your own Proxmox servers, and sending Wake-on-LAN packets on your network |
| Network state (`ACCESS_NETWORK_STATE`) | Running background checks only when the phone has a connection |
| Notifications (`POST_NOTIFICATIONS`) | Showing alerts from background checks and push from ntfy; Android asks you first |
| Biometrics (`USE_BIOMETRIC`) | Unlocking the optional app lock with your fingerprint |
| Hide other apps' floating windows (`HIDE_OVERLAY_WINDOWS`) | Hiding other apps' floating windows (chat heads, overlays) over the PIN screen, **Confirm changes**, sign-in and confirmations such as shut down or delete, so nothing can cover them. No prompt, and nothing changes on other screens |
| Prevent phone from sleeping (`WAKE_LOCK`) | Keeping the phone awake for the few seconds a background check runs |
| Run at startup (`RECEIVE_BOOT_COMPLETED`) | Setting background checks up again after the phone restarts (nothing runs if they're off) |

The last two come with Android's background-work library, which runs the background checks. Android also lists a permission named after ProxCtrl itself (`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`): it only lets ProxCtrl's own parts talk to each other, and no other app can hold it.

ProxCtrl never reads your contacts, location, files or Wi-Fi name. A file only reaches it when you pick or share an ISO image yourself. See [Privacy](#privacy) for what it sends and where.

## Getting started

1. [Create an API token](#create-an-api-token-for-proxctrl) for ProxCtrl on your Proxmox node.
2. Open ProxCtrl and enter your node's address, like `192.168.0.10`. Without `https://` and a port, ProxCtrl uses port 8006. For a reverse proxy, enter the full address, like `https://pve.example.com`. A reverse proxy that only speaks plain HTTP on your home network works too (`http://pve.lan`), after a warning that your login and everything else travel unencrypted.
3. Choose **API token** and enter the token ID and secret, or choose **Password** to sign in with a Proxmox user (two-factor codes work too).
4. If your node uses the self-signed certificate Proxmox created on install, compare the fingerprint ProxCtrl shows with the one under Datacenter › your node › System › Certificates (or `pvenode cert info`), then tap **Trust**.
5. ProxCtrl shows what your sign-in is allowed to do. Tap **Continue**.

Your servers, read-only mode, **Settings** and **About** are on the **You** page: tap your profile picture at the top right of any tab. Every path below that starts with **Settings** is there.

## Create an API token for ProxCtrl

ProxCtrl works best with its own Proxmox user and an API token that can only do what the app needs. Run these on your Proxmox node as root.

**1. Create the roles.** The read-only role is enough for monitoring. The operator role adds power actions, the console, snapshots and backups.

On **Proxmox VE 9**:

```bash
pveum role add ProxCtrl.Audit --privs "VM.Audit VM.GuestAgent.Audit Sys.Audit Datastore.Audit SDN.Audit"
pveum role add ProxCtrl.Operator --privs "VM.Audit VM.GuestAgent.Audit Sys.Audit Datastore.Audit SDN.Audit VM.PowerMgmt VM.Console VM.Snapshot VM.Snapshot.Rollback VM.Backup Datastore.AllocateSpace Sys.Console"
```

On **Proxmox VE 8**, use `VM.Monitor` instead of `VM.GuestAgent.Audit` (Proxmox VE 9 replaced it):

```bash
pveum role add ProxCtrl.Audit --privs "VM.Audit VM.Monitor Sys.Audit Datastore.Audit SDN.Audit"
pveum role add ProxCtrl.Operator --privs "VM.Audit VM.Monitor Sys.Audit Datastore.Audit SDN.Audit VM.PowerMgmt VM.Console VM.Snapshot VM.Snapshot.Rollback VM.Backup Datastore.AllocateSpace Sys.Console"
```

**2. Create the user and its token.** Pick one role and use it in both `acl` lines:

```bash
pveum user add proxctrl@pve --comment "ProxCtrl app"
pveum user token add proxctrl@pve phone --privsep 1 --comment "ProxCtrl on my phone"
pveum acl modify / --users proxctrl@pve --roles ProxCtrl.Operator
pveum acl modify / --tokens 'proxctrl@pve!phone' --roles ProxCtrl.Operator
```

The second command prints the token secret **once**. In ProxCtrl, enter the token ID `proxctrl@pve!phone` and that secret. With `--privsep 1` the token can never do more than the user, so it needs the role on both.

**3. Optional: updates and services.** Proxmox only shows available updates to users with `Sys.Modify`, which also allows restarting services and changing node settings such as DNS and network interfaces. To allow it on one node only (here `pve`), not the whole datacenter, give it as a separate role on that node's path:

```bash
pveum role add ProxCtrl.Node --privs "Sys.Modify"
pveum acl modify /nodes/pve --users proxctrl@pve --roles ProxCtrl.Node
pveum acl modify /nodes/pve --tokens 'proxctrl@pve!phone' --roles ProxCtrl.Node
```

Even with this the token can't install updates (you run the upgrade in the node shell yourself) and can't touch disks, ZFS or LVM, which need permissions on `/`. If you skip it, Proxmox can still tell you about new updates through its own notifications.

**What each privilege is for:**

| Privilege | Used for |
| --- | --- |
| `VM.Audit` | Seeing guests, their config, graphs, snapshots, options and firewall |
| `VM.GuestAgent.Audit` (PVE 9) / `VM.Monitor` (PVE 8) | VM IP addresses and disk use from the QEMU guest agent |
| `Sys.Audit` | Node status and graphs, services, network, disks, SMART, ZFS, LVM, backup jobs, other users' tasks, guests no backup job includes |
| `Datastore.Audit` | Storages and their content, such as backups |
| `SDN.Audit` | SDN zones and VNets |
| `VM.PowerMgmt` | Start, shutdown, reboot, stop, suspend and resume |
| `VM.Console` | Console for containers and VMs |
| `VM.Snapshot`, `VM.Snapshot.Rollback` | Take, roll back and delete snapshots |
| `VM.Backup`, `Datastore.AllocateSpace` | Back up now, restore, delete backups |
| `Sys.Syslog` | The node's system log |
| `Sys.Console` | Node shell (you log in with a Linux user on the node; only `root@pam` gets a shell without a login) |

**Optional extras** for the operator role, only if you want those actions in the app:

| Privilege | Adds |
| --- | --- |
| `VM.Config.CPU`, `VM.Config.Memory` | Changing cores, memory and swap |
| `VM.Config.Options` | Editing a guest's notes and tags |
| `VM.Config.Disk` | Growing a disk |
| `VM.Clone`, `VM.Allocate` | Cloning guests, cloning templates and converting a guest to a template |
| `VM.Allocate` | Deleting a guest |
| `VM.Migrate` | Moving a guest to another node (clusters only) |
| `VM.Config.Network` | Adding, changing and deleting a guest's firewall rules |
| `Sys.Modify` on `/` | Changing the datacenter firewall: on or off, rules, security groups, IP sets and aliases (seeing them needs `Sys.Audit`) |
| `Sys.Modify` on `/nodes/{node}` | Changing a node's firewall: on or off, and its rules |
| `VM.GuestAgent.FileSystemMgmt` (PVE 9) | Freezing and thawing a VM's file systems through the guest agent |
| `VM.GuestAgent.Unrestricted` (PVE 9) | Running a command in a VM through the guest agent (this is as powerful as a root shell in the guest) |
| `VM.Config.Cloudinit` | Changing a VM's cloud-init settings and regenerating its image |
| `VM.Allocate`, `VM.Config.CPU`, `VM.Config.Memory`, `VM.Config.Disk`, `VM.Config.Network`, `VM.Config.Options`, `VM.Config.HWType` | Creating containers and VMs (`VM.Config.Options` and `VM.Config.HWType` for VMs only), plus `Datastore.AllocateSpace` on the disk's storage and `SDN.Use` on the bridge |
| `SDN.Use` on `/sdn/zones/localnetwork` | Connecting new guests to a bridge such as `vmbr0` (or on `/sdn/zones/localnetwork/vmbr0/<tag>` for one VLAN only) |
| `VM.Config.Disk`, `Datastore.AllocateSpace` | Moving a disk to another storage |
| `Datastore.AllocateTemplate` | Uploading ISOs and downloading container templates |
| `Datastore.AllocateTemplate` and `Sys.AccessNetwork` on `/nodes/<node>` | Pulling OCI images from a registry (Proxmox VE 9.1+) |
| `Sys.Modify` on `/` and `Datastore.Allocate` on the backup storage | Editing backup jobs |
| `Datastore.Allocate` | Deleting backups without `VM.Backup` on the guest |
| `Sys.PowerMgmt` | Rebooting and shutting down the node |
| `Sys.Modify` on `/nodes/<node>` | Seeing available updates, refreshing the package list and starting, stopping or restarting services; see step 3 |

To add all of them to the operator role at once (on the node, as root):

```bash
pveum role modify ProxCtrl.Operator --append 1 --privs "VM.Config.CPU VM.Config.Memory VM.Config.Options VM.Config.Disk VM.Config.Network VM.Config.HWType VM.Clone VM.Allocate Datastore.AllocateTemplate Sys.PowerMgmt"
```

To create guests on a bridge, also allow the bridges (Proxmox calls them the `localnetwork` zone):

```bash
pveum role add ProxCtrl.Network --privs "SDN.Use"
pveum acl modify /sdn/zones/localnetwork --users proxctrl@pve --roles ProxCtrl.Network
pveum acl modify /sdn/zones/localnetwork --tokens 'proxctrl@pve!phone' --roles ProxCtrl.Network
```

Privileged containers can only be created with `Sys.Modify` on `/`, and only `root@pam` may set container features other than nesting.

ProxCtrl checks what your token can do when it connects and greys out anything it isn't allowed to.

## Notifications

Turn notifications on under **Settings › Notifications**. There are two kinds, and you can use either or both:

**Background checks** look at every saved server every 15, 30 or 60 minutes and notify you when something starts going wrong. You get one notification per problem, not one every check. The notification goes away when the problem does.

| Event | When |
| --- | --- |
| Guest disk almost full | Over the disk warning level (VM disks need the QEMU guest agent) |
| Node memory high | Over the memory warning level for the whole chosen period (default 10 minutes) |
| Node CPU high | Over the CPU level (default 90 %) for the whole chosen period |
| Guest stopped unexpectedly | A running guest stopped without a stop, shutdown, migration or backup task |
| Task failed | Any task that ended with an error |
| Backup failed | A backup that failed or had warnings |
| Storage almost full | Over the disk warning level |
| ZFS pool degraded | A pool that isn't ONLINE |
| Disk SMART failure | A disk whose SMART health is FAILED |
| Server unreachable | Two checks in a row couldn't connect, a cluster node is offline, or the sign-in stopped working |
| Updates available | At most once a day |

CPU and memory are judged from the node's per-minute graphs, so a long interval reports a high period later but doesn't miss it. Each event can be switched off. ZFS and SMART need `Sys.Audit` on `/`, and updates need the optional `ProxCtrl.Node` role from step 3 above.

**Push from Proxmox** delivers Proxmox's own notifications instantly through the [ntfy app](https://f-droid.org/packages/io.heckel.ntfy/) and your self-hosted ntfy server. Push comes through ntfy only (no other push apps), and the background checks keep running alongside as a fallback. Proxmox only sends notifications for backups, available updates, fencing, replication and system mail (which is how ZFS and SMART problems arrive). Everything else on the list above still comes from the background checks.

### Set up push with ntfy

1. Install the [ntfy app](https://f-droid.org/packages/io.heckel.ntfy/) and set its default server to your ntfy server under its Settings. If ntfy isn't installed, **Settings › Notifications** says so and has an **Install ntfy** button.
2. In ProxCtrl, turn on **Settings › Notifications › Receive Proxmox notifications**. ProxCtrl registers with ntfy and shows its **push address**, like `https://ntfy.example.com/upAbC123?up=1`. Treat it like a password: anyone who has it can send you notifications.
3. Tap **Copy commands** under **Set up Proxmox** and run them in your node's shell as root. They create:
   - A **webhook target** called `proxctrl` that posts a small JSON message to your push address. The topic part of the address is stored as a webhook secret, which only root can read, so it doesn't show in the Proxmox UI. Only the title and type are sent, not the full report, so long backup logs never go over ntfy's size limit.
   - Four **matchers** that send notifications to it:

     | Matcher | Rules | For |
     | --- | --- | --- |
     | `proxctrl-backups` | `match-field exact:type=vzdump`, `match-severity error` | Failed backups |
     | `proxctrl-cluster` | `match-field exact:type=fencing,replication` | Fenced nodes, failed replication |
     | `proxctrl-updates` | `match-field exact:type=package-updates` | Available updates |
     | `proxctrl-system-mail` | `match-field exact:type=system-mail` | ZFS (zed) and SMART (smartd) mails |

   - A **test notification**, which should appear on your phone within seconds.
4. To set it up in the web UI instead, go to **Datacenter › Notifications**:
   1. Add a **Webhook** target: method POST, URL `https://ntfy.example.com/{{ secrets.path }}?up=1`, header `Content-Type: application/json`, and a secret `path` holding the topic (the `upAbC123` part).
   2. Use this body:
      ```
      {"title":{{ json title }},"severity":{{ json severity }},"timestamp":{{ json timestamp }},"fields":{{ json fields }}}
      ```
   3. Add the four matchers from the table, each targeting it.

Proxmox has no notification for failed tasks in general, so ProxCtrl can't get those by push; the background check covers them. While push is on, the background check doesn't notify about backups and updates a second time.

### Keep checks running on your phone

Android can delay background checks to save battery, and ColorOS (OPPO, OnePlus, realme) closes background apps aggressively. Under **Settings › Notifications › Battery**, ProxCtrl shows whether it's restricted and opens its app info. There, set **Battery** to **Allow background activity** (or **Don't optimise**), and allow **Auto launch** if your phone offers it. Do the same for ntfy if you use push; ProxCtrl warns under **Battery** when ntfy is battery-restricted.

## Snapshots and backups

- **Snapshots** open from a guest's page. They're shown as a tree with their dates, oldest first, with **Now** where the guest currently is. Take a snapshot with a name (checked against Proxmox's rules as you type: a letter first, then letters, digits and `_`, 2 to 40 characters), a description and, for running VMs, the RAM. Rolling back names the guest and the snapshot, warns that every later change on the guest is lost, and asks you to type the guest ID; deleting asks for it too. Progress shows in the task card. When your token lacks a privilege, ProxCtrl says which one, on which path.
- **Backups** lists this guest's backups on every backup storage of its node (including Proxmox Backup Server), newest first, with size, notes, protection and verification state.
- **Back up now** picks a storage, the mode (snapshot, suspend or stop), the compression (not for Proxmox Backup Server), notes and protection. It never prunes older backups.
- **Restore** replaces the guest with the backup. It only works while the guest is stopped and not protected, shows a clear warning and asks you to type the guest ID. Containers are restored to the storage their root disk is on now, unless you pick another; VMs keep the storages from the backup unless you pick one.
- Every action runs as a Proxmox task: the screen shows its progress and result, with the end of the task log if it fails.
- You need `VM.Snapshot` (or `VM.Snapshot.Rollback` for rolling back only) for snapshots, and `VM.Backup` plus `Datastore.AllocateSpace` on the storage for backups, restores and deleting backups.

## Guest resources, options and clones

- A guest's page shows its **resources**: cores (and sockets and CPU type for VMs), memory with ballooning or swap, every disk with its storage and size, and every network device with its bridge, VLAN, MAC, addresses and firewall flag.
- **Edit cores and memory** (and swap for containers). A running VM may only take some changes after its next restart; Proxmox keeps those as pending.
- **Edit tags**, with the same colours as in the web interface.
- **Grow a disk**: only ever bigger, never smaller, and only after typing the guest ID. The partition and file system inside the guest may need growing too.
- **Options and firewall**: the guest's options and firewall settings (read-only), and its **firewall rules**, which you can change with `VM.Config.Network`: add a rule (direction, action, a macro such as SSH or a protocol with ports, source, destination, interface, comment), edit one, switch it on or off, move it up or down, or delete it. Tap a rule for edit, move and delete. A new rule goes to the top of the list, as in the web interface, and rules apply at once when the guest's firewall is on, so take care not to lock yourself out of a guest you reach over the network. References to security groups can be switched, moved and deleted but not edited.
- **Guest agent** (running VMs with the QEMU guest agent turned on; hidden in read-only mode): shows whether the agent answers and its version, **freezes and thaws** the guest's file systems (tap **State** to ask whether they are frozen; Proxmox counts even that question as a change, so it is never asked just by opening the page), asks the guest's own system for a **clean shutdown**, and **runs one command** in the guest and shows its exit code, output and errors. A command runs as the agent's user (root or SYSTEM) without a shell: type `sh -c "df -h | tail -n 3"` when you need pipes. ProxCtrl shows how it split the line into program and arguments before it runs anything.
- **Cloud-init** (VMs with a cloud-init drive or cloud-init settings): user, password (write-only; Proxmox never shows it), SSH public keys, package upgrade, DNS domain and servers, and the IP settings of each network device, plus **Regenerate image**. ProxCtrl lists which settings changed since the image was last written. The password dialog is always kept out of screenshots.
- **Migrate** (in the ⋮ menu, only on a cluster): pick another node that is online. A running VM moves live, with a switch to take its local disks along; a running container is shut down, moved and started again; a stopped guest is simply moved. Needs `VM.Migrate`.
- **Delete** a stopped guest from the ⋮ menu: the guest ID has to be typed in first. Two switches choose whether the ID is also taken out of backup jobs, replication and HA (on by default) and whether disks the configuration no longer mentions are deleted too (off by default). Proxmox refuses while the guest runs or has protection on. Backups of the guest are never deleted by this.
- **Task history** for the guest.
- **Clone** a guest or template: the next free ID is suggested, with a name, a full or (for templates) linked clone, and where the copy's disks go. **Convert to template** asks for the guest ID first; the guest must be stopped.

## Storage

- The **Storage** tab lists every storage of your node with its type, usage bar, content types, and whether it's enabled, shared and available. Tap one to see what's on it.
- A storage's page shows its backups, ISO images, container templates and disk images, filterable by type, with date, size, guest, notes, protection and verification state. **Backups can be deleted** after a confirmation (protected ones can't).
- **Upload an ISO** from the storage's page with the file picker, or from any app with **Share → ProxCtrl** (for example straight from your browser's downloads). Pick the storage, check the file name (it must end in .iso or .img) and follow the progress. The file goes straight from the phone to Proxmox. Leaving the upload screen (or the share window) before it's done stops the upload, and nothing is stored on the server.
- **Download container templates** from Proxmox's own template list (Debian, Ubuntu, Alpine, TurnKey…), with search; templates already on the storage are marked.
- **Pull an OCI image** (Proxmox VE 9.1 and newer): on the same page, give an image reference such as `docker.io/library/debian:13` and the node pulls it from the registry into the storage, where it shows up with the templates when you create a container. Needs `Datastore.AllocateTemplate` on the storage and `Sys.AccessNetwork` on the node; the row says so when your sign-in lacks them. The row isn't shown on older Proxmox versions.
- **Disks**: every physical disk with model, size, type, S.M.A.R.T. health and SSD wearout, and the full S.M.A.R.T. values on tap. Also **ZFS pools** (health, usage, fragmentation, last scrub, errors and every device with its error counters) and **LVM / LVM-thin** usage.
- **Backup jobs**: each scheduled job with its guests, storage, mode, schedule, next run and last run result, **Run now**, and **Edit**: switch the job on or off and change its name, schedule, mode, compression and which guests it covers (all, only chosen ones, or all except some). Editing needs `Sys.Modify` on `/` and `Datastore.Allocate` on the job's storage, which is more than the API token from this README has unless you add it; without it the Edit button is greyed out. Creating and deleting jobs stays in the web interface. Proxmox doesn't record which job made a backup, so the last run is the newest backup task for the same guests and storage.
- Privileges: `Datastore.Audit` to see storages and their content, `Sys.Audit` for disks, ZFS, LVM and backup jobs, `Datastore.AllocateTemplate` to upload ISOs and download templates, `Datastore.Allocate` (or `Datastore.AllocateSpace` plus `VM.Backup` on the guest) to delete backups, and `VM.Backup` plus `Datastore.AllocateSpace` for Run now.

## Tasks

- The **Tasks** tab shows what's running on your nodes right now, with the latest log line, a progress bar when the log reports a percentage (backups, restores, disk moves), and **Stop**.
- Below it is the **history**, newest first, filterable by status (OK, warnings, failed), type (backup, start, shutdown, snapshot…), user and guest. Load more goes further back.
- Tap a task for its details (node, who started it, when, how long it took, how it ended) and its **full log**, which follows new lines while the task runs. Copy the log, or turn line wrapping off to read wide output.
- Each guest's page has its own task history.
- You always see your own tasks. `Sys.Audit` on the node shows everyone's; stopping someone else's task needs `Sys.Modify` on the node.

## Node

- The **Node** tab shows the node's health (CPU, IO delay, load, RAM, swap, root disk), its hardware and versions (CPU model, sockets and CPUs, RAM, kernel, Proxmox VE version, EFI or BIOS boot and Secure Boot), and CPU, load, memory and network graphs for the last hour, day, week, month or year. With more than one node, chips at the top pick which one.
- **Services** lists the Proxmox services (pveproxy, pvedaemon, corosync, pve-cluster and the others) with their state. Start, stop and restart are each confirmed; ProxCtrl warns when a service it connects through could cut it off. Proxmox doesn't allow stopping pveproxy, pvedaemon or pve-cluster, so only restarting is offered for them.
- **Updates** lists the available package updates with the installed and new version; tap one for its changelog. **Refresh** updates the package database. ProxCtrl also tells you when a newer kernel is installed than the one running, so a reboot is due. Installing updates is up to you in the node shell (`apt dist-upgrade`).
- **Network** shows the node's interfaces, bridges, bonds and VLANs with their addresses, and the cluster's SDN zones and VNets. Read-only.
- **GPU and PCI passthrough** shows which card is given to which guest. Every graphics card of the node is listed with its address and IOMMU group and, under it, the VM it is passed through to (from the VM's `hostpci` lines, also through resource mappings), or a note that it stays with the host. Other passed-through devices (a card's audio function, a USB or network card) are listed too, as are containers that are handed host device files such as `/dev/nvidia0` or `/dev/dri/renderD128`. Containers share a card through the host's driver and Proxmox doesn't record which card a device file belongs to, so ProxCtrl lists the files rather than guessing. Tap a guest to open it. Read-only; needs `Sys.Audit` on `/` and `VM.Audit` on the guests.
- **Cluster** (the row only appears when the server has more than one node): the cluster's name, whether it has quorum, and every node with its address and whether it's online; **High availability** with the manager's status and every HA-managed guest with its state and node; **Replication** jobs from the node with their schedule, last sync and failures; and **Ceph** health, usage and OSD counts. Each of the last three only shows when it is in use. Read-only. Ceph on a single, non-clustered node isn't shown.
- **Reboot** and **Shut down** the node after typing its name (for example `pve`).
- **Wake-on-LAN**: enter the node's MAC address (and, if needed, your network's broadcast address and port) from the menu on the Node tab, and ProxCtrl can turn the node back on. When the node can't be reached, the Node tab offers to wake it. The packet is sent from your phone, so your phone has to be on the same network as the node, and Wake-on-LAN must be turned on in the node's firmware and network card. ProxCtrl never looks at your Wi-Fi name or location.
- Services, updates and changelogs need `Sys.Modify` on the node (see step 3 of the API token setup), and reboot and shutdown need `Sys.PowerMgmt`.

## Consoles and the node shell

- **Containers** open a terminal (xterm.js), **VMs** open their screen (noVNC), or a terminal when their display is set to a serial port, and the **node shell** opens from the Shell button on the node's card on the Overview.
- ProxCtrl opens the console connection itself, signed with your token or session and pinned to your server's certificate, and shows it full screen with an extra-keys bar: Esc, Tab, Ctrl and Alt (and Super for VMs) that stay pressed for the next key, arrows, Home, End, Page Up/Down, Delete, Ctrl+Alt+Del for VMs, and Paste. Rotate to landscape with the rotate button.
- Consoles need `VM.Console` on the guest, and the node shell needs `Sys.Console` on the node. They're hidden in read-only mode.
- With an API token, the node shell asks for a Linux login, because Proxmox only skips the login for `root@pam`. Sign in with `root@pam` and its password if you want a root shell straight away.
- **Select, copy and share text**: in a terminal (containers, the node shell, serial consoles), the copy button at the top shows what's on the terminal as ordinary text. Long-press to select a part with Android's own handles, or use **Copy all** or **Share**; **With scrollback** includes up to the last 2,000 lines. Copied console text is marked sensitive, so keyboards don't keep it in their clipboard history. A VM's screen is a picture, so there is no text to copy there. Check the text for passwords or keys before you share it.

## Back up and restore settings

**Settings → Back up and restore** writes ProxCtrl's own settings to a JSON file you choose and reads such a file back.

- **In the file:** how the guest list is sorted and shown, the disk, memory and backup-age warning thresholds, the two Hide switches, and your notification choices (which events, how often, the CPU threshold and how long a high value must last).
- **Never in the file:** servers and their addresses, API token secrets, passwords, sessions, pinned certificates, which addresses may use plain HTTP, the app lock, its PIN and fingerprint setting, whether background checks and push are switched on (they depend on this phone's permissions and its ntfy registration), and Wake-on-LAN addresses. Add your servers again on a new phone.
- **Importing** shows which settings would be replaced and asks first. It only reads the settings listed above from the file and ignores everything else, so a file can't add a server, trust a certificate, allow plain HTTP or change the app lock. It can turn a Hide switch on, never off. Values the app doesn't know are skipped.

## App lock

Turn it on under **Settings › Privacy and security › App lock** (tap your profile picture, then **Settings**). It's off until you turn it on.

- **Its own app PIN** of at least 6 digits, separate from your phone's screen lock. Very obvious PINs such as 111111 or 123456 are refused.
- **Unlock with fingerprint** (optional) only accepts strong biometrics, such as the fingerprint sensor, checked by the phone's secure hardware. Face unlock that only uses the camera isn't accepted. Turning it on asks for your app PIN first. The PIN is still needed after the phone restarts and at least every 72 hours, and adding a new fingerprint to the phone turns fingerprint unlock off until you turn it on again.
- **Your server logins can be encrypted with the PIN while ProxCtrl is locked** (see *Background checks while locked* below). The key only exists in memory while the app is unlocked and is wiped the moment it locks. The PIN itself is never stored: it's stretched with 600,000 rounds of PBKDF2 and mixed with a key held in the phone's secure hardware, so a copy of the app's files isn't enough to guess it on a computer.
- **Wrong PINs:** after 5 tries you wait 30 seconds, doubling up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't skip the wait.
- **Lock again:** as soon as you leave the app (the default), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts. Picking a file, opening a link in your browser or Android's settings don't count as leaving, unless you stay away for more than 5 minutes.
- **Change app PIN** asks for your current PIN first, and turning the app lock off asks for the PIN too.
- **Confirm changes** (ProxCtrl only) asks for your fingerprint or PIN before anything that changes a server: power actions, snapshots, backups, consoles and edits. One confirmation covers the next minute, until ProxCtrl locks again.
- **Background checks while locked:** on, notifications keep checking your servers while ProxCtrl is locked, so your logins are only encrypted with the Android Keystore (as without the app lock). Off (most secure), your logins are also encrypted with the PIN, and background checks wait until you unlock. It starts on when you already use notifications, so turning the lock on never silently stops them.
- **Forgot your PIN?** It can't be recovered, and the lock can only go together with everything it protects. The lock screen lists what ProxCtrl erases on the phone (every server with its sign-in, what is kept for offline use, the push address and settings) and asks twice; then the app closes and starts as if it was just installed. Nothing changes on your Proxmox servers. If the phone has a screen lock, you confirm with it first.
- **Open consoles stay connected behind the lock** but take no typing from the phone keyboard or a hardware or Bluetooth keyboard until you unlock; then you carry on where you were.
- **Sharing an ISO to ProxCtrl** asks for the PIN first, and the lock screen and every PIN screen are always kept out of screenshots.

Two more switches in the same section work with or without the app lock, and are both off until you turn them on:

- **Hide in screenshots**: screenshots and screen recordings show a blank screen (and so does the recent-apps view).
- **Hide in recent apps**: the recent-apps view shows a blank card instead of ProxCtrl. Screenshots still work.

Signing in to a server, creating a container and the lock and PIN screens are always kept out of screenshots and recordings, whatever these switches say. Consoles and the node shell follow **Hide in screenshots**, so their output can be captured when the switch is off. With the app lock on, the recent-apps view always shows a blank card.

While the lock, PIN, **Confirm changes** or sign-in screen or a confirmation such as shut down or delete is showing, other apps' floating windows (chat heads, overlays) are hidden so nothing can cover it, and apps that read the screen through accessibility can't see the PIN, lock or **Confirm changes** screens; real accessibility tools such as screen readers still work, and password managers can still fill the sign-in fields.

## Privacy

**Telemetry-free.** ProxCtrl has no analytics, crash reporting, usage stats or tracking of any kind. It only talks to the servers you add.

- **Encryption:** HTTPS by default; plain HTTP only for your own server after a warning. Leaving the scheme out always means HTTPS. ProxCtrl only uses HTTP for an `http://` address you typed and accepted with **Use HTTP**, never switches an HTTPS server to HTTP, and refuses any other unencrypted connection. Such a server is marked **Not encrypted (HTTP)** under **Servers** and on the **You** page.
- **Servers:** your own Proxmox servers. Push notifications come through the ntfy app and your own ntfy server. The consoles are bundled in the app and can't load anything from the internet, and links in a guest's notes open in your browser only when you tap them.
- **Consoles:** the built-in web view for the consoles and node shell has Safe Browsing and WebView usage reports turned off, so page addresses never leave the phone.
- **Wake-on-LAN** sends its packet only on your own network, to the node's MAC address and the broadcast address you entered.
- **Links:** the Support, Report a bug, Source code and Licence rows in About open in your browser; the app itself doesn't contact GitHub.
- **Notifications** on the lock screen hide guest and node details when you hide sensitive notification content in Android's settings.
- **No backups:** Android doesn't back up ProxCtrl's data or move it to a new phone.
- **Encrypted on the phone:** besides your logins, the offline copies of the guest list and the Overview and the background check's notes are stored encrypted (AES-256-GCM, with a key protected by the phone's secure hardware). This protects those files when they're copied off the phone, not against something that controls the running app. The list of servers (names and addresses), the push address, Wake-on-LAN settings and other settings are ordinary settings files in the app's private storage.
- **No update check:** ProxCtrl never checks for its own updates; Obtainium or the F-Droid client does that if you use one. (The **Updates available** notification is about your Proxmox node's packages, read from your own server.)

**Google-free.** No Google Play services, Firebase or other Google libraries, and nothing ever goes to Google. Every build checks its dependencies for them, and release builds write nothing about you to the phone's log.

## Security

Found a security problem? Please don't open a public issue: [report it privately](https://github.com/VoidedKN0X/ProxCtrl/security/advisories/new). [SECURITY.md](SECURITY.md) says what counts, which versions get fixes and how releases are built and protected.

**Certificate authorities:** ProxCtrl checks your servers' certificates with Android's own list and the ones you installed yourself in Android's settings, so a server with its own certificate authority works too. Only install a certificate authority you trust.

## How ProxCtrl is made

ProxCtrl is a one-person project by VoidedKN0X (VKNXWorks). Much of the code is written with the help of AI (Claude, by Anthropic). I decide what the app does, review the changes and use the app myself. Every change is listed in the [changelog](CHANGELOG.md), and you can read every line of code here.

## Build from source

You need [Android Studio](https://developer.android.com/studio), or JDK 17 and the Android SDK.

1. Clone the repo:
   ```bash
   git clone https://github.com/VoidedKN0X/ProxCtrl.git
   cd ProxCtrl
   ```
2. Build the app:
   ```bash
   ./gradlew assembleDebug
   ```
   On Windows, use `gradlew.bat assembleDebug`.
3. The APK is in `app/build/outputs/apk/debug/`. Copy it to your phone and install it.

Or open the folder in Android Studio and press **Run** with your phone connected.

**Dependency verification:** every library and Gradle plugin the build downloads is checked against its SHA-256 in `gradle/verification-metadata.xml`, and the build stops if one doesn't match. When you add or update a dependency or plugin, run the **Dependency verification metadata** workflow from the Actions tab, check the diff of the file it prints, and commit the new `gradle/verification-metadata.xml` in the same push.

## Support the project

ProxCtrl is free and open source. If it's useful to you, you can support development on [GitHub Sponsors](https://github.com/sponsors/VoidedKN0X). Starring the repo and [reporting bugs](https://github.com/VoidedKN0X/ProxCtrl/issues) helps too.

Found a bug or have an idea? Use the [issue forms](https://github.com/VoidedKN0X/ProxCtrl/issues/new/choose).

In the app, the **About** section at the bottom of the **You** page (tap your profile picture) has **Support ProxCtrl** and **Report a bug** rows that open these pages.

## The Ctrl series

Native apps for self-hosted services and everyday tools, all with the same Material You design. Most of them exist for Android and for Linux phones (postmarketOS / Phosh). The Android apps install from their Releases page or the [CtrlF-Droid](https://github.com/VoidedKN0X/CtrlF-Droid) F-Droid repo, the Linux apps with apk from the [Ctrl apk repository](https://github.com/VoidedKN0X/ctrl-apk).

| App | What it's for | Android | Linux |
| --- | --- | --- | --- |
| AdCtrl | Control your AdGuard Home DNS server | [AdCtrl](https://github.com/VoidedKN0X/AdCtrl) | [AdCtrl-Linux](https://github.com/VoidedKN0X/AdCtrl-Linux) |
| ArrCtrl | Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app | [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) | [ArrCtrl-Linux](https://github.com/VoidedKN0X/ArrCtrl-Linux) |
| AskCtrl | Chat with Claude, OpenAI and your own AI servers, with your own keys | [AskCtrl](https://github.com/VoidedKN0X/AskCtrl) | [AskCtrl-Linux](https://github.com/VoidedKN0X/AskCtrl-Linux) |
| AuthCtrl | Offline two-factor authenticator with an encrypted vault | [AuthCtrl](https://github.com/VoidedKN0X/AuthCtrl) | [AuthCtrl-Linux](https://github.com/VoidedKN0X/AuthCtrl-Linux) |
| BeamCtrl | TV remote for phones with an IR blaster | [BeamCtrl](https://github.com/VoidedKN0X/BeamCtrl) | – |
| BinCtrl | Waste collection calendar for Belgium, with reminders | [BinCtrl](https://github.com/VoidedKN0X/BinCtrl) | [BinCtrl-Linux](https://github.com/VoidedKN0X/BinCtrl-Linux) |
| CallCtrl | Phone app: dialer, call history and in-call screen | [CallCtrl](https://github.com/VoidedKN0X/CallCtrl) | – |
| CameraCtrl | Private camera with RAW (DNG) on every lens | [CameraCtrl](https://github.com/VoidedKN0X/CameraCtrl) | [CameraCtrl-Linux](https://github.com/VoidedKN0X/CameraCtrl-Linux) |
| ChatCtrl | Matrix chat client for matrix.org and self-hosted Synapse | [ChatCtrl](https://github.com/VoidedKN0X/ChatCtrl) | [ChatCtrl-Linux](https://github.com/VoidedKN0X/ChatCtrl-Linux) |
| ClockCtrl | Alarms, timers, stopwatch and world clock | [ClockCtrl](https://github.com/VoidedKN0X/ClockCtrl) | [ClockCtrl-Linux](https://github.com/VoidedKN0X/ClockCtrl-Linux) |
| ContactCtrl | Contacts: browse, edit, import and export | [ContactCtrl](https://github.com/VoidedKN0X/ContactCtrl) | – |
| CordCtrl | Unofficial, native Discord client | [CordCtrl](https://github.com/VoidedKN0X/CordCtrl) | [CordCtrl-Linux](https://github.com/VoidedKN0X/CordCtrl-Linux) |
| CraftyCtrl | Manage Minecraft servers on Crafty Controller | [CraftyCtrl](https://github.com/VoidedKN0X/CraftyCtrl) | [CraftyCtrl-Linux](https://github.com/VoidedKN0X/CraftyCtrl-Linux) |
| DateCtrl | Calendar for the calendars on your phone and your accounts | [DateCtrl](https://github.com/VoidedKN0X/DateCtrl) | [DateCtrl-Linux](https://github.com/VoidedKN0X/DateCtrl-Linux) |
| DiagCtrl | Offline phone tests and reports | [DiagCtrl](https://github.com/VoidedKN0X/DiagCtrl) | – |
| DocCtrl | Private, offline viewer for PDFs, e-books and comics | [DocCtrl](https://github.com/VoidedKN0X/DocCtrl) | [DocCtrl-Linux](https://github.com/VoidedKN0X/DocCtrl-Linux) |
| FilesCtrl | File manager with NFS, SMB, SFTP, FTP and WebDAV | [FilesCtrl](https://github.com/VoidedKN0X/FilesCtrl) | [FilesCtrl-Linux](https://github.com/VoidedKN0X/FilesCtrl-Linux) |
| FluxCtrl | Native Fluxer chat client with voice and video calls | [FluxCtrl](https://github.com/VoidedKN0X/FluxCtrl) | [FluxCtrl-Linux](https://github.com/VoidedKN0X/FluxCtrl-Linux) |
| FrigateCtrl | Watch and review your Frigate NVR cameras | [FrigateCtrl](https://github.com/VoidedKN0X/FrigateCtrl) | [FrigateCtrl-Linux](https://github.com/VoidedKN0X/FrigateCtrl-Linux) |
| GalleryCtrl | Private, offline gallery with an encrypted vault | [GalleryCtrl](https://github.com/VoidedKN0X/GalleryCtrl) | [GalleryCtrl-Linux](https://github.com/VoidedKN0X/GalleryCtrl-Linux) |
| HomeCtrl | Native app for your Home Assistant | [HomeCtrl](https://github.com/VoidedKN0X/HomeCtrl) | [HomeCtrl-Linux](https://github.com/VoidedKN0X/HomeCtrl-Linux) |
| ImmichCtrl | Photos and backup for your Immich server | [ImmichCtrl](https://github.com/VoidedKN0X/ImmichCtrl) | [ImmichCtrl-Linux](https://github.com/VoidedKN0X/ImmichCtrl-Linux) |
| JellyCtrl | Movies, shows, music and Live TV from Jellyfin | [JellyCtrl](https://github.com/VoidedKN0X/JellyCtrl) | [JellyCtrl-Linux](https://github.com/VoidedKN0X/JellyCtrl-Linux) |
| LijnCtrl | Live De Lijn bus and tram departures | [LijnCtrl](https://github.com/VoidedKN0X/LijnCtrl) | [LijnCtrl-Linux](https://github.com/VoidedKN0X/LijnCtrl-Linux) |
| LinkCtrl | Connect your phone and computer (KDE Connect) | [LinkCtrl](https://github.com/VoidedKN0X/LinkCtrl) | [LinkCtrl-Linux](https://github.com/VoidedKN0X/LinkCtrl-Linux) |
| LumenCtrl | Private, offline photo and video editor | [LumenCtrl](https://github.com/VoidedKN0X/LumenCtrl) | [LumenCtrl-Linux](https://github.com/VoidedKN0X/LumenCtrl-Linux) |
| MailCtrl | Email for Gmail and Proton Mail | [MailCtrl](https://github.com/VoidedKN0X/MailCtrl) | [MailCtrl-Linux](https://github.com/VoidedKN0X/MailCtrl-Linux) |
| MapsCtrl | Private, offline maps and navigation | [MapsCtrl](https://github.com/VoidedKN0X/MapsCtrl) | [MapsCtrl-Linux](https://github.com/VoidedKN0X/MapsCtrl-Linux) |
| MemoCtrl | Notes on your Memos server | [MemoCtrl](https://github.com/VoidedKN0X/MemoCtrl) | [MemoCtrl-Linux](https://github.com/VoidedKN0X/MemoCtrl-Linux) |
| NaviCtrl | Music player for Navidrome servers | [NaviCtrl](https://github.com/VoidedKN0X/NaviCtrl) | [NaviCtrl-Linux](https://github.com/VoidedKN0X/NaviCtrl-Linux) |
| NtfyCtrl | Shared ntfy push service for the Ctrl apps, with topics and history | – | [NtfyCtrl-Linux](https://github.com/VoidedKN0X/NtfyCtrl-Linux) |
| PaperCtrl | Scan and browse documents on Paperless-ngx | [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) | [PaperCtrl-Linux](https://github.com/VoidedKN0X/PaperCtrl-Linux) |
| PrintCtrl | Bambu Lab printers through Bambuddy, and Spoolman spools | [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) | [PrintCtrl-Linux](https://github.com/VoidedKN0X/PrintCtrl-Linux) |
| **ProxCtrl** (this app) | Manage your Proxmox VE server | [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) | [ProxCtrl-Linux](https://github.com/VoidedKN0X/ProxCtrl-Linux) |
| RecorderCtrl | Private, offline voice recorder | [RecorderCtrl](https://github.com/VoidedKN0X/RecorderCtrl) | [RecorderCtrl-Linux](https://github.com/VoidedKN0X/RecorderCtrl-Linux) |
| ReelCtrl | Video and music player for the files on your phone and network streams | [ReelCtrl](https://github.com/VoidedKN0X/ReelCtrl) | [ReelCtrl-Linux](https://github.com/VoidedKN0X/ReelCtrl-Linux) |
| RideCtrl | Offline maintenance, fuel and mod log for your vehicles | [RideCtrl](https://github.com/VoidedKN0X/RideCtrl) | [RideCtrl-Linux](https://github.com/VoidedKN0X/RideCtrl-Linux) |
| SeerrCtrl | Request movies and shows on Seerr / Jellyseerr | [SeerrCtrl](https://github.com/VoidedKN0X/SeerrCtrl) | [SeerrCtrl-Linux](https://github.com/VoidedKN0X/SeerrCtrl-Linux) |
| SendCtrl | Send files and text to nearby devices with LocalSend | [SendCtrl](https://github.com/VoidedKN0X/SendCtrl) | [SendCtrl-Linux](https://github.com/VoidedKN0X/SendCtrl-Linux) |
| ShutterCtrl | Remote control and photo transfer for Canon cameras | [ShutterCtrl](https://github.com/VoidedKN0X/ShutterCtrl) | – |
| SkyCtrl | Weather, air quality, pollen and warnings for your places | [SkyCtrl](https://github.com/VoidedKN0X/SkyCtrl) | [SkyCtrl-Linux](https://github.com/VoidedKN0X/SkyCtrl-Linux) |
| SoundCtrl | JBL headphones and speakers, without the account | [SoundCtrl](https://github.com/VoidedKN0X/SoundCtrl) | – |
| SumCtrl | Offline calculator, unit converter and work tools | [SumCtrl](https://github.com/VoidedKN0X/SumCtrl) | [SumCtrl-Linux](https://github.com/VoidedKN0X/SumCtrl-Linux) |
| SynapseCtrl | Administer your Matrix Synapse server | [SynapseCtrl](https://github.com/VoidedKN0X/SynapseCtrl) | [SynapseCtrl-Linux](https://github.com/VoidedKN0X/SynapseCtrl-Linux) |
| TalkCtrl | Cardo intercom settings, radio and updates | [TalkCtrl](https://github.com/VoidedKN0X/TalkCtrl) | – |
| TapoCtrl | Tapo plugs, bulbs and cameras on your home network | [TapoCtrl](https://github.com/VoidedKN0X/TapoCtrl) | [TapoCtrl-Linux](https://github.com/VoidedKN0X/TapoCtrl-Linux) |
| TextCtrl | Private SMS and MMS messaging | [TextCtrl](https://github.com/VoidedKN0X/TextCtrl) | – |
| TrueCtrl | Monitor and manage your TrueNAS server | [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) | [TrueCtrl-Linux](https://github.com/VoidedKN0X/TrueCtrl-Linux) |
| TubeCtrl | YouTube without ads, with SponsorBlock, Return YouTube Dislike and DeArrow | [TubeCtrl](https://github.com/VoidedKN0X/TubeCtrl) | [TubeCtrl-Linux](https://github.com/VoidedKN0X/TubeCtrl-Linux) |
| VaultCtrl | Bitwarden and Vaultwarden password manager | [VaultCtrl](https://github.com/VoidedKN0X/VaultCtrl) | [VaultCtrl-Linux](https://github.com/VoidedKN0X/VaultCtrl-Linux) |
| WakeCtrl | Keep the screen awake, per app or while charging | [WakeCtrl](https://github.com/VoidedKN0X/WakeCtrl) | – |
| WrtCtrl | Manage your OpenWrt router | [WrtCtrl](https://github.com/VoidedKN0X/WrtCtrl) | [WrtCtrl-Linux](https://github.com/VoidedKN0X/WrtCtrl-Linux) |

## License

ProxCtrl is licensed under the [GNU General Public License v3.0](LICENSE). © VKNXWorks

ProxCtrl is an independent app and isn't made by or affiliated with Proxmox Server Solutions GmbH.

The app uses your phone's own fonts; none are bundled.

The consoles use [noVNC](https://github.com/novnc/noVNC) (MPL-2.0, with [pako](https://github.com/nodeca/pako) under MIT) and [xterm.js](https://github.com/xtermjs/xterm.js) (MIT), bundled unchanged in `app/src/main/assets` with their licence files.
