package com.atlanticpho.destiny2mod.enemy.walker;

/** Render-only angular impulse math; no player rotation, velocity or gameplay mutation. */
public final class WalkerImpactShake {
    public static final double RADIUS = 32;
    public static final double DURATION_TICKS = 24;
    public record Angles(double pitch, double yaw, double roll) {
        public static final Angles ZERO = new Angles(0, 0, 0);
    }
    public static Angles sample(double ageTicks, double distance, double intensity) {
        if (!Double.isFinite(ageTicks + distance + intensity) || ageTicks < 0 || ageTicks >= DURATION_TICKS
                || distance < 0 || distance >= RADIUS || intensity <= 0) return Angles.ZERO;
        double falloff = Math.pow(1 - distance / RADIUS, 2);
        double envelope = Math.exp(-ageTicks / 7) * (1 - ageTicks / DURATION_TICKS);
        double power = falloff * envelope * Math.clamp(intensity, 0, 1);
        double pitch = (1.7 * Math.cos(ageTicks * .94) + .55 * Math.cos(ageTicks * 1.77)) * power;
        double yaw = .45 * Math.sin(ageTicks * 1.19) * power;
        double roll = .8 * Math.sin(ageTicks * .81) * power;
        return new Angles(pitch, yaw, roll);
    }
    private WalkerImpactShake() {}
}
