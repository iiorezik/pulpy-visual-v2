package com.pulpy.visual.gui;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import com.pulpy.visual.PulpyVisual;
import com.pulpy.visual.fx.HitColor;
import com.pulpy.visual.fx.Palette;
import com.pulpy.visual.License;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Меню Pulpy Visual. Клики читаются напрямую из GLFW, поэтому меню работает
 * одинаково во всех версиях (в 1.21.9+ у Screen изменились сигнатуры мыши).
 */
public class PulpyScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private final float[] hover = new float[Module.values().length];
    private final float[] active = new float[Module.values().length];
    private boolean wasL, wasR, primed;
    private long lastNs = System.nanoTime();
    private float ease = 0f;
    private TextFieldWidget keyField;
    private boolean showKey = false;

    public PulpyScreen() {
        super(Text.literal("Pulpy Visual"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    protected void init() {
        keyField = new TextFieldWidget(textRenderer, width / 2 - 110, 0, 220, 18, Text.literal("Ключ"));
        keyField.setMaxLength(32);
        keyField.setPlaceholder(Text.literal("Ключ из личного кабинета: PULPY-XXXX-XXXX-XXXX"));
        keyField.setText(License.key());
        addSelectableChild(keyField);
    }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float d) {
        // свой прозрачный фон рисуется в render()
    }

    @Override
    public void removed() {
        Config.save();
    }

    // ---------- цвета ----------
    private int col(int argb) {
        int a = (int) ((argb >>> 24) * ease);
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Для текста: альфа не должна падать ниже порога, иначе игра рисует его непрозрачным. */
    private int tcol(int argb) {
        int a = Math.max(8, (int) ((argb >>> 24) * ease));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    private static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 24; s >= 0; s -= 8) {
            int ca = (a >>> s) & 255, cb = (b >>> s) & 255;
            r |= ((int) (ca + (cb - ca) * t) & 255) << s;
        }
        return r;
    }

    private static int inset(int r, int i) {
        double dy = r - i - 0.5;
        return r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    private static int span(int r, int row, int h) {
        if (r <= 0) return 0;
        if (row < r) return inset(r, row);
        if (row >= h - r) return inset(r, h - 1 - row);
        return 0;
    }

    /** Скруглённый прямоугольник с рамкой толщиной 1 px. */
    private static void rrect(DrawContext c, int x, int y, int w, int h, int r, int bg, int border) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2 - 1));
        int ri = Math.max(0, r - 1);
        for (int row = 0; row < h; row++) {
            int lo = span(r, row, h);
            int xl = x + lo, xr = x + w - lo;
            if (row == 0 || row == h - 1) {
                c.fill(xl, y + row, xr, y + row + 1, border);
                continue;
            }
            int li = 1 + span(ri, row - 1, h - 2);
            int xli = x + li, xri = x + w - li;
            if (xli > xl) c.fill(xl, y + row, xli, y + row + 1, border);
            if (xr > xri) c.fill(xri, y + row, xr, y + row + 1, border);
            c.fill(xli, y + row, xri, y + row + 1, bg);
        }
    }

    private String licenseLine() {
        return switch (License.status()) {
            case OK_MONTH -> "Подписка активна (месяц)";
            case OK_LIFETIME -> "Подписка активна (навсегда)";
            case CHECKING -> "Проверяем ключ…";
            case NO_KEY -> "Вставь ключ из личного кабинета на сайте и нажми «Войти»";
            case EXPIRED -> "Подписка не активна — оформи её на сайте";
            case OTHER_DEVICE -> "Ключ уже активирован на другом устройстве";
            case ERROR -> License.message().isBlank() ? "Не удалось проверить ключ" : License.message();
            default -> "";
        };
    }

    private int licenseColor() {
        return switch (License.status()) {
            case OK_MONTH, OK_LIFETIME -> 0xFF8FD98F;
            case CHECKING -> 0xFF9A9A9A;
            case NO_KEY -> 0xFFE0C068;
            default -> 0xFFE07A7A;
        };
    }

    private String trim(String s, int maxW) {
        if (textRenderer.getWidth(s) <= maxW) return s;
        return textRenderer.trimToWidth(s, Math.max(0, maxW - textRenderer.getWidth("…"))) + "…";
    }

    private String desc(Module m) {
        if (Config.broken(m)) return "Недоступно в этой версии";
        return switch (m) {
            case HIT_COLOR -> "Цвет: " + HitColor.NAMES[Math.floorMod(Config.hitColor, 5)] + " (ПКМ)";
            case BLOCK_OVERLAY -> "Режим: " + new String[]{"обводка", "заливка", "оба"}[Math.floorMod(Config.overlayMode, 3)] + " (ПКМ)";
            case CUSTOM_SUN -> "Цвет: " + Palette.NAMES[Math.floorMod(Config.sunColor, 5)] + " (ПКМ)";
            case CUSTOM_SKY -> "Цвет: " + Palette.NAMES[Math.floorMod(Config.skyColor, 5)] + " (ПКМ)";
            case PLAYER_MODEL -> "Модель: " + new String[]{"Among Us", "Мясник", "Толстяк", "Мепо"}[Math.floorMod(Config.playerModelIndex, 4)] + " (ПКМ)";
            default -> m.desc;
        };
    }

    // ---------- рендер ----------
    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        try {
            draw(c, mx, my);
        } catch (Throwable t) {
            PulpyVisual.LOG.error("Ошибка в меню — меню закрыто", t);
            if (client != null) client.setScreen(null);
        }
    }

    private void draw(DrawContext c, int mx, int my) {
        long now = System.currentTimeMillis();
        long nn = System.nanoTime();
        float dt = Math.min(0.1f, (nn - lastNs) / 1e9f);
        lastNs = nn;
        float k = 1f - (float) Math.exp(-dt * 16f);

        float o = Math.min(1f, (now - opened) / 240f);
        ease = 1f - (1f - o) * (1f - o) * (1f - o);

        int cols = width >= 620 ? 3 : 2;
        int pw = Math.min(cols == 3 ? 640 : 468, width - 16);
        int ph = Math.min(cols == 3 ? 348 : 420, height - 12);
        int px = (width - pw) / 2;
        int py = (height - ph) / 2 + Math.round((1f - ease) * 12f);

        // лёгкое затемнение всего экрана
        c.fill(0, 0, width, height, col(0x58000000));

        // сакура позади панели
        Sakura.draw(c, px, py, pw, ph, width, height, ease, now);

        // полупрозрачная панель
        rrect(c, px, py, pw, ph, 9, col(0xA8000000), col(0x66FFFFFF));

        // заголовок
        String title = "PULPY VISUAL";
        int tw = 0;
        for (char ch : title.toCharArray()) tw += textRenderer.getWidth(String.valueOf(ch)) + 2;
        tw -= 2;
        int tx = px + (pw - tw) / 2;
        for (char ch : title.toCharArray()) {
            String s = String.valueOf(ch);
            c.drawText(textRenderer, s, tx, py + 10, tcol(0xFFFFFFFF), false);
            tx += textRenderer.getWidth(s) + 2;
        }
        Sakura.blossom(c, px + (pw - tw) / 2 - 14, py + 13, 4, ease);
        Sakura.blossom(c, px + (pw + tw) / 2 + 14, py + 13, 4, ease);
        String sub = "визуальный клиент · 1.21.4 – 1.21.11";
        c.drawText(textRenderer, sub, px + (pw - textRenderer.getWidth(sub)) / 2, py + 24, tcol(0xFF8C8C8C), false);
        c.fill(px + 16, py + 38, px + pw - 16, py + 39, col(0x40FFFFFF));

        // мышь
        long win = GLFW.glfwGetCurrentContext();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (!primed) { wasL = l; wasR = r; primed = true; }
        boolean clickL = l && !wasL, clickR = r && !wasR;
        wasL = l;
        wasR = r;

        // ключ лицензии
        int lbY = py + 42, actW = 70, actH = 18, eyeW = 62, gap6 = 6;
        int fieldW = pw - 16 - 16 - actW - eyeW - gap6 * 2;
        keyField.setX(px + 16);
        keyField.setY(lbY);
        keyField.setWidth(fieldW);
        keyField.setHeight(actH);

        // Поле рисуем сами (не вызываем keyField.render), чтобы можно было прятать ключ точками —
        // поэтому ввод с клавиатуры и фокус у keyField работают как обычно, просто текст не видно.
        boolean fieldFocused = keyField.isFocused();
        rrect(c, px + 16, lbY, fieldW, actH, 5, col(fieldFocused ? 0x30FFFFFF : 0x1CFFFFFF), col(fieldFocused ? 0xAAFFFFFF : 0x55FFFFFF));
        String real = keyField.getText();
        String shown = real.isEmpty() ? "" : (showKey ? real : "•".repeat(real.length()));
        if (shown.isEmpty() && !fieldFocused) {
            c.drawText(textRenderer, "PULPY-XXXX-XXXX-XXXX", px + 22, lbY + 5, tcol(0xFF6F6F6F), false);
        } else {
            boolean cursorOn = (System.currentTimeMillis() / 500) % 2 == 0;
            String withCursor = fieldFocused && cursorOn ? shown + "_" : shown;
            c.drawText(textRenderer, trim(withCursor, fieldW - 10), px + 22, lbY + 5, tcol(0xFFFFFFFF), false);
        }

        int ex = px + 16 + fieldW + gap6, ey = lbY;
        boolean eyeHover = mx >= ex && mx < ex + eyeW && my >= ey && my < ey + actH;
        rrect(c, ex, ey, eyeW, actH, 5, col(eyeHover ? 0x30FFFFFF : 0x1CFFFFFF), col(0x55FFFFFF));
        String eyeLbl = showKey ? "Скрыть" : "Показать";
        c.drawText(textRenderer, eyeLbl, ex + (eyeW - textRenderer.getWidth(eyeLbl)) / 2, ey + 5, tcol(0xFFFFFFFF), false);
        if (eyeHover && clickL) showKey = !showKey;

        int bx = px + pw - 16 - actW, by = lbY;
        boolean actHover = mx >= bx && mx < bx + actW && my >= by && my < by + actH;
        rrect(c, bx, by, actW, actH, 5, col(actHover ? 0x30FFFFFF : 0x1CFFFFFF), col(0x55FFFFFF));
        String actLbl = "Войти";
        c.drawText(textRenderer, actLbl, bx + (actW - textRenderer.getWidth(actLbl)) / 2, by + 5, tcol(0xFFFFFFFF), false);
        if (actHover && clickL) { License.setKey(keyField.getText()); showKey = false; }

        String stLine = licenseLine();
        c.drawText(textRenderer, trim(stLine, pw - 32), px + 16, lbY + actH + 4, tcol(licenseColor()), false);

        // карточки
        Module[] mods = Module.values();
        int rows = (mods.length + cols - 1) / cols, gap = 6;
        int top = py + 46 + actH + 20, bottom = py + ph - 26;
        int ch = Math.max(18, Math.min(36, (bottom - top - gap * (rows - 1)) / rows));
        int cw = (pw - 24 - 8 * (cols - 1)) / cols;

        for (int i = 0; i < mods.length; i++) {
            Module m = mods[i];
            int x = px + 12 + (i % cols) * (cw + 8);
            int y = top + (i / cols) * (ch + gap);
            boolean h = mx >= x && mx < x + cw && my >= y && my < y + ch;

            hover[i] += ((h ? 1f : 0f) - hover[i]) * k;
            active[i] += ((Config.raw(m) ? 1f : 0f) - active[i]) * k;
            if (h && clickL) Config.toggle(m);
            if (h && clickR) Config.cycle(m);

            float hv = hover[i], ac = active[i];
            int bg = mix(mix(0x1CFFFFFF, 0x30FFFFFF, hv), 0x3CFFFFFF, ac);
            int bd = mix(0x30FFFFFF, 0xC0FFFFFF, ac * 0.8f + hv * 0.2f);
            rrect(c, x, y, cw, ch, 6, col(bg), col(bd));

            int nameCol = mix(0xFFB4B4B4, 0xFFFFFFFF, Math.max(ac, hv * 0.6f));
            int descCol = mix(0xFF7A7A7A, 0xFFA8A8A8, ac);
            int textMax = cw - 14 - 44;
            if (ch >= 26) {
                c.drawText(textRenderer, m.title, x + 8, y + 7, tcol(nameCol), false);
                c.drawText(textRenderer, trim(desc(m), textMax), x + 8, y + ch - 15, tcol(descCol), false);
            } else {
                c.drawText(textRenderer, trim(m.title, textMax), x + 8, y + (ch - 8) / 2, tcol(nameCol), false);
            }

            // переключатель
            int sx = x + cw - 32, sy = y + (ch - 10) / 2;
            rrect(c, sx, sy, 22, 10, 4, col(mix(0x40000000, 0xFFFFFFFF, ac)), col(mix(0x70FFFFFF, 0xFFFFFFFF, ac)));
            int kx = sx + 2 + Math.round(ac * 12f);
            int kc = col(mix(0xFFB0B0B0, 0xFF0B0B0B, ac));
            rrect(c, kx, sy + 2, 6, 6, 2, kc, kc);

            // образец цвета для Hit Color
            if (m == Module.HIT_COLOR) {
                rrect(c, sx - 13, sy + 1, 10, 8, 3, col(0xFF000000 | HitColor.rgb()), col(0xAAFFFFFF));
            }
        }

        // подсказка
        String hint = "ЛКМ — вкл/выкл   ·   ПКМ — настройка   ·   Right Shift — закрыть";
        hint = trim(hint, pw - 20);
        c.drawText(textRenderer, hint, px + (pw - textRenderer.getWidth(hint)) / 2, py + ph - 17, tcol(0xFF6F6F6F), false);
    }
}
