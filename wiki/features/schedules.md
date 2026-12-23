---
description: >-
  Run actions at a fixed time: an announcement, a sound or a command every day
  at 21:00.
---

# Schedules

Since Hawn 1.7.2, `Schedules.yml` runs [actions](../basics/actions.md) and commands at fixed times: every day at 21:00, the weekend at 10:00, every hour at half past... For messages that come back every few minutes, see [Auto broadcast](autobroadcast.md).

It is off by default: set `Schedules.Enable: true`, then `/hawn reload`. A new file holds these two examples:

```yaml
Schedules:
  Enable: true
  Timezone: ''                 # empty = the one of the machine, or Europe/Paris, America/New_York...
  List:
    evening-event:             # any name
      Enable: true
      Time:
      - '21:00'
      Days:
      - ALL
      Actions:
      - '[bossbar[YELLOW,SEGMENTED_10,400]]: &e&lThe event of the evening starts now!'
      - '[sound]: ENTITY_PLAYER_LEVELUP 1 1'
      - '%prefix% &7The event of the evening starts now, have fun &e%player%'
      Commands: []
    weekend-reminder:
      Time:
      - '10:00'
      - '18:30'
      Days:
      - SATURDAY
      - SUNDAY
      Actions:
      - '[toast[DIAMOND,GOAL]]: &bDouble rewards all weekend'
```

| Option     | What it does |
| ---------- | ------------ |
| `Enable`   | `false` turns this schedule off |
| `Time`     | One or several times, from `'00:00'` to `'23:59'`. `'*:30'` is every hour, at half past. |
| `Days`     | `ALL` (or nothing), `WEEKDAYS`, `WEEKEND`, or `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY` |
| `Actions`  | Run for **each online player**: messages and [actions](../basics/actions.md), with their placeholders, `<world>` and `<perm>` |
| `Commands` | Run **once** by the console, even when nobody is online, without the `/` |

{% hint style="warning" %}
`Actions` runs once per player. For a message, write the text alone (with `[broadcast]:`, everyone would get it as many times as there are players). A command that must run only once goes in `Commands`. `/hawn debug` shows these mistakes.
{% endhint %}

## A few examples

```yaml
    restart-warning:
      Time: ['04:55']
      Actions:
      - '[bossbar[RED,300]]: &cThe server restarts in 5 minutes'
    restart:                   # a command of the console
      Time: ['05:00']
      Commands:
      - restart
    tournament:                # everybody goes to another server of the network
      Time: ['21:00']
      Days: [FRIDAY]
      Commands:
      - sendall tournament
```

`/sendall` is one of the [staff tools](staff-tools.md#sendall), since Hawn 1.8.0. Before, use the action `[bungee]: tournament`.

## The command

| Command                     | What it does |
| --------------------------- | ------------ |
| `/hawn schedule list`       | The schedules with their next time, and the time and the timezone Hawn reads |
| `/hawn schedule run <name>` | Runs one now, to try it (even when it is off) |

The permission is `hawn.admin.command.schedule`.

## Good to know

* Each time runs once: `/hawn reload` in the same minute doesn't run it again. A schedule whose time passed while the server was off is not caught up.
* When the server freezes over a time, it runs just after (up to 5 minutes late).
* Change of hour: in autumn, the hour that comes twice runs a schedule once. In spring, a time in the hour that doesn't exist is skipped that day.
* A time without quotes (`Time: 21:00`) works too: Hawn writes it back with its quotes.
* A wrong time, day or timezone is written in the console at startup and on `/hawn reload` (when the schedules are on), and in `/hawn debug`.
