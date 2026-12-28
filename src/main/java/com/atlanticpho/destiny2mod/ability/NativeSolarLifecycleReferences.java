package com.atlanticpho.destiny2mod.ability;

/**
 * Unregistered, source-only reference selection for the two A754 lifecycle paths.
 * Inputs are original loaded 16-byte references. This creates no actor or effect,
 * supplies no target initializer, and does not replace protected native entries.
 */
public final class NativeSolarLifecycleReferences {
    public static final int ORIGINAL_TERMINAL9_SOURCE_TAG = 0x80A5A752;
    public static final long ORIGINAL_PENDING1_SOURCE_HASH64 = 0xCB1E4056BACA0000L;

    /** Original bytes: handle0, packed bytes4..7, hash64 at8. */
    public record Reference(int handle0, int packedMetadata4, long hash64At8) {
        public int flag4() {
            return packedMetadata4 & 0xFF;
        }
    }

    public record Pending1Selection(Reference selected, boolean publishOverrideToOwner208) {
    }

    private NativeSolarLifecycleReferences() {
    }

    /** BD3A0A..BD3A66: terminal9's payload8 sentinel alone selects definition1D0. */
    public static Reference selectOriginalTerminal9(Reference originalPayload8,
            Reference originalDefinition1D0) {
        return originalPayload8.handle0() == -1 ? originalDefinition1D0 : originalPayload8;
    }

    /** BE78AE..BE79FF, after the original pending1, BDA9A0 and authority gates. */
    public static Pending1Selection selectOriginalPending1(Reference originalTargetF0,
            Reference originalDefinition240, byte originalOverrideC2, Reference originalOverrideD0) {
        Reference selected = hasOriginalReference(originalTargetF0)
                ? originalTargetF0 : originalDefinition240;
        boolean publishOverride = originalOverrideC2 != 0 && hasOriginalReference(originalOverrideD0);
        if (publishOverride) {
            selected = originalOverrideD0;
        }
        return new Pending1Selection(selected, publishOverride);
    }

    /** BE78AE..BE78CE, BE79D6..BE79E3 and BE4541..BE4557 use the same predicate. */
    public static boolean hasOriginalReference(Reference reference) {
        return reference.handle0() != -1 || reference.flag4() == 0 && reference.hash64At8() != 0;
    }
}
