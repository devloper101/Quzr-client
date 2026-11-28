package com.quzr.client.mixin;

import com.quzr.client.QuzrClient;
import com.quzr.client.ClientModules;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Uses Minecraft's SDL key event instead of polling GLFW, which is unavailable on the 26.3 Vulkan path. */
@Mixin(KeyboardHandler.class)
abstract class QuzrDashboardKeyMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void quzr$openDashboardOnF8(long window, int action, KeyEvent event, CallbackInfo callback) {
        if (action != 1) return;
        if (event.key() == InputConstants.KEY_F8) {
            QuzrClient.toggleDashboard();
            callback.cancel();
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.gui.screen() == null && ClientModules.handleKeyPress(event.key())) callback.cancel();
    }
}
