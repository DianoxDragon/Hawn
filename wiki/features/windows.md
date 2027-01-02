---
description: >-
  Dialogs of Minecraft 1.21.6+, forms for the Bedrock players of Geyser and
  Floodgate, a confirmation before an action, and rules to accept.
tagTitle: Dialogs, Bedrock forms and rules for a Minecraft lobby
---

# Dialogs, forms and rules

Since Hawn 1.9.0. The same menu can be a chest, a dialog of the game or a form of Bedrock: Hawn chooses what the game of each player can show.

| The player | What they see |
| ---------- | ------------- |
| Bedrock, through Geyser and [Floodgate](https://geysermc.org/) | A form with buttons, for every menu |
| Java 1.21.6 or newer | A dialog for the menus with `Type: DIALOG`, the confirmations and the rules. A chest for the other menus |
| Java before 1.21.6, or a server before 1.21.6 (1.21.7 on Paper) | A chest |

With ViaVersion on the server, a player with an older game gets the chest.

## A menu as a dialog

In a file of [`Menus/`](menus.md):

```yaml
Title: '&bWelcome'
Type: DIALOG
Text:                          # above the buttons
- '&7Where do you want to go?'
Columns: 2                     # buttons side by side
Open:
  Commands: [where]
Items:
  survival:
    Name: '&aSurvival'
    Lore:
    - '&7Shown with the mouse on the button'
    Actions:
    - '[bungee]: survival'
  shop:
    Name: '&eShop'
    Actions:
    - '[confirm[Go to the shop?]]: [warp]: shop'
```

The items are the buttons, in their order. A `Slot` is not needed, but the players who get a chest see the items there. The conditions, the placeholders and the actions are those of the other menus. The [editor](editor.md) changes a menu from a chest to a dialog in one click, then shows two more options: the text and the columns. An item with actions is a button, an item without any is a line of text, and an item without a name is not shown.

## Bedrock players

With Floodgate on the server, the menus of `Menus/`, `/cosmetics` and `/music` are forms: big buttons, easy with a finger or a controller. There is nothing to write.

Each button has the picture of its item, found from its `Material`. A few items have none in Bedrock (the shield, the heads of mobs, the blocks that move such as magma), and an item with an `Item-Model` or a `Custom-Model-Data` keeps its button without a picture: give it a `Bedrock-Image`.

| Option | What it does |
| ------ | ------------ |
| `Bedrock-Form: false` in a menu | This menu stays a chest for them. |
| `Bedrock-Image: <address>` in an item | Another picture on its button (the address of a `.png`, or a texture of the game: `textures/items/diamond`), or `none`. |
| `Bedrock.Images: false` in `Windows.yml` | No picture, except the ones of `Bedrock-Image`. |
| `Bedrock.Forms: false` in `Windows.yml` | No form at all. |

## A confirmation

`[confirm[<question>]]: <action>` asks "yes or no" before an action, everywhere actions work:

```yaml
- '[confirm[&cLeave the parkour? //n &7Your time is lost]]: [command-player]: parkour quit'
```

`//n` separates the question and the text under it.

## Rules to accept

Off by default. With `Rules.Enable: true`, a new player reads the rules and accepts them. Until then, they can't talk, click or use a command, except the ones to log in (`/login`, `/register`...).

```yaml
# Windows.yml
Bedrock:
  Forms: true
  Images: true
Dialogs:
  Enable: true
Rules:
  Enable: false
  Version: 1                   # another number: everybody accepts them again
  Title: '{lang_text.rules-title}'
  Text:
  - '{lang_text.rules-1}'
  - '{lang_text.rules-2}'
  - '{lang_text.rules-3}'
  - ''
  - '{lang_text.rules-4}'
  Delay: 20
  Accept-Actions: []
  Refuse-Kick: true            # false: they are asked again
  Refuse-Actions: []
```

Write your own lines, or change `rules-1`, `rules-2`... in `Translations/`, to have them in the language of each player. The [action](../basics/actions.md) `[rules]` shows them again, for a `/rules` or a button. With MySQL, they are accepted once for every lobby.
