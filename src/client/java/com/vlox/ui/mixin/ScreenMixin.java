package com.vlox.ui.mixin;

import com.vlox.ui.UiPalette;
import com.vlox.ui.VloxUiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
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

        // Dedicated container/inventory framing, drawn before the vanilla
        // container contents so every slot and control remains interactive.
        if ((Object) this instanceof AbstractContainerScreen<?>) {
            int left = (width - 176) / 2;
            int top = (height - 166) / 2;
            int cardLeft = Math.max(4, left - 12);
            int cardTop = Math.max(4, top - 12);
            int cardRight = Math.min(width - 4, left + 188);
            int cardBottom = Math.min(height - 4, top + 178);
            graphics.fill(cardLeft + 2, cardTop + 3, cardRight + 2, cardBottom + 3, UiPalette.SHADOW);
            graphics.fill(cardLeft, cardTop, cardRight, cardBottom, UiPalette.OUTLINE);
            graphics.fill(cardLeft + 1, cardTop + 1, cardRight - 1, cardBottom - 1, UiPalette.INK);
            graphics.fill(cardLeft + 1, cardTop + 1, cardRight - 1, cardTop + 3, accent);
            graphics.fill(cardLeft + 1, cardBottom - 2, cardRight - 1, cardBottom - 1, 0x887F96AC);
            graphics.fill(cardLeft + 1, cardTop + 3, cardLeft + 2, cardBottom - 2, 0x887F96AC);
            graphics.fill(cardRight - 2, cardTop + 3, cardRight - 1, cardBottom - 2, 0x887F96AC);
        }
        graphics.fill(0, 0, 2, height, 0x664A6079);
        graphics.fill(width - 2, 0, width, height, 0x664A6079);
        graphics.fill(0, height - 2, width, height, 0x664A6079);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vloxui$screenFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                    float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        // Shared screen chrome: restrained glass rails, corner marks and a footer.
        graphics.fill(0, 2, width, 3, 0x554A6079);
        graphics.fill(0, height - 3, width, height - 2, 0x554A6079);
        graphics.fill(12, 12, 44, 13, UiPalette.accent());
        graphics.fill(12, 12, 13, 34, UiPalette.accent());
        graphics.fill(width - 44, height - 13, width - 12, height - 12, 0x665A7898);
        graphics.fill(width - 13, height - 34, width - 12, height - 12, 0x665A7898);

        // The title screen receives a dedicated identity panel; other screens
        // keep their vanilla layout while sharing the same component treatment.
        if ((Object) this instanceof TitleScreen) {
            int panelLeft = Math.max(12, width / 2 - 104);
            int panelRight = Math.min(width - 12, width / 2 + 104);
            graphics.fill(panelLeft + 2, 8, panelRight + 2, 38, UiPalette.SHADOW);
            graphics.fill(panelLeft, 6, panelRight, 36, UiPalette.PANEL);
            graphics.fill(panelLeft, 6, panelRight, 7, UiPalette.accent());
            graphics.fill(panelLeft, 6, panelLeft + 2, 36, UiPalette.accent());
            graphics.fill(panelLeft, 35, panelRight, 36, UiPalette.OUTLINE);
            graphics.centeredText(Minecraft.getInstance().font,
                    Component.literal("VLOX"), width / 2, 12, UiPalette.TEXT);
            graphics.centeredText(Minecraft.getInstance().font,
                    Component.literal("A cleaner Minecraft interface"), width / 2, 24, UiPalette.MUTED);
        }
    }
}
