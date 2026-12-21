package vanta;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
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
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class Vanta implements ClientModInitializer {
    static final Map<String, String> MODULES = new LinkedHashMap<>();
    static final Map<String, List<String>> CATEGORIES = new LinkedHashMap<>();
    static final Set<String> ON = new LinkedHashSet<>();

    static KeyMapping menuKey;
    static KeyMapping zoomKey;

    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("vanta.properties");

    static int zoomFov = 30;
    static int espRange = 32;
    static double speedMultiplier = 1.35;

    private Integer previousFov;
    private boolean ownsNightVision;
    private boolean autoWalkOwned;
    private boolean autoWalkPreviousForward;
    private boolean safeWalkOwned;
    private boolean safeWalkPreviousSneak;

    static {
        category("Movement",
                module("Flight", "Adjusts vertical movement while enabled."),
                module("Sprint", "Automatically sprints while moving forward."),
                module("NoFall", "Resets local fall distance. Server checks still apply."),
                module("Speed", "Raises the local horizontal movement target."),
                module("Jesus", "Keeps the player near the water surface."),
                module("Spider", "Climbs when pressed against a wall."),
                module("ElytraFly", "Controls vertical motion while gliding."),
                module("AutoWalk", "Keeps forward movement held."),
                module("SafeWalk", "Sneaks when the next step has no floor."));

        category("Render",
                module("ESP", "Lists nearby living entities and their distances."),
                module("Fullbright", "Uses Night Vision without replacing an existing effect."),
                module("Tracers", "Shows directional pointers to nearby entities."),
                module("Zoom", "Hold C to zoom in."),
                module("Nametags", "Lists nearby entity names and health."));

        category("Client",
                module("HUD", "Shows the Vanta watermark and FPS."),
                module("ArrayList", "Lists enabled Vanta modules."),
                module("Particles", "Draws a lightweight animated HUD particle field."),
                module("Keystrokes", "Displays movement and mouse inputs."),
                module("Coordinates", "Displays your current XYZ position."),
                module("Clock", "Displays the local time."),
                module("FPSCounter", "Displays the current frame rate."),
                module("ArmorStatus", "Displays equipped armor durability."));
    }

    private static String module(String name, String description) {
        MODULES.put(name, description);
        return name;
    }

    private static void category(String name, String... modules) {
        CATEGORIES.put(name, List.of(modules));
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
        ON.clear();
        if (!Files.exists(CONFIG_FILE)) {
            ON.add("HUD");
            saveConfig();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
            properties.load(input);
            for (String name : MODULES.keySet()) {
                if (Boolean.parseBoolean(properties.getProperty("module." + name, "false"))) {
                    ON.add(name);
                }
            }

            zoomFov = parseInt(properties.getProperty("zoom.fov"), 30, 5, 70);
            espRange = parseInt(properties.getProperty("esp.range"), 32, 8, 64);
            speedMultiplier = parseDouble(properties.getProperty("speed.multiplier"), 1.35, 1.05, 2.0);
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

    private static double parseDouble(String value, double fallback, double min, double max) {
        try {
            return Math.max(min, Math.min(max, Double.parseDouble(value)));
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
        properties.setProperty("esp.range", Integer.toString(espRange));
        properties.setProperty("speed.multiplier", Double.toString(speedMultiplier));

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

    static void setEspRange(int value) {
        espRange = Math.max(8, Math.min(64, value));
        saveConfig();
    }

    static void setSpeedMultiplier(double value) {
        speedMultiplier = Math.max(1.05, Math.min(2.0, value));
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
        } else {
            restoreFov(minecraft);
        }

        if (minecraft.player == null || minecraft.level == null) {
            restoreOwnedKeys(minecraft);
            ownsNightVision = false;
            return;
        }

        var player = minecraft.player;
        var options = minecraft.options;

        if (ON.contains("Sprint")
                && options.keyUp.isDown()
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

        applyAutoWalk(minecraft);
        applySafeWalk(minecraft);
        applyMovementModules(minecraft);
    }

    private void restoreFov(Minecraft minecraft) {
        if (previousFov != null) {
            minecraft.options.fov().set(previousFov);
            previousFov = null;
        }
    }

    private void restoreOwnedKeys(Minecraft minecraft) {
        if (autoWalkOwned) {
            minecraft.options.keyUp.setDown(autoWalkPreviousForward);
            autoWalkOwned = false;
        }
        if (safeWalkOwned) {
            minecraft.options.keyShift.setDown(safeWalkPreviousSneak);
            safeWalkOwned = false;
        }
    }

    private void applyAutoWalk(Minecraft minecraft) {
        var options = minecraft.options;
        if (ON.contains("AutoWalk")) {
            if (!autoWalkOwned) {
                autoWalkPreviousForward = options.keyUp.isDown();
                autoWalkOwned = true;
            }
            options.keyUp.setDown(true);
        } else if (autoWalkOwned) {
            options.keyUp.setDown(autoWalkPreviousForward);
            autoWalkOwned = false;
        }
    }

    private void applySafeWalk(Minecraft minecraft) {
        if (!ON.contains("SafeWalk")) {
            if (safeWalkOwned) {
                minecraft.options.keyShift.setDown(safeWalkPreviousSneak);
                safeWalkOwned = false;
            }
            return;
        }

        var player = minecraft.player;
        boolean movingForward = minecraft.options.keyUp.isDown()
                || minecraft.options.keyDown.isDown()
                || minecraft.options.keyLeft.isDown()
                || minecraft.options.keyRight.isDown();

        if (!player.onGround() || !movingForward) {
            return;
        }

        if (!safeWalkOwned) {
            safeWalkPreviousSneak = minecraft.options.keyShift.isDown();
            safeWalkOwned = true;
        }

        double yaw = Math.toRadians(player.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double side = minecraft.options.keyRight.isDown() ? 0.45
                : minecraft.options.keyLeft.isDown() ? -0.45 : 0.0;
        double aheadX = player.getX() + forwardX * 0.65 + Math.cos(yaw) * side;
        double aheadZ = player.getZ() + forwardZ * 0.65 + Math.sin(yaw) * side;
        BlockPos support = BlockPos.containing(aheadX, player.getY() - 1.0, aheadZ);
        boolean edge = minecraft.level.getBlockState(support).isAir();
        minecraft.options.keyShift.setDown(edge || safeWalkPreviousSneak);
    }

    private void applyMovementModules(Minecraft minecraft) {
        var player = minecraft.player;
        var options = minecraft.options;
        Vec3 movement = player.getDeltaMovement();

        if (ON.contains("NoFall")) {
            player.resetFallDistance();
        }

        if (ON.contains("Flight")) {
            double vertical = options.keyJump.isDown() ? 0.32
                    : options.keyShift.isDown() ? -0.32 : 0.0;
            player.setDeltaMovement(movement.x, vertical, movement.z);
            player.resetFallDistance();
            movement = player.getDeltaMovement();
        }

        if (ON.contains("Speed")) {
            boolean moving = options.keyUp.isDown() || options.keyDown.isDown()
                    || options.keyLeft.isDown() || options.keyRight.isDown();
            if (moving) {
                double horizontal = Math.sqrt(movement.x * movement.x + movement.z * movement.z);
                double target = 0.16 * speedMultiplier;
                if (horizontal > 0.0001 && horizontal < target) {
                    double scale = target / horizontal;
                    player.setDeltaMovement(movement.x * scale, movement.y, movement.z * scale);
                }
            }
        }

        if (ON.contains("Jesus") && player.isInWater() && !player.isOnGround()) {
            movement = player.getDeltaMovement();
            if (movement.y < 0.06) {
                player.setDeltaMovement(movement.x, 0.06, movement.z);
            }
        }

        if (ON.contains("Spider") && player.horizontalCollision && !player.isOnGround()) {
            movement = player.getDeltaMovement();
            if (movement.y < 0.20) {
                player.setDeltaMovement(movement.x, 0.20, movement.z);
            }
        }

        if (ON.contains("ElytraFly") && player.isFallFlying()) {
            movement = player.getDeltaMovement();
            double vertical = options.keyJump.isDown() ? 0.08
                    : options.keyShift.isDown() ? -0.08 : 0.0;
            player.setDeltaMovement(movement.x, vertical, movement.z);
        }
    }

    private void renderHud(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }

        int y = 6;
        if (ON.contains("Particles")) {
            drawParticles(graphics);
        }

        if (ON.contains("HUD")) {
            y = drawLine(graphics, "Vanta  |  " + minecraft.getFps() + " fps", y);
        }
        if (ON.contains("FPSCounter")) {
            y = drawLine(graphics, "FPS  " + minecraft.getFps(), y);
        }
        if (ON.contains("Coordinates")) {
            BlockPos position = minecraft.player.blockPosition();
            y = drawLine(
                    graphics,
                    "XYZ  " + position.getX() + "  " + position.getY() + "  " + position.getZ(),
                    y
            );
        }
        if (ON.contains("Clock")) {
            y = drawLine(
                    graphics,
                    LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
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
            y = drawLine(
                    graphics,
                    keyState("LMB", options.keyAttack.isDown()) + "  "
                            + keyState("RMB", options.keyUse.isDown())
                            + "  " + keyState("SPACE", options.keyJump.isDown()),
                    y
            );
        }
        if (ON.contains("ArmorStatus")) {
            y = renderArmorStatus(graphics, minecraft, y);
        }

        if (ON.contains("ArrayList")) {
            int rightY = 6;
            for (String name : ON) {
                int x = graphics.guiWidth() - minecraft.font.width(name) - 6;
                graphics.text(minecraft.font, name, x, rightY, 0xFF3DDC84);
                rightY += 11;
            }
        }

        if (ON.contains("ESP") || ON.contains("Tracers") || ON.contains("Nametags")) {
            renderEntityOverlay(graphics, minecraft);
        }
    }

    private void renderEntityOverlay(GuiGraphicsExtractor graphics, Minecraft minecraft) {
        int y = 80;
        int shown = 0;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || entity == minecraft.player
                    || entity.isRemoved() || !entity.isAlive()) {
                continue;
            }

            float distance = minecraft.player.distanceTo(entity);
            if (distance > espRange) {
                continue;
            }

            String name = entity.getName().getString();
            if (ON.contains("ESP")) {
                String label = "ESP  " + name + "  " + Math.round(distance) + "m";
                graphics.text(minecraft.font, label, 6, y, 0xFF3DDC84);
                y += 11;
            }

            if (ON.contains("Tracers") && shown < 6) {
                String direction = directionTo(minecraft.player, entity);
                String label = direction + "  " + name + "  " + Math.round(distance) + "m";
                graphics.text(
                        minecraft.font,
                        label,
                        6,
                        y,
                        direction.equals("↑") ? 0xFFFFFFFF : 0xFF3DDC84
                );
                y += 11;
            }

            if (ON.contains("Nametags") && shown < 6) {
                String label = name + "  " + Math.round(living.getHealth()) + " HP";
                graphics.text(minecraft.font, label, 6, y, 0xFFFFFFFF);
                y += 11;
            }

            shown++;
            if (shown >= 12) {
                break;
            }
        }
    }

    private static String directionTo(Entity from, Entity target) {
        double dx = target.getX() - from.getX();
        double dz = target.getZ() - from.getZ();
        double bearing = Math.toDegrees(Math.atan2(-dx, dz));
        double relative = (bearing - from.getYRot() + 540.0) % 360.0 - 180.0;
        if (relative < -45.0) return "←";
        if (relative > 45.0) return "→";
        return "↑";
    }

    private int renderArmorStatus(GuiGraphicsExtractor graphics, Minecraft minecraft, int y) {
        int slot = 0;
        for (var stack : minecraft.player.getArmorSlots()) {
            if (!stack.isEmpty() && stack.isDamageableItem()) {
                int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                int color = remaining > stack.getMaxDamage() * 0.55 ? 0xFF3DDC84
                        : remaining > stack.getMaxDamage() * 0.25 ? 0xFFFFC857 : 0xFFFF5D6C;
                graphics.text(
                        minecraft.font,
                        stack.getHoverName().getString() + "  " + remaining,
                        6,
                        y + slot * 11,
                        color
                );
            }
            slot++;
        }
        return y + Math.max(1, slot) * 11;
    }

    private void drawParticles(GuiGraphicsExtractor graphics) {
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int phase = (int) (System.currentTimeMillis() / 35L);
        for (int i = 0; i < 24; i++) {
            int x = Math.floorMod(i * 79 + phase * (i % 3 + 1), Math.max(1, width));
            int y = Math.floorMod(i * 43 + phase / (i % 4 + 1), Math.max(1, height));
            graphics.fill(x, y, x + 2, y + 2, 0x553DDC84);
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
