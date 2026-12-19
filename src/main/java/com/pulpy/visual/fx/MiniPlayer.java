package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Маленькая копия игрока (с его скином и анимациями) рядом с ним. */
public final class MiniPlayer {
    private static Vec3d pos;
    private static long lastNs = System.nanoTime();

    private MiniPlayer() {}

    public static void render(Frame f) {
        if (!Config.on(Module.MINI_PLAYER)) return;
        ClientPlayerEntity p = f.mc().player;
        float d = f.delta();
        Vec3d pp = p.getLerpedPos(d);
        double th = Math.toRadians(MathHelper.lerpAngleDegrees(d, p.prevBodyYaw, p.bodyYaw));
        Vec3d right = new Vec3d(-Math.cos(th), 0, -Math.sin(th));
        Vec3d target = pp.add(right.multiply(0.95));

        long n = System.nanoTime();
        double dt = Math.min(0.1, (n - lastNs) / 1e9);
        lastNs = n;
        if (pos == null || pos.squaredDistanceTo(pp) > 100) pos = target;
        pos = pos.add(target.subtract(pos).multiply(1 - Math.exp(-dt * 6)));

        EntityRenderDispatcher disp = f.mc().getEntityRenderDispatcher();
        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y, pos.z - f.cam().z);
        ms.scale(0.38f, 0.38f, 0.38f);
        disp.render(p, 0, 0, 0, d, ms, f.vcp(), disp.getLight(p, d));
        ms.pop();
        if (f.vcp() instanceof VertexConsumerProvider.Immediate imm) imm.draw();
    }
}
