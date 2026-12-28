package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Descriptor-addressed input producers from the locked 245048 source.
 * Unregistered until the entire Solar Grenade skill is ready for admission.
 * Evidence: solar_grenade_descriptor_inputs_run1/report.json.
 */
final class NativeSolarSourceInputs {
    static final String SYSTEM_CAMERA_DISTANCE="3557489A";
    private static final float AGE_DURATION_EPSILON = Float.intBitsToFloat(0x38d1b717);
    // 4CBC0/4CBE0/4CBF0 initialize these from immutable source vectors.
    private static final float SCENE_Z_OFFSET = Float.intBitsToFloat(0x3dcccccd);
    private static final float SCENE_FACTOR = Float.intBitsToFloat(0x3ffffffe);
    private static final float SCENE_WEIGHT_W = Float.intBitsToFloat(0x3f000001);

    /** Supplies the original float32 XYZ length operation, including rsqrt refinement. */
    interface OriginalLength {
        float length(float x, float y, float z);
    }

    record Bounds(float x, float y, float z, float radius) {
        Bounds {
            finite(x); finite(y); finite(z); finite(radius);
        }
    }

    record View(float x, float y, float z, float sourceDistanceScale) {
        View {
            finite(x); finite(y); finite(z); finite(sourceDistanceScale);
        }
    }

    record Distance(float scaledSurfaceDistance, float sourceFade) {}

    /** One original 48-byte spatial record, fields actually read by 5EDF00. */
    record SceneCell(float x, float y, float z, float bias,
                     float negativeX, float positiveX, float negativeY, float positiveY,
                     float negativeZ, float positiveZ) {
        SceneCell {
            finite(x); finite(y); finite(z); finite(bias);
            finite(negativeX); finite(positiveX); finite(negativeY); finite(positiveY);
            finite(negativeZ); finite(positiveZ);
        }
    }

    interface SceneCellTable {
        int originalCellCount();
        /** Original uint16 mapping; 0xffff is the original absent-record sentinel. */
        int originalMappedCell(int sourceCellIndex);
        /** Null means the original record storage is absent. */
        SceneCell originalRecord(int mappedCellIndex);
    }

    record DistanceProgram(float farCutoff,float farRange,float nearStart,float nearRange) {
        static DistanceProgram prepare(byte[] originalProgram) {
            if (originalProgram == null || originalProgram.length < 0x144) {
                throw new IllegalArgumentException("Missing original distance inputs");
            }
            ByteBuffer data = ByteBuffer.wrap(originalProgram).order(ByteOrder.LITTLE_ENDIAN);
            float farCutoff = data.getFloat(0x134);
            float farRange = data.getFloat(0x138);
            float nearStart = data.getFloat(0x13c);
            float nearRange = data.getFloat(0x140);
            finite(farCutoff); finite(farRange); finite(nearStart); finite(nearRange);
            if (farRange <= 0.0f || nearRange <= 0.0f) {
                throw new IllegalArgumentException("Source range is outside the owned Solar source domain");
            }
            return new DistanceProgram(farCutoff,farRange,nearStart,nearRange);
        }
    }

    private NativeSolarSourceInputs() {}

    /** 1911E60. The view, bounds and distance scale must all be supplied by their owner. */
    static Distance distance(byte[] originalProgram, Bounds bounds, View view,
                             int originalEffectFlags, OriginalLength originalLength) {
        return distance(DistanceProgram.prepare(originalProgram),bounds,view,originalEffectFlags,originalLength);
    }
    static Distance distance(DistanceProgram program,Bounds bounds,View view,
                             int originalEffectFlags,OriginalLength originalLength) {
        if(bounds==null||view==null||originalLength==null)throw new IllegalArgumentException("Missing actual distance inputs");
        float farCutoff=program.farCutoff(),farRange=program.farRange(),nearStart=program.nearStart(),nearRange=program.nearRange();
        float x = view.x() - bounds.x();
        float y = view.y() - bounds.y();
        float z = view.z() - bounds.z();
        float surface = originalLength.length(x, y, z) - bounds.radius();
        finite(surface);
        if (surface < 0.0f) surface = 0.0f;
        float distance = surface * view.sourceDistanceScale();
        float near = clamp01((distance - nearStart) / nearRange);
        float far = clamp01((farCutoff - distance) / farRange);
        float fade = near < far ? near : far;
        // 38FA5F..38FA84 and18FD5D3..18FD5FD: retain both original gates.
        boolean forceVisible = (originalEffectFlags & (1 << 20)) != 0
                || ((originalEffectFlags & (1 << 13)) != 0
                    && (originalEffectFlags & (1 << 12)) == 0);
        if (forceVisible) fade = 1.0f;
        return new Distance(distance, fade);
    }

