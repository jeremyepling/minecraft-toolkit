# Minecraft Toolkit

Small Java libraries maintained here and compiled into each mod that uses them. Players install only the mods they want. Each mod can ship a different toolkit revision because its classes live under its own private package.

| Module | Owns | Consumers |
| --- | --- | --- |
| `input` | Tap, double-tap and hold recognition | Hammer, Block & Brush |
| `radial` | Wheel layout, hit testing, release selection and sector vertices | Hammer, Block & Brush |
| `inventory` | Slot allocation and accepted-count transfers | Builder’s Workshop, FloraFauna, Frenchies |

Use one RadialSelection per hold across all rings and pages. Mark explicit choices, including alternate actions, with choseExplicitly(). On release of the opening binding, pass the current controls and GUI pointer position to release(). Only enabled targets under the pointer select. Cancel interrupted holds without calling release().

Keep modules independent of each other and the game. The mod supplies key events, drawing, gameplay rules, stack comparisons and changes to live inventories. Never expose toolkit classes across mod boundaries.

## Build and test

Use `./gradlew build` or `.\gradlew.bat build` on Windows. CI runs JUnit and a sample consumer on JDK 21 and 25. Compilation targets Java 21. Run `./gradlew :radial:test` to test one module.

A normal mod build reads its own `gradle/toolkit` snapshot and checks its SHA-256. Each Stonecutter target runs `generateToolkit` to relocate the Java packages and imports under `build/generated/sources/toolkit` before compilation. The mod needs no toolkit checkout, network fetch or extra runtime jar. Gradle’s usual wrapper and dependencies must be cached for offline builds.

To try local edits in a mod before committing, add `-PtoolkitDir=/absolute/path/to/minecraft-toolkit` to the mod’s Gradle command. This explicitly substitutes local module sources. Omit the flag for final checks and releases.

## Update a mod

1. Change the original sources and tests under `modules/<module>/src`. Test and commit the toolkit change.
2. From this checkout, use PowerShell 7.2 or newer and Git to sync a consumer. Replace the path and optionally pass `-Revision <commit-or-tag>`. Updates default to this checkout’s committed HEAD. The check defaults to the mod’s pinned commit.

   ```powershell
   ./Sync-Toolkit.ps1 -Consumer ../hammer
   ./Sync-Toolkit.ps1 -Consumer ../hammer -Check
   ```

3. Review the mod’s diff, run its affected tests and package checks with the pinned sources, then commit the entire `gradle/toolkit` directory with any mod changes. Repeat for each affected consumer. Use `-Check -Revision HEAD` to require the latest local commit.

For a new mod, create `gradle/toolkit/toolkit.properties` with the two lines below, adjust the namespace and module list, then run the sync. Apply `apply from: rootProject.file('gradle/toolkit/embed.gradle')` in each target’s shared Java build script.

```properties
namespace=net.j40climb.example.internal.toolkit
modules=input,radial
```

The sync records the full commit and checksum, replaces the embedding script and refreshes only the selected production sources. Treat the snapshot as generated. To add a module, register it in `settings.gradle` and keep its production classes under `net.j40climb.toolkit.<module>`.

## Engineering context

[Architecture](ARCHITECTURE.md) · [Integrations](INTEGRATIONS.md) · [Testing](docs/testing.md) · [Ecosystem](https://github.com/jeremyepling/minecraft-workspace/blob/main/workspace/ARCHITECTURE.md)
