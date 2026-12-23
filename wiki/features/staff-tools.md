---
description: >-
  Teleports, /back, /sendall, a chat for the staff and /helpop, shared between the lobbies.
---

# Staff tools

Since Hawn 1.8.0. Eight commands for the staff of the lobby, in one file: `Commands/Staff-Tools.yml`. Each one has its section with `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY`, and its aliases in `command-aliases.yml`.

| Command | Permission | Description |
| ------- | ---------- | ----------- |
| `/tp <player>` | `hawn.command.tp` | Teleports you to a player. |
| `/tp <player> <player>` | + `hawn.command.tp.others` | Teleports the first player to the second one. |
| `/tphere <player>` | `hawn.command.tphere` | Brings a player to you. |
| `/tpall` | `hawn.command.tpall` | Brings every player of the server to you. |
| `/tppos <x> <y> <z> [yaw pitch] [world]` | `hawn.command.tppos` | Goes to a place. |
| `/tppos <x> <y> <z> [yaw pitch] [world] <player>` | + `hawn.command.tppos.others` | Sends a player to a place. |
| `/back` | `hawn.command.back` | Goes back to where you were before the last teleport, or to where you died. |
| `/sendall <server>` | `hawn.command.sendall` | Sends every player of this server to another one. |
| `/staffchat [message]` · `/sc` | `hawn.command.staffchat` | The chat of the staff. |
| `/helpop <message>` | `hawn.command.helpop` | A message to the staff. Give it to your players. |

If another plugin also has one of these commands, it is left to that plugin, see [Commands that another plugin also has](../basics/commands-management.md#commands-that-another-plugin-also-has).

## Teleports

A [vanished](admin-tools.md#vanish) player is not found by who can't see them: the answer is the same as for a player who is away. The teleported player is told by whom; `Teleport.Tell-The-Player: false` keeps it quiet.

### /tp stays the one of the game

`/tp` is a command of Minecraft, used by the command blocks, the datapacks and the console. Hawn doesn't replace it: it only takes `/tp <player>` and `/tp <player> <player>` typed by a player with `hawn.command.tp`. Everything else (`/tp 10 64 10`, `/tp @a ...`) goes to the game, with its own permission. With `Tp.Enable: false`, or when another plugin has its own `/tp`, Hawn takes nothing.

### /tppos

```
/tppos 10 64 -20                     <- the middle of the block
/tppos 10.0 64 -20.0                 <- exactly there
/tppos ~ ~10 ~                       <- 10 blocks higher
/tppos 10 64 -20 90 0 lobby Steve    <- Steve, looking west, in the world lobby
```

### /back

One place is kept: the one before the last teleport of a plugin or of a command, or the one of the last death (`Back.After-A-Death`). `/back` twice returns where you were. The ender pearls and the portals of the game (Nether, End) don't count, and the place is forgotten when the player leaves. It is only kept for the players who have the permission.

On Folia, only the teleports of Hawn and the deaths are sure to count: the server doesn't always tell the plugins about the other teleports.

## /sendall

Needs [BungeeCord or Velocity](../integrations/bungeecord.md). `<server>` is the name of the server in the configuration of the proxy.

```yaml
SendAll:
  Per-Second: 20             # how many players are sent each second. 0: all at once
  Tell-The-Players: true
```

The players with `hawn.command.sendall.bypass` stay (the operators have it). The console can use it, so a [schedule](schedules.md) can empty the lobby at a fixed time:

```yaml
# Schedules.yml, under Schedules.List
    tournament:
      Time: ['21:00']
      Days: [FRIDAY]
      Commands:
      - sendall tournament
```

## Staff chat

`/staffchat <message>`, or `/sc <message>`, is read by the players with `hawn.command.staffchat` and by the console. `/staffchat` alone sends there everything you write in the chat, until the next `/staffchat` or until you leave.

This chat is written in the console like any other message. A player who loses the permission writes in the normal chat again.

## /helpop

The message goes to the players with `hawn.helpop.receive` and to the console, with a sound. The colours and the placeholders typed by the player are not read. The player is told when nobody of the staff is there (with MySQL, the message is always said to be sent: somebody may read it on another lobby).

A [muted](moderation.md#mute) player can still ask for help. To stop that, add `helpop` to `Mute.Blocked-Commands` in `Moderation/Moderation.yml`.

```yaml
HelpOp:
  Delay-Seconds: 30                 # between two messages of a player
  Sound: BLOCK_NOTE_BLOCK_PLING     # empty: no sound
```

## Between the lobbies

With [MySQL](database.md), the staff chat and `/helpop` also reach the staff of the other servers on the same database, in about two seconds, whatever the proxy. The name of the server where it was written is shown:

```yaml
Network:
  Enable: true
  Server-Name: 'Lobby-1'     # empty: the port of the server
  Interval-Seconds: 2
```

The messages are kept for about an hour in the table `hawn_staff_messages`, then removed. A server that starts doesn't show the ones written before. Without MySQL, they stay on their server.

## Messages

`Staff-Tools` in `Messages/<language>/Messages.yml`, in the seven languages. `Staff-Tools.StaffChat.Format` and `Staff-Tools.HelpOp.Format` are the lines of the chat: `%name%` is who writes, `%at%` the other server (nothing on the same one) and `%message%` the message.
