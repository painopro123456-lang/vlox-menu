# Vanta

Vanta is a client-side Fabric mod with a native in-game ClickGUI.

## Current working modules

Only modules with Java implementations are listed in the ClickGUI.

| Module | Implemented behavior |
| --- | --- |
| Sprint | Automatically sprints while moving forward when the player can sprint. |
| Fullbright | Uses Night Vision while enabled; it does not remove a pre-existing Night Vision effect. |
| Zoom | Hold **C** to zoom. The FOV target is configurable in the module settings. |
| HUD | Displays the Vanta watermark and FPS. |
| ArrayList | Lists enabled Vanta modules on the HUD. |
| Keystrokes | Shows movement and mouse-button states. |
| Coordinates | Displays the current block coordinates. |
| Clock | Displays local time. |

The HTML design reference originally contains a larger visual demo. The native ClickGUI intentionally does not expose demo-only modules that have no Java implementation.

## Controls

- **Right Shift**: open or close the ClickGUI.
- **C**: hold to zoom when Zoom is enabled.
- Toggle a module with its **Enabled / Disabled** control.
- Open **Options** for module-specific settings.

Module states and the Zoom FOV value are stored in config/vanta.properties.

## Build

The GitHub Actions workflow builds separate jars for Minecraft 26.2 and 26.3.

    gradle build -Pmc=26.2
    gradle build -Pmc=26.3

Java 25, Gradle 9.6.0, and Fabric Loom 1.17.18 are used.
