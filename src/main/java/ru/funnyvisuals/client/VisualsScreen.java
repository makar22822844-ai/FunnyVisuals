package ru.funnyvisuals.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.network.chat.Component;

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
    public VisualsScreen() { super(Component.literal("FunnyVisuals")); }

    @Override protected void init() {
        clearWidgets();
        int top = Math.max(12, (height - 320) / 2);
        int categoryY = top + 39, categoryWidth = 80, categoryGap = 5;
        Category[] categories = Category.values();
        int totalWidth = categories.length * categoryWidth + (categories.length - 1) * categoryGap;
        int categoryX = width / 2 - totalWidth / 2;
        for (Category item : categories) {
            String label = (category == item ? "• " : "") + item.title;
            addRenderableWidget(Button.builder(Component.literal(label), b -> { category = item; page = 0; init(); })
                    .bounds(categoryX, categoryY, categoryWidth, 20).build());
            categoryX += categoryWidth + categoryGap;
        }
        searchBox = new EditBox(font, width / 2 - 135, top + 68, 190, 20, Component.literal("Поиск модулей"));
        searchBox.setMaxLength(40); searchBox.setValue(searchText);
        searchBox.setHint(Component.literal("Найти модуль..."));
        searchBox.setResponder(value -> searchText = value);
        addRenderableWidget(searchBox);
        addRenderableWidget(Button.builder(Component.literal("Найти"), b -> { page = 0; init(); })
                .bounds(width / 2 + 60, top + 68, 55, 20).build());
        addRenderableWidget(Button.builder(Component.literal("HUD"), b -> minecraft.setScreen(new HudEditorScreen(this)))
                .bounds(width / 2 + 120, top + 68, 55, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Пресеты"), b -> minecraft.setScreen(new PresetsScreen(this)))
                .bounds(width / 2 + 180, top + 68, 75, 20).build());

        visibleModules = filteredModules();
        int pages = Math.max(1, (visibleModules.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.max(0, Math.min(page, pages - 1));
        int start = page * PER_PAGE, end = Math.min(start + PER_PAGE, visibleModules.size());
        addRenderableWidget(Button.builder(Component.literal("−"), b -> { VisualSettings.changeHudScale(-0.1F); init(); })
                .bounds(width / 2 - 62, top + 91, 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> { VisualSettings.changeHudScale(0.1F); init(); })
                .bounds(width / 2 + 34, top + 91, 28, 20).build());

        int gridTop = top + 117, cardWidth = 205, cardGap = 10;
        int gridLeft = width / 2 - (cardWidth * 2 + cardGap) / 2;
        for (int i = start; i < end; i++) {
            VisualModule module = visibleModules.get(i);
            int local = i - start, column = local % 2, row = local / 2;
            int x = gridLeft + column * (cardWidth + cardGap), y = gridTop + row * 53;
            String state = !module.implemented() ? "СКОРО" : (VisualSettings.enabled(module) ? "ВКЛ" : "ВЫКЛ");
            Button button = Button.builder(Component.literal(module.title() + "  ·  " + state), b -> {
                if (module == VisualModule.WAYPOINTS) {
                    VisualSettings.set(VisualModule.WAYPOINTS, true);
                    minecraft.setScreen(new WaypointsScreen(this));
                } else if (module == VisualModule.PARTICLE_CUSTOMIZER) {
                    minecraft.setScreen(new ParticleCustomizerScreen(this));
                } else if (module.implemented()) { VisualSettings.toggle(module); init(); }
            }).bounds(x, y, cardWidth, 22).build();
            button.active = module.implemented();
            addRenderableWidget(button);
        }
        int footerY = top + 287;
        addRenderableWidget(Button.builder(Component.literal("←"), b -> { page = Math.max(0, page - 1); init(); })
                .bounds(width / 2 - 145, footerY, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Сбросить всё"), b -> { VisualSettings.reset(); init(); })
                .bounds(width / 2 - 98, footerY, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(width / 2 + 20, footerY, 78, 20).build());
        addRenderableWidget(Button.builder(Component.literal("→"), b -> { if ((page + 1) * PER_PAGE < visibleModules.size()) page++; init(); })
                .bounds(width / 2 + 103, footerY, 42, 20).build());
    }

    private List<VisualModule> filteredModules() {
        String query = searchText.trim().toLowerCase();
        List<VisualModule> result = new ArrayList<>();
        for (VisualModule module : VisualModule.values()) {
            if (category != Category.ALL && categoryOf(module) != category) continue;
            if (!query.isEmpty() && !module.title().toLowerCase().contains(query)
                    && !module.description().toLowerCase().contains(query)) continue;
            result.add(module);
        }
        return result;
    }
    private Category categoryOf(VisualModule module) {
        return switch (module) {
            case SKY, TIME, WORLD_PARTICLES, TRAILS, WAYPOINTS, PARTICLE_CUSTOMIZER -> Category.WORLD;
            case ARMOR_HUD, BINDS, COOLDOWNS, FPS, COORDS, TARGET_INFO -> Category.HUD;
            case HAND_ANIMATION, SWORD_STYLE, HIT_SOUNDS, DAMAGE_TINT -> Category.PLAYER;
            case FULLBRIGHT, ESP, ENTITY_BOXES -> Category.EXTRA;
        };
    }
    private float uiScale() {
        // Scale the complete menu (panel, labels, buttons and button text) to the
        // available GUI resolution while keeping the original layout proportions.
        float fit = Math.min(width / 854.0F, height / 480.0F);
        return Math.max(0.70F, Math.min(1.65F, fit));
    }

    private double toLogicalX(double x) {
        return width / 2.0 + (x - width / 2.0) / uiScale();
    }

    private double toLogicalY(double y) {
        return height / 2.0 + (y - height / 2.0) / uiScale();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xD9080D16);
        float scale = uiScale();
        g.pose().pushMatrix();
        g.pose().translate(width / 2.0F, height / 2.0F);
        g.pose().scale(scale, scale);
        g.pose().translate(-width / 2.0F, -height / 2.0F);

        int left = (width - PANEL_WIDTH) / 2, top = Math.max(12, (height - 320) / 2);
        g.fill(left, top, left + PANEL_WIDTH, top + 320, 0xF018202D);
        g.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFF63D6B0);
        g.drawCenteredString(font, "FUNNYVISUALS", width / 2, top + 12, 0xFFFFFFFF);
        g.drawCenteredString(font, "Панель управления визуальными модулями", width / 2, top + 25, 0xFF9EADBF);
        g.drawCenteredString(font, "Масштаб HUD: " + String.format(java.util.Locale.ROOT, "%.1fx", VisualSettings.hudScale()),
                width / 2, top + 96, 0xFFB8C6D8);
        super.render(g, (int) Math.round(toLogicalX(mx)), (int) Math.round(toLogicalY(my)), pt);
        int pages = Math.max(1, (visibleModules.size() + PER_PAGE - 1) / PER_PAGE);
        g.drawCenteredString(font, visibleModules.isEmpty() ? "Ничего не найдено" : ("Страница " + (page + 1) + " / " + pages),
                width / 2, top + 267, 0xFFB8C6D8);
        g.drawCenteredString(font, "Настройки сохраняются автоматически", width / 2, top + 311, 0xFF8292A6);
        g.pose().popMatrix();
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        MouseButtonEvent scaled = new MouseButtonEvent(
                toLogicalX(event.x()), toLogicalY(event.y()), event.buttonInfo());
        return super.mouseClicked(scaled, doubleClick);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        MouseButtonEvent scaled = new MouseButtonEvent(
                toLogicalX(event.x()), toLogicalY(event.y()), event.buttonInfo());
        return super.mouseReleased(scaled);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        float scale = uiScale();
        MouseButtonEvent scaled = new MouseButtonEvent(
                toLogicalX(event.x()), toLogicalY(event.y()), event.buttonInfo());
        return super.mouseDragged(scaled, dragX / scale, dragY / scale);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return super.mouseScrolled(toLogicalX(mouseX), toLogicalY(mouseY), scrollX, scrollY);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (searchBox != null && searchBox.isFocused() && (key == 257 || key == 335)) { page = 0; init(); return true; }
        if (key == 256) { onClose(); return true; }
        return super.keyPressed(event);
    }
    @Override public boolean charTyped(CharacterEvent event) { return super.charTyped(event); }
    @Override public void onClose() { if (minecraft != null) minecraft.setScreen(null); }
    @Override public boolean isPauseScreen() { return false; }
}
