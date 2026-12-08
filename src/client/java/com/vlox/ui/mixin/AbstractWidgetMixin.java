package com.vlox.ui.mixin;

import com.vlox.ui.UiPalette;
import com.vlox.ui.VloxUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void vloxui$glassWidgetSurface(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                           float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;
        AbstractWidget widget = (AbstractWidget) (Object) this;
        if (!widget.visible || widget instanceof AbstractButton) return;

        int x = widget.getX();
        int y = widget.getY();
        int right = x + widget.getWidth();
        int bottom = y + widget.getHeight();
        boolean focused = widget.isHoveredOrFocused();

        graphics.fill(x + 1, y + 2, right + 1, bottom + 2, UiPalette.SHADOW);
        graphics.fill(x, y, right, bottom, focused ? UiPalette.accent() : UiPalette.OUTLINE);
        graphics.fill(x + 1, y + 1, right - 1, bottom - 1,
                focused ? UiPalette.PANEL_HOVER : UiPalette.PANEL);
        graphics.fill(x + 2, y + 2, right - 2, y + 3, 0xBFFFFFFF);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void vloxui$accentWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                     float partialTick, CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;

        AbstractWidget widget = (AbstractWidget) (Object) this;
        if (!widget.visible) return;

        int x = widget.getX();
        int y = widget.getY();
        int right = x + widget.getWidth();
        int bottom = y + widget.getHeight();
        int line = widget.isHoveredOrFocused() ? UiPalette.accent() : 0x665A7898;

        graphics.fill(x, y, right, y + 1, line);
        graphics.fill(x, bottom - 1, right, bottom, 0x664A6079);
        graphics.fill(x, y, x + 1, bottom, 0x664A6079);
        graphics.fill(right - 1, y, right, bottom, 0x664A6079);
    }
}
