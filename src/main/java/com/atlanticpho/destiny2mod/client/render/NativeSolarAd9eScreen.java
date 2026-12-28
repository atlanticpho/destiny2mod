package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Map;

/** Original AD9E screen/lifetime source conversion. Unregistered; never invoked by a preview. */
final class NativeSolarAd9eScreen {
    private NativeSolarAd9eScreen() {}

    record Getter(float[] value, boolean active) {}
    enum LifetimeAction { NONE, BEGIN_ORIGINAL_DESTRUCTION, CHECK_DESTRUCTION_SEQUENCE }

    /** Original 2EA3 fields. Authority, sequence publication and actor removal remain bridge inputs. */
    static final class Lifetime {
        long remainingA0;
        boolean activeB1 = true; // source3576D@592+B1 and original constructor B809A0
        boolean destroyingB3;
        boolean nonpositiveInitialization;

        void initialize(float original8fb45d39, float original42771eb3) {
            if (destroyingB3) return;
            float sourceDuration = 2.0f * original42771eb3 + (3.5f + original8fb45d39);
            nonpositiveInitialization = !(sourceDuration > 0.0f);
            remainingA0 = sourceDuration > 0.0f
                    ? NativeSolarGrenadePhaseClock.toSourceTicks(sourceDuration) : 0L;
            // B80E30's source definition+90 is zero. Its nonpositive branch also
            // requests B80BB0 immediately when active; caller reads initialAction().
        }

        LifetimeAction initialAction() {
            return !destroyingB3 && activeB1 && nonpositiveInitialization
                    ? LifetimeAction.BEGIN_ORIGINAL_DESTRUCTION : LifetimeAction.NONE;
        }

        LifetimeAction tick(long originalDeltaTicks) {
            if (destroyingB3) return LifetimeAction.CHECK_DESTRUCTION_SEQUENCE;
            if (!activeB1) return LifetimeAction.NONE;
            long consumed = Long.compareUnsigned(originalDeltaTicks, remainingA0) > 0
                    ? remainingA0 : originalDeltaTicks;
            remainingA0 -= consumed;
            return remainingA0 == 0L ? LifetimeAction.BEGIN_ORIGINAL_DESTRUCTION : LifetimeAction.NONE;
        }

        Getter remaining() {
            float value = NativeSolarWorkClock.ticksToSeconds(remainingA0);
            return new Getter(new float[] {value, value, value, value}, activeB1);
        }

        void beginDestruction(boolean original799720Authority) {
            if (original799720Authority) destroyingB3 = true;
        }
    }

    /** Actual kind6 group4 bound2. Getter status handling belongs to original graph update. */
    static boolean group4(float actual414428af) {
        return actual414428af >= Float.intBitsToFloat(0x3dcc985f)
                && actual414428af < Float.MAX_VALUE;
    }

    /** Both original Work23 resources: duration5, attachment2, flags20 hex. */
    static NativeSolarWorkClock.SourceDefinition sourceWork() {
        return new NativeSolarWorkClock.SourceDefinition(23, 0x20, 0, 0, 5, 5);
    }

    /** The source9205 and both9204 envelope curves are constant float4(1). */
    static float workWeight() { return 1.0f; }

    /** Consume the retained AD6F/381D7 AST and its exact original defaults. */
    static float[] parameters(JsonArray originalDefaults, JsonObject originalProgram,
                              float distance77_0, float facing77_1, Getter remaining414428af) {
        if (remaining414428af == null || remaining414428af.value().length != 4) {
            throw new IllegalArgumentException("Original graph value is required");
        }
        return NativeSolarSourceTfx.bind(originalDefaults, originalProgram, Map.of(
                "77:0:float", broadcast(distance77_0), "77:1:float", broadcast(facing77_1),
                "414428AF", remaining414428af.value()));
    }

