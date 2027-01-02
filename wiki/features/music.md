---
description: >-
  Music in the lobby: a radio for everybody, the songs a player chooses, your own
  .nbs files and the music discs, without another plugin.
tagTitle: Lobby music plugin for Minecraft (.nbs songs, radio, jukebox)
---

# Music

Since Hawn 1.9.0. `/music` opens a jukebox: a radio, the songs of the server and the music discs of the game. Nothing else to install: no NoteBlockAPI, no resource pack.

| Command | Permission | What it does |
| ------- | ---------- | ------------ |
| `/music` | `hawn.command.music` | The menu. |
| `/music radio` | `hawn.command.music` | The radio: the same song at the same time for everybody who listens. |
| `/music shuffle` | `hawn.command.music` | One song after the other, only for this player. |
| `/music random` | `hawn.command.music` | One song at random. |
| `/music play <song>` | `hawn.command.music` | One song. |
| `/music skip` | `hawn.command.music` | The next song. On the radio: `hawn.command.music.radio`, because everybody hears it. |
| `/music volume <0-100>` | `hawn.command.music` | The volume of this player. |
| `/music stop` | `hawn.command.music` | Silence. |
| `/music play <song> <player>` · `/music stop <player>` | `hawn.command.music.others` | For another player, also from the console. |

Each player keeps their volume, and the radio, the shuffle or the silence they chose, for their next visits. With MySQL, on every lobby.

## Your songs

Put your `.nbs` files in `Music/Songs/`, then `/hawn reload`. They are the files of [Note Block Studio](https://noteblock.studio/), old and new formats. Hawn follows the layers, their volume, the stereo, the fine tuning and the changes of tempo.

Hawn comes with six short arrangements of melodies in the public domain: *Ode to Joy*, *Für Elise*, *Canon in D*, *Greensleeves*, *In the Hall of the Mountain King* and *Gymnopédie*. Delete the ones you don't want, they don't come back.

{% hint style="info" %}
The `.nbs` of a known song is often under copyright, like the song. Use the ones you have the right to play.
{% endhint %}

The word of a song in the commands is the name of its file, in small letters, with `-` for the spaces. The discs are `disc-cat`, `disc-pigstep`... Hawn takes the ones that your version of Minecraft has.

## Music/Music.yml

```yaml
Music:
  Enable: true
  Disabled-Worlds: []
  Volume: 60                    # for the players who didn't choose theirs
  Sound-Category: RECORDS       # follows "Jukebox/Note Blocks" of their options
  Stereo: true
  Now-Playing: ACTIONBAR        # or CHAT, NONE
  On-Join:
    Play: NONE                  # RADIO, SHUFFLE, RANDOM or a song
    Delay: 40
    Keep-Choice: true
  Radio:
    Enable: true
    Shuffle: true
    Songs: []                   # only these ones. Empty: all, except the ones with a permission
  Discs: true
  Menu:
    Show-Locked: true
  Songs:
    ode-to-joy:
      Name: '&eOde to Joy'
      Author: Ludwig van Beethoven
      Permission: false         # true: hawn.music.song.ode-to-joy
```

By default, nothing plays when a player joins: `On-Join.Play: RADIO` starts the radio for everybody.

### A song of your resource pack

A song can also be a sound of a resource pack, with its length in seconds:

```yaml
  Songs:
    my-song:
      Name: '&bMy song'
      Sound: 'mypack:music.lobby'
      Seconds: 145
```

## Shortcuts

A new installation has two of them: a jukebox in the hotbar and a button in the [profile menu](menus.md). Your files of before are not changed. To add the item, in `CustomJoinItem/General.yml`, under `Custom-Join-Item.Items.Inventory.Items`:

```yaml
        Music:
          Material: JUKEBOX
          Slot: 5                      # a free slot
          Title: '{lang_text.music-item}'
          Lore:
          - '{lang_text.music-item-lore}'
          Command-List:
          - '[music]'
```

To add the button, in `Menus/profile.yml`, under `Items`:

```yaml
  music:
    Slot: 13                           # a free slot
    Material: JUKEBOX
    Name: '{lang_text.music-item}'
    Lore:
    - '{lang_text.music-item-lore}'
    Actions:
    - '[music]'
```

Then `/hawn reload`. Both can also be added [in the game](editor.md).

The [action](../basics/actions.md#music) `[music]` also works in a menu, for an NPC, a portal...

## Bedrock players

They get a [form](windows.md#bedrock-players) in place of the chest.

## A song is not in the list

A file that can't be read is named in the console with the reason, and the others work. A song needs at least one note.
