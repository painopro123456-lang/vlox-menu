package com.vlox.ui;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class VloxUiConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vlox-ui.properties");
    private static boolean enabled = true;
    private static String accent = "79B8FF";
    private static float dim = 0.72f;

    private VloxUiConfig() { }

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
            enabled = Boolean.parseBoolean(properties.getProperty("enabled", "true"));
            accent = sanitizeHex(properties.getProperty("accent", "79B8FF"));
            dim = Math.max(0.35f, Math.min(0.92f, Float.parseFloat(properties.getProperty("backgroundDim", "0.72"))));
        } catch (IOException | NumberFormatException ignored) { save(); }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("accent", accent);
        properties.setProperty("backgroundDim", Float.toString(dim));
        try {
            Files.createDirectories(FILE.getParent());
            try (var writer = Files.newBufferedWriter(FILE)) { properties.store(writer, "Vlox UI Overhaul settings"); }
        } catch (IOException ignored) { }
    }

    public static void apply() { save(); }
    public static boolean isEnabled() { return enabled; }
    public static int accentColor() { return 0xFF000000 | Integer.parseInt(accent, 16); }
    public static float backgroundDim() { return dim; }
    public static void toggleEnabled() { enabled = !enabled; save(); }

    private static String sanitizeHex(String value) {
        String cleaned = value.replace("#", "").trim().toUpperCase();
        return cleaned.matches("[0-9A-F]{6}") ? cleaned : "79B8FF";
    }
}
