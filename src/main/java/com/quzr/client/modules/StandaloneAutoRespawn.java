package com.quzr.client.modules;

import com.quzr.client.ClientModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;

/** Quzr-owned auto-respawn port shared by Meteor and Wurst equivalents. */
public final class StandaloneAutoRespawn extends ClientModule {
    public StandaloneAutoRespawn() { super("Auto Respawn", "Player"); }

    @Override public boolean standalonePort() { return true; }
    @Override public String description() { return "Respawns as soon as the death screen opens."; }

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.gui.screen() instanceof DeathScreen)) return;
        mc.player.respawn();
        mc.gui.setScreen(null);
    }
}
