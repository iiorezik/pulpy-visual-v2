package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Миньон, который плавно идёт за игроком. */
public final class Pet {
    private static final int YELLOW = 0xFFD52B, BLUE = 0x2F5DA8, DARK = 0x262626, SILVER = 0xB8B8B8;
    private static Vec3d pos;
    private static long lastNs = System.nanoTime();

    private Pet() {}

    public static void render(Frame f) {
        if (!Config.on(Module.PET)) return;
        ClientPlayerEntity p = f.mc().player;
        float d = f.delta();
        Vec3d pp = p.getLerpedPos(d);
        double th = Math.toRadians(MathHelper.lerpAngleDegrees(d, p.prevBodyYaw, p.bodyYaw));
        Vec3d right = new Vec3d(-Math.cos(th), 0, -Math.sin(th)), fwd = new Vec3d(-Math.sin(th), 0, Math.cos(th));
        Vec3d target = pp.subtract(right.multiply(0.95)).subtract(fwd.multiply(0.8));

        long n = System.nanoTime();
        double dt = Math.min(0.1, (n - lastNs) / 1e9);
        lastNs = n;
        if (pos == null || pos.squaredDistanceTo(pp) > 196) pos = target;
        double dist = target.distanceTo(pos);
        pos = pos.add(target.subtract(pos).multiply(1 - Math.exp(-dt * 4.5)));

        long now = System.currentTimeMillis();
        float walk = (float) Math.sin(now / 105.0) * 0.8f * (float) Math.min(1.0, dist * 2.5);
        float bob = dist < 0.05 ? 0.02f * (float) Math.sin(now / 380.0) : 0f;
        float yaw = (float) Math.toDegrees(Math.atan2(-(pp.x - pos.x), pp.z - pos.z));

        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y + bob, pos.z - f.cam().z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        Matrix4f m = ms.peek().getPositionMatrix();
        var v = f.vc();

        Draw.box(v, m, -0.14f, 0.14f, -0.12f, 0.14f, 0.52f, 0.12f, YELLOW, 255, true);   // тело
        Draw.box(v, m, -0.145f, 0.14f, -0.125f, 0.145f, 0.30f, 0.125f, BLUE, 255, true); // комбинезон
        Draw.box(v, m, -0.08f, 0.28f, 0.12f, 0.08f, 0.38f, 0.13f, BLUE, 255, true);
        Draw.box(v, m, -0.145f, 0.395f, -0.125f, 0.145f, 0.435f, 0.125f, DARK, 255, true); // ремешок
        Draw.box(v, m, -0.075f, 0.37f, 0.12f, 0.075f, 0.46f, 0.15f, SILVER, 255, true);    // очки
        Draw.box(v, m, -0.055f, 0.385f, 0.15f, 0.055f, 0.445f, 0.16f, 0xFFFFFF, 255, false);
        Draw.box(v, m, -0.02f, 0.40f, 0.16f, 0.02f, 0.43f, 0.165f, 0x000000, 255, false);
        Draw.box(v, m, -0.15f, 0.52f, 0f, -0.14f, 0.6f, 0.01f, DARK, 255, false);          // волосы
        Draw.box(v, m, -0.01f, 0.52f, 0f, 0.01f, 0.62f, 0.01f, DARK, 255, false);
        Draw.box(v, m, 0.12f, 0.52f, 0f, 0.13f, 0.59f, 0.01f, DARK, 255, false);
        for (int s = -1; s <= 1; s += 2) {
            float x0 = s > 0 ? 0.14f : -0.19f;                                              // руки
            Draw.box(v, m, x0, 0.2f, -0.045f, x0 + 0.05f, 0.42f, 0.045f, YELLOW, 255, true);
            ms.push();                                                                        // ноги
            ms.translate(s * 0.07f, 0.14f, 0f);
            ms.multiply(RotationAxis.POSITIVE_X.rotation(walk * s));
            Draw.box(v, ms.peek().getPositionMatrix(), -0.05f, -0.14f, -0.06f, 0.05f, 0f, 0.06f, BLUE, 255, true);
            ms.pop();
        }
        ms.pop();
    }
}
