package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**1F0080 owned sequence-backed frame producer. Source-only, not a render event. */
final class NativeSolarWork39Frame {
    interface Sequence {
        NativeSolarWork39Lifecycle originalWork39(int workIndex);
        NativeSolarWork33.Pose originalRoute10Ec450(int route, int count);
        /**19107B0 copied count/keys/aligned float4 values; null is its actual empty-list result. */
        NativeSolarObjectChannels.Snapshot originalObjectChannels19107B0();
    }

    record Data(float[] sourceMatrix, NativeSolarObjectChannels.Snapshot originalObjectChannels, float progress48,
                float opacity4C, int serial50, int visibility54) {
        Data {
            if (sourceMatrix.length != 16 || (visibility54 & ~255) != 0)
                throw new IllegalArgumentException("Original type24 frame shape required");
            // Both producers hand off a private matrix. Offset adjustments use the copying accessor.
        }
        @Override public float[] sourceMatrix() { return sourceMatrix.clone(); }
        float[] worldPoint() {
            return new float[]{sourceMatrix[12], sourceMatrix[13], sourceMatrix[14], sourceMatrix[15]};
        }

        /**The object-channel pointer at40 is bound separately; never fabricate a native address. */
        ByteBuffer sourceScalarsWithoutPointer() {
            ByteBuffer result = ByteBuffer.allocate(0x60).order(ByteOrder.LITTLE_ENDIAN);
            for (int i = 0; i < 16; i++) result.putFloat(i * 4, sourceMatrix[i]);
            result.putFloat(0x48, progress48).putFloat(0x4C, opacity4C);
            result.putInt(0x50, serial50).put(0x54, (byte) visibility54);
            return result;
        }
    }

    private final Map<Integer, Data> sampled = new HashMap<>();
    private int serial;

    /**Registry slotD8 ->1F0920 zeroes3A89FD8 at the original frame boundary. */
    void beginOriginalFrame1F0920() { serial = 0; sampled.clear(); }

    /**1EF710's source-pool bitset admits only the first sample for the same type24 record. */
    Data sampleOriginal1F0080(int sourceType24Handle, NativeSolarWork39Lifecycle.RenderRequest request,
                            Sequence actualSequence, boolean originalFrameAllocationSucceeded) {
        Objects.requireNonNull(request); Objects.requireNonNull(actualSequence);
        return sampleOriginal1F0080(sourceType24Handle,request,actualSequence,originalFrameAllocationSucceeded,NativeSolarWork39.RESOURCE,NativeSolarWork39.ownedOpacity());
    }
    /** A different source Work must provide its independently validated opacity. */
    Data sampleOriginal1F0080(int sourceType24Handle,NativeSolarWork39Lifecycle.RenderRequest request,
                              Sequence actualSequence,boolean originalFrameAllocationSucceeded,int selectedSourceResource,float selectedSourceOpacity) {
        if(!Float.isFinite(selectedSourceOpacity))throw new IllegalArgumentException("Actual selected source opacity required");
        Objects.requireNonNull(request);Objects.requireNonNull(actualSequence);
        if (request.previousResource() != -1 || request.flags() != 0 || request.sourceResource() != selectedSourceResource)
            throw new IllegalArgumentException("Only the frozen owned Work39 source branch is assembled");
        if (sampled.containsKey(sourceType24Handle)) return sampled.get(sourceType24Handle);
        if (!originalFrameAllocationSucceeded) { sampled.put(sourceType24Handle, null); return null; }
        int originalSerial = serial++; //1F0146 precedes route and channel reads.
        //1F0080 re-queries the route; it does not copy the previous tick's cached world transform.
        NativeSolarWork33.Pose route = actualSequence.originalRoute10Ec450(request.route(), 1);
        float[] matrix = NativeSolarWork39LifecycleMath.matrix(route, request.localOffset());
        NativeSolarWork39Lifecycle work = actualSequence.originalWork39(request.workIndex());
        Data result = new Data(matrix, actualSequence.originalObjectChannels19107B0(),
                work.originalProgress50(), selectedSourceOpacity, originalSerial, work.originalVisibility58());
        sampled.put(sourceType24Handle, result);
        return result;
    }
}
