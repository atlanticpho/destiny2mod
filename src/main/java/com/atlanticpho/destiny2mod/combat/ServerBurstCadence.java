package com.atlanticpho.destiny2mod.combat;

/** Counts accepted rounds, not client requests. Weapon swaps never clear the shot clock. */
public final class ServerBurstCadence {
    private String weapon = "";
    private int rounds;
    private long lastAccepted;
    private boolean hasAccepted;
    private final java.util.function.LongSupplier clock;

    public ServerBurstCadence() { this(System::nanoTime); }
    public ServerBurstCadence(java.util.function.LongSupplier clock) { this.clock = clock; }

    public long afterAccepted(String identity, int count, long withinMillis, long afterMillis) {
        return afterAcceptedAt(identity,count,withinMillis,afterMillis,clock.getAsLong());
    }
    public long afterAcceptedAt(String identity,int count,long withinMillis,long afterMillis,long now) {
        if (!weapon.equals(identity) || (hasAccepted && afterMillis>withinMillis && now-lastAccepted
                >= afterMillis*1_000_000L)) rounds = 0;
        lastAccepted = now;
        hasAccepted = true;
        weapon = identity;
        rounds++;
        if (rounds >= Math.max(1, count)) {
            rounds = 0;
            return Math.max(1, afterMillis);
        }
        return Math.max(1, withinMillis);
    }

    public void clear() { weapon = ""; rounds = 0; hasAccepted = false; }
}
