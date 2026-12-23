---
description: >-
  Admin panel, player editor, build mode, maintenance and emergency modes,
  vanish, and the other staff tools of /hawn.
---

# Admin tools

## /hawn

`/hawn` is the main admin command. Every sub-command needs **`hawn.admin`** plus its own permission, or **`hawn.admin.*`** which gives them all. `/hawn help [page]` lists them in game.

| Command                                     | Permission                          | Description                                                     |
| ------------------------------------------- | ----------------------------------- | --------------------------------------------------------------- |
| `/hawn reload` (`rl`)                       | `hawn.admin.command.reload`         | Reloads the configuration. See [what needs a restart](../getting-started/files.md#applying-your-changes). |
| `/hawn version` (`v`, `ver`)                | `hawn.admin.command.info`           | Hawn version and update status.                                 |
| `/hawn tps`                                 | `hawn.admin.command.info`           | Exact server TPS.                                               |
| `/hawn info [all/memory/cpu/disk/tps/server/version]` | `hawn.admin.command.info` | Memory, CPU, disk usage and server information.                 |
| `/hawn hooks`                               | `hawn.admin.command.hooks`          | Shows which [hooks](../integrations/hooks.md) are detected.     |
| `/hawn debug`                               | `hawn.admin.command.debug`          | The mistakes of the configuration files, the options in AUTO left to another plugin, and the errors Hawn went on without. See [Debug](#debug). |
| `/hawn rank <set/remove/info/list>`         | `hawn.admin.command.rank`           | The [ranks](ranks.md#commands) given by hand.                    |
| `/hawn menu open <menu> [player]`, `/hawn menu list` | `hawn.admin.command.menu`  | Opens a [menu](menus.md) for you or a player, or lists them (since 1.5). |
| `/hawn hologram ...` (`holo`)               | `hawn.admin.command.hologram`       | The [holograms](holograms.md) (since 1.6).                       |
| `/hawn npc ...` (`npcs`)                    | `hawn.admin.command.npc`            | The [NPCs](npcs.md) (since 1.7).                                 |
| `/hawn schedule list`, `/hawn schedule run <name>` | `hawn.admin.command.schedule` | The [schedules](schedules.md): their next time, or one of them now (since 1.7.2). |
| `/hawn parkour ...` (`parkours`)            | `hawn.admin.command.parkour`        | The [parkours](parkour.md) (since 1.7).                          |
| `/hawn portal ...` (`portals`)              | `hawn.admin.command.portal`         | The [portals](portals.md) (since 1.7).                           |
| `/hawn parse <player\|me> <text>`           | `hawn.admin.command.parseholders`   | Tests placeholders, for example `/hawn parse me %player_world%`. The text can have spaces; it is only shown (an action like `[gamemode-creative]` is not run). |
| `/hawn build`                               | `hawn.admin.command.bypassbuild`    | Toggles the [build mode](#build-mode).                          |
| `/hawn noclip`                              | `hawn.admin.command.noclip`         | Toggles no-clip in creative: you go through walls (Hawn switches you to spectator while you are inside blocks). |
| `/hawn nightvision` (`nv`)                  | `hawn.admin.command.nightvision`    | Gives you night vision, or takes it away when you have it.     |
| `/hawn slotview` (`sv`)                     | `hawn.admin.command.slotview`       | Shows the number of the inventory slot you click (useful for [join items](custom-join-items.md)). |
| `/hawn editplayer <player>`                 | `hawn.editplayer`                   | Opens the [player editor](#player-editor).                      |
| `/hawn spawnmanager <remove/setspawn> ...`  | `hawn.admin.command.spawnmanager`   | Manages the [spawns](spawns.md).                                |
| `/hawn setup`                               | `hawn.setup`                        | Opens the [welcome setup](../getting-started/welcome-setup.md) again. |
| `/hawn maintenance` (`m`)                   | `hawn.admin.command.maintenance`    | Toggles the [maintenance mode](#maintenance-mode).              |
| `/hawn urgent`                              | `hawn.admin.command.urgent`         | Turns on the [emergency mode](#emergency-mode).                 |
| `/hawn about`, `/hawn donors`               | —                                   | About Hawn.                                                     |

From the console, `/hawn` accepts `help`, `urgent`, `parse <placeholder>`, `spawnmanager remove <spawn>`, `about`, `reload`, `version`, `donors`, `maintenance`, `info`, `tps`, `hooks`, `debug`, `rank`, and the sub-commands of `hologram`, `npc`, `parkour` and `portal` that don't need a place (`list`, `info`, `delete`, `top`...).

## Debug

`/hawn debug` (since Hawn 1.4.8) reads every file of `plugins/Hawn` and lists:

* the mistakes: an unknown sound, material, effect or damage type, an action written wrong (`[comand-console]:` is shown as a text), a file with a YAML error;
* the options in `AUTO` left to another plugin, with its version (the ranks with TAB, the chat format with a chat plugin);
* the commands of Hawn left to another plugin that has the same command (since 1.6.1), or taken first by the server (since 1.6.2), with the `/hawn:<command>` that still reaches Hawn. See [Commands that another plugin also has](../basics/commands-management.md#commands-that-another-plugin-also-has);
* the errors Hawn went on without since the start (a broken animation of a scoreboard...), with how many times.

With `Plugin.Debug: true` in `general.yml`, these errors are also written in the console with their details. A wrong sound or material is warned once in the console, not at each use; after `/hawn reload`, a value broken again is warned again.

## Build mode

By default your lobby is protected: nobody can build, drop items, use chests... `/hawn build` toggles a personal bypass for all these [protections](protections.md) and for the [join items](custom-join-items.md), without changing any permission. It lasts until you type the command again or leave.

The build mode can also follow the gamemode: `Commands/Gamemode.yml` → `Hawn-Build-Mode`:

```yaml
Gamemode:
  Options:
    Hawn-Build-Mode:
      Enable: false
      Change-For-Others-Too: true    # also when you change the gamemode of another player
      When-Enter-Into:
        Gamemode-0: false
        Gamemode-1: true             # going to creative turns the build mode on
        Gamemode-2: false
        Gamemode-3: false
```

Players need `hawn.command.gamemode.buildmode` for this.

## Admin panel

`/adminpanel` (also `/ap`, `/pa`, `/paneladmin`) opens a menu to manage the server and Hawn without typing commands.

Two conditions:

* the permission **`hawn.adminpanel`**;
* your name in `Commands/AdminPanel.yml`:

```yaml
General-Options:
  List-Of-People-Can-Use-The-Panel:
  - Dianox
  - YourName
  Warn-when-people-make-change: true
```

The panel gives access to:

* **Hawn configuration**: browse the configuration files and change their options with a click. The change is saved at once.
  * `true` / `false` (green or red wool): a click switches it.
  * A number (light blue wool, since Hawn 1.5.2): left click +1, right click -1, with Shift +10 / -10 (0.1 and 1 for a decimal number).
  * A choice (yellow wool, since Hawn 1.5.2): `AUTO` / `true` / `false`, `ALL` / `JOIN-ITEMS` / `NONE`, `HAWN` / `LUCKPERMS`, the gamemodes...: a click goes to the next one, a right click to the one before.
  * A text (white wool, since Hawn 1.5.2): click it, then type the new value in the chat (`cancel` keeps it). The page opens again.
  * The lists must still be edited in the files.
* **Reload Hawn**, **Reload the server**, **Shutdown the server**, **Save players**.
* **Player list**: every online player, click one to open the [player editor](#player-editor).
* **World System**: the [world manager](world-manager.md).

With `Warn-when-people-make-change: true`, players with `hawn.spy.adminpanel` are warned of every change made in the panel (message `Warning.Hawn-Watch-Panel-Admin` of `AdminPanel.yml`).

## Player editor

`/hawn editplayer <player>` (also `/editplayer` and `/ep` on the new installations, since Hawn 1.5.3), or a click in the player list of the admin panel. Permission `hawn.editplayer`, then:

| Button          | What it does | Permission                  |
| --------------- | ------------ | --------------------------- |
| The head        | The world, the gamemode and the rank of the player | |
| Gamemode        | Left click: the next one, right click: the one before | `hawn.editplayer.gamemode`  |
| Fly             | On or off, like `/fly <player>` | the ones of `/fly` (`hawn.command.fly.others`) |
| Walking speed, flying speed | From 0 to 10: left click +1, right click -1, Shift + click: back to normal | `hawn.editplayer.speed` |
| Vanish          | On or off, like `/v <player>` | the ones of `/v` (`hawn.command.vanish.others`) |
| Heal and feed   | Left click: `/heal <player>`, right click: `/feed <player>` | the ones of `/heal` and `/feed` |
| Clear inventory | The inventory and the armour | `hawn.editplayer.clearinv`  |
| Teleport to the player, bring the player to you | | `hawn.editplayer.tp` |
| Rank given by hand | The ranks of `Ranks.yml` in their order, then none; not with `Source: LUCKPERMS` | `hawn.admin.command.rank` |
| Who the player sees | The player hider: everyone, the staff and the VIP, nobody | `hawn.editplayer.options` |

Since Hawn 1.5.3, every button except the gamemode, the inventory and the teleport to the player is new, and the menu shows what changed at once.

## Maintenance mode

`/hawn maintenance` kicks every player who is not in the maintenance whitelist, and refuses their connection until you type the command again. The state survives a restart.

The players with `hawn.maintenance.bypass` (the operators by default) can always join. In the whitelists of the maintenance and of the emergency mode, the case of the names doesn't matter, and a UUID works too.

{% hint style="info" %}
On Paper 1.21.7 and newer, Hawn checks the join before the player exists (the new connection event of Paper). The permissions `hawn.maintenance.bypass` and `hawn.join.full` are then read from LuckPerms; with another permission plugin, only the operators have them. Use the whitelist for the other players.
{% endhint %}

`Commands/Hawn.yml`:

```yaml
Maintenance:
  Enable: false                  # current state, changed by the command
  Kick-Message:
  - '&cThe server is in maintenance'
  - '&bCome back later %player%'
  whitelist:
  - Dianox
```

The server list shows the maintenance MOTD, see [Server list](server-list.md#special-motds). The messages are in `Messages/<language>/Admin.yml` → `Maintenance`.

## Emergency mode

`/hawn urgent` is for when something goes really wrong (a hacked staff account, a griefing in progress...). In one command it:

1. kicks every player who is not in `Urgent-mode.whitelist`, and refuses their connections (there is no bypass permission: even an operator must be in the whitelist);
2. **takes the operator status away from everyone**, the players listed in the whitelist included: a hacked account loses its rights at once;
3. **locks the server**: no player can use a command (except the ones of `Allowed-Commands`) or talk in the chat. The console still works;
4. makes a **backup** of the worlds and of the `plugins` folder, outside the main thread (the server doesn't freeze);
5. optionally disables the other plugins;
6. writes who started it and when in `plugins/Hawn/urgent-mode.log`, sends it to a Discord channel if a webhook is set, and warns everyone with the `Urgent-mode` messages of `Admin.yml`.

```yaml
Urgent-mode:
  Enable: false                         # current state
  Use-It-Only-On-The-Console: false     # true = the command can only be used from the console
  Remove-Op: true                       # the operators are given back when the mode is turned off
  Lockdown:
    Block-Commands: true
    Block-Chat: true
    Allowed-Commands: []                # e.g. [login, register] for an authentication plugin, or [ap] to keep the admin panel
  Backup:
    Enable: true
    Keep: 3                             # the newest backups kept (0 = all)
  Discord-Webhook: ''                   # https://discord.com/api/webhooks/... (since 1.5, only a webhook of Discord)
  Plugin-desactivation:
    Disable-All-Plugins-When-Enabled: false
    Plugin-Ignored:
    - Hawn
    - LuckPerms
  Kick-Message:
  - '&cThe server is closed for now'
  whitelist:
  - Dianox
  Can-Use-Urgent-Mode:                  # names or UUIDs allowed to start it (with the permission)
  - Dianox
```

{% hint style="warning" %}
The emergency mode can only be turned **off from the console**: type `hawn urgent` again in the console. The operators are given back, the plugins disabled by the emergency mode are enabled again and the lock ends. What was taken away is kept in `StockageInfo/urgent-mode.yml`, so a restart in between loses nothing.
{% endhint %}

The backup is `plugins/Hawn-save-<date>.zip`. It holds the worlds (saved just before) and the `plugins` folder, without the plugin jars (they can be downloaded again, and a jar modified by an attacker is not kept) nor the previous backups.

Disabling plugins while the server runs can make them lose data, so `Disable-All-Plugins-When-Enabled` is `false` in new configurations: the lock is enough to stop a hacked account. A configuration made before Hawn 1.3 keeps its value. When you turn it on, add your permission plugin to `Plugin-Ignored`. Some plugins don't support being enabled again while the server runs (WorldGuard, for example, no longer finds WorldEdit): restart the server after turning the emergency mode off.

## Vanish

`/vanish` (alias `/v`), permission `hawn.command.vanish`.

| Command              | Permission                     | Description                       |
| -------------------- | ------------------------------ | --------------------------------- |
| `/vanish`            | `hawn.command.vanish`          | Hides you from the other players. |
| `/vanish <player>`   | `hawn.command.vanish.others`   | Vanishes another player.          |
| `/vanish list`       | `hawn.command.vanish`          | Lists the vanished players.       |

* `hawn.staff.seevanished`: still sees the vanished players (after a `/vanish`, when joining, with the player hider item and `/option`), and is told when someone vanishes. The operators have it.
* `hawn.command.vanish.actionbar`: shows a "you are vanished" action bar while vanished.

```yaml
# Commands/Vanish.yml
Vanish:
  Enable: true
  Action-Bar-If-Vanished: true
  Action-Bar:
    Message-blinking: true
```

The vanish state can be kept when the player reconnects, see [Player options](player-options.md#keep-options-between-sessions).

## TPS warning

With `general.yml` → `Plugin.Tps.Warn-system: true`, players with `hawn.event.warn.tps` receive a warning when the TPS drops to `Warning-At` or below (message `TPS.Check.15` of `Admin.yml`), and another one at `Critical-At` or below (`TPS.Check.5`). Each one is sent at most once a minute. `%arg 1%` in these messages is the threshold.

```yaml
# general.yml
Plugin:
  Tps:
    Warn-system: true
    Warning-At: 15
    Critical-At: 5
    Emergency-Save:
      Enable: false
      Worlds: true
      Players: true
      Spread: true
```

* `Emergency-Save.Enable: true`: under `Critical-At`, the worlds and the players are saved too, at most once a minute. Off by default since Hawn 1.4.7: saving while the server lags makes the lag worse.
* `Worlds` / `Players`: what is saved.
* `Spread: true`: one world, then a few players, at each tick, instead of everything in the same tick. Bukkit can only save on the main thread, so the save can't be asynchronous.

## Update check

Hawn looks for a new version on Spigot at startup, then every 6 hours. When one is out, the console says it, and the players with `hawn.admin` are told when they join, with a link to the Spigot page.

```yaml
# general.yml
Plugin:
  Update:
    Check-Update: true
    Notify-Admins: true
```

* `Check-Update: false`: Hawn never looks for a new version.
* `Notify-Admins: false`: only the console is told (since Hawn 1.4.2).

The message is `Update.Notify-Admins.Messages` in `Messages/<language>/General.yml`, with `%new_version%` and `%current_version%`.

## Other staff commands

`/checkaccount`, `/invsee`, `/ec`, `/ip`, `/getpos`, `/kickall`, `/clearinv`, `/cleargrounditems`, `/clearmobs`, `/broadcast`, `/warning`, the [moderation](moderation.md) (`/mute`, `/kick`, `/warn`) and the [staff tools](staff-tools.md) (`/tp`, `/back`, `/sendall`, `/staffchat`)... see the full list in [Commands](../reference/commands.md).

Since 1.6.2, `Commands/Server-Tools.yml` adds:

* `/lag`: the TPS of the last 1, 5 and 15 minutes (Paper; the last seconds on Spigot) and the memory used. `/tps` is the command of Spigot and Paper.
* `/maxplayers [number]` and `/setmotd <1/2> [text]`: see [Server list](server-list.md).
* `/colors`: the colour and format codes, each written in its colour, and the hex colours.
* `/itemframe <invisible/visible/fixed/unfixed>`: the item frame you look at (5 blocks) shows only its item, or is fixed (its item can't be taken or turned, it can't be broken).
* `/editsign <1-4> [text]`: a line of the sign you look at, with colours (the front on 1.20+). No text clears the line.
