# BaseFinder (foundation stage, UNCOMPILED)

Implemented: config JSON, discovery JSON database, suspicion engine, sound alert, F8/F9 master toggle, native keybinds.
Not yet: terrain/structure scanning, portal tracker, seed analysis, HUD/radar, settings screens, evidence camera.

## Build (Windows 10, JDK 21)
1. Install JDK 21 and add it to PATH (`java -version` must say 21).
2. Install Gradle 9.5.1 once and run `gradle wrapper --gradle-version 9.5.1` in this folder (generates gradlew.bat).
3. Run `gradlew.bat build`
4. JAR: `build\libs\basefinder-0.1.0.jar` -> copy to `%appdata%\.minecraft\mods` with Fabric Loader 0.18.4 + Fabric API 0.141.3+1.21.11.

## Test in game
Controls > BaseFinder lists all keys. Bind "Test Alert Sound" and press it. Press K to save a location (manual saves score 0, so
no alert yet — alerts need scanner evidence in a later stage). Config: `config/basefinder.json`; data: `basefinder/discoveries.json`.
