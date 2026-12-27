---
description: >-
  Jump pads, double jump, coloured signs, emoji signs, clickable action signs,
  custom fireworks, and since 1.7.1 /launch, /counter, /sit and /glow.
tagTitle: Jump pads, double jump and signs for the lobby
---

# Lobby fun: jump pads, double jump, signs

## Jump pads

Put a **pressure plate on top of a block**: players who walk on it are launched forward.

`Cosmetics-Fun/JumpPads.yml`:

```yaml
JumpPads:
  Enable: true
  Options:
    Block: REDSTONE_BLOCK     # the block under the plate
    Plate: GOLD_PLATE         # the plate (GOLD_PLATE = light weighted pressure plate)
    Height: 1                 # vertical strength
    Length: 3                 # forward strength
  Sounds:
    Enable: true
    Play-for-all-players: true
    Sound: NOTE_PIANO
    Volume: 10
    Pitch: 1
  Effect:
    Enable: true
    Effect: ENDER_SIGNAL
    Pitch: 10
  Send-Message:
    Enable: true
    Messages:
    - '%prefix% &eWhoosh!'
  Cooldown:
    Enable: true
    Ticks: 60                 # time before the same player can use a pad again
  World:
    All_World: false
    Worlds:
    - world
```

Set `Use_Permission: true` under `JumpPads:` to reserve the jump pads to players with `hawn.fun.jumppads`. The cooldown message is `LaunchPad.Cant-Use-Cooldown` in `Messages.yml`.

## Double jump

Players press the jump key twice to make a double jump.

`Cosmetics-Fun/DoubleJump.yml`:

```yaml
DoubleJump:
  Enable: true
  Double:
    Enable: true
    Use_Permission: true      # only players with hawn.fun.doublejump.double
    Sounds:
      Enable: true
      Sound: NOTE_PIANO
      Volume: 10
      Pitch: 1
    World:
      All_World: false
      Worlds:
      - world
```

* Players can turn it off and on with [`/option doublejump`](player-options.md).
* It doesn't work in creative and spectator, nor when the player's fly option is on.

{% hint style="warning" %}
The double jump uses the "allow flight" ability of the player to detect the second jump. Don't give fly on join (`Events/OnJoin.yml` → `Fly`) to the same players, and be aware that anti-cheat plugins may need an exception.
{% endhint %}

## Coloured signs and emoji signs

`Events/OtherFeatures.yml`:

```yaml
ColorSign:
  Enable: true                # & colour codes on signs, for hawn.sign.color
  World: ...
EmojiSign:
  Enable: true                # :heart: and the other emojis on signs, for hawn.sign.emoji
  World: ...
SignSystem:
  Enable: true
```

