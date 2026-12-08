package com.vlox.ui.mixin;

import com.vlox.ui.UiPalette;
import com.vlox.ui.VloxUiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    /*
     * Keep the vanilla screen's own layout and background intact. The previous
     * implementation painted a dark veil, edge rails and a fake navigation
     * sidebar over every screen; that made controls feel cramped and obscured
     * the actual UI. Vlox now adds restrained glass surfaces at component
     * level instead of drawing unrelated decoration over the whole screen.
     */
    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void vloxui$softenBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                          float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;
        if ((Object) this instanceof AbstractContainerScreen<?>) return;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int alpha = Math.max(0, Math.min(24, Math.round(VloxUiConfig.backgroundDim() * 18.0f)));
        if (alpha > 0) {
            graphics.fill(0, 0, width, height, (alpha << 24) | 0x000B1825);
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vloxui$titleBranding(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                      float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled() || !((Object) this instanceof TitleScreen)) return;

        int width = graphics.guiWidth();
        int center = width / 2;
        int left = Math.max(8, center - 88);
        int right = Math.min(width - 8, center + 88);
        int accent = UiPalette.accent();

        // Compact identity strip: it stays clear of the menu buttons and logo.
        graphics.fill(left + 2, 12, right + 2, 42, UiPalette.SHADOW);
        graphics.fill(left, 10, right, 40, UiPalette.OUTLINE);
        graphics.fill(left + 1, 11, right - 1, 39, UiPalette.PANEL);
        graphics.fill(left + 1, 11, right - 1, 13, accent);
        graphics.centeredText(Minecraft.getInstance().font,
                Component.literal("VLOX"), center, 17, UiPalette.TEXT);
        graphics.centeredText(Minecraft.getInstance().font,
                Component.literal("MINECRAFT INTERFACE"), center, 29, UiPalette.MUTED);
    }
}
