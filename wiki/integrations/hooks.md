---
description: How Hawn works with PlaceholderAPI, LuckPerms, WorldGuard and Nexo.
---

# PlaceholderAPI, LuckPerms, WorldGuard and other hooks

Hawn detects the supported plugins by itself at startup. `/hawn hooks` shows what was detected (✔ or ✗).

## How the detection works

`general.yml`:

```yaml
Plugin:
  Use:
    Hook:
      PlaceholderAPI:
        Enable: false
        Keep-The-Option: false
      WorldGuard:
        Enable: false
        Keep-The-Option: false
```

* When the plugin is installed, Hawn sets `Enable` to `true` and uses it.
* When the plugin is not installed, Hawn sets `Enable` back to `false`, unless `Keep-The-Option` is `true`.

You don't need to edit these lines yourself. To stop using a hook, remove the plugin and **restart** the server. The hooks are checked at startup and on `/hawn reload`, not at every message.

{% hint style="info" %}
**EssentialsX, CMI and the other plugins with the same commands**: since Hawn 1.6.1, a command of Hawn that another plugin also declares (`/spawn`, `/fly`, `/warp`...) is left to that plugin, and the one of Hawn stays at `/hawn:<command>`. See [Commands that another plugin also has](../basics/commands-management.md#commands-that-another-plugin-also-has).
{% endhint %}

## PlaceholderAPI

[PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) adds thousands of placeholders (`%luckperms_prefix%`, `%vault_eco_balance%`, `%server_online%`...). With PlaceholderAPI installed, you can use them everywhere in Hawn: messages, scoreboards, tab list, join items, titles...

The other way works too (since Hawn 1.4.6): the other plugins can use the placeholders of Hawn with `%hawn_<placeholder>%`, for example `%hawn_tps%` or `%hawn_player_join_number%`. See [In other plugins](../reference/placeholders.md#in-other-plugins).

Don't forget to download the expansions you use: `/papi ecloud download <expansion>` then `/papi reload`.

## LuckPerms

[LuckPerms](https://luckperms.net/) is optional, but it is the permission plugin Hawn is tested with, and Hawn uses it directly in one case:

* **Paper 1.21.7 and newer**: the maintenance bypass (`hawn.maintenance.bypass`) and the full server bypass (`hawn.join.full`) are checked before the player exists. Hawn reads them from LuckPerms. With another permission plugin, only the operators have them (the whitelists still work). See [Maintenance mode](../features/admin-tools.md#maintenance-mode).

Everything else only needs a permission plugin, whichever it is. To show the ranks of LuckPerms in Hawn texts (chat format, scoreboards, tab list...), install PlaceholderAPI and its `luckperms` expansion, then use `%luckperms_prefix%` and `%luckperms_suffix%`.

Wildcards such as `hawn.emoji.*` work with LuckPerms.

## WorldGuard

[WorldGuard](https://enginehub.org/worldguard) **7 or newer** lets you enable or disable Hawn protections per region, with a whitelist or a blacklist. See [Per-world options and WorldGuard](../basics/per-world-options.md#the-worldguard-block).

With an older WorldGuard, the console says `WorldGuard 7+ is required, the region features are disabled`.

## Floodgate

Since Hawn 1.9.0. With [Geyser and Floodgate](https://geysermc.org/), the Bedrock players get forms in place of the chests of Hawn. Floodgate has to be on the server of the lobby, not only on the proxy. See [Bedrock players](../features/windows.md#bedrock-players).

## MVdWPlaceholderAPI

Not supported since 1.4.9: MVdWPlaceholderAPI has not been updated since 2020, and the premium plugins of Maximvdw (FeatherBoard...) use PlaceholderAPI since 2021. Use [PlaceholderAPI](#placeholderapi). Hawn removes its section from `general.yml`.

## Nexo

Since Hawn 1.5, the items of [Nexo](https://nexomc.com/products/nexo) (Paper 1.21.4+) can be the [join items](../features/custom-join-items.md) and the items of the [menus](../features/menus.md): write `Material: nexo:<the id of the item>`.

```yaml
# CustomJoinItem/General.yml
CompassSelectyourServer:
  Material: nexo:lobby_compass
  Slot: 0
  Command-List:
  - '[menu]: servers'
```

* The item keeps its texture, its model and its components. Without `Title` and `Lore`, it keeps its name and its lore of Nexo.
* Nexo loads its items in the background: the join items are given again as soon as it has loaded them, and Nexo doesn't change the join items of Hawn when it updates its items.
* Without Nexo, or with an id that doesn't exist, the item is a barrier, and [`/hawn debug`](../features/admin-tools.md#debug) says why.
* The glyphs of Nexo (`<glyph:...>`, `%nexo_...%`) already work in the texts of Hawn: Nexo changes them itself.

`/hawn hooks` shows whether Nexo was found.

## WorldEdit

Not a hook strictly speaking: WorldEdit is needed by the `/1`, `/2`, `/c` and `/p` [shortcuts](../reference/commands.md#worldedit-shortcuts). Since 1.7, `/hawn portal create` also takes the area selected with its wand (FastAsyncWorldEdit works too); without WorldEdit, `/hawn portal pos1` and `pos2` do the same. See [Portals](../features/portals.md).

## PacketEvents

Not a hook either: [PacketEvents](https://modrinth.com/plugin/packetevents) (2.14 or newer for 26.x, 2.15 for 26.4) is needed by the [holograms](../features/holograms.md) (since 1.6), the [NPCs](../features/npcs.md) (since 1.7) and the [toasts](../features/announcements.md#toast) (since 1.7.2), which are sent in packets. Without it, the rest of Hawn works, and the console says so when `Holograms/` or `NPCs/` has something to show, or at the first toast (its text is then in the action bar).
