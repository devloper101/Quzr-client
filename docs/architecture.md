# Architecture

## Runtime package

The Quzr jar contains nested Fabric mods assembled from the pinned local upstream checkouts: Meteor Client, Wurst7, and Fabric API. Bundling Fabric API satisfies Wurst's runtime dependency without requiring users to install it separately. The original addon remains compiled against Meteor's module API and registers through `MaceKillAddon`.

## Unified dashboard

- `ClientModule` is the Quzr dashboard model.
- `MeteorModuleEntry` adapts registered Meteor modules without replacing their lifecycle.
- `WurstModuleEntry` discovers Wurst's hack registry at runtime and adapts its modules/settings.
- `DashboardSetting` supplies toggle, enum-cycle, and numeric-slider controls.
- `ClientModules` owns the merged view and tick dispatch.
- `ClientMenuScreen` owns layout, search, source and section filters, enabled filtering, cards, and the settings panel.
- `NanoVgDashboardRenderer` paints rounded vector cards, panels, inputs, and typography after Minecraft flushes its GUI render state.
- `MinecraftMixin` handles the F8 toggle and local feature tick.

The mode control switches between a translucent centered panel and an opaque fullscreen app layout. Both modes show one purple and black Quzr library with persistent search and Quzr/Meteor/Wurst source filters. Equivalent modules are normalized and deduplicated; Quzr addon entries take priority, then Meteor, then Wurst. Active duplicate implementations are disabled automatically. Wurst's separate logo/HUD is suppressed, and both Wurst and Meteor GUI shortcuts route into the Quzr dashboard. NanoVG is used when Minecraft is running its OpenGL backend; the Minecraft render-state renderer remains the fallback for Vulkan because NanoVG is OpenGL-based.

## Upstream builds

`buildMeteorClient` and `buildWurstClient` assemble the nested client jars from `upstream/`. Their source revisions and licensing are in `upstream-sources.md`.
