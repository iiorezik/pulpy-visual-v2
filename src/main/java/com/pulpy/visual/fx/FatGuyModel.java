package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Третья модель Player Model: просто смешной толстяк в белой майке, с короткой причёской,
 * квадратным пузом и короткими толстыми ручками-ножками. Полностью свой дизайн.
 */
public final class FatGuyModel {
    private static final int SKIN = 0xE0A478, SKIN_DARK = 0xB37D56;
    private static final int SHIRT = 0xF2F2F2, SHIRT_DARK = 0xCFCFCF;
    private static final int HAIR = 0x3B2A1E;
    private static final int SHORTS = 0x37485E, SHORTS_DARK = 0x263347;
    private static final int SHOE = 0x2B2B2B;

    private FatGuyModel() {}

    public static boolean active() {
        return Config.on(Module.PLAYER_MODEL) && Config.playerModelIndex == 2;
    }

    public static void render(Frame f) {
        if (!active()) return;
        if (f.mc().options.getPerspective().isFirstPerson()) return;

        ClientPlayerEntity p = f.mc().player;
        float d = f.delta();
        Vec3d pos = p.getLerpedPos(d);
        float yaw = MathHelper.lerpAngleDegrees(d, p.prevBodyYaw, p.bodyYaw);
        float sneak = p.isSneaking() ? -0.14f : 0f;
        long now = System.currentTimeMillis();
        float jiggle = 0.01f * (float) Math.sin(now / 160.0); // пузо чуть подрагивает при ходьбе

        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y, pos.z - f.cam().z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        var v = f.vc();
        Matrix4f m = ms.peek().getPositionMatrix();

        // огромное квадратное пузо и торс в майке
        Draw.box(v, m, -0.38f, 0.42f + sneak, -0.34f + jiggle, 0.38f, 1.28f + sneak, 0.34f + jiggle, SHIRT, 255, true);
        Draw.box(v, m, -0.40f, 0.95f + sneak, -0.36f + jiggle, 0.40f, 1.30f + sneak, 0.36f + jiggle, SHIRT, 255, true); // грудь чуть шире
        Draw.box(v, m, -0.30f, 1.26f + sneak, -0.30f, 0.30f, 1.33f + sneak, 0.30f, SHIRT_DARK, 255, false);           // ворот майки
        // живот торчит из майки снизу
        Draw.box(v, m, -0.30f, 0.40f + sneak, -0.28f + jiggle, 0.30f, 0.55f + sneak, 0.28f + jiggle, SKIN, 255, true);
        Draw.box(v, m, -0.06f, 0.70f + sneak, 0.345f + jiggle, 0.06f, 0.78f + sneak, 0.37f + jiggle, SKIN_DARK, 200, false); // пупок

        // голова и короткая причёска
        Draw.box(v, m, -0.21f, 1.32f + sneak, -0.21f, 0.21f, 1.64f + sneak, 0.21f, SKIN, 255, true);
        Draw.box(v, m, -0.22f, 1.56f + sneak, -0.22f, 0.22f, 1.65f + sneak, 0.22f, HAIR, 255, true);
        Draw.box(v, m, -0.22f, 1.50f + sneak, -0.22f, 0.22f, 1.57f + sneak, -0.10f, HAIR, 255, false); // чёлка
        // румяные щёки и улыбка
        Draw.box(v, m, -0.20f, 1.38f + sneak, 0.18f, -0.08f, 1.45f + sneak, 0.22f, 0xE89090, 200, false);
        Draw.box(v, m, 0.08f, 1.38f + sneak, 0.18f, 0.20f, 1.45f + sneak, 0.22f, 0xE89090, 200, false);
        Draw.box(v, m, -0.07f, 1.37f + sneak, 0.20f, 0.07f, 1.40f + sneak, 0.22f, 0xFFFFFF, 255, false);

        // короткие толстые ноги
        float swing = p.limbAnimator.getPos(d);
        float speed = Math.min(1f, p.limbAnimator.getSpeed(d));
        float ang = (float) Math.sin(swing * 0.6662f) * speed * 0.6f; // шаг мельче — тяжело бегать
        for (int s = -1; s <= 1; s += 2) {
            ms.push();
            ms.translate(s * 0.17f, 0.42f + sneak, 0f);
            ms.multiply(RotationAxis.POSITIVE_X.rotation(ang * s));
            Matrix4f lm = ms.peek().getPositionMatrix();
            Draw.box(v, lm, -0.15f, -0.42f, -0.15f, 0.15f, 0f, 0.15f, SHORTS, 255, true);
            Draw.box(v, lm, -0.15f, -0.30f, -0.16f, 0.15f, -0.20f, 0.16f, SHORTS_DARK, 255, false);
            Draw.box(v, lm, -0.16f, -0.44f, -0.17f, 0.16f, -0.36f, 0.19f, SHOE, 255, true); // ботинок
            ms.pop();
        }

        // короткие толстые руки
        for (int s = -1; s <= 1; s += 2) {
            ms.push();
            ms.translate(s * 0.45f, 1.08f + sneak, 0f);
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(s * 6f));
            Matrix4f am = ms.peek().getPositionMatrix();
            Draw.box(v, am, s > 0 ? -0.10f : -0.10f, -0.36f, -0.10f, 0.10f, 0.14f, 0.10f, SHIRT, 255, true); // рукав
            Draw.box(v, am, -0.09f, -0.50f, -0.09f, 0.09f, -0.32f, 0.09f, SKIN, 255, true);                 // предплечье
            ms.pop();
        }
        ms.pop();
    }
}
