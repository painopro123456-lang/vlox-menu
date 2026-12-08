package com.vlox.ui.mixin;

import com.vlox.ui.UiPalette;
import com.vlox.ui.VloxUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void vloxui$restyleBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                           float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int shadeAlpha = Math.max(10, Math.min(72, Math.round(VloxUiConfig.backgroundDim() * 60.0f)));
        graphics.fill(0, 0, width, height, (shadeAlpha << 24) | 0x00040A12);

        int accent = UiPalette.accent();
        graphics.fill(0, 0, width, 2, accent);
        graphics.fill(0, 0, 2, height, 0x664A6079);
        graphics.fill(width - 2, 0, width, height, 0x664A6079);
        graphics.fill(0, height - 2, width, height, 0x664A6079);
        graphics.fill(14, 14, 42, 15, accent);
        graphics.fill(14, 14, 15, 42, accent);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vloxui$screenFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                    float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        graphics.fill(0, height - 3, width, height - 2, 0x554A6079);
        graphics.fill(0, 2, width, 3, 0x554A6079);
    }
}
