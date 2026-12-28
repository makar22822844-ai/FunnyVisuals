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

/** Stores editable HUD positions and scales on the client. */
public final class HudLayout {
    public enum Element {
        FPS("FPS", 8, 8),
        COORDS("Координаты", 8, 21),
        WAYPOINTS("Waypoints", 8, 34),
        COOLDOWNS("Кулдаун атаки", 8, 49),
        ARMOR("ArmorHUD", 8, 64),
        TARGET_INFO("Target Info", 8, 88),
        BINDS("Active Binds", -1, 8);

        private final String title;
        private final int defaultX;
        private final int defaultY;

        Element(String title, int defaultX, int defaultY) {
            this.title = title;
            this.defaultX = defaultX;
            this.defaultY = defaultY;
        }

        public String title() {
            return title;
        }
    }

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("funnyvisuals-hud.properties");
    private static final Map<Element, Integer> X = new EnumMap<>(Element.class);
    private static final Map<Element, Integer> Y = new EnumMap<>(Element.class);
    private static final Map<Element, Float> SCALE = new EnumMap<>(Element.class);

    static {
        load();
    }

    private HudLayout() {}

    public static int getX(Element element, int screenWidth) {
        return X.getOrDefault(element, element.defaultX < 0 ? Math.max(0, screenWidth - 120) : element.defaultX);
    }

    public static int getY(Element element) {
        return Y.getOrDefault(element, element.defaultY);
    }

    public static float getScale(Element element) {
        return SCALE.getOrDefault(element, 1.0F);
    }

    public static void move(Element element, int dx, int dy, int screenWidth, int screenHeight) {
        int newX = clamp(getX(element, screenWidth) + dx, 0, Math.max(0, screenWidth - 20));
        int newY = clamp(getY(element) + dy, 0, Math.max(0, screenHeight - 12));
        X.put(element, newX);
        Y.put(element, newY);
        save();
    }

    public static void changeScale(Element element, float amount) {
        float value = Math.max(0.5F, Math.min(2.0F, getScale(element) + amount));
        SCALE.put(element, Math.round(value * 10.0F) / 10.0F);
        save();
    }

    public static void reset(Element element) {
        X.remove(element);
        Y.remove(element);
        SCALE.remove(element);
        save();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void load() {
        Properties properties = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                properties.load(in);
            } catch (IOException ignored) {
            }
        }

        for (Element element : Element.values()) {
            String prefix = element.name();
            String x = properties.getProperty(prefix + ".x");
            String y = properties.getProperty(prefix + ".y");
            String scale = properties.getProperty(prefix + ".scale");
            try { if (x != null) X.put(element, Integer.parseInt(x)); } catch (NumberFormatException ignored) {}
            try { if (y != null) Y.put(element, Integer.parseInt(y)); } catch (NumberFormatException ignored) {}
            try { if (scale != null) SCALE.put(element, Float.parseFloat(scale)); } catch (NumberFormatException ignored) {}
        }
    }

    private static void save() {
        Properties properties = new Properties();
        for (Element element : Element.values()) {
            if (X.containsKey(element)) properties.setProperty(element.name() + ".x", X.get(element).toString());
            if (Y.containsKey(element)) properties.setProperty(element.name() + ".y", Y.get(element).toString());
            if (SCALE.containsKey(element)) properties.setProperty(element.name() + ".scale", SCALE.get(element).toString());
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                properties.store(out, "FunnyVisuals HUD layout");
            }
        } catch (IOException ignored) {
        }
    }
}
