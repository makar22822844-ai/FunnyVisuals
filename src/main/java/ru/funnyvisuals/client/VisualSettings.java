package ru.funnyvisuals.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

import net.neoforged.fml.loading.FMLPaths;

public final class VisualSettings {
    private static final Map<VisualModule, Boolean> ENABLED = new EnumMap<>(VisualModule.class);
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("funnyvisuals.properties");
    private static float hudScale = 1.0F;

    static {
        for (VisualModule module : VisualModule.values()) {
            ENABLED.put(module, defaultEnabled(module));
        }
        load();
    }

    private VisualSettings() {}

    private static boolean defaultEnabled(VisualModule module) {
        // Make the two basic HUD readouts visible on a fresh installation.
        return module == VisualModule.FPS || module == VisualModule.COORDS;
    }

    public static boolean enabled(VisualModule module) { return ENABLED.getOrDefault(module, defaultEnabled(module)); }
    public static float hudScale() { return hudScale; }

    public static void changeHudScale(float amount) {
        hudScale = Math.max(0.5F, Math.min(2.5F, Math.round((hudScale + amount) * 10.0F) / 10.0F));
        save();
    }

    public static void toggle(VisualModule module) {
        ENABLED.put(module, !enabled(module));
        save();
    }

    public static void set(VisualModule module, boolean value) {
        ENABLED.put(module, value);
        save();
    }

    public static void reset() {
        for (VisualModule module : VisualModule.values()) ENABLED.put(module, defaultEnabled(module));
        hudScale = 1.0F;
        save();
    }

    private static void load() {
        Properties properties = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) { properties.load(in); }
            catch (IOException ignored) { }
        }
        for (VisualModule module : VisualModule.values()) {
            ENABLED.put(module, Boolean.parseBoolean(
                    properties.getProperty(module.name(), Boolean.toString(defaultEnabled(module)))));
        }
        try {
            hudScale = Math.max(0.5F, Math.min(2.5F,
                    Float.parseFloat(properties.getProperty("HUD_SCALE", "1.0"))));
        } catch (NumberFormatException ignored) {
            hudScale = 1.0F;
        }
    }

    private static void save() {
        Properties properties = new Properties();
        ENABLED.forEach((module, value) -> properties.setProperty(module.name(), value.toString()));
        properties.setProperty("HUD_SCALE", Float.toString(hudScale));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                properties.store(out, "FunnyVisuals client settings");
            }
        } catch (IOException ignored) { }
    }
}
