package com.atlanticpho.destiny2mod.client.render;

/**
 * Original Work39/type24 data transfer, still unregistered. Source consumers:
 * 18FA5A0/18FA840, 1F0080, 18EF7F0, 1EE5D0 and 18EFBA0.
 * Camera projection, original TFX, visibility and row placement remain separate
 * source consumers; this class does not admit this layer for an isolated test.
 */
final class NativeSolarWork39 {
    static final int RESOURCE = 0x80a5ad20;
    static final int PARAMETERS = 0x80a5ad1c;

    record Element(int material, int parameters, int flags) {}

    private NativeSolarWork39() {}

    /** AD20+20/+28: three original 12-byte rows, in serialized order. */
    static Element[] elements() {
        return new Element[]{new Element(0x80a5ad1d, 0x80c3a160, 1),
                new Element(0x80a5ad1e, 0x80c3a161, 1),
                new Element(0x80a5ad1f, 0x80c3a162, 1)};
    }

    /**
     * 1F04CC..1F0509 /18FA840: input is the original remaining clock converted
     * by 10D2220, not time since spawn. Preserve the original comparison order.
     */
    static float remainingRatio(float originalDuration, float originalClockSeconds) {
        float value = 0.0f;
        if (originalDuration > 0.0f) {
            float quotient = originalClockSeconds / originalDuration;
            value = 1.0f - quotient;
            // SSE maxss selects its second operand on an unordered comparison.
            value = value > 0.0f ? value : 0.0f;
            if (!(value - 1.0f < 0.0f)) value = 1.0f;
        }
        return value;
    }

    /**
     * Actual 357D6 Work2: +40,+88,+D0 are 42004C00 with float4(1).
     * Fade times +80/+C8 are both zero. Consequently 1646F80's source branches
     * and the multiplier at1F0535 return 1, including the indefinite-clock path.
     */
    static float ownedOpacity() { return 1.0f; }

    /** 18FA570 writes the complement of the supplied source visibility byte. */
    static int visibilityByte(int originalVisibilityByte) {
        return (originalVisibilityByte ^ 1) & 0xff;
    }

    record Draw(float width, float height, float[] positionXY, float[] secondXY,
                float[] colour, float rotation, float scalar4C, float scalar50,
                float remainingRatio, float opacity, float[] scene40600,
                float[] camera50To80, boolean sourceFlag) {
        Draw {
            positionXY = copy(positionXY, 2);
            secondXY = copy(secondXY, 2);
            colour = copy(colour, 4);
            scene40600 = copy(scene40600, 3);
            camera50To80 = copy(camera50To80, 16);
        }

        float scopeValue(int offset) {
            return switch (offset) {
                case 0x20, 0x24 -> positionXY[(offset - 0x20) / 4];
                case 0x28 -> 1f;
                case 0x30, 0x34, 0x38, 0x3c -> colour[(offset - 0x30) / 4];
                case 0x40 -> width;
                case 0x44 -> height;
                case 0x48 -> rotation;
                case 0x4c -> scalar4C;
                case 0x50 -> scalar50;
                case 0x54 -> remainingRatio;
                case 0x58 -> opacity;
                case 0x60, 0x64 -> secondXY[(offset - 0x60) / 4];
                case 0x70, 0x74, 0x78 -> scene40600[(offset - 0x70) / 4];
                case 0x7c -> sourceFlag ? 1f : 0f;
                default -> offset >= 0x80 && offset < 0xc0 ? camera50To80[(offset - 0x80) / 4] : 0f;
            };
        }
    }

    /** 1EF560..1EF5BD, using source pipeline414 lens_flare_gunk_mask. */
    record AuxiliaryDraw(float size, float[] positionXY, float[] colour, float[] camera50To80) {
        AuxiliaryDraw {
            positionXY = copy(positionXY, 2);
            colour = copy(colour, 4);
            camera50To80 = copy(camera50To80, 16);
        }

        float scopeValue(int offset) {
            return switch (offset) {
                case 0x20, 0x24 -> positionXY[(offset - 0x20) / 4];
                case 0x28 -> 1f;
                case 0x30, 0x34, 0x38, 0x3c -> colour[(offset - 0x30) / 4];
                case 0x40, 0x44 -> size;
                default -> offset >= 0x80 && offset < 0xc0 ? camera50To80[(offset - 0x80) / 4] : 0f;
            };
        }
    }

    /** Original1EFCF0 upload: six float4 vertices, sequential u16 indices. */
    static float[] normalVertices() {
        return new float[]{-0.5f, 0.5f, 1, 1, 0.5f, 0.5f, 0, 1,
                0.5f, -0.5f, 0, 0, 0.5f, -0.5f, 0, 0,
                -0.5f, -0.5f, 1, 0, -0.5f, 0.5f, 1, 1};
    }

    /** Original1EFED8..1F000D auxiliary float3 buffer, globals3A8A01C/3A8A020. */
    static float[] auxiliaryVertices() {
        return new float[]{-1, 1, 0, -1, -1, 0, 1, -1, 0,
                1, -1, 0, 1, 1, 0, -1, 1, 0};
    }

    /** Original1FE250 upload selected by18EFE07's actual source byte. */
    static float[] alternateVertices() {
        return new float[]{0, 0.5f, 1, 1, 0, -0.5f, 1, 0,
                -0.5f, -0.5f, 0, 0, -0.5f, -0.5f, 0, 0,
                -0.5f, 0.5f, 0, 1, 0, 0.5f, 1, 1,
                0, -0.5f, 1, 0, 0, 0.5f, 1, 1,
                0.5f, -0.5f, 0, 0, 0.5f, 0.5f, 0, 1,
                0.5f, -0.5f, 0, 0, 0, 0.5f, 1, 1};
    }

    static short[] indices(boolean originalAlternateByte) {
        short[] result = new short[originalAlternateByte ? 12 : 6];
        for (short i = 0; i < result.length; i++) result[i] = i;
        return result;
    }

    private static float[] copy(float[] input, int length) {
        if (input == null || input.length != length)
            throw new IllegalArgumentException("Original source vector shape required");
        return input.clone();
    }
}
