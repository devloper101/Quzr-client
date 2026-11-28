package com.macekill.addon.modules;

import com.macekill.addon.MaceKillAddon;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.waypoints.Waypoint;
import meteordevelopment.meteorclient.systems.waypoints.Waypoints;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import net.minecraft.core.BlockPos;
import meteordevelopment.meteorclient.utils.world.Dimension;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Finds the nearest matching structure using an offline seed map. */
public class StructureFinder extends Module {
    private final SettingGroup sgSearch = settings.createGroup("Structure to Find");
    private final SettingGroup sgSeed = settings.createGroup("Seed");
    private final SettingGroup sgWaypoint = settings.createGroup("Waypoint");

    private final Setting<StructureType> structure = sgSearch.add(new EnumSetting.Builder<StructureType>()
        .name("structure").description("Structure type to waypoint.")
        .defaultValue(StructureType.Village).build());
    private final Setting<String> seed = sgSeed.add(new StringSetting.Builder()
        .name("seed").description("Numeric world seed used by the offline 26.3 structure map.")
        .defaultValue("").build());
    private final Setting<Integer> scanRadius = sgSearch.add(new IntSetting.Builder()
        .name("search radius").description("Maximum seed-map search distance in blocks.")
        .defaultValue(30000).min(512).max(30000).sliderRange(512, 30000).build());
    private final Setting<Integer> reachedDistance = sgWaypoint.add(new IntSetting.Builder()
        .name("arrival distance").description("Remove this waypoint and advance after coming within this many blocks.")
        .defaultValue(12).min(2).max(64).sliderRange(2, 64).build());

    private Waypoint activeWaypoint;
    private BlockPos activePos;
    private final Set<Long> visited = new LinkedHashSet<>();
    private CompletableFuture<int[]> scanTask;
    private int tick;

    public StructureFinder() {
        super(MaceKillAddon.CATEGORY, "StructureFinder", "Uses your seed to waypoint the nearest unvisited structure, including unexplored locations.");
    }

    @Override public void onActivate() {
        visited.clear();
        activeWaypoint = null;
        activePos = null;
        scanTask = null;
        tick = 0;
    }

    @Override public void onDeactivate() {
        removeWaypoint();
        visited.clear();
        if (scanTask != null) scanTask.cancel(true);
        scanTask = null;
    }

    @meteordevelopment.orbit.EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.level == null) return;
        if (activePos != null && horizontalDistanceSquared(mc.player.getX(), mc.player.getZ(), activePos.getX(), activePos.getZ()) <= reachedDistance.get() * reachedDistance.get()) {
            visited.add(positionKey(activePos.getX(), activePos.getZ()));
            while (visited.size() > 8192) visited.remove(visited.iterator().next());
            removeWaypoint();
        }
        if (activeWaypoint != null) return;
        if (scanTask != null) {
            if (!scanTask.isDone()) return;
            int[] location;
            try { location = scanTask.join(); }
            catch (CompletionException e) { error("Seed map scan failed: " + String.valueOf(e.getCause())); scanTask = null; return; }
            scanTask = null;
            if (location == null) { info("No matching structure found within the search radius."); return; }
            activePos = new BlockPos(location[0], mc.player.blockPosition().getY(), location[1]);
            activeWaypoint = new Waypoint.Builder()
                .name("StructureFinder - " + structure.get().label + " (" + location[0] + ", " + location[1] + ")")
                .icon("star").pos(activePos).dimension(structure.get().dimension).build();
            Waypoints.get().add(activeWaypoint);
            return;
        }
        if (++tick % 20 != 0) return;
        Long worldSeed = parseSeed(seed.get());
        if (worldSeed == null) { error("Enter a numeric world seed in the Seed settings section."); return; }
        if (structure.get().dimension != PlayerUtils.getDimension()) {
            error("Select a structure in your current dimension.");
            return;
        }
        int[] visitedPositions = visited.stream().flatMapToInt(key -> java.util.stream.IntStream.of((int) (key >> 32), (int) (long) key)).toArray();
        int x = mc.player.blockPosition().getX(), z = mc.player.blockPosition().getZ();
        scanTask = CompletableFuture.supplyAsync(() -> SeedMapNative.findNearest(
            worldSeed, structure.get().finderId, x, z, scanRadius.get(), visitedPositions));
    }

    private static Long parseSeed(String input) {
        String value = input == null ? "" : input.trim();
        if (value.isEmpty()) return null;
        try { return Long.parseLong(value); }
        catch (NumberFormatException ignored) { return (long) value.hashCode(); }
    }

    private static long horizontalDistanceSquared(double x, double z, int targetX, int targetZ) {
        double dx = x - targetX, dz = z - targetZ;
        return (long) (dx * dx + dz * dz);
    }

    private static long positionKey(int x, int z) { return ((long) x << 32) | (z & 0xffffffffL); }

    private void removeWaypoint() {
        if (activeWaypoint != null && Waypoints.get() != null) Waypoints.get().remove(activeWaypoint);
        activeWaypoint = null;
        activePos = null;
    }

    public enum StructureType {
        Village("Village", 5, Dimension.Overworld),
        AncientCity("Ancient City", 13, Dimension.Overworld),
        WoodlandMansion("Woodland Mansion", 9, Dimension.Overworld),
        OceanMonument("Ocean Monument", 8, Dimension.Overworld),
        DesertPyramid("Desert Pyramid", 1, Dimension.Overworld),
        JungleTemple("Jungle Temple", 2, Dimension.Overworld),
        Stronghold("Stronghold", 25, Dimension.Overworld),
        NetherFortress("Nether Fortress", 18, Dimension.Nether),
        Bastion("Bastion Remnant", 19, Dimension.Nether),
        EndCity("End City", 20, Dimension.End),
        TrialChambers("Trial Chambers", 24, Dimension.Overworld),
        PillagerOutpost("Pillager Outpost", 10, Dimension.Overworld),
        RuinedPortal("Ruined Portal", 11, Dimension.Overworld),
        Shipwreck("Shipwreck", 7, Dimension.Overworld);

        private final String label;
        private final int finderId;
        private final Dimension dimension;
        StructureType(String label, int finderId, Dimension dimension) {
            this.label = label; this.finderId = finderId; this.dimension = dimension;
        }
        @Override public String toString() { return label; }
    }
}
