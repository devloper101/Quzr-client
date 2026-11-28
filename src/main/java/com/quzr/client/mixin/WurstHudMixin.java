package com.quzr.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Wurst remains the module backend, while Quzr owns the on-screen identity and HUD. */
@Mixin(targets = "net.wurstclient.hud.IngameHUD")
abstract class WurstHudMixin {
    @Inject(method = "onRenderGUI", at = @At("HEAD"), cancellable = true)
    private void quzr$hideWurstBrandingAndHud(CallbackInfo callback) {
        callback.cancel();
    }
}
