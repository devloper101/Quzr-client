package com.quzr.client.modules;

import com.quzr.client.ClientModule;
import com.quzr.client.DashboardSetting;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/** Quzr-owned port of the addon's Rise feature; no Meteor lifecycle or settings API. */
public final class StandaloneRise extends ClientModule {
    private int height = 10;
    private int delay = 20;
    private int delayTicks;

    public StandaloneRise() { super("Rise", "Movement"); }

    @Override public boolean standalonePort() { return true; }
    @Override public String description() { return "Vertical movement burst with configurable cooldown."; }

    @Override public List<DashboardSetting> settings() {
        return List.of(
            new DashboardSetting("Movement", "Height", () -> Integer.toString(height), null,
                () -> (height - 1) / 49.0, value -> height = 1 + (int) Math.round(value * 49)),
            new DashboardSetting("Movement", "Delay", () -> Integer.toString(delay), null,
                () -> (delay - 1) / 99.0, value -> delay = 1 + (int) Math.round(value * 99))
        );
    }

    @Override public void onEnable() { delayTicks = 0; }
    @Override public void onDisable() { delayTicks = 0; }

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return;
        if (delayTicks > 0) { delayTicks--; return; }

        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        for (int i = 0; i < 10; i++) {
            mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y + height, z, false, false));
            mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
        }
        delayTicks = delay;
    }
}
