package com.atlanticpho.destiny2mod.client.animation;

/** Model-independent gait math. Angles are radians; this class never produces root translation. */
public final class GuardianGaitPose {
    public static final float WALK_LEAN_DEGREES = 3;
    public static final float SPRINT_LEAN_DEGREES = 10;
    public static final float STRAFE_LEAN_DEGREES = 5;
    public static final float TURN_LEAN_DEGREES = 3.5f;
    public static final float LANDING_KNEE_DEGREES = 18;
    private static final float BLEND_STEP = .25f;
    private static final Snapshot REST = new Snapshot(0, 0, 0, 0, 0, 0, 0, 0, 0);

    private GuardianGaitPose() {}

    /** Horizontal direction relative to the rendered body: +forward, +right, unit length or zero. */
    public record Direction(float forward, float right) {}

    public static Direction direction(double worldX, double worldZ, float bodyYaw) {
        if (!Double.isFinite(worldX) || !Double.isFinite(worldZ) || !Float.isFinite(bodyYaw))
            return new Direction(0, 0);
        double speed = Math.hypot(worldX, worldZ);
        if (speed < .003 || !Double.isFinite(speed)) return new Direction(0, 0);
        double yaw = Math.toRadians(bodyYaw % 360), x = worldX / speed, z = worldZ / speed;
        return new Direction((float)(-Math.sin(yaw) * x + Math.cos(yaw) * z),
            (float)(-Math.cos(yaw) * x - Math.sin(yaw) * z));
    }

    /** Immutable render sample; repeated sampling never advances the gait or landing response. */
    public record Snapshot(float movement, float sprint, float airborne, float forward, float right,
                           float turn, float landing, float falling, float weight) {
        public float torsoPitch() {
            return radians((WALK_LEAN_DEGREES + (SPRINT_LEAN_DEGREES - WALK_LEAN_DEGREES) * sprint)
                * forward * (1 - airborne) + 3 * landing);
        }

        public float torsoRoll() {
            return -radians((STRAFE_LEAN_DEGREES * right + TURN_LEAN_DEGREES * turn * movement)
                * (1 - airborne));
        }

        public float knee(float phase) {
            return GuardianGaitPose.knee(phase, movement, sprint, airborne)
                - radians(16 * airborne * falling) + radians(LANDING_KNEE_DEGREES * landing);
        }

        public float elbow(float phase) {
            return GuardianGaitPose.elbow(phase, movement, sprint, airborne);
        }

        public float legPitch(float incoming) {
            return mix(incoming, -.42f + .14f * falling, airborne) - radians(8 * landing);
        }
    }

    /** Updated once per client tick, including for remote players; render frame rate is irrelevant. */
    public static final class State {
        private Snapshot previous = REST, current = REST;
        private boolean initialized, wasGrounded = true;
        private float previousYaw, downwardSpeed;

        public void update(float movement, boolean sprinting, boolean grounded, double dx, double dy,
                           double dz, float bodyYaw, boolean enabled) {
            previous = current;
            // Teleports and corrupt inputs must not create a fall impulse or a turning pose.
            boolean valid = Double.isFinite(dx) && Double.isFinite(dy) && Double.isFinite(dz)
                && Float.isFinite(bodyYaw) && Math.hypot(dx, dz) <= 4 && Math.abs(dy) <= 4;
            if (!valid || !enabled) {
                current = interpolate(current, REST, BLEND_STEP);
                downwardSpeed = 0;
                initialized = false;
                return;
            }
            float amount = unit(movement);
            Direction direction = direction(dx, dz, bodyYaw);
            float targetForward = direction.forward * amount, targetRight = direction.right * amount;
            float directionDistance = (float)Math.hypot(targetForward - current.forward, targetRight - current.right);
            float directionBlend = directionDistance <= BLEND_STEP ? 1 : BLEND_STEP / directionDistance;
            float turn = initialized ? clamp(wrapDegrees(bodyYaw - previousYaw) / 30, -1, 1) : 0;
            float landing = current.landing;
            if (initialized && grounded && !wasGrounded)
                landing = Math.max(landing, unit((downwardSpeed - .12f) / .65f));
            else landing = approach(landing, 0, .17f);
            if (grounded) downwardSpeed = 0;
            else downwardSpeed = unit((float)-dy);
            current = new Snapshot(approach(current.movement, amount, BLEND_STEP),
                approach(current.sprint, sprinting ? 1 : 0, .2f),
                approach(current.airborne, grounded ? 0 : 1, BLEND_STEP),
                mix(current.forward, targetForward, directionBlend),
                mix(current.right, targetRight, directionBlend),
                approach(current.turn, turn, BLEND_STEP), landing,
                approach(current.falling, grounded ? 0 : unit(((float)-dy - .08f) / .4f), BLEND_STEP),
                approach(current.weight, 1, BLEND_STEP));
            previousYaw = bodyYaw;
            wasGrounded = grounded;
            initialized = true;
        }

        public Snapshot sample(float partialTick) {
            return interpolate(previous, current, unit(partialTick));
        }
    }

    public static float knee(float phase, float movement, float sprint, float airborne) {
        float swing = Math.max(0, -(float)Math.cos(finite(phase)));
        float ground = swing * (24 + 32 * unit(sprint)) * unit(movement);
        float air = unit(airborne);
        return radians(ground * (1 - air) + 48 * air);
    }

    public static float elbow(float phase, float movement, float sprint, float airborne) {
        float ground = (8 + 12 * Math.max(0, (float)Math.cos(finite(phase))) + 35 * unit(sprint)) * unit(movement);
        float air = unit(airborne);
        return -radians(ground * (1 - air) + 35 * air);
    }

    public static float unit(float value) { return clamp(finite(value), 0, 1); }

    private static Snapshot interpolate(Snapshot a, Snapshot b, float t) {
        return new Snapshot(mix(a.movement, b.movement, t), mix(a.sprint, b.sprint, t),
            mix(a.airborne, b.airborne, t), mix(a.forward, b.forward, t), mix(a.right, b.right, t),
            mix(a.turn, b.turn, t), mix(a.landing, b.landing, t), mix(a.falling, b.falling, t),
            mix(a.weight, b.weight, t));
    }

    private static float wrapDegrees(float value) { return ((finite(value) % 360 + 540) % 360) - 180; }
    private static float approach(float value, float target, float step) { return value + clamp(target - value, -step, step); }
    private static float mix(float a, float b, float t) { return a + (b - a) * t; }
    private static float finite(float value) { return Float.isFinite(value) ? value : 0; }
    private static float clamp(float value, float low, float high) { return Math.max(low, Math.min(high, value)); }
    private static float radians(float degrees) { return degrees * (float)(Math.PI / 180); }
}
