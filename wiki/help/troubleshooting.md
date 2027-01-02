---
description: The most common problems and how to fix them.
---

# Troubleshooting

## Spawn

### "You have to change the spawn on Spawn.DefaultSpawn on Events/OnJoin.yml"

No default spawn has been chosen yet. Stand where you want it and type `/setspawn` (or `/setspawn <name> d:true`). See [Spawns](../features/spawns.md).

### "You don't have the permission hawn.command.spawn.<name>"

Every spawn has its own permission, even when `Use-Permission` is `false`. Give `hawn.command.spawn.<name>` to your players (for example `hawn.command.spawn.lobby`). This permission is also needed for the void TP, and for the teleport on join when `Event.OnJoin.Spawn-Permission.Enable` is `true`.

### "The spawn doesn't exist" with /spawn, /hub or /lobby

1. Check the names of your spawns with `/spawnlist` (or in `spawn.yml`).
2. `Events/OnJoin.yml` → `Spawn.DefaultSpawn` must be one of these names, **with the same upper and lower case**.
3. If `Commands/Spawn.yml` → `Commands.Spawn.CustomSpawn.Enable` is `true`, its `Spawn` must also exist.
4. `/hawn reload`.

### Players are not teleported to the spawn when they join

* `Events/OnJoin.yml` → `Event.OnJoin.Tp-To-Spawn` must be `true`.
* If `Event.OnJoin.Spawn-Permission.Enable` is `true`, players need `hawn.command.spawn.<spawn>`.
* If `Player-Option-General.yml` → `TP.Last-Position-On-Join` is enabled, players with `hawn.betweenservers.tplastposition` go back to their last position instead.
* Another plugin may teleport players after Hawn (Essentials `spawn-on-join`, Multiverse...). Disable the teleport in the other plugin.

### Players are teleported to the spawn while exploring caves

The [void TP](../features/void-tp.md) height is too high for 1.18+ worlds. Set `Events/VoidTP.yml` → `TP-y` to `-70`.

## Permissions

### Players can't do anything

