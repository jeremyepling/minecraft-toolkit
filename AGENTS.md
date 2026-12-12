Follow the parent Minecraft workspace instructions. Keep modules dependency-free and compatible with Java 21 and 25. Use the workspace check launcher. Keep mod-specific gameplay and loader APIs in consumers. Verify each affected consumer and update its toolkit pin before publishing changes across mods.

Use the minecraft-toolkit skill for module ownership, updates and jar checks. Run `./gradlew build` with a Java 21 or 25 JDK. Consumer snapshots are made from committed files by `Sync-Toolkit.ps1`. Publish the exact referenced commit on main so future clones can verify the pin. Changes limited to local agent guidance do not require a consumer update.

## Engineering context

[Architecture](ARCHITECTURE.md) · [Integrations](INTEGRATIONS.md) · [Testing](docs/testing.md) · [Ecosystem](https://github.com/jeremyepling/minecraft-workspace/blob/main/workspace/ARCHITECTURE.md)
For shared changes, check the workspace impact report and the participating repositories before editing. Verify standalone behavior as well as each affected contract.
