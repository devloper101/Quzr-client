package com.quzr.client.mixin;

import com.quzr.client.ClientMenuScreen;
import com.quzr.client.QuzrRasterRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Composites Quzr's software-raster UI over the finished game frame. */
@Mixin(GuiRenderer.class)
abstract class QuzrDashboardRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void quzr$renderDashboard(CallbackInfo callback) {
        if (Minecraft.getInstance().gui.screen() instanceof ClientMenuScreen screen) {
            QuzrRasterRenderer.render(screen);
        }
    }
}
