---
description: >-
  Change the menus and the join items of the lobby in the game, with clicks: no
  file to open, no YAML to write.
tagTitle: In-game menu editor for a Minecraft lobby
---

# Editor in the game

Since Hawn 1.9.0. The menus of `Menus/` and the join items can be changed in the game. The files stay the reference: the editor writes in them, keeps your comments, and you can still open them.

| Command | Permission | What it does |
| ------- | ---------- | ------------ |
| `/hawn menu edit` | `hawn.admin.command.menu.edit` | The list of the menus, with a button for a new one. |
| `/hawn menu edit <menu>` | `hawn.admin.command.menu.edit` | Opens one menu to change it. |
| `/hawn items` · `/hawn joinitems` | `hawn.admin.command.items` | The [join items](custom-join-items.md): the hotbar, the inventory and the armour. |

{% hint style="warning" %}
Give these two permissions to people you trust only: an item can run a command of the console.
{% endhint %}

## Changing a menu

The menu opens as it is, with every item in its place.

| Click | What it does |
| ----- | ------------ |
| Left click on an item | Opens its page. |
| Right click on an item | Moves it: click the new slot. Two items can change places. |
| Shift + left click on an item | Copies it. |
| Click on an item of your inventory | Adds it to the menu: click its slot. |
| Click beside the window | The options of the menu: title, rows, commands, permission, worlds, empty slots... |

The page of an item has its material, name, lore, amount, glow, model, [conditions](menus.md#conditions) and [actions](../basics/actions.md). The actions are chosen in a list (open a menu, send to a server, warp, command, message, sound...), and Hawn asks only what is missing. A text is written in the chat, `cancel` changes nothing.

"See it as a player" opens the menu for real, with your permissions.

### A slot that is taken, a menu that is full

* **Moving** an item to a slot that is taken: the two items change places.
* **Adding or copying** an item to a slot that is taken: Hawn asks. "Replace" puts the new item in the place of the old one. "Share the slot" keeps both, for items that different players see: give them different [conditions](menus.md#conditions), because a player sees only one of them.
* **Every slot is taken**: add a row in the options of the menu. Six rows is the most in Minecraft: after that, make a second menu and open it with the action `[menu]: <name>`.
* **A menu of six rows** has no room for the buttons of the editor. Click beside the window: everything is in the options, a new item too.

## Changing the join items

`/hawn items` shows the hotbar and the inventory. The clicks are the same. The players of the lobby get the change at once, without a new join.

## Nothing is lost

* Every change is saved at once. There is no button to save.
* The comments, the order and the other lines of the file don't move: only the changed line is written.
* Before the first change, then every 30 minutes at most, a copy of the file goes to `StockageInfo/Backups/`. The last 10 of each file are kept. To go back, copy one over the file and type `/hawn reload`.
* A file with a YAML mistake is never written: the editor says so, and leaves it as it is.

The editor speaks the seven languages of Hawn. A text can be replaced with the key `editor.<key>` in `Translations/<language>.yml`.
