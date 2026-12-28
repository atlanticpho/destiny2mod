package com.atlanticpho.destiny2mod.util.math;

/** Synchronous damped spring driven by a linearly varying target. */
public class SecondOrderDynamics {
    private final double k1, k2, k3;
    private double position, velocity, previousTarget;
    private long lastNanos;
    private boolean started;

    public SecondOrderDynamics(float f, float z, float r, float x0) {
        double omega = 2 * Math.PI * f;
        k1 = 2 * z / omega;
        k2 = 1 / (omega * omega);
        k3 = r * z / omega;
        previousTarget = position = x0;
    }

    public float update(float x) {
        long now = System.nanoTime();
        if (!started) {
            started = true;
            lastNanos = now;
            return get();
        }
        double dt = Math.min((now - lastNanos) * 1e-9, 0.1);
        lastNanos = now;
        if (dt <= 0 || !Float.isFinite(x)) return get();

        // Implicit midpoint for k2*y'' + k1*y' + y = x + k3*x'.
        // Integrate the target delta directly to avoid dividing by a tiny dt.
        double half = dt * 0.5;
        double deltaVelocity = (dt * ((previousTarget + x) * 0.5 - position
            - (k1 + half) * velocity) + k3 * (x - previousTarget))
            / (k2 + half * (k1 + half));
        position += dt * (velocity + 0.5 * deltaVelocity);
        velocity += deltaVelocity;
        previousTarget = x;
        return get();
    }

    public float get() {
        return (float) position;
    }

    public void setTarget(float target) {
        update(target);
    }

    public void stop() {
        started = false;
    }
}
