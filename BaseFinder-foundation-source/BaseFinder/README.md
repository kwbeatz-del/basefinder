# BaseFinder

**Target:** Minecraft Java 1.21.11, Fabric client, Java 21.

BaseFinder is intended to help investigate player-built locations by scoring evidence in chunks that the client has actually received. It is a heuristic aid, not proof that a location is a player base.

## Current repository status

This repository is an early foundation and is **not feature-complete or verified to compile**.

### Present in source
- JSON configuration with per-feature flags and scoring weights.
- Local JSON discovery history with asynchronous disk writes.
- A basic evidence scoring model and confidence bands.
- High / very-high alert sound definitions and a configurable alert threshold.
- Native Minecraft keybind registration and master shutdown / resume controls.
- Manual discovery save.

### Not implemented yet
- Automatic terrain and block scanning.
- Structure / player-build heuristics wired to live chunk observations.
- Nether portal detection and portal-pair tracking.
- A usable settings screen for feature switches, weights, alert thresholds, and sound selection.
- A discovery database screen, filters, sorting, notes, and status editing.
- A rendered HUD / radar and on-screen direction/distance indicators.
- Evidence screenshot capture and attachment to discoveries.
- Candidate-seed testing against observed terrain.
- Automated tests and a successful CI build.

The configuration fields for several planned features are preparatory only. A setting existing in JSON does not mean its feature is implemented.

## Seed analysis limits

A client-only mod cannot simply read a multiplayer server's private world seed. BaseFinder can eventually compare **candidate seeds supplied by the user** against terrain features already observed by the client. It must not claim to recover or verify a server seed from insufficient evidence. No server-side access is assumed.

## Build environment

- JDK 21
- Minecraft 1.21.11
- Yarn 1.21.11+build.4
- Fabric Loader 0.18.4
- Fabric API 0.141.4+1.21.11
- Fabric Loom 1.15.5

The repository currently does not include a Gradle wrapper. From this project directory, with a compatible Gradle installation, run:

```bat
gradle wrapper --gradle-version 9.5.1
gradlew.bat build
```

Expected remapped mod JAR: `build\libs\basefinder-0.1.0.jar`.

## Controls currently registered

- F8: emergency shutdown.
- F9: resume.
- F10: toggle the HUD visibility setting (actual HUD rendering is not implemented).
- Right Bracket: placeholder for the settings screen.
- K: save the current player position.
- J: placeholder for the discovery database screen.
- Test Alert Sound: unbound by default; assign it in Options > Controls.

These keybinds are configurable through Minecraft's Controls menu. The in-mod settings screen and custom hotkey editor are not implemented yet.
