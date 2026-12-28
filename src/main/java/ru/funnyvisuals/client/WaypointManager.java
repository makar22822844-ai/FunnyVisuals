package ru.funnyvisuals.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.fml.loading.FMLPaths;

public final class WaypointManager {
    public record Waypoint(String id, String name, String dimension, double x, double y, double z, int color) {}
    private static final int[] COLORS = { 0xFF63D6B0, 0xFF55C8FF, 0xFFFFC45C, 0xFFC58BFF, 0xFFFF7777 };
    private static final String[] COLOR_NAMES = { "Мятный", "Голубой", "Золотой", "Фиолетовый", "Красный" };
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("funnyvisuals-waypoints.properties");
    private static final List<Waypoint> POINTS = new ArrayList<>();
    private static String selectedId;
    static { load(); }
    private WaypointManager() {}
    public static List<Waypoint> all() { return Collections.unmodifiableList(POINTS); }
    public static Waypoint selected() {
        for (Waypoint point : POINTS) if (point.id().equals(selectedId)) return point;
        return null;
    }
    public static void addCurrent(String name) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) clean = "Метка " + (POINTS.size() + 1);
        Waypoint point = new Waypoint(UUID.randomUUID().toString(), clean, mc.level.dimension().toString(),
                mc.player.getX(), mc.player.getY(), mc.player.getZ(), 0);
        POINTS.add(point); selectedId = point.id(); save();
    }
    public static void select(String id) { selectedId = id; save(); }
    public static void cycleSelectedColor() {
        Waypoint old = selected();
        if (old == null) return;
        int next = (old.color() + 1) % COLORS.length;
        replace(new Waypoint(old.id(), old.name(), old.dimension(), old.x(), old.y(), old.z(), next));
        save();
    }
    private static void replace(Waypoint updated) {
        for (int i = 0; i < POINTS.size(); i++) if (POINTS.get(i).id().equals(updated.id())) { POINTS.set(i, updated); return; }
    }
    public static String colorName(Waypoint point) { return COLOR_NAMES[Math.floorMod(point.color(), COLORS.length)]; }
    public static int colorRgb(Waypoint point) { return COLORS[Math.floorMod(point.color(), COLORS.length)]; }
    public static ParticleOptions beamParticle(Waypoint point) {
        return switch (Math.floorMod(point.color(), COLORS.length)) {
            case 1 -> ParticleTypes.END_ROD;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> ParticleTypes.WITCH;
            case 4 -> ParticleTypes.SOUL_FIRE_FLAME;
            default -> ParticleTypes.HAPPY_VILLAGER;
        };
    }
    public static void removeSelected() {
        if (selectedId == null) return;
        POINTS.removeIf(point -> point.id().equals(selectedId));
        selectedId = POINTS.isEmpty() ? null : POINTS.get(0).id();
        save();
    }
    public static double distanceTo(Waypoint point) {
        Minecraft mc = Minecraft.getInstance();
        if (point == null || mc.player == null || mc.level == null) return -1;
        if (!point.dimension().equals(mc.level.dimension().toString())) return -1;
        double dx = point.x() - mc.player.getX(), dz = point.z() - mc.player.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }
    public static String directionTo(Waypoint point) {
        Minecraft mc = Minecraft.getInstance();
        if (point == null || mc.player == null) return "";
        double dx = point.x() - mc.player.getX(), dz = point.z() - mc.player.getZ();
        double angle = Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYRot();
        angle = ((angle % 360) + 360) % 360;
        String[] arrows = { "↑", "↗", "→", "↘", "↓", "↙", "←", "↖" };
        return arrows[(int)Math.round(angle / 45.0) % 8];
    }
    private static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
            catch (IOException ignored) { return; }
        }
        int count;
        try { count = Integer.parseInt(p.getProperty("count", "0")); } catch (NumberFormatException e) { count = 0; }
        for (int i = 0; i < count; i++) {
            String prefix = "point." + i + ".";
            try {
                POINTS.add(new Waypoint(p.getProperty(prefix + "id"), p.getProperty(prefix + "name", "Метка"),
                        p.getProperty(prefix + "dimension", ""), Double.parseDouble(p.getProperty(prefix + "x")),
                        Double.parseDouble(p.getProperty(prefix + "y")), Double.parseDouble(p.getProperty(prefix + "z")),
                        Integer.parseInt(p.getProperty(prefix + "color", "0"))));
            } catch (RuntimeException ignored) {}
        }
        selectedId = p.getProperty("selected");
        if (selected() == null && !POINTS.isEmpty()) selectedId = POINTS.get(0).id();
    }
    private static void save() {
        Properties p = new Properties();
        p.setProperty("count", Integer.toString(POINTS.size()));
        if (selectedId != null) p.setProperty("selected", selectedId);
        for (int i = 0; i < POINTS.size(); i++) {
            Waypoint w = POINTS.get(i); String prefix = "point." + i + ".";
            p.setProperty(prefix + "id", w.id()); p.setProperty(prefix + "name", w.name());
            p.setProperty(prefix + "dimension", w.dimension()); p.setProperty(prefix + "x", Double.toString(w.x()));
            p.setProperty(prefix + "y", Double.toString(w.y())); p.setProperty(prefix + "z", Double.toString(w.z()));
            p.setProperty(prefix + "color", Integer.toString(w.color()));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "FunnyVisuals Waypoints"); }
        } catch (IOException ignored) {}
    }
}
