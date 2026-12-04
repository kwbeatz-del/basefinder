# BaseFinder

**Target:** Minecraft Java 1.21.11, Fabric client, Java 21.

BaseFinder scans only chunks already delivered to the client, scores heuristic evidence, records discoveries, and alerts when a configured score threshold is reached. A high score is a lead, not proof that a location is a player base.

## Implemented

- Incremental scanner for client-loaded chunks, with a bounded queue and two 16-block vertical slices per client tick.
- Initial heuristics for crop plots, artificial lighting, dirt paths, Nether portal blocks, utility blocks, and clusters of player-build-like materials.
- Feature switches for terrain scanning, structure detection, portal tracking, suspicion scoring, radar, candidate-seed notes, evidence screenshots, investigation-history persistence, sound, and visual alerts.
- Discovery scoring with configurable weights, deduplication by evidence type, repeated-observation weighting, confidence tiers, and score cap.
- Local JSON discovery history with asynchronous disk writes.
- High / very-high alerts with configurable thresholds, escalation, cooldown, sound selection, and volume.
- Settings screen (Right Bracket) with feature switches, scoring weights, alert controls, sound test, candidate-seed notes, and a direct hotkey-rebind button.
- Discovery screen (J) with score-sorted records, status cycling, deletion, notes, and explicit screenshot capture.
- Radar HUD with nearest discoveries, relative direction, distance, and score; F10 toggles HUD visibility.
- Overworld/Nether portal pairing based on vanilla 8:1 coordinate scaling.
- Native Minecraft keybinds, rebindable through Options > Controls > BaseFinder.
- Master emergency shutdown / resume (F8 / F9), manual position save (K), and candidate-seed workspace (U).

## Seed cracking

BaseFinder does not claim to recover a private multiplayer server seed by itself. Its candidate-seed screen is a local candidate notebook; it does not independently validate or crack candidates.

For actual 1.21.11 seed cracking, BaseFinder has an optional companion launch integration for **SeedCrackerX 2.15.6**. Install the official SeedCrackerX Fabric 1.21.11 release (2.15.6) and Cloth Config alongside BaseFinder. The BaseFinder candidate screen can open a prefilled `/seedcracker gui` client command when the companion mod is detected; press Enter to run it. SeedCrackerX is a separate mod and is not bundled in this JAR.

Official project and releases: https://github.com/19MisterX98/SeedcrackerX/releases

## Scanner limits

- The scanner processes only client chunks received and loaded locally. It does not request chunks, inspect unloaded terrain, read server files, or access private server state.
- Natural structures, villages, public farms, spawn builds, and lighting can create false positives.
- Portal pairing is approximate and based on the standard Overworld/Nether scale; custom server portal rules may differ.
- A client-only mod cannot simply read a Paper server's private world seed.

## Controls

| Key | Action |
|---|---|
| F8 | Emergency shutdown |
| F9 | Resume |
| F10 | Toggle HUD visibility |
| Right Bracket | Settings |
| J | Discovery database |
| K | Save current player position |
| U | Candidate-seed workspace |
| Test Alert Sound | Unbound by default |

Use **Rebind hotkeys** in the BaseFinder settings screen, or open **Options > Controls > BaseFinder** directly.

## Install

Place `basefinder-0.1.0.jar` in the client `.minecraft/mods` folder with Fabric Loader 0.18.4+, Fabric API, and Java 21. BaseFinder is client-only; no server plugin or server-side mod is required. For actual seed cracking, install the optional SeedCrackerX companion and Cloth Config separately.

## Build

- JDK 21
- Minecraft 1.21.11
- Yarn 1.21.11+build.4
- Fabric Loader 0.18.4
- Fabric API 0.141.4+1.21.11
- Fabric Loom 1.15.5
- Gradle 9.5.1

The repository does not currently include a Gradle wrapper. From this project directory:

```bat
gradle --no-daemon clean build
```

Expected remapped JAR: `build\\libs\\basefinder-0.1.0.jar`.

CI runs the same clean build and unit tests. A green CI build confirms compilation and tests, not live-server behavior. Test on a disposable world before using on BossSMP.
