---
description: Send the players of the lobby to other servers with BungeeCord or Velocity, and show the player count of your network.
tagTitle: Lobby plugin with BungeeCord and Velocity
---

# BungeeCord / Velocity

Hawn talks to your proxy with the standard `BungeeCord` plugin channel. Nothing has to be installed on the proxy.

* **BungeeCord / Waterfall**: works out of the box.
* **Velocity**: keep `bungee-plugin-message-channel = true` in `velocity.toml` (the default). Checked with Velocity 4.3 since Hawn 1.5.4, and 4.4 with Hawn 1.8.0.

## Send a player to another server

Use the `[bungee]: <server>` [action](../basics/actions.md). `<server>` is the name of the server in your proxy configuration.

```yaml
# CustomJoinItem/General.yml - a compass that sends to the survival server
CompassSurvival:
  Material: COMPASS
  Slot: 0
  Title: '&aSurvival'
  Command-List:
  - '[bungee]: survival'
```

It works in custom commands, join items, signs, join actions...

## Send everybody to another server

Since Hawn 1.8.0, `/sendall <server>` sends every player of the lobby, a few at a time. See [Staff tools](../features/staff-tools.md#sendall).

## The server selector

Since Hawn 1.5, `Menus/servers.yml` is a server selector: one item per server, with its number of players updated while the menu is open, and a click sends the player there. The compass of the [join items](../features/custom-join-items.md) opens it on the new installations (`[menu]: servers`), and `/servers` too. Write the names of your servers (the names of your proxy configuration) in its `[bungee]:` actions and its `%bungee_<server>%`. See [Menus](../features/menus.md).

## Player count

| Placeholder           | Value                                   |
| --------------------- | --------------------------------------- |
| `%bungee_total%`      | Players on the whole network            |
| `%bungee_<server>%`   | Players on one server, e.g. `%bungee_survival%` |

```yaml
# Scoreboard
text:
- '&7Network: &e%bungee_total%'
- '&7Survival: &e%bungee_survival%'
```

The counts are refreshed every 5 seconds. Plugin messages need a player online on the lobby: when the lobby is empty, the values are not updated (and are `0` right after a restart).

## Between several lobbies

To share the player options, the last position and the scoreboard choice between your lobbies, use [MySQL](../features/database.md).
