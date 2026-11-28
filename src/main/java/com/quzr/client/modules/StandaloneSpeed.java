package com.quzr.client.modules;

import com.quzr.client.ClientModule;
import com.quzr.client.DashboardSetting;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/** Quzr-owned port of the addon's Speed feature; independent of Meteor's module API. */
public final class StandaloneSpeed extends ClientModule {
    private int riseHeight = 5;
    private int cycles = 10;

    public StandaloneSpeed() { super("Speed", "Movement"); }

    @Override public boolean standalonePort() { return true; }
    @Override public String description() { return "Configurable movement packet cycle."; }

    @Override public List<DashboardSetting> settings() {
        return List.of(
            new DashboardSetting("Movement", "Rise Height", () -> Integer.toString(riseHeight), null,
                () -> (riseHeight - 1) / 19.0, value -> riseHeight = 1 + (int) Math.round(value * 19)),
            new DashboardSetting("Movement", "Cycles", () -> Integer.toString(cycles), null,
                () -> (cycles - 1) / 49.0, value -> cycles = 1 + (int) Math.round(value * 49))
        );
    }

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        for (int i = 0; i <= cycles; i++) {
            double targetY = y + riseHeight * i;
            for (int j = 0; j < 3; j++) {
                mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, targetY, z, false, false));
            }
        }
    }
}
