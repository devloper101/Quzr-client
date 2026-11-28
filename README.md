# Quzr Client

Quzr Client combines this project's Meteor addon modules, Meteor Client, and Wurst7 in one Fabric client package with a custom dashboard.

## Dashboard

- Press **F8** or Meteor's default **Right Shift** key to open the dashboard.
- Switch between a translucent glass panel and an opaque fullscreen app layout.
- Search Quzr, Meteor, and Wurst modules; filter by source, section, or enabled state.
- Toggle modules and open settings. Boolean settings, enums, and numeric sliders are wired into the dashboard; unsupported specialized settings are shown as read-only values.
- The dashboard uses NanoVG for rounded vector panels, soft edges, and clean typography. Glass mode keeps the world visible; app mode fills the screen.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.19.5 or newer
- Java 25 or newer

Install only the Quzr jar: Meteor Client, Wurst7, and Fabric API are bundled inside it. You do not need separate Meteor Client or Fabric API downloads or installations. Quzr uses the bundled Meteor runtime internally to keep the Meteor addon modules working.

## Build

Clone the upstream sources as shown in `docs/upstream-sources.md`, then run:

```text
./gradlew clean build
```

The build assembles both clients, extracts Orbit and the bundled UI font, and packages NanoVG with native libraries for Windows, Linux, and macOS. The output is `build/libs/quzr-client-1.0.0.jar`.

## Licensing

Quzr, Meteor Client, and Wurst7 use GPL-3.0-compatible licenses. Keep the included upstream notices and source references when redistributing. See `docs/upstream-sources.md`.
