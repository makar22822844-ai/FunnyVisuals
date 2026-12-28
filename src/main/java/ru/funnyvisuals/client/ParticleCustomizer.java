package ru.funnyvisuals.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.fml.loading.FMLPaths;

public final class ParticleCustomizer {
    public enum Style {
        HAPPY_VILLAGER("Зелёные искры", ParticleTypes.HAPPY_VILLAGER),
        END_ROD("Светящиеся", ParticleTypes.END_ROD),
        SOUL("Душевное пламя", ParticleTypes.SOUL_FIRE_FLAME),
        WITCH("Магические", ParticleTypes.WITCH);
        private final String title;
        private final ParticleOptions particle;
        Style(String title, ParticleOptions particle) { this.title = title; this.particle = particle; }
        public String title() { return title; }
        public ParticleOptions particle() { return particle; }
    }

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("funnyvisuals-particles.properties");
    private static Style style = Style.HAPPY_VILLAGER;
    private static int intensity = 1;
    static { load(); }
    private ParticleCustomizer() {}
    public static Style style() { return style; }
    public static int intensity() { return intensity; }
    public static void nextStyle() {
        Style[] values = Style.values();
        style = values[(style.ordinal() + 1) % values.length];
        save();
    }
    public static void setStyle(Style value) { if (value != null) { style = value; save(); } }
    public static void changeIntensity(int amount) { setIntensity(intensity + amount); }
    public static void setIntensity(int value) { intensity = Math.max(1, Math.min(4, value)); save(); }

    private static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
            catch (IOException ignored) { return; }
        }
        try { style = Style.valueOf(p.getProperty("style", style.name())); }
        catch (IllegalArgumentException ignored) { style = Style.HAPPY_VILLAGER; }
        try { intensity = Math.max(1, Math.min(4, Integer.parseInt(p.getProperty("intensity", "1")))); }
        catch (NumberFormatException ignored) { intensity = 1; }
    }
    private static void save() {
        Properties p = new Properties();
        p.setProperty("style", style.name());
        p.setProperty("intensity", Integer.toString(intensity));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "FunnyVisuals particle settings"); }
        } catch (IOException ignored) {}
    }
}
