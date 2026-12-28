package com.atlanticpho.destiny2mod.ability;

import java.util.function.IntFunction;
import java.util.function.IntPredicate;

/**
 * Unregistered port of Solar A754's owned default contact-group ordering.
 * Original modifier/override groups must run before this fallback (BDF300).
 * Original loaded type handles and complete BD6290 predicates are inputs;
 * this class does not invent contact records or resolve actors/effects.
 */
public final class NativeSolarContactSelection {
    public static final int TYPE_A721_NAME8 = 0x54FC684B;
    public static final int TYPE_A19C_NAME8 = 0x607B4196;

    /** BCA7F0 compares name8 then follows the original loaded parent handle12. */
    public record OriginalType(int name8, int parent12) {
    }

    public enum Action {
        NONE(-1, new int[0]),
        ROW_6832(6832, new int[]{9, 4}),
        ROW_7384(7384, new int[]{9, 10}),
        ROW_8528(8528, new int[]{9, 17});

        private final int sourceOffset;
        private final int[] dispatchKinds;

        Action(int sourceOffset, int[] dispatchKinds) {
            this.sourceOffset = sourceOffset;
            this.dispatchKinds = dispatchKinds;
        }

        public int sourceOffset() {
            return sourceOffset;
        }

        /** BD8690 traverses the selected source terminal list in reverse order. */
        public int[] originalDispatchKinds() {
            return dispatchKinds.clone();
        }
    }

    private NativeSolarContactSelection() {
    }

    /**
     * BDF300 reverses the two owned29CC groups; BD6290 reverses each29CF list.
     * A false complete predicate continues to the next original candidate.
     */
    public static Action selectOwnedDefaultAfterOriginalOverrides(int originalTypeHandle,
            IntFunction<OriginalType> originalLoadedTypeLookup, IntPredicate completeOriginalActionPredicate) {
        if (matchesOriginalTypeAncestry(originalTypeHandle, TYPE_A19C_NAME8, originalLoadedTypeLookup)
                && completeOriginalActionPredicate.test(8528)) {
            return Action.ROW_8528;
        }
        if (matchesOriginalTypeAncestry(originalTypeHandle, TYPE_A721_NAME8, originalLoadedTypeLookup)) {
            if (completeOriginalActionPredicate.test(7384)) {
                return Action.ROW_7384;
            }
            if (completeOriginalActionPredicate.test(6832)) {
                return Action.ROW_6832;
            }
        }
        return Action.NONE;
    }

    public static boolean matchesOriginalTypeAncestry(int originalTypeHandle, int selectorName8,
            IntFunction<OriginalType> originalLoadedTypeLookup) {
        int current = originalTypeHandle;
        while (current != -1) {
            OriginalType type = originalLoadedTypeLookup.apply(current);
            if (type == null) {
                throw new IllegalArgumentException("Missing original loaded contact type");
            }
            if (type.name8() == selectorName8) {
                return true;
            }
            current = type.parent12();
        }
        return false;
    }
}
