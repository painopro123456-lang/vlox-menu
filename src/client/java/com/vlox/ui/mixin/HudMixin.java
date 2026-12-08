package com.vlox.ui.mixin;

import com.vlox.ui.UiPalette;
import com.vlox.ui.VloxUiConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.hud.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void vloxui$hudGlassBase(GuiGraphicsExtractor graphics, DeltaTracker delta,
                                     CallbackInfo ci) {
        if (!VloxUiConfig.isEnabled()) return;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        // Low-profile glass docks sit behind vanilla HUD elements.
        int dockY = height - 49;
        graphics.fill(width / 2 - 94, dockY + 1, width / 2 + 94, height - 1, UiPalette.SHADOW);
        graphics.fill(width / 2 - 96, dockY - 1, width / 2 + 92, height - 3, UiPalette.PANEL);
        graphics.fill(width / 2 - 96, dockY - 1, width / 2 + 92, dockY, UiPalette.accent());

        graphics.fill(8, height - 43, 112, height - 21, UiPalette.SHADOW);
        graphics.fill(6, height - 45, 110, height - 23, UiPalette.PANEL);
        graphics.fill(6, height - 45, 34, height - 44, UiPalette.accent());

        graphics.fill(width - 110, height - 43, width - 6, height - 21, UiPalette.SHADOW);
        graphics.fill(width - 112, height - 45, width - 8, height - 23, UiPalette.PANEL);
        graphics.fill(width - 34, height - 45, width - 8, height - 44, UiPalette.accent());
    }
}
