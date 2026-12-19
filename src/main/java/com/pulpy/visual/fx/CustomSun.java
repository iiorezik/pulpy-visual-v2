package com.pulpy.visual.fx;

import com.pulpy.visual.Config;
import com.pulpy.visual.Module;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Рисует своё солнце поверх ванильного (диск, лучи и свечение). */
public final class CustomSun {
    private CustomSun() {}

    private static Vec3d pt(Vec3d c, Vec3d r, Vec3d u, double ang, double rad) {
        return c.add(r.multiply(Math.cos(ang) * rad)).add(u.multiply(Math.sin(ang) * rad));
    }

    private static void tri(Frame f, Vec3d a, Vec3d b, Vec3d c, int rgb, int al) {
        Draw.tri(f.vc(), f.m(), (float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z,
                (float) c.x, (float) c.y, (float) c.z, rgb, al);
    }

    public static void render(Frame f) {
        if (!Config.on(Module.CUSTOM_SUN)) return;
        ClientWorld w = f.mc().world;
        if (w.getRegistryKey() != World.OVERWORLD) return;

        double th = w.getSkyAngle(f.delta()) * Math.PI * 2;
        Vec3d d = new Vec3d(-Math.sin(th), Math.cos(th), 0);
        if (d.y < 0.12) return;                       // у горизонта не рисуем, чтобы не перекрывать дальние горы
        double fade = Math.min(1.0, (d.y - 0.12) / 0.25);

        Vec3d right = new Vec3d(d.y, -d.x, 0).normalize();
        Vec3d up = right.crossProduct(d).normalize();
        Vec3d c = d.multiply(95);
        int rgb = Palette.sun();
        long now = System.currentTimeMillis();
        double R = 21;

        int N = 36;
        for (int i = 0; i < N; i++) {                 // диск
            double a0 = Math.PI * 2 * i / N, a1 = Math.PI * 2 * (i + 1) / N;
            tri(f, c, pt(c, right, up, a0, R), pt(c, right, up, a1, R), rgb, (int) (255 * fade));
            Vec3d o0 = pt(c, right, up, a0, R), o1 = pt(c, right, up, a1, R);   // свечение
            Vec3d g0 = pt(c, right, up, a0, R * 1.45), g1 = pt(c, right, up, a1, R * 1.45);
            Draw.quad(f.vc(), f.m(), (float) o0.x, (float) o0.y, (float) o0.z, (float) g0.x, (float) g0.y, (float) g0.z,
                    (float) g1.x, (float) g1.y, (float) g1.z, (float) o1.x, (float) o1.y, (float) o1.z,
                    Draw.r(rgb), Draw.g(rgb), Draw.b(rgb), (int) (70 * fade));
        }
        double spin = now / 9000.0;                   // лучи
        for (int i = 0; i < 16; i++) {
            double a = spin + Math.PI * 2 * i / 16, wdt = 0.09;
            double len = (i % 2 == 0) ? 2.0 : 1.55;
            tri(f, pt(c, right, up, a - wdt, R * 1.12), pt(c, right, up, a + wdt, R * 1.12),
                    pt(c, right, up, a, R * len), rgb, (int) (235 * fade));
        }
    }
}
