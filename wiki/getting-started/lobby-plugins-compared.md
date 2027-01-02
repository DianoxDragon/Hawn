---
description: >-
  Hawn, DeluxeHub, Akropolis and Phoenix Lobby side by side: price, Minecraft
  versions, Folia, features, what Hawn doesn't have, and which one to choose.
tagTitle: Minecraft lobby plugins compared (Hawn, DeluxeHub, Akropolis, Phoenix)
---

# Lobby plugins compared

This page compares Hawn with three other all-in-one hub / lobby plugins for Minecraft servers: **DeluxeHub**, **Akropolis** and **Phoenix Lobby**. It also says when one of them is a better choice than Hawn.

{% hint style="info" %}
**Who writes this?** The author of Hawn, so read it with that in mind. Hawn was tested; the others were read, not installed: the source code of DeluxeHub and Akropolis, the documentation of Phoenix Lobby. Checked on **28 December 2026**. Something is wrong or out of date? [Open an issue](https://github.com/DianoxDragon/Hawn/issues) and it will be corrected.
{% endhint %}

## Which one should I choose?

* **Hawn**: you want a free plugin that covers the whole lobby (menus, NPCs, parkour, portals, cosmetics, chat, moderation, worlds), or your server runs Spigot or an older version (1.16.5 and newer), or your players speak several languages.
* **DeluxeHub**: you want the essentials with a short configuration, from the plugin with by far the most users of the four.
* **Akropolis**: you run a recent Paper server (1.21.6 or newer), you like DeluxeHub, and you want MiniMessage everywhere.
* **Phoenix Lobby**: you want almost everything set in the game, a queue to join the servers, an anti-bot, or more types of NPCs. Its free Lite version lets you try it.

## At a glance

|                    | Hawn | DeluxeHub | Akropolis | Phoenix Lobby |
| ------------------ | ---- | --------- | --------- | ------------- |
| Price              | Free | Free | Free | €19.99, once, or a free Lite version (10 NPCs, 5 holograms, 3 menus) |
| Source code        | Open (GPL v3) | Open (GPL v3) | Open (GPL v3) | Paid licence |
| Version compared   | 1.9.0 BETA (December 2026) | 3.8.6 (October 2026) | 1.10.5 (May 2026) | 3.12.2 (December 2026) |
| Minecraft versions | 1.16.5 → 26.4 | 1.19 → 26.3 | 1.21.6 → 26.1.2 | 1.20.4 → 26.4 |
| Spigot             | ✅ | Up to 3.8.5 (26.2) | ❌ | ✅ |
| Paper              | ✅ | ✅ | ✅ | ✅ |
| Folia              | ✅ (without the world manager and the world change events) | ✅ | ❌ | Experimental |

## Features

✅ yes · ➖ in part · ❌ no, or not in its documentation

| Feature | Hawn | DeluxeHub | Akropolis | Phoenix Lobby |
| ------- | :--: | :-------: | :-------: | :-----------: |
| Spawn, join messages, void teleport | ✅ | ✅ | ✅ | ✅ |
| Several spawns (groups, permissions) | ✅ | ❌ | ❌ | ✅ |
| Warps | ✅ | ❌ | ❌ | ❌ |
| Join items and "hide players" | ✅ | ✅ | ✅ | ✅ |
| Custom menus and server selector | ✅ | ✅ | ✅ | ✅ |
| Jump pads and double jump | ✅ | ✅ | ✅ | ✅ |
| Gadgets (bow, grappling hook, fun gun, pearl) | ✅ | ❌ | ❌ | ➖ bow |
| Scoreboard and tab list | ✅ | ✅ | ✅ | ✅ |
| A scoreboard per world or permission | ✅ | ❌ | ❌ | ➖ per world |
| Holograms | ✅ with PacketEvents | ✅ | ✅ | ✅ |
| NPCs | ✅ with PacketEvents | ❌ | ❌ | ✅ more types |
| Parkour | ✅ | ❌ | ❌ | ✅ |
| Portals to a server, a warp or a menu | ✅ | ❌ | ❌ | ❌ |
| PvP mode | ✅ | ❌ | ✅ | ✅ |
| Cosmetics (trails, hats, outfits, auras) | ✅ | ❌ | ❌ | ❌ |
| Music | ✅ | ❌ | ➖ with NoteBlockAPI | ✅ |
| Boss bar announcements | ✅ | ❌ | ✅ | ✅ |
| Chat format | ✅ | ❌ | ✅ | ✅ |
| Anti-swear | ✅ | ✅ | ✅ | ➖ words to add |
| Anti-advertising (links and IP addresses) | ✅ | ❌ | ❌ | ✅ |
| Mute, kick and warn | ✅ | ❌ | ❌ | ❌ |
| Vanish | ✅ | ✅ | ✅ | ❌ |
| Maintenance mode | ✅ | ❌ | ❌ | ✅ |
| World manager (create, import, delete) | ✅ | ❌ | ❌ | ❌ |
| The language of each player | ✅ 7 languages | ❌ | ❌ | ❌ |
| Editor in the game | ➖ menus and join items | ❌ | ❌ | ✅ |
| Forms for Bedrock players | ✅ with Floodgate | ❌ | ❌ | ✅ |
| Queue to join a server | ❌ | ❌ | ❌ | ✅ |
| Anti-bot and anti-VPN | ❌ | ❌ | ❌ | ✅ |
| Developer API | ✅ | ❌ | ❌ | ✅ |

## What Hawn doesn't have

* No **queue** to join a server and no **anti-bot**.
* The **editor in the game** changes the menus and the join items. The rest is in files, or in commands (holograms, NPCs, parkours, portals).
* The **developer API** and the **forms for Bedrock players** are new (December 2026): few servers have used them yet.
* The holograms, the NPCs and the toasts need the free plugin [PacketEvents](https://modrinth.com/plugin/packetevents).
* No **bans**: the [moderation](../features/moderation.md) mutes, kicks and warns, and leaves the bans to the plugins made for them.
* Hawn is still in **BETA**, and has far fewer users than DeluxeHub. Its development stopped in 2020 and started again in October 2026: see the [changelog](../help/changelog.md).

## Hawn or several separate plugins?

Many lobbies run EssentialsX, TAB, DeluxeMenus, DecentHolograms, WorldGuard and Multiverse-Core together. Each of them goes further than Hawn in its own field. Hawn puts what a lobby needs from them in one plugin, with the same syntax in every file, and adds what they don't have: join items, a "hide players" item, jump pads, double jump, parkours and cosmetics.

You don't have to choose: Hawn leaves its commands to EssentialsX, reads the ranks of LuckPerms, follows the regions of WorldGuard, and every feature can be turned off. See [Hooks](../integrations/hooks.md).

## Sources

* DeluxeHub: [Modrinth](https://modrinth.com/plugin/deluxehub) and [source code](https://github.com/ItzSave/DeluxeHub)
* Akropolis: [Modrinth](https://modrinth.com/plugin/akropolis) and [source code](https://github.com/devblook/akropolis)
* Phoenix Lobby: [store page](https://www.phoenixplugins.com/items/phoenix-lobby) and [documentation](https://www.phoenixplugins.com/docs/phoenix-lobby)
* Hawn: this wiki and its [source code](https://github.com/DianoxDragon/Hawn)

Ready to try it? [Install Hawn](installation.md).
