package com.quzr.client.mixin;

import com.quzr.client.QuzrClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Wurst's old GUI shortcuts open Quzr instead of a second client screen. */
@Mixin(targets = {"net.wurstclient.hacks.ClickGuiHack", "net.wurstclient.hacks.NavigatorHack"}, remap = false)
abstract class WurstGuiMixin {
    @Inject(method = "onEnable", at = @At("HEAD"), cancellable = true, remap = false)
    private void quzr$openUnifiedDashboard(CallbackInfo callback) {
        QuzrClient.redirectWurstGui(this);
        callback.cancel();
    }
}
