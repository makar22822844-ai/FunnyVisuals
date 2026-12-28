package ru.funnyvisuals.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.network.chat.Component;

/** Main FunnyVisuals control panel. */
public final class VisualsScreen extends Screen {
    private static final int PER_PAGE = 6;
    private static final int PANEL_WIDTH = 430;

    private Category category = Category.ALL;
    private int page;
    private String searchText = "";
    private EditBox searchBox;
    private List<VisualModule> visibleModules = List.of();

    private enum Category {
        ALL("Все"), WORLD("Мир"), HUD("HUD"), PLAYER("Игрок"), EXTRA("Другое");
        private final String title;
        Category(String title) { this.title = title; }
    }

    public VisualsScreen() {
        super(Component.literal("FunnyVisuals"));
    }

    @Override
    protected void init() {
        clearWidgets();
        int left = (width - PANEL_WIDTH) / 2;
        int top = Math.max(12, (height - 300) / 2);

        // Category navigation
        int categoryY = top + 39;
        int categoryWidth = 80;
        int categoryGap = 5;
        Category[] categories = Category.values();
        int totalWidth = categories.length * categoryWidth + (categories.length - 1) * categoryGap;
        int categoryX = width / 2 - totalWidth / 2;
        for (Category item : categories) {
            String label = (category == item ? "• " : "") + item.title;
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                category = item;
                page = 0;
                init();
            }).bounds(categoryX, categoryY, categoryWidth, 20).build());
            categoryX += categoryWidth + categoryGap;
        }

        // Search field. Search is applied by pressing the button or Enter.
        searchBox = new EditBox(font, width / 2 - 135, top + 68, 215, 20,
                Component.literal("Поиск модулей"));
        searchBox.setMaxLength(40);
        searchBox.setValue(searchText);
        searchBox.setHint(Component.literal("Найти модуль..."));
        searchBox.setResponder(value -> searchText = value);
        addRenderableWidget(searchBox);
        addRenderableWidget(Button.builder(Component.literal("Найти"), b -> {
            page = 0;
            init();
        }).bounds(width / 2 + 85, top + 68, 55, 20).build());
        addRenderableWidget(Button.builder(Component.literal("HUD"), b ->
                minecraft.setScreen(new HudEditorScreen(this)))
                .bounds(width / 2 + 145, top + 68, 60, 20).build());

        visibleModules = filteredModules();
        int pages = Math.max(1, (visibleModules.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.max(0, Math.min(page, pages - 1));
        int start = page * PER_PAGE;
        int end = Math.min(start + PER_PAGE, visibleModules.size());

        int gridTop = top + 101;
        int cardWidth = 205;
        int cardGap = 10;
        int gridLeft = width / 2 - (cardWidth * 2 + cardGap) / 2;
        for (int i = start; i < end; i++) {
            VisualModule module = visibleModules.get(i);
            int local = i - start;
            int column = local % 2;
            int row = local / 2;
            int x = gridLeft + column * (cardWidth + cardGap);
            int y = gridTop + row * 53;

            String state = !module.implemented() ? "СКОРО" :
                    (VisualSettings.enabled(module) ? "ВКЛ" : "ВЫКЛ");
            String label = module.title() + "  ·  " + state;
            Button button = Button.builder(Component.literal(label), b -> {
                if (module == VisualModule.WAYPOINTS) {
                    VisualSettings.set(VisualModule.WAYPOINTS, true);
                    minecraft.setScreen(new WaypointsScreen(this));
                } else if (module.implemented()) {
                    VisualSettings.toggle(module);
                    init();
                }
            }).bounds(x, y, cardWidth, 22).build();
            button.active = module.implemented();
            addRenderableWidget(button);
        }

        int footerY = top + 269;
        addRenderableWidget(Button.builder(Component.literal("←"), b -> {
            page = Math.max(0, page - 1);
            init();
        }).bounds(width / 2 - 145, footerY, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Сбросить всё"), b -> {
            VisualSettings.reset();
            init();
        }).bounds(width / 2 - 98, footerY, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(width / 2 + 20, footerY, 78, 20).build());
        addRenderableWidget(Button.builder(Component.literal("→"), b -> {
            if ((page + 1) * PER_PAGE < visibleModules.size()) page++;
            init();
        }).bounds(width / 2 + 103, footerY, 42, 20).build());
    }

    private List<VisualModule> filteredModules() {
        String query = searchText.trim().toLowerCase();
        List<VisualModule> result = new ArrayList<>();
        for (VisualModule module : VisualModule.values()) {
            if (category != Category.ALL && categoryOf(module) != category) continue;
            if (!query.isEmpty()
                    && !module.title().toLowerCase().contains(query)
                    && !module.description().toLowerCase().contains(query)) continue;
            result.add(module);
        }
        return result;
    }

    private Category categoryOf(VisualModule module) {
        return switch (module) {
            case SKY, TIME, WORLD_PARTICLES, TRAILS, WAYPOINTS -> Category.WORLD;
            case ARMOR_HUD, BINDS, COOLDOWNS, FPS, COORDS, TARGET_INFO -> Category.HUD;
            case HAND_ANIMATION, SWORD_STYLE, HIT_SOUNDS, DAMAGE_TINT -> Category.PLAYER;
            case FULLBRIGHT, ESP, ENTITY_BOXES -> Category.EXTRA;
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD9080D16);
        int left = (width - PANEL_WIDTH) / 2;
        int top = Math.max(12, (height - 300) / 2);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 300, 0xF018202D);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFF63D6B0);
        graphics.drawCenteredString(font, "FUNNYVISUALS", width / 2, top + 12, 0xFFFFFFFF);
        graphics.drawCenteredString(font, "Панель управления визуальными модулями", width / 2,
                top + 25, 0xFF9EADBF);

        super.render(graphics, mouseX, mouseY, partialTick);

        int pages = Math.max(1, (visibleModules.size() + PER_PAGE - 1) / PER_PAGE);
        graphics.drawCenteredString(font,
                visibleModules.isEmpty() ? "Ничего не найдено" : ("Страница " + (page + 1) + " / " + pages),
                width / 2, top + 249, 0xFFB8C6D8);
        graphics.drawCenteredString(font, "Настройки сохраняются автоматически", width / 2,
                top + 291, 0xFF8292A6);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();

        if (searchBox != null && searchBox.isFocused()
                && (keyCode == 257 || keyCode == 335)) {
            page = 0;
            init();
            return true;
        }
        if (keyCode == 256) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return super.charTyped(event);
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