    /** 76AA4C..76AA8F, before view restrictions and scene40400 gain. */
    static float instanceWeight(float[] originalParameterRow0, float cylinderGate77_5,
                                float originalWorkWeight, float instance18) {
        if (originalParameterRow0.length != 4) throw new IllegalArgumentException("Original float4 required");
        float value = originalParameterRow0[1] * originalParameterRow0[0];
        value *= originalParameterRow0[2];
        value *= cylinderGate77_5;
        value = min(max(value, 0), 1);
        if (originalParameterRow0[3] > 0.5f) value *= originalWorkWeight;
        return value * instance18;
    }

    /** 77B1D0 chooses the first positive row12.x after original7796D0 ordering/weighting. */
    static float colourStrength(float[] sourceRow12, float originalAggregatedWeight) {
        if (sourceRow12.length != 4) throw new IllegalArgumentException("Original float4 required");
        return sourceRow12[0] > 0 ? sourceRow12[0] * originalAggregatedWeight : 0;
    }

    /** Original 96-byte aggregate row. The pool identity is the unsigned 52D570
     * result supplied by the resource bridge, not a guessed order of tag hashes. */
    static final class ScreenRecord {
        final int originalHandle, category, priority;
        final long resolvedResourceOrder;
        final float age;
        final boolean parameterModeNonzero;
        float weight;
        NativeSolarMcScreenFrame.Effect effect;

        ScreenRecord(int originalHandle, long resolvedResourceOrder, float age,
                     boolean parameterModeNonzero, int category, int priority, float weight) {
            this.originalHandle = originalHandle;
            this.resolvedResourceOrder = resolvedResourceOrder;
            this.age = age;
            this.parameterModeNonzero = parameterModeNonzero;
            this.category = category;
            this.priority = priority;
            this.weight = weight;
        }
    }

    /** 775660/18F8130/7796D0, including coexistence with original scene records.
     * Parameter mode comes from775F20's evaluated colour rows; it is not
     * inferred from the resource's LUT-strength field alone.
     * Returns the positive compacted prefix length; all payloads retain identity. */
    static int aggregate(ScreenRecord[] rows,int active) {
        sortOriginal(rows, 0, active - 1);
        int cursor = active - 1;
        while (cursor >= 0 && !(rows[cursor].parameterModeNonzero && rows[cursor].category < 2)) {
            int end = cursor;
            float sum = 0, maximum = 0;
            while (cursor >= 0 && sameGroup(rows[cursor], rows[end])) {
                float value = rows[cursor--].weight;
                sum += value;
                if (!(maximum - value >= 0)) maximum = value;
            }
            float scale = maximum / sum;
            for (int i = end; i > cursor; --i) rows[i].weight = scale * rows[i].weight;
        }
        float remaining = 1;
        while (cursor >= 0) {
            if (rows[cursor].category == 1) {
                int end = cursor;
                float sum = 0, maximum = 0;
                while (cursor >= 0 && sameGroup(rows[cursor], rows[end])) {
                    float value = rows[cursor--].weight;
                    sum += value;
                    if (!(maximum - value >= 0)) maximum = value;
                }
                float scale = (maximum * remaining) / sum;
                for (int i = end; i > cursor; --i) rows[i].weight = scale * rows[i].weight;
                if (maximum >= Float.intBitsToFloat(0x3f7ff972)) {
                    for (; cursor >= 0; --cursor) rows[cursor].weight = 0;
                } else {
                    remaining *= 1 - maximum;
                }
            } else {
                float sum = 0;
                for (int i = cursor; i >= 0; --i) sum += rows[i].weight;
                if (sum >= 1) remaining /= sum;
                for (; cursor >= 0; --cursor) rows[cursor].weight = remaining * rows[cursor].weight;
            }
        }
        for (int i = active - 1; i > 0; --i) {
            ScreenRecord later = rows[i], earlier = rows[i - 1];
            if (sameGroup(earlier, later) && earlier.originalHandle == later.originalHandle) {
                earlier.weight = later.weight + earlier.weight;
                later.weight = 0;
            }
        }
        int count = 0;
        for (int i=0;i<active;i++) if (rows[i].weight > 0) rows[count++] = rows[i];
        return count;
    }

