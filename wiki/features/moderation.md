---
description: >-
  Mute, kick and warn the players of the lobby, with a history in YAML or MySQL.
---

# Moderation

Since Hawn 1.8.0. Five commands for the staff of the lobby, with the history of each player. The bans are left to the plugins made for them (LiteBans, AdvancedBan...).

Everything is in `Moderation/Moderation.yml`, and one option turns the whole module off:

```yaml
Moderation:
  Enable: true
  Notify-Staff: true     # the players with hawn.moderation.notify are told of each mute, kick and warning
```

With `Enable: false`, the mutes stop at once. After a restart, the five commands are gone: `/kick` is the one of the server again, and `/warn` is the alias of `/warning` again.

## Commands

| Command | Permission | Description |
| ------- | ---------- | ----------- |
| `/mute <player> [duration] [reason]` | `hawn.command.mute` | The player can't talk any more. Without a duration, the mute has no end. A new mute takes the place of the one before. |
| `/unmute <player>` | `hawn.command.unmute` | The player can talk again. |
| `/kick <player> [reason]` | `hawn.command.kick` | Kicks the player. |
| `/warn <player> [reason]` | `hawn.command.warn` | Gives a warning to the player. |
| `/warnings` | `hawn.command.warnings` | Your own warnings. |
| `/warnings <player> [page]` | + `hawn.command.warnings.other` | The warnings of a player. |
| `/warnings <player> history [page]` | + `hawn.command.warnings.other` | Everything the staff did: mutes, kicks and warnings, the newest first. |
| `/warnings <player> remove <number>` | + `hawn.command.warnings.other` and `hawn.command.warnings.remove` | Takes one warning back: the number is the one of `/warnings <player>`. |
| `/warnings <player> clear` | + `hawn.command.warnings.other` and `hawn.command.warnings.remove` | Takes all the warnings back. |

`/mute`, `/unmute`, `/warn` and `/warnings` also work on a player who is not connected, if they already came on the server.

Each command has `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY` in its section (`Mute`, `Unmute`, `Kick`, `Warn`, `Warnings`), and its aliases in `command-aliases.yml`. If another plugin also has one of them (`/mute` of EssentialsX...), it is left to that plugin, see [Commands that another plugin also has](../basics/commands-management.md#commands-that-another-plugin-also-has).

### Durations

`30s`, `10m`, `1h30m`, `7d`, `2w`, `1mo` (30 days), `1y` (365 days). `permanent`, `perm` or `forever`: without an end. A wrong duration like `10min` is refused, the player is not muted.

```
/mute Steve 1h30m spam
/mute Steve permanent insults
/mute Steve please stop          <- no duration: without an end
```

### Who can't be sanctioned

A player with `hawn.moderation.exempt` can't be muted, kicked or warned by another player. The console still can. When the player is not connected, the permission is read with LuckPerms.

## Mute

```yaml
Mute:
  Broadcast: false       # true: everybody is told, not only the staff
  Blocked-Commands:      # the commands a muted player can't use
  - msg
  - tell
  - w
  - me
  # ...
```

A muted player is told why and for how long when they try to talk. `/minecraft:msg` is blocked like `/msg`, and the [private messages](player-tools.md#private-messages) of Hawn too. Add the aliases of your own plugins to the list. [`/helpop`](staff-tools.md#helpop) is not in it: a muted player can still write to the staff.

The mute doesn't depend on `/globalmute`, which mutes the [chat](chat.md) for everyone.

## Warnings

```yaml
Warn:
  Broadcast: false
  Expire-After: ''       # like 30d. Empty: a warning counts until it is removed
  Actions:
    Enable: false
    List:
      '3':
      - mute %player% 1h 3 warnings
      '5':
      - kick %player% 5 warnings
```

* A player warned while they were away is told when they come back.
* `Expire-After` is for the next warnings: the ones already given keep their own end.
* With `Actions.Enable: true`, the console runs the commands of the list when the player **reaches** that number of warnings. The commands are written without `/`; `%player%` is the player and `%warnings%` the number. Any command works, like the ban of another plugin.

## Messages

Each player and each member of the staff reads the messages in their language: `Messages/<language>/Messages.yml`, under `Moderation`. `Moderation.Kick.Screen` is the text of the kick screen, line by line.

| In the messages | Value |
| --------------- | ----- |
| `%target%` · `%staff%` | The player, and who did it (`Console` for the console) |
| `%reason%` | The reason, or `Moderation.Words.No-Reason` |
| `%duration%` · `%left%` | The whole time, and what is left of it |
| `%warnings%` | The number of warnings (messages of `/warn`) |
| `%date%` | The date and the time (`Plugin.Date-Format` of `general.yml`) |

## Placeholders

| Placeholder | Value |
| ----------- | ----- |
| `%player_muted%` | `true` or `false` |
| `%player_mute_left%` | What is left of the mute (`1h 20m`), empty when the player can talk |
| `%player_warnings%` | The number of warnings |

## Where it is stored

* **Without MySQL**: `StockageInfo/Moderation/<uuid>.yml`, one file per player.
* **With [MySQL](database.md)**: the table `hawn_moderation`, shared by the servers on the same database. A mute given on one lobby reaches the others in 30 seconds at most, and the warnings are counted together.
