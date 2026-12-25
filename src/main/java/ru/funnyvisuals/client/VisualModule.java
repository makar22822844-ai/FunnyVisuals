package ru.funnyvisuals.client;

public enum VisualModule {
    SKY("Небо и туман", "Цветовые палитры мира"),
    TIME("Время суток", "Клиентское время"),
    ESP("ESP", "Подсветка сущностей"),
    ENTITY_BOXES("Entity Boxes", "Контуры и заливка сущностей"),
    FULLBRIGHT("Fullbright", "Повышенная яркость"),
    TRAILS("Трейлы", "Следы движения"),
    WORLD_PARTICLES("World Particles", "Мировые частицы"),
    HIT_SOUNDS("Звуки ударов", "Кастомные звуковые наборы"),
    HAND_ANIMATION("Анимации рук", "Настройки левой и правой руки"),
    SWORD_STYLE("Мечи", "Визуальная настройка предметов"),
    DAMAGE_TINT("Тонирование урона", "Цветовой эффект получения урона"),
    ARMOR_HUD("ArmorHUD", "Состояние брони на HUD"),
    BINDS("Бинды", "Отображение активных биндов"),
    COOLDOWNS("Кулдауны", "Отображение перезарядки предметов");

    private final String title;
    private final String description;

    VisualModule(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String title() { return title; }
    public String description() { return description; }
}
