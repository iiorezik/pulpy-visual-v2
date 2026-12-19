package com.pulpy.visual;

public enum Module {
    ANIMATIONS("Animations", "Плавный хотбар и камера"),
    BLOCK_OVERLAY("Block Overlay", "Обводка и заливка блока"),
    HIT_COLOR("Hit Color", "Цвет врага при ударе"),
    FULLBRIGHT("Fullbright", "Яркость в тёмных местах"),
    TARGET_ESP("Target ESP", "Эффект вокруг цели"),
    CHINA_HAT("China Hat", "Китайская шляпа над головой"),
    JUMP_CIRCLES("Jump Circles", "Круги при прыжке"),
    NIMBUS("Nimbus", "Ангельский нимб"),
    FREELOOK("Freelook", "Удерживай Alt для обзора"),
    FPS_COUNTER("FPS Counter", "Счётчик FPS на экране"),
    PLAYER_MODEL("Player Model", "Модель Among Us"),
    KILL_EFFECT("Kill Effect", "Шахед при убийстве"),
    CUSTOM_SUN("Custom Sun", "Своё солнце"),
    CUSTOM_SKY("Custom Sky", "Своё небо"),
    TARGET_HEALTH("Target Health", "Здоровье цели"),
    WINGS("Animated Wings", "Анимированные крылья"),
    PET("Pet Companion", "Миньон рядом"),
    BLACK_HOLE("Black Hole", "Чёрная дыра над головой"),
    MINI_PLAYER("Miniature Player", "Мини-копия рядом"),
    RAINBOW("Rainbow", "Радужные цвета эффектов");

    public final String title;
    public final String desc;

    Module(String title, String desc) {
        this.title = title;
        this.desc = desc;
    }
}
