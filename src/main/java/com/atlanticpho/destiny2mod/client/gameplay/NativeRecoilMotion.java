package com.atlanticpho.destiny2mod.client.gameplay;

/** SK2999 angular shot / target-return arithmetic. Inputs must be bound by the
 * caller; this class does not infer device, stance, camera or script events.
 * Coordinates are the original two angular lanes, not Minecraft Euler angles.
 */
public final class NativeRecoilMotion {
    private NativeRecoilMotion() {}
    public record V2(float x, float y) {
        public V2 { finite(x); finite(y); }
    }
    public record Shot(V2 delta, V2 target, float duration, int seed) {
        public Shot { nonnegative(duration); }
    }
    public record Motion(V2 current, V2 target, float remaining) {
        public Motion { nonnegative(remaining); }
    }
    public record Scope(float cap, float kickSpeed, float returnSpeed, float inverseZoom) {}
    private static final float EPSILON = .0001f;
    /** CC7AD0 comparison vector at SK2999 RVA 0267AC50, verified by the oracle. */
    public static final float SOURCE_ZERO_TOLERANCE = .0001f;

    private static void finite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Nonfinite recoil input");
    }
    private static void nonnegative(float value) {
        finite(value);
        if (value < 0) throw new IllegalArgumentException("Negative recoil time or limit");
    }
    private static void bounds(float lo, float hi) {
        finite(lo); finite(hi);
        if (lo > hi) throw new IllegalArgumentException("Reversed recoil bounds");
    }

    /** CAF55F..CAF907: one random angle and one state fraction for all lanes.
     * The target starts at the current offset, not the previous target. */
    public static Shot shot(V2 current, float[] minimum, float[] maximum, float fraction,
                            int seed, float multiplier, float cap, float kickSpeed, float period) {
        if (minimum.length != 4 || maximum.length != 4) throw new IllegalArgumentException("Four recoil lanes required");
        for (float v : minimum) finite(v);
        for (float v : maximum) finite(v);
        finite(fraction); finite(multiplier);
        nonnegative(cap); nonnegative(kickSpeed); nonnegative(period);
        float lane0 = (maximum[0] - minimum[0]) * fraction + minimum[0];
        float lane1 = (maximum[1] - minimum[1]) * fraction + minimum[1];
        float lane2 = (maximum[2] - minimum[2]) * fraction + minimum[2];
        float lane3 = (maximum[3] - minimum[3]) * fraction + minimum[3];
        seed = seed * 0x19660d + 0x3c6ef35f;
        float phase = (seed >>> 16) * (1f / 65535f) * (float)(2 * Math.PI);
        V2 delta = new V2((lane0 + (float)Math.cos(phase) * lane2) * multiplier,
                          (lane1 + (float)Math.sin(phase) * lane3) * multiplier);
        float x = current.x + delta.x, y = current.y + delta.y;
        double length = Math.hypot(x, y);
        if (length > cap) {
            x = (float)(x / length * cap); y = (float)(y / length * cap); length = cap;
        }
        return new Shot(delta, new V2(x, y), kickSpeed > 0 ? (float)(length / kickSpeed) : period, seed);
    }

    /** CCED10: finishing the outward leg schedules return; surplus frame time
     * is not spent on the new leg. A zero return speed leaves the offset. */
    public static Motion step(Motion state, float returnSpeed, float dt, float tolerance) {
        nonnegative(returnSpeed); nonnegative(dt); nonnegative(tolerance);
        if (state.remaining <= 0) return state;
        float weight = Math.min(dt / state.remaining, 1f);
        V2 candidate = new V2(state.current.x + (state.target.x - state.current.x) * weight,
                               state.current.y + (state.target.y - state.current.y) * weight);
        V2 current = Math.abs(candidate.x - state.current.x) > tolerance || Math.abs(candidate.y - state.current.y) > tolerance
            ? candidate : state.current;
        float remaining = Math.max(state.remaining - dt, 0);
        V2 target = state.target;
        if (remaining == 0 && (Math.abs(target.x) > tolerance || Math.abs(target.y) > tolerance)) {
            remaining = returnSpeed > 0 ? (float)(Math.hypot(current.x, current.y) / returnSpeed) : 0;
            target = new V2(0, 0);
        }
        return new Motion(current, target, remaining);
    }

    public static float fractionShot(float growth, float provider, float multiplier, float lo, float hi) {
        finite(growth); finite(provider); finite(multiplier); bounds(lo, hi);
        return Math.clamp((growth + provider) * multiplier, lo, hi);
    }
    public static float fractionDecay(float current, float dt, float recovery, float lo, float hi, boolean suspended) {
        finite(current); finite(recovery); nonnegative(dt); bounds(lo, hi);
        if (suspended || current <= 0) return current;
        float rate = Math.abs(recovery) < EPSILON ? 10000000f : 1f / recovery;
        return Math.clamp(current - dt * rate, lo, hi);
    }
    public static Scope scope(float cap, float kick, float recovery, float capFactor, float kickFactor,
                              float recoveryFactor, Float nativeZoom) {
        nonnegative(cap); nonnegative(kick); nonnegative(recovery); nonnegative(capFactor); nonnegative(kickFactor); nonnegative(recoveryFactor);
        float inverse = 1;
        if (nativeZoom != null) {
            finite(nativeZoom);
            if (Math.abs(nativeZoom) >= EPSILON) inverse = 1f / nativeZoom;
        }
        return new Scope(cap * capFactor * inverse, kick * kickFactor, recovery * recoveryFactor, inverse);
    }
    public static float zoom(float phase, float a, float b, float baseAngle, boolean forward) {
        finite(phase); finite(a); finite(b); finite(baseAngle);
        if (!forward) phase = 1 - phase;
        float angle = a + (b - a) * phase;
        return Math.abs(angle) >= EPSILON ? baseAngle / angle : 1;
    }

    /** MC aim response. Convolve a shot-period box with a smooth attack.
     * Adjacent equal shots have complementary ramps, hence constant velocity
     * during sustained fire. Integrate at frame boundaries, including partial
     * frames before a shot. No return motion is fed into player input.
     */
    public static final class AimQueue {
        private static final class Pulse {
            final V2 delta;
            final double width, ramp;
            double age, applied;
            Pulse(V2 delta, double width, double ramp) {
                this.delta = delta;
                this.width = width;
                this.ramp = ramp;
            }
            // Integral of smoothstep(clamp(t/ramp, 0, 1)).
            double area(double t) {
                if (t <= 0) return 0;
                if (t >= ramp) return t - ramp * .5;
                double u = t / ramp;
                return t * u * u * (1 - .5 * u);
            }
            double fraction() {
                return age >= width + ramp ? 1 : (area(age) - area(age - width)) / width;
            }
        }
        private final java.util.ArrayList<Pulse> pending = new java.util.ArrayList<>();
        private final java.util.Map<Long,Pulse> predictions=new java.util.HashMap<>();
        public V2 receipt(long request,boolean accepted) {
            Pulse p=predictions.remove(request);
            if(p==null)return null;
            if(!accepted){
                pending.remove(p);
                // Cancel the tail and ease out only the already applied share.
                if(p.applied>0)pending.add(new Pulse(new V2((float)(-p.applied*p.delta.x),
                        (float)(-p.applied*p.delta.y)),.08,.065));
            }
            return p.delta;
        }
        public int waiting(){return predictions.size();}
        public void fire(Shot shot,float period,boolean repeating){fire(shot,period,repeating,0);}
        public void fire(Shot shot,float period,boolean repeating,long request) {
            nonnegative(period);

            // The model's time to reach its angular cap can be zero. The
            // input response instead follows cadence, with a short tail for
            // single shots and a bounded rise for very slow heavy weapons.
            double width = Math.clamp((double)period, .065, repeating ? .18 : .095);
            var pulse=new Pulse(shot.delta, width, repeating ? .1 : .065);
            if(request!=0)predictions.put(request,pulse);
            if(shot.delta.x!=0||shot.delta.y!=0)pending.add(pulse);
        }
        public V2 advance(float dt) {
            nonnegative(dt);
            double x = 0, y = 0;
            for (int i = pending.size() - 1; i >= 0; i--) {
                Pulse p = pending.get(i);
                p.age += dt;
                double fraction = p.fraction(), step = fraction - p.applied;
                x += p.delta.x * step;
                y += p.delta.y * step;
                p.applied = fraction;
                if (fraction >= 1) pending.remove(i);
            }
            return new V2((float)x, (float)y);
        }
        public int pendingCount() { return pending.size(); }
        public float pendingLength() {
            double x = 0, y = 0;
            for (Pulse p : pending) {
                x += p.delta.x * (1 - p.applied);
                y += p.delta.y * (1 - p.applied);
            }
            return (float)Math.hypot(x, y);
        }
    }

    /** Owns one weapon's angular state. No wall clock, frame-rate clamp,
     * inferred curve slot or per-weapon constants are hidden here. */
    public static final class Controller {
        private Motion state = new Motion(new V2(0, 0), new V2(0, 0), 0);
        private float fraction;
        private int seed;
        public Controller(int seed) { this.seed = seed; }
        public Motion state() { return state; }
        public float fraction() { return fraction; }
        public int seed() { return seed; }
        public void reset(int newSeed) {
            state = new Motion(new V2(0, 0), new V2(0, 0), 0); fraction = 0; seed = newSeed;
        }
        public Shot fire(float growth, float providerValue, float fractionMultiplier, float lo, float hi,
                         float[] minimum, float[] maximum, float shotMultiplier, float cap, float kick, float period) {
            float nextFraction = fractionShot(growth, providerValue, fractionMultiplier, lo, hi);
            Shot result = shot(state.current, minimum, maximum, nextFraction, seed, shotMultiplier, cap, kick, period);
            // Commit after all arguments and outputs validate, never half-update a shot.
            fraction = nextFraction; seed = result.seed;
            state = new Motion(state.current, result.target, result.duration);
            return result;
        }
        public V2 advance(float dt, float recoveryTime, float lo, float hi, boolean suspended,
                          float returnSpeed, float tolerance) {
            float nextFraction = fractionDecay(fraction, dt, recoveryTime, lo, hi, suspended);
            Motion next = step(state, returnSpeed, dt, tolerance);
            V2 change = new V2(next.current.x - state.current.x, next.current.y - state.current.y);
            fraction = nextFraction; state = next;
            return change;
        }
    }
}
