# FishOn Fish Scale

An unofficial, client-only Fabric mod that renders caught FishOnMC fish at their recorded physical length while keeping inventory icons readable.

It reads length and weight already present on caught fish. Exact item length takes priority; published species references support estimation when exact length is unavailable. Unsupported or unmeasured fish keep vanilla rendering. Very large catches can fill much of the first-person view.

## Install or update

Requires Minecraft 1.21.11, Fabric Loader 0.19.3 or newer, Fabric API 0.141.6+1.21.11 or a compatible release, and Java 21. Install it on the client only.

Download the normal jar from the [0.3.0 release](https://github.com/finalpantasy/fishon-fish-scale/releases/tag/v0.3.0), not the sources jar. Put it in the selected Minecraft instance's mods folder and restart Minecraft. Remove the jar to uninstall; it does not change world or item data.

After the first world or server join in a game launch, the mod checks GitHub for a newer stable release and displays a clickable local message. It does not download or install updates. Replace the jar manually. The request sends no player, server, world, or gameplay data.

## Measurement and scope

The saved project data covers 342 fish profiles across 2,411 FishOnMC carrier and model routes. For each item, the mod uses exact custom-data length first, then supported lore text, a weight-based estimate when references support it, a species fallback where available, and vanilla scale when no safe measurement exists.

The mod sends no gameplay packets, collects no telemetry, and does not change items, inventories, player state, or world state. It changes only the local render transform for identified fish items.

## Build and license

Use Java 21:

```powershell
.\gradlew.bat test build --no-daemon
```

FishOn Fish Scale is MIT licensed. It is not affiliated with FishOnMC, Mojang, or Microsoft. The maintainer directed the design, visual behavior, testing, and release decisions; coding tools assisted implementation and validation.