Emoji signs use the emojis of `Cosmetics-Fun/Utility/Emojis-List.yml` (and their permission, see [Chat](chat.md#emojis)).

To change a sign already placed, look at it and type `/editsign <1-4> [text]` (since Hawn 1.6.2, `hawn.command.editsign`): the line takes the text with its colours, and no text clears it. `/colors` shows the colour codes.

## Sign system

Clickable signs that run [actions](../basics/actions.md): a "Click to play" sign, a warp sign, a rules sign...

**1. Define the sign** in `Cosmetics-Fun/Utility/Sign-List.yml`:

```yaml
Sign-List:
  Parkour:
    Text:                     # the 4 lines written on the sign
    - '&8[&aParkour&8]'
    - '&7Click to'
    - '&7start'
    - ''
    Event:                    # actions run on right click
    - '[warp]: parkour'
    - '[sounds]: ENTITY_ENDERMAN_TELEPORT'
    - '&aGood luck!'
```

**2. Place a sign** and write on its first line `[SS-<name>]`, for example `[SS-Parkour]`. You need `hawn.sign.command`. Hawn replaces the text by the `Text` lines and remembers the sign (in the same file, under `Signs`).

**3. Give the permission to click it:** `hawn.sign.interact.<name>`, for example `hawn.sign.interact.Parkour`.

Breaking a sign of the system needs `hawn.sign.delete`.

Hawn also marks the sign itself. If it disappears without being broken by a player (an explosion, WorldEdit, a piston) and another sign is put at the same place, that sign doesn't run the actions: Hawn forgets the place and says it in the console. The signs made before Hawn 1.4.6 are recognised by their text and marked at their first click.

{% hint style="warning" %}
The sign system works with every sign: all the woods, standing, on a wall or hanging.
{% endhint %}

## Launch

Since Hawn 1.7.1. `/launch` throws the player where they look: `Power` blocks forward and `Height` up (`Commands/Lobby-Fun.yml`, 2 and 1 by default, 10 at most).

* `/launch`: yourself (`hawn.command.launch`).
* `/launch <player> [power] [height]`: another player (`hawn.command.launch.other`, or from the console).
* The [action](../basics/actions.md) `[launch]` does the same from a menu, a join item, an NPC or a portal: `[launch]` with the values of the file, `[launch]: 3 1.2` with yours.

`Launch.Sound` is heard around the player (`none`: no sound). With `Launch.No-Fall-Damage: true`, the fall that follows a launch (in the next 10 seconds) doesn't hurt.

## Countdown

Since Hawn 1.7.1. `/counter <seconds> [radius]` starts a countdown for the players around you: at `Counter.Radius` blocks or closer (30 by default), or for every online player when it comes from the console. `/counter stop [radius]` stops it. Permission: `hawn.command.counter`.

Each second runs the lines of `Counter.Tick` in `Messages.yml` (`%seconds%`: the seconds left), and the end runs `Counter.Go`. These lines are [actions](../basics/actions.md): a title and a sound by default, a chat message or anything else if you want. A new countdown replaces the one a player had.

The action `[counter]: 5` starts it for the player who runs it (at the start of a parkour, from an NPC...), `[counter]: 5 20` for the players at 20 blocks or closer.

## Sit

Since Hawn 1.7.1.

* `/sit` sits you down where you stand, on the ground (`hawn.command.sit`). `/sit` again, or sneaking, stands you up.
* A right click with an empty hand on a stair or a slab (the bottom half, with room above it) sits the player on it: the benches of your lobby. Sneak to stand up. One player per seat.

In `Commands/Lobby-Fun.yml`, `Sit.Stairs-And-Slabs`: `Enable`, `Use-Permission` (`true`: the players need `hawn.fun.sit`), `All-Worlds` and `Worlds`. `Sit.Height-Offset` moves the seated players up (`0.1`) or down (`-0.1`).

The seat is an invisible armor stand that is never saved with the world. It goes away when the player stands up, is teleported, leaves, or when the stair is broken or replaced. `Block-Mount` of `Events/PlayerEvents.yml` doesn't stop it.

## Glow

Since Hawn 1.7.1. `/glow` makes you glow: the other players see your outline through the walls.

* `/glow`: on, or off when you already glow (`hawn.command.glow`).
* `/glow <colour>`: in one of the 16 colours: `black`, `dark_blue`, `dark_green`, `dark_aqua`, `dark_red`, `dark_purple`, `gold`, `gray`, `dark_gray`, `blue`, `green`, `aqua`, `red`, `light_purple`, `yellow`, `white`.
* `/glow off`: off.
* `/glow <colour|off> <player>`: for another player (`hawn.command.glow.other`, or from the console).

The game draws the glow in the colour of the team of the player, which is also the colour of their name above the head and in the tab list. With the [ranks](ranks.md) of Hawn, the player keeps their prefix and takes the colour of the glow. Without them, Hawn gives the player a team of their own in that colour. With TAB or NametagEdit, these plugins give the teams: the player glows in the colour of their team there. The glow lasts until the player leaves, and comes back after a death.

## Fireworks

Named fireworks are defined in `Cosmetics-Fun/Utility/Firework-List.yml` and launched with the `[FWLU]: <name>` [action](../basics/actions.md): on join, on void TP, with `/btcast`, in a custom command...

```yaml
Firework-List:
  Firework1:
    Options:
      Amount: 2               # number of rockets
      Height: 3               # spawn height above the player
      Flicker: false
      Trail: false
      Type: BALL              # BALL, BALL_LARGE, STAR, BURST, CREEPER
      Instant-explode: false  # explode immediately
      Power: 3                # flight duration
      Colors:
      - YELLOW
      - RED
      Fade:
      - GREEN
      - RED
```

Colours: `AQUA`, `BLACK`, `BLUE`, `FUCHSIA`, `GRAY`, `GREEN`, `LIME`, `MAROON`, `NAVY`, `OLIVE`, `ORANGE`, `PURPLE`, `RED`, `SILVER`, `TEAL`, `WHITE`, `YELLOW`.
