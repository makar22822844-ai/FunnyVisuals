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

public final class HudLayout {
    public enum Element {
        FPS("FPS", 8, 8), COORDS("Координаты", 8, 21), WAYPOINTS("Waypoints", 8, 34),
        COOLDOWNS("Кулдаун атаки", 8, 49), ARMOR("ArmorHUD", 8, 64),
        TARGET_INFO("Target Info", 8, 88), BINDS("Active Binds", -1, 8);
        private final String title; private final int defaultX; private final int defaultY;
        Element(String title, int x, int y) { this.title = title; defaultX = x; defaultY = y; }
        public String title() { return title; }
    }
    private static final int[] COLORS = { 0xFFFFFF, 0x63D6B0, 0x55C8FF, 0xFFC45C, 0xC58BFF, 0xFF7777 };
    private static final String[] COLOR_NAMES = { "Белый", "Мятный", "Голубой", "Золотой", "Фиолетовый", "Красный" };
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("funnyvisuals-hud.properties");
    private static final Map<Element, Integer> X = new EnumMap<>(Element.class), Y = new EnumMap<>(Element.class),
            COLOR = new EnumMap<>(Element.class);
    private static final Map<Element, Float> SCALE = new EnumMap<>(Element.class);
    static { load(); }
    private HudLayout() {}
    public static int getX(Element e, int w) { return X.getOrDefault(e, e.defaultX < 0 ? Math.max(0, w - 120) : e.defaultX); }
    public static int getY(Element e) { return Y.getOrDefault(e, e.defaultY); }
    public static float getScale(Element e) { return SCALE.getOrDefault(e, 1.0F) * VisualSettings.hudScale(); }
    public static int getColor(Element e, int fallback) { int i = COLOR.getOrDefault(e, -1); return i < 0 ? fallback : COLORS[Math.floorMod(i, COLORS.length)]; }
    public static String colorName(Element e) { int i = COLOR.getOrDefault(e, 0); return COLOR_NAMES[Math.floorMod(i, COLOR_NAMES.length)]; }
    public static void cycleColor(Element e) { COLOR.put(e, (COLOR.getOrDefault(e, -1) + 1) % COLORS.length); save(); }
    public static void move(Element e, int dx, int dy, int w, int h) {
        X.put(e, clamp(getX(e, w) + dx, 0, Math.max(0, w - 20)));
        Y.put(e, clamp(getY(e) + dy, 0, Math.max(0, h - 12))); save();
    }
    public static void changeScale(Element e, float amount) {
        float v = Math.max(0.5F, Math.min(2.0F, getScale(e) + amount));
        SCALE.put(e, Math.round(v * 10.0F) / 10.0F); save();
    }
    public static void reset(Element e) { X.remove(e); Y.remove(e); SCALE.remove(e); COLOR.remove(e); save(); }
    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
    private static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) try (InputStream in = Files.newInputStream(FILE)) { p.load(in); } catch (IOException ignored) {}
        for (Element e : Element.values()) {
            String n = e.name();
            try { if (p.getProperty(n + ".x") != null) X.put(e, Integer.parseInt(p.getProperty(n + ".x"))); } catch (NumberFormatException ignored) {}
            try { if (p.getProperty(n + ".y") != null) Y.put(e, Integer.parseInt(p.getProperty(n + ".y"))); } catch (NumberFormatException ignored) {}
            try { if (p.getProperty(n + ".scale") != null) SCALE.put(e, Float.parseFloat(p.getProperty(n + ".scale"))); } catch (NumberFormatException ignored) {}
            try { if (p.getProperty(n + ".color") != null) COLOR.put(e, Integer.parseInt(p.getProperty(n + ".color"))); } catch (NumberFormatException ignored) {}
        }
    }
    private static void save() {
        Properties p = new Properties();
        for (Element e : Element.values()) {
            if (X.containsKey(e)) p.setProperty(e.name() + ".x", X.get(e).toString());
            if (Y.containsKey(e)) p.setProperty(e.name() + ".y", Y.get(e).toString());
            if (SCALE.containsKey(e)) p.setProperty(e.name() + ".scale", SCALE.get(e).toString());
            if (COLOR.containsKey(e)) p.setProperty(e.name() + ".color", COLOR.get(e).toString());
        }
        try { Files.createDirectories(FILE.getParent()); try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "FunnyVisuals HUD layout"); } }
        catch (IOException ignored) {}
    }
}
