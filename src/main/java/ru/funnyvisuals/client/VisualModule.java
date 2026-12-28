package ru.funnyvisuals.client;

public enum VisualModule {
    FULLBRIGHT("Fullbright", "Повышенная яркость"),
    TRAILS("Трейлы", "Следы движения игрока"),
    WORLD_PARTICLES("World Particles", "Частицы вокруг игрока"),
    PARTICLE_CUSTOMIZER("Particle Customizer", "Настройка типа и интенсивности частиц"),
    DAMAGE_TINT("Тонирование урона", "Красный экран при получении урона"),
    ARMOR_HUD("ArmorHUD", "Состояние брони на HUD"),
    BINDS("Active Binds", "Список включённых модулей"),
    COOLDOWNS("Кулдаун атаки", "Индикатор перезарядки атаки"),
    FPS("FPS", "Счётчик кадров"),
    COORDS("Координаты", "Позиция игрока"),
    TARGET_INFO("Target Info", "Информация о существе под прицелом"),
    WAYPOINTS("Waypoints", "Цветные метки и световые маяки"),
    SKY("Небо и туман", "Скоро: цветовые палитры мира"),
    TIME("Время суток", "Скоро: клиентское время"),
    ESP("ESP", "Скоро: подсветка сущностей"),
    ENTITY_BOXES("Entity Boxes", "Скоро: контуры сущностей"),
    HIT_SOUNDS("Звуки ударов", "Скоро: звуковые наборы"),
    HAND_ANIMATION("Анимации рук", "Скоро: настройки рук"),
    SWORD_STYLE("Мечи", "Скоро: оформление предметов");

    private final String title;
    private final String description;
    VisualModule(String title, String description) { this.title = title; this.description = description; }
    public String title() { return title; }
    public String description() { return description; }

    public boolean implemented() {
        return switch (this) {
            case FULLBRIGHT, TRAILS, WORLD_PARTICLES, PARTICLE_CUSTOMIZER, DAMAGE_TINT,
                    ARMOR_HUD, BINDS, COOLDOWNS, FPS, COORDS, TARGET_INFO, WAYPOINTS -> true;
            default -> false;
        };
    }
}
