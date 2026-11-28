package com.quzr.client.mixin;

import com.quzr.client.QuzrClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void quzr$clientTick(CallbackInfo callback) {
        QuzrClient.tick((Minecraft) (Object) this);
    }
}
