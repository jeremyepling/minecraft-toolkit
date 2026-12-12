# Verifying Minecraft Toolkit



Run `./gradlew build` on JDK 21 and 25. Use `./gradlew :input:test :radial:test :inventory:test` for pure rules. Validate pinned snapshots with the workspace Sync-MinecraftToolkit command, then use -CheckJars on fresh target outputs. Check both the expected private classes and the absence of unrelocated classes. Exercise held-tool switching for input changes and rejection or partial acceptance for inventory changes.

[Integration contracts](../INTEGRATIONS.md) · [Workspace verification](https://github.com/jeremyepling/minecraft-workspace/blob/main/workspace/docs/testing.md)
