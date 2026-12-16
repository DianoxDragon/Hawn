---
description: >-
  Announce something to everyone right now: in a title, the action bar, a boss
  bar or a toast, from a command or an action.
---

# Announcements

An announcement you make yourself, when you want. For messages that come back on their own, see [Auto broadcast](autobroadcast.md); for a fixed time, see [Schedules](schedules.md).

| Command                         | Shows the message...                              | File |
| ------------------------------- | ------------------------------------------------- | ---- |
| `/broadcast <message>`          | in the chat                                       | `Commands/Broadcast.yml` |
| `/titleannouncer <message>`     | as a title (`//n` before the subtitle)            | `Commands/TitleAnnouncer.yml` |
| `/actionbarannouncer <message>` | in the action bar                                 | `Commands/ActionBarAnnouncer.yml` |
| `/bossbarannouncer <message>`   | in a boss bar (since 1.7.2)                       | `Commands/Announcements.yml` |
| `/toast <player/all> <message>` | in a toast, at the top right of the screen (since 1.7.2) | `Commands/Announcements.yml` |

## Boss bar

```
/bossbarannouncer &e&lThe event starts in one minute!
/bossbarannouncer color:RED style:SEGMENTED_10 time:60 &cThe server restarts in one minute
/bossbarannouncer stop
```

The options go before the message, in any order. Without them, the bar has the look of the file.

| Option   | Values |
| -------- | ------ |
| `color:` | A [colour](../reference/values.md#boss-bar) of boss bar |
| `style:` | A [style](../reference/values.md#boss-bar): solid, or with notches |
| `time:`  | How long it stays, in **seconds** (one hour at most) |

`/bossbarannouncer stop` removes the announcement from every screen. A new announcement takes the place of the last one. It never removes the boss bar of the [join](join-and-quit.md) or of the [auto broadcast](autobroadcast.md#boss-bar): the two are shown one under the other.

```yaml
BossBarAnnouncer:
  Enable: true
  Disable-Message: true
  DISABLE_THE_COMMAND_COMPLETELY: false
  Bar:
    Color: PURPLE
    Style: SOLID
    Stay: 200                  # in ticks (20 = 1 second)
    Progress: 1.0              # how full the bar is, from 0.0 to 1.0
    Countdown: true            # the bar empties until the end of its time
  Options:
    Sound-For-All-Players:     # for the command only
      Enable: true
      Sound: BLOCK_NOTE_BLOCK_HARP
      Volume: 1
      Pitch: 1
    Write-In-The-Chat-The-Announce: false
```

## Toast

A toast is the little window of the advancements, at the top right of the screen, with your text and your icon. It stays 5 seconds and leaves nothing in the advancements of the player.

```
/toast all &bDouble rewards this weekend
/toast Steve icon:DIAMOND frame:CHALLENGE &bYou won the parkour!
```

| Option   | Values |
| -------- | ------ |
| `icon:`  | A [material](../reference/values.md#materials), `head:<player>` or `nexo:<id>`, like the [menus](menus.md). It must be an item: `WATER` is refused. |
| `frame:` | `TASK`, `GOAL` or `CHALLENGE` |

The frame is also the title above your text. **The game writes it**, in the language of the player, and it can't be changed:

| Frame       | Title in English      |
| ----------- | --------------------- |
| `TASK`      | Advancement Made!     |
| `GOAL`      | Goal Reached!         |
| `CHALLENGE` | Challenge Complete! (in purple, with a sound) |

Keep the text short: one line is shown under the title, a longer text takes the place of the title after a moment.

```yaml
Toast:
  Enable: true
  Disable-Message: true
  DISABLE_THE_COMMAND_COMPLETELY: false
  Look:
    Icon: PAPER
    Frame: TASK
```

{% hint style="info" %}
The toasts need the plugin [PacketEvents](https://modrinth.com/plugin/packetevents) (2.15 or newer for 26.4), like the [holograms](holograms.md) and the [NPCs](npcs.md). Without it, the text is shown in the action bar, and the console says so once.
{% endhint %}

## In the actions

The boss bar and the toast are also [actions](../basics/actions.md#titles-action-bar-boss-bar-and-toast), for the player who runs them: in a menu, an NPC, a portal, a custom command, the join actions...

```yaml
- '[bossbar]: &eWelcome &6%player%'
- '[bossbar[RED,SEGMENTED_10,200]]: &cRed, with notches, 10 seconds'
- '[toast]: &bYour reward is ready'
- '[toast[DIAMOND,CHALLENGE]]: &bParkour finished!'
```

The placeholders are those of each player, in the commands and in the actions. The colours are the `&` codes and `&#RRGGBB`; the MiniMessage tags are not read there.

## Permissions

| Permission                          | What it allows |
| ----------------------------------- | -------------- |
| `hawn.command.titleannouncer`       | `/titleannouncer` |
| `hawn.command.actionbarannouncer`   | `/actionbarannouncer` |
| `hawn.command.bossbarannouncer`     | `/bossbarannouncer` (since 1.7.2) |
| `hawn.command.toast`                | `/toast` (since 1.7.2) |
