package com.quzr.client.mixin;

import meteordevelopment.meteorclient.systems.config.Config;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces bundled-client title-screen credit rows with the Quzr identity. */
@Mixin(TitleScreen.class)
abstract class QuzrTitleScreenMixin extends Screen {
    private static final Component QUZR_CREDIT = Component.literal(
        "Quzr Client  •  devloper101, OfficialSparkMC & Qazar1234");

    protected QuzrTitleScreenMixin(Component title) { super(title); }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void quzr$hideOtherClientCredits(GuiGraphicsExtractor graphics, int mouseX,
                                              int mouseY, float delta, CallbackInfo callback) {
        Config config = Config.get();
        if (config != null) config.titleScreenCredits.set(false);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void quzr$renderClientCredit(GuiGraphicsExtractor graphics, int mouseX,
                                          int mouseY, float delta, CallbackInfo callback) {
        int x = width - 4 - font.width(QUZR_CREDIT);
        graphics.text(font, QUZR_CREDIT, x, 3, 0xFFFFFFFF);
    }
}
