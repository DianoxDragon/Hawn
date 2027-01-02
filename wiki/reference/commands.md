---
description: Every Hawn command, its aliases, its permission and its configuration file.
---

# Commands

{% hint style="info" %}
`<argument>` is required, `[argument]` is optional, `a/b` means "a or b".

Every command can be disabled or aliased, see [Commands management](../basics/commands-management.md). The aliases below are the default ones.
{% endhint %}

## Administration

| Command                                    | Permission                                        | Description                                        |
| ------------------------------------------ | ------------------------------------------------- | -------------------------------------------------- |
| `/hawn [help] [page]`                      | `hawn.admin`                                      | Main admin command. All its sub-commands are on the [Admin tools](../features/admin-tools.md#hawn) page. |
| `/adminpanel` · `/ap` `/pa` `/paneladmin`  | `hawn.adminpanel` + listed in `Commands/AdminPanel.yml` | Opens the [admin panel](../features/admin-tools.md#admin-panel). |
| `/hw` · `/hworld`                          | `hawn.command.world.general`                      | [World manager](../features/world-manager.md). `/hw default [world]` shows or changes the default world (also from the console). |
| `/hawn hologram <create/delete/movehere/addline/setline/removeline/list/enable/disable>` · `/hawn holo` | `hawn.admin.command.hologram` | The [holograms](../features/holograms.md) (since 1.6). |
| `/hawn npc <create/delete/list/info/movehere/rename/skin/addaction/removeaction/enable/disable>` · `/hawn npcs` | `hawn.admin.command.npc` | The [NPCs](../features/npcs.md) (since 1.7). |
| `/hawn parkour <create/setstart/setend/addcheckpoint/removecheckpoint/delete/list/info/top/reset/enable/disable>` · `/hawn parkours` | `hawn.admin.command.parkour` | The [parkours](../features/parkour.md) (since 1.7). |
| `/hawn schedule <list/run>` · `/hawn schedules` | `hawn.admin.command.schedule` | The [schedules](../features/schedules.md) (since 1.7.2). |
| `/hawn menu edit [menu]` | `hawn.admin.command.menu.edit` | The [editor](../features/editor.md) of the menus (since 1.9.0). |
| `/hawn items` · `/hawn joinitems` | `hawn.admin.command.items` | The [editor](../features/editor.md#changing-the-join-items) of the join items (since 1.9.0). |
| `/hawn portal <pos1/pos2/create/delete/list/info/addaction/removeaction/fill/clear/enable/disable>` · `/hawn portals` | `hawn.admin.command.portal` | The [portals](../features/portals.md) (since 1.7). |
| `/checkaccount <player>` · `/checka`       | `hawn.command.checkaccount`                       | Shows the stored information of a player.          |
| `/kickall`                                 | `hawn.command.kickall`                            | Kicks every player (except `hawn.command.bypass.kickall`). |
| `/lag`                                     | `hawn.command.lag`                                | The TPS (1, 5 and 15 minutes on Paper, the last seconds on Spigot) and the memory used (since 1.6.2). |
| `/maxplayers [number]`                     | `hawn.command.maxplayers`                         | Shows or changes the slots of the server without a restart, kept in `ServerList.yml` (since 1.6.2, 1.17+ on Spigot). See [Slots](../features/server-list.md#slots). |
| `/setmotd <1/2> [text]`                    | `hawn.command.setmotd`                            | Changes a line of the MOTD of the server list (since 1.6.2). See [MOTD](../features/server-list.md#motd). |
| `/colors`                                  | `hawn.command.colors`                             | Shows the colour and format codes, each in its colour, and the hex colours (since 1.6.2). |
| `/itemframe <invisible/visible/fixed/unfixed>` | `hawn.command.itemframe`                      | The item frame you look at becomes invisible (only its item shows) or fixed (its item can't be taken or turned) (since 1.6.2). |
| `/editsign <1-4> [text]`                   | `hawn.command.editsign`                           | Changes a line of the sign you look at, with colours; no text clears it (since 1.6.2). |
| `/launch [player] [power] [height]`        | `hawn.command.launch` (`.other` for another player) | Throws a player where they look (since 1.7.1). See [Launch](../features/lobby-fun.md#launch). |
| `/counter <seconds/stop> [radius]`         | `hawn.command.counter`                            | A countdown for the players around (since 1.7.1). See [Countdown](../features/lobby-fun.md#countdown). |
| `/sit`                                     | `hawn.command.sit`                                | Sits you down where you stand, or stands you up (since 1.7.1). See [Sit](../features/lobby-fun.md#sit). |
| `/glow [colour/off] [player]`              | `hawn.command.glow` (`.other` for another player) | Makes a player glow, in a colour (since 1.7.1). See [Glow](../features/lobby-fun.md#glow). |

The six commands of 1.6.2 are in `Commands/Server-Tools.yml` (`Enable`, `Disable-Message`, `DISABLE_THE_COMMAND_COMPLETELY` for each), and their aliases in `command-aliases.yml`.

## Spawns and warps

| Command                                    | Permission                                        | Description                              |
| ------------------------------------------ | ------------------------------------------------- | ---------------------------------------- |
| `/spawn [spawn]` · `/hub` `/lobby`         | `hawn.command.spawn.<spawn>`                      | Teleports to the default or a given spawn. |
| `/spawn tp <player> [spawn]`               | `hawn.command.spawn.teleportothers`               | Teleports another player.                |
| `/setspawn [name] [d:true] [w:worlds]` · `/setlobby` `/sethub` | `hawn.admin`                  | Creates a spawn.                         |
| `/delspawn <spawn>`                        | `hawn.admin`                                      | Deletes a spawn.                         |
| `/spawnlist`                               | `hawn.command.spawn.spawnlist`                    | Lists the spawns.                        |
| `/warp [warp] [player]`                    | `hawn.command.warp` + `hawn.warp.<warp>`          | Teleports to a warp.                     |
| `/setwarp <warp> [w:worlds]`               | `hawn.command.warp.setwarp`                       | Creates a warp.                          |
| `/editwarp <warp>`                         | `hawn.command.warp.editwarp`                      | Moves a warp.                            |
| `/delwarp <warp>`                          | `hawn.command.warp.delwarp`                       | Deletes a warp.                          |
| `/warplist`                                | `hawn.command.warp.warplist`                      | Lists the warps.                         |

Details: [Spawns](../features/spawns.md), [Warps](../features/warps.md). Files: `Commands/Spawn.yml`, `Commands/Warp-SetWarp.yml`.

## Announcements

| Command                                                   | Permission                          | Description                                                        |
| --------------------------------------------------------- | ----------------------------------- | ------------------------------------------------------------------ |
| `/broadcast <message>` · `/bc`                            | `hawn.command.broadcast`            | Message to everyone. `//n` starts a new line.                      |
| `/warning <message>`                                      | `hawn.command.warning`              | Warning message to everyone. Since 1.8.0, `/warn` is its alias only when the [moderation](../features/moderation.md) is off. |
| `/titleannouncer <message>` · `/ta` `/titlea` `/btcast`   | `hawn.command.titleannouncer`       | Title to everyone. `//n` separates the title and the subtitle.     |
| `/actionbarannouncer <message>` · `/bacast` `/aba`        | `hawn.command.actionbarannouncer`   | Action bar to everyone.                                            |
| `/bossbarannouncer [color:] [style:] [time:] <message>` · `/bossbarannouncer stop` | `hawn.command.bossbarannouncer` | Boss bar to everyone (since 1.7.2). See [Boss bar](../features/announcements.md#boss-bar). |
| `/toast <player/all> [icon:] [frame:] <message>` | `hawn.command.toast` | Toast to a player or to everyone (since 1.7.2). See [Toast](../features/announcements.md#toast). |

Options (sounds, fireworks, title durations, "also write it in the chat"): `Commands/Broadcast.yml`, `Warning.yml`, `TitleAnnouncer.yml`, `ActionBarAnnouncer.yml`. The prefixes and formats are in `Messages.yml` → `Broadcast` and `Warning`.

## Chat

| Command                                 | Permission                        | Description                              |
| --------------------------------------- | --------------------------------- | ---------------------------------------- |
| `/cc [c/a/o/other] [player] [reason]`   | `hawn.command.clearchat.*` (see [Chat](../features/chat.md#clear-chat)) | Clears the chat. |
| `/globalmute [minutes]` · `/gmute`      | `hawn.command.mutechat`           | Mutes the chat.                          |
| `/delaychat <seconds>` · `/dchat`       | `hawn.command.delaychat`          | Sets a delay between two messages.       |
| `/emoji`                                | `hawn.command.emoji` (optional)   | Opens the emoji list.                    |

## Moderation

Since Hawn 1.8.0, see [Moderation](../features/moderation.md).

| Command                                 | Permission                        | Description                              |
| --------------------------------------- | --------------------------------- | ---------------------------------------- |
| `/mute <player> [duration] [reason]`    | `hawn.command.mute`               | Mutes a player (`10m`, `1h30m`, `7d`, `permanent`...). |
| `/unmute <player>`                      | `hawn.command.unmute`             | Lets them talk again.                    |
| `/kick <player> [reason]`               | `hawn.command.kick`               | Kicks a player.                          |
| `/warn <player> [reason]`               | `hawn.command.warn`               | Warns a player.                          |
| `/warnings [player] [page]`             | `hawn.command.warnings`, and `hawn.command.warnings.other` for another player | Your warnings, or the ones of a player. |
| `/warnings <player> history [page]`     | + `hawn.command.warnings.other`   | Their mutes, kicks and warnings.         |
| `/warnings <player> remove <number>` · `clear` | + `hawn.command.warnings.other` and `hawn.command.warnings.remove` | Takes one warning back, or all of them. |

## Staff tools

Since Hawn 1.8.0, see [Staff tools](../features/staff-tools.md).

| Command                                 | Permission                        | Description                              |
| --------------------------------------- | --------------------------------- | ---------------------------------------- |
| `/tp <player> [player]`                 | `hawn.command.tp`, and `hawn.command.tp.others` for two players | Teleports to a player. The other forms are the `/tp` of the game. |
| `/tphere <player>`                      | `hawn.command.tphere`             | Brings a player.                         |
| `/tpall`                                | `hawn.command.tpall`              | Brings everybody.                        |
| `/tppos <x> <y> <z> [yaw pitch] [world] [player]` | `hawn.command.tppos`, and `hawn.command.tppos.others` for another player | Goes to a place. |
| `/back`                                 | `hawn.command.back`               | Goes back to the place before the last teleport or death. |
| `/sendall <server>`                     | `hawn.command.sendall`            | Sends every player to another server of the proxy. |
| `/staffchat [message]` · `/sc`          | `hawn.command.staffchat`          | The chat of the staff.                   |
| `/helpop <message>`                     | `hawn.command.helpop`             | A message to the staff.                  |

## Player options

| Command                                    | Permission                               | Description                                      |
| ------------------------------------------ | ---------------------------------------- | ------------------------------------------------ |
| `/option [pv/fly/doublejump/speed/flyspeed/jumpboost/autobc/time/weather]` | `hawn.command.optionplayer.main` + `hawn.command.optionplayer.<option>` | Toggles a [player option](../features/player-options.md). `/option pv all`, `staff` or `none` chooses the state of the player hider. |
| `/speed [0-10]`                            | `hawn.command.optionplayer.speed`        | Toggles or sets your walk speed.                 |
| `/flyspeed [0-10]` · `/fs`                 | `hawn.command.optionplayer.flyspeed`     | Toggles or sets your fly speed.                  |
| `/scoreboard [set/keep/list] [scoreboard]` | `hawn.command.scoreboard.toggle` (see [Scoreboards](../features/scoreboards.md#scoreboard)) | Manages your scoreboard. |
| `/cosmetics [trails/hats/outfits/auras/arrivals/off]` | `hawn.command.cosmetics`                 | The menu of the [cosmetics](../features/cosmetics.md) (since 1.8.0). |
| `/music [radio/shuffle/random/skip/stop]` · `/music play <song>` · `/music volume <0-100>` | `hawn.command.music` | The [music](../features/music.md) (since 1.9.0). |
| `/music play <song> <player>` · `/music stop <player>` | `hawn.command.music.others` | The music of another player (since 1.9.0). |
| `/help [category] [page]` · `/?`           | `hawn.command.help` + `hawn.command.help.<category>` | [Custom help](../features/custom-commands.md#help). |

### Player tools

Since Hawn 1.8.1, see [Player tools](../features/player-tools.md).

| Command                                    | Permission                               | Description                                      |
| ------------------------------------------ | ---------------------------------------- | ------------------------------------------------ |
| `/afk`                                     | `hawn.command.afk`                       | Away from your keyboard, or back.                |
| `/msg <player> <message>` · `/tell` · `/w` | none, or `hawn.command.msg` with `Msg.Use-Permission: true` | A private message.            |
| `/reply <message>` · `/r`                  | none, or `hawn.command.reply`            | Answers the last private message.                |
| `/ignore [player]`                         | none, or `hawn.command.ignore`           | Hides the messages of a player, or shows them again. |
| `/playtime [player]`                       | `hawn.command.playtime`, `hawn.command.playtime.other` | The time played.                   |
| `/seen <player>`                           | `hawn.command.seen`                      | When a player was last here.                     |
| `/ptime <day/noon/sunset/night/midnight/sunrise/20:30/reset>` | `hawn.command.ptime`  | The time of the day that you see.                |
| `/pweather <sun/rain/reset>`               | `hawn.command.pweather`                  | The weather that you see.                        |

## Gamemode

| Command                                   | Permission                                                     | Description                       |
| ----------------------------------------- | -------------------------------------------------------------- | --------------------------------- |
| `/gamemode <0/1/2/3/survival/creative/adventure/spectator> [player]` · `/gm` | `hawn.command.gamemode.self`, `hawn.command.gamemode.other` | Changes the gamemode. |
| `/gamemode`                               | `hawn.command.gamemode.quickgm`                                | Quick switch between two gamemodes (see below). |
| `/gms [player]`, `/gmc [player]`, `/gma [player]`, `/gmsp [player]` | `hawn.command.gamemode.self`, `hawn.command.gamemode.other` | Survival, creative, adventure, spectator. |

`Commands/Gamemode.yml`:

```yaml
Gamemode:
  Options:
    Quick-Mode-Change:     # /gamemode without argument
      Enable: true
      Default-Mode: 0
      Mode1: 0             # switches between Mode1 and Mode2
      Mode2: 1
    Hawn-Build-Mode: ...   # see Admin tools > Build mode
```

## Weather and time

| Command                   | Permission                       | Description                               |
| ------------------------- | -------------------------------- | ----------------------------------------- |
| `/sun` · `/clearw`        | `hawn.command.weather.sun`       | Clear weather in your world.              |
| `/rain`                   | `hawn.command.weather.rain`      | Rain in your world.                       |
| `/thunder`                | `hawn.command.weather.thunder`   | Thunderstorm in your world.               |
| `/day`                    | `hawn.command.time.day`          | Sets the time to `Time.Set.Day.Value` (0). |
| `/night`                  | `hawn.command.time.night`        | Sets the time to `Time.Set.Night.Value` (16000). |

File: `Commands/Weather-Time.yml`.

## Player management

| Command                                         | Permission                                                     | Description                                     |
| ----------------------------------------------- | -------------------------------------------------------------- | ----------------------------------------------- |
| `/fly [player]`                                 | `hawn.command.fly`, `hawn.command.fly.others`                  | Toggles flying.                                 |
| `/heal [player]`                                | `hawn.command.heal`, `hawn.command.heal.other`                 | Heals (and feeds, `Heal.Option.Feed`). Others: `Heal.Others.Enable` must be `true`. |
| `/feed [player]`                                | `hawn.command.feed`, `hawn.command.feed.other`                 | Feeds. Others: `Feed.Others.Enable` must be `true`. |
| `/vanish [player/list]` · `/v`                  | `hawn.command.vanish`, `hawn.command.vanish.others`            | [Vanish](../features/admin-tools.md#vanish).    |
| `/clearinventory [player]` · `/clearinv`        | `hawn.command.clearinv`, `hawn.command.clearinv.others`        | Clears an inventory.                            |
| `/invsee <player>`                              | `hawn.command.invsee`                                          | Opens the inventory of a player.                |
| `/enderchest [player]` · `/ec`                  | `hawn.command.enderchest`, `hawn.command.enderchest.other`     | Opens an ender chest.                           |
| `/workbench [player]`                           | `hawn.command.workbench`, `hawn.command.workbench.other`       | Opens a crafting table.                         |
| `/exp <player> <add/set/take/clear> <amount>`   | `hawn.command.exp`                                             | Manages experience.                             |
| `/hat [player]`                                 | `hawn.command.hat`, `hawn.command.hat.other`                   | Puts the item in hand on the head.              |
| `/skull [player]`                               | `hawn.command.skull`                                           | Gives a player head.                            |
| `/repair` · `/fix`                              | `hawn.command.repair`                                          | Repairs the item in hand.                       |
| `/burn <player> <seconds>`                      | `hawn.command.burn`                                            | Sets a player on fire.                          |
| `/gotop [player]`                               | `hawn.command.gotop`, `hawn.command.gotop.other`               | Teleports to the highest block.                 |
| `/getpos <player>`                              | `hawn.command.getpos`                                          | Shows the position of a player.                 |
| `/ip <player>`                                  | `hawn.command.ip`                                              | Shows the IP of a player.                       |
| `/ping [player]`                                | `hawn.command.ping.self`, `hawn.command.ping.other`            | Shows a ping. The permissions are only checked when `Use_Permission: true` in `Commands/Ping.yml`. |
| `/list [page]`                                  | `hawn.command.list`                                            | Online players (as a menu with `Gui-Version: true`). |
| `/suicide`                                      | `hawn.command.suicide`                                         | Kills yourself.                                 |

## World

| Command                                 | Permission                         | Description                               |
| --------------------------------------- | ---------------------------------- | ----------------------------------------- |
| `/cleargrounditems` · `/cleargi`        | `hawn.command.cleargrounditems`    | Removes the items on the ground, in every world. |
| `/clearmobs` · `/clearm`                | `hawn.command.clearmobs`           | Removes the mobs, in every world.         |

## WorldEdit shortcuts

These shortcuts need WorldEdit. They run the WorldEdit command set in their file (the permissions are the WorldEdit ones).

| Command | Runs      | File              |
| ------- | --------- | ----------------- |
| `/1`    | `//pos1`  | `Commands/1-WE.yml` |
| `/2`    | `//pos2`  | `Commands/2-WE.yml` |
| `/c`    | `//copy`  | `Commands/C-WE.yml` |
| `/p`    | `//paste` | `Commands/P-WE.yml` |

{% hint style="warning" %}
`/p` and `/c` are short names that other plugins also use (plot plugins use `/p`). Disable these shortcuts with `DISABLE_THE_COMMAND_COMPLETELY: true` if they conflict.
{% endhint %}

## Your own commands

Commands created in `CustomCommand.yml` (`/rules`, `/discord`...) have the permission you choose. See [Custom commands](../features/custom-commands.md).
