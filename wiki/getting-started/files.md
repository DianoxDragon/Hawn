---
description: What every file of the plugins/Hawn folder is for.
---

# Files and folders

Hawn splits its configuration into many small files: one per feature, one per command. You never have to read them all, open only the file of the feature you want to change.

{% hint style="info" %}
Missing files are recreated with their default values at startup. To reset a file, stop the server, delete it and start the server again.

Missing **options** are added too, at startup and on `/hawn reload`: the new options of an update, or an option deleted by mistake, come back with their default value (the console lists them). Your values are never changed, and the lists you fill yourself (custom commands, auto broadcast messages, schedules, join items, emojis, books, signs, fireworks, help pages, animations, per-world and per-group messages...) are never refilled: a deleted example stays deleted. A file with a YAML error is left as it is (the console says so).

Each file starts with a comment that gives the page of this wiki that explains it. Since Hawn 1.4, on servers 1.18.1 and newer, each option also has a comment above it that says what it does (added to your files at the first start; your own comments are kept). On 1.16 and 1.17, Minecraft can't write comments: only the first one is there.
{% endhint %}

## Overview

```
plugins/Hawn/
├── general.yml                 Main options: language, default world, update check, hooks, MySQL
├── spawn.yml                   Your spawns (written by /setspawn)
├── warplist.yml                Your warps (written by /setwarp)
├── World-List.yml              Worlds created or imported with the world manager
├── command-aliases.yml         Extra aliases of every command
├── CustomCommand.yml           Your own commands (/rules, /discord...)
├── AutoBroadcast.yml           Automatic messages, titles, action bars, boss bars, toasts
├── ServerList.yml              MOTD, slots, full server
├── ServerLinks.yml             Links of the pause menu (1.21+, since 1.6.2)
├── Schedules.yml               Actions at a fixed time (since 1.7.2)
├── Player-Option-General.yml   What is kept between sessions / lobbies
├── Scoreboard-General.yml      Internal scoreboard settings
├── Ranks.yml                   The ranks: prefix, suffix and order of the tab list
├── Commands/                   One file per command (see below)
├── Events/                     Join, chat, protections, void TP, world events...
├── Cosmetics-Fun/              Join fireworks, jump pads, double jump
│   └── Utility/                Lists: fireworks, books, emojis, signs
├── Moderation/                 Moderation.yml: /mute, /kick, /warn (since 1.8.0)
├── Cosmetics/                  Trails, hats, outfits, auras and arrivals of /cosmetics (since 1.8.0)
├── Music/                      Music.yml, and Songs/ for your .nbs files (since 1.9.0)
├── Windows.yml                 Dialogs, forms of Bedrock, rules to accept (since 1.9.0)
├── CustomJoinItem/             Items given on join and the special items
├── Menus/                      One file per menu (since 1.5): servers.yml, profile.yml, language.yml, sky.yml
├── Holograms/                  One file per hologram (since 1.6)
├── NPCs/                       One file per NPC (since 1.7)
├── Parkours/                   One file per parkour (since 1.7)
├── Portals/                    One file per portal (since 1.7)
├── Scoreboard/                 One file per scoreboard
├── Tablist/                    The default tab list (Tablist.yml), then one file per other tab list
├── Messages/                   Every message, one folder per language
│   ├── en_US/
│   ├── fr_FR/
│   ├── de_DE/
│   ├── nl_NL/
│   └── es_ES/
└── StockageInfo/               Data written by Hawn, don't edit it
```

## Root files

