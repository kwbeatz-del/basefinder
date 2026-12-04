# BaseFinder source audit — 2026-12-04

Target reviewed: Minecraft Java 1.21.11, Yarn 1.21.11+build.4, Fabric Loader 0.18.4, Fabric API 0.141.4+1.21.11, Java 21.

## Compatibility corrections applied on this branch

1. Added explicit Fabric Maven and Maven Central project repositories to `build.gradle`.
2. Replaced `PositionedSoundInstance.master(...)` with `PositionedSoundInstance.ui(...)`. The former is not present in the Yarn 1.21.11+build.4 API; the latter overload accepts `SoundEvent`, pitch, and volume.
3. Updated Fabric API from 0.141.3 to 0.141.4 for Minecraft 1.21.11.
4. Rewrote README status so configuration placeholders are not described as working features.

## Feature inventory

| Feature discussed | Current source status |
|---|---|
| Base suspicion scoring | Partial: engine exists; no live scanner feeds it |
| Terrain / block scanner | Missing |
| Structure / player-build heuristics | Missing |
| Portal tracking | Missing |
| Seed cracking / seed analysis | Missing; only a future candidate-seed verifier is technically realistic client-side |
| HUD / radar | Missing; F10 currently changes only a config boolean |
| Settings menu | Missing; Right Bracket only prints a placeholder message |
| Per-feature enable / disable controls | Partial: JSON booleans exist, but no menu and no feature consumers |
| Rebindable hotkeys | Partial: native Minecraft keybinds exist and are rebindable in Controls; custom in-mod editor is missing |
| High-confidence sound alert | Partial: sound events and notifier exist, but no automatic scanner invokes them |
| Sound volume / sound choice settings | Partial: config values and resolution logic exist; no settings UI |
| Discovery database | Partial: local JSON persistence and manual save exist; browser/editor UI is missing |
| Evidence camera / screenshots | Missing |
| Master emergency shutdown / resume | Present as F8 / F9 |
| Discovery history | Partial: persistence exists; UI, filters, and workflow are missing |

## Additional code risks to address before calling the mod complete

- No scanner currently invokes `DiscoveryManager.addObservation` or `DiscoveryNotifier.evaluate`; automatic alerts therefore cannot happen.
- The configured feature booleans are not wired to implementations.
- Manual save adds `MANUAL_SAVE`, which is intentionally ignored by the scoring engine, so manual saves always score zero.
- `DiscoveryNotifier.evaluate` currently returns when sound notifications are disabled, which also suppresses visual alerts even if `visualAlert` is true. This should be separated.
- Configuration values are not comprehensively range-checked (volume, cooldown, thresholds, merge radius, history limit, and weight map).
- Persisted discovery records are not normalized against null / malformed fields after JSON load.
- The discovery manager exposes its mutable backing list directly.
- There are no automated unit tests for scoring, persistence, migration, merging, or alert escalation.
- No Gradle wrapper is committed. The README's build instructions generate one locally.
- This review has not executed Gradle and is not a successful compilation result.

## Seed analysis boundary

A multiplayer client does not have a supported API to read the server's private world seed. Candidate-seed comparison can be implemented using user-entered seeds and terrain/structure observations available to the client, but a full seed search is computationally expensive and sparse observations are not enough to establish a unique seed. The UI and documentation must describe this as candidate testing, not guaranteed seed recovery.

## Required next implementation milestones

1. Implement a bounded, client-thread-safe scanner over chunks the server has sent to the client; avoid reading unloaded chunks or claiming visibility beyond client render/simulation data.
2. Add block/structure evidence classification and connect every observation to scoring, persistence, and notifier evaluation.
3. Add portal records and dimension-aware portal relationship tracking.
4. Add a settings screen for all feature toggles, thresholds, weights, sound selection/volume, and hotkey guidance.
5. Add discovery database UI, status/notes editing, navigation, and deletion confirmation.
6. Add HUD/radar rendering with independent visibility and position/scale settings.
7. Add evidence capture only from the local client view, with explicit user action and stored file references.
8. Add candidate-seed comparison as a separate opt-in tool, with explicit limits and no automatic claims of server-seed recovery.
9. Add unit tests and require the CI build to pass before producing a release JAR.
