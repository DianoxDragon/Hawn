---
description: >-
  A sword in the hotbar: held for three seconds, it lets the player fight the
  others who hold it too, and only them.
tagTitle: PvP mode for the lobby, with a sword to hold
---

# PvP mode

Since Hawn 1.8.0. A little arena without a place: the player holds the sword for 3 seconds, gets an armour, and can fight the players who did the same. The others can't hit them nor be hit.

## Give the sword

The sword is a [join item](custom-join-items.md). It is not in the default items: add it in `CustomJoinItem/General.yml`, then `/hawn reload`.

```yaml
Custom-Join-Item:
  Items:
    Inventory:
      Items:
        Player-PvP:
          Special-Items: Special-PvPMode
          Slot: 2
```

Like the other join items, it needs `hawn.use.customjoinitem`, and `Worlds` chooses its worlds. Without this join item, nothing of the PvP mode runs.

## How it works

1. The player holds the sword for 3 seconds (a countdown in the action bar): their health is full, they wear the armour, the PvP is on.
2. They put the sword away for 3 seconds: the PvP is off, they get back what they wore, their flight and their double jump.
3. After a hit given or received, they stay in the PvP for 10 seconds, even with the sword put away.
4. The last blow is not a real death: no death screen, nothing dropped. The loser goes back to the spawn, the winner gets their health back.

The PvP mode also ends when the player changes world, goes in creative or in spectator, vanishes, or leaves. It can't start during a [parkour](parkour.md), and a parkour can't start during the PvP. The [cosmetics](cosmetics.md) are taken off, and the players in the PvP mode see each other even with the [player hider](custom-join-items.md#player-visibility-special-hideplayers).

A player who still holds the sword after a death or a change of world is in again after 3 seconds.

{% hint style="info" %}
You don't have to change your [protections](protections.md): `Anti-Damage` lets these fights through, and only them. The armour of the player is also written in their file during the fight, so a crash of the server doesn't lose it.
{% endhint %}

## Configuration

`CustomJoinItem/Special-PvPMode.yml`:

```yaml
PvPMode:
  Enable: true
  Option:
    Hold-Seconds: 3                  # how long the sword is held before the PvP starts
    Leave-Seconds: 3                 # how long it is put away before the PvP ends
    Combat-Seconds: 10               # after a hit, the player stays at least this long
    Quit-In-Combat-Is-A-Death: true  # leaving the server during a fight: a death, and a kill for the other one
    Open-World-PvP: true             # turns the PvP of the world on when needed
    Over-Other-Plugins: false        # true: goes through the protections of the other plugins (WorldGuard...)
    No-Fly: true                     # no fly and no double jump during the PvP
    Full-Health:
      On-Enter: true
      On-Kill: true
    Back-To-Spawn: true              # false: the loser stays where they are
  Item:
    Title: '{lang_text.pvp-sword}'
    Lore:
    - '{lang_text.pvp-sword-lore}'
    Material: IRON_SWORD
    Enchantments: []                 # like SHARPNESS:2
  Armor:
    Enable: true                     # false: the players fight with what they wear
    Helmet:
      Material: IRON_HELMET          # NONE: no helmet
      Enchantments: []
    Chestplate: ...
    Leggings: ...
    Boots: ...
```

* **`Open-World-PvP`**: in a world where the PvP is off, Hawn turns it on for these fights and blocks it itself between the other players. It is turned off again when the server stops.
* **`Back-To-Spawn`**: the [spawn](spawns.md) of Hawn, or the one of the world when there is none.
* The sword and the armour never wear out, and can't be dropped or moved.

The messages are in `Messages/<language>/Messages.yml`, under `PvP-Mode`; the name and the lore of the sword are `pvp-sword` and `pvp-sword-lore` in the texts of each [language](../help/translating.md).

## Kills and deaths

| Placeholder | Value |
| ----------- | ----- |
| `%pvp_kills%` · `%pvp_deaths%` | The kills and the deaths of the player |
| `%pvp_ratio%` | Kills for one death (`2.50`) |
| `%pvp_streak%` | Kills in a row, until a death or the end of the session |
| `%pvp_mode_state%` | `on` or `off` |
| `%pvp_players%` | How many players are in the PvP mode |

Use them in a [scoreboard](scoreboards.md), a hologram, or in another plugin with `%hawn_pvp_kills%`. They are saved with the [data of the player](database.md), in YAML or in the MySQL table `player_pvp`.
