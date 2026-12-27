---
description: Areas that run actions when a player walks into them, to send players to a server, a warp or a menu.
tagTitle: Lobby portals to another server, a warp or a menu
---

# Portals

Since Hawn 1.7, a portal is an area of a world. When a player walks into it, Hawn runs its [actions](../basics/actions.md): send the player to another server with `[bungee]`, to a warp with `[warp]`, open a menu with `[menu]`, run a command... Nothing has to be built: the area can be a frame of obsidian, a door, a hole in a wall or an empty block in the air.

## Create a portal

Select the area with the wand of [WorldEdit](../integrations/hooks.md) (or FastAsyncWorldEdit), or stand on each corner and type `/hawn portal pos1` then `/hawn portal pos2`. Then:

```
/hawn portal create survival [bungee]: survival
```

The action is optional: without it, the portal shows its name in the action bar, and you add its actions after with `addaction`. Every change is saved in `Portals/<name>.yml` at once.

To see the area, its edges are drawn in green particles for a few seconds, to you only: when both corners are set, after `create` and after `info`. A new portal shows `PORTAL` particles to the players, so that they see where it is: change or empty `Particles` in its file.

| Command | What it does |
| ------- | ------------ |
| `/hawn portal pos1` / `pos2` | Sets a corner of the area where you are (when you don't use WorldEdit). |
| `/hawn portal create <name> [action]` | Creates a portal on the selected area. |
| `/hawn portal delete <name>` | Deletes it and its file. |
| `/hawn portal list` | The portals of `Portals/`. |
| `/hawn portal info <name>` | Its area, its size and its actions, numbered, and its edges in particles. |
| `/hawn portal addaction <name> <action>` | Adds an action at the end. |
| `/hawn portal removeaction <name> <number>` | Removes an action (the number of `info`). |
| `/hawn portal fill <name>` | Fills the empty blocks of the area with nether portal (4096 blocks at most). |
| `/hawn portal clear <name>` | Takes the nether portal blocks out of the area. |
| `/hawn portal enable <name>` / `disable <name>` | Turns it on or off: its file is kept. |

`/hawn portals` works too. The permission is `hawn.admin.command.portal`.

## Fill it with nether portal

`/hawn portal fill <name>` puts nether portal blocks in the empty blocks of the area, facing its longest side: a flat area (a wall of 1 block thick) looks like a real portal. Hawn keeps them:

* without an obsidian frame, the game breaks them when a block next to them changes: Hawn puts them back within half a second (only in the empty blocks of the area: a block you put there stays). The portal file keeps `Filled: true` for that, also after a restart;
* they don't lead to the Nether: the actions of the portal run instead, in survival as in creative.

`/hawn portal clear <name>` takes them away, and `/hawn portal delete` too (without the portal, nothing would keep them from leading to the Nether).

## A portal file

```yaml
Enable: true
Cooldown-Seconds: 3
Permission: ''
Particles: PORTAL
Area:
  World: world
  From:
    X: 10
    Y: 64
    Z: -3
  To:
    X: 10
    Y: 66
    Z: -1
Actions:
- '[send-title]: &6Survival//n&7Connecting...'
- '[bungee]: survival'
```

| Option | What it does |
| ------ | ------------ |
| `Enable` | `false` turns the portal off. |
| `Area` | The two corners of the area (blocks included). |
| `Actions` | The [actions](../basics/actions.md) run when a player walks in, in order. `%player%` and the other [placeholders](../reference/placeholders.md) work. |
| `Cooldown-Seconds` | Before the same player can use the portal again. |
| `Permission` | Only the players with this permission use the portal (empty: everyone). |
| `Filled` | `true` after `/hawn portal fill`: the empty blocks of the area are kept filled with nether portal. |
| `Particles` | A particle shown in the area to the players near it: `PORTAL` (for a new portal), `END_ROD`, `HAPPY_VILLAGER`, `FLAME`... Empty: none. |

The actions run once per entry: a player who stays in the area doesn't run them again. A teleport into the area (a warp, an ender pearl) also uses the portal.

## Folia

The portals work on Folia: the actions run on the thread of the player.
