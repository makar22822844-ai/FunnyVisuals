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

    static {
        for (VisualModule module : VisualModule.values()) ENABLED.put(module, false);
        load();
    }

    private VisualSettings() {}

    public static boolean enabled(VisualModule module) { return ENABLED.getOrDefault(module, false); }
    public static void toggle(VisualModule module) {
        ENABLED.put(module, !enabled(module));
        save();
    }

    public static void set(VisualModule module, boolean value) {
        ENABLED.put(module, value);
        save();
    }

    public static void reset() {
        for (VisualModule module : VisualModule.values()) ENABLED.put(module, false);
        save();
    }

    private static void load() {
        Properties properties = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) { properties.load(in); }
            catch (IOException ignored) { }
        }
        for (VisualModule module : VisualModule.values()) {
            ENABLED.put(module, Boolean.parseBoolean(properties.getProperty(module.name(), "false")));
        }
    }

    private static void save() {
        Properties properties = new Properties();
        ENABLED.forEach((module, value) -> properties.setProperty(module.name(), value.toString()));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                properties.store(out, "FunnyVisuals client settings");
            }
        } catch (IOException ignored) { }
    }
}
