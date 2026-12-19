package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Белые крылья из перьев, которые машут (в воздухе — быстрее). */
public final class Wings {
    private Wings() {}

    public static void render(Frame f) {
        if (!Config.on(Module.WINGS)) return;
        if (f.mc().options.getPerspective().isFirstPerson()) return;

        ClientPlayerEntity p = f.mc().player;
        float d = f.delta();
        Vec3d pos = p.getLerpedPos(d);
        float yaw = MathHelper.lerpAngleDegrees(d, p.prevBodyYaw, p.bodyYaw);
        double speed = p.isOnGround() ? 1.0 : 2.6;
        float flap = (float) (Math.sin(System.currentTimeMillis() / 1000.0 * 4.5 * speed) * 0.42 + 0.12);
        int rgb = Colors.accent(0f, 0xF6F6F6);

        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y + ChinaHat.headTop(p) - 0.45, pos.z - f.cam().z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        for (int s = -1; s <= 1; s += 2) {
            ms.push();
            ms.translate(s * 0.1f, 0f, -0.2f);
            ms.scale(s, 1f, 1f);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(24f));
            ms.multiply(RotationAxis.POSITIVE_Z.rotation(flap));
            Matrix4f m = ms.peek().getPositionMatrix();
            for (int i = 0; i < 7; i++) {
                double phi = Math.toRadians(-18 + i * 14);
                float len = 1.55f - 0.1f * i, z = -0.012f * i;
                float dx = (float) Math.cos(phi), dy = (float) Math.sin(phi);
                float w = 0.085f;
                int c = Colors.accent(i * 0.04f, rgb);
                Draw.feather(f.vc(), m, 0f, 0f, z, dx * len, dy * len, z, -dy * w, dx * w, 0f, c, 235, 55);
            }
            ms.pop();
        }
        ms.pop();
    }
}
