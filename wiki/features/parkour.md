---
description: Parkours with a clock, checkpoints, records and rewards, for the lobby.
tagTitle: Lobby parkour with checkpoints, records and rewards
---

# Parkour

Since Hawn 1.7, a parkour is a start block, checkpoints in order and an end block. A player who walks on the start starts the clock (in the action bar), passes the checkpoints, and gets their time at the end. Their best time is kept, and the best times can be shown in a [hologram](holograms.md).

## Create a parkour

Stand on the start block (a pressure plate is the usual choice), then:

```
/hawn parkour create jump
```

Walk to each checkpoint, in order, and type `/hawn parkour addcheckpoint jump` on each one. On the last block: `/hawn parkour setend jump`. The parkour is ready: every change is saved in `Parkours/<name>.yml` at once.

| Command | What it does |
| ------- | ------------ |
| `/hawn parkour create <name>` | Creates a parkour that starts on the block where you are. |
| `/hawn parkour setstart <name>` | Moves its start where you are. |
| `/hawn parkour setend <name>` | Sets its end where you are. |
| `/hawn parkour addcheckpoint <name>` | Adds a checkpoint where you are, after the others. |
| `/hawn parkour removecheckpoint <name> <number>` | Removes a checkpoint. |
| `/hawn parkour delete <name>` | Deletes it, its file and its records. |
| `/hawn parkour list` | The parkours of `Parkours/`. |
| `/hawn parkour info <name>` | Its start, checkpoints, end and number of records. |
| `/hawn parkour top <name>` | The 10 best times. |
| `/hawn parkour reset <name> [player]` | Deletes the records of the parkour, or of one player. |
| `/hawn parkour enable <name>` / `disable <name>` | Turns it on or off: its file is kept. |

`/hawn parkours` works too. The permission is `hawn.admin.command.parkour`.

## The run

* The player walks on the start: the clock starts, and two items are given (slots 4 and 6 of the hotbar): **back to the checkpoint** and **quit the parkour**. The items they replace are given back at the end (at a death, they fall with the rest of the inventory).
* The checkpoints must be passed in order. At the end without all of them, the player is told which one they missed, and the clock goes on.
* A player who falls more than `Fall-Distance` blocks under their last checkpoint goes back to it (to the start before the first one).
* The run stops on a teleport (other than the parkour's own), a flight, a change of gamemode or of world, the death and the quit. Walking on the start again starts a new run.
* No run in creative, in spectator, or while flying: the double jump of Hawn is turned off during the run and comes back after.

## A parkour file

```yaml
Enable: true
Fall-Distance: 8
Permission: ''
Finish-Actions:
- '[send-title]: &a%time%//n&7jump'
Record-Actions:
- '[broadcast]: &6%player% &7did &ejump &7in &a%time%'
- '[command-console]: eco give %player% 100'
Items:
  Enable: true
  Checkpoint-Slot: 3
  Quit-Slot: 5
World: world
Start: 10 64 20
End: 40 70 20
Checkpoints:
- 18 66 21
- 30 68 19
```

| Option | What it does |
| ------ | ------------ |
| `Start`, `Checkpoints`, `End` | The blocks the player walks on, `x y z`. |
| `Fall-Distance` | Blocks under the last checkpoint before the player goes back to it. |
| `Finish-Actions` | The [actions](../basics/actions.md) run at the end. `%time%` is the time, `%parkour%` the name. |
| `Record-Actions` | Also run when the player beats their best time (and the first time they finish). |
| `Items` | The two items of the run, and their slots (0 to 8, from the left of the hotbar). `Enable: false`: no item. |
| `Permission` | Only the players with this permission can run it (empty: everyone). |

The messages (start, checkpoint, end, record, the action bar of the clock, the names of the items) are in `Messages/<language>/Messages.yml`, under `Parkour`, in the language of each player.

## Records

The best time of each player is kept in `StockageInfo/Parkour-Records.yml`. With [MySQL](database.md#mysql), it is in the table `hawn_parkour_records`: the lobbies of a network share the same records.

## Placeholders

| Placeholder | Value |
| ----------- | ----- |
| `%parkour_current%` | The parkour the player is running (empty: none). |
| `%parkour_time%` | The time of their run. |
| `%parkour_best_<name>%` | Their best time on a parkour (`-`: never finished). |
| `%parkour_top_<name>_<n>_name%` | The player at rank `n` (1, 2, 3...) of a parkour (`-`: nobody yet). |
| `%parkour_top_<name>_<n>_time%` | Their time. |

With PlaceholderAPI, write `%hawn_parkour_best_jump%`. A hologram of the best times:

```yaml
Lines:
- '&6&lBest times on jump'
- '&e1. &f%parkour_top_jump_1_name% &7- &a%parkour_top_jump_1_time%'
- '&e2. &f%parkour_top_jump_2_name% &7- &a%parkour_top_jump_2_time%'
- '&e3. &f%parkour_top_jump_3_name% &7- &a%parkour_top_jump_3_time%'
- '&7Yours: &a%parkour_best_jump%'
```
