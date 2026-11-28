package com.quzr.client.modules;

import com.quzr.client.ClientModule;
import net.minecraft.client.Minecraft;

/** Quzr-owned automatic sprint implementation. */
public final class StandaloneSprint extends ClientModule {
    public StandaloneSprint() { super("Sprint", "Movement"); }

    @Override public boolean standalonePort() { return true; }
    @Override public String description() { return "Automatically sprints while moving forward and able."; }

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        boolean canSprint = mc.player.zza > 0.8F && mc.player.getFoodData().hasEnoughFood()
            && !mc.player.isInShallowWater() && !mc.player.isMobilityRestricted()
            && (!mc.player.horizontalCollision || mc.player.minorHorizontalCollision);
        mc.player.setSprinting(canSprint);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.setSprinting(false);
    }
}
