package ru.funnyvisuals.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.neoforged.fml.loading.FMLPaths;

public final class VisualPresets {
    private static final Path DIR = FMLPaths.CONFIGDIR.get().resolve("funnyvisuals-presets");
    private VisualPresets() {}
    public static void save(int slot) {
        if (!valid(slot)) return;
        Properties p = new Properties();
        for (VisualModule module : VisualModule.values())
            p.setProperty(module.name(), Boolean.toString(VisualSettings.enabled(module)));
        p.setProperty("particle.style", ParticleCustomizer.style().name());
        p.setProperty("particle.intensity", Integer.toString(ParticleCustomizer.intensity()));
        try {
            Files.createDirectories(DIR);
            try (OutputStream out = Files.newOutputStream(file(slot))) { p.store(out, "FunnyVisuals preset " + slot); }
        } catch (IOException ignored) {}
    }
    public static void load(int slot) {
        if (!valid(slot) || !Files.exists(file(slot))) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file(slot))) { p.load(in); }
        catch (IOException ignored) { return; }
        for (VisualModule module : VisualModule.values())
            VisualSettings.set(module, Boolean.parseBoolean(p.getProperty(module.name(), "false")));
        try { ParticleCustomizer.setStyle(ParticleCustomizer.Style.valueOf(p.getProperty("particle.style", "HAPPY_VILLAGER"))); }
        catch (IllegalArgumentException ignored) {}
        try { ParticleCustomizer.setIntensity(Integer.parseInt(p.getProperty("particle.intensity", "1"))); }
        catch (NumberFormatException ignored) {}
    }
    public static boolean exists(int slot) { return valid(slot) && Files.exists(file(slot)); }
    private static Path file(int slot) { return DIR.resolve("preset-" + slot + ".properties"); }
    private static boolean valid(int slot) { return slot >= 1 && slot <= 3; }
}
