package vanta;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class Vanta implements ClientModInitializer {
    static final Map<String, String> MODULES = new LinkedHashMap<>();
    static final Set<String> ON = new LinkedHashSet<>();

    static KeyMapping menuKey;
    static KeyMapping zoomKey;

    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("vanta.properties");

    static int zoomFov = 30;

    private Integer previousFov;
    private boolean ownsNightVision;

    static {
        MODULES.put("Sprint", "Automatically sprints while moving forward.");
        MODULES.put("Fullbright", "Keeps the world visible using Night Vision.");
        MODULES.put("Zoom", "Hold C to zoom in.");
        MODULES.put("HUD", "Shows the Vanta watermark and FPS.");
        MODULES.put("ArrayList", "Lists enabled Vanta modules.");
        MODULES.put("Keystrokes", "Displays movement and mouse inputs.");
        MODULES.put("Coordinates", "Displays your current XYZ position.");
        MODULES.put("Clock", "Displays the local time.");
    }

    @Override
    public void onInitializeClient() {
        loadConfig();

        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.vanta.menu",
                InputConstants.KEY_RSHIFT,
                KeyMapping.Category.MISC
        ));

        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.vanta.zoom",
                InputConstants.KEY_C,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("vanta", "hud"),
                (graphics, deltaTracker) -> renderHud(graphics)
        );
    }

    private static void loadConfig() {
        if (!Files.exists(CONFIG_FILE)) {
            ON.clear();
            ON.add("HUD");
            saveConfig();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
            properties.load(input);
            ON.clear();

            for (String name : MODULES.keySet()) {
                if (Boolean.parseBoolean(properties.getProperty("module." + name, "false"))) {
                    ON.add(name);
                }
            }

            zoomFov = parseInt(properties.getProperty("zoom.fov"), 30, 5, 70);
        } catch (Exception ignored) {
            ON.clear();
            ON.add("HUD");
        }
    }

    private static int parseInt(String value, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(value)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    static void saveConfig() {
        Properties properties = new Properties();

        for (String name : MODULES.keySet()) {
            properties.setProperty("module." + name, Boolean.toString(ON.contains(name)));
        }

        properties.setProperty("zoom.fov", Integer.toString(zoomFov));

        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
                properties.store(output, "Vanta client configuration");
            }
        } catch (Exception ignored) {
            // Keep the client running if the configuration directory is unavailable.
        }
    }

    static void toggle(String name) {
        if (!MODULES.containsKey(name)) {
            return;
        }

        if (!ON.remove(name)) {
            ON.add(name);
        }

        saveConfig();
    }

    static void setZoomFov(int value) {
        zoomFov = Math.max(5, Math.min(70, value));
        saveConfig();
    }

    private void tick(Minecraft minecraft) {
        while (menuKey.consumeClick()) {
            if (minecraft.gui.screen() == null) {
                minecraft.gui.setScreen(new Menu());
            }
        }

        boolean zooming = ON.contains("Zoom") && zoomKey.isDown();
        if (zooming) {
            if (previousFov == null) {
                previousFov = minecraft.options.fov().get();
            }
            minecraft.options.fov().set(zoomFov);
        } else if (previousFov != null) {
            minecraft.options.fov().set(previousFov);
            previousFov = null;
        }

        if (minecraft.player == null) {
            return;
        }

        var player = minecraft.player;

        if (ON.contains("Sprint")
                && minecraft.options.keyUp.isDown()
                && !player.isShiftKeyDown()
                && player.getFoodData().getFoodLevel() > 6
                && !player.horizontalCollision) {
            player.setSprinting(true);
        }

        if (ON.contains("Fullbright")) {
            if (ownsNightVision || !player.hasEffect(MobEffects.NIGHT_VISION)) {
                player.addEffect(new MobEffectInstance(
                        MobEffects.NIGHT_VISION, 400, 0, false, false
                ));
                ownsNightVision = true;
            }
        } else if (ownsNightVision) {
            player.removeEffect(MobEffects.NIGHT_VISION);
            ownsNightVision = false;
        }
    }

    private void renderHud(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        int y = 6;

        if (ON.contains("HUD")) {
            y = drawLine(graphics, "Vanta  |  " + minecraft.getFps() + " fps", y);
        }

        if (ON.contains("Coordinates")) {
            var position = minecraft.player.blockPosition();
            y = drawLine(
                    graphics,
                    "XYZ  " + position.getX() + "  " + position.getY() + "  " + position.getZ(),
                    y
            );
        }

        if (ON.contains("Clock")) {
            y = drawLine(
                    graphics,
                    LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                    y
            );
        }

        if (ON.contains("Keystrokes")) {
            var options = minecraft.options;
            y = drawLine(
                    graphics,
                    keyState("W", options.keyUp.isDown()) + "  "
                            + keyState("A", options.keyLeft.isDown()) + "  "
                            + keyState("S", options.keyDown.isDown()) + "  "
                            + keyState("D", options.keyRight.isDown()),
                    y
            );
            drawLine(
                    graphics,
                    keyState("LMB", options.keyAttack.isDown()) + "  "
                            + keyState("RMB", options.keyUse.isDown()),
                    y
            );
        }

        if (ON.contains("ArrayList")) {
            int rightY = 6;
            for (String name : ON) {
                int x = graphics.guiWidth() - minecraft.font.width(name) - 6;
                graphics.text(minecraft.font, name, x, rightY, 0xFF3DDC84);
                rightY += 11;
            }
        }
    }

    private static String keyState(String name, boolean pressed) {
        return pressed ? "[" + name + "]" : name;
    }

    private int drawLine(GuiGraphicsExtractor graphics, String value, int y) {
        graphics.text(Minecraft.getInstance().font, value, 6, y, 0xFFFFFFFF);
        return y + 12;
    }
}
