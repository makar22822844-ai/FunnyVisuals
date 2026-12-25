# FunnyVisuals (development starter)

Client-side NeoForge mod project for Minecraft 1.21.11.

## Included in this first source drop
- Right Shift opens the FunnyVisuals menu.
- Module list is split into pages.
- Module enable/disable state is saved to `config/funnyvisuals.properties`.
- The module registry contains the feature groups from the requested specification.

## Important status
This is the project foundation, not a finished ReallyVisuals replacement yet. The toggles and settings persistence work as a framework; the actual rendering implementations (sky/fog hooks, entity overlays, hand/item rendering, particles, sounds and HUD widgets) still need to be implemented and tested individually against the exact NeoForge 21.11 API. A toggle does not yet activate its visual effect.

## Build
- Install a 64-bit JDK 21.
- Open this folder in IntelliJ IDEA as a Gradle project.
- Let Gradle sync, then run `gradlew build` (or `gradle build`).
- The mod JAR will be in `build/libs/`.

Install the resulting JAR in the client's `mods` folder alongside NeoForge 1.21.11. It is client-side; it does not need to be installed on Aternos.
