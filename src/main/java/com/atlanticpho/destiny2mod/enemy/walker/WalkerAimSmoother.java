package com.atlanticpho.destiny2mod.enemy.walker;

/** Client presentation only. Packets change targets, never the two render samples mid-frame. */
public final class WalkerAimSmoother {
    private float previousYaw, yaw, previousPitch, pitch;
    private boolean initialized;

    public void tick(float targetYaw, float targetPitch) {
        if (!initialized) {
            previousYaw = yaw = targetYaw;
            previousPitch = pitch = targetPitch;
            initialized = true;
            return;
        }
        previousYaw = yaw;
        previousPitch = pitch;
        // Bounded smoothing, with no speculative motion beyond the latest authoritative target.
        yaw += (targetYaw - yaw) * 0.5F;
        pitch += (targetPitch - pitch) * 0.5F;
    }

    public float yaw(float partial) { return previousYaw + Math.clamp(partial, 0, 1) * (yaw - previousYaw); }
    public float pitch(float partial) { return previousPitch + Math.clamp(partial, 0, 1) * (pitch - previousPitch); }
}
