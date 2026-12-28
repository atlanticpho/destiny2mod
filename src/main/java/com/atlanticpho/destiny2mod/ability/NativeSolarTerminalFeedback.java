package com.atlanticpho.destiny2mod.ability;

/**
 * Unregistered source selection for A752's 3F70+C0 / 211C / 211E feedback list.
 * The loaded feedback reference is 31DE; 3F70+110 (3F71) is authored zero.
 * This class neither selects runtime recipients nor creates effects.
 */
public final class NativeSolarTerminalFeedback {
    public static final int ORIGINAL_SOURCE_TAG = 0x80C3A44C;
    public static final long ORIGINAL_SOURCE_HASH64 = 0x94F4CA9723ED0000L;
    public static final int ORIGINAL_AUTHORED_ROW_FLAGS = 2;

    private NativeSolarTerminalFeedback() {
    }

    /**
     * 191B193..191B1C5 uses 1743780 output+1C, produced by ED4BD0.
     * Its actor/3FF7 query must have succeeded before supplying this value.
     * The channel's semantic name remains unassigned pending source proof.
     */
    public static boolean originalRowState(float originalOutput1C) {
        return originalOutput1C > 0.0F;
    }

    /** 191B2CF..191B3B0: mode 1 is excluded when true, mode 0 when false. */
    public static boolean isOriginalModeAdmitted(byte originalMode, boolean originalRowState) {
        return originalRowState ? originalMode != 1 : originalMode != 0;
    }

    /** 191B3B6..191B411: the caller flag or clear authored bit 0 admits the row. */
    public static boolean isOriginalFlagAdmitted(byte originalFlags, boolean originalCallerFlag) {
        return originalCallerFlag || (originalFlags & 1) == 0;
    }

    /** A752 has exactly mode 0 then mode 1, with both flag bytes equal to 2. */
    public static int selectOriginalA752Row(float originalOutput1C) {
        return originalRowState(originalOutput1C) ? 0 : 1;
    }
}
