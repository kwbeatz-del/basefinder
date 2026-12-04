# BaseFinder implementation and verification audit — 2026-12-04

Target: Minecraft Java 1.21.11, Yarn 1.21.11+build.4, Fabric Loader 0.18.4, Fabric API 0.141.4+1.21.11, Java 21.

## Compatibility corrections

- Explicit Fabric Maven and Maven Central project repositories.
- Java 21 toolchain / release target.
- Replaced removed `PositionedSoundInstance.master(...)` usage with supported `PositionedSoundInstance.ui(...)`.
- Hardened JSON configuration and discovery normalization.
- Async discovery writes serialize a snapshot before disk I/O and use a temporary file.
- Visual alerts are independent from sound alerts.
- Added CI using JDK 21 and Gradle 9.5.1.
- Fixed scanner world-height access for the 1.21.11 API after CI identified the mismatch.

## Feature status

| Feature | Status | Notes |
|---|---|---|
| Client chunk scanner | Implemented initial version | Bounded queue; scans only client-delivered chunks; no chunk requests |
| Crop / light / path heuristics | Implemented initial version | Threshold-based, false positives expected |
| Structure detector | Implemented initial version | Utility blocks + material diversity heuristic; requires real-world tuning |
| Portal tracker | Implemented initial version | Records portal blocks and pairs Overworld/Nether records using 8:1 coordinates |
| Suspicion scoring | Implemented | Weighted evidence, distinct-type contribution, repeated evidence, 0–100 cap |
| High-confidence alerts | Implemented | Score thresholds, escalation, cooldown, visual + sound independently |
| Settings screen | Implemented initial version | Feature toggles, scoring weights, alert thresholds, sound choice/volume/test |
| Rebindable hotkeys | Implemented | Native Minecraft Controls menu; no separate custom keybind editor |
| Discovery database UI | Implemented initial version | Top 8 score-sorted entries, status cycling, delete, notes, screenshot action; no advanced filters/search yet |
| Radar HUD | Implemented initial version | Four nearest same-dimension discoveries, relative direction, distance, score |
| Evidence screenshot | Implemented initial version | Explicit screenshot capture from the client view; screenshot message stored with discovery |
| Investigation history | Implemented | Local JSON persistence; setting controls persistence |
| Manual save | Implemented | K saves player position as a manual marker; MANUAL_SAVE does not itself add score |
| Seed candidate notebook | Implemented | Local list only; no candidate validation |
| Actual seed cracking | Optional companion | SeedCrackerX 2.15.6 for Fabric 1.21.11 is external, not bundled; BaseFinder can open its GUI command if installed |
| Automated tests | Added | Unit tests cover distinct/repeated evidence, disabled scoring, and score cap; CI result required |
| Live server validation | Not yet performed | Requires user test on the target server; no claims of accuracy before this |

## Scanner implementation details

- Registers Fabric client chunk load/unload events and end-client-tick processing.
- Scans only chunks supplied by the client and currently associated with the active client world.
- Does not request chunks or inspect unloaded chunks.
- Bounded pending queue: 512 chunks.
- Work budget: two 16-block vertical slices per client tick.
- Heuristics: farmland with crops above, emitted light excluding obvious natural sources, dirt paths, Nether portal blocks, utility blocks, and build-material clusters.
- The structure heuristic requires at least 100 build-like blocks, two utility blocks, and three distinct build-material types. This is still a coarse heuristic, not structure recognition.
- Portal matching uses the vanilla Overworld/Nether 8:1 coordinate relationship with tolerance; custom server portal behavior may not match vanilla.

## Seed-cracking boundary

A client-only mod cannot read a Paper server's private seed from a supported client API. BaseFinder's candidate-seed workspace stores candidate values but does not verify them. Actual seed recovery is delegated to the optional SeedCrackerX 2.15.6 companion for Minecraft 1.21.11. This companion is not bundled, and BaseFinder does not claim to merge its recovered result into its own database.

Official companion project: https://github.com/19MisterX98/SeedcrackerX

## Verification results

- GitHub Actions run `47389352120` completed successfully on branch head `50069b9bf6789ac50eb0695d727f196b60f3220b`.
- `clean build` completed successfully, including `compileJava`, `remapJar`, `compileTestJava`, and `test`.
- JUnit tests passed for default weight reachability, distinct/repeated evidence, scoring disabled, and score cap.
- CI uploaded artifact `basefinder-1.21.11` (artifact ID `15868378750`) containing `basefinder-0.1.0.jar` and `basefinder-0.1.0-sources.jar`.
- Downloaded JAR inspected: contains the Fabric metadata, scanner, scoring engine, portal tracker, settings/discovery screens, HUD, screenshot capture, sounds, and language file. The main class bytecode is Java 21 (class-file major version 65); ZIP integrity checks passed.
- Main JAR SHA-256: `952c11a4940f5bcbd1e42ab4ce97a09bc07a154d91548d20a6bb99f451f88adb`.

## Remaining verification

1. Perform in-game validation on Minecraft 1.21.11 with Fabric API 0.141.4 and the target client setup.
2. Validate scanner false positives, queue behavior, HUD rendering, screen layout, screenshots, alerts, persistence, and portal pairing on a test world before using on BossSMP.

A green CI result proves compilation, remapping, and automated tests only. It does not prove that heuristics reliably find bases on a live Paper server. Live BossSMP testing has not been performed.
