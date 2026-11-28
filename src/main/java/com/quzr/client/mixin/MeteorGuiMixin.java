package com.quzr.client.mixin;

import com.quzr.client.QuzrClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces Meteor's default right-shift ClickGUI with Quzr's unified dashboard. */
@Mixin(targets = "meteordevelopment.meteorclient.MeteorClient", remap = false)
abstract class MeteorGuiMixin {
    @Inject(method = "toggleGui", at = @At("HEAD"), cancellable = true, remap = false)
    private void quzr$useUnifiedDashboard(CallbackInfo callback) {
        QuzrClient.toggleDashboard();
        callback.cancel();
    }
}
