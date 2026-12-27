---
description: Lobby NPCs with the skin of a player, a name above them, and actions on a click, such as opening the server selector.
tagTitle: Lobby NPCs with a skin and click actions
---

# NPCs

Since Hawn 1.7, an NPC is a player that stands at a place of the lobby, with a skin and a name above it. Each player near it sees it look at them, and it runs [actions](../basics/actions.md) on a left or a right click: open the server selector, send to a server, give a message...

{% hint style="warning" %}
The NPCs need the plugin [PacketEvents](https://modrinth.com/plugin/packetevents) (2.14 or newer for 26.x, 2.15 for 26.4), like the [holograms](holograms.md). Without it, Hawn writes a warning in the console when `NPCs/` has NPCs, and `/hawn npc` tells you to install it.
{% endhint %}

The NPCs are sent in packets to each player near them: there is no entity on the server (nothing to clean after a crash, nothing that ticks or that a plugin can kill), and every player sees their own name, with their placeholders and their [language](../help/translating.md). They aren't in the tab list.

## Create an NPC

Stand where the NPC must be, looking where it must look, then:

```
/hawn npc create selector &6&lServers//n&7Click me
/hawn npc skin selector Notch
/hawn npc addaction selector right [menu]: selector
```

The NPC wears your skin until you give it another one: `/hawn npc skin` takes the skin of any Minecraft account (Hawn asks Mojang, once). Every change is saved in `NPCs/<name>.yml` at once, and shown to the players near it.

| Command | What it does |
| ------- | ------------ |
| `/hawn npc create <name> [name above]` | Creates an NPC where you are. `//n` separates the lines of the name. |
| `/hawn npc delete <name>` | Deletes it and its file. |
| `/hawn npc list` | The NPCs of `NPCs/`. |
| `/hawn npc info <name>` | Its place, its skin and its actions, numbered. |
| `/hawn npc movehere <name>` | Moves it where you are. |
| `/hawn npc rename <name> <text>` | Changes the name above it (`//n` for several lines). |
| `/hawn npc skin <name> <player>` | Gives it the skin of a player. |
| `/hawn npc addaction <name> <left/right> <action>` | Adds an action to a left or a right click. |
| `/hawn npc removeaction <name> <left/right> <number>` | Removes an action (the number of `info`). |
| `/hawn npc enable <name>` / `disable <name>` | Shows or hides it: its file is kept. |

`/hawn npcs` works too. The permission is `hawn.admin.command.npc`.

## An NPC file

```yaml
Enable: true
Look-At-Players: true
Look-Distance: 8
View-Distance: 48
Refresh: 20
Permission: ''
Location:
  World: world
  X: 0.5
  Y: 64.0
  Z: 5.5
  Yaw: 180.0
  Pitch: 0.0
Name:
- '&6&l{lang_text.npc-selector}'
- '&7%bungee_total% players'
Skin:
  Player: Notch
  Value: ...
  Signature: ...
Actions:
  Left-Click: []
  Right-Click:
  - '[menu]: selector'
```

| Option | What it does |
| ------ | ------------ |
| `Name` | The lines above the NPC: [colours](../basics/message-format.md), [placeholders](../reference/placeholders.md), `{lang_<key>}`. Empty: no name. |
| `Skin.Player` | The player whose skin the NPC wears. `Value` and `Signature` are filled by Hawn: set the player with `/hawn npc skin`. |
| `Look-At-Players` | Each player closer than `Look-Distance` blocks sees it look at them (every player sees their own NPC). `false`: it keeps `Yaw` and `Pitch`. |
| `View-Distance` | The players closer than this (in blocks) see the NPC. |
| `Refresh` | Ticks between two updates of the placeholders of the name (20 = one second). `0`: never updated. |
| `Permission` | Only the players with this permission see the NPC (empty: everyone). |
| `Actions` | The [actions](../basics/actions.md) of a left and of a right click. |

On 1.19.4 and newer, the name is a text display above the NPC; before, each line is an invisible armor stand (6 lines at most).

## Folia

The NPCs work on Folia: the packets are sent from the thread of each player, and the actions run on it.
