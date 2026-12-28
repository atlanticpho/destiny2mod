package com.atlanticpho.destiny2mod.ability;

/**
 * Unregistered scalar port of proven A754 / 80802DCC target-record branches.
 *
 * <p>Current build 245048: BE0F80, BDA9A0, BDBAA0 and BE7060. Field names
 * retain native offsets because the surrounding contact, owner and protected
 * BE76B0 continuation are not fully resolved. This class creates no actors,
 * effects or events and supplies no replacement for those continuations.</p>
 */
public final class NativeSolarTargetClock {
    public static final int ORIGINAL_DEFINITION_FLAGS_48 = 0x22000;
    public static final float ORIGINAL_AGE_GATE_10C = 0.0F;
    public static final float ORIGINAL_TERMINAL_110 = 10.0F;
    public static final int ORIGINAL_COUNT_THRESHOLD_74 = -1;
    public static final byte ORIGINAL_TERMINAL_MODE_114 = 0;
    public static final int ORIGINAL_OWNER_CAP_1B8 = 0;
    public static final int ORIGINAL_OWNER_CAP_1BC = 0;

    public enum TerminalContinuation {
        NONE,
        CALL_BDE040
    }

    /** Routes in the recovered original BE76B0 business prologue, before its gates. */
    public enum PendingRoute {
        CHECK_BDA9A0,
        FINISH_BE7A39,
        SPECIAL_OWNER_BE770B,
        RETURN_ORIGINAL_TRUE
    }

    /** Original mutable fields; the complete source initializer owns their values. */
    public static final class Target {
        public float age100;
        public float age104;
        public float limit108;
        public float limit10C;
        public float limit110;
        public byte mode114;
        public byte counter116;
        public int count120;
        public int count134;
        public int flags160;
        public byte pendingC0;
        public byte pendingC1;
        public byte overrideC2;
        public long payloadD0;
        public long payloadD8;
        public long payloadE0;
        public long payloadE8;
    }

    private NativeSolarTargetClock() {
    }

    /** BE0FF8..BE1035: counter comparison is signed byte; arithmetic is f32. */
    public static void advanceOriginalCounters(Target target, float callerDeltaXmm3) {
        if (target.counter116 < 127) {
            target.counter116++;
        }
        target.age100 = callerDeltaXmm3 + target.age100;
        if ((target.flags160 & 8) != 0) {
            target.age104 = callerDeltaXmm3 + target.age104;
        }
    }

    /** Complete BDA9A0 leaf. Cap comparisons are strictly greater, not greater/equal. */
    public static boolean originalBDA9A0Gate(Target target, int ownerCap1B8, int ownerCap1BC) {
        return (target.flags160 & ((1 << 11) | (1 << 15))) != 0
                || ownerCap1B8 > 0 && target.count134 > ownerCap1B8
                || ownerCap1BC > 0 && target.count120 > ownerCap1BC
                || target.age100 >= target.limit10C;
    }

    /** BDB35F..BDB38C: admission to the original BDBEB0 contact-record query. */
    public static boolean canEnterOriginalBDBEB0(Target target) {
        boolean pendingAllowed = (target.pendingC0 & 0xFB) == 0
                || target.pendingC0 == 1 && target.limit10C > target.age100;
        return pendingAllowed && (target.flags160 & 0x206) == 0;
    }

    /**
     * Actual Solar action29CF word28 is either0 or128. BD6936..BD6963 tests
     * the latter with original actor-resource lookup and both original predicates.
     * Values supplied here must be original results; no actor category is inferred.
     */
    public static boolean matchesOriginalSolarActionWord28(int sourceWord28,
            int original6F2BB0Result, boolean originalA3E590Result, boolean original1742D10Result) {
        if (sourceWord28 == 0) {
            return true;
        }
        if (sourceWord28 == 128) {
            return original6F2BB0Result != -1 && originalA3E590Result && original1742D10Result;
        }
        throw new IllegalArgumentException("Unrestored source action word28");
    }

