---
description: Hawn is a free, open source hub and lobby plugin for Minecraft 1.16.5 to 26.4 (Spigot, Paper, Purpur, Folia), with menus, NPCs, parkour, scoreboards, cosmetics, chat and protections in one jar.
tagTitle: Hawn, free all-in-one hub and lobby plugin for Minecraft
---

# Hawn, the all-in-one hub and lobby plugin

![Hawn - Hub/Lobby Management](.gitbook/assets/meephawn.png)

**Hawn is a free and open source hub / lobby plugin for Minecraft servers** (Spigot, Paper, Purpur and Folia, from 1.16.5 to 26.4, with a single jar). It turns a fresh server into a ready-to-use lobby: spawns, join messages, items in the hotbar, menus, scoreboards, tab list, holograms, NPCs, parkours, portals, protections, jump pads, a world manager and much more. Almost everything is optional and can be configured per world.

{% hint style="info" %}
This wiki documents **Hawn 1.9.0 BETA**: the [editor in the game](features/editor.md), the [music](features/music.md), the [dialogs and the forms for Bedrock](features/windows.md) and the [developer API](developers/api.md) are new. If you update from an older version, read [Updating from an older version](getting-started/updating.md) first: a few behaviours change (since 1.6.1, a command that another plugin also has is left to it).
{% endhint %}

## Download

