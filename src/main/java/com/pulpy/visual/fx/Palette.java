package com.pulpy.visual.fx;

import com.pulpy.visual.Config;

/** Цветовые пресеты для Custom Sun и Custom Sky. */
public final class Palette {
    public static final String[] NAMES = {"Белый", "Сакура", "Голубой", "Закат", "Фиолетовый"};
    private static final int[] SUN = {0xFFFFFF, 0xFFB7D0, 0x8FD3FF, 0xFF9A5C, 0xA98BFF};
    private static final int[] SKY = {0xDCE3EA, 0xF7B6CF, 0x7EC8FF, 0xFF8A5C, 0x6B4FC8};

    private Palette() {}

    public static int sun() { return Colors.accent(0f, SUN[Math.floorMod(Config.sunColor, 5)]); }

    public static int sky() { return Colors.accent(0.5f, SKY[Math.floorMod(Config.skyColor, 5)]); }

    /** Подмешивает выбранный цвет неба к исходному, сохраняя смену дня и ночи. */
    public static int tintSky(int original) {
        float r = ((original >> 16) & 255) / 255f, g = ((original >> 8) & 255) / 255f, b = (original & 255) / 255f;
        float lum = 0.299f * r + 0.587f * g + 0.114f * b;
        float k = Math.max(0.08f, Math.min(1f, lum / 0.6f));
        int c = sky();
        int rr = (int) (((c >> 16) & 255) * k), gg = (int) (((c >> 8) & 255) * k), bb = (int) ((c & 255) * k);
        return 0xFF000000 | (rr << 16) | (gg << 8) | bb;
    }
}