    /**
     * BE11C5..BE11E1 and BE129F..BE12C2. Call at this original stage only;
     * the intervening BF0B20 result can independently reach the same write.
     */
    public static void applyOriginalSecondaryAgeBranch(Target target) {
        if ((target.flags160 & 8) != 0 && target.age104 >= target.limit108) {
            writePending0101IfBelowOne(target);
        }
    }

    /** BE129F's shared pending write, also used after an actual successful BF0B20. */
    public static void writePending0101IfBelowOne(Target target) {
        if (target.pendingC0 < 1) {
            replacePending(target, (byte) 1, (byte) 1);
        }
    }

    /**
     * BE12C9..BE1375. Invoke after earlier source stages; this method does not
     * skip their contact queries or assume the protected continuation succeeds.
     */
    public static TerminalContinuation applyOriginalTerminalBranch(Target target, int countThreshold74) {
        if ((target.flags160 & (1 << 25)) != 0) {
            return TerminalContinuation.NONE;
        }
        boolean reached = countThreshold74 != -1
                ? target.counter116 >= countThreshold74
                : target.age100 >= target.limit110;
        if (!reached) {
            return TerminalContinuation.NONE;
        }
        if (target.mode114 == 2) {
            return TerminalContinuation.CALL_BDE040;
        }
        if (target.mode114 == 1) {
            writePending0101IfBelowOne(target);
        } else if (target.pendingC0 < 2 && (target.mode114 != 0 || target.pendingC0 != 1)) {
            replacePending(target, (byte) 2, (byte) 1);
        }
        return TerminalContinuation.NONE;
    }

    /**
     * After the original BDE515 target358 gate admits kind4, payload byte0=1
     * takes BDBB33's arm path, independently of BDA9A0. Payload overrides and
     * their BE97B0 call remain the responsibility of the original dispatcher.
     */
    public static void armOriginalKind4NonzeroPayload(Target target) {
        replacePending(target, (byte) 1, (byte) 3);
    }

    /** BE7312 runs after the original BD5C90 and vector update, for enabled targets. */
    public static void markAfterOriginalBE7060Update(Target target) {
        target.flags160 |= 1 << 19;
    }

    /** BE1375..BE1389; true requests the original BE76B0 call, without predicting its result. */
    public static boolean needsOriginalBE76B0(Target target) {
        return (target.flags160 & (1 << 19)) != 0 && target.pendingC0 != 0;
    }

    /**
     * Existing same-build stage3 RVA4E125D8 restores the original prologue:
     * C0==1 reaches BE7855, C0==2 reaches BE7A39, C0==3 reaches BE770B.
     * This class does not claim that the protected entry prefix is resolved.
     */
    public static PendingRoute originalBE76B0PendingRoute(byte pendingC0) {
        return switch (pendingC0) {
            case 1 -> PendingRoute.CHECK_BDA9A0;
            case 2 -> PendingRoute.FINISH_BE7A39;
            case 3 -> PendingRoute.SPECIAL_OWNER_BE770B;
            default -> PendingRoute.RETURN_ORIGINAL_TRUE;
        };
    }

    /** BDA101..BDA143: only the original owner authority result is admissible. */
    public static boolean canEnterOriginalBDA0E0(Target target, boolean originalOwnerAuthority) {
        return (target.flags160 & (1 << 8)) == 0 && originalOwnerAuthority;
    }

    /** BE1399..BE13B7: clear only after the actual original continuation returns true. */
    public static void clearAfterSuccessfulOriginalBE76B0(Target target) {
        replacePending(target, (byte) 0, (byte) 0);
    }

    private static void replacePending(Target target, byte pendingC0, byte pendingC1) {
        target.pendingC0 = pendingC0;
        target.pendingC1 = pendingC1;
        target.overrideC2 = 0;
        target.payloadD0 = 0L;
        target.payloadD8 = 0L;
        target.payloadE0 = 0L;
        target.payloadE8 = 0L;
    }
}
