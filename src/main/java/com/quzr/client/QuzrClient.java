package com.quzr.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import com.quzr.client.modules.StandaloneRise;
import com.quzr.client.modules.StandaloneSpeed;
import com.quzr.client.modules.StandaloneSprint;
import com.quzr.client.modules.StandaloneFullbright;
import com.quzr.client.modules.StandaloneAutoRespawn;

public final class QuzrClient implements ClientModInitializer {
    public static final String NAME = "Quzr Client";
    private static boolean webMode;

    @Override
    public void onInitializeClient() {
        // Ported features are registered directly in Quzr's own runtime.
        ClientModules.register(new StandaloneRise());
        ClientModules.register(new StandaloneSpeed());
        ClientModules.register(new StandaloneSprint());
        ClientModules.register(new StandaloneFullbright());
        ClientModules.register(new StandaloneAutoRespawn());
        ClientModules.discoverWurstModules();
        ClientModules.resolveConflicts();
    }

    /** Called from the client tick mixin for module updates. */
    public static void tick(Minecraft client) {
        ClientModules.discoverWurstModules();
        ClientModules.resolveConflicts();
        if (client.player != null && client.level != null) ClientModules.tick(client);
    }

    public static boolean isWebMode() { return webMode; }
    public static void toggleUiMode() { webMode = !webMode; }

    public static void toggleDashboard() {
        Minecraft client = Minecraft.getInstance();
        client.gui.setScreen(client.gui.screen() instanceof ClientMenuScreen ? null : new ClientMenuScreen());
    }

    public static void openClientOptions() {
        Minecraft.getInstance().gui.setScreen(new ClientMenuScreen(true));
    }

    /** Routes Wurst's legacy GUI shortcuts into the same Quzr dashboard. */
    public static void redirectWurstGui(Object hack) {
        try {
            hack.getClass().getMethod("setEnabled", boolean.class).invoke(hack, false);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not route Wurst's GUI shortcut to Quzr.", error);
        }
        Minecraft client = Minecraft.getInstance();
        client.gui.setScreen(new ClientMenuScreen());
    }
}
