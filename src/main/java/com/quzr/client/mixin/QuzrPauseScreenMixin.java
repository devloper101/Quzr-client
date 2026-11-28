package com.quzr.client.mixin;

import com.quzr.client.QuzrClient;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds a Quzr-branded route to the unified options page in the Escape menu. */
@Mixin(PauseScreen.class)
abstract class QuzrPauseScreenMixin {
    @Shadow
    protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget);

    @Inject(method = "createPauseMenu()V", at = @At("TAIL"))
    private void quzr$addClientOptionsButton(CallbackInfo callback) {
        Screen screen = (Screen) (Object) this;
        int x = screen.width / 2 - 102;
        int y = screen.height / 4 + 96;

        Button button = Button.builder(Component.literal("Quzr Client"), ignored -> QuzrClient.openClientOptions())
            .bounds(x, y, 204, 20)
            .build();
        addRenderableWidget(button);
    }
}
