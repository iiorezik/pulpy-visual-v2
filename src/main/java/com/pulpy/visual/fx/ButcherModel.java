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
 * Свой персонаж «Мясник»: лысый толстяк в окровавленном фартуке с крюком.
 * Второй вариант Player Model (переключается ПКМ по карточке). Это не копия какого-либо
 * чужого персонажа, а собственный дизайн в том же кубическом стиле, что и Among Us.
 */
public final class ButcherModel {
    private static final int SKIN = 0xC98A6B, SKIN_DARK = 0x9A6248;
    private static final int APRON = 0xD8CBB0, APRON_DARK = 0xA89877;
    private static final int BLOOD = 0x8A1518;
    private static final int PANTS = 0x35502E, PANTS_DARK = 0x253A20;
    private static final int METAL = 0x9A9A9A, METAL_DARK = 0x5F5F5F;
    private static final int BANDANA = 0x7A1414;

    private ButcherModel() {}

    public static boolean active() {
        return Config.on(Module.PLAYER_MODEL) && Config.playerModelIndex == 1;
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
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y, pos.z - f.cam().z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        var v = f.vc();
        Matrix4f m = ms.peek().getPositionMatrix();

        // большой живот и торс
        Draw.box(v, m, -0.34f, 0.55f + sneak, -0.30f, 0.34f, 1.30f + sneak, 0.30f, SKIN, 255, true);
        Draw.box(v, m, -0.30f, 0.55f + sneak, -0.26f, 0.30f, 0.95f + sneak, 0.32f, APRON, 255, true);
        // пятна крови на фартуке
        Draw.box(v, m, -0.18f, 0.58f + sneak, 0.29f, -0.04f, 0.74f + sneak, 0.33f, BLOOD, 235, false);
        Draw.box(v, m, 0.06f, 0.68f + sneak, 0.29f, 0.22f, 0.90f + sneak, 0.33f, BLOOD, 235, false);
        Draw.box(v, m, -0.26f, 0.55f + sneak, 0.27f, -0.10f, 0.62f + sneak, 0.33f, APRON_DARK, 255, false); // лямка
        Draw.box(v, m, -0.30f, 1.26f + sneak, -0.26f, 0.30f, 1.32f + sneak, 0.26f, APRON_DARK, 255, false); // ремень фартука

        // голова (лысина) и бандана
        Draw.box(v, m, -0.21f, 1.30f + sneak, -0.21f, 0.21f, 1.62f + sneak, 0.21f, SKIN, 255, true);
        Draw.box(v, m, -0.22f, 1.50f + sneak, -0.22f, 0.22f, 1.59f + sneak, 0.22f, BANDANA, 255, true);
        Draw.box(v, m, -0.05f, 1.55f + sneak, -0.26f, 0.05f, 1.60f + sneak, -0.21f, BANDANA, 235, false); // узел сзади
        // брови и щетина
        Draw.box(v, m, -0.18f, 1.47f + sneak, 0.20f, -0.06f, 1.50f + sneak, 0.22f, SKIN_DARK, 255, false);
        Draw.box(v, m, 0.06f, 1.47f + sneak, 0.20f, 0.18f, 1.50f + sneak, 0.22f, SKIN_DARK, 255, false);
        Draw.box(v, m, -0.16f, 1.31f + sneak, 0.19f, 0.16f, 1.38f + sneak, 0.22f, SKIN_DARK, 180, false);

        // ноги
        float swing = p.limbAnimator.getPos(d);
        float speed = Math.min(1f, p.limbAnimator.getSpeed(d));
        float ang = (float) Math.sin(swing * 0.6662f) * speed;
        for (int s = -1; s <= 1; s += 2) {
            ms.push();
            ms.translate(s * 0.16f, 0.56f + sneak, 0f);
            ms.multiply(RotationAxis.POSITIVE_X.rotation(ang * s));
            Matrix4f lm = ms.peek().getPositionMatrix();
            Draw.box(v, lm, -0.14f, -0.56f, -0.15f, 0.14f, 0f, 0.15f, PANTS, 255, true);
            Draw.box(v, lm, -0.15f, -0.56f, -0.17f, 0.15f, -0.46f, 0.20f, SKIN, 255, false); // сандалии
            ms.pop();
        }
        Draw.box(v, m, -0.34f, 0.50f + sneak, -0.28f, 0.34f, 0.58f + sneak, 0.28f, PANTS_DARK, 255, false);

        // левая рука — обычная
        Draw.box(v, m, -0.46f, 0.70f + sneak, -0.09f, -0.34f, 1.15f + sneak, 0.09f, SKIN, 255, true);

        // правая рука + крюк мясника
        ms.push();
        ms.translate(0.40f, 1.05f + sneak, 0f);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-35f));
        Matrix4f rm = ms.peek().getPositionMatrix();
        Draw.box(v, rm, -0.06f, -0.42f, -0.09f, 0.06f, 0.08f, 0.09f, SKIN, 255, true);     // плечо-предплечье
        Draw.box(v, rm, -0.07f, -0.50f, -0.10f, 0.07f, -0.40f, 0.10f, METAL_DARK, 255, false); // рукоять
        Draw.box(v, rm, -0.03f, -0.78f, -0.03f, 0.03f, -0.48f, 0.03f, METAL, 255, true);     // стержень крюка
        Draw.box(v, rm, -0.03f, -0.80f, -0.03f, 0.16f, -0.70f, 0.03f, METAL, 255, true);     // загиб крюка
        Draw.box(v, rm, 0.08f, -0.80f, -0.03f, 0.16f, -0.60f, 0.03f, METAL, 255, false);     // остриё крюка
        ms.pop();

        ms.pop();
    }
}
