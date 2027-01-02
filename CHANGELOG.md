# Changelog

What changed in each ProxCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/ProxCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v1.19.7 (2027-01-02)

Checked before this release was published, with a made-up Proxmox server on a computer and test copies shrunk like the released one that can't reach any other address, and without a crash of ProxCtrl. **On a Samsung Galaxy S9:** updated from 1.19.6 with the app lock on: the PIN and the sign-in were kept, a wrong PIN was refused, and the PIN page was whole on its side in three languages. A number with a point or a comma, like "1.5", typed key by key: the field was marked and nothing was sent, and a whole number typed after it arrived at the server as typed. This was done for a new VM (its ID, disk, cores, memory and VLAN tag), for a new container (disk, cores, memory and swap), for the cores, memory and swap of a guest, for a VM's ballooning minimum, for growing a disk, the speed limit for moving one and the ID of a clone. The port to wake a computer waited with "9.5" and was saved with 7; no computer was woken. A panel with choices, at four text sizes on its side and two upright: its last entry took a tap, and "Back" closed it, as it did "Sort and filter" in four views. The switches in light and dark, with and without the wallpaper's colour; the switches and choices in Settings and Notifications, still as set after a restart. **On an Android emulator:** the middle entry of that panel in the same six views, and the numbers of a guest's processor and memory. **Not tried:** a real Proxmox server, TalkBack, and a real finger.

### Fixed
- **A number is kept as you type it.** A field for a whole number left out every sign that isn't a digit, so growing a disk by "1.5" GiB would have grown it by 15, and a grown disk can't be made smaller again. **If you have made a disk larger in ProxCtrl, look once at its size.** Now the field is marked, says why, and the button waits until it's right. This goes for a new VM or container, processor and memory, growing a disk, the speed limit when moving one, the ID of a guest or a clone, VLAN tags and the port to wake a computer.
- A panel from the bottom that is almost as tall as the screen could stick, with the phone on its side and large text: no tap and no Back closed it. It keeps a fixed distance from the top now.
- A container without a limit on its cores says "All of the node's cores". It said "1 core", and a limit of 1 couldn't be saved.
- Less memory than a VM's minimum for ballooning is marked, with that minimum. Proxmox refused it only after saving.
- In light mode, a switch that is on is easier to see: a darker colour behind its white knob.

## v1.19.6 (2026-12-31)

Checked before this release was published, with stand-in servers and made-up guests and test builds shrunk like the released one, without a crash of ProxCtrl.

**On a Samsung Galaxy S9:** the update from 1.19.5 with the app lock on, where the PIN and the login were kept, also after a restart; a wrong PIN, the PIN page on its side, and Cancel and Back while the lock is saved; the password or token field when you add a server and the command on a guest's agent page, upright and on its side; a guest's notes and a snapshot's description typed on its side in English and in German with the largest text, sent, and still there when the phone was turned; the search in the list of guests on its side; and guests shut down and started, also two right after each other.

**On an Android emulator:** the same questions and searches, also in German with the largest text.

**Not tried:** a real Proxmox server, a real fingerprint, and a phone that is really full.

### Fixed
- A field low on a page no longer ends up behind the keyboard: the password or the token secret when you add a server, and the command on a guest's agent page.
- With the phone on its side and the keyboard open, a question with a field to type in shows the field, and its buttons can be scrolled to.
- With the phone on its side and the keyboard open, the title of the list of guests makes room for its search field.

## v1.19.5 (2026-12-30)

Checked before this release was published, with a made-up Proxmox server and test builds shrunk like the released ones, without a crash. **On a Samsung Galaxy S9:** the update from 1.19.4 with the app lock on, where the PIN and the login stayed; a wrong PIN, the lock off and on again, and the lock page on its side in English, German and Dutch; a new ticket that came while the lock went off, in test copies that wait six seconds there (1.19.4 lost the login, 1.19.5 kept it); a phone where 1.19.4 had lost it, updated to 1.19.5, where it said so, and signing in again worked; "Background checks while locked" off and on; with normal and the largest text, a container restarted, a backup and a backup job started, a job and a disk opened to change, and the log with problems only, in dark and light mode; with the largest text, two guests restarted together, the Wake-on-LAN address saved and removed, and "Refresh" for a container's template; the Overview page in German and French, also on its side; and "Rotate" in the console with typing before and after it (1.19.4 left the console). **On an Android emulator:** all other pages, sheets and questions with the largest text in German and French, upright and on their side, in a test build that wasn't shrunk; and a wrong PIN with the phone on its side. **Not tried:** a real Proxmox server, "Wake the node", a real fingerprint, and consoles with the largest text.

**Correction (31 December 2026):** "all other pages, sheets and questions" was too much. Four pages had been measured only with read-only mode on, so without their buttons and questions: choosing what to create, users and access, creating a VM, and backup jobs, each in some of the four combinations of language and direction. They were measured afterwards with their buttons, on the same emulator: nothing was cut off or out of reach.

### Fixed
- **Turning the app lock off could lose a server's login.** If Proxmox gave ProxCtrl a new ticket in the moment the lock went off, that server's whole saved login, its password too, was saved with the lock's key, which is deleted right after. At the next start ProxCtrl asked you to sign in again. It takes a rare moment; it was seen in a test copy that waits there on purpose. Now nothing is saved with that key any more once the lock is being turned off.
- If it did happen to you, ProxCtrl now says that this phone can't open the saved login any more, and what to do.
- **With large text, words no longer stand one letter per line.** In German this happened to the count above the list of guests, to a guest's disks, to the heading of the network chart, and to "Refresh" where a container gets its template.
- **With large text, a guest's power buttons show their whole words**, and so do the buttons for several guests at once. They take two rows then, instead of one with cut-off words. In French, "Back up now" was cut off too.
- With large text, buttons and values that don't fit beside each other go below each other: memory and disk on the Overview page, how long a guest has been running, "Refresh" and "Shell" on the updates page, "Run now" and "Edit" of a backup job, the count of lines in the system log, and the two fields for Wake-on-LAN.
- With large text, more of these is shown before it's cut off: names of disks, storages, templates, backups, updates, services and tasks, notes, and the names and explanations of settings.
- **In the console, "Rotate" keeps the keyboard's place.** With a hardware keyboard, what you typed after it went nowhere, and Enter pressed the Back button, which ended the session.

## v1.19.4 (2026-12-29)

Checked before this release was published, with stand-in servers and made-up guests. On a Samsung Galaxy S9: the update from 1.19.3 with the PIN and a login, wrong PINs, the PIN page on its side, turning the lock off and on, and a restart; starting and stopping a guest, its shell with quick input, pasted text and the phone turned, and a virtual machine's screen; a change on a connection the server had ended; the guest agent with and without an answer; a refused sign-in, with a password and with an API token, in the open app and in the background, with "Retry", "Sign in again" and a proxy's page in between; a running task on the Tasks page and in a guest, and its log while the connection was gone for nine seconds; damaged files of the server list; export and import; adding and removing a server. On an Android emulator: a fingerprint; damaged settings, and "Forgot PIN?" to its end, with Android's own screen lock; damaged files of the server list and of the app lock; the background check without internet and behind a sign-in page, settings that can't be saved, and the pages in German and French up to the largest text. The reset that keeps your servers was tried with a stand-in for the screen lock question. **Not tried:** a real Proxmox server, a real fingerprint or screen lock on a phone, a phone with a separate security chip, a push message from ntfy, and Ctrl+Alt+Del at a virtual machine's screen.

### Fixed
- **Background checks also run while the internet is down.** They waited for a network that reaches the internet, so a Proxmox server at home wasn't checked just then. The other side of it: on a Wi-Fi without internet, a server you reach through the internet can now be reported as not reachable. On a Wi-Fi with a sign-in page, such as in a hotel, no check runs until you have signed in there, and "Check now" says so.
- **A change no longer gets lost on a connection the server has already ended.** Many servers end an unused connection after a few seconds. In 1.19.3, a change or a sign-in with a password right after that could fail, also several times in a row, although the server could be reached and never got it. Now every change gets a new connection. It still goes out only once.
- **Damaged settings no longer keep ProxCtrl on its start page.** ProxCtrl says that they can't be read, keeps the file, and lets you try again or start over. Until then "Confirm changes", "Hide in screenshots" and "Hide in recent apps" count as on, and the background checks and push pause. Without an app PIN, ProxCtrl then asks for the phone's own screen lock once at every start, because it can't know whether the old lock was on.
- **The list of servers and their logins is kept twice.** When neither copy can be read, ProxCtrl says so and can look again, and adding a server puts the damaged files aside instead of writing over them.
- **A damaged file can no longer turn the app lock off.** Android reads such a file as empty, and ProxCtrl then took it for "no PIN was ever set". The lock now has a second copy. If neither can be read, ProxCtrl stays locked and offers the reset with the phone's own screen lock.
- **Turning the app lock off only counts once that's saved.** If it can't be saved, for example on a full phone, the lock stays on with the same PIN and says so.
- **Removing a server only counts when it is gone from this phone.** If that can't be saved, ProxCtrl says so and nothing changes. An answer that was still on the way can't write the login of a removed server back any more, and a login left behind this way is deleted at the next start.
- **A settings file is only written from settings that were read,** and an import says when not everything could be saved.
- **No answer after something in the guest itself:** a command, a freeze or a shutdown through the guest agent isn't in Proxmox's task list, so ProxCtrl now sends you to the guest instead. When a command was started and only its result couldn't be read, you can check again.
- **A sign-in the server refused isn't sent again by itself.** After a wrong password or API token, ProxCtrl's pages and background checks kept sending it, and many servers block you after a few tries. Now ProxCtrl stops, says why, and shows "Sign in again" and "Retry". Retry asks once more, and so does opening the app. When a background check finds it, one notification says that the checks have stopped. When you sign in with a password, a background check still asks once with the old session, but no longer sends the password; so does each push message. A sign-in page of a proxy or VPN in between doesn't count as the server's answer: once it's gone, the checks go on by themselves.
- **Quick input arrives whole at the console, and once.** What the keyboard gave right after each other could reach the shell double or not at all: "ls" and a space became "lsls ". On a Galaxy S9, with letters 8 to 20 milliseconds apart, 1.19.3 got none of 12 lines right and this version all 12; a word with its space 2 to 47 milliseconds after it, 10 of 16 and all 16. About one and a half seconds after you stop typing, the keyboard field starts afresh. A letter that falls into just that moment, some hundredths of a second, can still get lost: 4 of 24 did when aimed at it.
- **After "Retry" the page asks the server at once.** When the server could be used again, the page could go on saying "Wrong username, realm or password" for up to a minute.
- **"Can't reach" goes away by itself when the server answers again.** When Android had started ProxCtrl for a background check without a connection, or you opened it without one, the message stayed until you tapped "Retry", also with the server answering, and buttons that change something stayed off.
- **Turning on fingerprint unlock asks for your app PIN first.** Before, somebody who got hold of the unlocked phone and could add a fingerprint to it could keep a way into ProxCtrl.
- **A sign-in can't stay locked when you turn the app lock off.** Each saved sign-in was read twice; if the phone's secure storage failed just at the second reading, it stayed encrypted with the lock that was going, and ProxCtrl would have asked you to sign in again. Found by reading the code, not seen on a phone.
- When Android closed ProxCtrl behind the page of a saved server, the page no longer asks for its API token again after the PIN.
- A setting that can't be saved, for example on a full phone, says so. The switch only jumped back.
- **The PIN page fits a phone on its side**, with the digits next to the dots. The keys no longer lose their background after a wrong PIN, and a long message that goes away doesn't move them. While a PIN is being saved the page says so, and Cancel and Back wait for it.
- A date inside a sentence keeps its capital: "Dec 14" was "dec 14".
- A long name of a setting isn't cut off after two lines any more with large text.
- The explanation under a switch in the settings isn't cut off any more with large text.
- With the largest text, a value that doesn't fit beside its title goes under it. In German a guest's name was only "…", and on the Node page "RAM" broke in two.
- **A task that is already running shows when you open "Tasks".** It was there, but above the visible part, until you swiped down.
- The Storage page also shows "Sign in again" and "Retry" when it never got an answer. It only had red text.
- In German with large text, the title "Hintergrundprüfungen bei Sperre" breaks between its parts instead of before its last letter.
- A question whose words don't fit on the screen, with large text or the phone on its side, scrolls. The end of it was cut off. With the phone on its side its title scrolls along with the words, and the question is wider. Long buttons stand under each other.

## v1.19.3 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a stand-in server that takes a change and hangs up without an answer: a command in a guest, "Back up now", Reboot and an ISO upload each reached it six times from one tap with 1.19.2, and once with 1.19.3, with the new message each time. The update from 1.19.2 kept the PIN and the login. Snapshots, new guests, settings and deletions use the same code and were not tried on the phone. Not tried: a real Proxmox server.

### Fixed
- **A change is sent once.** When Proxmox had taken a request and the connection broke before its answer, ProxCtrl's network library sent the request again by itself. A command in a guest, a reboot or a backup could then run several times. Now every change goes out once: commands, power actions, backups, snapshots, uploads, settings and deletions.
- **No answer is no longer called a failure.** When a change went out and no answer came, ProxCtrl says that it isn't known whether it was done, and to look at the task list first.

## v1.19.2 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a stand-in server, made-up guests and made-up failures of the secure keys: updating from 1.19.1 with the lock on and a login, with the right and wrong PINs, the wait after five wrong ones and a change of PIN; the keys of the PIN, the login and the offline copies failing, and all of it coming back when they worked again; the way back in with a stand-in for the fingerprint, and the reset with a stand-in for the screen lock, which kept the servers; signing in again, with new offline copies that are encrypted; the form for a server with the phone turned and turned back. **Not seen on a phone with a separate security chip, a real fingerprint or a real screen lock:** the S9 has no such chip and neither of the two set up. Also not tried: a real Proxmox server, an API token, and the message for a phone that only doesn't answer for a moment. This repair of the lock, as released in MemoCtrl 0.16.1, brought one phone with this fault back in.

