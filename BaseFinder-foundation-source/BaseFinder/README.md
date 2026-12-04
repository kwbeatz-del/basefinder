# BaseFinder

**Target:** Minecraft Java 1.21.11, Fabric client, Java 21.

BaseFinder scores heuristic evidence in chunks already delivered to the client. It does not prove that a location is a player base.

## Current repository status

The initial live scanner is now present, but the complete feature set is **not finished** and the latest scanner commit is still awaiting CI compilation.

### Implemented in source
- Incremental client chunk scanner using Fabric's client chunk load/unload events.
- Bounded scan queue and two vertical chunk sections processed per client tick.
- Heuristics for crop plots, emitted light, dirt paths, Nether portal blocks, utility blocks, and player-build-like materials.
- Evidence is passed to the suspicion scorer, discovery manager, persistence layer, and high-confidence notifier.
- JSON configuration with per-feature flags and scoring weights.
- Local JSON discovery history with asynchronous disk writes.
- High / very-high alert sounds and configurable thresholds.
- Native Minecraft keybinds and master shutdown / resume controls.
- Manual discovery save.

### Still missing or incomplete
- Portal pairing across dimensions and portal destination links.
- More accurate structure segmentation and false-positive controls.
- A usable settings screen for feature switches, weights, alert thresholds, and sound selection.
- Discovery database UI, filters, sorting, notes, and status editing.
- Rendered HUD / radar and on-screen direction/distance indicators.
- Evidence screenshot capture and attachment to discoveries.
- Candidate-seed testing against observed terrain.
- Automated tests and successful CI verification for the scanner commit.

A config field is not proof that its associated feature is implemented. Check the feature audit before treating a setting as operational.

## Scanner behavior and limits

The scanner only processes client chunks delivered by the server and then loaded into the local client world. It does not request additional chunks, read server files, or see hidden/unloaded chunks. Scanning is incremental to limit per-tick work. Detection thresholds are heuristic and will produce false positives (for example, villages, public farms, and player-built spawn areas).

## Seed analysis limits

A client-only mod cannot simply read a multiplayer server's private world seed. BaseFinder can compare **candidate seeds supplied by the user** against terrain observations already available to the client. It must not claim guaranteed recovery of a server seed from insufficient evidence.

## Build environment

- JDK 21
- Minecraft 1.21.11
- Yarn 1.21.11+build.4
- Fabric Loader 0.18.4
- Fabric API 0.141.4+1.21.11
- Fabric Loom 1.15.5

The repository currently does not include a Gradle wrapper. From this project directory, with Gradle 9.5.1 installed, run:

```bat
gradle wrapper --gradle-version 9.5.1
gradlew.bat clean build
```

Expected remapped mod JAR: `build\libs\basefinder-0.1.0.jar`.

## Controls currently registered

- F8: emergency shutdown.
- F9: resume.
- F10: toggle the HUD visibility setting (HUD rendering is not implemented).
- Right Bracket: placeholder for the settings screen.
- K: save the current player position.
- J: placeholder for the discovery database screen.
- Test Alert Sound: unbound by default; assign it in Options > Controls.

These keybinds are configurable through Minecraft's Controls menu. The in-mod settings screen and custom hotkey editor are not implemented yet.
