---
description: >-
  Particle trails and hats chosen in a menu, one permission per cosmetic.
---

# Cosmetics

Since Hawn 1.8.0. `/cosmetics` opens a menu where the players choose a trail of particles and a hat. The choice is kept for their next visits.

| Command | Permission | Description |
| ------- | ---------- | ----------- |
| `/cosmetics` | `hawn.command.cosmetics` | Opens the menu |
| `/cosmetics trails` · `/cosmetics hats` | `hawn.command.cosmetics` | Opens one category |
| `/cosmetics off` | `hawn.command.cosmetics` | Takes everything off |

A click puts a cosmetic on, a second click takes it off. To open the menu from a join item, an NPC or another menu, use the [action](../basics/actions.md) `[cosmetics]` (or `[cosmetics]: trails`, `hats`, `off`), it needs no permission:

```yaml
        Player-Cosmetics:
          Material: CHEST
          Slot: 6
          Title: '&dCosmetics'
          Command-List:
          - '[cosmetics]'
```

## Permissions

One permission per cosmetic, with its name in the file:

* `hawn.cosmetic.trail.<name>`, for example `hawn.cosmetic.trail.flame`;
* `hawn.cosmetic.hat.<name>`, for example `hawn.cosmetic.hat.tnt`.

Give `hawn.cosmetic.trail.*` and `hawn.cosmetic.hat.*` with LuckPerms to give them all. Without the permission, the cosmetic shows as locked in the menu. A player who loses a permission loses the cosmetic at once, and finds it again if the permission comes back.

## General options

`Cosmetics/Cosmetics.yml`:

```yaml
Cosmetics:
  Enable: true               # false: every cosmetic is off, and after a restart /cosmetics too
  Disabled-Worlds: []        # no trail and no hat in these worlds, the choice is kept
  Menu:
    Show-Locked: true        # false: only what the player has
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

## Languages

The names of the cosmetics and of the menu are texts of each [language](../help/translating.md) (`{lang_text.trail-flame}`, `{lang_text.cosmetics-title}`...). You can also write a name directly in the file. The messages are in `Messages/<language>/Messages.yml`, under `Cosmetics`.

## Placeholders

`%cosmetic_trail%` and `%cosmetic_hat%` give the name of what the player wears, empty without one.

## Where it is stored

The choice is saved with the [data of the player](database.md): in YAML, or in the MySQL table `player_cosmetics`, so a player has the same cosmetics on every lobby.

{% hint style="info" %}
The fun items (lobby bow, fun gun, grappling hook, pearl mount) are still [join items](custom-join-items.md#special-items).
{% endhint %}
