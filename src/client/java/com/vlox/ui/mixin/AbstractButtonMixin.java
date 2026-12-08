package com.vlox.ui.mixin;

import com.vlox.ui.UiPalette;
import com.vlox.ui.VloxUiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin {
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void vloxui$drawModernButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                         float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;

        AbstractButton button = (AbstractButton) (Object) this;
        int x = button.getX();
        int y = button.getY();
        int width = button.getWidth();
        int height = button.getHeight();
        boolean enabled = button.isActive();
        boolean hovered = enabled && button.isHoveredOrFocused();

        int fill = !enabled ? 0xB8141D29 : hovered ? 0xF02A3D53 : UiPalette.PANEL;
        int edge = hovered ? UiPalette.accent() : UiPalette.OUTLINE;

        graphics.fill(x + 1, y + 2, x + width + 1, y + height + 2, UiPalette.SHADOW);
        graphics.fill(x, y, x + width, y + height, edge);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, fill);
        graphics.fill(x + 2, y + 2, x + width - 2, y + 3, hovered ? UiPalette.accent() : 0x665A7898);

        int textColor = !enabled ? 0xFF718096 : hovered ? 0xFFFFFFFF : UiPalette.TEXT;
        graphics.centeredText(Minecraft.getInstance().font, button.getMessage(),
                x + width / 2, y + (height - 8) / 2, textColor);
        ci.cancel();
    }
}
