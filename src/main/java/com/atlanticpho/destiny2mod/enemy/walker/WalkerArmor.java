package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.Arrays;
import java.util.Objects;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle.Leg;

/** Server-owned armor; deliberately independent of Minecraft for persistence/damage checks. */
public final class WalkerArmor {
    public static final float MAX_HP = 80.0F;
    private final float[] hp = new float[Leg.values().length];

    public WalkerArmor() { Arrays.fill(hp, MAX_HP); }
    public float health(Leg leg) { return hp[Objects.requireNonNull(leg).ordinal()]; }

    /** True means accepted armor damage, not necessarily an armor break. */
    public boolean damage(WalkerLifecycle lifecycle, Leg leg, float amount) {
        Objects.requireNonNull(leg);
        if (!Float.isFinite(amount) || amount <= 0 || health(leg) <= 0) return false;
        switch (lifecycle.view().phase()) {
            case ACTIVE, COLLAPSING, EXPOSED, RECOVERING -> { }
            default -> { return false; }
        }
        float remaining = Math.max(0, health(leg) - amount);
        if (remaining == 0 && !lifecycle.breakLeg(leg)) return false;
        hp[leg.ordinal()] = remaining;
        return true;
    }

    /** A persisted broken bit wins over stale positive HP; zero HP also restores its bit. */
    public int restore(float[] saved, int brokenMask) {
        int mask = brokenMask & 0x3f;
        for (Leg leg : Leg.values()) {
            int i = leg.ordinal();
            float value = i < saved.length && Float.isFinite(saved[i]) ? saved[i] : MAX_HP;
            hp[i] = (mask & (1 << i)) != 0 ? 0 : Math.max(0, Math.min(MAX_HP, value));
            if (hp[i] == 0) mask |= 1 << i;
        }
        return mask;
    }
}
