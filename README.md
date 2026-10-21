# FishOn Fish Scale

[![Support me on Ko-fi](https://img.shields.io/badge/Ko--fi-buy%20me%20a%20coffee-FF5E5B?logo=ko-fi&logoColor=white)](https://ko-fi.com/finalpantasy)

An unofficial, client-only Fabric mod that displays caught FishOnMC fish at their recorded physical
length in the Minecraft world while keeping inventory icons large and readable.

FishOn Fish Scale is not affiliated with or endorsed by FishOnMC, Mojang, or Microsoft.

## What it does

- Reads the `fish`, `length`, and `weight` fields already present on caught fish items.
- Treats one Minecraft block as one meter when rendering fish outside the inventory.
- Uses the exact caught length when available.
- Uses weight-based estimation only when exact length is unavailable and published species reference
  data supports an estimate.
- Preserves normal `1.0x` GUI and inventory icons.
- Recognizes 342 fish profiles across 2,411 FishOnMC carrier/model routes.
- Works with the default FishOnMC resource pack and compatible replacement fish textures.

Very large catches can occupy much of the screen in first person. That is intentional: the mod preserves
the fish's physical length instead of applying an arbitrary display-size cap.

## FishOn visual suite

The three projects work independently and are designed to complement one another:

- [Rustic Fantasy 128 — Fish Only](https://github.com/finalpantasy/fishonmc-rustic-fantasy-128)
  replaces the fish artwork.
- **FishOn Fish Scale** renders dropped catches at their recorded physical length.
- [FishOn Standing Camera](https://github.com/finalpantasy/fishon-standing-camera)
  keeps the first-person view upright while using Sneak for fishing tension.

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.19.3 or newer
- Fabric API 0.141.6+1.21.11 or newer compatible release
- Java 21

The mod is client-only. It should not be installed on a server.

## Installation

1. Install Fabric Loader and Fabric API for Minecraft 1.21.11.
2. Download the normal `fishon-fish-scale-<version>.jar`, not the `-sources.jar`.
3. Place the JAR in the selected Minecraft instance's `mods` directory.
4. Restart Minecraft.

Remove the JAR and restart Minecraft to uninstall it. No world or item data is changed.

## Update notifications

After the first world or server join in each Minecraft launch, the mod makes one anonymous HTTPS request
to GitHub for the latest stable FishOn Fish Scale release. If a newer version exists, it shows one
clickable local chat message linking to that release. Failures stay out of chat.

The request contains no Minecraft username, server address, world details, gameplay data, machine
identifier, or telemetry. The mod never downloads or installs an update automatically.

## Rendering and measurement

The mod compensates for Minecraft's built-in generated-item display transforms so the final nose-to-tail
length is consistent between dropped, first-person, third-person, fixed-frame, and shelf contexts.

Measurement precedence is:

1. exact `length` from the caught item's custom data;
2. supported length text in item lore;
3. a cube-root estimate from item weight and published species reference maxima;
4. a species fallback where a trustworthy reference exists;
5. vanilla scale when no safe measurement is available.

Supported lore fallbacks include inches, typographic inch marks, feet plus inches, centimeters, and
meters. The authoritative custom item length always wins over lore and reference data.

## Safety and privacy

FishOn Fish Scale:

- sends no packets;
- makes only the disclosed once-per-launch GitHub update request;
- collects no telemetry;
- performs no clicks, key presses, movement, fishing, or automation;
- changes no item, inventory, player, world, collision, or server state;
- temporarily changes only the client render matrix for identified fish items.

Unknown items and unsupported fish use vanilla rendering.

## Building from source

From PowerShell with Java 21 selected on `PATH`:

```powershell
java -version
.\gradlew.bat test build --no-daemon
```

Build artifacts are written to `build/libs/`.

## Verification

The project includes tests for exact custom-data length precedence, weight-only estimation, malformed
value fallback, physical meter-to-block conversion, GUI preservation, complete generated route coverage,
and client-only Fabric metadata.

Release checksums are published with each GitHub Release.

## Development disclosure

`finalpantasy` directed the design, requirements, visual behavior, testing, and release decisions.
OpenAI Codex was used extensively to assist with implementation, research, documentation, and automated
verification. The release is published with source code so users and server staff can inspect the complete
behavior.

## License

FishOn Fish Scale is available under the [MIT License](LICENSE).

## Support

Free hobby project. If it helps you, you can [buy me a coffee on Ko-fi](https://ko-fi.com/finalpantasy). Thank you!
