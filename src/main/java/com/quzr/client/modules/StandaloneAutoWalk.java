package com.quzr.client.modules;

import com.quzr.client.ClientModule;
import net.minecraft.client.Minecraft;

/** Quzr-owned simple AutoWalk port from Meteor and Wurst behavior. */
public final class StandaloneAutoWalk extends ClientModule {
    public StandaloneAutoWalk() { super("Auto Walk", "Movement"); }

    @Override public boolean standalonePort() { return true; }
    @Override public String description() { return "Holds the forward movement input while enabled."; }

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) mc.options.keyUp.setDown(true);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) mc.options.keyUp.setDown(false);
    }
}
