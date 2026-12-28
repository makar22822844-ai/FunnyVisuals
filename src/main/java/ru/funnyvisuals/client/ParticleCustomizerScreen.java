package ru.funnyvisuals.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class ParticleCustomizerScreen extends Screen {
    private final Screen parent;
    public ParticleCustomizerScreen(Screen parent) { super(Component.literal("FunnyVisuals — Particle Customizer")); this.parent = parent; }
    @Override protected void init() {
        int c = width / 2, top = height / 2 - 65;
        addRenderableWidget(Button.builder(Component.literal("Следующий тип частиц"), b -> { ParticleCustomizer.nextStyle(); init(); })
                .bounds(c - 105, top + 28, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("−"), b -> { ParticleCustomizer.changeIntensity(-1); init(); })
                .bounds(c - 75, top + 62, 45, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> { ParticleCustomizer.changeIntensity(1); init(); })
                .bounds(c + 30, top + 62, 45, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> minecraft.setScreen(parent))
                .bounds(c - 50, top + 100, 100, 20).build());
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xD9080D16);
        int c = width / 2, top = height / 2 - 65;
        g.fill(c - 130, top, c + 130, top + 145, 0xF018202D);
        g.fill(c - 130, top, c + 130, top + 3, 0xFF63D6B0);
        g.drawCenteredString(font, "PARTICLE CUSTOMIZER", c, top + 12, 0xFFFFFFFF);
        g.drawCenteredString(font, "Тип: " + ParticleCustomizer.style().title(), c, top + 54, 0xFFB7F7D8);
        g.drawCenteredString(font, "Интенсивность: " + ParticleCustomizer.intensity() + " / 4", c, top + 88, 0xFFDCE6F2);
        super.render(g, mx, my, pt);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == 256) { minecraft.setScreen(parent); return true; }
        return super.keyPressed(event);
    }
    @Override public boolean isPauseScreen() { return false; }
}
