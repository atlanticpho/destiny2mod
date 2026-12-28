package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Original7781A0 and end-of-frame transform history in38F0C0. Unregistered. */
final class NativeSolarDistanceEmission {
    interface Banks {
        float scalar(int originalSignedBank, int originalScalarIndex);
    }

    private NativeSolarDistanceEmission() {}

    /** Actual3909E0 integer render-buffer record cursor; this is not a float/random value. */
    static int renderRecordCursor(boolean originalContextPresent, int originalBufferWord9C,
                                  int originalLiveBase214, int originalRetiredBase21C,
                                  int originalRecordOffsetB4, int originalRecordCount2AA,
                                  int originalRenderStride14C) {
        if (!originalContextPresent) return 0; //390AB5 ->390ABB, eax/ecx/edi all zero.
        if ((originalRecordCount2AA & ~0xff) != 0 || (originalRenderStride14C & ~0xff) != 0)
            throw new IllegalArgumentException("Original byte fields required");
        int bufferOffset = Integer.compareUnsigned(originalBufferWord9C, 0x10000000) >= 0
                ? originalBufferWord9C & 0x0fffffff : -1;
        int record = originalRecordCount2AA == 0 ? 0
                : originalLiveBase214 - originalRetiredBase21C + originalRecordOffsetB4;
        if (bufferOffset == -1 || record < 0) return 0;
        return record * originalRenderStride14C + (bufferOffset >>> 4);
    }

    /**
     * originalProgram is the complete serialized CPU definition; descriptors
     * EA/EC correspond to native descriptor table62/64. Current position is the
     * selected prepared transform[index*32+10], before history is shifted.
     */
    static int births(ByteBuffer originalProgram, Banks banks, float sourceDelta,
                      float[] preparedPosition, ByteBuffer originalRecord,
                      NativeSolarSourceTfx.OriginalMath math) {
        if (originalProgram == null || originalProgram.capacity() < 0xee
                || originalRecord == null || originalRecord.capacity() < 0xd0)
            throw new IllegalArgumentException("Original program and complete emitter record required");
        if (Byte.toUnsignedInt(originalProgram.get(0xea)) == 0xff || !(sourceDelta > 0.0f)) return 0;
        if (banks == null || math == null || preparedPosition == null || preparedPosition.length != 4)
            throw new IllegalArgumentException("Actual distance emitter inputs required");
        ByteBuffer record = originalRecord.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        float accumulated = 0.0f;
        if (Byte.toUnsignedInt(record.get(0xc9)) >= 1) {
            float x = preparedPosition[0] - record.getFloat(0x10);
            float y = preparedPosition[1] - record.getFloat(0x14);
            float z = preparedPosition[2] - record.getFloat(0x18);
            float squared = (y * y + x * x) + z * z;
            float estimate = math.reciprocalSqrtEstimate(squared);
            float product = estimate * estimate;
            product *= 0.5f * squared;
            float reciprocal = 0.5f - product;
            reciprocal *= estimate;
            reciprocal += estimate;
            if (Float.isNaN(reciprocal)) reciprocal = estimate;
            float distance = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : reciprocal * squared;
            float rate = banks.scalar(originalProgram.get(0xea), Byte.toUnsignedInt(originalProgram.get(0xeb)));
            accumulated = distance * rate;
            accumulated += record.getFloat(0xb0);
        }
        float minimum = banks.scalar(originalProgram.get(0xec), Byte.toUnsignedInt(originalProgram.get(0xed)));
        if (!(accumulated - minimum >= 0.0f)) accumulated = minimum;
        float value = accumulated - 10000.0f >= 0.0f ? 10000.0f : accumulated;
        //CVTTSS2SI64 -> low32 count -> unsigned32 to float -> fractional carry.
        long truncated = !Float.isFinite(value) || value >= 0x1.0p63f || value < -0x1.0p63f
                ? Long.MIN_VALUE : (long) value;
        int count = (int) truncated;
        record.putFloat(0xb0, value - (float) Integer.toUnsignedLong(count));
        return count;
    }

    /**
     *38FF53..390067. Called after the actual stage6/2/prepare work, never before
     * the distance birth calculation. No update on the source skip branches.
     * preparedTransform is the original32-byte quaternion/position record.
     */
    static void finishSourceFrame(ByteBuffer originalRecord, float[] preparedTransform,
                                  int sourceProgramFlags, int sourceRuntimeFlags2A4,
                                  float sourceDelta, boolean sourceActive2A8,
                                  int original3909E0RecordCursor) {
        if (originalRecord == null || originalRecord.capacity() < 0xd0)
            throw new IllegalArgumentException("Complete original emitter record required");
        if ((sourceProgramFlags & 0x100) == 0 || !(sourceDelta > Float.intBitsToFloat(0x3727c5ac))
                || (sourceRuntimeFlags2A4 & 0x800) != 0) return;
        ByteBuffer record = originalRecord.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        if (!sourceActive2A8) { record.put(0xc9, (byte) 0); return; }
        if (preparedTransform == null || preparedTransform.length != 8)
            throw new IllegalArgumentException("Original prepared transform required");
        for (int block = 3; block >= 1; block--)
            for (int lane = 0; lane < 8; lane++)
                record.putInt(block * 32 + lane * 4, record.getInt((block - 1) * 32 + lane * 4));
        for (int lane = 0; lane < 8; lane++) record.putFloat(lane * 4, preparedTransform[lane]);
        record.putInt(0x88, record.getInt(0x84));
        record.putInt(0x84, record.getInt(0x80));
        record.putInt(0x80, original3909E0RecordCursor);
        record.put(0xc9, (byte) Math.min(Byte.toUnsignedInt(record.get(0xc9)) + 1, 4));
    }
}
