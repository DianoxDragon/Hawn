---
description: >-
  Automatic announcements at regular intervals, in the chat, as titles, in the
  action bar, in a boss bar and as toasts.
---

# Auto broadcast

Hawn has five independent auto broadcasts, all configured in `AutoBroadcast.yml`:

| Section      | Shows the messages...  | Permission (when `Use-Permission-To-Get-Messages: true`) |
| ------------ | ---------------------- | -------------------------------------------------------- |
| `Messages`   | in the chat            | `hawn.get.autobroadcast`                                 |
| `Titles`     | as titles              | `hawn.get.autobroadcast_titles`                          |
| `Action-Bar` | in the action bar      | `hawn.get.autobroadcast_ab`                              |
| `BossBar`    | in a boss bar          | `hawn.get.autobroadcastbb`                               |
| `Toasts`     | as toasts (since 1.7.2) | `hawn.get.autobroadcast_toasts`                         |

Players can hide all of them with [`/option autobc`](player-options.md).

For an announcement right now, see [Announcements](announcements.md). At a fixed time (every day at 21:00), see [Schedules](schedules.md).

## Common options

Each section starts with the same options:

```yaml
Config:
  Messages:
    Enable: true
    Random: false                          # true = random order, false = in the file order
    Interval: 600                          # ticks between two messages (20 ticks = 1 s)
    Use-Permission-To-Get-Messages: false
    World:
      All_World: false
      Worlds:
      - world
```

`/hawn reload` applies the changes of `AutoBroadcast.yml` (a section turned on or off, new messages, a new interval) without a restart.

In a new configuration, the chat messages are on and the titles, the action bar, the boss bar and the toasts are off.

## Chat messages

```yaml
  Messages:
    Enable: true
    Random: false
    Interval: 600
    Broadcast-To-Console: false
    Use-Permission-To-Get-Messages: false
    Custom-Header-Footer:
      Header:
        Enable: true
        messages:
        - ''
        - '°·..·°¯°·._.·  &e&lANNOUNCEMENT&r ·._.·°¯°·..·°'
        - ''
      Footer:
        Enable: true
        messages:
        - ''
    Options:
      Auto-Center: true                    # centre every line
    World: ...
    messages:
      welcome:
        message:
        - '&7Welcome on &6&lYour Server&7! Type &e/help &7to see what you can do'
      vote:
        message:
        - '&eVote for the server!'
        - 'json:{"text":"§6§l[CLICK HERE]","clickEvent":{"action":"open_url","value":"https://example.com/vote"}}'
        - '[sounds]: ENTITY_EXPERIENCE_ORB_PICKUP'
      discord:
        message:
        - '&7Join our Discord: &ediscord.gg/yourserver'
        Sound: BLOCK_NOTE_BLOCK_PLING        # optional, since Hawn 1.5.2
      nethermessage:
        message:
        - You are in the nether
        world_list:                        # optional: only for players in these worlds
        - world_nether
```

* Each entry of `messages` is one announcement, with any key name.
* The header and footer are added around every announcement with a text. Since 1.7.2, an announcement made of actions only (`[bossbar]`, `[toast]`, `[title]`...) has none.
* Each line supports colours, placeholders, JSON, `<perm>`, `<world>` and [actions](../basics/actions.md) like `[sounds]:`, `[bossbar]:` or `[toast]:`.
* `Sound` (since Hawn 1.5.2): a sound played with this announcement, like the titles, the action bar and the boss bar.
* `world_list` sends this announcement only to players in one of the listed worlds. The whole name counts: `world` is not `world_nether`. A `*` stands for any text: `world*` is `world`, `world_nether` and `world_the_end`. (Before Hawn 1.4.6, a part of the name was enough: write `world*` to keep that.)

## Titles

```yaml
  Titles:
    Enable: false
    Random: false
    Interval: 1200
    Use-Permission-To-Get-Messages: false
    Options-Default:
      FadeIn: 20
      Stay: 30
      FadeOut: 20
    World: ...
    messages:
      default:
        Title:
          Message: '&e&lANNOUNCEMENT'
        SubTitle:
          Message: '&7This plugin is full of possibilities'
      custom:
        FadeIn: 20                         # overrides Options-Default
        Stay: 150
        FadeOut: 20
        Sound: ENTITY_PLAYER_LEVELUP       # optional
        Title:
          Message: '&c&lANNOUNCEMENT'
        SubTitle:
          Message: '&7You can manage options on your title %player%'
      only-subtitle:
        SubTitle:
          Message: '&7Only a subtitle'
```

`Title` and `SubTitle` are both optional.

## Action bar

```yaml
  Action-Bar:
    Enable: false
    Random: false
    Interval: 600
    Use-Permission-To-Get-Messages: false
    Options-Default:
      Time-Stay: 120                       # ticks on screen
    World: ...
    messages:
      default:
        Message: '&eDefault Action-Bar &7(autobroadcast)'
      custom:
        Time-Stay: 60
        Sound: BLOCK_NOTE_BLOCK_PLING      # optional
        Message: '&6custom Action-Bar &7(autobroadcast)'
```

## Boss bar

```yaml
  BossBar:
    Enable: false
    Random: false
    Interval: 600
    Use-Permission-To-Get-Messages: false
    Options-Default:
      Color: PURPLE
      Style: SOLID
      Progress: 0.7
    World: ...
    messages:
      welcome:
        Message: '&7Welcome on &6&lYour Server&7, &e%player%'
      event:
        Message: '&b&lEvent &7in progress: join it with &e/warp event'
        Color: BLUE
        Style: SEGMENTED_20
        Progress: 1.0
        Sound: BLOCK_NOTE_BLOCK_BELL       # optional
```

The boss bar stays until the next message replaces it. Colours, styles and progress values: see [Values](../reference/values.md#boss-bar).

{% hint style="info" %}
The join boss bar of `Events/OnJoin.yml` and the auto broadcast boss bar use the same bar: if you enable both, the auto broadcast replaces the join bar.
{% endhint %}

## Toasts

Since Hawn 1.7.2. They need the plugin PacketEvents, see [Toast](announcements.md#toast).

```yaml
  Toasts:
    Enable: false
    Random: false
    Interval: 2400
    Use-Permission-To-Get-Messages: false
    Options-Default:
      Icon: PAPER                          # a material, head:<player> or nexo:<id>
      Frame: TASK                          # TASK, GOAL or CHALLENGE
    World: ...
    messages:
      discord:
        Message: '&7Join our Discord: &ediscord.gg/yourserver'
      vote:
        Message: '&7Vote for the server: &eyourserver.net/vote'
        Icon: DIAMOND                      # overrides Options-Default
        Frame: GOAL
        Sound: BLOCK_NOTE_BLOCK_PLING      # optional
```
