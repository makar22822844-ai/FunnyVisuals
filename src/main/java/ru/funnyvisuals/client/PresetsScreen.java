package ru.funnyvisuals.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class PresetsScreen extends Screen {
    private final Screen parent;
    public PresetsScreen(Screen parent) { super(Component.literal("FunnyVisuals — Presets")); this.parent = parent; }
    @Override protected void init() {
        clearWidgets();
        int c = width / 2, top = height / 2 - 65;
        for (int slot = 1; slot <= 3; slot++) {
            final int id = slot;
            int y = top + 30 + (slot - 1) * 28;
            addRenderableWidget(Button.builder(Component.literal("Слот " + slot + " · Сохранить"), b -> { VisualPresets.save(id); init(); })
                    .bounds(c - 125, y, 125, 20).build());
            Button load = Button.builder(Component.literal("Загрузить"), b -> { VisualPresets.load(id); init(); })
                    .bounds(c + 5, y, 120, 20).build();
            load.active = VisualPresets.exists(id);
            addRenderableWidget(load);
        }
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> minecraft.setScreen(parent))
                .bounds(c - 50, top + 125, 100, 20).build());
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xD9080D16);
        int c = width / 2, top = height / 2 - 65;
        g.fill(c - 145, top, c + 145, top + 160, 0xF018202D);
        g.fill(c - 145, top, c + 145, top + 3, 0xFF63D6B0);
        g.drawCenteredString(font, "CONFIGURATION PRESETS", c, top + 12, 0xFFFFFFFF);
        g.drawCenteredString(font, "Сохраняются модули и настройки частиц", c, top + 108, 0xFF9EADBF);
        super.render(g, mx, my, pt);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == 256) { minecraft.setScreen(parent); return true; }
        return super.keyPressed(event);
    }
    @Override public boolean isPauseScreen() { return false; }
}