    /** Current38FB0D..38FB73, performed before source stage1. */
    static float advanceNormalizedAge(float age, float deltaSeconds, float originalEffectDuration) {
        finite(age); finite(deltaSeconds); finite(originalEffectDuration);
        float increment = AGE_DURATION_EPSILON > originalEffectDuration
                ? 1.0f : deltaSeconds / originalEffectDuration;
        float next = age + increment;
        return next - 1.0f >= 0.0f ? 1.0f : next;
    }

    /** Original18FD633 selects this literal only when the source provider is absent. */
    static float initialSceneScalar(boolean originalProviderPresent, Float originalSampleW) {
        if (!originalProviderPresent) return 1.0f;
        if (originalSampleW == null) {
            throw new IllegalArgumentException("Original scene provider exists but has no sampled value");
        }
        finite(originalSampleW);
        return originalSampleW;
    }

    /**
     * 5EDF00 with the actual initial-particle flags0 call at18FD6B5, followed by
     * 5EE650. It preserves the source's different absent-cell and invalid-result
     * branches. The scene feature flag and spatial table are owned by the scene;
     * neither is inferred from an uninitialized offline snapshot.
     */
    static float sampleInitialSceneW(boolean originalViewPresent, boolean originalFeatureEnabled,
                                     int sourceCellIndex, float x, float y, float z,
                                     SceneCellTable originalTable) {
        finite(x); finite(y); finite(z);
        // 4CBB0 writes immutable(0,0,0,1) to the source default global.
        if (!originalViewPresent) return 1.0f;
        // 4CB20 writes immutable(0,0,0,.5) to the source fallback global.
        if (sourceCellIndex == -1) return originalFeatureEnabled ? 0.5f : 1.0f;
        if (!originalFeatureEnabled || originalTable == null || sourceCellIndex < 0
                || sourceCellIndex >= originalTable.originalCellCount()) return 1.0f;
        int mapped = originalTable.originalMappedCell(sourceCellIndex);
        if (mapped < 0 || mapped > 0xffff) {
            throw new IllegalArgumentException("Original scene mapping must be uint16");
        }
        if (mapped == 0xffff) return 1.0f;
        SceneCell cell = originalTable.originalRecord(mapped);
        if (cell == null) return 1.0f;
        float dx = x - cell.x();
        float dy = y - cell.y();
        float dz = (z + SCENE_Z_OFFSET) - cell.z();
        float termX = dx * (dx < 0.0f ? cell.negativeX() : cell.positiveX());
        float termY = dy * (dy < 0.0f ? cell.negativeY() : cell.positiveY());
        float termZ = dz * (dz < 0.0f ? cell.negativeZ() : cell.positiveZ());
        float total = termX + cell.bias();
        total = termY + total;
        total = total + termZ;
        float scalar = (total * SCENE_FACTOR) * SCENE_WEIGHT_W;
        return scalar > 1.0f || scalar < 0.0f ? 0.5f : scalar;
    }

    /**
     * 75B300 scalar descriptor write. Banks must be allocated by the source
     * program; this never manufactures a Generic vector or missing register.
     */
    static void writeDescriptor(byte[] originalProgram, int descriptorIndex,
                                float[][] originalBanks, float value) {
        finite(value);
        int offset = 0x88 + Math.multiplyExact(descriptorIndex, 2);
        if (descriptorIndex < 0 || descriptorIndex >= 0x39 || originalProgram == null
                || originalProgram.length <= offset + 1 || originalBanks == null) {
            throw new IllegalArgumentException("Missing original scalar descriptor");
        }
        int bank = originalProgram[offset];
        if (bank == -1) return;
        int scalar = Byte.toUnsignedInt(originalProgram[offset + 1]);
        if (bank < 0 || bank >= originalBanks.length || originalBanks[bank] == null
                || scalar >= originalBanks[bank].length) {
            throw new IllegalArgumentException("Original descriptor bank is not allocated");
        }
        originalBanks[bank][scalar] = value;
    }

    static void writeDistance(byte[] originalProgram, float[][] originalBanks, Distance input) {
        if (input == null) throw new IllegalArgumentException("Missing source distance result");
        writeDescriptor(originalProgram, 0x20, originalBanks, input.sourceFade());
        writeDescriptor(originalProgram, 0x33, originalBanks, input.scaledSurfaceDistance());
    }

    private static float clamp01(float value) {
        if (value < 0.0f) return 0.0f;
        return value - 1.0f >= 0.0f ? 1.0f : value;
    }

    private static void finite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Nonfinite original input");
    }
}
