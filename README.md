# Vlox UI Overhaul

A client-side Fabric mod for Minecraft 26.2 that applies a unified dark-glass visual language to vanilla screens.

## Current implementation

- Shared palette and persistent settings in `config/vlox-ui.properties`.
- Global screen backdrop treatment and subtle frame accents.
- Unified hover, focus, disabled and idle styling for vanilla buttons.
- F8 toggles the theme on/off without changing world data or gameplay state.
- Fabric 26.2 / Java 25 build workflow that publishes the mod JAR as a GitHub Actions artifact.

## Build

Requires Java 25 and Gradle 9.8.2.

```bash
gradle build
```

The JAR is created in `build/libs/`.

## Controls and configuration

- **F8** — enable/disable the Vlox theme.
- Edit `config/vlox-ui.properties` while the game is closed to adjust the accent hex color and background dim amount.

## Compatibility

This is a client-only Fabric mod for Minecraft 26.2. It does not need to be installed on servers. GUI internals can change between Minecraft versions; use the matching build for the target version.

## Development status

This is the first implementation layer. The goal is a broad redesign while keeping vanilla screen actions, inventory behavior, navigation, and accessibility intact. Some specialized screens and HUD elements still need dedicated styling passes and in-game verification.
