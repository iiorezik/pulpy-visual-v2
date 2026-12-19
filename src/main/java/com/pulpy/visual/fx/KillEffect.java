package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Когда игрок умирает, на это место прилетает шахед и взрывается. Чисто визуально. */
public final class KillEffect {
    private static final class Strike {
        double x, y, z, ang;
        long t;
        boolean boomed;
    }

    private static final long FLY = 1400, BOOM = 1000;
    private static final List<Strike> LIST = new ArrayList<>();
    private static final Set<UUID> DEAD = new HashSet<>();

    private KillEffect() {}

    private static Vec3d start(Strike s) {
        return new Vec3d(s.x + Math.cos(s.ang) * 42, s.y + 34, s.z + Math.sin(s.ang) * 42);
    }

    private static Vec3d dronePos(Strike s, double t) {
        Vec3d a = start(s), b = new Vec3d(s.x, s.y + 0.6, s.z);
        double u = Math.pow(t, 1.5);
        return a.add(b.subtract(a).multiply(u));
    }

    public static void tick(MinecraftClient mc) {
        if (!Config.on(Module.KILL_EFFECT)) {
            LIST.clear();
            DEAD.clear();
            return;
        }
        long now = System.currentTimeMillis();
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            if (p.isDead() || p.getHealth() <= 0f) {
                if (DEAD.add(p.getUuid())) {
                    Strike s = new Strike();
                    s.x = p.getX(); s.y = p.getY(); s.z = p.getZ();
                    s.t = now; s.ang = Math.random() * Math.PI * 2;
                    LIST.add(s);
                }
            } else {
                DEAD.remove(p.getUuid());
            }
        }
        for (Strike s : LIST) {
            long dt = now - s.t;
            if (!s.boomed && dt >= FLY) {
                s.boomed = true;
                mc.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, s.x, s.y + 0.6, s.z, 0, 0, 0);
                for (int i = 0; i < 14; i++) {
                    mc.world.addParticle(ParticleTypes.FLAME, s.x, s.y + 0.6, s.z,
                            (Math.random() - .5) * .6, Math.random() * .5, (Math.random() - .5) * .6);
                    mc.world.addParticle(ParticleTypes.LARGE_SMOKE, s.x, s.y + 0.6, s.z,
                            (Math.random() - .5) * .3, Math.random() * .3, (Math.random() - .5) * .3);
                }
            } else if (!s.boomed) {
                Vec3d d = dronePos(s, dt / (double) FLY);
                mc.world.addParticle(ParticleTypes.SMOKE, d.x, d.y, d.z, 0, 0, 0);
            }
        }
        LIST.removeIf(s -> now - s.t > FLY + BOOM);
    }

    public static void render(Frame f) {
        if (!Config.on(Module.KILL_EFFECT) || LIST.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (Strike s : LIST) {
            long dt = now - s.t;
            if (dt < FLY) drone(f, s, dt / (double) FLY, now);
            else explosion(f, s, (dt - FLY) / (double) BOOM);
        }
    }

    private static void drone(Frame f, Strike s, double t, long now) {
        Vec3d pos = dronePos(s, t), from = start(s);
        Vec3d dir = new Vec3d(s.x, s.y + 0.6, s.z).subtract(from).normalize();
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        float pitch = (float) -Math.asin(dir.y);

        MatrixStack ms = f.ms();
        ms.push();
        ms.translate(pos.x - f.cam().x, pos.y - f.cam().y, pos.z - f.cam().z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        ms.multiply(RotationAxis.POSITIVE_X.rotation(pitch));
        ms.scale(2.2f, 2.2f, 2.2f);
        Matrix4f m = ms.peek().getPositionMatrix();

        Draw.box(f.vc(), m, -0.11f, -0.11f, -0.95f, 0.11f, 0.11f, 0.85f, 0x8A8A8A, 255, true);   // корпус
        Draw.box(f.vc(), m, -0.08f, -0.08f, 0.85f, 0.08f, 0.08f, 1.05f, 0xD2691E, 255, true);    // боевая часть
        Draw.tri(f.vc(), m, 0f, 0.02f, 0.35f, 1.15f, 0.02f, -0.9f, -1.15f, 0.02f, -0.9f, 0x3C3C3C, 255); // дельта-крыло
        Draw.box(f.vc(), m, 1.05f, 0f, -0.95f, 1.12f, 0.35f, -0.78f, 0x4A4A4A, 255, true);       // шайбы на концах крыла
        Draw.box(f.vc(), m, -1.12f, 0f, -0.95f, -1.05f, 0.35f, -0.78f, 0x4A4A4A, 255, true);
        // винт
        ms.push();
        ms.translate(0f, 0f, -1.0f);
        ms.multiply(RotationAxis.POSITIVE_Z.rotation((now % 100) / 100f * 6.2832f * 4f));
        Matrix4f pm = ms.peek().getPositionMatrix();
        Draw.box(f.vc(), pm, -0.3f, -0.02f, -0.02f, 0.3f, 0.02f, 0.02f, 0x202020, 255, false);
        ms.pop();
        // пламя сзади
        Draw.box(f.vc(), m, -0.05f, -0.05f, -1.4f, 0.05f, 0.05f, -1.0f, 0xFF9A3C, 210, false);
        ms.pop();
    }

    private static void explosion(Frame f, Strike s, double p) {
        float x = (float) (s.x - f.cam().x), y = (float) (s.y + 0.6 - f.cam().y), z = (float) (s.z - f.cam().z);
        float ease = (float) (1 - Math.pow(1 - p, 3));
        int fade = (int) (235 * (1 - p));
        int orange = Colors.accent(0.05f, 0xFF8C28), white = Colors.accent(0.2f, 0xFFF0C8);

        Draw.sphere(f.vc(), f.m(), x, y, z, 0.6f + 3.6f * ease, 8, 20, orange, fade);
        Draw.sphere(f.vc(), f.m(), x, y, z, (0.3f + 2.2f * ease), 8, 18, white, (int) (fade * 0.9f));
        if (p < 0.2) Draw.sphere(f.vc(), f.m(), x, y, z, 5.5f * (float) (p / 0.2), 8, 18, 0xFFFFFF, (int) (200 * (1 - p / 0.2)));
        float r = 0.8f + 10f * ease;
        Draw.ring(f.vc(), f.m(), x, y - 0.55f, z, Math.max(0, r - 0.5f), r, 48, white, (int) (170 * (1 - p)));
    }
}