### Fixed
- **A saved token, password or session is never lost because the phone's secure storage failed for a moment.** ProxCtrl wrote back what it couldn't read as empty, at an unlock or when a session was renewed. Now the saved text stays exactly as it is until you enter the login again.
- **When the phone can't open a saved login, ProxCtrl says so** and sends nothing to that server until you enter it again. The server stays in the list.
- **A damaged list of servers is no longer thrown away.** ProxCtrl says that it can't be read and keeps it beside the new one.
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. ProxCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your servers and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- After a fingerprint was added on the phone, fingerprint unlock turns itself off once the PIN has opened the app, instead of saying so at every lock. Turn it on again in Settings.
- **Turning the phone keeps the page you were on,** with what you typed. It started again when the phone was turned on its side or back.
- A save that fails halfway no longer costs the last good copy of the file.

### Security
- New keys for the PIN and the login are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.
- **Offline copies are always encrypted.** When the phone lost the key they are sealed with, ProxCtrl saved the copies of what your servers last reported, and the notes of its background checks, unencrypted in its own private folder. Now it makes a new key, keeps the old one aside, and seals the ones that were left unencrypted. While the secure storage doesn't answer, nothing is written.

## v1.19.1 (2026-12-23)

Checked before this release was published, with test builds on a Samsung Galaxy S9 and a stand-in Proxmox server: updating from 1.19.0 with the app lock on keeps the sign-in, and the "Users and access" page in Dutch and German at the largest text size.

### Fixed
- **Large text: long page titles are no longer cut off,** such as the Dutch "Gebruikers en toegang" at the largest text size. Titles now use a second line when they need one.

## v1.19.0 (2026-12-23)

Checked on a phone before this release was published: a test build of this version with a made-up Proxmox server, not a real one. After the update from 1.18.0 with an app lock, the sign-in and the guests were still there. In Users and access, a token was removed and a user turned on and off. "Forgot PIN?", with the app stopped right after confirming, left none of the app's files behind. Not tried on a phone: confirming the reset with the phone's screen lock, and giving up a real push address at ntfy.

### Added
- **Users and access** (Node tab): who can sign in, with their groups, expiry date and API tokens, and who has which role where. You can turn a user off or on, and remove an API token, for example of a lost phone; both are asked first. root@pam, and the user and token ProxCtrl itself signs in with, can't be turned off or removed here. Changing needs the `User.Modify` permission.

### Changed
- **"Forgot PIN?" erases everything ProxCtrl keeps on the phone:** every server with its sign-in, what is kept for offline use, the push address and settings. Until now the settings, the push address and the encrypted offline copies stayed behind. The page lists what goes and asks twice. The reset is written down first, and one that was cut off is finished at the next start. With push on, the push address is also given up at ntfy.
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- **The glow around the ring on the Overview** is drawn without a blur now. It looks the same.

## v1.18.0 (2026-12-22)

Checked on a phone against a stand-in Proxmox server before this release was published: every tab and the new pages in dark and light, large text, landscape and four languages, and the update from 1.17.2 with a saved server.

### Added
- **Datacenter and node firewall** (Node tab): see whether each firewall is on, turn it on or off (the app always asks first and says what it means), and add, edit, reorder, switch and delete rules. For the datacenter also **security groups** with their rules, **IP sets** with their addresses, and **aliases**. Seeing them needs `Sys.Audit`, changing them `Sys.Modify`; read-only mode changes nothing.
- **System log** of a node (Node tab, needs `Sys.Syslog`): the newest lines of the journal, new lines added every few seconds while you follow along, a word filter, "Problems only", and earlier lines on request. Nothing is fetched while the page isn't on screen or following is paused.
- **Resource pools**: on servers that use pools, Guests can be filtered by pool, and the search finds guests by their pool's name.
- **Tapping the tab you're already on** takes its page back to the top (bottom bar and side rail).

### Changed
- **A new server on plain HTTP** is only accepted when its address is on your own network (home, VPN); an internet address is refused with the reason, so a password or token never crosses the internet unencrypted. Servers you saved earlier keep working as they were.
- Signing in as `root` now says once, under the username, that this gives the phone every right on the node.
- The keyboard is asked not to learn from what you type in the app.
- Address examples in hints now read 192.168.0.x.

### Fixed
- **The selected tab sometimes lost its name** in the bottom bar after switching tabs (often Overview → Guests); it now always shows when it fits.
- "1 sockets, 16 CPUs" on the node's details now reads "1 socket, 16 CPUs" (also in a VM's resources, in every language).
- Rows that only show information (a firewall rule's details, a long option) are no longer cut off after three lines.
- Times inside a sentence in German and French ("Letzte Prüfung vor 13 Minuten") no longer carry a capital in the middle.
- **The Guests filter and search** are kept when the screen turns or the language or text size changes.
- At large text a meter's name in the guest list ("Disque") no longer breaks in the middle of the word.
- The side rail's tab names keep a margin and shorten cleanly at large text.

### Under the hood
- Releases are now signed with APK signature scheme v3 as well as v2, and every release build checks the app's permissions against a list, its libraries against known vulnerabilities, that the app doesn't log, and runs the unit tests.

## v1.17.2 (2026-12-15)

Checked on a phone with a debug build before this release was published, without a server: the setup screen in large text, landscape and Dutch, and coming back after Android closed the app. The other fixes are the same as in the Ctrl apps checked on the phone, and are checked here in code and unit tests.

### Fixed
- **Opening the app from a notification, link, share or shortcut after Android had closed it in the background** could do nothing; the app now takes it. Rotating the screen no longer takes the same one twice.
- **Large text and larger display size:** every tab of the bottom bar stays whole and tappable. The selected tab's name shows only when it fits; the tab keeps its name for TalkBack either way.
- **Landscape:** screens keep clear of the navigation buttons and the camera cutout at the side of the screen; the background still runs edge to edge.
- **Empty and error messages** stay clear of the bottom bar and scroll when large text doesn't fit them on screen, so their button is always reachable.
- **Password managers** no longer offer to save secrets that aren't your login (API token secrets, a new container's root password, cloud-init secrets and what you type into a console).

## v1.17.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v1.17.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Guest 1337 gets its name in hacker green.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v1.16.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v1.15.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn pair of servers with status lights on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own yellow, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v1.14.3 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text in the cards no longer touches the edge.** The filled cards, such as the Memory and Root disk tiles on the Overview, had space above and below their contents but none on the left and right, so labels, numbers and rows sat right against the card's rounded edge. Every card now keeps 16dp of space on each side, like the design.

## v1.14.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v1.14.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v1.14.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v1.13.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "ProxCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v1.12.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **The CPU history bars under the Overview ring are visible again.** They were still drawn in the dark colour meant for the old coloured card, so on the black background they disappeared; they're now white (black in light mode).

## v1.12.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets ProxCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "ProxCtrl" small and grey instead of the capitalised wordmark.
- **The Overview opens on a glowing ring.** The node's CPU load is now a big number inside a ring that fills to that load, with the thread count under it, like the ring in AdCtrl. The load history bars are still under it.

## v1.11.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** ProxCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** ProxCtrl's accent is now yellow instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint yellow glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v1.10.3 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Built and checked by CI only: nothing here has been run on a phone yet.

### Fixed

- **Leaving an ISO upload really stops it.** If you went back or left the Storage screen (or closed the share window) while an ISO was uploading, the screen went away but the upload kept streaming the whole file to Proxmox in the background, and Proxmox still stored the ISO you thought you had abandoned. Leaving now cancels the upload itself: the connection is closed, Proxmox gets no complete file and stores nothing. An upload that stops making any progress for a minute (a stalled connection) now gives up with an error instead of waiting forever; a slow but moving upload is not affected, and waiting for Proxmox's answer after the last byte still has no time limit.
- **Background checks use your warning levels from the first run.** When Android started ProxCtrl in the background just for a check (no screen open), the disk and memory warning levels could still be the defaults (not yet read from storage), so a check right after a restart could warn at the wrong percentage. The check now reads your saved settings first.
- **"Hide in screenshots" and "Hide in recent apps" hold from the first moment.** Right after opening ProxCtrl (and the Share → ProxCtrl window), for the instant before your settings were read, both protections were briefly lifted. They now stay on until the settings are known, then follow your choice as before.

### Changed

- **Uptimes and task durations are formatted a bit faster.** The short-unit formatter (like "14d 2h") is now made once per language instead of for every row on every refresh, which saves work in the task and guest lists while they update. What you see is the same.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on ProxCtrl's lock screen and remove the servers and the app lock without knowing the PIN (they couldn't see your servers' logins, but they could then add their own). Now the reset first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is reset. If your phone has no screen lock at all, the reset works as before, after the same confirmation. The explanation in the "Forgot your PIN?" dialog says so, in all four languages.

## v1.10.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **Console diagnostics panel.** The bug icon at the top of consoles and the live diagnostics readout it opened (connection state, messages and bytes sent and received, keyboard events, page errors, and its Copy button) are gone, together with everything that collected that data in the background: the counters in the console connection, the error and frame counters in the console pages, and the page's error reports to the app. Consoles, the node shell, VM screens, the extra-keys bar and copying console text work as before.
- **Remote debugging of the console page in test builds.** Test builds could let a computer inspect the console page over USB while the diagnostics panel was open. That switch is gone with the panel, so no build turns it on any more. Release builds never had it.
- **All logging in release builds.** The release build now also strips warning, error and other log lines (until now only verbose, debug and info lines were stripped), including any from libraries. Messages from the console page still never reach the phone's log.

Nothing else changes.

## v1.10.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Subscription and HA warnings in your language.** The Overview warning "Subscription on <node> is …" showed Proxmox's English status word (expired, invalid, suspended) in every language, and "HA: <guest> is in state …" did the same with error and recovery. Both now use the phone's language (Dutch, French, German). Unknown values still show as Proxmox sends them, and "fence" stays as the Proxmox term.
- **Failed-task warning and notification name the task in words.** "Latest: …" under failed tasks on the Overview, and the "Task failed: …" notification, showed the raw Proxmox task type and ID (like `qmstart 101`). They now use the same translated description as the Tasks page (like "VM 101 – Start").
- **Unavailable storage** on the Overview said "On <node>: unknown" in English; it now says Unknown in the phone's language.
- **Uptimes and task durations use your language's short units.** Uptime of nodes and guests and the duration of tasks were always written with English letters (like "14d 2h"). They now use the phone's own short units, so French shows "14j 2h", German its own abbreviations, and English stays as it was.
- **German node line keeps its capitals.** Under the node name on the Overview, the version and uptime line is written in lower case as a style; in German that turned nouns like "Laufzeit" into "laufzeit". German now keeps the words as written.
- **Dutch strings that were missing.** About 45 labels that the Dutch translation didn't have yet (mostly keyboard keys of the console, the VM and container creation steps, the Cluster page and the node's network and boot details) are now in the Dutch file. Most read the same as in English; "QEMU guest agent" is now "QEMU-gastagent", "Service" is "Dienst" and "Legacy BIOS" is "Legacy-BIOS".

## v1.10.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **ProxCtrl in French and German, following the phone's language.** With the phone set to French or German, every screen, message and notification of ProxCtrl is in that language (French with the polite "vous", German with the informal "du"); Dutch and English stay as they were, and any other language still gets English. Under Settings > Apps > ProxCtrl > Language you can also pick English, Dutch, French or German for ProxCtrl alone. Proxmox's own names and technical words (node, VM, CT, LXC, snapshot, HA, SDN, ZFS, Ceph, the privilege names like VM.Audit), the menu paths of the Proxmox web interface, commands, units and the app name are not translated, and what the server itself sends (task logs, service and package names, Proxmox's error messages) stays as Proxmox writes it. The translations were written with this release and have not been read on a phone yet: tell me where a word is off.

## v1.9.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Every new action talks to Proxmox through API calls that were checked against Proxmox's own source code, but none of them has been tried against a real server yet: try each one on a throwaway guest first, never on TrueNAS, Home Assistant or Vaultwarden.

### New

