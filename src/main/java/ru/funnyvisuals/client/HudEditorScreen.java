package ru.funnyvisuals.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Simple keyboard/button driven editor for HUD element positions and scale. */
public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudLayout.Element selected = HudLayout.Element.FPS;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("FunnyVisuals HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        int center = width / 2;
        int top = height / 2 - 105;

        addRenderableWidget(Button.builder(Component.literal("‹"), button -> select(-1))
                .bounds(center - 135, top + 39, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("›"), button -> select(1))
                .bounds(center + 100, top + 39, 35, 20).build());

        addRenderableWidget(Button.builder(Component.literal("↑"), button -> move(0, -5))
                .bounds(center - 17, top + 75, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("←"), button -> move(-5, 0))
                .bounds(center - 55, top + 99, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("↓"), button -> move(0, 5))
                .bounds(center - 17, top + 99, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("→"), button -> move(5, 0))
                .bounds(center + 21, top + 99, 34, 20).build());

        addRenderableWidget(Button.builder(Component.literal("−"), button -> HudLayout.changeScale(selected, -0.1F))
                .bounds(center - 72, top + 142, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> HudLayout.changeScale(selected, 0.1F))
                .bounds(center + 37, top + 142, 35, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Сбросить элемент"), button -> HudLayout.reset(selected))
                .bounds(center - 140, top + 176, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), button -> onClose())
                .bounds(center + 28, top + 176, 112, 20).build());
    }

    private void select(int direction) {
        HudLayout.Element[] elements = HudLayout.Element.values();
        int index = (selected.ordinal() + direction + elements.length) % elements.length;
        selected = elements[index];
        init();
    }

    private void move(int dx, int dy) {
        HudLayout.move(selected, dx, dy, width, height);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD9080D16);
        int left = width / 2 - 160;
        int top = height / 2 - 105;
        graphics.fill(left, top, left + 320, top + 215, 0xF018202D);
        graphics.fill(left, top, left + 320, top + 3, 0xFF63D6B0);
        graphics.drawCenteredString(font, "РЕДАКТОР HUD", width / 2, top + 12, 0xFFFFFFFF);
        graphics.drawCenteredString(font, selected.title(), width / 2, top + 45, 0xFF63D6B0);

        int x = HudLayout.getX(selected, width);
        int y = HudLayout.getY(selected);
        float scale = HudLayout.getScale(selected);
        graphics.drawCenteredString(font, "Позиция: X " + x + "  Y " + y, width / 2, top + 128, 0xFFDCE6F2);
        graphics.drawCenteredString(font, "Масштаб: " + String.format(java.util.Locale.ROOT, "%.1fx", scale),
                width / 2, top + 148, 0xFFDCE6F2);
        graphics.drawCenteredString(font, "Стрелки на клавиатуре: перемещение на 2 px", width / 2,
                top + 164, 0xFF8292A6);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        int step = 2;
        if (key == GLFW.GLFW_KEY_LEFT) { move(-step, 0); return true; }
        if (key == GLFW.GLFW_KEY_RIGHT) { move(step, 0); return true; }
        if (key == GLFW.GLFW_KEY_UP) { move(0, -step); return true; }
        if (key == GLFW.GLFW_KEY_DOWN) { move(0, step); return true; }
        if (key == GLFW.GLFW_KEY_MINUS || key == GLFW.GLFW_KEY_KP_SUBTRACT) {
            HudLayout.changeScale(selected, -0.1F);
            return true;
        }
        if (key == GLFW.GLFW_KEY_EQUAL || key == GLFW.GLFW_KEY_KP_ADD) {
            HudLayout.changeScale(selected, 0.1F);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
