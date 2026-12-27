---
description: >-
  Particle trails, hats, outfits, auras and arrival effects chosen in a menu, one
  permission per cosmetic.
tagTitle: Lobby cosmetics (trails, hats, outfits, auras)
---

# Cosmetics

Since Hawn 1.8.0. `/cosmetics` opens a menu where the players choose a trail of particles, a hat and, since 1.8.1, an outfit, an aura and an arrival effect. One of each at the same time. The choice is kept for their next visits.

| Command | Permission | Description |
| ------- | ---------- | ----------- |
| `/cosmetics` | `hawn.command.cosmetics` | Opens the menu |
| `/cosmetics trails` · `hats` · `outfits` · `auras` · `arrivals` | `hawn.command.cosmetics` | Opens one category |
| `/cosmetics off` | `hawn.command.cosmetics` | Takes everything off |

A click puts a cosmetic on, a second click takes it off. Since 1.8.1, the open category is underlined in the menu, each tab says what the player wears and how many cosmetics they have, and their head sums it up. Opened from a menu of `Menus/`, it has a button to go back to it.

## Shortcuts

Since 1.8.1, a new installation has two of them: an ender chest in the hotbar (slot 4) and a button in the [profile menu](menus.md). They need no permission of their own, only `hawn.use.customjoinitem` for the item.

Your files of before are not changed. To add the item, in `CustomJoinItem/General.yml`, under `Custom-Join-Item.Items.Inventory.Items`:

```yaml
        Cosmetics:
          Material: ENDER_CHEST
          Slot: 4                      # a free slot
          Title: '{lang_text.cosmetics-item}'
          Lore:
          - '{lang_text.cosmetics-item-lore}'
          Command-List:
          - '[cosmetics]'
```

To add the button, in `Menus/profile.yml`, under `Items`:

```yaml
  cosmetics:
    Slot: 29                           # a free slot
    Material: ENDER_CHEST
    Name: '{lang_text.cosmetics-item}'
    Lore:
    - '{lang_text.cosmetics-item-lore}'
    Actions:
    - '[cosmetics]'
```

