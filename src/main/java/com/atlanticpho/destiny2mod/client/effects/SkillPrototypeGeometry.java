package com.atlanticpho.destiny2mod.client.effects;

import java.util.ArrayList;
import java.util.List;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Point;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Sink;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Tint;

/** Small CPU geometry probes inspired by layered rings and normalized radii in ShaderTest.
 * Independently implemented: no copied shader, texture, or framebuffer code. The current
 * particle shader only colors/textures this mesh; it does not evaluate procedural fBm.
 * All geometry is visual. Server targeting, damage, and character movement remain authoritative. */
public final class SkillPrototypeGeometry {
    public static final double THUNDER_RANGE = 7;
    public static final double THUNDER_HALF_ANGLE = Math.PI / 4;
    public static final double THUNDER_LIFETIME_TICKS = 14;
    public static final int THUNDER_MAX_QUADS = 272;
    public static final int LIGHTNING_MAX_SEGMENTS = 24;
    public static final double LIGHTNING_MAX_LENGTH = 32;
    private static final double TAU = Math.PI * 2;

    private SkillPrototypeGeometry() {}

    /** Sphere-clipped 45-degree wave front along local +Y. Caller applies range/7 and aim rotation.
     * The enclosing cone/ball are convex, so quad interiors also stay inside the hit boundary.
     * detail is the azimuth count, clamped to 12..32; at most 7*32 + 48 = 272 quads. */
    public static void thunderWave(double ageTicks, long seed, int detail, Sink out) {
        if (out == null || !Double.isFinite(ageTicks) || ageTicks <= 0 || ageTicks >= THUNDER_LIFETIME_TICKS) return;
        int n = Math.max(12, Math.min(32, detail));
        double life = ageTicks / THUNDER_LIFETIME_TICKS;
        double fade = Math.min(1, ageTicks / .6) * Math.pow(1 - life, .8);
        if (fade < .003) return;
        double growth = Math.min(1, ageTicks / 4);
        // A tiny inward margin keeps floating point sin/cos error below the strict radius limit.
        double radius = THUNDER_RANGE * (1 - Math.pow(1 - growth, 3)) * (1 - 1e-12);
        double phase = random(seed, 0, 0) * TAU + ageTicks * .12;
        // One thin translucent spherical cap: no filled cylinder or full radial explosion.
        for (int row = 0; row < 4; row++) {
            double thetaA = THUNDER_HALF_ANGLE * row / 4, thetaB = THUNDER_HALF_ANGLE * (row + 1) / 4;
            for (int col = 0; col < n; col++) {
                double a = phase + TAU * col / n, b = phase + TAU * (col + 1) / n;
                float alpha = (float)(fade * .21 * (.72 + .28 * Math.sin(a * 5 + ageTicks * 1.6 + row)));
                patch(out, radius * .985, thetaA, thetaB, a, b, new Tint(.13f, .46f, 1, alpha));
            }
        }
        // Wide blue lip, narrow white-blue core, and one quieter inner arc. All lie inside R.
        band(out, radius, THUNDER_HALF_ANGLE - .11, THUNDER_HALF_ANGLE, n, phase,
            new Tint(.16f, .58f, 1, (float)(fade * .64)));
        band(out, radius, THUNDER_HALF_ANGLE - .038, THUNDER_HALF_ANGLE - .006, n, phase,
            new Tint(.78f, .95f, 1, (float)(fade * .94)));
        band(out, radius * .99, THUNDER_HALF_ANGLE * .54, THUNDER_HALF_ANGLE * .57, n, phase,
            new Tint(.40f, .77f, 1, (float)(fade * .42)));
        // Six restrained meridian accents provide volume without a camera-facing billboard.
        Tint ribTint=new Tint(.40f, .76f, 1, (float)(fade * .48));
        for (int rib = 0; rib < 6; rib++) {
            double azimuth = phase + rib * TAU / 6;
            for (int step = 0; step < 8; step++) {
                double a = THUNDER_HALF_ANGLE * step / 8, b = THUNDER_HALF_ANGLE * (step + 1) / 8;
                patch(out, radius * .993, a, b, azimuth - .009, azimuth + .009,
                    ribTint);
            }
        }
    }

    /** Immutable, deterministic centerline including exact supplied endpoints.
     * Renderers may wrap core/halo ribbons around it; the path itself does not face a camera.
     * Intermediate offsets interpolate between half-tick seeded samples, independent of FPS. */
    public static List<Point> lightningPath(Point start, Point end, long seed, double ageTicks,
                                            double durationTicks, int requestedSegments) {
        if (!valid(start) || !valid(end) || !Double.isFinite(ageTicks) || !Double.isFinite(durationTicks)
            || ageTicks < 0 || durationTicks <= 0 || durationTicks > 60 || ageTicks >= durationTicks) return List.of();
        Point delta = end.sub(start);
        double length = delta.length();
        if (!Double.isFinite(length) || length < .001 || length > LIGHTNING_MAX_LENGTH) return List.of();
        int segments = Math.max(2, Math.min(LIGHTNING_MAX_SEGMENTS, requestedSegments));
        Point direction = delta.mul(1 / length);
        Point right = direction.cross(Math.abs(direction.y()) > .92 ? new Point(1, 0, 0) : new Point(0, 1, 0)).unit();
        Point up = direction.cross(right).unit();
        double time = ageTicks * 2;
        long epoch = (long)Math.floor(time);
        double fraction = time - epoch, blend = fraction * fraction * (3 - 2 * fraction);
        double amplitude = Math.min(.24, length * .055);
        List<Point> points = new ArrayList<>(segments + 1);
        points.add(start);
        for (int i = 1; i < segments; i++) {
            double u = i / (double)segments;
            double envelope = Math.sin(Math.PI * u) * amplitude;
            double horizontal = mix(random(seed, epoch, i * 2), random(seed, epoch + 1, i * 2), blend);
            double vertical = mix(random(seed, epoch, i * 2 + 1), random(seed, epoch + 1, i * 2 + 1), blend);
            Point p = start.add(delta.mul(u)).add(right.mul(horizontal * envelope)).add(up.mul(vertical * envelope));
            if (!valid(p)) return List.of();
            points.add(p);
        }
        points.add(end);
        return List.copyOf(points);
    }

    private static void band(Sink out, double radius, double thetaA, double thetaB, int n, double phase, Tint color) {
        for (int col = 0; col < n; col++)
            patch(out, radius, thetaA, thetaB, phase + TAU * col / n, phase + TAU * (col + 1) / n, color);
    }

    private static void patch(Sink out, double radius, double thetaA, double thetaB, double phiA, double phiB, Tint color) {
        out.quad(spherical(radius, thetaA, phiA), spherical(radius, thetaA, phiB),
            spherical(radius, thetaB, phiB), spherical(radius, thetaB, phiA), color);
    }

    private static Point spherical(double radius, double theta, double phi) {
        double lateral = radius * Math.sin(theta);
        return new Point(lateral * Math.cos(phi), radius * Math.cos(theta), lateral * Math.sin(phi));
    }

    private static boolean valid(Point p) {
        return p != null && Double.isFinite(p.x()) && Double.isFinite(p.y()) && Double.isFinite(p.z());
    }

    private static double mix(double a, double b, double t) { return a + (b - a) * t; }

    /** SplitMix-style integer hashing, mapped to [-1,1]; no mutable RNG or frame counter. */
    private static double random(long seed, long epoch, int lane) {
        long z = seed + epoch * 0x9E3779B97F4A7C15L + lane * 0x632BE59BD9B4E019L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return (z >>> 11) * 0x1.0p-53 * 2 - 1;
    }
}
