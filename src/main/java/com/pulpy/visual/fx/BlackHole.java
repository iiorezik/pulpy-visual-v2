package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Маленькая чёрная дыра над головой: чёрная сфера и вращающийся аккреционный диск. */
public final class BlackHole {
    private BlackHole() {}

    private static int mix(int a, int b, float t) {
        int r = (int) (Draw.r(a) + (Draw.r(b) - Draw.r(a)) * t);
        int g = (int) (Draw.g(a) + (Draw.g(b) - Draw.g(a)) * t);
        int bl = (int) (Draw.b(a) + (Draw.b(b) - Draw.b(a)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    public static void render(Frame f) {
        if (!Config.on(Module.BLACK_HOLE)) return;
        ClientPlayerEntity p = f.mc().player;
        Vec3d pos = p.getLerpedPos(f.delta());
        long now = System.currentTimeMillis();
        float x = (float) (pos.x - f.cam().x), z = (float) (pos.z - f.cam().z);
        float y = (float) (pos.y - f.cam().y + ChinaHat.headTop(p)) + 1.1f + 0.05f * (float) Math.sin(now / 700.0);

        Draw.sphere(f.vc(), f.m(), x, y, z, 0.2f, 8, 18, 0x000000, 255);

        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(x, y, z);
        ms.multiply(RotationAxis.POSITIVE_X.rotation(0.38f));
        Matrix4f m = ms.peek().getPositionMatrix();
        int segs = 40;
        for (int k = 0; k < 6; k++) {
            float rin = 0.25f + k * 0.07f, rout = rin + 0.075f;
            int base = Colors.accent(k * 0.05f, mix(0xFFF4DC, 0xFF8A32, k / 5f));
            for (int i = 0; i < segs; i++) {
                double a0 = Math.PI * 2 * i / segs, a1 = Math.PI * 2 * (i + 1) / segs;
                float br = 0.45f + 0.55f * (float) (0.5 + 0.5 * Math.sin(a0 * 2 - now / 260.0 + k * 0.6));
                int al = (int) (225 * (1 - k * 0.12f) * br);
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                Draw.quad(f.vc(), m, c0 * rin, 0, s0 * rin, c0 * rout, 0, s0 * rout, c1 * rout, 0, s1 * rout, c1 * rin, 0, s1 * rin,
                        Draw.r(base), Draw.g(base), Draw.b(base), al);
            }
        }
        Draw.ring(f.vc(), m, 0, 0, 0, 0.205f, 0.235f, 40, 0xFFFFFF, 190);   // фотонное кольцо
        ms.pop();
    }
}
