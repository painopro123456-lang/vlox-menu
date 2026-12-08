package com.vlox.ui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public final class VloxUiClient implements ClientModInitializer {
    public static final String MOD_ID = "vloxui";
    private static KeyMapping toggleTheme;

    @Override
    public void onInitializeClient() {
        VloxUiConfig.load();
        toggleTheme = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vloxui.toggle_theme",
                GLFW.GLFW_KEY_F8,
                KeyMapping.Category.MISC
        ));
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> VloxUiConfig.apply());
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleTheme.consumeClick()) {
                VloxUiConfig.toggleEnabled();
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal(
                            VloxUiConfig.isEnabled() ? "Vlox UI: enabled" : "Vlox UI: disabled"), true);
                }
            }
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
