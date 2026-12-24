# HiveMind Spelling Bee (Android)

An interactive, voice-synthesized Android Spelling Bee game built with **Kotlin** and **Jetpack Compose**, designed for advanced elementary and middle-school spellers preparing for school, regional, and national spelling bees.

## Features

- **570 Statically Built-In Words**:
  - **2026–2027 Scripps School Spelling Bee Study Lists**:
    - **One Bee (1B)** — 150 words
    - **Two Bee (2B)** — 150 words
    - **Three Bee (3B)** — 150 words
  - **Other Advanced Practice Lists**:
    - **Rising Scholar** (Grades 7–8) — 30 words
    - **Varsity Bee** (Grades 9–10) — 30 words
    - **Regional Champion** (Grades 11–12) — 30 words
    - **National Legend** (Scripps Finals) — 30 words
    - **Adaptive Ladder** — dynamically levels up as streaks grow
- **Native Android Speech Synthesis (`TextToSpeech`)**:
  - Automatically pronounces each word before the speller types.
  - Replay at normal speed or **Slow** (`0.62x`), plus **Definition**, **Use in Sentence**, **Language of Origin**, and **Spell Out** readouts.
  - Configurable speech speed slider and on-device English voice picker.
- **Fun & Fair Bee Mechanics**:
  - **Reveal a Letter** hint button (`💡 Letter Hint`) that reveals the first letter and additional letters up to half the word.
  - Official alternate spelling and diacritic support (e.g., `fertilizer`/`fertiliser`, `glycerin`/`glycerine`, `piñata`/`pinata`, `éclair`/`eclair`).
  - Android keyboard autocorrect and predictive suggestions disabled on the spelling input so the keyboard never spoils the answer.
  - Points, streak multipliers (`1x` → `3x`), Bee Ranks (*Busy Bee* → *Spelling Monarch*), persistent high scores, synthesized audio chimes, animated bee mascot, confetti bursts, letter-by-letter diff tiles, and **Practice Missed Words** rounds.

## Building

Requires JDK 17+ and Android SDK (`compileSdk 35`, `minSdk 26`).

```bash
# Run unit tests
gradle testDebugUnitTest

# Build debug APK
gradle assembleDebug
```

The built APK is output to `app/build/outputs/apk/debug/app-debug.apk`.
