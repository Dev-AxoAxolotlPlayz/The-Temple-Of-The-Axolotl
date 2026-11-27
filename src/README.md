# Temple of the Axolotl — current src/ tree

This is the complete `src/` replacement from the **Checkpoint - Legacy Waters**
source snapshot, with global physical water-surface displacement retired.

* Starry Seas world-space glow animation, water tint, UV drifting stars,
  underwater fog and celestial skies remain functional and are intentionally
  separate from water geometry.
* Water meshes are no longer physically displaced; wave-only boat physics,
  render tilt, CPU depth sweeps and marker amplitude scans have been removed.
* NeoForge/Minecraft target: 1.21.1. Source-only checkpoint: Gradle build files
  and external mod dependencies are not included.

**Installation:** Back up your existing project, remove its old `src/` tree,
then replace it with this `src/` tree. Overlaying without deleting removed
files would leave obsolete Java classes in the build.

See the separate water retirement audit document included with the release.
