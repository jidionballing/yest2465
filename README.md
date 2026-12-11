# Storybook — NeoForge 1.21.1

Storybook is a customizable visual-novel dialogue mod for Minecraft 1.21.1 / NeoForge 21.1.

## Controls

- **K** — open the visual-novel dialogue.
- **J** — open Storybook Studio, the in-game scene and character editor.
- **Left click** — reveal the current line, then advance; click a response button to choose.
- **Space / Enter** — reveal or advance.
- **Escape** — close the current screen.

## Features

- Typewriter dialogue with randomized-pitch blip sounds.
- Separate advance and choice sound effects.
- Multiple named characters in one scene.
- A default portrait and a per-character expression-to-portrait map.
- Per-line speaker, character assignment, expression, portrait override, and reaction.
- Looping portrait reactions: `bounce`, `shake`, and `pulse`.
- Inline dialogue styling: `<bold>text</bold>`, `<italic>text</italic>`, and `<color=#RRGGBB>text</color>`.
- Branching response choices using zero-based `goto` dialogue indices.
- Customizable colors, text speed, sound frequency/volume/pitch, and portrait animation amount.
- JSON scene files remain available for advanced editing.

## In-game editor

Press **J** to open Storybook Studio.

The editor currently supports:
- Creating and switching between characters.
- Editing character names and default portrait resource locations.
- Assigning a character to a dialogue line.
- Creating, browsing, and deleting dialogue lines.
- Editing speaker names and dialogue text.
- Defining an expression key and its portrait mapping.
- Choosing a portrait reaction (`none`, `bounce`, `shake`, or `pulse`).
- Saving the scene or previewing it immediately.

The editor is intentionally lightweight. Advanced branching choices, scene organization, and global visual settings are still edited in JSON.

## Install / build

1. Install a **Java 21 JDK**.
2. Open the `storybook` folder in IntelliJ IDEA and allow Gradle to import the project.
3. Run the Gradle task **build**.
4. The mod JAR will be in `build/libs/`.
5. Put that JAR in the `mods` folder of a Minecraft **1.21.1 + NeoForge 21.1** instance.

This source project uses ModDevGradle 2.0.150 and NeoForge 21.1.268. The project archive does not include Gradle wrapper scripts or a wrapper JAR, so use IntelliJ's Gradle integration or install Gradle locally and run `gradle build`.

The first Gradle sync downloads Minecraft and NeoForge dependencies. This environment did not have Gradle installed, so this updated source has not been compiled or tested in-game here.

## Files created in-game

After launching once, Storybook creates:

```text
config/storybook/
├── settings.json
└── scenes/
    └── default.json
```

Portrait textures are referenced by resource location. Add them through a resource pack, for example:

```text
resourcepacks/MyStoryAssets/assets/storybook/textures/characters/mallow_idle.png
resourcepacks/MyStoryAssets/assets/storybook/textures/characters/mallow_happy.png
resourcepacks/MyStoryAssets/assets/storybook/textures/characters/pip_idle.png
```

Use IDs without the `.png` suffix, such as `storybook:textures/characters/mallow_idle`.

## Example scene format

```json
{
  "title": "A little hello",
  "characters": [
    {
      "id": "mallow",
      "name": "Mallow",
      "portrait": "storybook:textures/characters/mallow_idle",
      "expressions": {
        "happy": "storybook:textures/characters/mallow_happy",
        "surprised": "storybook:textures/characters/mallow_surprised"
      }
    },
    {
      "id": "pip",
      "name": "Pip",
      "portrait": "storybook:textures/characters/pip_idle"
    }
  ],
  "dialogue": [
    {
      "characterId": "mallow",
      "speaker": "Mallow",
      "text": "Oh! There you are. <bold>I'm glad you made it!</bold>",
      "expression": "happy",
      "reaction": "bounce"
    },
    {
      "characterId": "pip",
      "speaker": "Pip",
      "text": "<color=#E58AA5>Hi there!</color> We saved you a seat.",
      "reaction": "pulse"
    },
    {
      "characterId": "mallow",
      "speaker": "Mallow",
      "text": "Would you like to stay for a while?",
      "reaction": "shake",
      "choices": [
        { "text": "Of course!", "goto": 3 },
        { "text": "Maybe another time.", "goto": 3 }
      ]
    },
    {
      "characterId": "mallow",
      "speaker": "Mallow",
      "text": "Then it's settled. Come back whenever you like!",
      "expression": "happy"
    }
  ]
}
```

`goto` is a zero-based index into the `dialogue` array. An omitted or unknown `characterId` falls back to the first character. A line's explicit `portrait` overrides its character's expression portrait; otherwise the `expression` key is looked up in that character's `expressions` map, then the default portrait is used.

## Settings

`settings.json` is generated on first launch. Important options:

| Setting | Meaning |
|---|---|
| `textSpeedMs` | Approximate delay per character in milliseconds (lower is faster). |
| `typeSoundEvery` | Play a type sound every N non-space characters. |
| `typeVolume` | Type sound volume, 0.0–1.0. |
| `advanceVolume` | Advance sound volume, 0.0–1.0. |
| `typePitchMin`, `typePitchMax` | Random pitch range for type sounds. |
| `typeSound`, `advanceSound` | Enable or disable dialogue sounds. |
| `clickToAdvance` | Allow mouse clicks to advance dialogue. |
| `dimBackground` | Dim the world behind the dialogue. |
| `boxColor`, `borderColor`, `textColor`, `accentColor` | Dialogue panel colors in ARGB integer format. |
| `animatedPortraits` | Enable or disable portrait reactions. |
| `portraitAnimationAmount` | Strength of bounce and shake reactions. |

## Custom sounds

The default typewriter sound is a soft note-block tick; advance and choice sounds use Minecraft's UI click. Override `assets/storybook/sounds.json` in a resource pack to use custom `.ogg` files. The sound event IDs are `storybook:type`, `storybook:advance`, and `storybook:choice`.

## Current limitations

- The editor is an initial practical editor, not yet a full drag-and-drop visual timeline.
- The editor currently creates and edits characters and dialogue lines, but branching choice editing remains in `scenes/default.json`.
- Reactions are simple looping portrait motions; there are no frame-based sprite animations or transition timelines yet.
- Dialogue is client-side and is not synchronized between multiplayer clients.
- Only the first three response choices are drawn on screen.
- No custom character art is bundled; portraits are supplied by the player through a resource pack.
