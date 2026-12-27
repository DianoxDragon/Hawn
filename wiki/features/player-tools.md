---
description: >-
  /afk and automatic AFK, private messages and /ignore, the time played, when a
  player was last seen, and the time and weather that each player chooses.
---

# Player tools

Since Hawn 1.8.1. Eight commands for the players of the lobby, in one file: `Commands/Player-Tools.yml`. Each one has its section with `Enable`, `Disable-Message` and `DISABLE_THE_COMMAND_COMPLETELY`, like the [other commands](../basics/commands-management.md).

| Command | Permission | Description |
| ------- | ---------- | ----------- |
| `/afk` | `hawn.command.afk` | Away from your keyboard, or back |
| `/msg <player> <message>` · `/tell` · `/w` | none (see [below](#private-messages)) | A private message |
| `/reply <message>` · `/r` | none | Answers the last private message |
| `/ignore [player]` | none | Hides the messages of a player, or shows them again. Alone: the list |
| `/playtime [player]` | `hawn.command.playtime`, `hawn.command.playtime.other` | The time played |
| `/seen <player>` | `hawn.command.seen` | When a player was last here |
| `/ptime <time>` · `/option time <time>` | `hawn.command.ptime` · `hawn.command.optionplayer.time` | The time of the day that you see |
| `/pweather <weather>` · `/option weather <weather>` | `hawn.command.pweather` · `hawn.command.optionplayer.weather` | The weather that you see |

{% hint style="info" %}
**You already have EssentialsX or another plugin with these commands?** They are [left to it](../basics/commands-management.md#commands-that-another-plugin-also-has), and Hawn's automatic AFK stays off so that nobody is told twice. `/option time` and `/option weather` always belong to Hawn.
{% endhint %}

## AFK

A player types `/afk`, or does nothing for 10 minutes. Moving, looking around, talking, a command, a click or another item in the hand brings them back.

```yaml
Afk:
  Enable: true
  Announce: false              # true: everybody is told when a player goes away and comes back
  Show-In-Tab-List: true       # [AFK] after the name, with the ranks of Hawn
  Auto:
    Enable: true
    After-Seconds: 600
  Actions: []                  # when a player goes away
  Back-Actions: []             # when they come back
  Long:
    Enable: false
    After-Seconds: 1800        # since the last thing the player did
    Bypass-With-Permission: true
    Actions:
    - '[spawn]: lobby'
```

* **`Long`** frees the lobby: after a longer time, its [actions](../basics/actions.md) run once. Send the player back to a spawn (`[spawn]: lobby`) or to another server (`[bungee]: afk`). With `Bypass-With-Permission: true`, the players with `hawn.afk.bypass` stay where they are.
* **`Show-In-Tab-List`** needs the [ranks](ranks.md). The text is `Player-Tools.Afk.Tag` in `Messages/<language>/Messages.yml`. Anywhere else (tab list, chat, hologram), use `%player_afk_tag%`.
* Nobody goes AFK by themselves during a fight in the [PvP mode](pvp-mode.md).

## Private messages

`/msg` replaces the one of the game: it speaks the language of each player, `/reply` answers without the name, and a player can ignore another.

```yaml
Msg:
  Enable: true
  Use-Permission: false        # true: hawn.command.msg, .reply and .ignore are needed
  Chat-Rules: true             # the rules of the chat also work here
  Sound: ENTITY_EXPERIENCE_ORB_PICKUP
Ignore:
  Enable: true
  Hide-Chat: true              # the chat of an ignored player is hidden too
```

* **Open to everybody by default**, like the `/msg` of the game. If you closed the one of the game with `minecraft.command.msg` set to `false`, the one of Hawn is closed too.
* **`Chat-Rules`**: the [anti-advertising](chat.md#anti-advertising), the [anti-swear](chat.md#anti-swear), the colours and the emojis of the chat, with the same permissions.
* A [muted](moderation.md) player can't use them, a [vanished](admin-tools.md#vanish) player is not found, and a player who is AFK is announced as such to who writes to them.
* **`/ignore`** hides the private messages and the chat of a player, 100 players at most. The players with `hawn.ignore.exempt` (your staff) can't be ignored. The list follows the player on every lobby with MySQL.
* The messages reach the players of **the same server** only.
* The one of the game stays at `/minecraft:msg`, and doesn't know `/ignore`. To close it: `Msg.Use-Permission: true`, your players get `hawn.command.msg`, `hawn.command.reply` and `hawn.command.ignore`, and `minecraft.command.msg` is set to `false`.

## Time played and last seen

`/playtime` starts from the statistic of the game: the hours played before Hawn 1.8.1 count. With `Playtime.Count-Afk: false`, the time spent AFK is not added.

`/seen <player>` says since when a player is here, or when they left. With [MySQL](database.md), the time played is the one of every lobby together, and `/seen` also says on which server the player is or was (`Server-Name` in `Commands/Staff-Tools.yml`, see [Staff tools](staff-tools.md#between-the-lobbies)). A vanished player shows as away.

## Time and weather of a player

Only the player sees them, the world doesn't change.

| | Values |
| --- | --- |
| Time | `day`, `noon`, `sunset`, `night`, `midnight`, `sunrise`, an hour (`20:30`, `8h`), ticks (`14500`), `reset` |
| Weather | `sun`, `rain`, `reset` |

The choice comes back at the next join; `Sky.Keep: false` forgets it when the player leaves. The time chosen stands still.

### The menu of the sky

`Menus/sky.yml` shows every choice, with the current one highlighted. It opens with `/option time` or `/option weather` alone, with `[menu]: sky` from an item or an NPC, and with the sunflower of the [profile menu](menus.md) in the new installations. To add this button to a `Menus/profile.yml` of before, under `Items`:

```yaml
  sky:
    Slot: 33                           # a free slot
    Material: SUNFLOWER
    Name: '{lang_text.sky}'
    Lore:
    - '{lang_text.sky-time}%player_time_name%'
    - '{lang_text.sky-weather}%player_weather_name%'
    - '{lang_text.sky-lore}'
    Update: true
    Actions:
    - '[menu]: sky'
```

A choice needs `hawn.command.optionplayer.main` with `hawn.command.optionplayer.time` or `hawn.command.optionplayer.weather`. The names (`☀ Day`, `☂ Rain`...) are texts of each [language](../help/translating.md): `sky-day`, `sky-rain`... The file is written once, also on the servers that had their menus before 1.8.1: if you delete it, it stays deleted.

## Placeholders

| Placeholder | Value |
| ----------- | ----- |
| `%player_afk%` · `%player_afk_state%` | Away or not: yes or no in the language of the player, or `on` / `off` for the conditions |
| `%player_afk_tag%` | The tag, for example ` [AFK]`, empty when the player is here |
| `%player_afk_time%` | Since when they are away, empty when they are here |
| `%afk_players%` | How many players are away |
| `%player_playtime%` · `%player_playtime_hours%` | The time played, as a text or in full hours |
| `%player_time_name%` · `%player_weather_name%` | What the player chose, in their language: `☀ Day`, `20:30`, `☂ Rain`, `Like the world` |
| `%player_time_choice%` · `%player_weather_choice%` | The same for the conditions: `day`, `14500`, `rain`, `server` without a choice |

## Where it is stored

In the [data of the player](database.md): in YAML, or in the MySQL tables `hawn_players` (time played, last seen), `player_option_sky` and `player_ignore`.
