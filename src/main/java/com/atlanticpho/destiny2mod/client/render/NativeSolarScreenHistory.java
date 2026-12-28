package com.atlanticpho.destiny2mod.client.render;

import java.util.Objects;

/** Original 7BC670 history protocol and 7BC040 rows; unregistered source port. */
final class NativeSolarScreenHistory {
    // These globals occupy the PE .data virtual tail, whose loader value is zero.
    // A zero matrix is never substituted for missing history at the draw call.
    private final float[] primary34689b0 = new float[16];
    private final float[] backup34689f0 = new float[16];
    private boolean primaryValid3468a30;
    private boolean backupValid3468a31;
    private float lastSceneScalar3468a34;

    /** Call at 7BD23A before deciding whether the original radial pass can run. */
    float[] beforeRead(boolean originalControl20, float scene3d1bc,
                       boolean originalPassEnabledAc) {
        if (originalControl20 && primaryValid3468a30 && lastSceneScalar3468a34 == scene3d1bc)
            return originalPassEnabledAc && backupValid3468a31 ? backup34689f0.clone() : null;
        return originalPassEnabledAc && primaryValid3468a30 ? primary34689b0.clone() : null;
    }

    /** Call at 7BD305, including when beforeRead returned null. */
    void afterRead(boolean originalControl20, float scene3d1bc, float[] actualView840) {
        if (originalControl20 && primaryValid3468a30 && scene3d1bc == lastSceneScalar3468a34) return;
        requireMatrix(actualView840);
        if (primaryValid3468a30) {
            System.arraycopy(primary34689b0, 0, backup34689f0, 0, 16);
            backupValid3468a31 = true;
        }
        System.arraycopy(actualView840, 0, primary34689b0, 0, 16);
        primaryValid3468a30 = true;
        lastSceneScalar3468a34 = scene3d1bc;
    }

    /** Scope57 rows1..4. The 978510 leaf copies view880..8B0 without inversion. */
    static float[] historyTransform(float[] actualHistory, float[] actualView880) {
        requireMatrix(actualHistory);
        requireMatrix(actualView880);
        float[] out = new float[16];
        for (int row = 0; row < 4; row++) {
            int at = row * 4;
            for (int lane = 0; lane < 4; lane++) {
                float x = actualHistory[at] * actualView880[lane];
                float y = actualHistory[at + 1] * actualView880[4 + lane];
                float z = actualHistory[at + 2] * actualView880[8 + lane];
                float w = actualHistory[at + 3] * actualView880[12 + lane];
                // Preserve the exact per-row SSE add operand order, including NaN/zero cases.
                out[at + lane] = switch (row) {
                    case 0 -> (z + w) + (x + y);
                    case 1, 2 -> (x + y) + (w + z);
                    default -> (x + y) + (z + w);
                };
            }
        }
        return out;
    }

    /** Scope57 rows5..8 derive from (FFFFFFFF >>>25)<<23, then unpack/movlhps. */
    static float[] originalRows5To8() {
        return new float[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    }

    /** Original 978540 outputs +220 and +260 in the camera object at view+660. */
    record ViewportMatrices(int width, int height, float[] view880, float[] view8c0) {}

    static ViewportMatrices viewportMatrices(int originalWidth, int originalHeight) {
        if (originalWidth < 0 || originalWidth > 0xffff || originalHeight < 0 || originalHeight > 0xffff) {
            throw new IllegalArgumentException("Original u16 viewport dimensions required");
        }
        // 97858C..97859C replaces both dimensions when either original word is zero.
        int width = originalWidth == 0 || originalHeight == 0 ? 1200 : originalWidth;
        int height = originalWidth == 0 || originalHeight == 0 ? 720 : originalHeight;
        float halfWidth = (float) width * 0.5f;
        float halfHeight = (float) height * 0.5f;
        float negativeHalfHeight = (float) height * -0.5f;
        return new ViewportMatrices(width, height,
                new float[] {halfWidth, 0, 0, 0, 0, negativeHalfHeight, 0, 0,
                        0, 0, 1, 0, halfWidth, halfHeight, 0, 1},
                new float[] {2.0f / (float) width, 0, 0, 0, 0, -2.0f / (float) height, 0, 0,
                        0, 0, 1, 0, -1, 1, 0, 1});
    }

    /** Scope57 rows10..11; elapsed is the original 10D2220(scene+3D1A8) result. */
    static float[] originalRows10To11(float[] actualSettings40, float elapsed,
                                    boolean positiveRadialStrength) {
        Objects.requireNonNull(actualSettings40);
        if (actualSettings40.length != 8) throw new IllegalArgumentException("Eight original settings required");
        float epsilon = Float.intBitsToFloat(0x38d1b717);
        float difference = elapsed - epsilon;
        // comiss/jae falls through on unordered, selecting epsilon for NaN as well.
        float divisor = difference >= 0.0f ? elapsed : epsilon;
        float scale = Float.intBitsToFloat(0x3d072b02) / divisor;
        float[] rows = actualSettings40.clone();
        rows[1] = scale * actualSettings40[1];
        rows[4] = scale * actualSettings40[4];
        if (positiveRadialStrength) rows[0] = rows[0] + rows[0];
        return rows;
    }

    private static void requireMatrix(float[] value) {
        Objects.requireNonNull(value);
        if (value.length != 16) throw new IllegalArgumentException("Sixteen original matrix lanes required");
    }
}
