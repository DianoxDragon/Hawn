---
description: >-
  Give items when players join (server selector, profile head, books, armour)
  and use the special items: player visibility, lobby bow, fun gun.
tagTitle: Join items, server selector and hide players item
---

# Custom join items

Custom join items (CJI) are the items placed in the player's inventory when they join: a compass to choose a server, their head to open a profile menu, a book with the rules... A right click on the item runs a list of [actions](../basics/actions.md).

The items are locked: players can't drop them, move them or lose them. By default, in the worlds of the join items, players can't drop any item at all (`Block-Drop`).

## Requirements

* `CustomJoinItem/General.yml` → `Custom-Join-Item.Enable: true`.
* The player is in one of the worlds of `General-Option.World` (or of the `Worlds` of the item, since 1.5).
* **The player has `hawn.use.customjoinitem`.** Without it, they don't receive any item.

Since Hawn 1.9.0, `/hawn items` changes them [in the game](editor.md#changing-the-join-items).

## General options

```yaml
Custom-Join-Item:
  Enable: true
  General-Option:
    Use_Permission_Per_Item: false
    Use_In_Creative_Mode_In_Any_Case: false
    Inventory-Click: true
    Block-Drop: ALL
    World:
      All_World: false
      Worlds:
      - world
    Change-World:
      Enable: true
```

| Option                              | Description                                                                                         |
| ----------------------------------- | --------------------------------------------------------------------------------------------------- |
| `Use_Permission_Per_Item`           | Each item needs its own permission: `hawn.use.cji.item.<item key>` (see below).                     |
| `Use_In_Creative_Mode_In_Any_Case`  | `false` = in creative mode, the items behave like normal items (they can be moved and dropped). `true` = they stay locked and usable in creative too. |
| `Inventory-Click`                   | Clicking the item inside the inventory also runs its actions.                                       |
| `Change-World.Enable`               | Since Hawn 1.5. When the player changes world, the items of the new world are given and the others removed (see `Worlds` below). An object of the player is never removed or replaced: an item is only given in an empty slot. On for the new installations; the files of 1.4 get `false` (the items of the join stay, as before). |
| `Block-Drop`                        | In the worlds of the join items: `ALL` = no item can be dropped (the inventory of the lobby stays clean), `JOIN-ITEMS` = only the join items are locked, the other items can be dropped, `NONE` = nothing is blocked. Since Hawn 1.4.6 (before, always `ALL`). The drop protection (`Items.Drop.Disable` in `Events/PlayerEvents.yml`) also blocks the drops: since Hawn 1.4.7, the startup report says when the two options work against each other. |

## Inventory items

```yaml
  Items:
    Inventory:
      Enable: true
      Items:
        CompassSelectyourServer:          # the item key, any name you want
          Material: COMPASS
          Slot: 0
          Title: '&cServers'
          Lore:
          - '&7Right click to choose a server'
          Command-List:
          - '[menu]: servers'
          - '[sounds]: BLOCK_NOTE_BLOCK_HAT'
        Player-Material:
          Material: PLAYER_HEAD
          Skull-Name: '%player%'
          Slot: 1
          Title: '&cProfile'
          Command-List:
          - '[command-player]: profile'
        Player-LobbyBow:
          Special-Items: Special-LobbyBow
          Slot: 7
        Player-Visibility:
          Special-Items: Special-HidePlayers
          Slot: 8
```

| Key            | Required | Description                                                                                                  |
| -------------- | -------- | ------------------------------------------------------------------------------------------------------------ |
| `Material`     | yes\*    | The item. Old and new names are accepted, see [Materials](../reference/values.md#materials).                 |
| `Slot`         | yes      | Inventory slot: `0`–`8` is the hotbar, `9`–`35` the rest of the inventory, `36`–`39` the armour, `40` the second hand. Another number: the item is not given, with a warning in the console. |
| `Title`        | no       | Display name. Colours and placeholders work. The items are recognised by a hidden tag, not by their name: a copy renamed on an anvil does nothing. |
| `Lore`         | no       | Lines under the name. Colours and placeholders work.                                                         |
| `Amount`       | no       | Number of items (default 1).                                                                                 |
| `Skull-Name`   | no       | With a player head material: the owner of the head. `%player%` = the player's own head.                     |
| `Data-value`   | no       | Legacy data value. Ignored on recent versions: use the full material name (`RED_WOOL`).                     |
| `Command-List` | no       | [Actions](../basics/actions.md) run on right click.                                                          |
| `Special-Items`| \*       | Replaces `Material` to give a special item: `Special-HidePlayers`, `Special-LobbyBow`, `Special-FunGun`, `Special-Grappling` (since Hawn 1.5.5), `Special-PearlMount` (since Hawn 1.5.6), `Special-PvPMode` (since Hawn 1.8.0) or `Special-Book:<book>`. |
| `Worlds`       | no       | Since Hawn 1.5. The worlds of this item, instead of the worlds of `General-Option.World` (they don't have to be in that list). With `Change-World`, it is given and removed when the player changes world. Two items of two different worlds can use the same `Slot` (since Hawn 1.5.1, each one runs its own actions). |
| `Item-Model`   | no       | Since Hawn 1.5, Minecraft 1.21.4+. The model of the item (`namespace:key`), from your resource pack. |
| `Custom-Model-Data` | no  | Since Hawn 1.5. The custom model data of the item. |
| `Glow`         | no       | Since Hawn 1.5. The item shines like an enchanted item. |

`Material: nexo:<id>` gives an item of [Nexo](../integrations/hooks.md#nexo) (since Hawn 1.5): its texture, its model and its components. Without `Title` and `Lore`, it keeps the name and the lore of Nexo.

Add as many items as you want, each with a different key.

{% hint style="info" %}
Since Hawn 1.5, on a new installation, the compass opens the server selector of Hawn (`[menu]: servers`) and the head opens the profile (`[menu]: profile`), see [Menus](menus.md). To open a menu of another plugin (DeluxeMenus...), use `[command-player]: <the command that opens the menu>`. To send the player to another server directly, use `[bungee]: <server>`.
{% endhint %}

## Armour

```yaml
    Armor:
      Helmet:
        Enable: true
        Item:
          Material: DIAMOND_HELMET
      Chestplate:
        Enable: true
        Item:
          Material: LEATHER_CHESTPLATE
          Title: '&6Lobby chestplate'
          Lore:
          - '&7Click me'
          Command-List:
          - '[command-player]: heal'
      Leggings: ...
      Boots: ...
```

The armour pieces accept the same keys as the inventory items (except `Slot`). Leather armour also takes a colour: `Color: 255,0,0` (red, green, blue, from 0 to 255); a wrong colour is shown in the console and replaced by the nearest valid one. With `Use_Permission_Per_Item`, their permissions are `hawn.use.cji.item.helmet`, `.chestplate`, `.leggings` and `.boots`.

## Books

Create the book in `Cosmetics-Fun/Utility/Book-List.yml`:

```yaml
Book-List:
  Rules:
    Title: '&bServer rules'
    Author: Dianox
    page1:
      page:
      - '&lRules'
      - ''
      - '1. Be nice'
      - '2. No cheating'
    page2:
      page:
      - 'Another page'
```

Every key except `Title` and `Author` is a page (the name doesn't matter), and every line of `page` is a line of the book. Colours and placeholders work.

Then give it as a join item with `Special-Items: Special-Book:<book>`:

```yaml
        RulesBook:
          Special-Items: Special-Book:Rules
          Slot: 2
```

## Special items

### Player visibility (`Special-HidePlayers`)

A clock that chooses who the player sees. Each right click goes to the next state: **everyone**, then **only the staff and the VIP**, then **nobody** (since 1.4.9, with `Three-States`), then everyone again. The state is saved as the player's "player visibility" [option](player-options.md), and the vanished players stay hidden in every state.

`CustomJoinItem/Special-HidePlayers.yml`:

```yaml
PV:
  Enable: true
  Option:
    OnJoin-ShowPlayers: true                  # players are visible when joining
    OnJoin-Priority-For-Player-Option: true   # ...unless the player chose to hide them before
    Item-Delay:
      Enable: true
      Delay: 5                                # seconds between two uses
    Three-States:                             # since 1.4.9
      Enable: true                            # false: everyone and nobody only
      Staff-And-VIP-Ranks: [owner, admin, vip]  # the ranks shown in the second state
    Inventory-Click:
      Interact-With-The-Object: true          # clicking it in the inventory also changes the state
      Show-Messages: true
      Sounds: { Enable: true, Sound: NOTE_PIANO, Volume: 10, Pitch: 1 }
    Interact-With-Item:
      Sounds: { Enable: true, Sound: NOTE_PIANO, Volume: 10, Pitch: 1 }
  'OFF':                                      # item when the players are visible
    Title: '&6Invisible player &8→ &cDisabled'
    Lore: [' ', '&c&lRight click to hide players']
    Material: { Material: CLOCK, Amount: 1 }
  STAFF:                                      # item when only the staff and the VIP are shown
    Title: '&6Invisible player &8→ &eStaff and VIP'
    Lore: [' ', '&e&lRight click to hide everyone']
    Material: { Material: CLOCK, Amount: 1 }
  'ON':                                       # item when the players are hidden
    Title: '&6Invisible player &8→ &aEnabled'
    Lore: [' ', '&a&lRight click to show players']
    Material: { Material: CLOCK, Amount: 1 }
```

**Who is "the staff and the VIP"**: the players whose [rank](ranks.md) is in `Staff-And-VIP-Ranks`, and the players with `hawn.playervisibility.shown` (the operators have it, and it works without the ranks). When a rank changes (`/hawn rank`, LuckPerms), the player appears or disappears at once.

`Three-States` is on in the files created by 1.4.9 or later. A file of an older version gets `Enable: false`: the item keeps its two states until you turn it on.

Since 1.4.9, the item is recognized by Hawn itself, not by its title and its material: a title with placeholders works, and the item is never placed or used, even during the delay.

Like every join item, it needs `hawn.use.customjoinitem` (and `hawn.use.cji.item.<item key>` with `Use_Permission_Per_Item`, for example `hawn.use.cji.item.Player-Visibility`). The remaining delay is available with the `%timedelaypvcji%` placeholder.

{% hint style="info" %}
`hawn.event.interact.item.playervisibility` and `hawn.event.interact.item.lobbybow`, mentioned in old versions of this wiki, are not used anymore.
{% endhint %}

### Lobby bow (`Special-LobbyBow`)

A bow that teleports the player where the arrow lands. The arrow is given back automatically.

```yaml
LobbyBow:
  Enable: true
  Item:
    Title: '&6Lobby bow'
    Lore: [' ', '&c&lAaaaaahhhh']
    Material:
      Amount: 1
```

### Fun gun (`Special-FunGun`)

A blaze rod that shoots snowballs exploding into hearts and lava particles, with a cat sound.

```yaml
FunGun:
  Enable: true
  Option:
    Item-Delay:
      Enable: true
      Delay: 5          # seconds between two shots, see %timedelayfunguncji%
  Item:
    Title: '&6FunGun'
    Lore: [' ', '&c&lAaaaaahhhh']
    Material:
      Amount: 1
```

### Grappling hook (`Special-Grappling`)

Since Hawn 1.5.5. A fishing rod: throw it on a block, reel it in, and the player is thrown to the hook. It never wears out, takes no fall damage just after the pull, and doesn't pull the other players or the mobs. While the delay is not over, the line is not thrown at all. Since Hawn 1.5.6, `Line-Speed` sets how fast the line goes, and `Hit` plays a sound and shows particles when the hook catches a block it can pull to. Like every special item, it only works in the worlds of its join item. It is in `CustomJoinItem/Special-Grappling.yml`:

```yaml
Grappling:
  Enable: true
  Option:
    Item-Delay:
      Enable: true
      Delay: 3          # seconds between two pulls, see %timedelaygrapplingcji%
    Force: 1.0          # 2.0 throws twice as hard
    Line-Speed: 2.0     # how fast the line is thrown: 1.0 is a normal fishing rod
    Max-Distance: 45    # a hook further away doesn't pull (message Too-Far)
    No-Fall-Damage: true
  Sound:                # when the player is pulled
    Enable: true
    Sound: ENTITY_BAT_TAKEOFF
    Volume: 1
    Pitch: 1
  Hit:                  # when the hook catches a block within Max-Distance
    Sound:
      Enable: true
      Sound: BLOCK_CHAIN_PLACE
      Volume: 1
      Pitch: 1.2
    Particles:
      Enable: true
      Particle: CRIT    # DUST uses Color
      Amount: 12
      Offset: 0.2       # how far around the hook they spread
      Speed: 0.1
      Color: 255,255,255
  Item:
    Title: '&6Grappling hook'
    Lore: [' ', '&7Throw it on a block, then pull']
    Material:
      Amount: 1
```

Give it with a join item of `CustomJoinItem/General.yml`:

```yaml
        Player-Grappling:
          Special-Items: Special-Grappling
          Slot: 6
```

The messages are in `Messages/<language>/Messages.yml`: `Custom-Join-Item.Error.Grappling.Time` (the delay is not over) and `Custom-Join-Item.Error.Grappling.Too-Far`.

### Pearl mount (`Special-PearlMount`)

Since Hawn 1.5.6. An ender pearl that is never used up. With `Ride: true` (the default), a right click throws it and the player rides it: the pearl turns towards where they look (`Steer`), and a right click again or sneaking gets them off. With `Ride: false`, the player is teleported where the pearl lands, without damage nor endermite. The pearl leaves a trail of particles (`Trail`). A flight stops after `Max-Seconds`, `Max-Distance` blocks from where it started, or out of the `Height` range; a thrown pearl then goes away without teleporting. With `Height` on, it can't be thrown below `Min-Y` or above `Max-Y` either (message `Height`). No fall damage just after the flight. Like every special item, it only works in the worlds of its join item. It is in `CustomJoinItem/Special-PearlMount.yml`:

```yaml
PearlMount:
  Enable: true
  Option:
    Item-Delay:
      Enable: true
      Delay: 5          # seconds between two rides, see %timedelaypearlmountcji%
    Ride: true          # false: the player is teleported where it lands
    Speed: 1.5          # 3.0 throws twice as fast
    Steer:
      Enable: true      # the ridden pearl turns towards where the player looks
      Strength: 0.2     # 0 to 1: 1 follows the look at once and never falls
    Max-Distance: 60    # the flight stops this far from where it started
    Max-Seconds: 8
    No-Fall-Damage: true
    Height:
      Enable: false     # true: only between Min-Y and Max-Y
      Min-Y: 0
      Max-Y: 256
  Sound:
    Enable: true
    Sound: ENTITY_ENDER_PEARL_THROW
    Volume: 1
    Pitch: 1
  Trail:                # the particles behind the pearl, each tick
    Enable: true
    Particle: DUST      # PORTAL, FLAME... Color is only for DUST
    Amount: 10
    Offset: 0.15
    Speed: 0.05
    Color: 170,0,255
  Item:
    Title: '&5Pearl mount'
    Lore: [' ', '&7Right click to ride the pearl']
    Material:
      Amount: 1
```

Give it with a join item of `CustomJoinItem/General.yml`:

```yaml
        Player-PearlMount:
          Special-Items: Special-PearlMount
          Slot: 5
```

The messages are in `Messages/<language>/Messages.yml`: `Custom-Join-Item.Error.PearlMount.Time` (the delay is not over) and `Custom-Join-Item.Error.PearlMount.Height` (out of the `Height` range, `%arg1%` and `%arg2%` are `Min-Y` and `Max-Y`).

### PvP sword (`Special-PvPMode`)

Since Hawn 1.8.0. Held for 3 seconds, it lets the player fight the others who hold it too. Give it with `Special-Items: Special-PvPMode`, see [PvP mode](pvp-mode.md).

## They stay with their player

Since Hawn 1.6.1, the join items can't leave their player, even on a server where the items can be moved (`Items.Move.Disable: false` in `Events/PlayerEvents.yml`):

* they don't fall on the ground when the player dies, so another player can't pick them up;
* they can't be put in a chest, an ender chest, a furnace or any other inventory: a shift click, a number key, the F key or a drag over the other inventory does nothing.

The players in [build mode](admin-tools.md#build-mode) are not concerned. A join item is known by its tag, so renaming a copy changes nothing.

## After death

The items can be given back when the player respawns: `Events/PlayerEvents.yml` → `Death.Respawn.Player.Regive-Hawn-Custom-Join-Items`. See [Protections](protections.md#death-and-respawn).
