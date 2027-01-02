---
description: What changed in the recent versions of Hawn.
---

# Changelog

## 1.9.0 BETA

An editor in the game, music, dialogs, forms for the Bedrock players, and an API for the other plugins.

### New

* **An editor in the game**: `/hawn menu edit` changes the menus and makes new ones, `/hawn items` changes the join items. Move, copy, add an item from your inventory, choose its actions in a list. On a slot that is taken, it asks before it replaces an item. The comments of the files are kept, and a copy is made before the changes. See [Editor in the game](../features/editor.md).
* **Music**: `/music` opens a jukebox with a radio (the same song at the same time for everybody), your `.nbs` files, the music discs of the game and the sounds of your resource pack. The volume and the choice of each player are kept. Six arrangements of melodies in the public domain are included. No other plugin is needed. See [Music](../features/music.md).
* **Dialogs**: a menu with `Type: DIALOG` is a dialog of the game for Java 1.21.6 and newer, and a chest for the others. See [Dialogs, forms and rules](../features/windows.md).
* **Forms for the Bedrock players**: with Floodgate, the menus of `Menus/`, `/cosmetics` and `/music` are forms, with the picture of each item on its button. See [Bedrock players](../features/windows.md#bedrock-players).
* **`[confirm[<question>]]: <action>`** asks yes or no before an action.
* **Rules to accept** at the first join (off by default), and the action `[rules]` to read them again. See [Rules to accept](../features/windows.md#rules-to-accept).
* **A developer API**: spawns, warps, menus, music, six events, and your own actions in the files of Hawn (`[coins]: 100`). See [Developer API](../developers/api.md).
* **The action `[music]`**, and the placeholders `%music_song%`, `%music_author%`, `%music_mode%` and `%music_volume%`.
* **Shortcuts to the music**, in the new installations: a jukebox in the hotbar and a button in the profile menu. For your files of before, there is a [snippet to copy](../features/music.md#shortcuts).

The texts are in the seven languages.

### Changed

* `/music` is left to another plugin that has it.

### Tested

With bots on Spigot 26.4.1, Paper 26.4.1, Folia 26.3 and Paper 1.16.5 (Java 8): the editor (moves, copies, texts, actions, a file broken by hand), the music (the notes and their rhythm, the radio with two players, the discs, broken files, the choice kept), the dialogs or their chests, the confirmations, the rules, the forms with a test plugin in place of Floodgate, and the API with a small plugin. On Paper 1.16.5: the update from 1.8.1 (only new lines in the files) and, in the editor, the slots that are taken and the full menus. With MariaDB 10.4 and two lobbies on one database: the rules accepted once for both, and the choice of the music kept. With a real Bedrock client (1.26.71) for Windows on Spigot 26.4.1: the forms and their pictures.

## 1.8.1 BETA

Comfort for the players: AFK, private messages, time played, their own time and weather, and three new kinds of cosmetics.

### New

* **`/afk` and automatic AFK**: a player who does nothing for 10 minutes is away, and back as soon as they move, talk or click. `[AFK]` shows after their name in the tab list with the ranks of Hawn. After a longer time, `Afk.Long` sends them to a spawn or to another server (off by default). See [AFK](../features/player-tools.md#afk).
* **`/msg` (`/tell`, `/w`), `/reply` (`/r`) and `/ignore`**: private messages in the language of each player, with the rules of the chat (advertising, swear words, colours, emojis) and a sound. An ignored player is hidden in the private messages and in the chat; your staff can't be ignored with `hawn.ignore.exempt`. See [Private messages](../features/player-tools.md#private-messages).
* **`/playtime` and `/seen`**: the time played, with the hours of before the update, and when a player was last here. With MySQL, the time of every lobby together, and the server where the player is. See [Time played and last seen](../features/player-tools.md#time-played-and-last-seen).
* **`/ptime` and `/pweather`**, also `/option time` and `/option weather`: each player chooses the time and the weather that they see, kept at the next join, also in a menu (`Menus/sky.yml`). See [Time and weather of a player](../features/player-tools.md#time-and-weather-of-a-player).
* These eight commands are in the new file `Commands/Player-Tools.yml`, each with `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY`, and their aliases in `command-aliases.yml`. They are left to EssentialsX or to another plugin that has them.
* **Outfits**: 10 coloured armours in `/cosmetics`, one of them in a moving rainbow. They never take the place of a real piece of armour. See [Outfits](../features/cosmetics.md#outfits).
* **Auras**: 8 effects of particles around the player, in six shapes (ring, spiral, halo, cloud...). See [Auras](../features/cosmetics.md#auras).
* **Arrival effects**: 6 effects with a sound when a player joins the lobby. See [Arrival effects](../features/cosmetics.md#arrival-effects).
* **Shortcuts to the cosmetics**, in the new installations: an ender chest in the hotbar and a button in the profile menu, which also gets the time played and a sunflower that opens the menu of the time and the weather. For your files of before, there is a [snippet to copy](../features/cosmetics.md#shortcuts).
* **Placeholders**: `%player_afk%`, `%player_afk_state%`, `%player_afk_tag%`, `%player_afk_time%`, `%afk_players%`, `%player_playtime%`, `%player_playtime_hours%`, `%player_time_choice%`, `%player_weather_choice%`, `%player_time_name%`, `%player_weather_name%`, `%cosmetic_outfit%`, `%cosmetic_aura%` and `%cosmetic_arrival%`.

The messages are in the seven languages.

### Changed

* `/msg`, `/tell` and `/w` are the ones of Hawn, still open to everybody. The one of the game stays at `/minecraft:msg`. See [Updating from an older version](../getting-started/updating.md).
* `[cosmetics]: outfits`, `auras` and `arrivals` open the new categories.
* The menu of the cosmetics has a new look: a frame, the cosmetics in the middle, the open category underlined, the locked ones as a gray dye (`Menu.Locked-Icon` in `Cosmetics/Cosmetics.yml`), what the player wears on each tab, and a button to go back to the menu it was opened from. 21 cosmetics per page (36 before).

### Tested

With bots on Spigot 26.4.1, Paper 26.4.1, Folia 26.3 and Paper 1.16.5 (Java 8): the AFK (by command, by itself, the long one, each way to come back), the private messages (answers, aliases, advertising, a muted, a vanished, an ignored player, placeholders and actions not read), `/ignore`, `/playtime`, `/seen`, the time and the weather (kept after a new join), the five categories of cosmetics, the pieces that can't be taken, the shortcuts of the hotbar and of the profile, and an outfit with the PvP mode (not on Paper 26.4.1). On the same servers except Folia: a real chestplate and a death with an outfit. On Spigot and Paper 26.4.1 with one MariaDB database: the time played, the ignored players and `/seen` from one server to the other. On Spigot 26.4.1 and Paper 1.16.5: the menu of the time and the weather, and the new menu of the cosmetics. On Paper 26.4.1: beside EssentialsX, and the update from 1.8.0 (only new lines in the files). Not looked at with a real client: the look of the auras and of the arrival effects.

## 1.8.0 BETA

The moderation, the staff tools, the PvP mode and the cosmetics of the lobby. Each one can be turned off.

### New

* **Moderation**: `/mute <player> [duration] [reason]`, `/unmute`, `/kick`, `/warn` and `/warnings`, with the history of each player, in YAML or in MySQL. With MySQL, a mute given on one lobby reaches the others in 30 seconds at most, and the warnings are counted together. A muted player is told why and for how long, and can't use `/msg`, `/me`... either. `Warn.Actions` runs console commands after a number of warnings (off by default). See [Moderation](../features/moderation.md).
* **Staff teleports**: `/tp <player>`, `/tphere`, `/tpall`, `/tppos` and `/back` (the place before the last teleport or death). `/tp` stays the one of the game for the coordinates, the selectors, the console and the command blocks. See [Staff tools](../features/staff-tools.md).
* **`/sendall <server>`** sends every player of the lobby to another server of BungeeCord or Velocity, 20 a second by default. The console can use it: a [schedule](../features/schedules.md) can empty the lobby at a fixed time.
* **`/staffchat`** (`/sc`), a chat for the staff, and **`/helpop`**, a message of a player to the staff. With MySQL, both reach the staff of every lobby in about two seconds.
* These eight commands are in the new file `Commands/Staff-Tools.yml`, each with `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY`, and their aliases in `command-aliases.yml`.
* **PvP mode**: a sword in the hotbar, as a join item (`Special-Items: Special-PvPMode`). Held for 3 seconds, it gives an armour and lets the player fight the others who hold it too, and only them, without changing your protections. The last blow is not a real death: no death screen, nothing dropped, back to the spawn. See [PvP mode](../features/pvp-mode.md).
* **Cosmetics**: `/cosmetics` opens a menu with 12 trails of particles and 12 hats (blocks and heads). One permission per cosmetic, and yours to add in two files. The trails are hidden with the player hider and `/vanish`, and everything is taken off in the PvP mode and in the worlds you want. See [Cosmetics](../features/cosmetics.md).
* **The action `[cosmetics]`** opens this menu from a join item, an NPC or a menu. See [Actions](../basics/actions.md#cosmetics).
* **Placeholders**: `%player_muted%`, `%player_mute_left%`, `%player_warnings%`, `%pvp_kills%`, `%pvp_deaths%`, `%pvp_ratio%`, `%pvp_streak%`, `%pvp_mode_state%`, `%pvp_players%`, `%cosmetic_trail%` and `%cosmetic_hat%`.

The messages are in the seven languages.

### Changed

* `/warn` was the alias of `/warning` (a message to everyone): with the moderation on, it warns one player. `/kick` is the one of Hawn too. See [Updating from an older version](../getting-started/updating.md).
* No double jump and no parkour during the PvP mode.
* The startup report shows the state of the moderation, the number of cosmetics and a `Warn.Expire-After` that can't be read.

### Fixed

* On Spigot 26.4, a player respawned without the death screen (`Death.Respawn` of `Events/PlayerEvents.yml`, on by default) could not be hurt any more until they left the server.
* `%player_health%` shows one decimal (`14.5`, not `14.473334312438965`).
* With MySQL, a player who went from one lobby to another could leave an error `Duplicate entry` in the console.

### Tested

With bots on Spigot 26.4, Paper 26.4, Folia 26.3 and Paper 1.16.5 (Java 8): the five commands of the moderation (durations, wrong duration, reason, permissions, a player who is away, a protected player with LuckPerms, the languages); the PvP mode (the countdown, the armour, who can hit who, the last blow, a quit during a fight, a change of world, the player hider); the cosmetics (each category, the permissions, a real helmet, the player hider, the PvP mode). On Spigot and Paper 26.4 with one MariaDB database: a mute and an unmute from the other server, the warnings counted together, a cosmetic chosen on one server and found on the other. On Paper 26.4: the server killed in the middle of a fight, the player finds their own armour. On Spigot 26.4 and Folia 26.3: the warnings that expire and the worlds without cosmetics. With a real client of 26.4: the 12 trails, the 12 hats, the menu, a fight until the last blow, the kick screen, and a player who can be hurt again after an automatic respawn. On Paper 1.16.5: the modules turned off. The update from 1.7.2: only new lines in the files.

The staff tools, with bots on the same four servers: each teleport (another world, `~`, a wrong place, another player, a vanished player, without permission), `/back` after a teleport, twice and after a death, the staff chat (on, off, from the console), `/helpop` (its delay, colours, placeholders and actions not read). On Paper 26.4: `/tp` in a command block and with `/execute`. With Spigot 26.4, Paper 26.4 and Folia 26.3 on one MariaDB database: the staff chat and `/helpop` on every server, 15 messages at the same time received once each, `/hawn reload`. Behind Velocity 4.4: `/sendall` by a player and by the console, an unknown server, round trips of six players. Not tested behind BungeeCord.

## 1.7.2 BETA

Announcements: in a boss bar, in a toast, and at a fixed time.

### New

* **`/bossbarannouncer <message>`** and the action **`[bossbar]`**: an announcement in a boss bar that empties until its end. The colour, the notches and the time go before the message (`color:RED style:SEGMENTED_10 time:60`), or between brackets in the action (`[bossbar[RED,SEGMENTED_10,200]]: ...`). It has its own bar: the one of the join or of the auto broadcast stays. See [Boss bar](../features/announcements.md#boss-bar).
* **`/toast <player/all> <message>`** and the action **`[toast]`**: your text and your icon in the window of the advancements, at the top right of the screen (`[toast[DIAMOND,CHALLENGE]]: ...`). Nothing is left in the advancements of the player. Needs the plugin PacketEvents; without it, the text is shown in the action bar. See [Toast](../features/announcements.md#toast).
* **`Schedules.yml`**: actions and commands at a fixed time, every day at 21:00, the weekend at 10:00 or every hour, in the timezone you want. `/hawn schedule list` shows the next time of each one, `/hawn schedule run <name>` tries one now. Off by default. See [Schedules](../features/schedules.md).
* **Auto broadcast in toasts**: a fifth type, `Toasts`, in `AutoBroadcast.yml`, off by default. `[bossbar]` and `[toast]` also work in the chat announcements. See [Toasts](../features/autobroadcast.md#toasts).

The two commands are in the new file `Commands/Announcements.yml`, each with `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY`, and their aliases in `command-aliases.yml`. The messages are in the seven languages.

### Changed

* A chat announcement of the auto broadcast made of actions only (`[title]`, `[bossbar]`...) no longer shows the header and the footer around nothing.
* `/hawn debug` also checks the options of `[bossbar]` and `[toast]`, the icons of the toasts, and the times, days and timezone of `Schedules.yml`.
* [XSeries](https://github.com/CryptoMorin/XSeries) 14.1.0 (13.7.1 before), the library that reads the names of the materials, sounds, effects and particles: it knows the ones of 26.4.

### Fixed

* In the action bar and the boss bar of the auto broadcast, every player saw the placeholders of the first one (`%player%` showed the same name to everybody).
* On 26.4, the particles `SNOWBALL` and `FREEZING` and the poplar leaves (`RED_POPLAR_LEAVES`...) were not recognised: nothing was shown.

### Tested

With bots on Spigot 26.4, Paper 26.4, Folia 26.3 and Paper 1.16.5 (Java 8): `/bossbarannouncer` (each player sees their own name, the colour and the notches, the bar goes down then leaves, a new one takes its place, `stop`), `/toast` for a player and for everyone, with ten icons of which the blocks of 26.x, a head and the default one; wrong options, `WATER` and `AIR`, an unknown player and a player without permission refused; a toast without PacketEvents (in the action bar); the schedules (once at their minute, every hour, another day, turned off, a time without quotes, the command of the console once, `/hawn reload` in the same minute, wrong values in the console and in `/hawn debug`); the auto broadcast in the chat, the action bar, the boss bar and the toasts, with two players. The update from 1.7.1: only new lines in the files.

What 1.7.1 could not test with a player on 26.4 now is, on Spigot and Paper 26.4: the scoreboard, the join items, `/launch`, `/counter`, `/sit`, `/glow`, the NPCs and the holograms. They work without any change.

The new XSeries was compared with the old one on Spigot 26.4, Paper 26.4 and Paper 1.16.5: no name of a material, sound, effect, particle or enchantment is lost or read differently.

## 1.7.1 BETA

Small pleasures of the lobby: four commands, and two actions for your menus, NPCs and portals.

### New

* **`/launch [player] [power] [height]`** and the action **`[launch]`**: the player is thrown where they look. From a menu, an NPC or a portal, `[launch]: 3 1.2` sets the power and the height. The fall that follows doesn't hurt. See [Launch](../features/lobby-fun.md#launch).
* **`/counter <seconds> [radius]`** and the action **`[counter]: <seconds> [radius]`**: a countdown for the players around, a title and a sound each second by default, then `GO!`. Its lines are actions in `Messages.yml` (`Counter.Tick`, `Counter.Go`). See [Countdown](../features/lobby-fun.md#countdown).
* **`/sit`**, and sitting on stairs and slabs with a right click, empty hand: the benches of the lobby. Per world, with `hawn.fun.sit`. Sneak to stand up. See [Sit](../features/lobby-fun.md#sit).
* **`/glow [colour] [player]`**: the player glows through the walls, in one of the 16 colours. With the ranks of Hawn, they keep their prefix. See [Glow](../features/lobby-fun.md#glow).

The four commands are in the new file `Commands/Lobby-Fun.yml`, each with `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY`, and their aliases in `command-aliases.yml`. Their messages are in the seven languages.

### Minecraft 26.4

Hawn 1.7.1 runs on Spigot and Paper 26.4.


* **The blocks and items of 26.x** work in the files of Hawn (join items, menus, jump pads, protections...): the poplar wood, the cushions, the straw bed, the wool and concrete stairs and slabs of 26.x, and the packed ice bricks, snow bricks, calcite blocks, icicles and ice balls of 26.4. Before, Hawn knew the names up to 1.21.11 only and put a `BARRIER` in their place. See [Materials](../reference/values.md#materials).
* **The poplar doors, fence gates and trapdoors** are protected like the other woods (`POPLAR_DOOR`, `POPLAR_FENCE_GATE`, `POPLAR_TRAPDOOR` in `Events/ProtectionWorld.yml`).
* **`FREEZE`** is in the default `Damage-Type-List` of `Events/ProtectionPlayer.yml` for the new files, on 1.17 and newer: the powder snow, and the Freezing effect of the frostbites and potions of 26.4. Existing files keep their list: add it yourself if you use `Anti-Damage.Custom`.
* **The effects of the newer versions** work in `[effect]` and `[effectclear]`: `FREEZING` of 26.4 was replaced by `HUNGER` before. The new sounds of 26.4 (`BLOCK_ICE_CRYSTAL_AMBIENT`...) already worked in `[sound]`.

### Tested

With bots on Paper 1.16.5 (Java 8) and Spigot 26.3: `/launch` for yourself, for another player and from the console, without permission and with a wrong number; `[launch]` and `[counter]` in a custom command; `/counter` (one title a second, for the players near only, `stop`, a radius); `/sit` (the height of the seated player on both versions), stood up with `/sit` and by sneaking; a stair clicked (seated at its top), a top stair and a player without `hawn.fun.sit` refused, the seat removed when the stair is replaced or the player leaves; `/glow` in a colour (the team and its colour seen by another player), off, an unknown colour, from the console, and seen by a player who joins after. On Spigot 26.3: join items in `POPLAR_DOOR`, `MAGENTA_WOOL_STAIRS` and `black_cushion` given as these items (and accepted by `/hawn debug`), still replaced by a `BARRIER` with a warning on Paper 1.16.5 where they don't exist; `FREEZE` in the new `ProtectionPlayer.yml` of 26.3, not in the one of 1.16.5. On Spigot 26.4 and Paper 26.4 (with PacketEvents 2.15.0), from the console: Hawn starts and reloads without error; `/hawn debug` accepts the blocks and items of 26.4 (`PACKED_ICE_BRICKS`, `ICE_BALL`, `snow_brick_stairs`, `ICICLE`, `POLISHED_CALCITE_BRICK_WALL`, `minecraft:brittle_ice`), the sound `BLOCK_ICE_CRYSTAL_AMBIENT` and the effect `FREEZING`, and still finds a misspelt block and sound; the commands of Hawn that have the name of a command of the game (`/gamemode`, `/help`) don't stop Spigot 26.4 from starting. Without a player on 26.4: no ViaVersion and no bot for this version yet.

## 1.7.0 BETA

The lobby showcase: NPCs, parkours and portals, built in game with `/hawn`.

### New

* **NPCs** (`/hawn npc`): players with the skin of any account, standing in the lobby, with a name above them (several lines, placeholders, the language of each player). Each player near them sees them look at them, and they run [actions](../basics/actions.md) on a left or a right click: open the server selector, send to a server... One file per NPC in `NPCs/`, per world and per permission. They are sent in packets (no entity on the server) and need [PacketEvents](https://modrinth.com/plugin/packetevents), like the holograms. See [NPCs](../features/npcs.md).
* **Parkours** (`/hawn parkour`): a start, checkpoints in order and an end, set by walking on them. A clock in the action bar, back to the last checkpoint after a fall, two items (back to the checkpoint, quit), actions at the end and for a new record. The best times are kept in YAML, or in MySQL for the whole network, and `%parkour_top_<name>_<n>_name%` / `_time%` show them in a [hologram](../features/holograms.md). See [Parkour](../features/parkour.md).
* **Portals** (`/hawn portal`): an area selected with the wand of WorldEdit, or with `/hawn portal pos1` and `pos2`, that runs actions when a player walks in (`[bungee]`, `[warp]`, `[menu]`...), with a cooldown, a permission and particles (`PORTAL` for a new portal, so that the players see it). The edges of the area are drawn in particles for the admin who creates it, and `/hawn portal fill` fills it with nether portal blocks that don't break and don't lead to the Nether. See [Portals](../features/portals.md).

The messages of the three commands and of the parkours are in the seven languages. The permissions are `hawn.admin.command.npc`, `hawn.admin.command.parkour` and `hawn.admin.command.portal`.

### Improved

* The double jump is turned off during a parkour run, and comes back at its end.

### Tested

With bots on Paper 26.3 and Paper 1.16.5 (Java 8): parkours created by commands, a run walked then sprinted (the time, the record, `/hawn parkour top`), a checkpoint missed, a fall sent back to the checkpoint, the two items, the run stopped by a teleport, the double jump given at the join taken back during the run. A portal walked into on 1.16.5 and teleported into on 26.3, with its outline and its `PORTAL` particles. An NPC with the skin of an account (the packets of a 1.16.5 and of a 26.1 client), its name in a text display on 26.3, its head turning, a right and a left click (one action for a double click), and shown again after `/hawn reload`. The usages and errors of the three commands (an unknown name, a wrong number).

## 1.6.2 BETA

Tools for the admins: the links of the pause menu, six new commands, and the server list fixed.

### New

* **Links of the pause menu**: `ServerLinks.yml` puts your links (website, Discord, rules, store...) in the pause menu of the players, under **Server Links**, on a 1.21+ server. A `Type` (`WEBSITE`, `SUPPORT`, `COMMUNITY_GUIDELINES`...) is named by the game in the language of each player; a `Name` is your own text, with colours. Off by default. See [Server list](../features/server-list.md#links-of-the-pause-menu).
* **`/lag`**: the TPS of the last 1, 5 and 15 minutes (Paper; the last seconds on Spigot) and the memory used.
* **`/maxplayers [number]`**: shows or changes the slots of the server without a restart (Paper, Spigot 1.17+), kept in `Slots.Max-Players` of `ServerList.yml` and set again at each start.
* **`/setmotd <1/2> [text]`**: changes a line of the MOTD of the server list, with colours. It turns the random MOTDs off, so that this one is shown.
* **`/colors`**: the colour and format codes, each written in its colour, and the hex colours (MiniMessage on Paper).
* **`/itemframe <invisible/visible/fixed/unfixed>`**: the item frame you look at shows only its item, or is fixed (its item can't be taken or turned).
* **`/editsign <1-4> [text]`**: changes a line of the sign you look at, with colours. No text clears the line.

The six commands are in `Commands/Server-Tools.yml`, with their permissions `hawn.command.<command>`, their messages in the seven languages and their aliases in `command-aliases.yml`.

### Improved

* The startup report and `/hawn debug` also list a command of Hawn that the server had first (`/tps` of Spigot and Paper, as an alias for instance) or that a plugin registered in its code: the command of Hawn is at `/hawn:<command>`.
* A command of Hawn typed wrongly (an argument missing, a word in place of a number) no longer writes an error "Please report it on GitHub" in the console: the player gets the usage, and `/hawn debug` counts it (`Plugin.Debug: true` shows it in the console).

### Fixes

* With the `Menus/` folder deleted, `/hawn reload` and the restart wrote `servers.yml` and `profile.yml` again, but not `language.yml`. A `language.yml` deleted alone still stays deleted.
* `/titleannouncer` and `/actionbarannouncer` without a message only showed "Error", and `/gamemode` with a mode that doesn't exist (`/gamemode 9`) answered nothing: they give their usage now.
* The server list kept the slots of the start: it follows a change of `max-players` now.
* An empty or missing `Motd.Classic.Random-List` broke the server list with `Random: true`: the `Main` MOTD is shown instead.

### Tested

With bots on Paper 26.3 and Paper 1.16.5 (Java 8): the links received by a 26.1 client (two types and two names), `/lag`, `/maxplayers 50` (the server and its list), `/setmotd` read by a ping of the server list, `/colors`, `/itemframe invisible` and `fixed` on an item frame, `/editsign` on a wall sign (front text on 26.3, `Text2` on 1.16.5), and a `tps` alias of `/lag` listed as taken by the server. Then 60 wrong uses of the commands, by a player and by the console (no argument, a word or a negative or huge number, an unknown mode, too many arguments): each gets its usage or a message, none writes an error. And the `Menus/`, `Holograms/` and `Translations/` folders deleted, then written again by `/hawn reload`.

## 1.6.1 BETA

A code audit, and the commands that another plugin also has are left to it.

### New

* **Commands that another plugin also has**: a command of Hawn that another plugin declares too (`/spawn` of EssentialsSpawn, `/fly`, `/heal`, `/warp` of EssentialsX...) is left to that plugin, whatever the order in which the plugins start. Before, the plugin that started first got it. The startup report lists them and `/hawn debug` explains each one. A command left to a plugin that fails to start comes back to Hawn once the server has started. `Plugin.Commands.Conflicts.Keep-Hawn-Commands` in `general.yml` keeps the commands you choose to Hawn, and `Give-Way-To-Other-Plugins: false` turns it off. See [Enabling, disabling and aliasing commands](../basics/commands-management.md#commands-that-another-plugin-also-has).
* **`/hawn:<command>`**: every command of Hawn answers to its `hawn:` prefix (`/hawn:spawn`), even when another plugin has the same command. Before, the prefix was the name of the command itself (`/spawn:spawn`). The startup hint "create one with /setspawn" names `/hawn:setspawn` when `/setspawn` is left to another plugin.

### Improved

* **Join items**: they no longer fall on the ground when their player dies (another player could pick them up), and they can't be put in a chest, an ender chest or any other inventory, by a shift click, a number key, the F key or a drag. This matters on the servers where the items can be moved (`Items.Move.Disable: false` in `Events/PlayerEvents.yml`). The build mode is not concerned.
* **Anti-advertising**: the dots of other alphabets (`server。net`), the fullwidth letters (`ｐｌａｙ．ｓｅｒｖｅｒ．ｎｅｔ`) and an IP address with spaces after its dots (`192. 168. 1. 1`) are caught. A sentence such as `Fine. 2. 5 apples` still goes through.
* **Anti-swear**: a word hidden behind colour codes (`f&cxxx`) or written in fullwidth letters is caught. The message then loses its colours to replace the word.

### Fixes

* `/workbench <player>` opened the crafting table of another player with the permission of `/workbench` only: it needs `hawn.command.workbench.other` now, like `/enderchest`.
* An item dragged over the slots of a menu of `Menus/` was put in it, and lost when the menu closed.
* An empty line in `Anti-Swear.List` matched every message.
* The commands of Hawn that open another one (`/warplist` after `/warp`, `/delwarp`, `/editwarp`, and `/list 1`) opened the command of another plugin when it had the same name.

### Tested

With bots on Paper and Spigot 26.3 next to EssentialsX and EssentialsSpawn 2.22: 42 commands left to them, `/spawn` answered by EssentialsSpawn and `/hawn:spawn` by Hawn, `Keep-Hawn-Commands: [spawn]` giving `/spawn` back to Hawn, the join items in an ender chest (a lobby bow stays out, a block of dirt goes in), the death of a player, `/hawn:workbench <player>` with and without `.other`, and the chat filters. On Paper 1.16.5 (Java 8), where EssentialsX fails to start: the 42 commands come back to Hawn, the death of a player and the chat filters.

## 1.6.0 BETA

Hawn runs on Folia and Purpur, speaks to each player in their own language, comes in Italian and Portuguese, and shows holograms.

### New

* **Folia**: every task of Hawn runs on the thread of the region, the entity or the player it touches (the global region for the others), and `plugin.yml` declares `folia-supported`. A command on another player (`/fly`, `/gmc`, `/heal`, `/clearinv`, `/burn`, `/spawn <player>`...) runs on the thread of that player, the actions of Hawn (messages, commands, sounds, titles) on the thread of their player, and the commands of the console on the global region. The [world manager](../features/world-manager.md) is off on Folia, with a message: Folia can neither create nor unload a world while the server runs. Tested with bots on Folia 26.3, with two players in two regions.
* **Purpur**: tested like Spigot and Paper (it runs as Paper).
* **The language of each player**: each player gets the messages in the language of their game (a French Minecraft gets the French messages, a Brazilian one the Portuguese ones, on the same server), else in the language of the server. The messages sent to everyone (join and quit, `/broadcast`, `/warning`, the maintenance, the urgent mode, the mute of the chat...) reach each player in their language. `Plugin.Language-Per-Player: false` in `general.yml` gives everyone the language of the server, as before. Before 1.20.2, the game sends its language just after the join: the first messages of the join use the language of the server. The console, the admin panel, the world manager and the welcome setup keep the language of the server. See [Translating Hawn](translating.md).
* **Italian** (`it_IT`) and **Portuguese of Brazil** (`pt_BR`): Hawn now comes with seven languages. The welcome setup shows the flag of Brazil.
* **The language menu**: `Menus/language.yml`, opened by `/language` and by the book of the profile, lets a player choose their language, or go back to the language of their game. Their choice is kept, in their file and in MySQL. The action `[language]: <code>` (or `client`) and the placeholders `%player_language%` and `%player_language_choice%` are new. The menu is written once, also on the servers that had their menus before 1.6 (their profile has no book: add `[menu]: language`, or use `/language`).
* **Your texts in several languages**: `{lang_<key>}` in a menu, a scoreboard, the tab list, an announcement, a hologram... is replaced by the text of the key in `Translations/<language>.yml`, in the language of each player. The files written the first time (the menus, the scoreboards, the tab list, the auto broadcast, the join commands) now use keys, in the seven languages. Your files keep their texts.
* **Holograms**: lines of text at a place, sent in packets to each player near it (no entity on the server), with their placeholders, their language and `{anim_<name>}` animations. A text display on 1.19.4+ (billboard, background, shadow, scale), invisible armor stands before. `/hawn hologram create/delete/movehere/addline/setline/removeline/list/enable/disable`, one file per hologram in `Holograms/`. They need the plugin [PacketEvents](https://modrinth.com/plugin/packetevents). See [Holograms](../features/holograms.md).

### Improved

* The messages "You have to change the spawn on ... on Events/OnJoin.yml" (a spawn of the files that doesn't exist yet) were in English in the code: they are `Error.Change-Me` of `Messages.yml` now, in the language of the player.
* The `%prefix%` and the yes / no of the placeholders (`%player_vanished%`...) are in the language of the player.

### Fixes

* `/gmc`, `/gms`, `/gma` and `/gmsp` on another player told the admin that their own gamemode was changed, and `/heal <player>` told the admin that they were healed: these messages name the player now.

### Tested

The update from 1.5.7 was tested on Spigot, Paper, Purpur and Folia 26.3, with MySQL shared by two servers: the files keep every value (only options are added), the spawns, warps, ranks and options of the players are kept, and the language chosen on one server is found on the other. A new installation was tested on Paper 1.20.1, 1.18.2 and 1.16.5 (Java 8): the files with `{lang_<key>}`, the language menu, the holograms as text displays (1.20.1) and armor stands (1.18.2, 1.16.5), and 4 players for several minutes with an animated hologram and `/hawn reload`.

## 1.5.7 BETA

The final check before 1.6: a code audit and a full regression with bots on Spigot and Paper, behind Velocity, with MySQL.

### Improved

* `/speed <n>` and `/flyspeed <n>` while the option is off now say to turn it on first, with the command that does it (`/speed`, `/flyspeed`, `/option speed`, `/option flyspeed`), instead of "You disabled this option" to a player who never did. The message is `PlayerOption.Error.Turn-On-First`.
* `/hw delete` also deletes a world that is not loaded, as the world manager does (its folder only; on Paper 26.x, its folder in `world/dimensions`). The main world and its dimensions are still protected.
* An emoji without `Shape`, or with an empty word in `Replace_With`, is skipped with a warning in the console, and `/emoji` shows an emoji without its `Gui` part on paper with its name.

### Fixes

* With MySQL, the options of a player changed on another server of the network were not seen by `/speed <n>`, `/flyspeed <n>`, `/option`, `/fly` and the double jump, which read the file of the player on this server: `/speed 5` said the option was off, and `/speed` then turned it off. The options of MySQL are now copied into the file of the player when they join, including those of a table another server created since the start.
* An emoji without `Shape` made every message with its word fail in the console, and one without `Gui.Material` made `/emoji` fail.
* A message sent while `/hawn reload` loaded the emojis again could lose its emojis or fail.
* `%timedelaypvcji%` asked outside the main thread (the chat, PlaceholderAPI) could read the delays of the visibility item while they changed.
* The update check ran twice: every 5 hours and every 6 hours.

## 1.5.6 BETA

### New

* A new special item, the pearl mount (`Special-PearlMount`): a right click throws an ender pearl that is never used up. The player rides it and steers it with their look (`Steer`), and gets off with a right click again or by sneaking; or, with `Ride: false`, they are teleported where it lands, without damage nor endermite. A trail of particles follows the pearl (`Trail`, a purple `DUST` by default). The flight stops after `Max-Seconds`, `Max-Distance` blocks or out of the `Height` range (off by default), with a delay between two flights (`%timedelaypearlmountcji%`), no fall damage after it, and only in the worlds of its join item. Its options are in `CustomJoinItem/Special-PearlMount.yml`. See [Custom join items](../features/custom-join-items.md#pearl-mount-special-pearlmount).
* The grappling hook throws its line faster (`Line-Speed`, 2.0 by default), and a sound and particles tell when the hook catches a block it can pull to (`Hit` in `CustomJoinItem/Special-Grappling.yml`).
* Spanish: Hawn now comes with `Messages/es_ES`, next to English, French, German and Dutch. Choose it in the welcome setup (the Spanish flag) or with `Plugin.Language-Type: es_ES` in `general.yml`. The menus written the first time (`Menus/servers.yml` and `Menus/profile.yml`) are in Spanish too. See [Translating Hawn](translating.md).

### Improved

* `/spawn`, `/warp`, the void TP, `/gotop`, the world manager and Edit Player load the chunk of the destination before the teleport on Paper, instead of freezing the server while it loads.
* The grappling hook doesn't throw its line any more while its delay is not over. Its default `Max-Distance` is 45 blocks (a file that already has 30 keeps it).
* The scoreboards, the tab lists, the ranks, the world manager, MySQL, the server selector and the TPS warnings plan their tasks like the rest of Hawn: nothing calls the scheduler of Bukkit directly any more, to prepare Folia in Hawn 1.6.

### Fixes

* Two ranks (or two players with LuckPerms) whose names begin the same way shared a team: the wrong prefix above the head.
* A menu with a `{anim_<name>}` whose animation doesn't exist was drawn again at every tick.
* A head of a player Mojang doesn't know was asked again at each refresh of the menu: it is asked again after 5 minutes now.
* A player refused by the server at the last moment (ban, whitelist, full server) still took a join number (`%player_join_number%`).
* `/hawn rank set` with a Bedrock name like `.Steve` broke `Ranks.yml`: such a player must be online, their rank is kept under their UUID.

## 1.5.5 BETA

### New

* A new special item, the grappling hook (`Special-Grappling`): a fishing rod thrown on a block pulls the player to it when reeled in. With a delay between two pulls (`%timedelaygrapplingcji%`), no fall damage after the pull, a maximum distance, and only in the worlds of its join item. It never wears out and doesn't pull the other players. Its options are in `CustomJoinItem/Special-Grappling.yml`. See [Custom join items](../features/custom-join-items.md#grappling-hook-special-grappling).
* The anonymous stats of [bStats](https://bstats.org/plugin/bukkit/Hawn/4563) also count the modules that are on (join items, scoreboard, tab list, double jump...), to know what to improve first. See [FAQ](faq.md).

### Fixes

* While a player was in `/hawn noclip`, Hawn saved every player of the server 10 times per second.

## 1.5.4 BETA

### New

* Dutch: Hawn now comes with `Messages/nl_NL`, next to English, French and German. Choose it in the welcome setup (the Dutch flag) or with `Plugin.Language-Type: nl_NL` in `general.yml`. The menus written the first time (`Menus/servers.yml` and `Menus/profile.yml`) are in Dutch too. See [Translating Hawn](translating.md).

### Improved

* The server selector is checked behind Velocity 4.3: the player counts (`%bungee_<server>%`, `%bungee_total%`) and the `[bungee]:` click work with the default `bungee-plugin-message-channel = true`. See [BungeeCord / Velocity](../integrations/bungeecord.md).

### Fixes

* The memory, CPU and disk values of `/hawn info` were read on the main thread every 3 seconds. On Windows, reading the disk space can hang for seconds, and the whole server with it (seen on Paper: "The server has not responded for 10 seconds"). They are read outside the main thread now.

## 1.5.3 BETA

### New

* Edit Player (`/hawn editplayer <player>`) does much more: the fly, the walking and flying speeds, the vanish, heal and feed, bring the player to you, the rank given by hand, who the player sees (the player hider), and the world, gamemode and rank of the player on its head. The gamemode goes back with a right click. See [Admin tools](../features/admin-tools.md#player-editor).
* Short commands for `/hawn`: `/editplayer` (`/ep`), `/hrank`, `/hmenu` and `/hdebug`, on for the new installations. See [Commands management](../basics/commands-management.md#aliases).

### Improved

* Edit Player shows what changed at once, and tells the admin.

## 1.5.2 BETA

### New

* The admin panel (`/ap`) edits more than `true` / `false`: the numbers (left click +1, right click -1, Shift for 10), the choices like `AUTO` / `true` / `false` or `ALL` / `JOIN-ITEMS` / `NONE` (a click for the next one), and the texts, typed in the chat (`cancel` keeps the value). See [Admin tools](../features/admin-tools.md#admin-panel).
* `Sound` for the chat announcements of `AutoBroadcast.yml`, like the titles, the action bar and the boss bar. The vote message of a new installation has one.

### Fixes

* `[back]` in the menus went back one menu only, then back and forth between the last two: it now goes back step by step.
* The conditions of the menus: a value with an operator in it (a LuckPerms prefix `&8>> `, a name) cut the condition at the wrong place. The condition is now cut as it is written, then the placeholders are replaced on each side.

## 1.5.1 BETA

### New

* The setup has a page for the modules, after the language: the join items, the tab list, the boss bar and the title on join, the double jump, the void TP, the anti-swear and the anti-advertising, turned on or off with a click. See [Welcome setup](../getting-started/welcome-setup.md#step-2-modules).
* The files written by Hawn (a new installation, a file deleted to get it back) name the worlds of your server in their `Worlds` lists, not `world`: the default world, and the nether and the end of the main world.

### Improved

* No restart at the end of the setup: Hawn reloads its files, every change is applied at once. When nothing was changed, the setup just closes.
* `/hawn setup` asks first: **Run the setup of Hawn again?** A `/hawn setup` typed by mistake no longer leaves you in the setup. A setup opened again ends with Escape on its first steps.
* The menus of the setup are numbered from 1 to 4.

### Fixes

* The join items with `Worlds:` in a world that is not in `General-Option.World`: they were given, but a click did nothing and they could be dropped, and the special items (player hider, fun gun, lobby bow) were not given at all.
* Two join items on the same slot for two worlds: only one of them ran its actions, and `Use_Permission_Per_Item` checked the permission of the other one. Each item is now found by its own tag.
* The language and world steps of the setup were opened again every quarter of a second while they were open (the menu blinked).

## 1.5 BETA

### New

* **Menus**: your own menus in the `Menus/` folder, one file per menu, in a format close to DeluxeMenus with the words and the actions of Hawn. A menu opens with its own commands (`Open.Commands`), a join item, or the `[menu]: <name>` action anywhere in Hawn. Rows or a hopper/dispenser, a permission and worlds to open it, actions on open and on close, a fill item, items on one or several slots (`Slots: [0-8, 18]`), the item shown by priority and conditions (`View-Requirements`), actions per click type (`Left-Actions`, `Shift-Right-Actions`...), conditions to click with a message when they are not met (`Click-Requirements`), and the items with `Update: true` built again every `Refresh` ticks while the menu is open. See [Menus](../features/menus.md).
* The conditions: `permission:`, `!permission:`, `world:`, and a comparison after the placeholders (`%bungee_survival% < 100`, `%player_world% == lobby`).
* The actions `[menu]: <name>`, `[close]`, `[refresh]` and `[back]`.
* Animations in the menus: `{anim_<name>}` in the title (1.20+), the names, the lores, the materials and the fill of a menu, with their frames and their speed in `Animations`, like the tab list. Only the slots that change are sent again.
* The heads: `head:%player%`, `head:<player>` and `head:<Base64>`. The skin of a player not connected is found in the background, never on the main thread: a menu opens at once.
* The server selector: `Menus/servers.yml`, with the number of players of each server updated while it is open. The compass of a new installation opens it, and `/servers`.
* The profile: `Menus/profile.yml`, opened by the head of the join items (new installations) and `/profile`, an example of what a menu can do: the placeholders of the player, the fly and the speed on, off or locked, the player hider with the left and the right click, live items.
* `%player_option_<option>_state%`: `on` or `off` whatever the language, for the conditions of the menus.
* `/hawn menu open <menu> [player]` and `/hawn menu list` (`hawn.admin.command.menu`).
* The join items per world: `Worlds:` per item, and `General-Option.Change-World.Enable` to give and remove them when the player changes world. An object of the player is never removed or replaced.
* `Item-Model` (1.21.4+), `Custom-Model-Data` and `Glow` for the items of the menus and the join items.
* Nexo: `Material: nexo:<id>` gives an item of Nexo as a join item or in a menu. See [Hooks](../integrations/hooks.md#nexo).
* `/hawn debug` also checks the menus: slots outside the menu, unknown materials, conditions written wrong, a `[menu]:` to a menu that doesn't exist, a `nexo:` item without Nexo.

### Fixes

* The compass of a new installation ran `/Serverlist`, a command that doesn't exist.
* The console copy of the join and quit messages didn't replace the placeholders of the player: `(player #%player_join_number%)` stayed as it was.
* The quit message per group replaced `%player_displayname` without its last `%`.
* MySQL: a player or a world with an apostrophe in its name (possible on an offline server or behind a proxy) made the insert of its row fail. The values are escaped now.
* The emergency mode only sends to a webhook of Discord (`https://discord.com/api/webhooks/...`, without following a redirection): the file of the option can be changed in game (`/ap`), and another address of the network could be reached.

## 1.4.9 BETA

### New

* The player hider has three states: everyone, only the staff and the VIP, nobody. The staff and the VIP are the ranks of `PV.Option.Three-States.Staff-And-VIP-Ranks` (owner, admin, vip) and the players with `hawn.playervisibility.shown`; a rank given or removed shows at once. A third item, `PV.STAFF`, shows this state. On for the new installations; the files already there keep two states (`PV.Option.Three-States.Enable`). See [Custom join items](../features/custom-join-items.md#player-visibility-special-hideplayers).
* `/option pv all`, `staff` or `none` chooses the state; `/option pv` alone goes to the next one.
* MVdWPlaceholderAPI is no longer supported: it has not been updated since 2020, and the premium plugins of Maximvdw use PlaceholderAPI since 2021. Its section is removed from `general.yml`.

### Fixes

* `PlayerWorldChange.yml`, `GM`: the gamemode was changed in the worlds that were **not** listed (with the default file, a player going to the End became creative), and `All_World: true` did nothing. Only the listed worlds change it now. The new installations use adventure, like the join.
* `PlayerWorldChange.yml`, `Fly`: `All_World: true` did nothing. The gamemode is now changed before the fly, so a new gamemode no longer removes it.
* The player hider: with `/v` turned off completely (`DISABLE_THE_COMMAND_COMPLETELY`), a player who joined was seen by the players who hide everyone.
* The player hider: a player back from the vanish was shown to everyone, even to the players who hide everyone.
* The player hider item: during its delay, a click was not cancelled (a block could be placed with it). The item is recognized by Hawn itself now, not by its title: a title with placeholders works.
* `PV.Option.Inventory-Click.Interact-With-The-Object` was never read. `false` now keeps the click in the inventory from changing the state.
* `Fly.Enable.Player-Options-primary` and `GM.Player-Options-primary` were read but never created: removed.

## 1.4.8 BETA

### New

* Ranks above the heads: the prefix and the suffix of the rank above the head of the players, and the name in the `Name-Colour` of the rank (one of the 16 colours; without it, the last colour of the prefix, a hex colour giving the nearest one). `Ranks.Above-Head.Enable` and `Ranks.Name-Colour.Enable`, and `Above-Head` / `Name-Colour` per world. Like the order of the tab list, it is sent to the players in packets: nothing is created on the server, and the teams of the other plugins are not touched. See [Ranks](../features/ranks.md).
* `Ranks.Source: LUCKPERMS`: the rank is the group of the player in LuckPerms, with its prefix, its suffix and its weight (the highest first in the tab list). A change in LuckPerms shows at once, without a rejoin.
* `/hawn rank set <player> <rank>`, `remove <player>`, `info <player>` and `list`: the ranks given by hand, written in `Ranks.Players` and shown at once (`hawn.admin.command.rank`). With LuckPerms, `set` says to change the group in LuckPerms.
* `/hawn debug` (`hawn.admin.command.debug`): the mistakes of the configuration files (unknown sounds, materials, effects, damage types, actions written wrong), the options in `AUTO` left to another plugin (with its version), and the errors Hawn went on without since the start. `Plugin.Debug: true` in `general.yml` writes these errors in the console. A wrong sound or material is now warned once, not at each use.
* The welcome setup: Previous step and Next step buttons (doors, never arrows: the arrows of the world manager keep changing its pages). At the step of the spawn, the admin goes to the default world chosen at the step 2, since the spawn is created where the admin stands.
* Cleaner examples on a new installation: the auto broadcast, the server list MOTD, the tab list, the scoreboard, the custom commands and the join commands show a coherent lobby (Your Server, discord.gg/yourserver...). The files already there don't change.

### Fixes

* The menus of Hawn were recognized by their title: a chest or the menu of another plugin with the same title ran the actions of Hawn. Each menu is recognized by its type now.
* Paper: a message changed by Hawn (an emoji, a word of the anti-swear, a highlighted mention) lost the clicks and the hover texts added by another plugin. Hawn now only replaces its words inside the message.
* `/hawn nightvision` could only turn the night vision on. It now turns it off when it is on.
* `/hawn help` didn't list `/hawn debug` and `/hawn rank`.
* The world manager: the title "Import started" (or "World in creation") stayed on screen when the message of the end had no title (the French one). It goes away as soon as the world is loaded or created, and the French messages have their title of the end too (new installations).
* A wrong damage type in `AntiDamage-Custom.Entity.Options.Damage-Type-List` was ignored without a word. It is said in the console now.
* Some errors were hidden without a trace (scoreboard animations, signs, the player list menu): they are counted in `/hawn debug`.

## 1.4.7 BETA

### New

* Ranks: `Ranks.yml` gives each player a rank, shown in the tab list before and after the name, and the tab list is sorted by rank (the lowest `Priority` first). A rank comes from the permission `hawn.rank.<rank>` (not given to the operators), from `Players` (given by hand), or else from the default rank. `%rank%`, `%rank_prefix%` and `%rank_suffix%` work in every text of Hawn (chat format, scoreboards...), and `%hawn_rank_prefix%` in the other plugins. On by default with three examples (owner, admin, vip); the default rank is off. With `Enable: AUTO`, Hawn leaves the tab list to TAB or NametagEdit when one of them is installed. Each world can turn the prefix or the order off. The ranks above the heads come in 1.4.8. See [Ranks](../features/ranks.md).
* The world manager loads and unloads worlds: a left click on a world that is not loaded (red pane) loads it like `/hw import`, and the menu of a world has an Unload button. With the button and with `/hw unload`, the players in the world go to the default world first (before, `/hw unload` was refused while players were in it).
* The thresholds of the TPS warning: `Plugin.Tps.Warning-At` and `Plugin.Tps.Critical-At` in `general.yml` (15 and 5, as before). On new installations the messages show the threshold.
* A Discord for help and news: https://discord.gg/yeUg5mbJuz. It is in `/hawn about`, at startup, and in the update notice of the admins (new installations).
* At startup and at `/hawn reload`, a warning when the drop protection (`Items.Drop.Disable` in `Events/PlayerEvents.yml`) and `Block-Drop` of the join items work against each other: for example `Block-Drop: NONE` while the protection still blocks every drop.

### Fixes

* Under 5 TPS, the TPS warning saved every world and every player while the server was already lagging. This emergency save is off by default now (`Plugin.Tps.Emergency-Save.Enable`). When it is on, the save is spread over the ticks (one world, then a few players, at each tick), and you choose what it saves (`Worlds`, `Players`).
* The double jump sent the abilities of every player on the ground to their client at each move, up to 20 times a second per player. Now only when they change.
* The chat per group of worlds looked for the group of every player who receives a message, at each message. The groups are now read once, and again at `/hawn reload`.
* The default world chosen in the welcome setup or with `/hw default` didn't show in a world list already open: "Default world" stayed on the old world until the list was opened again.
* During the welcome setup of an admin, any player who clicked the slot 48 of the world list moved the setup to the next step and got the spawn menu. This also worked on the next pages of the list.
* A file where a whole list was missing (all the join items, all the ranks...) only got the first option of that list back. Without join items in `CustomJoinItem/General.yml`, Hawn then failed to start. The whole list is added back now, and Hawn starts without join items.
* Paper 26.x: a world created with Hawn and then unloaded disappeared from the world list, because its folder is in the folder of the main world. It is listed now, and can be loaded or deleted from the menu.

## 1.4.6 BETA

### New

* German: Hawn now comes with `Messages/de_DE` (about 600 messages), next to English and French. Choose it in the welcome setup or with `Plugin.Language-Type: de_DE` in `general.yml`. The setup now shows the German flag for it.
* The placeholders of Hawn in the other plugins: with PlaceholderAPI, `%hawn_<placeholder>%` (`%hawn_tps%`, `%hawn_online_world_nether%`, `%hawn_player_join_number%`...) works in TAB, DeluxeMenus, holograms... Nothing to download. `%player_ip%` is kept inside Hawn by default. See [In other plugins](../reference/placeholders.md#in-other-plugins).
* At startup and at `/hawn reload`, a warning lists the protections limited to WorldGuard regions while WorldGuard is not installed (or its hook is off): they apply in the whole worlds, as they always did.
* `Block-Drop` in `CustomJoinItem/General.yml`: in the worlds of the join items, `ALL` (as before) blocks the drop of every item, `JOIN-ITEMS` only of the join items, `NONE` of nothing. See [Custom join items](../features/custom-join-items.md#general-options).
* The auto broadcast: in `world_list`, `*` stands for any text (`world*`).

### Fixes

* A scoreboard kept with `/scoreboard keep` whose file was deleted or renamed gave an error at every refresh of the player. The player now gets the scoreboard of the world.
* `/hawn setup` opened the setup for every admin online: the world manager opened at each step of the others, their join items, spawn and scoreboard were skipped when they joined, and a `/setspawn` of another admin ended the setup. Only the admin who opens it is in it now (at the first start of Hawn, every admin still gets it).
* The auto broadcast in order: after the last message, one turn passed without a message.
* The auto broadcast: `world_list` compared a part of the name: `world` also sent the message in `world_nether`. The whole name counts now (write `world*` for the old behaviour). The example message "You are in the nether" has `world_nether` in its list (new installations).
* Every snowball thrown by a player with `hawn.use.customjoinitem` made the hearts, lava and meow of the fun gun. Only the snowballs of the fun gun do now.
* The titles of the fun gun, the lobby bow and the player hider were read once at startup: after a change and `/hawn reload`, the items stopped working until a restart.
* A sign of the sign system that disappeared without being broken by a player (explosion, WorldEdit, piston) stayed registered: another sign put at the same place ran its actions.
* `%hawn_player_join_date%` and `%hawn_player_first_join_date%` gave an error for a player without dates. A scroller line `{SC_...}` of a scoreboard could give an error before its first turn.
* A join item with a wrong leather colour (`Color: 255,0`) or a slot above 40 stopped the join of the player (the items after it were not given). They now give a warning in the console, once.
* `/checka <player>` showed the options (fly, speed, double jump, vanish...) of the admin who typed it, not of the player checked.
* `/hw import` of a copy of a loaded world (same `uid.dat`): Spigot refused it as a "duplicate" and kept its folder locked until a restart, so the next import failed with `AccessDeniedException`. Hawn now removes the `uid.dat` of the copy before loading it (at the import and at startup), and says it in the console.
* Spigot 26.x: the spawn of a world imported from an older version stayed in the main world. `/hw tp` and the world manager said "teleported in the world" but sent the player to the main world, at the same coordinates. Hawn now puts the spawn back in the world itself (at startup, after an import and before a teleport), and says it in the console.

## 1.4.5 BETA

### New

* Anti-advertising in the chat: the IP addresses and the domain names of other servers are blocked, also hidden as `server . net` or `server(dot)com`, with a whitelist for your own addresses. Off by default: `Anti-Advertising.Enable` in `Events/Chat.yml`. See [Anti-advertising](../features/chat.md#anti-advertising).
* A command of Hawn that fails no longer shows "An internal error occurred while attempting to perform this command". When the arguments caused it, the player gets `Error.Command-Wrong-Arguments` with the usage of the command; otherwise `Error.Command-Failed`. Both are in `Messages.yml`, and the console gets the whole error with the command typed (to report on GitHub). Every command of Hawn was tried with wrong arguments (1481 combinations): none fails.

### Fixes

* A wrong number or a missing argument made commands fail ("An internal error occurred"): `/burn <player> abc`, `/exp <player> add` without an amount, `/delaychat abc`, `/list abc`, the page numbers of `/ap`, `/ap edit file` without a file, `/hw tp` without a world. They now say what is wrong. `/hw tp` to a world that doesn't exist says it too.
* Old actions written wrongly stopped the whole list of messages: `[send-title]: Title//n` without a subtitle, `[send-title[...` or `[send-actionbar[...` without `]]:` or with a wrong number, `[effect[abc]]`. They now use a default value.
* A message blocked by the anti-spam started the chat delay: the next message of the player was refused.
* With the emergency mode and the maintenance both on, a player who could not join got the message of the maintenance instead of the one of the emergency mode.
* `/warp` and `/v` showed `Â` in front of their usage.
* `/hawn parse <player> <text>` ran the actions of the text (`[gamemode-creative]` changed the game mode). The text is now only shown, and can have spaces.
* `/hawn spawnmanager remove <spawn>` from the console said that the spawn "remove" was deleted.

## 1.4.4 BETA

### New

* Placeholders of the player: `%player_gamemode%`, `%player_vanished%`, `%player_flying%`, `%player_option_<option>%` (the choices of `/option`), `%player_connections%`. See [Placeholders](../reference/placeholders.md#player).
* Placeholders of the server: `%server_uptime%`, `%chat_muted%`, `%maintenance%`. The yes/no values are `Placeholders.Yes` and `Placeholders.No` of `General.yml`.
* `%player_join_number%` and `%unique_players%`: the order of arrival of the players ("you are the player #1234"). The players who already came are numbered in their order of arrival at the first start. The default first join broadcast shows it (new installations). See [Order of arrival](../reference/placeholders.md#order-of-arrival).
* With several servers on the same MySQL database: the numbers are the ones of the network, and the first join happens once for the whole network (`Plugin.Use.MYSQL.First-Join-On-The-Network`). See [Several servers on one database](../features/database.md#several-servers-on-one-database).
* World manager: the size of the worlds is computed in the background and kept one minute. Before, the menu read every file of every world on the main thread at each opening (and at each step of the player during the setup).

### Fixes

* World manager menu: a right click on something else than a loaded world (a pane, an arrow, a world not loaded) gave an error, and a shift + right click opened the delete page for a pane.
* World manager menu: the hours were wrong: 00:00 set 22:00, and 18:00 set 17:00.
* World manager menu: with more than 36 worlds, the 36th world was on both pages; with more than 72, the worlds went over the bar of the menu and the last ones could not be reached. The worlds are now shown 36 per page, on as many pages as needed.
* `/hw import <world>` without an environment: the world was not loaded again at the next start.
* `/hw create` with an unknown type: an error, then "world created", and an entry for a world that doesn't exist in `World-List.yml`.
* `/hw unload` unloaded the main world and the default world, and said "unloaded" when the server refused (players in the world).
* World names: `/`, `..` and the dots were accepted (`/hw create ../name` created the world outside the folder of the worlds). Now letters, numbers, `_` and `-`, in the commands and in the menu.
* Creating a world from the menu: the generator typed in the chat could not be cancelled (the next message of the player was taken as a generator). A left click now cancels it, like for the name.
* MySQL with several servers: a table created by one server (the first time a player used an option) was not seen by the others until their restart. They tried to create it again and to add rows that already existed: the options changed on one server could be ignored on the other.

## 1.4.3 BETA

### New

* Placeholders for the number of players: `%online%`, `%max_players%`, `%online_<world>%`, `%player_world_online%` and `%staff_online%` (players with `hawn.staff`). The vanished players are not counted. The default scoreboard and tab list show `%online%/%max_players%` (new installations). See [Placeholders](../reference/placeholders.md#server).
* `Anti-WDL.Enable` in `ServerList.yml`: the anti world downloader can be turned off. See [Anti world downloader](../features/server-list.md#anti-world-downloader).

### Fixes

* `hawn.staff.seevanished` only received the vanish messages: the staff didn't see the vanished players, as the wiki said. Now they do, after a `/vanish`, when they join, with the player hider item and `/option`.
* Every join: the staff received "<player> is now vanished" for the player who joined, once per vanished player and once per player hiding the others, and the player who joined could get the "you are vanished" action bar.
* `General.On-Quit.Quit-Message.Just-Simply-Disable-All-Quit-Messages` did nothing.
* `Cancel-Tp-On.On-Damages` (`/spawn` and `/warp`) was never read: a damage cancelled the teleport according to `Any-movements`.
* `/cc other <player>`: `ClearChat.Other.Message-Clear` was never read, the message for the sender was sent to the player (with their own name), and the reason started with the name of the player.
* Join and quit messages per world with `Only-Broadcast-Messages-In-The-World: true`: they were sent to everyone, several times. Now they are sent once, only to the players of the world.
* `Items.Clear-Drops-On-Death.Bypass` was ignored with `All_World: true`.
* `Chat-Emoji-Player.Emojis-list.Option.Gui.Enable: false` didn't stop `/emoji` from opening its menu.
* Messages never shown: `/setspawn` on a name already taken, `/delspawn` without a name, `/sun` from the console, `/skull <player>` for the player whose skull was taken (new `Skull.Target`, off by default), the "command disabled" message of `/p`.
* Join items with `Material: PLAYER_HEAD` and `Skull-Name` (the example of the wiki) gave a Steve head.
* With `Use_Permission_Per_Item: true`, every click in an inventory sent a debug message (`hawn.use.cji.item.null`).

## 1.4.2 BETA

### New

* Update check: when a new version is out, the players with `hawn.admin` are told when they join, with a link to the Spigot page. Hawn also looks again every 6 hours, not only at startup. `Plugin.Update.Notify-Admins` in `general.yml` turns the message off. See [Update check](../features/admin-tools.md#update-check).
* Startup and `/hawn reload` warn about the spawns whose world doesn't exist anymore.
* LuckPerms is declared as an optional dependency, and shown by `/hawn hooks` and at startup. See [LuckPerms](../integrations/hooks.md#luckperms).

### Fixes

* `/spawn tp <player>` teleported the one who typed the command instead of the player, with the default spawn (and with a spawn group, the spawn was chosen for the wrong player). Now the player is teleported, with or without the delay.
* After `/spawn tp <player>` or `/warp <warp> <player>` with a delay, the player who was teleported got "Tp cancelled" at the first step. The same after a teleport that failed (spawn missing, no permission).
* `/spawn tp <player>` announced the delay of `/spawn` (`Delay.Self`) instead of its own (`Delay.Other`), and the message to the sender showed its own name instead of the player teleported.
* Void TP to a spawn whose world was deleted or unloaded: at every step under the limit, the void TP message, sound and commands were run and the console was warned, without any teleport. Now the player is told once every 6 seconds, the console once.
* MySQL enabled but unreachable: a join could try to reconnect on the main thread and freeze the server. A lost connection is now tried again at most once a minute from the main thread, with a 5 seconds connection timeout.
* `/spawn` with a delay and a custom spawn that doesn't exist said "no permission" instead of "the spawn doesn't exist".

## 1.4.1 BETA

### Fixes

* `/gmute <minutes>` stopped the server at the end of the minutes, instead of opening the chat again. The chat is now opened again, even if the one who muted it has left, and `/gmute abc` asks for a number instead of an error.
* Vanish (`/v`): a vanished player was shown again to a player who joined (by the player hider item, on by default), who used the player hider item, `/option` or who changed world, and to every player who joined with `Keep.Vanish-On-Join.Enable: true`. The vanished players stay hidden now.
* Admin panel (`/ap`): its buttons (stop, reload, save the server...) only work in the menu opened by Hawn, and only for the players who can still open it (`hawn.adminpanel` and `List-Of-People-Can-Use-The-Panel`); otherwise the menu closes. Before, a menu of another plugin with the same title was enough.
* `/hawn editplayer <player>` and the player list of the admin panel opened the menu for the chosen player instead of the one who asked for it.

## 1.4 BETA

### New

* Chat format (`Chat-Format` in `Events/Chat.yml`): prefix, name and message, with the placeholders (`%luckperms_prefix%`...). `Enable: AUTO` by default: used when no known chat plugin is installed (EssentialsChat, ChatControl, LPC...), and a chat plugin that changes the format after Hawn wins (the console says it once); `true` forces it, `false` turns it off. See [Chat format](../features/chat.md#chat-format).
* Anti-spam (`Anti-Spam`): the same message can't be sent again within 30 seconds, and a message with too many capital letters is put in lower case (or blocked). Bypass: `hawn.bypass.antispam`. See [Anti-spam](../features/chat.md#anti-spam).
* Chat per group of worlds (`Per-World-Chat`, off by default): the players only see the messages of their group of worlds, and each group can change any chat option for itself (format, mentions, emojis, anti-swear, colours, anti-spam), plus its own mute and delay. See [Chat per group of worlds](../features/chat.md#chat-per-group-of-worlds).
* A comment above each option of the configuration files, on 1.18.1+ servers: it says what the option does. They are added to your files at the first start of 1.4, your values and your own comments are kept. Nothing changes on 1.16 and 1.17. See [Files and folders](../getting-started/files.md).
* New actions: `[delay[ticks]]:` and `[chance[percent]]:` in front of any line, `[broadcast]: <message>`, `[sound]: <sound> [volume] [pitch]` and `[title[in,stay,out]]: <title> //n <subtitle>`. See [Actions](../basics/actions.md).
* The volume and the pitch of every sound option accept decimals (`1.5`); they were read as whole numbers.
* New protections in `Events/ProtectionWorld.yml`, with the same options as the others (worlds, WorldGuard regions, bypass): `Armor-Stand` (take or put an item on an armor stand, hit it), `Hanging-Place` (place an item frame or a painting), `Explosion-Blocks` (the blocks broken by an explosion), `Liquid-Flow` (water and lava that flow, off by default) and `Anti-Trample` (farmland trampled by players and mobs). See [Protections](../features/protections.md#more-protections).
* World manager: the default world. Shift + click the nether star in the menu of a world: it replaces the old default world in the world lists of every file (join messages, protections, scoreboards, tab lists, void TP...), the options set for the old world only are moved to it, and the files are read again. The default world is saved in `general.yml` (`Plugin.Default-World`), shown at startup, and can't be deleted. `/hw default [world]` does the same, also from the console. Permission `hawn.command.world.setdefault`. See [The default world](../features/world-manager.md#the-default-world).
* Welcome setup: closing a menu with Escape says that the setup isn't finished, with a sound.
* World manager: the creation of a world fits in one page (the generator is chosen on it), every click gives an answer (sound, message), and the menu of each world shows its information (players, type, generator, chunks, entities, spawn, time, PvP, seed). A world that can't be created says so, instead of "created". See [World manager](../features/world-manager.md).
* MiniMessage on Paper 1.19.1+: the messages, titles and action bars can use gradients, hover texts, clicks... (`<gradient:red:blue>`, `<hover:show_text:'...'>`, `<click:run_command:/spawn>`), mixed with the `&` codes and hex colours. Nothing changes on Spigot. A text typed by a player is never read as tags. See [MiniMessage](../basics/message-format.md#minimessage-paper).
* Tab lists per world and per permission, like the scoreboards: every file of the `Tablist` folder is a tab list, with its worlds, a priority, `permission: true` to be seen only with `hawn.tablist.<file name>`, its own header, footer and animations; a missing header or footer is the one of `Tablist.yml`, which stays the default tab list for the players who match none of them. Two examples (`staff.yml`, `nether.yml`) are created once with `enable: false`, so nothing changes until you turn one on. See [Tab list](../features/tablist.md#per-world-and-per-permission).

### Performance

* The hooks (PlaceholderAPI, MVdWPlaceholderAPI, WorldGuard) are checked at startup and on `/hawn reload`, instead of reading `general.yml` for every message, item or scoreboard line.

### Changes

* Startup: the console says on what Hawn runs (Paper or Bukkit events, MiniMessage), the hooks used, the storage and the language, what is loaded (scoreboards, tab lists, spawns, warps, join items, custom commands, emojis), what happened to the files, the time it took, and what is on (maintenance, emergency mode, chat per world, chat format left to a chat plugin). It also warns about the options that contradict each other: a spawn on join, a spawn group or a void TP without spawn, a void TP spawn below the void TP height, always day and always night in the same world, a world in two chat groups, an anti-swear that does nothing, tab list files while the tab list is off, scoreboards on without any file, a hook kept on without its plugin...
* Void TP: every player falling in the void is teleported to the spawn; `hawn.command.spawn.<spawn>` is not needed anymore. `VoidTP.Options.Spawn-Permission.Enable: true` (`Events/VoidTP.yml`) brings the old behaviour back. See [Void TP](../features/void-tp.md).
* On Paper 1.19.1+, the chat goes through the Paper chat event (`AsyncChatEvent`), and on Paper 1.21.7+ the join checks (maintenance, emergency mode, full server) through the new connection event: Paper no longer warns about Hawn listening to the `PlayerLoginEvent`. Spigot keeps the Bukkit events.
* On Paper 1.21.7+, `hawn.maintenance.bypass` and `hawn.join.full` are read from LuckPerms at join, since the player doesn't exist yet; with another permission plugin, only the operators have them (the whitelists still work). The kick messages of the maintenance and of the emergency mode only replace `%player%` and the server placeholders.
* The BattleLevels hook is removed (the plugin is abandoned): the `%h_battlelevels_...%` placeholders are not replaced anymore, and its options are removed from `general.yml` at the first start.

### Fixes

* The void generator uses the generator API of 1.17.1+ on these versions.
* French messages (`Messages/fr_FR/`): 184 texts corrected (spelling, agreement, "tu" and "vous" mixed, `/hawn maintenance` said "activé" when turning it off...). The messages you never changed are updated in your files at the first start; the ones you changed are kept.
* Mentions: `@Bot` doesn't mention `BotAdmin` anymore, only the whole name counts.
* On Paper, the chat message of another plugin (with its clicks or hover texts) is kept when Hawn has nothing to change in it.
* An item frame or a painting broken by an arrow, a mob or an explosion threw an error and was not protected.
* Spawns and warps: the angle of the camera (yaw and pitch) was rounded to a whole degree when teleporting.
* Mentions: the highlighted message is only sent again to the mentioned player. Before, Hawn cancelled the message and sent it itself to everybody, which skipped the format and the logging of the other chat plugins.
* When the server stops, Hawn only removes its own sidebar. Before, it gave a new empty scoreboard to every player, which removed the scoreboard and the teams of the other plugins.
* Welcome setup: the world chosen replaced every list of worlds by itself alone (the nether and the end were removed from them). It now takes the place of `world` and the other worlds are kept.
* `/hw create`, `/hw import` and the creation menu looked for the existing worlds in the server folder only: on Paper 26.x (or with `--world-container`), a world that already existed was "created" again. The creation menu didn't check at all.
* World names: the check against parentheses never worked (`te(st)` was accepted).
* `/hawn reload` shows the same warnings as the startup (options that contradict each other), instead of the old fly and double jump message.
* Paper 26.x: the worlds created with the world manager (kept in `world/dimensions/minecraft/`) were not loaded again after a restart.
* World manager: a world deleted from the menu was still listed when the menu opened again (its folder was not deleted yet). It is hidden at once, and the open menus are refreshed when the folder is gone.

## 1.3 BETA

### Security

* Text typed by a player (`/warning`, `/broadcast`, a `/cc` reason, a warp or world name, a chat message warned to the staff...) can't run [actions](../basics/actions.md) anymore. With the default `Warning` message, `/warning [command-console]: op <player>` ran the command in the console.
* A muted player (mute chat, or a mute of another plugin such as LiteBans) could talk by writing `@` in their message. The mentions also ignored the chat channels.
* The command blocker compares the command only: `/pl `, `/PL x` or `/bukkit:pl` don't get through anymore, and the blocked commands are hidden from the tab completion. The staff warning was sent to the player who typed the command instead of the staff. A blocked command starting with `/help` (like `/helpop`) also got through the `/help` interception.
* Emergency mode (`/hawn urgent`): it now takes the operator status away from everyone and locks the commands and the chat of the players until the console turns it off (the operators are then given back). Before, a hacked operator listed in the whitelist kept all their rights.

### Performance

* The scoreboard files are read once (and again at `/hawn reload`) instead of several times per player at every refresh.
* The player files are kept in memory while the player is online and written outside the main thread (when they leave, every 5 minutes and at the server stop), instead of being read and rewritten at each change.
* MySQL no longer blocks the server: the data of a player is loaded before they join, read from memory while they play, and written in the background. The join and the quit don't wait for the database anymore.
* MySQL: the connection is kept alive and reopened when lost (before, nothing was saved anymore after the `wait_timeout` of MySQL, 8 h by default). Queries use prepared statements and close their results.
* MySQL: every table gets a primary key on `player_UUID` (one row per player). At the first start of 1.3, the duplicates of the old tables are removed and each old table is kept as `<table>_before_1_3`: you can delete these copies once everything works.

### New

* The missing options are added to your files at startup and on `/hawn reload` (the new options of an update, or an option deleted by mistake), with their default value; the console lists them. Your values are never changed, the lists you fill yourself (custom commands, auto broadcast messages, join items, emojis...) are never refilled, and a file with a YAML error is left alone. Each file starts with a link to its page of the wiki. See [Files and folders](../getting-started/files.md).
* `Event.OnJoin.Spawn-Permission` (`Events/OnJoin.yml`): choose if `hawn.command.spawn.<spawn>` is needed to be teleported to the spawn on join, and if the players without it get a message. See [Spawns](../features/spawns.md#teleport-on-join).
* `Plugin.Commands.Hide-Without-Permission` (`general.yml`, on by default): the commands a player can't use are hidden from their list of commands and their tab completion. See [Commands management](../basics/commands-management.md#hide-the-commands-a-player-cant-use).
* `Plugin.Players.Save-IP` (`general.yml`): choose if the IP of the players is saved. See [Player data and MySQL](../features/database.md#ip-of-the-players).
* `/hawn setup` opens the welcome setup again (it was listed in the help but did not exist).
* `hawn.maintenance.bypass` lets a player join during the maintenance without being in its whitelist (operators by default).
* Spawn groups (`Spawn.Spawn-Group` in `Events/OnJoin.yml`): the players are spread between several spawns, to the least used one, in turn or at random. See [Spawns](../features/spawns.md#spreading-the-players-between-several-spawns).
* Emergency mode: who started it and when is written in `plugins/Hawn/urgent-mode.log`, and can be sent to a Discord webhook (`Discord-Webhook`).
* `/hawn reload` applies the changes of `AutoBroadcast.yml` (before, a restart was needed to turn it off or change it).

### Changes

* The teleport to the spawn on join doesn't need `hawn.command.spawn.<spawn>` anymore: every player is teleported (before, the players without it stayed where they were and got a "no permission" message at each join). `Spawn-Permission: true` brings the old behaviour back. `/spawn` and the void TP still need the permission.
* The IP of the players is not saved anymore by default (GDPR), and the one saved by an older version is erased at the next join of each player. `Save-IP: true` brings the old behaviour back. `/ip`, `/checkaccount` and `%player_ip%` are not affected.
* The commands that need a permission are hidden from the players without it (`Hide-Without-Permission`). A player who types one anyway gets the "Unknown or incomplete command" of the server instead of the Hawn "no permission" message; `Hide-Without-Permission: false` brings the old behaviour back.
* Tab completion: `/spawn`, `/warp` and `/scoreboard set` only suggest what the player can use, and `/hawn`, `/hw` suggest nothing to the players without their permission.
* `/hawn hooks` now uses its own permission, `hawn.admin.command.hooks` (it was `hawn.editplayer`).
* `/hw delete <world>` asks to be typed again with `confirm`. The main world, its nether and its end can't be deleted anymore, and the folder is only deleted when the world could be unloaded (outside the main thread).
* The TPS warnings are sent at most once per minute (they were sent every 3 seconds), and so is the emergency save under 5 TPS.
* `/spawnlist` shows the spawns the player can go to, with the same permission as `/spawn`: `hawn.command.spawn.<spawn>` (it was `hawn.spawn.<spawn>`).
* `Keep.JumpBoost-OnJoin` (`Player-Option-General.yml`) now works and is `true` by default. With `false`, the jump boost of `/option jumpboost` is removed when the player joins.
* The doors, fence gates and trapdoors of the crimson, warped, mangrove, cherry, bamboo and pale oak woods, and the copper doors and trapdoors, are protected by `PlayerInteract-Items-Blocks`.
* The sign system works with every sign (all the woods and the hanging signs).
* The join items (and the player visibility item, the FunGun and the lobby bow) are recognised by a hidden tag instead of their name: a copy renamed on an anvil does nothing. An armour piece of the join items only runs its commands when it is the one Hawn gave.
* The whitelists of the maintenance and of the emergency mode ignore the case of the names, and accept UUIDs. So does `Can-Use-Urgent-Mode`.
* Emergency mode: the backup is made outside the main thread (the server froze until the end), holds the worlds and the `plugins` folder without the jars and the previous backups (each backup contained the previous ones), and only the `Keep` newest are kept. Disabling the other plugins is off in new configurations (it could make them lose data); a configuration made before 1.3 keeps its value. When the mode is turned off, only the plugins it disabled are enabled again.
* Auto broadcast: the titles and the action bar are off in new configurations.
* After the update, the join items given by Hawn 1.2 do nothing until they are given again, at the next join.
* WorldGuard: the region names of the configs ignore the case (WorldGuard saves them in lower case, so `Spawn` never matched).

### Fixes

* Respawn after a death (`Death.Respawn.Player.Teleport-Spawn`): without `Custom-Spawn`, the default spawn was read in `spawn.yml` instead of `Events/OnJoin.yml`, so the player got "the spawn doesn't exist" instead of being teleported.
* Tab completion: the suggestions are filtered on what is typed (`/gm cr` → `creative`). `/delspawn`, `/delwarp`, `/editwarp`, `/warp`, `/spawn`, `/hawn spawnmanager remove` and `/help <category>` threw an error when there was no spawn, no warp or no such category. `/speed` suggested the warps, and the commands that take a text (`/broadcast`, `/warning`...) suggested the player names.
* Auto broadcast: the world filter was inverted (`All_World: true` sent nothing, `false` sent everywhere).
* Fireworks launched one rocket less than `Amount` (`Amount: 1` launched none).
* The critical TPS warning (5 TPS or less) never triggered, and the emergency save ran outside the main thread.
* Join: the world filter (`All_World`) of the chat clear and of the join sound was read in the wrong file and ignored.
* The admin panel alert of the emergency mode (`hawn.urgent.spy.adminpanel`) never showed up.
* The pitch of the mention sound was always 0.
* The `Data-value` of the `/emoji` menu items was read in the wrong file.
* `Scoreboard.Enable` (`Scoreboard-General.yml`) and `Keep.PlayerVisibility-OnJoin` (`Player-Option-General.yml`) were never read.
* `JumpPads.Use_Permission` was missing from the generated `Cosmetics-Fun/JumpPads.yml`.
* Double jump: a player with `hawn.fun.doublejump.double` could fly in the worlds where the double jump is off. The flight given for the double jump is now taken back there (a flight given by `/fly` or another plugin is kept).
* Chat: the actions of the mute, chat delay, anti-swear and mention messages ran outside the main thread.
* Scoreboards: after a `/hawn reload` that made a title or an animated line shorter, the scoreboard threw errors until the animation started again.
* MySQL: the first join date of a player who already had a YAML file was never saved (the query had one value too many).
* MySQL: when the connection failed at startup, a NullPointerException was printed in the console.
* World manager: the error message of the delete menu was never shown (wrong key).
* World manager: choosing the void generator in the creation menu only changed its icon, and the choice was kept by the "back" item without saying so. A click now goes back to the creation page with the void generator chosen.
* Void TP: when its spawn did not exist, "the spawn doesn't exist" was sent at each movement, even far above the void. The error is now shown only under the limit, once every 6 seconds.
* Void TP: with `VoidTP: false` for a world, the messages, sounds and commands of the void TP were still run at each movement under the limit.
* The delay of `/spawn` and `/warp` was cancelled when the player only turned their head.
* The lists kept per player (vanish, cooldowns, build mode, no-clip, double jump, teleports waiting for their delay...) were never emptied when the player left. A `/spawn` or `/warp` waiting for its delay is now cancelled.
* MySQL: the first read of the walk and fly speeds inserted an empty value in a number column (an error on servers in strict mode).
* `/hawn reload`: when PlaceholderAPI or MVdWPlaceholderAPI was removed, Hawn kept calling it (the option was written under a wrong key).
* Protections: a click in the air made errors in the console (the interactions protection, and the armor stand protection with WorldGuard).
* Without MySQL, `Keep.Gamemode-On-Join` always gave back the survival mode (the saved gamemode was read under a wrong key).
* `/helpop`, `/helpme` and the other commands starting with `/help` were taken by the `/help` interception, and every `/` of the arguments was removed.
* Join: a `Restore.Health.Value` above the max health of the player made an error (it is now capped).
* `/hawn spawnmanager` and `/hawn editplayer` without argument made an error.
* World manager: a click on an empty slot or in the inventory of the player does nothing anymore (a click refused for lack of permission let the item be taken).
* World manager: the world folders were looked for in the server folder, not in the folder of the worlds (`--world-container`).
* Maintenance and emergency mode: the players kicked by the command saw the lines of `Kick-Message` as `[line 1, line 2]`.
* `%bungee_<server>%`: only the first server of a line was replaced.
* `%timedelaypvcji%` and `%timedelayfunguncji%` printed an error in the console when the player had no cooldown.
* `/broadcast` and `/warning` were shown twice in the console.
* Join items without `Title` (like the player head of the default config) did nothing when clicked.
* Emergency mode: with `Use-It-Only-On-The-Console`, the error was sent to every player instead of the one who typed the command.
* Lobby bow: any arrow shot by a player teleported them, not only the arrows of the lobby bow; the item put aside for the arrow was lost when the player left while aiming.
* Paper 26.x keeps the nether, the end and the created worlds inside `world/dimensions/`: the world manager menu did not show them, and the emergency mode backup missed `level.dat` and the player data. The menu now lists every loaded world, the backup takes the whole world folder, and deleting a world only removes its own folder, never the main world.
* A few French messages had broken accents (`Ãªtre`).
* `TP.Last-Position-On-Join`: when the last world of the player was deleted or renamed, the join made an error (the player now goes to the spawn). The yaw and pitch lost their decimals.

## 1.2

### Compatibility

* Minecraft **1.16.5 up to 1.21.x and 26.x**, on Spigot and Paper, with a single jar.
* No more NMS/reflection hacks: titles, action bars, tab list, ping and scoreboard use the API (scoreboard through the up-to-date [FastBoard](https://github.com/MrMicky-FR/FastBoard)).
* Up-to-date [XSeries](https://github.com/CryptoMorin/XSeries) for materials, sounds, potions and particles.
* Official bStats library, **WorldGuard 7+ only**.
* Commons Lang/IO are not required anymore (recent servers do not ship them).

### New

* Hex colours `&#RRGGBB` (and the existing `#<RRGGBB>`) in every message, and in the chat with the `hawn.use.chatcolor.chat.hex` permission.
* Every Hawn menu is locked: items can't be taken, put or dragged anymore.
* The update check runs asynchronously and only reports a *newer* version.

### Welcome setup

* Opens for a player made operator while online (not only when joining).
* Does not reopen once finished, nor on a player who just left.
* `/setspawn <name>` really sets the default spawn at the last step, and only for admins during the setup.
* The "Continue" button of the last step ends the setup.

### Fixes

* The version detection considered every server above 1.16 as a 1.8 server.
* Items could be taken from the `/emoji` menu.
* Player heads of online players reuse their profile instead of asking Mojang for the skin each time a menu is opened (it caused "Couldn't look up profile properties" timeouts).
* Every player shared the same boss bar.
* World folders were built with Windows paths (`\`), the world manager failed on Linux.
* Emojis/anti-swear words containing regex characters (like `:)`) made the chat crash, and the anti-swear replacement is now case-insensitive like the detection.
* Placeholders whose value contains `$` or `\` (prefix, display name...) made messages crash.
* `%checkupdatehawn%` made a web request on the main thread each time it was displayed.
* The mount protection used the drop bypass option on "All_World".
* Per-player boss bars and titles are cleaned when a player leaves.

## 1.1.6 BETA

* New welcome setup for the admins: language, default world and spawn.
* New void world generator, available when creating a world.
* World Manager (`/hw` and its menu) reworked: creation and import with a world type and a generator.
* Tab completion for `/hawn` and the player names of the commands.
* Admin messages reworked (English and French).
