package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

/** Полоска здоровья цели под прицелом. */
public final class TargetHealth {
    private static float shown = -1f;
    private static LivingEntity last;
    private static long lastNs = System.nanoTime();

    private TargetHealth() {}

    public static void render(DrawContext c, MinecraftClient mc) {
        if (!Config.on(Module.TARGET_HEALTH) || mc.options.hudHidden || mc.currentScreen != null) return;

        LivingEntity t = TargetEsp.target();
        if (t == null && mc.targetedEntity instanceof LivingEntity le) t = le;
        if (t == null || !t.isAlive()) {
            last = null;
            shown = -1f;
            return;
        }
        float max = Math.max(1f, t.getMaxHealth()), hp = Math.max(0f, t.getHealth());
        if (t != last || shown < 0) { last = t; shown = hp; }

        long n = System.nanoTime();
        float dt = Math.min(0.1f, (n - lastNs) / 1e9f);
        lastNs = n;
        shown += (hp - shown) * (1f - (float) Math.exp(-dt * 9f));

        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        int bw = 130, bh = 30, x = w / 2 - bw / 2, y = h / 2 + 30;
        c.fill(x, y, x + bw, y + bh, 0x99000000);
        c.fill(x, y, x + bw, y + 1, 0x55FFFFFF);
        c.fill(x, y + bh - 1, x + bw, y + bh, 0x55FFFFFF);
        c.fill(x, y, x + 1, y + bh, 0x55FFFFFF);
        c.fill(x + bw - 1, y, x + bw, y + bh, 0x55FFFFFF);

        String name = mc.textRenderer.trimToWidth(t.getName().getString(), bw - 50);
        String val = String.format("%.1f", hp + t.getAbsorptionAmount());
        c.drawText(mc.textRenderer, name, x + 6, y + 5, 0xFFFFFFFF, false);
        c.drawText(mc.textRenderer, val, x + bw - 6 - mc.textRenderer.getWidth(val), y + 5, 0xFFB0B0B0, false);

        int bx = x + 6, by = y + 18, full = bw - 12;
        c.fill(bx, by, bx + full, by + 6, 0x55FFFFFF);
        int fill = Math.round(full * Math.max(0f, Math.min(1f, shown / max)));
        int col = 0xFF000000 | Colors.accent(0f, 0xFFFFFF);
        c.fill(bx, by, bx + fill, by + 6, col);
    }
}
