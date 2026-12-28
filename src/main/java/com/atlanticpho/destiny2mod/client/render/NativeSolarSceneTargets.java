package com.atlanticpho.destiny2mod.client.render;

/**
 * Unregistered source contracts from 7CF060, 7D20D0 and 7D23B0.
 * This class does not allocate graphics objects or select a quality setting.
 */
final class NativeSolarSceneTargets {
    private NativeSolarSceneTargets() {}

    record Shape(int width, int height, int depth, int mipCount) {}
    record Format(int resourceDxgi, int renderViewDxgi, int shaderViewDxgi,
                  Integer unorderedViewDxgi) {}

    static final Format POST_LEVEL_2 = new Format(9, 10, 10, null);
    static final Format DEPTH = new Format(19, 20, 21, null);
    static final Format STENCIL_ALIAS = new Format(19, 20, 22, null);
    static final Format LIGHT_UINT_VOLUME = new Format(39, 42, 42, 42);
    static final Format HALF_RES_MIN_MAX_DEPTH = new Format(33, 34, 34, 34);
    static final Format DISTORTION = new Format(27, 28, 28, null);

    /** Original dimension table entry3, used by half_res_min_max_depth and distortion. */
    static Shape halfResolution(int viewWidth, int viewHeight) {
        requireUnsignedShort(viewWidth);
        requireUnsignedShort(viewHeight);
        return new Shape(Math.max(1, viewWidth >>> 1), Math.max(1, viewHeight >>> 1), 1, 1);
    }

    /** Native dimension table entry10. Width uses360 even when source mode2 sets height266. */
    static Shape postLevel2(int viewWidth, int viewHeight, int sourceMode) {
        requireUnsignedShort(viewWidth);
        requireUnsignedShort(viewHeight);
        float aspect = (float) viewWidth / (float) viewHeight;
        int width = truncateLikeCvttss2si(aspect * 360.0f) & 0xffff;
        return new Shape(Math.max(1, width), sourceMode == 2 ? 266 : 360, 1, 1);
    }

    /** 7BDB10 original motion-enabled prepass selection, including original no-stencil variants. */
    static int motionPrepass(boolean rescale, boolean noStencil,
                             int sourceWidth,int sourceHeight, Shape downsampledTarget) {
        int first = noStencil ? 0x1d0 : 0x158;
        if (!rescale) return first;
        if (sourceWidth > downsampledTarget.width() * 3) return first + 3;
        if (sourceHeight > downsampledTarget.height() * 3) return first + 2;
        return first + 1;
    }

    // Unlike a Java float->int cast, the original SSE conversion uses the
    // integer-indefinite bit pattern for NaN and either signed overflow.
    private static int truncateLikeCvttss2si(float value) {
        if (!Float.isFinite(value) || value >= 0x1.0p31f || value < -0x1.0p31f) {
            return Integer.MIN_VALUE;
        }
        return (int) value;
    }

    private static void requireUnsignedShort(int value) {
        if (value < 0 || value > 0xffff) throw new IllegalArgumentException("Original u16 dimension required");
    }
}
