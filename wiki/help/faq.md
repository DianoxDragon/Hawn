---
description: Is Hawn free, does it run on Folia, does it work with EssentialsX, is it an alternative to DeluxeHub, how to make a server selector... Quick answers to frequent questions.
tagTitle: FAQ of the lobby plugin (versions, Folia, EssentialsX, price)
---

# FAQ

<details>

<summary>Is Hawn still maintained?</summary>

Yes. The development stopped in July 2020 (the "Goodbye" update on Spigot) and **started again in October 2026** with Hawn 1.2. Since then, new versions come out regularly: the latest is Hawn 1.9.0 BETA, of December 2026, for Minecraft 1.16.5 to 26.4. See the [changelog](changelog.md).

</details>

<details>

<summary>Is Hawn free?</summary>

Yes, all of it: there is no premium version. The source code is on [GitHub](https://github.com/DianoxDragon/Hawn).

</details>

<details>

<summary>What is Hawn?</summary>

Hawn is a free hub / lobby plugin for Minecraft servers. It handles the whole lobby in one plugin: spawns, join messages, hotbar items, menus and a server selector, scoreboards, tab lists, holograms, NPCs, parkours, portals, cosmetics, music, chat, moderation, protections and worlds. See [everything it can do](../README.md#what-hawn-can-do).

</details>

<details>

<summary>Is Hawn an alternative to DeluxeHub?</summary>

Yes. Both are free and open source, and both have menus, join items, scoreboards, holograms, jump pads and double jump. Hawn adds NPCs, parkours, portals, a PvP mode, cosmetics, warps, a chat format, moderation, a world manager and the language of each player. DeluxeHub is simpler to configure and has far more users. See [Lobby plugins compared](../getting-started/lobby-plugins-compared.md), also with Akropolis and Phoenix Lobby. There is no tool to import the files of another lobby plugin.

</details>

<details>

<summary>Which server versions are supported?</summary>

Spigot, Paper, Purpur and Folia from **1.16.5** to the latest version (1.21.x, 26.x), with the same jar. Other forks of Spigot/Paper (Pufferfish...) work too. Versions older than 1.16.5 are only supported by Hawn 1.1.x. Hawn 2.0 will need 1.17 or newer.

</details>

<details>

<summary>Does Hawn work on Folia?</summary>

Yes, since Hawn 1.6: every task runs on the thread of the region, the entity or the player it touches. The world manager is off there, because Folia can neither create nor unload a world while the server runs. See [Installation](../getting-started/installation.md).

</details>

<details>

<summary>Do I need other plugins?</summary>

No. PlaceholderAPI, LuckPerms, WorldGuard, WorldEdit and Nexo are optional. The [holograms](../features/holograms.md), the [NPCs](../features/npcs.md) and the [toasts](../features/announcements.md#toast) need [PacketEvents](https://modrinth.com/plugin/packetevents). See [Hooks](../integrations/hooks.md).

</details>

<details>

<summary>Does Hawn work with EssentialsX or CMI?</summary>

Yes. Since Hawn 1.6.1, the commands that EssentialsX (or another plugin) also declares, such as `/spawn`, `/fly` or `/warp`, are left to it. The ones of Hawn stay at `/hawn:<command>`, and `Plugin.Commands.Conflicts.Keep-Hawn-Commands` (`general.yml`) gives them back to Hawn. CMI registers its commands in its own code, so Hawn can't see them: remove the commands of Hawn you don't want with `DISABLE_THE_COMMAND_COMPLETELY`. See [Commands that another plugin also has](../basics/commands-management.md#commands-that-another-plugin-also-has).

</details>

<details>

<summary>Can Hawn ban players?</summary>

No. Since Hawn 1.8, the [moderation](../features/moderation.md) mutes, kicks and warns. The bans are left to the plugins made for them, and `Warn.Actions` can run their command after a number of warnings.

</details>

<details>

<summary>Can I use Hawn on a server that is not a lobby?</summary>

Yes. Every feature can be turned off and limited to some worlds, so Hawn can manage the lobby world of a survival or minigame server. See [Per-world options](../basics/per-world-options.md).

</details>

<details>

<summary>How do I disable a feature?</summary>

Every feature has an `Enable` (or `Disable`) option in its file. To limit it to some worlds, use its `World` block. To remove a command, see [Commands management](../basics/commands-management.md).

</details>

<details>

<summary>How do I turn off the automatic announcements?</summary>

They come from the [auto broadcast](../features/autobroadcast.md), in `AutoBroadcast.yml`. Set `Enable: false` in each section you don't want (`Messages`, `Titles`, `Action-Bar`, `BossBar`), then type `/hawn reload`. A player can also hide them for themself with `/option autobc`.

</details>

<details>

<summary>Why can my players not use /spawn?</summary>

They need `hawn.command.spawn.<spawn name>`. See [Spawns](../features/spawns.md#permissions). If another plugin also has `/spawn` (EssentialsSpawn...), `/spawn` is its command since Hawn 1.6.1: the one of Hawn is `/hawn:spawn` (see the question about EssentialsX above).

</details>

<details>

<summary>How do I make a server selector?</summary>

Hawn has one: the menu `Menus/servers.yml` (see [Menus](../features/menus.md)), with the players of each server. Open it from a compass of the [custom join items](../features/custom-join-items.md) (`[menu]: servers` in its `Command-List`), from an [NPC](../features/npcs.md) (`/hawn npc addaction <name> right [menu]: servers`) or from a [portal](../features/portals.md). A portal or an NPC can also send the player directly to a server with `[bungee]: <server>`.

</details>

<details>

<summary>How do I hide the plugin list?</summary>

With the command blocker of `Events/OnCommands.yml`, enabled by default for `/pl`, `/plugins`, `/ver`... See [Block commands](../basics/commands-management.md#block-commands).

</details>

<details>

<summary>How do I make the setup appear again?</summary>

Stop the server, delete `plugins/Hawn/StockageInfo/Setup.lock`, start the server.

</details>

<details>

<summary>How do I reset a configuration file?</summary>

Stop the server, delete the file, start the server: Hawn creates it again with the default values.

</details>

<details>

<summary>Which editor should I use for the files?</summary>

Any real text editor: Notepad++, Visual Studio Code, Sublime Text... Avoid the Windows notepad. Always save in UTF-8 and indent with spaces.

</details>

<details>

<summary>Can I translate Hawn?</summary>

Yes, every message can be changed and you can create your own language folder. See [Translating Hawn](translating.md).

</details>

<details>

<summary>Where can I get help?</summary>

On the [Discord](https://discord.gg/yeUg5mbJuz) of Hawn (help, news and ideas), or with an issue on [GitHub](https://github.com/DianoxDragon/Hawn/issues) for a bug.

</details>

<details>

<summary>Does Hawn send statistics?</summary>

Hawn uses [bStats](https://bstats.org/plugin/bukkit/Hawn/4563) to count the servers using it (anonymous). Since Hawn 1.5.5, it also sends which modules are on (join items, scoreboard, tab list, double jump...), never their content. You can turn it off for all your plugins in `plugins/bStats/config.yml`.

</details>