Then `/hawn reload`. The [action](../basics/actions.md#cosmetics) `[cosmetics]` also works for an [NPC](npcs.md), and opens one category with `[cosmetics]: trails`, `hats`, `outfits`, `auras` or `arrivals`.

## Permissions

One permission per cosmetic, with its name in the file:

* `hawn.cosmetic.trail.<name>`, for example `hawn.cosmetic.trail.flame`;
* `hawn.cosmetic.hat.<name>`, for example `hawn.cosmetic.hat.tnt`;
* `hawn.cosmetic.outfit.<name>`, for example `hawn.cosmetic.outfit.rainbow`;
* `hawn.cosmetic.aura.<name>`, for example `hawn.cosmetic.aura.fire`;
* `hawn.cosmetic.arrival.<name>`, for example `hawn.cosmetic.arrival.dragon`.

With LuckPerms, `hawn.cosmetic.outfit.*` gives a whole category, and `hawn.cosmetic.*` everything. Without the permission, the cosmetic shows as locked in the menu. A player who loses a permission loses the cosmetic at once, and finds it again if the permission comes back.

## General options

`Cosmetics/Cosmetics.yml`:

```yaml
Cosmetics:
  Enable: true               # false: every cosmetic is off, and after a restart /cosmetics too
  Disabled-Worlds: []        # nothing in these worlds, the choice is kept
  Menu:
    Show-Locked: true        # false: only what the player has
    Locked-Icon: GRAY_DYE    # since 1.8.1: the item of a locked cosmetic. NONE: its own icon
  Command:
    Enable: true
    Disable-Message: true
    DISABLE_THE_COMMAND_COMPLETELY: false
```

The cosmetics are also taken off in the [PvP mode](pvp-mode.md) and in spectator, and come back by themselves.

## Trails

`Cosmetics/Trails.yml`. Twelve trails: `flame`, `soul-flame`, `hearts`, `notes`, `cloud`, `snow`, `stars`, `magic`, `letters`, `emerald`, `redstone` and `rainbow`. Add yours:

```yaml
Trails:
  Enable: true
  Interval: 2                # in ticks, the time between two puffs
  Only-When-Moving: true     # false: also when the player doesn't move
  List:
    purple:                  # permission: hawn.cosmetic.trail.purple
      Enable: true
      Name: '&5Purple'
      Material: PURPLE_DYE   # the icon of the menu
      Particle: DUST         # FLAME, HEART, CLOUD...
      Amount: 2
      Offset: 0.2            # how far from the feet, in blocks
      Speed: 0
      Color: 170,0,255       # only for DUST: red,green,blue, or RAINBOW
```

A trail whose particle doesn't exist in your version of Minecraft is left out of the menu, with a line in the console. The trail is sent to the players at 32 blocks or closer **who see the player**: it is hidden with them by the [player hider](custom-join-items.md#player-visibility-special-hideplayers) and by `/vanish`.

## Hats

`Cosmetics/Hats.yml`. Twelve hats: `tnt`, `glass`, `melon`, `cake`, `slime`, `beacon`, `jukebox`, `books`, `skeleton`, `creeper`, `dragon` and `twin` (the head of the player). Add yours:

```yaml
Hats:
  Enable: true
  List:
    diamond:                 # permission: hawn.cosmetic.hat.diamond
      Enable: true
      Name: '&bDiamond'
      Material: DIAMOND_BLOCK
      Lore: []
```

| Key | Value |
| --- | ----- |
| `Material` | A block or an item, `head:<player>`, `head:%player%`, `head:<texture>`, or `nexo:<id>` ([Nexo](../integrations/hooks.md#nexo)) |
| `Lore` | The lines under the name |
| `Item-Model` · `Custom-Model-Data` · `Glow` | The look of the item, like in the [join items](custom-join-items.md#inventory-items) |

A hat never takes the place of a real helmet: the player is told to take theirs off. Over the helmet of the [join items](custom-join-items.md#armour), it is put on and the helmet comes back after it. A hat can't be moved, dropped or kept.

## Outfits

Since 1.8.1. `Cosmetics/Outfits.yml`. Ten outfits: `red`, `orange`, `yellow`, `green`, `blue`, `purple`, `black`, `white`, `gold`, and `rainbow`, whose colour changes all the time. Add yours:

```yaml
Outfits:
  Enable: true
  Rainbow-Interval: 4        # in ticks, the time between two colours of RAINBOW
  List:
    knight:                  # permission: hawn.cosmetic.outfit.knight
      Enable: true
      Name: '&7Knight'
      Helmet: IRON_HELMET    # a piece that is missing: nothing there
      Chestplate: LEATHER_CHESTPLATE
      Leggings: IRON_LEGGINGS
      Boots: IRON_BOOTS
      Color: 120,0,0         # the leather pieces: red,green,blue, or RAINBOW
```

A piece never takes the place of a real one: only the free places, and the ones of the [join armour](custom-join-items.md#armour), are used, and the join armour comes back after it. A hat goes over the helmet of an outfit. The pieces can't be moved, dropped or kept, and the PvP mode gives its own armour.

## Auras

Since 1.8.1. `Cosmetics/Auras.yml`: particles around the player, even when they don't move. Eight auras: `fire`, `magic`, `halo`, `rain`, `star`, `love`, `letters` and `rainbow`. Add yours:

```yaml
Auras:
  Enable: true
  Interval: 3                # in ticks, the time between two steps
  Show-To-Self: true         # false: the player doesn't see their own aura
  List:
    ice:                     # permission: hawn.cosmetic.aura.ice
      Enable: true
      Name: '&bIce'
      Material: PACKED_ICE   # the icon of the menu
      Shape: HELIX
      Radius: 0.8            # in blocks
      Particle: SNOWFLAKE
      Amount: 1
      Offset: 0
      Speed: 0
```

| `Shape` | |
| --- | --- |
| `BODY` | Around the whole body, at random |
| `RING` | Four points that turn around the feet |
| `HELIX` | Two points that go up around the player |
| `HALO` | Three points that turn over the head |
| `ORBIT` | A point that turns around the player, up and down |
| `CLOUD` | A cloud over the head |

`Second` adds another particle with its own `Shape` (the rain under the cloud of `rain`). `Color` works like for the trails. An aura is seen by the players who see the player, like a trail.

## Arrival effects

Since 1.8.1. `Cosmetics/Arrivals.yml`: an effect for everybody around when the player joins the lobby. Six effects: `fireworks`, `portal`, `fire-spiral`, `hearts`, `dragon` and `totem`. A click in the menu shows it at once, to the player who chooses it only.

```yaml
Arrivals:
  Enable: true
  Delay: 20                  # in ticks, after the join
  Cooldown-Seconds: 30       # a player who comes back within this time has no new effect
  List:
    snow:                    # permission: hawn.cosmetic.arrival.snow
      Enable: true
      Name: '&fSnow'
      Material: SNOWBALL
      Shape: HELIX           # the shapes of the auras
      Radius: 1
      Duration: 40           # in ticks, 200 at most. Missing: the particles come once
      Particle: SNOWFLAKE
      Amount: 2
      Sound: BLOCK_SNOW_PLACE
      Volume: 0.5
```

A vanished player has no arrival effect. The effects of [Join and quit](join-and-quit.md) (fireworks, sounds...) are for every player and still work on their own.

## Languages

The names of the cosmetics and of the menu are texts of each [language](../help/translating.md) (`{lang_text.trail-flame}`, `{lang_text.cosmetics-title}`...). You can also write a name directly in the file. The messages are in `Messages/<language>/Messages.yml`, under `Cosmetics`.

## Placeholders

`%cosmetic_trail%`, `%cosmetic_hat%`, `%cosmetic_outfit%`, `%cosmetic_aura%` and `%cosmetic_arrival%` give the name of what the player chose, empty without one.

## Where it is stored

The choice is saved with the [data of the player](database.md): in YAML, or in the MySQL table `player_cosmetics`, so a player has the same cosmetics on every lobby.

{% hint style="info" %}
The fun items (lobby bow, fun gun, grappling hook, pearl mount) are still [join items](custom-join-items.md#special-items).
{% endhint %}
