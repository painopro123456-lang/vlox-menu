package com.vlox.ui.mixin;

import com.vlox.ui.UiPalette;
import com.vlox.ui.VloxUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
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