    private static boolean sameGroup(ScreenRecord a, ScreenRecord b) {
        return a.parameterModeNonzero == b.parameterModeNonzero
                && a.category == b.category && a.priority == b.priority;
    }

    private static boolean greater(ScreenRecord a, ScreenRecord b) {
        if (a.parameterModeNonzero != b.parameterModeNonzero) return !a.parameterModeNonzero;
        if (a.category != b.category) return a.category > b.category;
        if (a.priority != b.priority) return a.priority > b.priority;
        if (a.age > b.age) return true;
        if (b.age > a.age) return false;
        return Long.compareUnsigned(a.resolvedResourceOrder, b.resolvedResourceOrder) > 0;
    }

    /** Preserve the original unstable selection sort for <=8 and midpoint pivot
     * partition for larger ranges; a library stable sort changes equal rows. */
    private static void sortOriginal(ScreenRecord[] rows, int start, int end) {
        if (end <= start) return;
        if (end - start + 1 <= 8) {
            for (int last = end; last > start; --last) {
                int greatest = start;
                for (int i = start + 1; i <= last; ++i)
                    if (greater(rows[i], rows[greatest])) greatest = i;
                swap(rows, greatest, last);
            }
            return;
        }
        swap(rows, start, start + ((end - start + 1) >> 1));
        int left = start, right = end + 1;
        while (true) {
            do { ++left; } while (left <= end && !greater(rows[left], rows[start]));
            do { --right; } while (right > start && !greater(rows[start], rows[right]));
            if (right < left) break;
            swap(rows, left, right);
        }
        swap(rows, start, right);
        sortOriginal(rows, start, right - 1);
        sortOriginal(rows, left, end);
    }

    private static void swap(ScreenRecord[] rows, int a, int b) {
        ScreenRecord value = rows[a]; rows[a] = rows[b]; rows[b] = value;
    }

    record ColourPass(int pipeline, float[] vector12, float[] vector13, boolean sourceLuts) {}
    record BlurState(float firstX3468d9c, float firstZ3468db4, float secondX3468da8,
                     float firstCapturedRow12y, float secondCapturedRow12y,
                     float firstStep29764d8, float secondStep29764d4, float secondW29764dc) {}

    /** 7C54D0 source arithmetic. Original persistent settings are required, never snapshot defaults. */
    static ColourPass[] colourPasses(float projectedX, float projectedY, float clipZ,
                                     float colourStrength, float normalizedAge, BlurState source) {
        float signedDepth = clipZ * -1.0f;
        float direction = signedDepth > 0 ? 1.0f : -1.0f;
        float depthWeight = min(max((signedDepth + 1.0f) * 0.5f, 0), 1);
        float ninth = Float.intBitsToFloat(0x3de38e39);
        return new ColourPass[] {
                new ColourPass(0x14c, new float[] {projectedX, projectedY, direction, colourStrength * ninth},
                        new float[] {source.firstX3468d9c(), source.firstCapturedRow12y(),
                                source.firstZ3468db4(), source.firstStep29764d8()}, false),
                new ColourPass(0x14c, new float[] {projectedX, projectedY, direction, ninth},
                        new float[] {source.secondX3468da8(), source.secondCapturedRow12y(),
                                source.secondStep29764d4(), source.secondW29764dc()}, false),
                new ColourPass(0x14d, new float[] {projectedX, projectedY, direction, 1.0f - depthWeight},
                        new float[] {normalizedAge, 0, 0, 0}, true)};
    }

    static int compositePipeline(boolean original29760b0, boolean originalBloomTargetPresent) {
        return original29760b0 && originalBloomTargetPresent ? 0x169 : 0x131;
    }

    private static float[] broadcast(float x) { return new float[] {x, x, x, x}; }
    private static float min(float a, float b) { return a < b ? a : b; }
    private static float max(float a, float b) { return a > b ? a : b; }
}
