package com.quzr.client.modules;

import com.quzr.client.ClientModule;
import net.minecraft.client.Minecraft;

/** Quzr-owned gamma-based Fullbright implementation. */
public final class StandaloneFullbright extends ClientModule {
    private Double previousGamma;

    public StandaloneFullbright() { super("Fullbright", "Render"); }

    @Override public boolean standalonePort() { return true; }
    @Override public String description() { return "Raises the local gamma setting while enabled."; }

    @Override public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) previousGamma = mc.options.gamma().get();
    }

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) mc.options.gamma().set(1.0);
    }

    @Override public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null && previousGamma != null) mc.options.gamma().set(previousGamma);
        previousGamma = null;
    }
}
