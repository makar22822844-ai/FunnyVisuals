package ru.funnyvisuals.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudLayout.Element selected = HudLayout.Element.FPS;
    public HudEditorScreen(Screen parent) { super(Component.literal("FunnyVisuals HUD Editor")); this.parent = parent; }
    @Override protected void init() {
        clearWidgets();
        int c = width / 2, top = height / 2 - 105;
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> select(-1)).bounds(c - 135, top + 39, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> select(1)).bounds(c + 100, top + 39, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("↑"), b -> move(0, -5)).bounds(c - 17, top + 75, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("←"), b -> move(-5, 0)).bounds(c - 55, top + 99, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("↓"), b -> move(0, 5)).bounds(c - 17, top + 99, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("→"), b -> move(5, 0)).bounds(c + 21, top + 99, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("−"), b -> HudLayout.changeScale(selected, -0.1F)).bounds(c - 72, top + 142, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> HudLayout.changeScale(selected, 0.1F)).bounds(c + 37, top + 142, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Цвет"), b -> HudLayout.cycleColor(selected)).bounds(c - 17, top + 142, 54, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Сбросить элемент"), b -> HudLayout.reset(selected)).bounds(c - 140, top + 176, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose()).bounds(c + 28, top + 176, 112, 20).build());
    }
    private void select(int d) { HudLayout.Element[] all = HudLayout.Element.values(); selected = all[(selected.ordinal() + d + all.length) % all.length]; init(); }
    private void move(int dx, int dy) { HudLayout.move(selected, dx, dy, width, height); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xD9080D16);
        int left = width / 2 - 160, top = height / 2 - 105;
        g.fill(left, top, left + 320, top + 215, 0xF018202D);
        g.fill(left, top, left + 320, top + 3, 0xFF63D6B0);
        g.drawCenteredString(font, "РЕДАКТОР HUD", width / 2, top + 12, 0xFFFFFFFF);
        g.drawCenteredString(font, selected.title(), width / 2, top + 45, 0xFF63D6B0);
        g.drawCenteredString(font, "Позиция: X " + HudLayout.getX(selected, width) + "  Y " + HudLayout.getY(selected),
                width / 2, top + 128, 0xFFDCE6F2);
        g.drawCenteredString(font, "Масштаб: " + String.format(java.util.Locale.ROOT, "%.1fx", HudLayout.getScale(selected)),
                width / 2, top + 148, 0xFFDCE6F2);
        g.drawCenteredString(font, "Цвет текста: " + HudLayout.colorName(selected), width / 2, top + 164, 0xFF8292A6);
        super.render(g, mx, my, pt);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        int step = 2;
        if (key == GLFW.GLFW_KEY_LEFT) { move(-step, 0); return true; }
        if (key == GLFW.GLFW_KEY_RIGHT) { move(step, 0); return true; }
        if (key == GLFW.GLFW_KEY_UP) { move(0, -step); return true; }
        if (key == GLFW.GLFW_KEY_DOWN) { move(0, step); return true; }
        if (key == GLFW.GLFW_KEY_MINUS || key == GLFW.GLFW_KEY_KP_SUBTRACT) { HudLayout.changeScale(selected, -0.1F); return true; }
        if (key == GLFW.GLFW_KEY_EQUAL || key == GLFW.GLFW_KEY_KP_ADD) { HudLayout.changeScale(selected, 0.1F); return true; }
        return super.keyPressed(event);
    }
    @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
