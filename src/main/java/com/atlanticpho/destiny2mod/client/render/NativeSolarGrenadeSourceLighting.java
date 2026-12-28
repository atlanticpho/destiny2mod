package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;

/**
 * Unregistered source portions shared by the thirteen owned Solar Grenade lights.
 * Evidence: light_inputs_port_run2, light_UAV_allocation_run1 and
 * light_work_live_writer_run1. No event, renderer, GL, or automatic registration.
 */
final class NativeSolarGrenadeSourceLighting {
    static final boolean COMPLETE_SKILL_SOURCE_CLOSED = false;
    static final boolean WHOLE_SKILL_TEST_ALLOWED = false;
    static final boolean RUNTIME_ADMITTED = false;

    record OriginalParameterRows(float[] shading, float[] visibility) {
        OriginalParameterRows {
            shading = shading.clone();
            visibility = visibility.clone();
        }
        @Override public float[] shading() { return shading.clone(); }
        @Override public float[] visibility() { return visibility.clone(); }
    }

    /** Original packed uint16 width/height/depth/array fields returned by 2D4C30. */
    record OriginalGridShape(int width, int height, int depth, int arrayCount,
                             Integer sourceGridXWrite, Integer sourceGridYWrite) {}

    record OriginalDispatch(int groupsX, int groupsY, int groupsZ) {}
    private NativeSolarGrenadeSourceLighting() {}

    /**
     * E8 and EC own different outputs. Keep their authored defaults and both ASTs.
     * The common source binder refuses missing providers or untranslated opcodes.
     */
    static OriginalParameterRows bindOriginalParameters(JsonObject shadingBuffer,
                                                         JsonObject visibilityBuffer,
                                                         Map<String, float[]> providers) {
        return bindOriginalParameters(shadingBuffer, visibilityBuffer, providers, null);
    }

    static OriginalParameterRows bindOriginalParameters(JsonObject shadingBuffer,
                                                         JsonObject visibilityBuffer,
                                                         Map<String, float[]> providers,
                                                         NativeSolarSourceTfx.OriginalMath originalMath) {
        if (shadingBuffer == null || visibilityBuffer == null || providers == null) {
            throw new IllegalArgumentException("Missing owned light parameter source");
        }
        float[] shading = NativeSolarSourceTfx.bind(shadingBuffer.getAsJsonObject("arrays")
                        .getAsJsonObject("defaults").getAsJsonArray("values"),
                shadingBuffer.getAsJsonObject("AST"), providers, originalMath);
        float[] visibility = NativeSolarSourceTfx.bind(visibilityBuffer.getAsJsonObject("arrays")
                        .getAsJsonObject("defaults").getAsJsonArray("values"),
                visibilityBuffer.getAsJsonObject("AST"), providers, originalMath);
        return new OriginalParameterRows(shading, visibility);
    }

    /**
     * 142FC10, used by Work33 tick1910164 and published through state+60.
     * The caller supplies the actual original state+4 and clock result10D2220;
     * this function does not substitute Minecraft field age or duration.
     */
    static float originalRemainingRatio(float originalDuration, float originalClockResult) {
        // COMISS/JBE takes both nonpositive and unordered duration to original zero.
        if (!(originalDuration > 0.0f)) return 0.0f;
        float ratio = originalClockResult / originalDuration;
        float remaining = 1.0f - ratio;
        // MAXSS with the source zero operand chooses positive zero on equality/NaN.
        remaining = remaining > 0.0f ? remaining : 0.0f;
        float differenceFromOne = remaining - 1.0f;
        return differenceFromOne < 0.0f ? remaining : 1.0f;
    }

    /** Entire two-return leaf2D4C30. The actual original mode is mandatory. */
    static OriginalGridShape originalGridShape(int originalMode) {
        long packed = switch (originalMode) {
            case 1, 4 -> 0x0001004100200020L;
            case 3 -> 0x00010041002000c0L;
            default -> 0x0001004000200020L;
        };
        // Mode1/4 also publish32 to the original grid-X/Y globals. Null retains
        // the original no-write branch; it must not reset an existing value.
        Integer gridWrite = originalMode == 1 || originalMode == 4 ? 32 : null;
        return new OriginalGridShape((int) (packed & 0xffffL),
                (int) ((packed >>> 16) & 0xffffL),
                (int) ((packed >>> 32) & 0xffffL),
                (int) ((packed >>> 48) & 0xffffL), gridWrite, gridWrite);
    }

    /**
     * First original19009FC branch only. The alternate110C290 tiled/bounds
     * dispatch needs its own complete source translation before admission.
     */
    static OriginalDispatch originalInitialDispatch(ByteBuffer originalLightProbe96) {
        if (originalLightProbe96 == null || originalLightProbe96.remaining() < 0x70) {
            throw new IllegalArgumentException("Missing original LightProbe96 bytes");
        }
        ByteBuffer source = originalLightProbe96.slice().order(ByteOrder.LITTLE_ENDIAN);
        int x = sourceDimension(source.getFloat(0x20));
        int y = sourceDimension(source.getFloat(0x24));
        int z = sourceDimension(source.getFloat(0x38));
        return new OriginalDispatch(x >>> 3, y >>> 3, z);
    }

    private static int sourceDimension(float value) {
        // Valid source grid dimensions are small positive values. Refuse the
        // Java narrowing behavior outside CVTTSS2SI's admitted source domain.
        if (!Float.isFinite(value) || value < 0.0f || value >= 2147483648.0f) {
            throw new IllegalArgumentException("Original grid dimension is outside source domain");
        }
        return (int) value;
    }
}
