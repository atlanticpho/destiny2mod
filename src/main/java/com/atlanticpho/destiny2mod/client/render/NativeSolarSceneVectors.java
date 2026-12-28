package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/** Source 245048 opcode54 scene table. Unregistered until the entire skill is ready. */
public final class NativeSolarSceneVectors {
    public static final int OWNED_INDEX = 135;
    public static final int OWNED_KEY = 0xE6AEB9EC;
    public static final int SOURCE_COUNT = 212;
    private final float[] values;
    private int retainedSceneInteger;

    /** Load the locked 80C0CF5E resource, not zero-filled substitute values. */
    public NativeSolarSceneVectors(byte[] originalDefaultTable) {
        ByteBuffer source = ByteBuffer.wrap(originalDefaultTable).order(ByteOrder.LITTLE_ENDIAN);
        int count = source.getInt(8);
        if (count != SOURCE_COUNT || source.getInt(0x18) != count) {
            throw new IllegalArgumentException("Different original scene vector table");
        }
        int names = Math.toIntExact(0x20L + source.getLong(0x10));
        int data = Math.toIntExact(0x30L + source.getLong(0x20));
        int flags = Math.toIntExact(0x40L + source.getLong(0x30));
        if (source.getInt(names + OWNED_INDEX * 4) != OWNED_KEY
                || (source.getInt(flags + (OWNED_INDEX >>> 5) * 4) & (1 << (OWNED_INDEX & 31))) != 0) {
            throw new IllegalArgumentException("Different original opcode54 vector binding");
        }
        values = new float[count * 4];
        for (int i = 0; i < values.length; i++) values[i] = source.getFloat(data + i * 4);
        // Original 0340DD28 lies in PE virtual zero-fill. It is subsequently mutable.
        retainedSceneInteger = 0;
    }

    /** B1DE50/B21970: absent provider retains the last integer; absent player/settings returns 0. */
    public void beginScene(boolean originalProviderPresent, Byte playerSettingsByte3a) {
        if (originalProviderPresent) {
            retainedSceneInteger = playerSettingsByte3a == null ? 0 : playerSettingsByte3a.intValue();
        }
        // B20C4D..B20C6C: signed integer -> float, then splat to all four lanes.
        float lane = retainedSceneInteger;
        Arrays.fill(values, OWNED_INDEX * 4, OWNED_INDEX * 4 + 4, lane);
    }

    /** Bridge for source scene updates. Call in the original update order before snapshot(). */
    public void writeResolvedVector(int index, float x, float y, float z, float w) {
        checkIndex(index);
        int at = index * 4;
        values[at] = x;
        values[at + 1] = y;
        values[at + 2] = z;
        values[at + 3] = w;
    }

    /** 18EBFD0 freezes the complete table for the particle job, rather than sharing mutable data. */
    public Snapshot snapshot() { return new Snapshot(values.clone()); }

    private static void checkIndex(int index) {
        if (index < 0 || index >= SOURCE_COUNT) {
            // Native 979D30 leaves its caller scratch unmodified here. A fabricated zero is invalid.
            throw new IllegalArgumentException("Original scene lookup has no defined output for this index");
        }
    }

    public static final class Snapshot {
        private final float[] values;
        private Snapshot(float[] values) { this.values = values; }
        public float[] vector(int index) {
            checkIndex(index);
            return Arrays.copyOfRange(values, index * 4, index * 4 + 4);
        }
    }

    /** C2D802 handles a null context separately from an invalid index in a non-null table. */
    public static float[] lookup(Snapshot context, int unsignedOperand) {
        if ((unsignedOperand & ~0xff) != 0) throw new IllegalArgumentException("Opcode54 operand is one byte");
        return context == null ? new float[4] : context.vector(unsignedOperand);
    }
}
