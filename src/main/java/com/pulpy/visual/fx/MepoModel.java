package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Третья модель Player Model, сделанная по форме и цветам модели автора (файл .bbmodel + текстура),
 * без копирования чужих персонажей: геометрия и цвета взяты из собственного файла пользователя.
 */
public final class MepoModel {
    private MepoModel() {}

    public static boolean active() {
        return Config.on(Module.PLAYER_MODEL) && Config.playerModelIndex == 3;
    }

    public static void render(Frame f) {
        if (!active()) return;
        if (f.mc().options.getPerspective().isFirstPerson()) return;

        ClientPlayerEntity p = f.mc().player;
        float d = f.delta();
        Vec3d pos = p.getLerpedPos(d);
        float yaw = MathHelper.lerpAngleDegrees(d, p.prevBodyYaw, p.bodyYaw);
        float sneak = p.isSneaking() ? -0.12f : 0f;

        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y + sneak, pos.z - f.cam().z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        var v = f.vc();
        Matrix4f m = ms.peek().getPositionMatrix();

        // торс, голова и неподвижные детали
        Draw.box(v, m, -0.4062f, 0.5625f, -0.2969f, 0.4062f, 1.3125f, 0.1406f, 0x8C4E25, 255, true);
        Draw.box(v, m, -0.3438f, 0.5625f, 0.1406f, 0.3438f, 1.0000f, 0.2031f, 0x8A4A20, 255, true);
        Draw.box(v, m, -0.3281f, 0.5781f, 0.2031f, 0.3281f, 0.9844f, 0.2344f, 0x8C4C22, 255, true);
        ms.push();
        ms.translate(0.0000f, 0.9375f, 0.3125f);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22.500f));
        Draw.box(v, ms.peek().getPositionMatrix(), 0.0938f, 0.1875f, -0.2188f, 0.2812f, 0.3750f, -0.0312f, 0x562E14, 255, true);
        ms.pop();
        ms.push();
        ms.translate(-0.3750f, 0.9375f, 0.3125f);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22.500f));
        Draw.box(v, ms.peek().getPositionMatrix(), 0.0938f, 0.1875f, -0.2188f, 0.2812f, 0.3750f, -0.0312f, 0x562E14, 255, true);
        ms.pop();
        Draw.box(v, m, -0.2500f, 1.3125f, -0.3438f, 0.2500f, 1.8125f, 0.1562f, 0x7F8FA7, 255, true);
        ms.push();
        ms.translate(-0.0156f, 1.1562f, 0.4062f);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22.500f));
        Draw.box(v, ms.peek().getPositionMatrix(), -0.2500f, 0.2031f, -0.2188f, 0.2812f, 0.3750f, -0.0625f, 0xDA9167, 255, true);
        ms.pop();
        Draw.box(v, m, 0.1562f, 1.4219f, 0.1719f, 0.2500f, 1.5156f, 0.2188f, 0xE7DCD5, 255, true);
        Draw.box(v, m, -0.0312f, 1.4219f, 0.1719f, 0.0625f, 1.5156f, 0.2188f, 0xDFE1E4, 255, true);
        Draw.box(v, m, -0.1406f, 1.4219f, 0.1719f, -0.0469f, 1.5156f, 0.2188f, 0xDFE1E4, 255, true);
        ms.push();
        ms.translate(-0.2188f, 1.4688f, 0.1953f);
        ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(22.500f));
        Draw.box(v, ms.peek().getPositionMatrix(), -0.0469f, -0.0469f, -0.0234f, 0.0469f, 0.0469f, 0.0234f, 0xDFE1E4, 255, true);
        ms.pop();
        ms.push();
        ms.translate(0.5000f, 0.9375f, -0.1094f);
        ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(22.500f));
        Draw.box(v, ms.peek().getPositionMatrix(), -0.0938f, -0.3750f, -0.1250f, 0.0938f, 0.3750f, 0.1250f, 0xAAADAE, 255, true);
        ms.pop();
        ms.push();
        ms.translate(-0.5000f, 0.9375f, -0.1094f);
        ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-22.500f));
        Draw.box(v, ms.peek().getPositionMatrix(), -0.0938f, -0.3750f, -0.1250f, 0.0938f, 0.3750f, 0.1250f, 0xA79D96, 255, true);
        ms.pop();

        // ноги со ступнями — качаются при ходьбе
        float swing = p.limbAnimator.getPos(d);
        float speed = Math.min(1f, p.limbAnimator.getSpeed(d));
        float ang = (float) Math.sin(swing * 0.6662f) * speed;
        ms.push();
        ms.translate(0.2500f, 0.5625f, 0f);
        ms.multiply(RotationAxis.POSITIVE_X.rotation(ang * 1));
        {
            Matrix4f lm = ms.peek().getPositionMatrix();
            Draw.box(v, lm, -0.0938f, -0.5625f, -0.2344f, 0.0938f, 0.0000f, -0.0469f, 0x857A73, 255, true);
            Draw.box(v, lm, -0.0938f, -0.5625f, -0.0469f, 0.0938f, -0.4688f, 0.0781f, 0x2C221B, 255, false);
        }
        ms.pop();
        ms.push();
        ms.translate(-0.2500f, 0.5625f, 0f);
        ms.multiply(RotationAxis.POSITIVE_X.rotation(ang * -1));
        {
            Matrix4f lm = ms.peek().getPositionMatrix();
            Draw.box(v, lm, -0.0938f, -0.5625f, -0.2344f, 0.0938f, 0.0000f, -0.0469f, 0x847A73, 255, true);
            Draw.box(v, lm, -0.0938f, -0.5625f, -0.0469f, 0.0938f, -0.4688f, 0.0781f, 0x2C221B, 255, false);
        }
        ms.pop();

        ms.pop();
    }
}