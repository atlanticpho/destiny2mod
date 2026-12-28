package com.atlanticpho.destiny2mod.ability;

/** Frozen C31069/C31163 405C selection and 4063 expiry admission. Unregistered. */
public final class NativeSolarChildAdmission {
    private NativeSolarChildAdmission() {}

    public record Action(int sourceRow, int sourcePayload, int kind, int scalarBits) {
        public float scalar() { return Float.intBitsToFloat(scalarBits); }
    }

    /** 110120 -> 1727EF0 kind3 -> ED0660 -> 093D20. The two original
     * 976E masks are complements; no category restriction is enabled.
     * Input is the real 854470/08DA10 damage-context mask, in source word order.
     * 16ED3E0 passes these selected rows to16F0880 via its stack+60 argument. */
    public static Action selectConditionAction(int componentTag, int[] actualDamageTags) {
        requireSource(componentTag);
        if (actualDamageTags == null || actualDamageTags.length != 14)
            throw new IllegalArgumentException("Original damage context requires 14 tag words");
        boolean bit375 = (actualDamageTags[11] & 0x00800000) != 0;
        return bit375 ? new Action(5504, 6012, 3, 0x42C80000)
                : new Action(5544, 6444, 3, 0x33D6BF95);
    }

    /** EDAB60's original exact-type search finds no40B2 in either source.
     * Their sole4063+B8 payload is40AB; ECFE3B therefore exits atED022C.
     * This is a source-definition reduction, not an external actor predicate. */
    public static boolean hasExpirySpawnAction(int componentTag) {
        requireSource(componentTag);
        return false;
    }

    /** Actual16F0880 inputs after the original selected-group lookup. The
     * current value comes from ED07F0 or855AE0; scale from855EC0 times the
     * caller's original scalar. These must come from the selected actor. */
    public record Selected(float currentValue, float scale, boolean protectedEDB7C0,
                           boolean groupByte18, int mode3DB950, boolean ruleByte41,
                           boolean definitionByte661) {}

    public record Applied(float context2D0, int context60, float context300,
                          boolean consumed, boolean cleared) {}

    /** 16F0A57..16F0DD4 for the two source3F37 actions. Keeping the original
     * operations exposes why100 and1e-7 are percentages of the admitted
     * amount, rather than independent actor damage values. */
    public static Applied applyConditionAction(Action action, Selected selected,
            float[] originalFactors, float context2D0, float context2F4,
            int context60, float context300) {
        if (action.kind != 3) throw new IllegalArgumentException("Original kind3 action required");
        float epsilon = Float.intBitsToFloat(0x38D1B717);
        float scale = selected.scale;
        if (!(scale > epsilon)) return new Applied(context2D0,context60,context300,false,false);
        float multiplier = originalMultiplier(originalFactors);
        float amount = multiplier*context2D0;
        float limited = amount/scale;
        if (limited-selected.currentValue >= 0.0f) limited = selected.currentValue;
        float processed = limited*scale;
        float removed = action.scalar()*processed/100.0f;
        if (Float.MAX_VALUE > context2F4)
            removed = action.scalar()/100.0f*context2F4+(amount-context2F4);
        if (1.0f/scale > selected.currentValue-limited
                && !selected.protectedEDB7C0 && !selected.groupByte18) {
            return new Applied(0.0f,updateBit18(context60,selected.ruleByte41),context300,true,true);
        }
        if (!(processed > 0.0f) && selected.mode3DB950 == 3)
            return new Applied(context2D0,context60,context300,false,false);
        float decrement = Math.abs(multiplier)-epsilon >= 0.0f ? removed/multiplier : 1.0f;
        float next = context2D0-decrement;
        // 853B7B: unordered preserves NaN, while values <=epsilon become +0.
        if (epsilon >= next) next = 0.0f;
        if (context2D0 > epsilon && epsilon >= next) {
            context60 = updateBit18(context60,selected.ruleByte41);
            if (selected.definitionByte661) context300 = 1.0f;
        }
        return new Applied(next,context60,context300,true,false);
    }

    /** 16F0B82..16F0C28 and853AE0 use this exact float operation order. */
    public static float originalMultiplier(float[] fields) {
        if (fields == null || fields.length != 15)
            throw new IllegalArgumentException("Original modifier record has15 float fields");
        float value = fields[10]+1.0f;
        value += fields[12]; value += fields[11]; value += fields[13]; value += fields[14];
        value *= fields[0]; value *= fields[2]; value *= fields[3]; value *= fields[5];
        value *= fields[1]; value *= fields[4]; value *= fields[6]; value *= fields[7];
        value *= fields[8]; value *= fields[9];
        return value;
    }

    private static int updateBit18(int flags, boolean value) {
        return value ? flags | 0x40000 : flags & ~0x40000;
    }

    private static void requireSource(int tag) {
        if (tag != NativeSolarChildEntityLifecycle.C31069 && tag != NativeSolarChildEntityLifecycle.C31163)
            throw new IllegalArgumentException("Unknown original 3FFC component");
    }
}
