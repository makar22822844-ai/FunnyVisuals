package ru.funnyvisuals.client;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class WaypointsScreen extends Screen {
    private final Screen parent;
    private EditBox nameBox;
    private int page;
    public WaypointsScreen(Screen parent) { super(Component.literal("FunnyVisuals — Waypoints")); this.parent = parent; }
    @Override protected void init() {
        clearWidgets();
        int c = width / 2, top = Math.max(20, (height - 250) / 2);
        nameBox = new EditBox(font, c - 145, top + 36, 200, 20, Component.literal("Название метки"));
        nameBox.setMaxLength(32); nameBox.setHint(Component.literal("Например: Дом"));
        addRenderableWidget(nameBox);
        addRenderableWidget(Button.builder(Component.literal("Создать здесь"), b -> { WaypointManager.addCurrent(nameBox.getValue()); init(); })
                .bounds(c + 62, top + 36, 105, 20).build());
        List<WaypointManager.Waypoint> points = WaypointManager.all();
        int start = page * 6, end = Math.min(start + 6, points.size());
        for (int i = start; i < end; i++) {
            WaypointManager.Waypoint point = points.get(i);
            int y = top + 68 + (i - start) * 25;
            boolean selected = WaypointManager.selected() != null && WaypointManager.selected().id().equals(point.id());
            String label = (selected ? "▶ " : "") + point.name();
            addRenderableWidget(Button.builder(Component.literal(label), b -> { WaypointManager.select(point.id()); init(); })
                    .bounds(c - 145, y, 170, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Цвет выбранной"), b -> { WaypointManager.cycleSelectedColor(); init(); })
                .bounds(c + 30, top + 68, 137, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Удалить выбранную"), b -> { WaypointManager.removeSelected(); init(); })
                .bounds(c + 30, top + 93, 137, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> minecraft.setScreen(parent))
                .bounds(c - 145, top + 225, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("←"), b -> { page = Math.max(0, page - 1); init(); })
                .bounds(c - 145, top + 195, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("→"), b -> { if ((page + 1) * 6 < points.size()) page++; init(); })
                .bounds(c - 100, top + 195, 40, 20).build());
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xD9080D16);
        int c = width / 2, top = Math.max(20, (height - 250) / 2);
        g.fill(c - 175, top, c + 175, top + 260, 0xF018202D);
        g.fill(c - 175, top, c + 175, top + 3, 0xFF63D6B0);
        g.drawCenteredString(font, "WAYPOINTS 2.0", c, top + 12, 0xFFFFFFFF);
        g.drawCenteredString(font, "Метки с цветом и частицами-маяками", c, top + 23, 0xFF9EADBF);
        super.render(g, mx, my, pt);
        List<WaypointManager.Waypoint> points = WaypointManager.all();
        if (points.isEmpty()) g.drawCenteredString(font, "Пока нет меток", c, top + 115, 0xFFB8C6D8);
        for (int i = page * 6; i < Math.min(page * 6 + 6, points.size()); i++) {
            WaypointManager.Waypoint p = points.get(i);
            double distance = WaypointManager.distanceTo(p);
            String d = distance < 0 ? "другой мир" : Math.round(distance) + " блоков";
            g.drawString(font, d + " · " + WaypointManager.colorName(p), c + 35, top + 73 + (i - page * 6) * 25,
                    WaypointManager.colorRgb(p), false);
        }
    }
    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == 256) { minecraft.setScreen(parent); return true; }
        return super.keyPressed(event);
    }
    @Override public boolean isPauseScreen() { return false; }
}
