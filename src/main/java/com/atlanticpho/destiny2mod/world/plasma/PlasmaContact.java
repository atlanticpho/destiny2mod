package com.atlanticpho.destiny2mod.world.plasma;

/** Plasma contact and flow parameters. A fluid level is not a block height. */
final class PlasmaContact {
    static final int DELAY = 8;
    static final int DROP = 2;
    static final int SLOPE = 3;
    static final int LIGHT = 6;
    static final int PERIOD = 20;
    static final float DAMAGE = 1.0f;

    // Not serialized or shared. Only allocated for an entity after actual immersion.
    private boolean hasPulse;
    private int lastPulse;

    boolean tryPulse(int tick) {
        if (hasPulse && Integer.compareUnsigned(tick - lastPulse, PERIOD) < 0) return false;
        lastPulse = tick;
        hasPulse = true;
        return true;
    }

    static boolean touches(double minY, double maxY, int blockY, float height) {
        return maxY > blockY && minY < blockY + (double) height;
    }
}