Hawn gives no permission to normal players. Operators have everything, so test with a non-op account. See the [starter list](../reference/permissions.md#starter-list-for-a-lobby).

### /help says I have no permission

`Commands/Help.yml` → `Use-Permissions` is `true` by default. Give `hawn.command.help` and `hawn.command.help.<category>`, or set it to `false`.

## Features

### Players don't receive the join items

* They need `hawn.use.customjoinitem`.
* Their world must be in `CustomJoinItem/General.yml` → `General-Option.World`.
* With `Use_Permission_Per_Item: true`, each item needs `hawn.use.cji.item.<item key>`.
* Every inventory item needs a `Slot`. The console says which item is missing it.

### The scoreboard is not displayed

* The player needs `hawn.scoreboard.<file name>` (check the console at startup for the exact permission).
* The player's world must be in the `World` block of the scoreboard file.
* New files need a restart.
* Another plugin may be using the sidebar.
* The player may have hidden it with `/scoreboard`.

### As an admin, I can't build / open chests in my lobby

That's the lobby protection. Type `/hawn build` to toggle a build bypass for yourself. See [Admin tools](../features/admin-tools.md#build-mode).

### NPCs, pets or mobs don't spawn in the lobby

`Events/WorldEvent.yml` → `World.Disable.Spawning-Monster-Animals` blocks every creature spawn, including the entities of other plugins. Remove your world from its list. The [NPCs](../features/npcs.md) of Hawn are not concerned: they are packets, not entities.

### The holograms or the NPCs of Hawn don't show

* Install [PacketEvents](https://modrinth.com/plugin/packetevents) (2.14 or newer for 26.x, 2.15 for 26.4): the console warns when it is missing.
* Check `Enable: true`, the `Permission` (empty: everyone) and the `View-Distance` in the file, then `/hawn reload`.
* An NPC without its skin: Mojang didn't answer when it was created, type `/hawn npc skin <name> <player>` again.

### A toast shows in the action bar

The [toasts](../features/announcements.md#toast) need the same plugin, PacketEvents. Without it, their text goes in the action bar.

### A schedule doesn't run

* `Schedules.Enable` is `false` in a new `Schedules.yml`: set it to `true`, then `/hawn reload`.
* `/hawn schedule list` shows the next time of each one, with the time and the timezone Hawn reads. If that time is not yours, write your `Timezone`.
* `/hawn debug` shows a time, a day or a timezone that can't be read. `/hawn schedule run <name>` tries one now.

### The PvP sword isn't given, or nobody can be hit

* The sword needs a join item with `Special-Items: Special-PvPMode` in `CustomJoinItem/General.yml`, and the player needs `hawn.use.customjoinitem`.
* The two players must be in the PvP mode: each one holds their sword for 3 seconds, in survival or in adventure.
* Another plugin (WorldGuard...) may block the PvP there: allow it in that region, or set `Over-Other-Plugins: true` in `CustomJoinItem/Special-PvPMode.yml`.

### A cosmetic is chosen but doesn't show

* A hat or an outfit never takes the place of a real piece of armour: take it off.
* The cosmetics are off in the worlds of `Cosmetics.Disabled-Worlds`, in spectator and in the [PvP mode](../features/pvp-mode.md).
* A trail only shows when the player moves (`Trails.Only-When-Moving`).
* An arrival effect plays once per join, and not again within 30 seconds (`Arrivals.Cooldown-Seconds`).

### /msg says that the player is not here

`/msg` reaches the players of the same server only, and a vanished player is not found. To write to a player of another lobby, use the plugin of your proxy.

### /afk or /msg is not the one of Hawn

Another plugin has it too (EssentialsX...): it is [left to it](../basics/commands-management.md#commands-that-another-plugin-also-has). The startup report lists these commands. To keep the one of Hawn, add it to `Keep-Hawn-Commands` in `general.yml`.

### /warn or /kick doesn't do what it did before

Since 1.8.0, they belong to the [moderation](../features/moderation.md) of Hawn. See [From 1.7 to 1.8](../getting-started/updating.md).

### /helpop or the staff chat doesn't reach the other lobbies

* It goes through MySQL: every lobby needs `Plugin.Use.MYSQL.Enable: true` with the same database, see [Player data and MySQL](../features/database.md).
* `Network.Enable` must be `true` in `Commands/Staff-Tools.yml` on each server.
* The staff needs `hawn.helpop.receive` for `/helpop`, and `hawn.command.staffchat` for the staff chat, on each server.

### /sendall says that my server is not one of the proxy

Use its name in the configuration of the proxy (`config.yml` of BungeeCord, `velocity.toml` of Velocity): the message lists the ones the proxy gave. See [BungeeCord / Velocity](../integrations/bungeecord.md).

### A parkour doesn't start

* Walk onto the start block, don't teleport on it: the run starts with a step.
* No run in creative, in spectator or while flying (the message says so): land, or turn `/fly` off. The double jump is taken back by itself.
* `/hawn parkour info <name>`: a parkour needs an end (`setend`), and its `Permission` must be empty or given to the player.

### A command answers with the plugin I didn't expect

Since 1.6.1, a command of Hawn that another plugin also declares (`/spawn` of EssentialsSpawn, `/fly` of EssentialsX...) is left to that plugin. The startup report lists these commands (`Commands left to other plugins`), and `/hawn debug` explains each one.

* **You want the command of Hawn**: type `/hawn:<command>` (`/hawn:spawn`), or list the command in `Plugin.Commands.Conflicts.Keep-Hawn-Commands` of `general.yml` and restart. The command of the other plugin stays at `/<plugin>:<command>`.
* **You want the command of the other plugin** and Hawn still answers: that plugin registers its commands in its own code (CMI...), so Hawn can't see them. Set `DISABLE_THE_COMMAND_COMPLETELY: true` in the file of the command (`Commands/<command>.yml`) and restart.
* **A join item or a menu now runs the command of the other plugin**: write `[command-player]: hawn:spawn`, or use the action `[spawn]: <spawn>`.

See [Commands that another plugin also has](../basics/commands-management.md#commands-that-another-plugin-also-has).

### /tps shows the TPS of Spigot or Paper

`/tps` is a command of the server. The command of Hawn is `/lag` (since 1.6.2): the TPS of the last 1, 5 and 15 minutes and the memory used.

### Double jump and fly don't work well together

Both use the flight ability. Use the double jump **or** the fly on join for the same players. Some anti-cheat plugins also need an exception for the double jump.

### Emojis or special characters show as `?`

Save your files in **UTF-8** (the default of Notepad++, VS Code, Sublime Text...).

## Configuration

### My changes are not applied

`/hawn reload` doesn't reload everything. Restart the server after changing commands, aliases, scoreboard files or the always day/night. See [Applying your changes](../getting-started/files.md#applying-your-changes).

### "The material X is not recognized" / "The sound X is not recognized"

A material or sound name doesn't exist on your server version. The console says which file and which key. See [Values](../reference/values.md). Hawn uses a barrier (material) or a cave sound instead so that nothing breaks.

### No music

The [music](../features/music.md) follows "Jukebox/Note Blocks" in the options of the game, and the volume of `/music`. A song that is not in the menu: the console says why its file can't be read.

### The Bedrock players still get chests

Floodgate has to be on this server too, not only on the proxy. See [Floodgate](../integrations/hooks.md#floodgate).

### A file is ignored or reset / "InvalidConfigurationException"

The YAML syntax of the file is broken. Common mistakes:

* tabs instead of spaces;
* a missing space after `:` or `-`;
* an apostrophe inside a text between single quotes: write `''`;
* a text starting with `&`, `%`, `[`, `{` or `*` without quotes.

Check the file on [yamllint.com](https://www.yamllint.com/).

## Still stuck?

Ask on the [Discord](https://discord.gg/yeUg5mbJuz), or open an issue on [GitHub](https://github.com/DianoxDragon/Hawn/issues). Give:

* the Hawn version (`/hawn version`) and the server version;
* the full error of the console, if any (use a paste site like [mclo.gs](https://mclo.gs/));
* the configuration file concerned.
