# Minecraft Toolkit architecture

Production modules are separate Java 21 libraries. The input module interprets timing, radial computes layout, selection and sector vertices, and inventory operates on slot allocation and accepted counts. Keep them independent of Minecraft, the loaders and one another. A game adapter supplies stack identity, item mutations, key events, rendering and persistence.

## Distribution

Sync-Toolkit.ps1 reads a committed revision and the consumer’s selected modules. It refreshes sources, the embedding script and the recorded digest. The consumer build verifies the snapshot and generates relocated sources under its own private namespace. Generated classes are implementation details. Sharing a package name or passing these objects over a mod boundary would undermine independent versioning.

A consumer may stay on an older reachable pin. When changing a module, test its pure rules and at least one consumer boundary. Publish the referenced commit before the pins. Roll back by restoring the consumer’s last verified snapshot as a unit.