- **Copy and share text from a console.** Terminals (containers, the node shell and VMs with a serial console) have a new copy button at the top. It shows what is on the terminal as ordinary text: long-press to select a part and copy it with Android's own selection handles, or tap **Copy all** or **Share** to send it to another app. **With scrollback** adds up to the last 2,000 lines above the screen. The text is a snapshot; close it to carry on typing. Copied text is marked sensitive so keyboards don't keep it in their clipboard history. A VM's graphical screen is a picture, so it has no text view. Look the text over for passwords or keys before sharing.
- **Delete a guest.** The ⋮ menu on a guest's page has **Delete**. The guest must be stopped and unprotected, and you type its ID before the button works. Two switches: **Remove from jobs** (on: the ID is also taken out of backup jobs, replication and HA) and **Delete unreferenced disks** (off: also delete disks with this ID that the configuration no longer mentions). The guest's backups are never deleted. Needs `VM.Allocate` on the guest; the menu says why when it's greyed out.
- **Firewall rules can be changed.** On a guest's Options and firewall page, rules used to be read-only. With `VM.Config.Network` you can now add a rule (direction, action, a macro or a protocol with ports, source, destination, interface, comment), edit one, switch it on or off with its switch, move it up or down, and delete it; tap a rule for edit, move and delete. A new rule goes to the top of the list, as in Proxmox's web interface. Proxmox checks the values and its answer is shown if it refuses a rule. Rules take effect at once when the guest's firewall is on.
- **Guest agent actions for VMs.** A running VM with the QEMU guest agent turned on gets a **Guest agent** row. The page shows whether the agent answers (with its version), and can **freeze** and **thaw** the guest's file systems (tap **State** to see whether they are frozen), ask the guest's own system for a **clean shutdown** (for guests that ignore the power button), and **run one command** in the guest, showing its exit code, output and errors. Commands run without a shell, as the agent's user; ProxCtrl shows how it split your line into program and arguments and asks before running it. Needs `VM.GuestAgent.FileSystemMgmt` for freeze and thaw and `VM.GuestAgent.Unrestricted` for commands on Proxmox VE 9 (`VM.Monitor` on Proxmox VE 8). The row is hidden in read-only mode, because every agent action is a change.
- **Cloud-init settings for VMs.** A VM with a cloud-init drive (or cloud-init settings) gets a **Cloud-init** row: user, password, SSH public keys, package upgrade, DNS domain and servers and the IP settings of each network device can be changed, and **Regenerate image** writes the cloud-init drive again. The page lists which settings changed since the image was last written. The password is write-only (Proxmox never sends it back), an empty password field changes nothing, and the password dialog is always kept out of screenshots. Needs `VM.Config.Cloudinit`.
- **Pull OCI images for containers** (Proxmox VE 9.1 and newer; the row isn't shown on older versions). On a storage's template page, **Pull an OCI image** asks for an image reference such as `docker.io/library/debian:13` (the tag is required and the reference is checked as you type) and an optional file name, and the node pulls the image from the registry. It then appears with the templates when you create a container. Needs `Datastore.AllocateTemplate` on the storage and `Sys.AccessNetwork` on the node; the row says so when your sign-in lacks them.
- **GPU and PCI passthrough view.** The Node tab has a new **GPU and PCI passthrough** page that shows which card is given to which guest: every graphics card with its address and IOMMU group and the VM it is passed through to (also through resource mappings), or a note that it stays with the host; other passed-through devices; and the containers that are handed host device files (such as `/dev/nvidia0`). Tap a guest to open it. Proxmox doesn't record which card a container's device file belongs to, nor which kernel driver a card is bound to, so the page lists what the configuration says instead of guessing. Read-only; needs `Sys.Audit` on `/`.
- **Backup jobs can be edited.** Each job on the Backup jobs page has an **Edit** button: switch it on or off, change its name, schedule, mode (snapshot, suspend, stop), compression, and which guests it covers (all, only chosen ones, or all except some). Jobs that back up a pool keep their pool. Proxmox asks for `Sys.Modify` on `/` and `Datastore.Allocate` on the job's storage for this, which is more than the token from the README has; without it the button is greyed out and a note says why. Creating and deleting jobs stays in the web interface.
- **Cluster features, only when your server is a cluster.** On a server with more than one node, the Node tab gets a **Cluster** row (members, quorum, high availability, replication jobs and Ceph status; the last three only when they are in use; read-only), and a guest's ⋮ menu gets **Migrate**: pick another online node; a running VM moves live (with a switch to take local disks along), a running container is shut down, moved and started again. On a single node, such as most home servers, none of this is shown. Needs `Sys.Audit` on `/` for the page and `VM.Migrate` for moving. This part could not be tried at all: it was written against Proxmox's source code without a cluster to check it on.
- **Export and import settings.** **Settings → Back up and restore** saves ProxCtrl's own settings to a JSON file and reads one back: guest list sorting and layout, the warning thresholds, the two Hide switches and your notification choices. The file never holds servers, token secrets, passwords, certificates, the app lock or its PIN. Before importing, ProxCtrl lists what would be replaced and asks; an import can't add a server, trust a certificate, allow plain HTTP, switch off a Hide switch or change the app lock.
- **ProxCtrl follows your phone's language: Dutch added.** With the phone set to Dutch (Nederlands), the whole app is in Dutch: every screen, dialog, notification and error message, including everything new in this version. Any other language shows English. There is no language setting in the app; Android picks it. Technical names stay as they are (Proxmox privileges such as `VM.Audit`, key names, units), and Proxmox's own messages (task logs, errors it sends back) stay in the language Proxmox writes them in. The translation was written with this version and not yet read through on a phone, so here and there a sentence may sound off or not fit its button.

### Fixed

- **"Run now" for a backup job with several excluded paths.** The job's list of excluded paths was sent to Proxmox as one value instead of one entry per path, which current Proxmox versions read as a single (wrong) path. It is now sent the way Proxmox expects. Jobs with one or no excluded path were not affected.

## v1.8.1 (2026-11-21)

Built and checked by CI only: not run on a phone when it was published.

### Changed

- **Consoles can be screenshotted.** VM, container and node consoles used to be kept out of screenshots and screen recordings no matter what, which made it impossible to share a log line or an error from a shell. They now follow **Hide in screenshots** (Settings, off by default) like the rest of the app: leave it off to capture console output, turn it on to blank everything. Signing in to a server, creating a container and the lock and PIN screens stay hidden regardless. Keep in mind that a console screenshot shows whatever the shell printed, so check it for passwords or keys before sharing.
- README and SECURITY.md updated to say the same.

## v1.8.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** ProxCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Performance

- **Task log without line wrapping no longer draws the whole log at once.** With wrapping turned off, every line of the log (up to 50,000 for a big backup) was laid out in one block as soon as the task opened, which could freeze the screen for long logs. Each line is now its own row, as it already was with wrapping on, so only the lines on screen are drawn. The lines still scroll sideways together: the longest line is measured once to know how wide the log is, and every row is laid out that wide.
  - **What can look or behave differently:** with wrapping off, a running task now follows new lines at the end of the log the same way as with wrapping on (before, it jumped back to the start of the log at each new line), and the jump-to-end button now appears when you scroll up (before, it never showed without wrapping). A sideways fling stops if the line you flung on scrolls off the screen. If a line contains characters wider than the rest (the log font has no glyph for them), the log can get a little wider when that line first comes on screen.
- **Storage content, a guest's backups and package updates only draw the rows on screen.** These three pages built every row at once inside a scrolling page; a backup storage or an update list with hundreds of entries made opening and scrolling slow. They are now real lazy lists. The grouped cards look the same: each row draws its own piece of the card (rounded top on the first row, rounded bottom on the last, the outline at the sides and the dividing line between rows), and the section title and the note under the card belong to the first and last row.
  - **What can look or behave differently:** nothing is meant to. Things to look at on the phone: the card outline and corners where two rows meet (a hairline gap or a doubled line would be a mistake), the space above and below each card, the filter chips on a storage with more than one content type, pull-to-refresh on a short or empty list, and the task card that appears at the top when you delete a backup.
- **Storage content is sorted once per load.** The split by type and the sort by date ran again on every redraw of the page; they now run once when the list arrives.
- **The guest list is published once per refresh instead of twice.** Every 5-second refresh first marked the list as "loading" and then delivered the result, so the Guests and Overview pages redrew twice even when nothing had changed. The "loading" mark is now only set while there is no list to show yet; no page read it in between.

### Changed

- **Newer build tools and libraries; nothing changes in how ProxCtrl looks or works.** ProxCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore-preferences 1.1.7 → 1.3.0, kotlinx-serialization-json 1.9.0 → 1.13.0 and kotlinx-coroutines-android 1.10.2 → 1.11.0. Everything else stays at its version. No library was added, and CI's Google-free dependency audit still runs on every build.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions ProxCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. ProxCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. The key and the signature scheme (v2) are the same as before, so updates install as usual. Nothing in the app changed.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause was reproduced on DateCtrl: with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home (builds take a minute or two longer), and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.

## v1.7.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **Encryption at rest for what ProxCtrl keeps about your servers.** These files are now stored encrypted on the phone: the offline copy of the guest list and of the Overview for each server (`cache/guests-<server>.json` and `cache/overview-<server>.json`: guest names, IDs, tags, nodes, storages and their usage) and the notes the background check keeps for each server (`notify/<server>.json`: which warnings were already notified, which guests were running, when the last check ran). They're sealed with AES-256-GCM under a random 256-bit data key. That key is stored in `data.key` in the app's private storage, itself encrypted by a key in the Android Keystore that can't be exported (made in the StrongBox security chip when the phone has one). It needs no PIN or fingerprint, so background checks keep working while the phone or the app is locked. It has nothing to do with the app lock, and the key that encrypts your saved logins is not touched.
- **What this protects, and what it doesn't:** a copy of the app's files taken off the phone (a backup image, a forensic copy, another app that got hold of the files) no longer shows your guests, storage and check history in readable form. It does not protect against something that controls ProxCtrl while it runs: the data key is in the app's memory then.
- **Moving over is automatic and can't lose anything that matters.** The first time the updated app starts, each existing file is sealed in the background: the sealed copy is written next to it and synced to storage, read back, decrypted and compared byte for byte, and only then moved over the original in one step. If anything fails, or the app is stopped halfway, the original file stays in use and it's tried again at the next start. New saves are sealed from then on. Files of both kinds are read, so nothing changes on screen.
- **If the key is ever lost** (the Keystore key is gone, or a sealed file is damaged), a sealed file can't be opened. Because everything in these files comes from your Proxmox server, ProxCtrl then treats it as "nothing saved": the file is deleted and the data is read from the server again at the next refresh. For the background check that means it starts fresh, so a warning that is still true can be notified once more. Nothing is asked and nothing on your server changes. The `data.key` file itself is never replaced; while it can't be read, ProxCtrl goes on saving ordinary files exactly as before this change. The same happens on a phone whose Keystore doesn't work at all.
- **Not encrypted, on purpose:**
  - **The list of servers** (name, address, user name, certificate fingerprint) and **which server is open**: plain settings that are read at once on the main thread when the app starts, before anything can be drawn. Sealing them would put the secure hardware in that path and slow every start down, or show the set-up screen for a moment while the key loads. Token secrets, passwords and tickets in the same file were already encrypted and are not touched.
  - **The push registration with ntfy** (the push address and the secret token that proves a message comes from ntfy): read at once, on the main thread, every time ntfy hands over a message. If it couldn't be read, push would stop until you set up the webhook on Proxmox again, so it stays as it was.
  - **Wake-on-LAN settings** (the node's MAC address, broadcast address and port): plain settings read at once when the node page is drawn.
  - **Settings** (theme, sorting, warning levels, notification choices, app lock choices): not content.
  - **The app lock's vault**: already encrypted, not touched.
  - **WorkManager's own database** (Android's schedule of the background check): a database of the library, not ProxCtrl's content.
- **No going back to an older version with these files:** ProxCtrl 1.6.0 and older can't read sealed files. If you install an older version over this one, it finds nothing it can read and starts without the offline copies and with a fresh background check (it reads everything from the server again); it does not crash on them as far as the code shows, but that was not tried. There is nothing to export first: your servers and logins are stored as before and are not affected.
- **What you might notice:** nothing, apart from the points above. The first Keystore use happens in the background, so on phones with a slow security chip the last known state can appear a moment later after a cold start.

## v1.6.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **Home-screen widgets:** the **Node status** and **Pinned guests** widgets are gone. After updating, Android removes them from your home screen (or shows them as unavailable; remove them by hand). Everything they showed is still in the app: the Overview has the node's health, CPU, RAM, disk and uptime, and the Guests tab starts and shuts down guests.
- **Quick Settings tiles:** both tiles are gone, the **ProxCtrl** health tile and the **ProxCtrl guest** tile that started or shut down one guest. The **Widgets and Quick Settings** section in Settings, with *Guest for the Quick Settings tile*, is removed with them.
- **Their background work and saved data:** the 15-minute widget refresh no longer runs, and what the widgets and tiles kept on the phone (the node's last known state, the guests you pinned, the tile's guest) is deleted the first time the updated app starts. Background checks for notifications are not affected.
- **Smaller app:** the widget library (Jetpack Glance) is no longer part of ProxCtrl.
- **Background checks while locked** now only covers notifications. When you turn the app lock on, it starts on only if you use notifications (before, also when a widget was on your home screen).

### Performance

- **Faster start:** opening ProxCtrl (and every background check) no longer decrypts your saved login and sets up the secure connection on the main thread before the first screen can be drawn. Both now happen when the first request is sent, in the background. Nothing changes in how or where logins are stored.
- **No double work at start:** the connection to the active server was built twice when the app started, and the check of what your sign-in may do (`/version` and `/access/permissions`) ran twice. Both now happen once.
- **Quicker Overview refresh:** the guest list and the node list are read at the same time instead of one after the other, and the failed-task and last-backup reads for each node run side by side. The Overview shows the same data.
- **Less writing to storage:** the offline copies of the guest list and the Overview were rewritten on every 5-second refresh. They're now saved at most once a minute (and after every pull to refresh on the Overview), and written to a temporary file first so an interrupted save can't leave a broken file. These copies are only read when the app starts, so what you see at start can be up to a minute older than before.
- **Guests tab:** the list of selected guests is no longer worked out again on every redraw.

## v1.5.0 (2026-11-13)

A Quick Settings tile for one guest, and clearer, safer snapshots.

### New

- **Guest tile:** add **ProxCtrl guest** from your phone's Quick Settings editor and pick its VM or container under **Settings › Widgets and Quick Settings**. With several servers you pick the server first, and the tile stays on that server whichever one is open in ProxCtrl. While the panel is open it shows live whether the guest is running (lit) or stopped. Tap it to start a stopped guest, or to shut a running one down cleanly after a confirmation; every action needs your phone unlocked first. It follows the task Proxmox starts and says so if a start or shut-down fails, or if your sign-in isn't allowed to (it needs `VM.PowerMgmt`). With **Confirm changes** on, a tap opens ProxCtrl's own question instead.
- **Long-press a ProxCtrl tile** to open ProxCtrl: the guest tile opens its setting, the health tile the Overview.

### Changed

- **Rolling back a snapshot names the guest and the snapshot** (with the snapshot's date) and says plainly that every change on the guest since then is lost and your other snapshots are kept, before you type the guest ID. Deleting names the guest too.
- **Clearer permission messages for snapshots:** when your token or user can't list, take, roll back or delete snapshots, ProxCtrl says which privilege it needs (`VM.Audit`, `VM.Snapshot` or `VM.Snapshot.Rollback`) on which guest, instead of only "Not allowed".
- **Snapshot names are checked as you type**, with the reason when one can't be used (too short or long, not starting with a letter, a character Proxmox doesn't accept, a reserved name, or already taken).

### Fixed

- **Snapshot names with a dash** (such as `before-upgrade`) were offered as valid but refused by Proxmox; ProxCtrl now follows Proxmox's rule (letters, digits and `_` only) and refuses `current` and `pending`, which Proxmox reserves.
## v1.4.9 (2026-11-13)

A security and privacy check-up. Nothing works differently, and you don't need to sign in again.

### Security

- **Logins in the phone's security chip:** on phones with StrongBox (a separate security chip, such as Titan M on Pixels), the key that encrypts your saved token secrets and passwords is now made inside that chip, and falls back to the normal Android Keystore on phones without one. This applies when the key is first made (a new install, or after clearing ProxCtrl's data); logins you already saved stay encrypted with the key they have.
- **Widgets only take updates from Android:** the node status and pinned guests widgets no longer accept refresh requests from other apps, only from Android's own widget service. They look and work the same.
- **Checked build tools:** the build now also checks the SHA-256 of the Gradle build tool it downloads, as it already did for every library.

