package ru.funnyvisuals.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VisualsScreen extends Screen {
    private int page;
    private static final int PER_PAGE = 7;

    public VisualsScreen() {
        super(Component.literal("FunnyVisuals"));
    }

    @Override
    protected void init() {
        clearWidgets();
        VisualModule[] modules = VisualModule.values();
        int start = page * PER_PAGE;
        int end = Math.min(start + PER_PAGE, modules.length);
        int y = 48;
        for (int i = start; i < end; i++) {
            VisualModule module = modules[i];
            String state = VisualSettings.enabled(module) ? "§aВКЛ" : "§cВЫКЛ";
            addRenderableWidget(Button.builder(
                    Component.literal(module.title() + "  " + state),
                    button -> {
                        VisualSettings.toggle(module);
                        init();
                    }).bounds(width / 2 - 115, y, 230, 22).build());
            y += 27;
        }
        addRenderableWidget(Button.builder(Component.literal("←"), b -> { page = Math.max(0, page - 1); init(); })
                .bounds(width / 2 - 115, height - 31, 45, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Сбросить"), b -> { VisualSettings.reset(); init(); })
                .bounds(width / 2 - 65, height - 31, 130, 20).build());
        addRenderableWidget(Button.builder(Component.literal("→"), b -> {
            if ((page + 1) * PER_PAGE < modules.length) page++;
            init();
        }).bounds(width / 2 + 70, height - 31, 45, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Avoid Screen.renderBackground(): in Minecraft 1.21.11 it may request
        // a second blur pass in the same frame when other mods also blur screens.
        graphics.fill(0, 0, this.width, this.height, 0xC0101018);
        graphics.drawCenteredString(font, title, width / 2, 20, 0xFFFFFF);
        graphics.drawCenteredString(font, "Клиентские визуальные модули", width / 2, 33, 0xA9B7C6);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
