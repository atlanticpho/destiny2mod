package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;
import java.util.List;

/** AA67E0/AA5E90/AA68D0 source request data; does not select or play a sound. */
final class NativeSolarAudioParameters {
    private static final int EMPTY = 0x811C9DC5;
    private final int[] names00 = empty(6);
    private final float[] values18 = new float[6];
    private final int[] switchGroups30 = empty(4);
    private final int[] switchValues40 = empty(4);
    // The owned Work6 writes neither of these original six-slot arrays.
    private final int[] original50 = empty(6);
    private final int[] original68 = empty(6);
    private final int flags80 = 0;
    private final float original84 = 0.0f;
    private int synchronization88 = 255;
    private final float original8C = 1.0f;

    /** The actual shared mixer allocation, not a private table per Work or sound. */
    static final class SynchronizationTable {
        private final long[] tokens31E8;
        private int count31E0;

        SynchronizationTable(int actualCount, long[] actualSlots) {
            if (actualCount < 0 || actualCount > 12 || actualSlots.length != 12)
                throw new IllegalArgumentException("Original audio synchronization allocation required");
            count31E0 = actualCount;
            tokens31E8 = actualSlots.clone();
        }

        /** AA68D0: invalid token or twelve occupied slots leaves request88 unchanged. */
        private void appendOriginal(NativeSolarAudioParameters request, long token) {
            // unsigned(token - 1) > unsigned(-3) is exactly token==0 || token==-1.
            if (token == 0L || token == -1L || count31E0 == 12) return;
            int index = count31E0++;
            request.synchronization88 = index;
            tokens31E8[index] = token;
        }
        int originalCount31E0() { return count31E0; }
        long originalToken31E8(int index) { return tokens31E8[index]; }
    }

    static NativeSolarAudioParameters ownedWork6(List<NativeSolarWork6.ParameterValue> values,
                                                 long token, SynchronizationTable actualMixer) {
        if (values.size() > 6)
            throw new IllegalArgumentException("18C0710 must clamp before building original bundle");
        var result = new NativeSolarAudioParameters();
        for (int index = 0; index < values.size(); index++) {
            var value = values.get(index);
            result.names00[index] = value.name();
            result.values18[index] = value.value();
        }
        // AA68D0 does nothing if the actual mixer allocation is absent.
        if (token != -1L && actualMixer != null) actualMixer.appendOriginal(result, token);
        return result;
    }

    int originalName00(int slot) { return names00[slot]; }
    float originalValue18(int slot) { return values18[slot]; }
    int originalSwitchGroup30(int slot) { return switchGroups30[slot]; }
    int originalSwitchValue40(int slot) { return switchValues40[slot]; }
    int original50(int slot) { return original50[slot]; }
    int original68(int slot) { return original68[slot]; }
    int originalFlags80() { return flags80; }
    float original84() { return original84; }
    int originalSynchronization88() { return synchronization88; }
    float original8C() { return original8C; }

    private static int[] empty(int count) {
        int[] result = new int[count];
        Arrays.fill(result, EMPTY);
        return result;
    }
}
