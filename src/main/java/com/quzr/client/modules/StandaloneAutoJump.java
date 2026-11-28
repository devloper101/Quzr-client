package com.quzr.client.modules;

import com.quzr.client.ClientModule;
import com.quzr.client.DashboardSetting;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Quzr-owned AutoJump port with native Minecraft movement calls. */
public final class StandaloneAutoJump extends ClientModule {
    private String mode = "Jump";
    private String condition = "Always";
    private double velocityHeight = 0.25;

    public StandaloneAutoJump() { super("Auto Jump", "Movement"); }

    @Override public boolean standalonePort() { return true; }
    @Override public String description() { return "Automatically jumps when grounded."; }

    @Override public List<DashboardSetting> settings() {
        return List.of(
            new DashboardSetting("General", "Mode", () -> mode, () -> mode = mode.equals("Jump") ? "Low Hop" : "Jump", null, null),
            new DashboardSetting("General", "Jump When", () -> condition, () -> condition = switch (condition) {
                case "Always" -> "Walking"; case "Walking" -> "Sprinting"; default -> "Always";
            }, null, null),
            new DashboardSetting("General", "Velocity Height", () -> String.format(java.util.Locale.ROOT, "%.2f", velocityHeight), null,
                () -> velocityHeight / 2.0, value -> velocityHeight = value * 2.0)
        );
    }

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isShiftKeyDown() || !mc.player.onGround()) return;
        boolean moving = mc.player.zza != 0 || mc.player.xxa != 0;
        if (condition.equals("Walking") && !moving) return;
        if (condition.equals("Sprinting") && (!mc.player.isSprinting() || !moving)) return;
        if (mode.equals("Jump")) mc.player.jumpFromGround();
        else {
            var velocity = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(velocity.x, velocityHeight, velocity.z);
        }
    }
}
