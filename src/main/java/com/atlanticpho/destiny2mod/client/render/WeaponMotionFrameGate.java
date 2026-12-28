package com.atlanticpho.destiny2mod.client.render;

/** Once one visible draw is ambiguous, later draws cannot re-enable its frame's motion texture. */
public final class WeaponMotionFrameGate {
    private long frame = Long.MIN_VALUE;
    private long suppressions;
    public void suppress(long now) { if(frame!=now)suppressions++;frame=now; }
    public boolean allows(long now) { return now>0 && now!=frame; }
    public long frame() { return frame; }
    public long suppressions() { return suppressions; }
}
