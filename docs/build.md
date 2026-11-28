# Build

## Requirements

- Java 25 or newer
- Minecraft 26.3
- Fabric Loader 0.19.5 or newer

## Upstream source inputs

Clone the Meteor and Wurst source repositories as documented in `upstream-sources.md`. The build assembles both projects, nests their client jars, and extracts Orbit from Meteor's nested jars for Quzr compilation.

## Build

```text
./gradlew clean build
```

The output is `build/libs/quzr-client-1.0.0.jar`. Install it in a Fabric 26.3 profile. Meteor, Wurst, Fabric API, NanoVG, and supported desktop NanoVG natives are packaged with Quzr; they do not need separate installations.

## Entrypoints

- `com.quzr.client.QuzrClient` opens the F8 dashboard and imports Wurst hacks.
- `com.macekill.addon.MaceKillAddon` registers this addon's modules and commands, then exposes them in the dashboard.
- Nested Meteor and Wurst jars provide their original runtime entrypoints and mixins.