### Performance

- Reading a saved login no longer opens the Android Keystore again each time, so background checks, widgets and the tile start their requests a little sooner.

## v1.4.8 (2026-11-12)

### Fixed

- **The "Upload to Proxmox" share screen is readable in the dark theme.** When you share an ISO or image to ProxCtrl from another app, the title and some of the text were drawn in black on the dark background. Text now takes its colour from the theme everywhere in the app.

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters ProxCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v1.4.7 (2026-11-05)

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so ProxCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates. On Android 15 and newer everything works as before.

## v1.4.6 (2026-11-05)

More protection for the PIN screen, "Confirm changes" and the confirmations of actions that can't be undone. ProxCtrl works exactly as before.

### Security

- **No floating windows over the PIN screen and confirmations.** While the lock screen, choosing or changing the app PIN, **Confirm changes**, signing in to a server, creating a container with its root password, or a confirmation such as shut down, stop, reboot, delete, restore, roll back or remove a server is showing, other apps' floating windows such as chat heads and "draw over other apps" overlays are hidden, so no app can cover or imitate these screens to trick a tap or watch your PIN. They come back as soon as the screen closes, and other screens, including consoles, aren't affected (Android 12+, no prompt).
- **The PIN screens are hidden from apps that read the screen.** On Android 14+, apps that use Android's accessibility features to read other apps' screens can't see the lock, PIN and **Confirm changes** screens. Real accessibility tools such as screen readers still work there, and password managers can still fill the sign-in and new-container password fields.
- **Shared ISO files must really belong to the app sharing them.** On Android 15+, Android itself now refuses a share to ProxCtrl when the sending app passes along a file it isn't allowed to open itself, so another app can't use ProxCtrl to upload files it has no access to. Sharing an ISO from your file manager or browser works as before.
- **Stricter requests from other apps.** On Android 16+, other apps can only open ProxCtrl with the requests it declares (opening the app, its own guest links, sharing an ISO, the widgets, the quick settings tile and push from your UnifiedPush app), not with made-up requests aimed directly at its parts.

### Project