Hawn is available on [Spigot](https://www.spigotmc.org/resources/hawn-all-in-one-hub-lobby-plugin.66907/) and [Hangar](https://hangar.papermc.io/DianoxDragon/Hawn), and soon on Modrinth. It is free, without a premium version. The source code is on [GitHub](https://github.com/DianoxDragon/Hawn) (GPL v3).

You hesitate with DeluxeHub, Akropolis or Phoenix Lobby? See [Lobby plugins compared](getting-started/lobby-plugins-compared.md), with what Hawn doesn't have.

## Supported versions

| Server         | Versions                                   |
| -------------- | ------------------------------------------ |
| Spigot / Paper / Purpur / Folia | **1.16.5 → 1.21.x → 26.x** (a single jar) |
| Java           | 8+ (whatever your server version requires) |

Hawn does not use NMS code anymore, everything goes through the Bukkit/Spigot API, so the same jar works on every supported version. Which Hawn for which Minecraft, since Hawn 1.0.0: see [Minecraft versions](reference/versions.md).

Optional integrations: [PlaceholderAPI, LuckPerms, WorldGuard 7+, WorldEdit and Nexo](integrations/hooks.md), [PacketEvents](https://modrinth.com/plugin/packetevents) for the [holograms](features/holograms.md), the [NPCs](features/npcs.md) and the [toasts](features/announcements.md#toast), plus [BungeeCord/Velocity](integrations/bungeecord.md) for server switching.

## What Hawn can do

<table data-view="cards"><thead><tr><th></th><th></th><th data-hidden data-card-target data-type="content-ref"></th></tr></thead><tbody>
<tr><td><strong>Spawns and warps</strong></td><td>Unlimited named spawns, a default spawn, a first-join spawn, a VIP spawn, spawn groups to spread the players, warps, teleport delays.</td><td><a href="features/spawns.md">spawns.md</a></td></tr>
<tr><td><strong>Join and quit</strong></td><td>Messages per group or per world, MOTD, titles, action bar, boss bar, fireworks, sounds, potion effects, commands.</td><td><a href="features/join-and-quit.md">join-and-quit.md</a></td></tr>
<tr><td><strong>Custom join items</strong></td><td>Server selector, player heads, books, armour, a "hide players" item, a lobby bow, a fun gun, a grappling hook, a pearl mount and a PvP sword. They stay with their player.</td><td><a href="features/custom-join-items.md">custom-join-items.md</a></td></tr>
<tr><td><strong>Menus</strong></td><td>Your own GUI menus, one file each: animated titles and items, conditions, actions per click, a server selector with the players of each server.</td><td><a href="features/menus.md">menus.md</a></td></tr>
<tr><td><strong>Editor in the game</strong></td><td>Change the menus and the join items with clicks. The files keep their comments, and a copy is made before.</td><td><a href="features/editor.md">editor.md</a></td></tr>
<tr><td><strong>Dialogs and Bedrock forms</strong></td><td>The same menu as a chest, a dialog of Minecraft 1.21.6+ or a form for the Bedrock players, confirmations, and rules to accept.</td><td><a href="features/windows.md">windows.md</a></td></tr>
<tr><td><strong>Holograms</strong></td><td>Text at a place, sent to each player near it in their language, with placeholders and animations (PacketEvents).</td><td><a href="features/holograms.md">holograms.md</a></td></tr>
<tr><td><strong>NPCs</strong></td><td>Players with a skin and a name that turn their head to you and run actions on a click: the server selector in the lobby (PacketEvents).</td><td><a href="features/npcs.md">npcs.md</a></td></tr>
<tr><td><strong>Parkour</strong></td><td>A clock in the action bar, checkpoints, records in YAML or MySQL, rewards, and the best times in a hologram.</td><td><a href="features/parkour.md">parkour.md</a></td></tr>
<tr><td><strong>Portals</strong></td><td>Areas selected with WorldEdit or two commands that send players to a server, a warp or a menu when they walk in.</td><td><a href="features/portals.md">portals.md</a></td></tr>
<tr><td><strong>PvP mode</strong></td><td>A sword in the hotbar: held for 3 seconds, it lets the player fight the others who hold it, and only them. Kills and deaths in placeholders.</td><td><a href="features/pvp-mode.md">pvp-mode.md</a></td></tr>
<tr><td><strong>Cosmetics</strong></td><td>Particle trails, hats, coloured outfits, auras and arrival effects chosen in a menu, one permission per cosmetic, and yours to add.</td><td><a href="features/cosmetics.md">cosmetics.md</a></td></tr>
<tr><td><strong>Music</strong></td><td>A radio for the lobby, your .nbs songs and the music discs in a jukebox, with the volume of each player.</td><td><a href="features/music.md">music.md</a></td></tr>
<tr><td><strong>Scoreboards and tab list</strong></td><td>Unlimited animated scoreboards and tab lists, per world and per permission, with ranks: a prefix before the names and the players sorted by rank.</td><td><a href="features/scoreboards.md">scoreboards.md</a></td></tr>
<tr><td><strong>Chat</strong></td><td>Chat format, colours, hex colours, MiniMessage, emojis, mentions, anti-spam, anti-swear, anti-advertising, chat per group of worlds, global mute, chat delay, clear chat.</td><td><a href="features/chat.md">chat.md</a></td></tr>
<tr><td><strong>Moderation</strong></td><td>/mute, /kick, /warn and the history of each player, in YAML or shared between the lobbies with MySQL.</td><td><a href="features/moderation.md">moderation.md</a></td></tr>
<tr><td><strong>Player tools</strong></td><td>/afk and automatic AFK, /msg, /reply and /ignore, /playtime, /seen, and the time and weather that each player chooses.</td><td><a href="features/player-tools.md">player-tools.md</a></td></tr>
<tr><td><strong>Staff tools</strong></td><td>/tp, /tphere, /tpall, /tppos, /back, /sendall, a chat for the staff and /helpop, shared between the lobbies with MySQL.</td><td><a href="features/staff-tools.md">staff-tools.md</a></td></tr>
<tr><td><strong>Protections</strong></td><td>No build, no damage, no drops, no hunger, no weather, no explosions... with WorldGuard region support.</td><td><a href="features/protections.md">protections.md</a></td></tr>
<tr><td><strong>Lobby fun</strong></td><td>Jump pads, double jump, coloured signs and clickable "action" signs (and the parkours and portals above).</td><td><a href="features/lobby-fun.md">lobby-fun.md</a></td></tr>
<tr><td><strong>World manager</strong></td><td>Create, import, load, unload, delete and edit worlds from a menu, choose the default world, with a built-in void generator.</td><td><a href="features/world-manager.md">world-manager.md</a></td></tr>
<tr><td><strong>Admin tools</strong></td><td>Admin panel, player editor, maintenance mode, emergency mode, build bypass, no-clip, /hawn debug, /lag, /maxplayers, /setmotd, /itemframe, /editsign.</td><td><a href="features/admin-tools.md">admin-tools.md</a></td></tr>
</tbody></table>

And also: [custom commands](features/custom-commands.md) with a fully custom `/help`, [auto broadcast](features/autobroadcast.md) (chat, titles, action bar, boss bar, toasts), [actions at a fixed time](features/schedules.md), a [server list MOTD](features/server-list.md) and the [links of the pause menu](features/server-list.md#links-of-the-pause-menu), [void teleportation](features/void-tp.md), [player options](features/player-options.md) (visibility, speed, fly, double jump...), around [90 commands](reference/commands.md) that you can disable one by one (and that give way to the same commands of your other plugins), a [MySQL storage](features/database.md) shared between lobbies, and every message in seven languages (English, French, German, Dutch, Spanish, Italian, Portuguese of Brazil), each player in the language of their game.

## Where to start?

1. [Install Hawn](getting-started/installation.md) and follow the [welcome setup](getting-started/welcome-setup.md).
2. Read [Messages, colours and formatting](basics/message-format.md) and [Per-world options](basics/per-world-options.md): these two pages explain the syntax used in every Hawn file.
3. Give your players the [permissions](reference/permissions.md) they need. **Hawn does not give any permission by default.**

{% hint style="success" %}
Something is missing or wrong in this wiki? Open an issue on [GitHub](https://github.com/DianoxDragon/Hawn/issues). A question? Join the [Discord](https://discord.gg/yeUg5mbJuz).
{% endhint %}
