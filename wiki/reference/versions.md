---
description: >-
  Which version of Hawn runs on which version of Minecraft, server software and
  Java, since Hawn 1.0.0 BETA.
tagTitle: Lobby plugin versions for Minecraft 1.8 to 26.4
---

# Minecraft versions

Since Hawn 1.2, a single jar runs on every supported version of Minecraft: take the latest Hawn, whatever your version is (1.16.5 or newer).

## Hawn × Minecraft

| Minecraft          | Hawn 1.0.0 → 1.0.5 | Hawn 1.0.6 → 1.1.6 | Hawn 1.2 → 1.5.7 | Hawn 1.6.0 → 1.7.0 | Hawn 1.7.1 → 1.9.0 |
| ------------------ | :----------------: | :----------------: | :--------------: | :----------------: | :----------------: |
| 1.8 → 1.12.2       | ✅                 | ✅                 | ❌               | ❌                 | ❌                 |
| 1.13 → 1.15.2      | ✅                 | ✅                 | ❌               | ❌                 | ❌                 |
| 1.16 → 1.16.4      | —                  | ✅                 | ❌               | ❌                 | ❌                 |
| 1.16.5             | —                  | —                  | ✅               | ✅                 | ✅                 |
| 1.17 → 1.20.6      | —                  | —                  | ✅               | ✅                 | ✅                 |
| 1.21 → 1.21.11     | —                  | —                  | ✅               | ✅                 | ✅                 |
| 26.1 → 26.3        | —                  | —                  | ✅               | ✅                 | ✅                 |
| 26.4 → 26.4.1      | —                  | —                  | ⚠️               | ⚠️                 | ✅                 |

* ✅ Made for this version.
* ⚠️ Runs, with limits (see the notes below).
* ❌ Not supported.
* — This version of Minecraft came out after that version of Hawn.

### Notes

* **Hawn 1.0.0 → 1.1.6** (May → July 2020) aimed at the widest compatibility, from 1.8 to the latest version of the time, with one jar (thanks to [XSeries](https://github.com/CryptoMorin/XSeries) for the materials and sounds of each version). 1.16 joined the list in 1.0.6, a month before it came out. The console message "Not developed for these versions, but it should work" was only a caution. On the versions that came out later (1.17 and newer), Hawn 1.1.x takes the server for a 1.8 server: don't use it there.
* **Hawn 1.2** (October 2026) restarted from the Bukkit API: 1.16.5 → 1.21.x and 26.x with one jar, and no more 1.8 → 1.16.4. For these old versions, Hawn 1.1.x is the last one.
* **26.4 before Hawn 1.7.1**: Hawn runs, but the blocks and items of 26.x (poplar, cushions, packed ice bricks...) and the `FREEZING` effect are not recognised in its files: they become a `BARRIER` and `HUNGER`. Since 1.7.1 Hawn reads them from the server. See [Values](values.md#materials).

## Server software

| Server                       | Since Hawn | Notes |
| ---------------------------- | ---------- | ----- |
| Spigot                       | 1.0.0      | |
| Paper                        | 1.0.0      | Since 1.4, the chat goes through the chat event of Paper (1.19.1+), and the join checks through its connection event (1.21.7+). |
| Purpur                       | 1.6.0      | Tested like Paper (it runs as Paper). |
| Folia                        | 1.6.0      | Every task runs on the thread of its region. The world manager is off. See [Installation](../getting-started/installation.md#requirements). |
| Behind BungeeCord / Velocity | 1.0.0      | Server selector and player counts, tested behind Velocity since 1.5.4. See [BungeeCord / Velocity](../integrations/bungeecord.md). |

Other forks of Spigot and Paper run Hawn too, but they are not tested.

## Java

Hawn runs on Java 8 and newer, on every version: use the Java your server needs (8 for 1.16.5, 16 for 1.17, 17 for 1.18 → 1.20.4, 21 for 1.20.5 → 1.21.x, 25 for 26.x).

## Tested versions

Each version of Hawn is tested before it comes out, with bots. The details are in the [changelog](../help/changelog.md), under **Tested**.

| Hawn          | Tested on |
| ------------- | --------- |
| 1.9.0         | Spigot and Paper 26.4.1, Folia 26.3 and Paper 1.16.5 (Java 8), all with bots |
| 1.8.1         | Spigot and Paper 26.4.1, Folia 26.3 and Paper 1.16.5 (Java 8), all with bots; MySQL with two servers; with EssentialsX |
| 1.8.0         | Spigot and Paper 26.4, Folia 26.3 and Paper 1.16.5 (Java 8), all with bots, and a real client of 26.4; MySQL with three servers; behind Velocity |
| 1.7.2         | Spigot and Paper 26.4, Folia 26.3 and Paper 1.16.5 (Java 8), all with bots |
| 1.7.1         | Paper 1.16.5 (Java 8) and Spigot 26.3 with bots; Spigot 26.4 and Paper 26.4 from the console (no bot for 26.4 yet) |
| 1.7.0         | Paper 26.3 and Paper 1.16.5 (Java 8) |
| 1.6.1 → 1.6.2 | Spigot and Paper 26.3 (with EssentialsX for 1.6.1), Paper 1.16.5 (Java 8) |
| 1.6.0         | Spigot, Paper, Purpur and Folia 26.3; the update from older versions on Paper 1.16.5 (Java 8), 1.18.2 and 1.20.1 |
| 1.5.4 → 1.5.7 | Spigot and Paper 26.3, behind Velocity |
| 1.2 → 1.5.3   | Spigot and Paper |