| File                        | Content                                                                                                         | Page                                                   |
| --------------------------- | --------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------ |
| `general.yml`               | Update check, date format (`dd-MM-yyyy`), 12/24 hours format, TPS warning, language, default world, hooks, MySQL. | [Hooks](../integrations/hooks.md), [MySQL](../features/database.md) |
| `spawn.yml`                 | Spawn coordinates. Written by `/setspawn`, `/delspawn`.                                                          | [Spawns](../features/spawns.md)                        |
| `warplist.yml`              | Warp coordinates. Written by `/setwarp`, `/editwarp`, `/delwarp`.                                                | [Warps](../features/warps.md)                          |
| `World-List.yml`            | Worlds created/imported with `/hw`, loaded again at every start.                                                 | [World manager](../features/world-manager.md)          |
| `command-aliases.yml`       | Aliases of every command (`/hub`, `/lobby`, `/gm`...).                                                           | [Commands management](../basics/commands-management.md) |
| `CustomCommand.yml`         | Your own information commands.                                                                                  | [Custom commands](../features/custom-commands.md)      |
| `AutoBroadcast.yml`         | The five auto broadcasts.                                                                                       | [Auto broadcast](../features/autobroadcast.md)         |
| `ServerList.yml`            | MOTD, fake slots, joining a full server, anti world downloader kick message.                                    | [Server list](../features/server-list.md)              |
| `ServerLinks.yml`           | The links of the pause menu of the clients 1.21+ (since 1.6.2).                                                   | [Server list](../features/server-list.md#links-of-the-pause-menu) |
| `Schedules.yml`             | The actions at a fixed time (since 1.7.2).                                                                       | [Schedules](../features/schedules.md) |
| `Player-Option-General.yml` | Options kept when a player reconnects (gamemode, vanish, speed, fly...), last position, flying boots.            | [Player options](../features/player-options.md)        |
| `Scoreboard-General.yml`    | `Scoreboard.Enable: false` turns off every scoreboard (restart needed). Also remembers that the default scoreboards were generated. | [Scoreboards](../features/scoreboards.md)              |

## Commands/

One file per command. Every file has at least:

```yaml
<Command>:
  Enable: true            # false = the command answers "disabled"
  Disable-Message: true   # send the "command disabled" message
DISABLE_THE_COMMAND_COMPLETELY: false   # true = the command doesn't exist at all (restart needed)
```

Some files have more options: `Spawn.yml` (teleport delay, custom spawn), `Warp-SetWarp.yml` (delay), `Help.yml` (the whole `/help`), `Hawn.yml` (maintenance and emergency mode), `Gamemode.yml` (quick gamemode, build mode), `ClearChat.yml`, `TitleAnnouncer.yml`... They are described on the page of each feature and in [Commands](../reference/commands.md). `Server-Tools.yml` (since 1.6.2) holds six commands, each with its own `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY`: `/lag`, `/maxplayers`, `/setmotd`, `/colors`, `/itemframe`, `/editsign`. `Lobby-Fun.yml` (since 1.7.1) does the same for `/launch`, `/counter`, `/sit` and `/glow`, with their options (the power of a launch, the radius of a countdown, sitting on stairs). `Announcements.yml` (since 1.7.2) holds `/bossbarannouncer` and `/toast`, and the look of the actions `[bossbar]` and `[toast]`. `Staff-Tools.yml` (since 1.8.0) holds the eight [staff tools](../features/staff-tools.md): `/tp`, `/tphere`, `/tpall`, `/tppos`, `/back`, `/sendall`, `/staffchat` and `/helpop`. `Player-Tools.yml` (since 1.8.1) holds the eight [player tools](../features/player-tools.md): `/afk`, `/msg`, `/reply`, `/ignore`, `/playtime`, `/seen`, `/ptime` and `/pweather`.

## Events/

| File                    | Content                                                                                               | Page                                                 |
| ----------------------- | ----------------------------------------------------------------------------------------------------- | ---------------------------------------------------- |
| `OnJoin.yml`            | Default spawn, teleport on join, inventory/chat clear, gamemode, food/health, XP, fly, title, action bar, speed, potions, boss bar. | [Join and quit](../features/join-and-quit.md), [Spawns](../features/spawns.md) |
| `JoinQuitCommand.yml`   | Actions run when a player joins or quits.                                                             | [Join and quit](../features/join-and-quit.md)        |
| `Chat.yml`              | Anti-swear, chat colours, mentions, emojis.                                                           | [Chat](../features/chat.md)                          |
| `OnCommands.yml`        | Command blocker.                                                                                      | [Commands management](../basics/commands-management.md) |
| `ProtectionPlayer.yml`  | Anti-damage.                                                                                          | [Protections](../features/protections.md)            |
| `PlayerEvents.yml`      | Drops, pick-up, inventory, death, respawn, hunger, off hand, mounts.                                  | [Protections](../features/protections.md)            |
| `ProtectionWorld.yml`   | Build, item frames, interactions, buckets.                                                            | [Protections](../features/protections.md)            |
| `WorldEvent.yml`        | Weather, always day/night, fire, explosions, leaves, mob spawning, shears, portals.                   | [World events](../features/world-events.md)          |
| `VoidTP.yml`            | Teleport players who fall into the void.                                                              | [Void TP](../features/void-tp.md)                    |
| `PlayerWorldChange.yml` | What happens when a player changes world.                                                             | [World change events](../features/world-change.md)   |
| `OtherFeatures.yml`     | Coloured signs, emoji signs, sign system.                                                             | [Lobby fun](../features/lobby-fun.md)                |

## Cosmetics-Fun/

| File                          | Content                                                       |
| ----------------------------- | ------------------------------------------------------------- |
| `OnJoin.yml`                  | Fireworks and lightning strikes when a player joins.          |
| `JumpPads.yml`                | Jump pads.                                                    |
| `DoubleJump.yml`              | Double jump.                                                  |
| `Utility/Firework-List.yml`   | Named fireworks, used with the `[FWLU]: <name>` action.       |
| `Utility/Book-List.yml`       | Written books given as custom join items.                     |
| `Utility/Emojis-List.yml`     | Chat emojis and the `/emoji` menu.                            |
| `Utility/Sign-List.yml`       | Signs of the sign system (and the placed signs, written by Hawn). |

See [Join and quit](../features/join-and-quit.md), [Lobby fun](../features/lobby-fun.md), [Chat](../features/chat.md) and [Custom join items](../features/custom-join-items.md).

## Moderation/ and Cosmetics/

Since Hawn 1.8.0. Each folder is a module that one option turns off.

| File                        | Content                                                       |
| --------------------------- | ------------------------------------------------------------- |
| `Moderation/Moderation.yml` | `Moderation.Enable`, and the options of `/mute`, `/unmute`, `/kick`, `/warn` and `/warnings`. See [Moderation](../features/moderation.md). |
| `Cosmetics/Cosmetics.yml`   | `Cosmetics.Enable`, the worlds without cosmetics, the menu and the command. See [Cosmetics](../features/cosmetics.md). |
| `Cosmetics/Trails.yml`      | The trails of particles.                                      |
| `Cosmetics/Hats.yml`        | The hats.                                                     |
| `Cosmetics/Outfits.yml`     | The outfits (since 1.8.1).                                    |
| `Cosmetics/Auras.yml`       | The auras of particles (since 1.8.1).                         |
| `Cosmetics/Arrivals.yml`    | The effects of an arrival (since 1.8.1).                      |

## Music/ and Windows.yml

Since Hawn 1.9.0.

| File              | Content                                                       |
| ----------------- | ------------------------------------------------------------- |
| `Music/Music.yml` | The radio, the volume, the names of the songs. See [Music](../features/music.md). |
| `Music/Songs/`    | Your `.nbs` files.                                            |
| `Windows.yml`     | The dialogs, the forms of Bedrock and the rules to accept. See [Dialogs, forms and rules](../features/windows.md). |

The copies made by the [editor](../features/editor.md#nothing-is-lost) are in `StockageInfo/Backups/`.

## CustomJoinItem/

| File                      | Content                                                   |
| ------------------------- | --------------------------------------------------------- |
| `General.yml`             | Items given on join (armour and inventory).              |
| `Special-HidePlayers.yml` | The "player visibility" item.                             |
| `Special-LobbyBow.yml`    | The lobby bow.                                            |
| `Special-FunGun.yml`      | The fun gun.                                              |
| `Special-Grappling.yml`   | The grappling hook (since 1.5.5).                         |
| `Special-PearlMount.yml`  | The pearl mount (since 1.5.6).                            |
| `Special-PvPMode.yml`     | The sword of the [PvP mode](../features/pvp-mode.md) (since 1.8.0). |

See [Custom join items](../features/custom-join-items.md).

## Menus/

One file per menu, the name of the file is the name of the menu (since Hawn 1.5). Hawn writes four of them: `servers.yml` (the server selector), `profile.yml`, `language.yml` (since 1.6) and `sky.yml`, the time and the weather (since 1.8.1). See [Menus](../features/menus.md).

## Scoreboard/ and Tablist/

* `Scoreboard/` contains one file per scoreboard. Two are created the first time: `scoreboard.default.yml` and `scoreboard.worldnetherbecausewelikethat.yml`. See [Scoreboards](../features/scoreboards.md).
* `Tablist/Tablist.yml` contains the general options, the default header and footer, and the animations. Every other file of `Tablist/` is a tab list for some worlds or permissions (two examples, `staff.yml` and `nether.yml`, are created once). See [Tab list](../features/tablist.md).

## Messages/

One folder per language, selected by `general.yml` → `Plugin.Language-Type`. Each folder contains:

| File                | Content                                                                    |
| ------------------- | -------------------------------------------------------------------------- |
| `General.yml`       | Prefix, join and quit messages, join MOTD, first join broadcast, teleport messages. |
| `Messages.yml`      | Messages of the player commands and features, error messages.             |
| `Admin.yml`         | Messages of the admin commands (`/hawn`, maintenance, emergency mode...). |
| `AdminPanel.yml`    | Texts of the admin panel.                                                  |
| `WorldManager.yml`  | Texts of the world manager.                                                |
| `SetupLang.yml`     | Texts of the welcome setup.                                                |

See [Translating Hawn](../help/translating.md).

## StockageInfo/

Written by Hawn, you don't need to edit it.

* `YamlPlayer/<uuid>.yml`: player data (name, join dates, options, last position, IP if `Save-IP` is on...) when MySQL is not used. See [Player data and MySQL](../features/database.md).
* `join-order.txt`: the order of arrival of the players, for [`%player_join_number%`](../reference/placeholders.md#order-of-arrival) (without MySQL).
* `Parkour-Records.yml`: the best time of each player on each [parkour](../features/parkour.md#records) (since 1.7, without MySQL).
* `Moderation/<uuid>.yml`: the mutes, kicks and warnings of each player (since 1.8.0, without MySQL).
* `Setup.lock`: created when the [welcome setup](welcome-setup.md) is finished. Delete it to run the setup again.

## Applying your changes

`/hawn reload` (or `/hawn rl`) reloads almost every file. A **restart** is still needed for:

* enabling, disabling or aliasing commands (`DISABLE_THE_COMMAND_COMPLETELY`, `command-aliases.yml`);
* new scoreboard files, or changes to the worlds of a scoreboard;
* the always day / always night tasks;
* removing a hook (PlaceholderAPI...).

{% hint style="info" %}
Use a real text editor (Notepad++, VS Code, Sublime Text...) and keep the YAML indentation with **spaces**, never tabs. You can check a file on [yamllint.com](https://www.yamllint.com/) if Hawn complains about it.
{% endhint %}
