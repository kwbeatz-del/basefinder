# BaseFinder source audit — 2026-12-04

Target reviewed: Minecraft Java 1.21.11, Yarn 1.21.11+build.4, Fabric Loader 0.18.4, Fabric API 0.141.4+1.21.11, Java 21.

## Compatibility and reliability corrections

1. Added explicit Fabric Maven and Maven Central project repositories to `build.gradle`.
2. Replaced `PositionedSoundInstance.master(...)` with the 1.21.11-supported `PositionedSoundInstance.ui(...)` overload.
3. Updated Fabric API to 0.141.4+1.21.11.
4. Added config sanitization and normalized persisted discovery fields.
5. Fixed visual notifications so they can work when sound notifications are disabled.
6. Added a GitHub Actions Java 21 / Gradle 9.5.1 build workflow.

## Feature inventory

| Feature discussed | Current source status |
|---|---|
| Base suspicion scoring | Present; now fed by scanner evidence |
| Automatic terrain / block scanner | Initial version implemented; incremental scan of client-loaded chunks |
| Crop-farm detection | Initial heuristic: farmland with crops above |
| Artificial-light detection | Initial heuristic: emitted-light blocks, excluding obvious natural sources |
| Player path detection | Initial heuristic: dirt-path block count |
| Structure / player-build heuristics | Initial heuristic: utility blocks plus material counts; requires tuning |
| Nether portal detection | Detects portal blocks; no cross-dimension portal pairing yet |
| Seed cracking / seed analysis | Missing; candidate-seed verification is the realistic client-side scope |
| HUD / radar | Missing; F10 currently changes only a config boolean |
| Settings menu | Missing; Right Bracket is still a placeholder |
| Per-feature enable / disable controls | Partial: scanner uses terrain, scoring, structure, and portal flags; no settings UI |
| Rebindable hotkeys | Partial: native Minecraft keybinds are rebindable in Controls; custom in-mod editor is missing |
| High-confidence sound alert | Connected to scanner evidence and scoring; still needs in-game verification |
| Sound volume / sound choice settings | Partial: config values are supported; no settings UI |
| Discovery database | Partial: persistence and automatic records exist; browser/editor UI is missing |
| Evidence camera / screenshots | Missing |
| Master emergency shutdown / resume | Present as F8 / F9 |
| Discovery history | Partial: persistence exists; UI, filters, and workflow are missing |

## Scanner design

- Uses Fabric `ClientChunkEvents.CHUNK_LOAD` and `CHUNK_UNLOAD`.
- Processes a bounded queue of client-delivered chunks; does not request or load chunks.
- Scans two 16-block vertical slices per client tick.
- Uses block-state observations only; no hidden server state, player inventory, or private server data is read.
- Emits weighted evidence categories into the existing discovery/scoring/notification pipeline.
- Thresholds are heuristic. Natural structures, villages, public farms, and spawn builds can produce false positives.
- Portal blocks are recorded as evidence, but paired portal routing is not implemented.
- Scanner performance and false-positive rates require testing on a real 1.21.11 client/server session.

## Remaining risks and work

- The current scanner commit is awaiting its GitHub Actions build result. Do not claim it compiles until that run is green.
- Scanner heuristics are deliberately simple; improve clustering and avoid repeated evidence inflation across neighboring chunks.
- The discovery manager still exposes a mutable backing list; return a defensive view.
- Manual save adds `MANUAL_SAVE`, which is intentionally not a scored observation; it records a zero-score manual marker unless later enriched.
- Config flags for radar, seed analysis, evidence camera, and investigation history are not connected to complete implementations.
- No automated tests yet cover scoring, persistence, migration, merging, scanner thresholds, or alert escalation.
- No Gradle wrapper is committed. CI currently installs Gradle 9.5.1.
- A passing build does not replace in-game testing.

## Seed analysis boundary

A multiplayer client does not have a supported API to read the server's private world seed. Candidate-seed comparison can use user-entered seeds and terrain/structure observations already available to the client, but sparse observations cannot establish a unique seed. The UI and documentation must describe this as candidate testing, not guaranteed server-seed recovery.

## Required next implementation milestones

1. Compile and test the live scanner on Minecraft 1.21.11.
2. Improve evidence clustering, deduplication, and configurable thresholds.
3. Add portal records and dimension-aware portal relationship tracking.
4. Add a settings screen for all feature toggles, thresholds, weights, sound selection/volume, and hotkey guidance.
5. Add discovery database UI, status/notes editing, navigation, filters, sorting, and deletion confirmation.
6. Add HUD/radar rendering with independent visibility and position/scale settings.
7. Add evidence capture only from the local client view, with explicit user action and stored file references.
8. Add candidate-seed comparison as a separate opt-in tool, with explicit limits and no claims of private server-seed recovery.
9. Add unit tests and require CI plus in-game testing before producing a release JAR.
