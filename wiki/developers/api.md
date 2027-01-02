---
description: >-
  The API of Hawn for the other plugins: spawns, warps, menus, music, your own
  actions and six events.
tagTitle: Hawn developer API (Java, Bukkit)
---

# Developer API

Since Hawn 1.9.0. The API is in the jar of Hawn, and alone in the small module `hawn-api` to compile against. Java 8, Bukkit 1.16.5 and newer.

## Dependency

With [JitPack](https://jitpack.io/#DianoxDragon/Hawn), in Gradle:

```kotlin
repositories {
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.github.DianoxDragon:Hawn:<version>")
}
```

`<version>` is a tag of the [repository](https://github.com/DianoxDragon/Hawn) or the first ten characters of a commit, from 1.9.0. Only the API is in it, not the plugin. Never put the API in your own jar: it is already in Hawn.

In your `plugin.yml`:

```yaml
depend: [Hawn]        # or softdepend, with HawnAPI.isAvailable()
```

## Using it

```java
HawnAPI hawn = HawnAPI.get();

hawn.openMenu(player, "servers");
hawn.teleportToSpawn(player, "vip");
hawn.runAction(player, "[send-title]: &aHello //n &7%player%");
hawn.playSong(player, "ode-to-joy");
```

| Methods | |
| ------- | - |
| `getSpawns()`, `getSpawn(name)`, `teleportToSpawn(player, name)` | The spawns |
| `getWarps()`, `getWarp(name)`, `teleportToWarp(player, name)` | The warps |
| `getMenus()`, `openMenu(player, name)` | The menus of `Menus/`, with their permission and their worlds |
| `runAction(player, line)` | A line as in the files: an [action](../basics/actions.md) or a message |
| `registerAction(plugin, name, action)` | Your own action, see below |
| `getLanguage(player)` | `fr_FR`, `en_US`... |
| `isAfk`, `isInPvPMode`, `isInParkour`, `isVanished` | The state of a player |
| `getSongs()`, `playSong(player, song)`, `stopMusic(player)` | The music |
| `getVersion()` | The version of Hawn |

Call the methods with a player on the main thread, or on the thread of this player on Folia.

## Your own actions

```java
hawn.registerAction(this, "coins", (player, value) -> economy.give(player, Integer.parseInt(value)));
```

`[coins]: 100` now works in the menus, the join items, the NPCs, the portals, the parkours... The placeholders of the value are already replaced. The name takes letters, numbers, `-` and `_`. The name of an action of Hawn, or of another plugin, is refused with an `IllegalArgumentException`. The action goes away with your plugin.

## Events

In `fr.dianox.hawn.api.event`. Each one has `getPlayer()`.

| Event | When | |
| ----- | ---- | - |
| `HawnMenuOpenEvent` | A menu of `Menus/` is about to open: `getMenu()` | Can be cancelled |
| `HawnTeleportEvent` | Hawn is about to teleport a player to a spawn or a warp: `getType()`, `getName()`, `getTo()`, `setTo(...)` | Can be cancelled |
| `HawnAfkEvent` | A player is away, or back: `isAfk()` | |
| `HawnPvPModeEvent` | A player enters or leaves the PvP mode: `isFighting()` | |
| `HawnParkourFinishEvent` | A player finished a parkour: `getParkour()`, `getMillis()` | |
| `HawnRulesAcceptEvent` | A player accepted the rules: `getVersion()` | |

On Folia, an event is called on the thread of its player, and `isAsynchronous()` says so.

Something is missing? [Open an issue](https://github.com/DianoxDragon/Hawn/issues).
