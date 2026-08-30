# Changelog

All notable changes to FishOn Fish Scale are documented here.

## 0.3.0 - 2026-08-30

- Added a once-per-launch check for newer stable GitHub releases after the first world join.
- Added one clickable local chat notice when an update is available.
- Kept checks asynchronous, fail-closed, and free of gameplay or identity data.
- Added strict release-response, version, and trusted-link validation.

## 0.2.0 - 2026-08-30

- Added full recognition for 342 FishOnMC fish profiles and 2,411 carrier/model routes.
- Added exact caught-length rendering from the item's `length` custom-data field.
- Added optional weight-based length estimation when exact length is unavailable.
- Calibrated fish silhouettes to `1 Minecraft block = 1 meter` in world contexts.
- Compensated for Minecraft's built-in first-person, third-person, ground, fixed, and shelf transforms.
- Preserved unscaled, full-size inventory icons.
- Added safe fallback behavior for missing or malformed measurements.
- Kept all behavior client-only with no packets, automation, telemetry, or item mutation.

## 0.1.0 - 2026-08-30

- Added the initial Bluegill, Common Remora, and Greenland Shark scaling prototype.