- **Every library checked:** the build now refuses any library or build plugin whose SHA-256 doesn't match the one recorded in the repo (`gradle/verification-metadata.xml`).
- **README:** a "Check a download" note (the APK's SHA-256 in the release notes and `gh attestation verify`), the new permission in the permissions table, and how the dependency checksums are updated.

## Project updates (2026-11-05)

### Project

- **Releases can be checked against this repo.** From the next release on, the release notes list the APK's SHA-256 checksum, and each APK gets a signed build provenance attestation from GitHub: `gh attestation verify <apk> -R VoidedKN0X/ProxCtrl` shows it was built by this repo's build workflow from the tagged commit. The release is now published with GitHub's own `gh` tool instead of a third-party action.
- **Least privilege in CI:** every workflow starts with no permissions, and each job gets only what it needs. Only the job that publishes a release can write to the repo, and only it can create attestations.
- **Workflow security check:** a new workflow runs zizmor, a security linter for GitHub Actions, on every change to the workflows. zizmor is installed at one pinned version, checked against its published file hashes.
- **Code scanning:** GitHub's CodeQL analyses the Kotlin code weekly and on every app change; results go to the repo's Security tab and never block a release.
- **Dependency verification:** a new, manually started workflow records the SHA-256 checksum of every library and plugin the build downloads, so the build can refuse anything that doesn't match. No app changes, so no new version.

## v1.4.5 (2026-11-05)

Security fixes for the app lock. ProxCtrl works exactly as before.

### Security

- **An open console no longer takes typing behind the lock screen.** When ProxCtrl locked while a console or node shell was open, the console was hidden but still listening: a hardware or Bluetooth keyboard, or the phone keyboard if it was still up, could type into the live shell behind the PIN screen, and Tab or the arrow keys could move to buttons hidden behind it. Now locking drops the keyboard focus and closes the keyboard, every key press is ignored while the lock (or a PIN screen) covers the app, and nothing typed is sent to the server until you unlock. The console stays connected behind the lock, and after unlocking you carry on where you were (a terminal that had the keyboard up gets it back).
- **"Confirm changes" asks again after the app locks.** One confirmation covers the next minute, but that minute used to carry over when ProxCtrl locked and was unlocked again. Locking now ends it, so the next change after a lock always asks for your fingerprint or PIN (unlocking still counts as a confirmation, as before).
- **The push-notification registration with ntfy is tied to ProxCtrl.** The identity token ProxCtrl hands ntfy when it registers for push now names ProxCtrl as its only possible receiver. ntfy never used it to send anything, and push notifications work as before.

## v1.4.4 (2026-11-05)

A security and privacy check of the whole app and its repo. ProxCtrl works exactly as before.

### Security

- **Two unused permissions removed.** ProxCtrl no longer has **Use fingerprint hardware** (`USE_FINGERPRINT`), an old permission that only Android 8 and older use (fingerprint unlock goes through **Use biometrics**, which stays), or **Run foreground service** (`FOREGROUND_SERVICE`), which the background-work library added but ProxCtrl's background checks never use. Fingerprint unlock, background checks and widgets work exactly as before.
- **Release builds no longer write debug or info messages to the phone's log**, from ProxCtrl or from the libraries it uses. ProxCtrl itself never logged your token, server address or console output, and now nothing from its libraries ends up there either.
- **One less entry point for other tools.** A receiver that the baseline-profile library adds for adb and app-store tooling is removed. Only the system could use it, but ProxCtrl doesn't need it.

### Project

- **Build checks:** every build now verifies that the Gradle wrapper is an official Gradle release, and checks that no Google Play services, Firebase, ML Kit, Play Core or Tink library has made it into the app.
- **Repo:** Google service files are ignored by git, next to the signing keys that already were, so they can't be committed by accident.
- **README:** the permissions table now lists every permission the app has, including keeping the phone awake during a background check and setting the checks up again after a restart, the Privacy section says ProxCtrl is Google-free and has no update check, and the Ctrl series list has every app in the series, including CallCtrl, ClockCtrl, ContactCtrl, DateCtrl, LijnCtrl, MailCtrl, RecorderCtrl and TextCtrl.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## Project updates (2026-11-02)

No new app version: these changes are to the repo only.

- **New SECURITY.md**: how to report a security problem privately (through GitHub's **Report a vulnerability**), which versions get fixes, what counts as a security problem in ProxCtrl, and the release key's SHA-256 fingerprint.
- **Issue forms**: bug reports and feature requests now use short forms (ProxCtrl version, Android version and phone, Proxmox VE version, where you installed it from), with a reminder to remove server addresses, tokens and passwords. Blank issues are off, and security problems point to the private report instead.
- **README**: the Install steps now say exactly which file to download from a release (the `.apk` under **Assets**, not the "Source code" files). New **Is it safe to install?** section (open source, built by GitHub Actions, always signed with the same key and its fingerprint, and what each permission is for) and **How ProxCtrl is made** section. The empty Screenshots section is gone, the Support section links the issue forms and SECURITY.md, the Ctrl series table lists every app, and the License section says ProxCtrl isn't made by or affiliated with Proxmox Server Solutions GmbH.

## v1.4.3 (2026-11-02)

### Fixed

- **Popup menus no longer show a grey box**: the menus behind the ⋮ buttons and the drop-down lists still used Material's default shadow, which was drawn as a grey, square-ish edge around them (most visible in light mode). Every popup menu now has the Signal look: a flat card in the surface colour (dark grey in dark mode, white in light mode), 16dp rounded corners, a thin border and no shadow. Menu text is in the normal text colour, icons in grey, and options you can't use right now are greyed out. What the menus do hasn't changed.
- The menus this covers: the Node tab's ⋮ menu (Wake-on-LAN), each service's ⋮ menu on the node's Services page, the guest page's ⋮ menu at the top and the ⋮ menu next to its power buttons, the ⋮ menu on each backup and each snapshot, the filter drop-downs on the Tasks list, the storage list when restoring a backup, and the storage list in Share → ProxCtrl.

## v1.4.2 (2026-10-25)

Crash fixes for closing and leaving the app, safer dialogs with the app lock, fixes for creating containers and moving disks, and plain HTTP for a Proxmox server behind a reverse proxy on your home network, after a warning. (These changes were prepared as 1.4.1 and 1.4.2; 1.4.1 was never released on its own.)

### Fixed

- **No crash when closing ProxCtrl with the app lock on.** With **Lock again** set to "As soon as you leave", pressing Back on the first screen or swiping ProxCtrl away from recent apps could crash it, because the lock screen (or a dialog) tried to open on a screen that was already closing. The app still locks; it just doesn't try to show anything while it closes, and opens locked next time.
- **The fingerprint prompt can't crash ProxCtrl.** If Android refuses to show the fingerprint prompt (for example while you're leaving the app), the lock screen and Settings now show the usual error message instead of crashing, and the PIN keeps working.
- **Dialogs no longer stay on top of the lock screen.** A dialog, menu or bottom sheet that was open when ProxCtrl locked (or when a PIN or **Confirm changes** screen came up) used to stay on top of the lock screen, where it could still be tapped. It now waits behind the lock and comes back, as it was, after you unlock.
- **A console is hidden while ProxCtrl is locked.** An open console or node shell is now hidden behind the lock screen and the PIN screens too, and shows again after unlocking.
- **Odd answers from a server or a proxy are an error message, not a crash.** A connection that breaks while an answer is being read, or an answer that isn't what Proxmox normally sends (for example from a reverse proxy), now shows the usual error card everywhere, including at sign-in.
- **Background work can't crash the app.** A failure in work that runs on its own (refreshing the widgets and the tile, saving a setting, handling a push from ntfy, starting up) is now ignored until the next try instead of closing ProxCtrl, also while it's closing.
- **Links from other apps can't crash ProxCtrl.** A link, widget button or shared file from another app whose contents can't be read is now ignored.
- **New container: the root password isn't lost silently.** If Android closed ProxCtrl in the background while you were in the container wizard, the password you typed (which is never saved) was gone but the wizard still let you create the container without it. The wizard now goes back to **Login** to ask for it again, and **Create** stays off until the login step is complete.
- **"ID already in use" only when it really is.** In the create wizards and the clone dialog, a network hiccup (or typing the ID quickly) could flag a free ID as already in use. Now only Proxmox's own answer that the ID is taken does.
- **Moving a TPM disk.** Proxmox can't move a VM's TPM state while the VM is running, so its **Move** button now only shows while the VM is stopped. The format choice no longer shows for TPM state either, because it's always raw.

### Changed

- Internal cleanup: removed 19 unused texts.
- **http:// addresses are accepted.** Proxmox itself always uses HTTPS, but if you reach it through a reverse proxy that only speaks plain HTTP on your home network, you can now enter an address like `http://pve.lan` (port 80 unless you type another one) instead of getting "Proxmox VE only uses HTTPS". Leaving the scheme out still means HTTPS on port 8006, and `https://` addresses work as before, including trusting a self-signed certificate by its fingerprint.
- **A warning before the first unencrypted connection.** When you tap **Connect** for an `http://` address, ProxCtrl first asks **Use an unencrypted connection?**: your API token or password, your session and everything you see and change (consoles and ISO uploads too) would travel unencrypted, which is fine on your home network or a VPN but risky anywhere else. Nothing, not even the sign-in options, is sent to the address until you tap **Use HTTP**. Your answer is remembered for that server, so editing it later doesn't ask again.
- **"Not encrypted (HTTP)" label.** A server with an `http://` address shows **Not encrypted (HTTP)** under **Settings › Servers** and under the server on the **You** page, and the address field says so while you type one.
- **Consoles, uploads, widgets and notifications work with an HTTP server.** Container and VM consoles and the node shell connect without encryption to such a server, and ISO uploads (also when sharing an ISO to ProxCtrl), the widgets, the Quick Settings tile and the background checks for notifications use it as well.

### Security

- **Push from ntfy is checked more strictly.** Nothing is accepted before ntfy has given ProxCtrl a push address, and the secret token in every push is compared in a way that doesn't leak how much of it was right.
- **One unneeded component removed.** WorkManager's diagnostics receiver (only useful for developer dumps over USB) is no longer part of the app.
- **HTTP only where you chose it.** ProxCtrl checks every connection, including consoles, uploads and background checks: plain HTTP only goes to a server address you accepted it for, an HTTPS server is never switched to HTTP, and nothing that started over HTTPS can end up on HTTP. Anything else is refused with "Blocked an unencrypted (HTTP) connection" and nothing is sent.
- **Logins never follow a changed address.** As before, a saved token secret is only sent to the exact address it was saved for: changing a server from `https://` to `http://` (or the other way round) needs the secret typed again, and a pinned certificate is dropped for an `http://` address, where it can't apply.

## v1.4.0 (2026-10-25)

ProxCtrl can now **create containers and VMs** and **move disks between storages**.

### New

- **Create button on Guests**: a violet + button at the bottom right of the Guests tab (hidden in read-only mode and while selecting guests) opens **Create**, with three choices: **New container**, **New VM**, and **From a template**. If your sign-in lacks `VM.Allocate`, the page says so and the wizards stay closed.
- **New container wizard** (eight steps, with Back and Next; the system back gesture goes to the previous step):
  - **Template**: pick a template storage, then a container template on it. **Download templates** opens the existing template list for that storage (needs `Datastore.AllocateTemplate`); come back and tap **Refresh** to see it. What you entered so far is kept.
  - **General**: the ID (the next free one is filled in; an ID in use is flagged), the hostname, **Unprivileged container** (on by default) and **Nesting** (on by default; needed by modern systemd and Docker). Turning unprivileged off explains that it needs `Sys.Modify` on `/` and turns nesting off, because only root@pam can set features on privileged containers.
  - **Login**: a root password (typed twice, at least 5 characters), SSH public keys (one per line), or both. The password is sent to Proxmox once and never saved, and the whole wizard is kept out of screenshots and the recent-apps preview.
  - **Disk**: the storage for the root disk (only storages that can hold containers; ones your sign-in can't allocate on are greyed out) and its size in GiB.
  - **CPU and memory**: cores, memory with quick picks, and swap.
  - **Network**: the bridge (picked from the node's bridges, or typed when the sign-in can't list them), an optional VLAN tag, the firewall switch, IPv4 (DHCP, static with optional gateway, or none) and IPv6 (none, SLAAC, DHCP, or static with optional gateway).
  - **DNS**: an optional DNS domain and DNS servers; empty uses the node's settings.
  - **Confirm**: a summary of everything, **Start after creating** (on by default), and the privileges your sign-in seems to lack for these choices.
- **New VM wizard** (eight steps):
  - **General**: ID (next free one filled in) and name.
  - **OS**: guest OS type (Linux, Windows 11/10/8/7, Solaris, Other) and an ISO from any ISO storage, or **No CD/DVD**. Picking Windows 11 turns on UEFI, Secure Boot keys and a TPM, as the web UI does.
  - **System**: SeaBIOS or OVMF (UEFI); with OVMF, the EFI disk's storage, **Pre-enroll Secure Boot keys** and **TPM 2.0**; machine type q35 (default) or i440fx; SCSI controller (VirtIO SCSI single by default, VirtIO SCSI, LSI 53C895A, LSI 53C810, MegaRAID SAS, VMware PVSCSI); and the **QEMU guest agent** switch (on by default).
  - **Disk**: bus (SCSI, VirtIO Block, SATA, IDE), storage (only storages that hold VM images), size in GiB, and the format (qcow2, raw, vmdk) on file storages such as directories, NFS and CIFS. VirtIO disks get an IO thread, as in the web UI.
  - **CPU**: sockets, cores per socket and CPU type (x86-64-v2-AES by default, x86-64-v3, x86-64-v4, host, kvm64, qemu64, or any other you type).
  - **Memory**: memory with quick picks, **Ballooning** (on by default) and an optional ballooning minimum.
  - **Network**: bridge, VLAN tag, firewall and the model (VirtIO, Intel E1000/E1000E, Realtek RTL8139, VMware vmxnet3).
  - **Confirm**: a summary, **Start after creating** (off by default) and any privileges that seem to be missing.
- **From a template**: every template on the server is listed; tapping one opens the existing clone dialog (ID, name, full or linked clone, target storage). Templates your sign-in can't clone say "needs VM.Clone".
- **The task log opens after creating**: as soon as Proxmox accepts a new container, VM or clone, ProxCtrl opens that task's live log (the same screen as in Tasks), and the Create pages close behind it. The guest list refreshes too.
- **Clear permission errors**: before creating, the last step lists each privilege your sign-in seems to lack and where (for example "SDN.Use on /sdn/zones/localnetwork/vmbr0"); you can still try, since Proxmox decides. If Proxmox refuses, a red card shows "Your sign-in isn't allowed to do this" with Proxmox's own message, and you stay on the page to change your choices.
- **Move disks to another storage**: on a guest's page, each disk in Resources has a **Move** button next to Grow (needs `VM.Config.Disk`). The dialog lists only other active storages on the guest's node that can hold the disk (VM images, or container directories), with their free space; ones without `Datastore.AllocateSpace` are greyed out. For VMs moving to a file storage you can keep the format or pick qcow2, raw or vmdk. **Delete the original** (off by default; otherwise the old disk stays as an unused disk) is blocked when the guest has snapshots, as Proxmox requires. An optional **speed limit** in MiB/s overrides the storage or datacenter limit. A second dialog confirms the move, and the task card follows it to the end. VMs can move disks while running; for running containers the page says to stop them first. EFI and TPM disks of VMs can be moved too; bind mounts can't.

### Changed

- The README lists the privileges for creating guests and moving disks (`VM.Config.Network`, `VM.Config.HWType`, `SDN.Use` on `/sdn/zones/localnetwork`), and the command that adds them to the operator role.
- The guest list has a little more room at the bottom so the + button never covers the last guest.

### Removed

- An unused placeholder screen for tabs that weren't built yet (and its two texts) was removed from the code. Nothing changes on screen.

## v1.3.0 (2026-10-25)

ProxCtrl now has a **light mode that follows the device theme**. The home-screen widgets get the Signal look too.

### New

- **Light mode that follows the device theme**: ProxCtrl now switches between Signal dark and the new **Signal light** by itself, whenever your phone switches between dark and light mode (including scheduled or sunset switching). There's no setting for it and no theme picker: it always follows the phone. Wallpaper colours (Material You) stay off.
- **Signal light colours**: a warm off-white background (#F5F5F1), white cards with a thin grey border, near-black text and grey secondary text. The violet accent (#B48CFF) still fills the most important things (the CPU card on the Overview, main buttons, the selected tab, switches that are on, the PIN dots, the profile picture on the You page), with dark content on it, the same as in dark mode. Where the accent is text or an icon on a light background (the slash in PROX/CTRL, RUN states, checkmarks, the focused text field, the fingerprint key on the lock screen, chart lines), it's a deeper violet (#6A3BDB) so it stays readable on white. Warnings are a darker amber and errors a darker red in light mode.
- **Every screen in both modes**: Overview, Guests, Storage, Tasks, Node and every page behind them, the You page and Settings, dialogs, bottom sheets, text fields, switches (light grey track with a grey knob when off), progress bars (light track, dark fill), the floating tab bar (white with a thin border), the lock screen (white keys, light grey empty PIN squares), Confirm changes, Share → ProxCtrl and the pinned guests widget's settings.
- **Status and navigation bars follow too**: their colour is the app's background, with light icons in dark mode and dark icons in light mode. The window behind the app as it starts also matches, so there's no dark flash in light mode.

### Changed

- **Home-screen widgets in the Signal look**, light or dark with the phone: a card with a thin border and rounded corners, small upper-case mono labels, square status dots (violet when running or healthy, grey when stopped, amber or red for problems), 6dp bars (the CPU bar in violet, RAM and disk in the text colour) and mono times. The node status widget shows the health ("ALL GOOD", "2 ISSUES") and uptime on top and the node's name in large type. In the pinned guests widget each guest shows its ID in mono, its name and its state, and **Start** is a violet button while **Shut down** is a grey one. "ProxCtrl is locked" uses the same card. Widgets already on your home screen change at their next update.
- **Notifications** use the Signal violet as their accent colour.
- **Consoles stay dark**: the VM and container consoles and the node shell are terminals, so they keep their dark look (and light status bar icons) in light mode too, like a photo or video viewer. Everything else follows the phone.

### Removed

- The frosted-glass blur library (haze) is no longer part of ProxCtrl. The tab bar hasn't used it since 1.2.0, so nothing changes on screen, but the app is a little smaller.

## v1.2.0 (2026-10-25)

ProxCtrl gets the new **Ctrl / Signal** look shared by every Ctrl app: near-black, one violet accent, square-cornered shapes and two new fonts. Only the look changed. Every screen, feature, setting and button works as before.

### Changed

- **New colours**: a near-black background (#08080A), dark grey cards (#141417) with a thin border, off-white text, and one violet accent (#B48CFF) for whatever matters most: the selected tab, switches that are on, main buttons, running guests and healthy nodes. Warnings stay yellow and failures red, so problems still stand out. Stopped guests and offline items are grey.
- **New fonts**: Space Grotesk for all text and headings, and JetBrains Mono for numbers, IDs, states, section labels and the PROX/CTRL wordmark. Both are bundled in the app (nothing is downloaded, no Google Fonts). They replace Manrope.
- **Top of every tab**: the PROX/CTRL wordmark on the left (with a violet slash) and your profile picture on the right as a rounded square with your server's initial, with a small violet square while ProxCtrl is connected. Tapping it still opens the You page with your servers, Settings and About. Tab titles are bigger and bolder below it.
- **Overview**: each node now starts with its status ("NODE · ONLINE") and its name in large type, with the Proxmox VE version and uptime below. CPU load is a big violet card with the percentage in large numbers, the thread count and a bar chart of the last CPU readings. Memory and root disk are two cards side by side with used / total and a bar. Kernel, IO delay, load, swap and the CPU, memory and network trends are in a Details card below. The node shell button sits next to the node's name.
- **Overview guests list**: under "Needs attention", a Guests list shows your first guests by ID, each with its name and a RUN / STOP / PAUSE state with a small square (violet when running). Tap a guest to open it, or the heading ("3 / 4 RUNNING") to open the Guests tab.
- **Tab bar**: a floating dark bar with rounded corners, a bit higher above the bottom of the screen. The selected tab is a violet block with its icon and name; the other tabs show their icon only. On tablets and in landscape the side rail uses the same colours.
- **Pushed screens** (guest, node pages, storage, tasks, settings and so on) have a square back button and the title next to it, instead of the Material top bar.
- **Cards and settings groups**: rounded cards (22dp corners) with a thin border, section headings in small upper-case mono type ("PRIVACY", "NOTIFICATIONS"), and thin lines between rows. Icons in rows are plain outlined icons instead of coloured circles.
- **Switches**: new rounded-square switches. On is a violet track with a dark knob, off is a dark track with a grey knob. The whole row is still one switch for TalkBack.
- **Buttons**: main buttons are violet with dark text and rounded corners (Support, Unlock, Done). Secondary buttons (Stop, Run now, Refresh, Copy, Load more and so on) are dark with a thin border.
- **Text fields**: dark fill with a thin border and rounded corners; the border and cursor turn violet while you type.
- **Progress and usage bars**: 6dp bars with rounded ends on a dark track (CPU, memory, disk, uploads, running tasks).
- **Status dots** are now small squares instead of circles.
- **Dialogs and bottom sheets**: dark cards with large rounded corners and a thin border.
- **Charts** draw in violet and off-white.
- **Lock screen**: a violet rounded square with a lock, "VKNXWORKS · CTRL" and "Locked" in large type, and the PIN shown as small squares that fill in violet. The keypad uses large rounded keys in mono type, three across. When fingerprint unlock is on, the fingerprint key sits bottom left on the keypad (outlined in violet) instead of a "Use fingerprint" button below; delete is bottom right. For PINs that aren't checked automatically, the bottom-left key turns into a violet OK key once enough digits are entered. "Confirm changes" and choosing or changing your PIN use the same keypad. How the lock works hasn't changed.
- **You page**: a close button and "PROFILE" at the top, then a violet avatar with your server's initial, its name and its address in mono type. **Support ProxCtrl** is now a violet button at the bottom instead of a row in About, with the version and "GOOGLE-FREE · TELEMETRY-FREE · ARM64" below it.
- **Status and navigation bars** always show the app's background with light icons.

### Removed

- **Theme and wallpaper colours**: the Signal look is dark only, so the **Appearance** section in Settings (Theme: Follow system / Dark / Light / Pure black, and Use wallpaper colours) is gone. ProxCtrl no longer follows the system's light mode or your wallpaper colours. Your old choice is kept in the settings file but no longer does anything.

### Licences

- Space Grotesk and JetBrains Mono are licensed under the SIL Open Font License 1.1. Their licence texts are in the repository (`FONT-LICENSE-SpaceGrotesk.txt`, `FONT-LICENSE-JetBrainsMono.txt`) and inside the app (`assets/licenses/`). The Manrope font and its licence were removed.

## v1.1.10 (2026-10-22)

### Fixed

- **ProxCtrl now really asks to show notifications**: on Android 13 and later an app can only show notifications after you allow it, and ProxCtrl only asked when you turned **Check in the background** or **Push from Proxmox** on. If that question was missed or answered with no, checks and push messages kept arriving but every alert (node or guest down, high CPU, storage, backups, updates and Proxmox's own notifications) was silently dropped. With background checks or push on, ProxCtrl now asks once by itself as soon as it's unlocked, and never again after that, so it doesn't nag on every start.
- **Allow notifications always does something**: once you'd said no twice, Android stops showing its question, and the **Allow notifications** button on the Notifications screen did nothing at all. It now opens ProxCtrl's notification settings in Android when the question can't be shown any more (and when notifications are turned off there), and the app lock doesn't lock you out when you come back.

### Changed

- **Notification switches show the truth**: while notifications are blocked, **Check in the background**, **Push from Proxmox** and the event switches show as off, because nothing can reach you, and the red banner at the top explains why. The push address and setup commands are hidden until notifications are allowed. Turning any of the switches on asks for the permission (or opens Android's settings when it can't ask any more). As soon as you allow notifications, the switches show your saved choices again; you don't have to set anything twice.
- **Settings shows when notifications are blocked**: the **Notifications** row in Settings reads "Notifications are blocked: tap to allow them" while background checks or push are on but ProxCtrl can't show notifications.

## v1.1.9 (2026-10-21)

### Fixed

- **Fingerprint unlock works again after you leave the app**: once you'd left ProxCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** did nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while ProxCtrl was still coming back on screen, and the phone dropped it without answering, which left ProxCtrl waiting for an answer that never came. Now the prompt only opens once ProxCtrl is fully back on screen, a prompt that never answered can't block the next one, and the lock screen offers your fingerprint again every time you come back to it, not just the first time after it locked.
- **Confirm changes asks for your fingerprint again after you leave the app**: the same fix applies to the **Confirm changes** screen. If you leave ProxCtrl while it's asking and come back, it offers your fingerprint again, and **Use fingerprint** always works.
- **The one-time unlock with the phone's screen lock (after updating from the old app lock) is asked for again when you come back**, and can't get stuck in the same way.

## v1.1.8 (2026-10-21)

### Security

- **Sharing an ISO only accepts files from other apps**: the Share → ProxCtrl screen accepted any address another app handed it, including `file://` addresses and ProxCtrl's own files, so another app could get ProxCtrl to upload one of its private files to your server. It now only takes files offered by another app (a `content://` address that doesn't belong to ProxCtrl, also when written with a user number in front), and otherwise says there's no file to upload.
- **Only the pinned guests widget can open the Start / Shut down question**: any app could open ProxCtrl straight into "Start …?" or "Shut down …?" for one of your guests. Nothing happened without your confirmation, but the question could be made to pop up out of nowhere. The widget's buttons now carry a secret only ProxCtrl knows, and requests without it are ignored. Widgets already on your home screen pick it up at their next update (about every 15 minutes, or when you open ProxCtrl).
- **Widgets and the tile say "ProxCtrl is locked" while it's locked**: with the app lock on and *Background checks while locked* off, the node status and pinned guests widgets kept showing your guests' names and the node's last known state, and the Quick Settings tile the node's name and health, while ProxCtrl was locked. They now only say "ProxCtrl is locked" until you unlock it, then show your server again.
- **Your server logins are always sealed with the app lock**: if ProxCtrl was stopped in the split second between setting up the app lock and encrypting your server logins with the PIN, they could stay encrypted with the Android Keystore only. ProxCtrl now checks every time you unlock and seals anything that was missed.

## v1.1.7 (2026-10-21)

### Fixed

- **Clear message when a certificate can't be read**: when you add a server with a self-signed or changed certificate and the app can't fetch that certificate to show you, it now says either that it can't reach the server (check the address and network) or that it couldn't read the certificate the server presents. Before, it showed the phone's raw technical error text, or just the server's address.

## v1.1.6 (2026-10-21)

### Changed

- **The page behind your profile picture is now called You**, the same name as in every Ctrl app (before: "Account"). It still holds your servers, read-only mode, what your sign-in may do, **Settings** and **About**, and the profile picture at the top right of every tab is still the only way into Settings. Screen readers now announce the profile picture as "You" instead of "Account and settings".
- **README**: Getting started now says what's behind the profile picture, and the app lock and Support sections say to tap your profile picture.

## v1.1.5 (2026-10-21)

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in **Settings > Privacy and security**, both off by default. **Hide in screenshots** makes screenshots and screen recordings show a blank screen (the recent-apps view too). **Hide in recent apps** only shows a blank card in the recent-apps view, so screenshots still work. They replace "Hide in screenshots and recent apps".
- **What changes if you never touched it:** the old switch was on by default, so ProxCtrl used to block every screenshot and always showed a blank card in recent apps. Both new switches start off, so screenshots of ProxCtrl now work and recent apps shows a preview. Turn both switches on to keep the old behaviour. With the app lock on, recent apps still always shows a blank card, because a preview there would show your servers without the PIN.
- Signing in to a server, consoles, the node shell and the lock and PIN screens are still always kept out of screenshots and recordings, whatever the switches say. Sharing an ISO and the pinned guests widget's settings follow the same switches.

## v1.1.4 (2026-10-21)

Settings now follow the same layout as the other Ctrl apps, and the lock screen is better protected.

### Changed

- **Settings are in the same order as in every Ctrl app:** Appearance first, then Notifications, then **Privacy and security**, then Warnings and Widgets. Privacy and security now holds everything that was under Privacy and App lock, in the same order as the other apps: App lock, Change app PIN, Unlock with fingerprint, Lock again, Confirm changes, Background checks while locked, and Hide in screenshots and recent apps.
- **"Hide content in screenshots & recents" is now called "Hide in screenshots and recent apps"**, and "Dynamic colour" is now **Use wallpaper colours**, the same names as in the other Ctrl apps. Both work as before.
- **The lock screen after updating from the old app lock** looks like the PIN screen and the other Ctrl apps: the same lock badge, and a full-width **Unlock** button.

### Security

- **The lock screen and every PIN screen are always kept out of screenshots and screen recordings**, also with "Hide in screenshots and recent apps" turned off, and when sharing an ISO to ProxCtrl.
- **Accessibility services can't read or tap the app behind the lock screen any more.** While ProxCtrl is locked, the screens underneath are hidden from TalkBack and other accessibility services, not only covered.
- **The console's diagnostics panel no longer turns on remote debugging** (inspecting the console from a computer over USB) in the release app. A computer with USB debugging access could otherwise reach the open shell while the panel was open. The panel itself still shows its diagnostics.

## v1.1.3 (2026-10-21)

### Security

- **Trips out of the app no longer skip the lock if you stay away.** The file picker, links, ntfy and the notification, battery and permission screens still don't count as leaving the app, but if you don't come back within 5 minutes (or your "Lock again" time, if that's longer), ProxCtrl locks anyway. Before, such a trip never locked, however long you were gone.

## v1.1.2 (2026-10-21)

The app lock now works the same way as in every other Ctrl app, with the strongest protection of the options compared.

### Changed

- **App lock now has its own PIN**, separate from your phone's screen lock (**Settings › App lock › App lock**). It needs at least 6 digits, and very obvious ones (like 111111 or 123456) are refused. Someone who knows or has seen your phone's PIN can't open ProxCtrl with it
- **Updating with the app lock (or "Confirm changes") already on:** the first time you open ProxCtrl, unlock once more with your fingerprint, face or screen lock as before, then choose your app PIN. This step can't be skipped. If the phone no longer has a screen lock, ProxCtrl goes straight to choosing the PIN. Having only "Confirm changes" on now also turns on the app lock, because both use the PIN
- **Fingerprint unlock is optional** (**Unlock with fingerprint**). It only accepts strong biometrics such as the fingerprint sensor, not face unlock that only uses the camera, which a photo can sometimes fool. The PIN is still needed after the phone restarts and at least every 72 hours, the same as Android does for your screen lock
- **Lock again**: choose when ProxCtrl asks again: as soon as you leave the app (the new default; it used to be after 30 seconds), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts. Opening the file picker, a link, ntfy or the notification and battery settings from ProxCtrl doesn't count as leaving the app
- **Confirm changes** now asks for your fingerprint or app PIN instead of the phone's screen lock. One confirmation still covers the next minute, and unlocking counts as one
- **Change app PIN** asks for your current PIN first, and turning the app lock off asks for the PIN too
- **Background checks while locked** (new switch, shown with the app lock on): on, notifications, widgets and the Quick Settings tile keep checking your servers while ProxCtrl is locked. Off (most secure), your server logins are also encrypted with your app PIN while ProxCtrl is locked, and background checks, widgets and the tile wait until you unlock. When you turn the app lock on, this starts on if you use background checks, push or widgets, so nothing stops without you choosing it

### Security

- **Server logins can be encrypted with your PIN while ProxCtrl is locked** (with *Background checks while locked* off). The key that decrypts them only exists in memory while the app is unlocked and is wiped the moment it locks; the connection to the server is closed until you unlock. A locked app, or a copy of its files, can't use your API token, password or session
- **The PIN can't be guessed off the phone.** It's never stored. It's stretched with 600,000 rounds of PBKDF2 and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying ProxCtrl's files to a computer isn't enough to try PINs there
- **Wrong PINs lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait. The same counter covers "Confirm changes"
- **Fingerprint unlock can't be faked**: the fingerprint has to unlock a key in the phone's secure hardware, so a tampered "success" on a rooted phone doesn't open the app. Adding a new fingerprint turns fingerprint unlock off until you turn it on again
- **Forgot your PIN?** The lock screen offers to remove every server from this phone and turn the app lock off. Because the PIN can encrypt your logins, there's no way around it. Nothing changes on your Proxmox servers; add them again to continue

## v1.1.1 (2026-10-20)

### Changed

- **64-bit ARM phones only.** ProxCtrl now ships only the 64-bit ARM (arm64-v8a) build that nearly every phone from the last several years uses, like every Ctrl app, so the download is smaller. Old 32-bit phones and x86 devices (emulators, some Chromebooks) are no longer supported.
- **README**: Requirements say 64-bit ARM phones only

## v1.1.0 (2026-10-20)

### Changed

- **Push from Proxmox through ntfy only.** Push notifications now always come through the [ntfy app](https://f-droid.org/packages/io.heckel.ntfy/), and other push apps can no longer be picked (the "Choose a push app" list is gone). If you already used ntfy, nothing changes: your push address stays the same, so the webhook target on your Proxmox server keeps working. If you used another push app, ProxCtrl removes its registration there and registers with ntfy instead when ntfy is installed; then copy the new setup commands under **Set up Proxmox** and run them again, since the push address changes. Without ntfy, push from Proxmox is off until you install it. Background checks keep running either way
- **ntfy isn't installed?** **Settings › Notifications** now says so under **Push from Proxmox**, with an **Install ntfy** button that opens ntfy on F-Droid. It checks again whenever you come back to the screen
- **ntfy battery warning**: with push on, the **Battery** section warns when ntfy is battery-restricted (Android can then cut its connection while the phone sleeps), and tapping it opens ntfy's app info so you can set its battery usage to Unrestricted
- **ntfy temporarily unavailable**: when ntfy reports that your ntfy server is down, **Push from Proxmox** says so. The push address stays the same and push resumes by itself once the server is back
- **ProxCtrl registers with ntfy again every time it starts**, which keeps the same push address and recovers by itself if ntfy was reinstalled
- Texts on the Notifications screen now talk about ntfy instead of "UnifiedPush" or "push apps"

### Privacy

- **De-Googled.** The push library ProxCtrl used is gone, along with the Google crypto library (Tink) it brought along, its built-in check for Google Play services and its references to Firebase. ProxCtrl now talks to ntfy directly, contains no Google libraries or services and never contacts Google, and the app's texts no longer mention Google
- **README**: the Google-free line now reads "Google-free and de-Googled", push is described as ntfy-only with background checks as a fallback, and the ntfy setup steps are updated

## v1.0.2 (2026-10-20)

### Privacy

- **No more usage stats: ProxCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting in Settings and the one-time question after adding your first server. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. ProxCtrl now only talks to your own Proxmox servers (and your ntfy server, if you use push notifications)

### Changed

- **README**: a Screenshots section (screenshots are coming soon), a new Privacy section and a "Telemetry-free" badge, and a link preview image (`.github/assets/social-preview.png`) with ProxCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere

## v1.0.1 (2026-10-19)

### Changed

- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of the Account page (tap the profile picture on any tab)
- New **Report a bug** row in About opens ProxCtrl's GitHub issues, where you can report a problem or suggest an idea
- The "Source code and issues" row is now just **Source code**, since bugs have their own row

## v1.0.0 (2026-10-19)

ProxCtrl is complete: the Storage, Tasks and Node tabs, guest resources and clones, widgets, a Quick Settings tile and an app lock.

### New

- **Resources on a guest's page**: cores (with sockets and CPU type for VMs), memory with ballooning or swap, every disk with its storage and size, and every network device with its model, MAC address, bridge, VLAN, IP settings and firewall flag
- **Edit cores and memory** (and swap for containers), with quick memory presets. Only what you changed is sent, and a running VM shows a note that some changes may only apply after its next restart
- **Edit tags**: add and remove tags in the server's tag colours; invalid tag names are caught before saving
- **Grow a disk** by a number of GiB, with the new size shown before you confirm. Disks can only grow, never shrink, and the guest ID has to be typed in first. EFI and TPM state disks and bind mounts can't be grown and have no button
- **Options and firewall** screen: the guest's options (boot order, BIOS, machine, guest agent, protection, start at boot and order, unprivileged, features, DNS…), its firewall settings and policies, and every firewall rule with action, ports, source, destination and comment. Read-only
- **Task history** for each guest, from its page
- **Clone** a guest or template from the menu on its page: the next free ID is filled in and checked, with a name or hostname, a full or (for templates) linked clone, and the storage for a full copy's disks
- **Convert to template** from the same menu, for stopped guests, only after typing the guest ID
- **Storage tab**: every storage of your node with its type, a usage bar with used, total and percentage, the content it holds (backups, ISO images, container templates, disk images…), and whether it's enabled, shared and available right now. Pull down to refresh; it also refreshes every 30 seconds while open
- **Storage content**: tap a storage to see everything on it, grouped by type with filter chips, newest first, with date, size, format, guest ID, notes, and marks for protected and verified backups
- **Delete backups** from a storage's page after a confirmation. Protected backups can't be deleted, and the button is greyed out without the privileges for it
- **Upload ISO images** from a storage's page with the system file picker, or from any app with **Share → ProxCtrl**: pick the storage (only ISO storages you may upload to are offered), check the file name, and follow the upload with a progress bar until Proxmox has moved the file into place
- **Download container templates** from Proxmox's template list, grouped by section with search; templates already on the storage are marked so they aren't downloaded twice. The download runs as a Proxmox task with its progress and result shown
- **Disks**: every physical disk with model, size, type, S.M.A.R.T. health (passed or failing at a glance) and SSD wearout, as Proxmox shows them; tap a disk for its full S.M.A.R.T. values (the attribute table, or the text report for NVMe and SAS disks)
- **ZFS pools** on the Storage tab with their health, and a pool page with its state, what's wrong and what to do when it isn't healthy, the last scrub, errors, and every vdev and disk with its read, write and checksum error counts
- **LVM volume groups and LVM-thin pools** with their usage, physical volumes, and thin-pool metadata usage
- **Backup jobs**: every scheduled backup job with which guests it covers (all, all except, a list, or a pool), its storage, mode, schedule, next run, and the result of its last run; **Run now** starts it straight away with its own settings, like "Run now" in the web UI
- **Tasks tab**: tasks running now on every node, each with its latest log line, a progress bar when the log shows how far it is (backups, restores, disk moves), how long it has been running and who started it, and a **Stop** button (with a confirmation) for tasks you're allowed to stop. Updates every few seconds while it's on screen
- **Task history** below, newest first, with the task named as in the Proxmox web interface ("VM 106 (haos15.2) – Start", "Backup job", "Update package database"), when it ran, how long it took and who started it; failed tasks and warnings show Proxmox's message. Filter by status (OK, warnings, failed), type, user and guest, and load more to go further back
- **Task details**: tap a task to see its node, who started it, when it started and ended, how long it took and how it ended, and its full log. While a task runs the log follows new lines; scroll up to read without being pulled down, and tap the arrow to jump back to the end. Copy the log or switch off line wrapping for wide output
- **Task history for a guest**, from its page: the same list, only for that guest, including its running tasks
- If your token can only see its own tasks, the Tasks tab says so (Sys.Audit on the node shows everyone's)
- **Node tab**: the node's health at a glance (CPU with the number of CPUs, IO delay, load average, RAM, swap and root disk with the same warning colours as the Overview), uptime, and the details: CPU model, sockets and CPUs, total RAM, kernel, Proxmox VE version, and whether it booted with EFI (and Secure Boot) or legacy BIOS. Pull down to refresh. With more than one node, chips at the top switch between them
- **Node graphs**: CPU and IO delay, load average, memory and network traffic, for the last hour, day, week, month or year, with the same touch-to-read charts as the guest page
- **Services**: every Proxmox service on the node with its state (running, stopped, failed, disabled, masked), and Start, Stop and Restart, each confirmed and followed as a task. Restarting or stopping a service ProxCtrl connects through (pveproxy, pvedaemon, pve-cluster, sshd) comes with a clear warning, and Stop isn't offered for the services Proxmox refuses to stop
- **Updates**: the number of available updates on the Node tab, and a list with each package's installed and new version, title and origin. Tap a package to read its changelog. **Refresh** runs apt update on the node as a task. A note appears when a newer kernel is installed than the one running, so you know a reboot is due. Upgrading stays in your hands: **Shell** opens the node shell right there
- **Network**: the node's interfaces, bridges, bonds and VLANs with IPv4 and IPv6 addresses and gateways, bridge ports, VLAN awareness, MTU and comments, plus the cluster's SDN zones and VNets (type, bridge, tag, and whether changes are still pending). Read-only
- **Reboot and shut down the node**, only after typing the node's name. The dialog spells out that all guests are shut down first, and before a shutdown whether Wake-on-LAN is set up to turn the node back on
- **Wake-on-LAN** for the node: save its MAC address (plus broadcast address and port if your network needs them) per server, and wake it from the Node tab's menu. When the node can't be reached, a card offers to wake it straight away. The packet is sent from your phone on the local network; ProxCtrl never uses your Wi-Fi name or location
- **Shell** on the Node tab opens the node shell, like the button on the Overview
- **Node status widget** for the home screen: the node's health (all good, how many things need a look, or can't be reached), CPU, RAM and root disk with bars, uptime, and when it was last updated. Tap it to open the Overview
- **Pinned guests widget**: choose which guests it shows when you add it, and change them later by tapping the widget's title. Each guest has a status dot (running, stopped, paused) and a **Start** or **Shut down** button. The buttons don't act from the home screen: they open ProxCtrl and ask you to confirm, and nothing happens if you cancel. A guest that's no longer on the server is marked as such
- The widgets show the active server and refresh about every 15 minutes while there's a network connection, and when you open the app. While the server can't be reached they keep showing the last known state, marked "Not updated"
- **Quick Settings tile**: shows the node's name and health with CPU and RAM underneath, lit when everything is fine. Tap it to open the Overview (on a locked phone, after unlocking)
- **App lock** in Settings: **Lock when opening the app** covers ProxCtrl until you unlock it with your fingerprint, face or screen lock, on start and whenever it comes back after more than 30 seconds in the background. **Confirm changes** asks for the same before anything that changes a server (power actions, snapshots, backups, restores, edits, opening a console), and one confirmation covers the next minute, so bulk actions ask once. Cancelling stops the change before anything is sent. ProxCtrl never sees or stores your fingerprint or PIN
- The pinned guests picker also follows the app lock and the "Hide content in screenshots & recents" setting

### Changed

- The README describes every part of the app: the **Planned** section is gone, the feature list covers the Storage, Tasks and Node tabs, widgets, the tile and the app lock, and there are new sections for guest resources and clones, Storage, Tasks, Node, and widgets, tile and app lock
- The README's privilege tables list every privilege the new features use (`VM.Config.CPU`, `VM.Config.Memory`, `VM.Config.Disk`, `VM.Clone`, `VM.Allocate`, `Datastore.AllocateTemplate`, `Sys.PowerMgmt`, and `Sys.Modify` for services and updates), with one `pveum role modify` command that adds them all to the operator role
- "Safe by design" in the README now also lists the typed confirmations for growing a disk, making a template and rebooting or shutting down the node, and the app lock

## v0.8.1 (2026-10-19)

ProxCtrl is now completely Google-free. Nothing changes in how you use it.

### Privacy

- **Emoji no longer make ProxCtrl ask Google for a font.** A standard Android library inside the app asked Google Play services for a downloadable emoji font every time ProxCtrl started, which could make Google Play services fetch that font from Google. This lookup is now switched off: emoji are drawn with your phone's own emoji font. On phones without Google Play services nothing changes; on other phones, emoji can look slightly different if the phone's built-in emoji font is older.
- **The built-in web view no longer reports to Google.** The VM and container consoles and the node shell run in Android's built-in web view, which by default checks pages with Google Safe Browsing and may send usage reports to Google. Both are now turned off for ProxCtrl. It works exactly as before.
- **Checked: ProxCtrl is Google-free.** It contains no Google Play services, Firebase, ML Kit, Google Cast or Play Core, and it doesn't load fonts or anything else from Google's servers. It also never switches server addresses by itself: it always uses the address you set up, and only you can change it.

### Changed

- **README: new Google-free line** under Requirements: works without Google Play services, contains no Google libraries that contact Google, and draws emoji with your phone's own emoji font, and the web view used for the consoles and node shell has Google Safe Browsing and usage reports turned off.
- **README brought up to date with 0.8.0.** The Storage tab, the Tasks tab with live logs, the Node tab (services, updates and network) and the home screen widgets and Quick Settings tile aren't in the app yet, so they moved from the feature list to a new **Planned** section. The feature list now also mentions the node shell on the Overview, the compact guest list, IP addresses and notes on guest pages, several servers with token or password sign-in, the offline view, `proxctrl://guest/<id>` links and the encrypted token secrets and passwords. The privilege tables only list what the app uses today; changing cores and memory, editing tags, growing disks, cloning, uploading ISOs, node reboot and restarting services are listed as planned. Install now has the CtrlF-Droid badge and link, and a new paragraph lists everything ProxCtrl connects to besides your servers. No change to the app itself

## v0.8.0 (2026-10-19)

Snapshots and backups for every guest.

### New

- **Snapshots and backups** on a guest's page: how many snapshots it has and when its last backup was made, each opening its own screen
- **Snapshots screen**: all snapshots of the guest as a tree, oldest at the top, with child snapshots indented under the one they were taken after, and **Now** marking where the guest is. Each shows when it was taken, its description, and whether it includes RAM
- **Take snapshot**: name (a suggested one with the date and time is filled in, and invalid or duplicate names are caught before sending), optional description, and for running VMs an **Include RAM** switch so a rollback resumes the VM where it was
- **Roll back** to a snapshot: warns that everything since the snapshot is lost and that a running guest is stopped first, offers **Start afterwards** (snapshots with RAM start by themselves), and only goes ahead once you type the guest ID
- **Delete snapshot**, also confirmed by typing the guest ID
- **Backups screen**: every backup of the guest on all backup storages of its node, including Proxmox Backup Server, newest first, with date, age, storage, size and notes, a lock for protected backups and a mark for verified or failed-verification backups. A storage that can't be read is named, without hiding the others
- **Back up now**: choose the storage (only ones you may write to, Proxmox Backup Server preferred), the mode (snapshot, suspend or stop, each explained), the compression (ZSTD, LZO, GZIP or none; not shown for Proxmox Backup Server), notes (`{{guestname}}` and friends are filled in by Proxmox), and whether to protect the backup. Older backups are never pruned from the app
- **Restore**: replaces the guest with the chosen backup after a big warning that its current disks, settings and snapshots are lost, and only once you type the guest ID. Choose where the disks go (containers default to the storage their root disk is on now; VMs default to the storages in the backup) and whether to start it afterwards. A running or protected guest can't be restored over, and the app tells you why
- **Delete backup** with a confirmation. Protected backups can't be deleted
- Every snapshot, backup, restore and delete runs as a Proxmox task: a card shows it running, then the result, with the end of the task log when it fails or has warnings. The task keeps running on the server if you leave the screen
- Pull down to refresh the snapshot and backup lists
- Actions you don't have the privileges for are greyed out, and all of them are hidden in read-only mode (where the app also refuses to send them)

### Changed

- The README's "Safe by design" line now also mentions the typed guest ID before rolling back or deleting a snapshot and before restoring a backup
## v0.7.5 (2026-10-19)

Security and privacy hardening.

### Security

- **Read-only mode now blocks every change, not just the buttons.** While a server is in read-only mode, ProxCtrl refuses to send anything that could change something on it (power actions, notes, opening a console or the node shell), whichever screen asks. Switching read-only on also stops screens that were already open, and closes a console that's open at the time
- **A saved token secret is only sent to the server it was saved for.** When you edit a server and change its address or token ID, ProxCtrl now asks for the token secret again instead of sending the saved one to the new address. Editing a server behind a reverse proxy (port 443) also no longer turns its address into port 8006
- **Notifications on the lock screen hide the details.** While your phone is locked, ProxCtrl's notifications only say there's a new alert from your Proxmox server; server, node, guest and storage names show after you unlock
- **Notifications go away with their server.** Removing a server from ProxCtrl also removes its notifications
- **Sign-in and consoles are never in screenshots.** The screen where you enter a token secret, password or two-factor code, and every console and node shell, are always hidden from screenshots, screen recordings and the recent apps view
- **New setting: Settings > Privacy > Hide content in screenshots & recents**, on by default, does the same for the whole app. The recent apps view always shows a blank card for ProxCtrl
- **Consoles are locked down further.** The console page can only load the files bundled with the app and can't reach the network on its own; anything else it tries to load is refused. Remote debugging, which the diagnostics panel turns on, now always switches off again when you leave the console
- **Copied secrets stay out of clipboard previews.** The push address and the Proxmox setup commands (which contain your private ntfy topic), and console diagnostics, are copied as sensitive, so Android doesn't show them in the clipboard preview and keyboards don't keep them
- **Two-factor recovery keys** are typed with a password keyboard, so the keyboard doesn't suggest or remember them
- **Push notifications are kept short.** A push message's title and host name are shown on one line and cut to a sensible length, so a message sent to your push address can't fill the screen

### Changed

- **Usage stats send exactly what's promised.** Power action stats no longer say whether the action was run on several guests at once, which the description didn't list. Turning usage stats off now also drops anything that was still waiting to be sent. The description in the app now lists everything the README does (phone or tablet, theme and compact list)
- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) (Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app), [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) (scan and browse documents on Paperless-ngx), [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) (Bambu Lab printers through Bambuddy, and Spoolman spools) and [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) (monitor and manage your TrueNAS server). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates.

- **README describes only what's in the app's security.** The README's "Safe by design" line no longer mentions typed confirmations and a fingerprint lock, which aren't in ProxCtrl yet. It now lists read-only mode, the confirmation before bulk actions, certificate pinning and screenshot protection.

## v0.7.4 (2026-10-19)

Optional, anonymous usage stats.

### New

- **Optional anonymous usage stats.** After you add your first server, ProxCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **Settings > Usage stats**
- **What's shared:** which screens you open (for example "Overview", "Guest" or "Console", never which node or guest), which power action you use (start, shut down, reboot, stop, suspend, resume or hibernate) and whether on a container or a VM, which kind of console you open (node shell, container terminal, VM screen or VM serial terminal), the app version, Android version, phone model, language, phone or tablet, your theme and whether you use the compact guest list
- **What's never shared:** your server address, node names, guest names or IDs, IP addresses, username, API tokens or passwords, anything you type in a console, or any ID that follows you between sessions. Each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase), not to Google or any analytics company. Stats use their own connection with your phone's normal certificate checks, separate from your Proxmox connection and its pinned certificate. Builds you make from source can't send stats at all, and the setting doesn't appear in them

### Changed

- The README has a new **Usage stats** section listing exactly what's collected

## v0.7.3 (2026-10-19)

The real fix for consoles that stayed frozen.

### Fixed

- **Consoles never showed what you typed or the command output**: in the node shell, container consoles and VM screens, typing and output did reach the server and the console (the diagnostics from 0.7.2 confirmed it), but the console page was never redrawn after its first frame, so the screen looked stuck. The console is now shown in its own layer on top of the app instead of inside the app's layout, where it wasn't being redrawn
- Terminals could open only one line tall and stay that way. They now resize to fill the console area as soon as it's known, and again whenever it changes (keyboard, banners, rotation)

### Changed

- The diagnostics panel now sits above the console instead of over it, so it doesn't hide the top lines
- The console appears once it's connected; until then you see the progress indicator, or the error card with **Reconnect**

## v0.7.2 (2026-10-19)

Another fix for consoles that didn't react to typing, plus a diagnostics panel in case they still don't.

### Fixed

- **Consoles looked frozen**: the node shell, container consoles and VM screens could keep showing the first screen they drew, so typed text, command output and screen changes never appeared even though they were sent. Consoles are no longer drawn under the glass effect behind the tab bar, which kept the console from being redrawn
- In landscape on a wide screen, the console now fills the whole screen instead of sitting next to the side navigation
- Pressing **Reconnect** could leave the new connection marked as closed by the old one, so nothing typed after reconnecting was sent. Events from an old connection are now ignored

### New

- **Diagnostics** button (bug icon) at the top of every console. It shows a live readout: whether the console proxy started and the connection is open, messages and bytes received and sent, whether the page sent anything, whether the keyboard field has focus and how many key presses it got, and the last errors from the console page. **Copy** puts it on the clipboard so you can paste it into a bug report. It never shows what you typed, passwords or tickets
- While the diagnostics panel is open, the console page can be inspected from a computer over USB debugging (`chrome://inspect`). Closing the panel turns this off again

## v0.7.1 (2026-10-19)

A fix for typing in consoles.

### Fixed

- **Typing in a console did nothing**: in the node shell, container consoles and VM screens, what you typed on the phone keyboard never reached the console, so commands like `uname -a` didn't appear or run. The phone keyboard now types into ProxCtrl itself, which sends every key to the console: letters, Backspace, Enter and keyboard symbols, in terminals and on VM screens alike
- Tapping a terminal brings up the keyboard, and it comes up by itself when a terminal connects. Dragging still scrolls back through the output
- The keyboard button shows whether the keyboard is open and opens or closes it
- Ctrl and Alt from the extra-keys bar now also work with letters typed on the phone keyboard (for example Ctrl then C stops a running command)
- Keys from a Bluetooth or USB keyboard (Enter, Backspace, Esc, Tab, arrows, Home, End, Page Up/Down, Delete) also reach the console
- Paste in terminals uses bracketed paste when the shell supports it, so pasted text isn't run line by line by accident

### Security

- The phone keyboard is told the console is a password field, so it doesn't suggest, autocorrect or learn what you type into consoles, such as passwords at a login prompt

## v0.7.0 (2026-10-19)

Consoles for containers and VMs, and a shell on the node.

### New

- **Open console** on a running guest's page. Containers open a terminal, VMs open their screen, and VMs whose display is set to a serial port open a terminal instead. The console fills the screen with the system bars hidden, and closes when you go back
- **Node shell** from the new Shell button on each node's card on the Overview. When you're signed in with an API token, a note explains that the node asks for a Linux login, because Proxmox only opens a root shell straight away for `root@pam`
- **Extra-keys bar** under every console: Esc, Tab, Ctrl and Alt (and Super on VMs) that stay pressed for the next key you type and then let go, the arrow keys, Home, End, Page Up, Page Down and Delete, Ctrl+Alt+Del on VMs, and Paste. Paste sends the clipboard into terminals as a normal paste and types it into a VM's screen. In terminals there are also `/`, `-`, `|` and `~` keys
- **Keyboard button** to bring up the phone's keyboard; on VM screens what you type is sent to the VM key by key, including Backspace and Enter
- **Rotate button** to switch the console to landscape and back, and text size buttons for terminals
- If a console can't connect or the connection ends, ProxCtrl says why and offers **Reconnect**
- The Console button and the Shell button only appear when your sign-in has `VM.Console` or `Sys.Console`, and both are hidden in read-only mode

### Security

- The console connection is made by ProxCtrl itself, signed with your token or session and accepted only from your server's pinned certificate, the same as every other request; the console page never sees your token
- The console pages are bundled in the app and can't navigate to or load anything else

## v0.6.0 (2026-10-19)

ProxCtrl can now notify you about problems, without Google services. Turn it on under **Settings › Notifications**.

### New

- **Background checks**: every 15, 30 or 60 minutes (only with a network connection), ProxCtrl checks every saved server and notifies you when something starts going wrong. You get one notification per problem rather than one per check. It's updated if the problem gets worse (for example a disk going from warning to critical) and removed by itself once the problem is gone. Tapping a notification about a guest opens that guest. The page shows when each server was last checked, and **Check now** runs a check straight away
- **What it notifies about**, each with its own switch:
  - A guest disk or storage over the disk warning level
  - Node memory over the memory warning level, or node CPU over a chosen level (default 90 %), for the whole of a chosen period (5 to 30 minutes, default 10). This is read from the node's per-minute graphs, so a short spike doesn't notify and a long interval doesn't miss a high period
  - A guest that stopped without a stop, shutdown, migration, backup or other task that explains it, so it probably crashed or shut itself down
  - Failed tasks (several at once are grouped) and failed backups or backups with warnings
  - A ZFS pool that isn't ONLINE, and a disk whose SMART health is FAILED
  - A server that two checks in a row couldn't reach, a cluster node that's offline, or a sign-in that stopped working
  - Available updates, at most once a day
- **Push from Proxmox** through UnifiedPush and your own ntfy (or another UnifiedPush app). ProxCtrl shows its push address and ready-made commands to run on your node. They create a Proxmox webhook target and matchers for failed backups, updates, fencing, replication and system mail (ZFS and SMART), and send a test notification. A push also triggers a background check. While push is on, backups and updates aren't notified twice. The README has the full setup, including how to do it in the Proxmox web UI
- **Four notification channels** (Critical problems, Warnings, Updates and info, From Proxmox), so you can choose sound and importance for each in Android's settings
- **Battery help**: the Notifications page shows whether battery optimisation can delay checks and opens ProxCtrl's app info, with instructions for ColorOS and similar phones
- **Settings** now opens with a Notifications entry; the Settings row on the Account page mentions notifications and warnings

### Security

- The push address's topic is put into a Proxmox webhook secret, which only root can read, instead of the webhook URL that shows in the Proxmox UI
- Pushes carry only the notification's title, severity, time and type, not the full report

## v0.5.0 (2026-10-19)

The Overview tab now shows what needs your attention and how each node is doing.

### New

- **Needs attention** list at the top of the Overview, most serious first, each with an icon that shows how serious it is (red error, yellow warning, grey info). It shows the first five, with **Show all** for the rest, or "All good" when nothing needs a look. It flags:
  - Guests whose disk is over the disk warning level (80 % by default), with how much is used
  - Nodes whose memory is over the memory warning level (85 % by default) or whose root disk is over the disk warning level
  - Nodes that are offline (in a cluster)
  - Stopped guests that are set to start at boot, so were probably meant to be running
  - Tasks that failed in the last 24 hours, with the latest one
  - A last backup that failed or finished with warnings
  - Guests in a backup job whose newest backup is older than the backup age limit (7 days by default), and guests that no backup job includes
  - Storage over the disk warning level, or storage that's unavailable
  - A subscription that has expired, is invalid or suspended (no subscription at all isn't flagged)
  - Available package updates, when your sign-in may see them
  - High-availability errors and quorum problems in a cluster
- Tap an item to open the guest it's about, or the Guests, Storage, Tasks or Node tab. Storage, Tasks and Node are still placeholders until their stages are built
- **Node card** for each node: online status, uptime, Proxmox VE version and kernel, CPU use with the number of CPUs, IO delay and load average, memory, swap and root disk with bars that turn yellow and red past the warning levels, and small graphs of CPU, memory and network in/out over the last hour with their latest values
- A line with how many guests are running, which opens the Guests tab
- **Memory warning** and **Backup age warning** settings under Settings › Warnings, next to the disk warning
- The Overview refreshes every 5 seconds while it's on screen (heavier checks like backups and updates run less often) and stops in the background. Pull down to refresh everything now. The last state is kept on the phone and shown with a note when the server can't be reached

## v0.4.1 (2026-10-19)

Other apps can now open a guest's page in ProxCtrl directly.

### New

- **Open a guest from another app**: a link like `proxctrl://guest/103` opens that guest's page on the server you're using. TrueCtrl uses it so that after shutting down a TrueNAS VM you can jump straight to the VM in ProxCtrl to start it again. If the guest isn't on that server, the Guests tab opens instead. A link only opens the page; it never starts, stops or changes anything

### Security

- Only apps can open these links, not web pages in a browser

## v0.4.0 (2026-10-19)

Tapping a guest now opens its full page with live status, power controls, details, notes and graphs.

### New

- **Guest page header** with the status (running, stopped, paused or hibernated), the node it runs on, uptime, whether it's a container or VM, and its tags. Status refreshes every 3 seconds while the page is open
- **Power controls**: Start, Shut down, Reboot and Stop, and for VMs Pause, Resume and Hibernate in the ⋮ menu. Buttons that don't apply right now are greyed out (for example Start on a running guest, or anything on a locked guest). Every action asks for confirmation first; Stop is shown in red with a warning that it cuts power immediately. A message confirms the action started, or says why it failed, and the status updates within a few seconds. A hibernated VM shows as "Hibernated" and comes back with Start. The buttons are hidden in read-only mode and greyed out with a note when your sign-in isn't allowed to power guests
- **Usage** of CPU (with the number of cores), memory (used of total) and disk (used of total), with bars. VM disk use comes from the guest agent; without it the page says so instead of showing 0
- **Details**: IP addresses per network interface (from the container, or from the QEMU guest agent for VMs, leaving out loopback and link-local addresses), operating system (the agent's full name for VMs, the OS type for containers), hostname for containers, high-availability state, whether it starts at boot, and its start order with up and down delays
- **Notes** from the guest's Notes in Proxmox, shown with formatting: headings, bold, italic, code, lists and links. Tap **Edit notes** to change them (needs the `VM.Config.Options` privilege). If someone else changed the guest at the same time, ProxCtrl doesn't overwrite their change and tells you
- **Graphs** for CPU, memory, network in/out and disk read/write, for the last hour, day, week, month or year. Touch or drag across a graph to see the values at that moment; the legend always shows the latest values. The graphs refresh every minute while the page is open
- When the server can't be reached, the page keeps showing the last status with a note saying when it was last updated

### Changed

- The guest list's bulk actions stay Start, Shut down, Reboot and Stop; Pause, Resume and Hibernate are only on a VM's own page

## v0.3.0 (2026-10-19)

The Guests tab now lists all your containers and VMs.

### New

- **Guest list** with the same information as the Proxmox resource view: a container, VM or template icon with a status dot, ID and name, uptime, and CPU, memory and disk use as bars with percentages. Tags show as chips in the colours the Proxmox web UI uses, including any custom tag colours set under Datacenter › Options › Tag Style. Locked guests and HA states are shown under the name
- **Disk use for VMs**: Proxmox doesn't report disk use inside VMs, so ProxCtrl asks the QEMU guest agent for it about once a minute (VMs without a running agent show "—")
- **Disk warnings**: a guest's disk bar turns yellow from 80 % and red from 90 % full. The level is set under Settings › Warnings › Disk warning
- **Search** by name, ID or tag
- **Sort** by ID, name, CPU, memory, disk or uptime, lowest or highest first. Guests without a value (stopped guests for CPU and memory, VMs without guest-agent data for disk) always go last. Your choice is remembered
- **Filter** by type (containers, VMs, templates), status (running, stopped), tag and, in a cluster, node. A dot on the sort button shows when a filter is on, and the list says how many guests are shown
- **Compact view**: one line per guest with CPU, memory and disk percentages, for seeing all your guests at once. Switch with the button next to search; it's remembered
- **Bulk start, shut down, reboot and stop**: long-press a guest to start selecting, tap more, or select all. ProxCtrl lists the guests the action will run on and skips the ones it doesn't apply to (already running or stopped, locked, templates, or not allowed for your sign-in). Stop needs an extra tick because it cuts power immediately. A message at the bottom says how many succeeded and which failed. Selecting isn't offered in read-only mode or when your sign-in can't power guests on or off
- **Live updates**: the list refreshes every 5 seconds while it's on screen, stops when ProxCtrl is in the background, and slows down when the server can't be reached. Pull down to refresh by hand
- **Works offline**: the last list is kept on the phone, so it shows straight away when you open the app. When the server can't be reached the list stays visible with a note saying when it was last updated and why it couldn't refresh
- Tapping a guest opens its page, which for now shows its row; the full guest page comes next

## v0.2.0 (2026-10-19)

ProxCtrl now connects to your Proxmox VE server. The tabs still show placeholders; they fill in over the next versions, starting with Guests.

### New

- **Add your Proxmox server** on first start. Type the node's address, like `192.168.0.10` (ProxCtrl adds port 8006 for you) or a reverse-proxy address like `https://pve.example.com` (port 443). The screen shows the exact address it will connect to before you tap Connect
- **Sign in with an API token** (recommended), using the token ID and secret
- **Or sign in with username and password**, with a realm picker that lists the realms your server offers (Linux PAM, Proxmox VE, LDAP and so on). You can also type `user@realm` directly. The login session is renewed automatically while you use the app, so without two-factor sign-in you don't have to sign in again every two hours
- **Two-factor sign-in**: accounts with an authenticator app (TOTP) are asked for the 6-digit code, and a recovery key can be used instead. Accounts that only have a security key (WebAuthn) or Yubico OTP need an API token
- **Self-signed certificates**: when your node uses the certificate Proxmox created on install, ProxCtrl shows its SHA-256 fingerprint for you to compare (Datacenter › your node › System › Certificates, or `pvenode cert info`) and trusts only that exact certificate from then on. Nothing is sent to the server until you've confirmed it. Certificates your phone already trusts (for example from Let's Encrypt through Nginx Proxy Manager) just work
- **What this sign-in can do**: after connecting, ProxCtrl lists what your token or user is allowed to do (see guests, node status, storage, guest agent data, power actions, consoles, snapshots, backups, node shell, updates and services, node reboot) and the Proxmox privilege behind each. This list also appears on the Account page
- **Read-only mode** per server hides everything that changes something. It's switched on for you when the sign-in can only look; you can toggle it on the Account page or under Servers
- **Several servers**: add, switch, edit and remove servers under Account › Servers. Editing lets you change the address, re-enter the token or password, or trust a renewed certificate
- **Clear connection errors** on every tab, saying whether the server can't be reached, its certificate changed, the token or password was rejected, the session needs a new sign-in, or the address isn't a Proxmox server, with a button to retry or fix it
- The profile picture shows the first letter of the server you're using, and the Account page shows its name, Proxmox VE version and how you're signed in

### Security

- Token secrets, passwords and login sessions are encrypted with a key kept in the phone's secure hardware (Android Keystore) and never written anywhere in plain text
- A password is only saved when it can renew the session on its own. With two-factor sign-in it isn't stored at all; you sign in again when the session ends
- If a pinned certificate ever changes, ProxCtrl stops connecting to that server and asks you to check the new fingerprint, so a sign-in is never sent to a server pretending to be yours
- Redirects are never followed, so a token or session can't be passed to another server
- Removing a server deletes its saved token, password and session from the phone

## v0.1.0 (2026-10-19)

The first build of ProxCtrl: the app's shell, ready for the features that follow. It doesn't connect to a Proxmox server yet; server setup comes in the next version.

### New

- **Five tabs** in a floating glass bar at the bottom: Overview, Guests, Storage, Tasks and Node. Each one says what it will show once a server is connected. On tablets, unfolded foldables and in landscape the tabs move to a side rail
- **Account page** opened by tapping the profile picture at the top right of any tab (there is no separate "You" tab), with links to Settings, GitHub Sponsors, the source code and the licence
- **Settings** for the theme (follow system, dark, light or pure black) and dynamic colour from your wallpaper
- **App icon** in the Ctrl style: a server rack on a keycap, with a themed version for Android's themed icons

### Security

- Plain HTTP is switched off for the whole app; Proxmox is only reached over HTTPS
- Nothing the app stores is included in Android backups or moved to a new phone
