package com.atlanticpho.destiny2mod.client.render;

/** Original 7BD930 pass flags and 7BB160 inputs; not registered or executed. */
final class NativeSolarScreenPasses {
    private NativeSolarScreenPasses() {}

    record Flags(boolean radialA8, boolean depthOfFieldA9, boolean depthOfFieldAa,
                 boolean anyDepthOfFieldAb, boolean motionAc, boolean depthOfFieldAd,
                 boolean rescaleAe, boolean cameraAf) {}

    /** Source options remain explicit camera/scene inputs, including the zero cases. */
    static Flags choose(float actualRadialStrength, int scene3e67c, int scene3e680,
                        int camera4d5, int camera4b0, int camera34c,
                        int fullWidth, int fullHeight, int level2Width, int level2Height) {
        requireByte(camera4d5);
        requireByte(camera4b0);
        requireByte(camera34c);
        requireU16(fullWidth);
        requireU16(fullHeight);
        requireU16(level2Width);
        requireU16(level2Height);
        boolean radial = actualRadialStrength > 0.0f;
        boolean motion = radial || (scene3e67c != 0 && camera4d5 == 1);
        boolean mode2To4 = ((camera4b0 - 2) & 0xff) <= 2;
        boolean a9 = scene3e680 != 0 && camera4b0 == 1;
        boolean ad = scene3e680 != 0 && (((camera4b0 - 1) & 0xff) & 0xfb) == 0;
        boolean aa;
        if (Integer.compareUnsigned(scene3e680 - 2, 1) <= 0 || mode2To4) {
            aa = a9 || mode2To4 || ((camera4b0 - 5) & 0xff) <= 1;
            a9 = false;
        } else {
            aa = mode2To4;
        }
        boolean rescale = fullWidth != level2Width * 2 || fullHeight != level2Height * 2;
        return new Flags(radial, a9, aa, a9 || aa, motion, ad, rescale, camera34c != 0);
    }

    /** Scope55 vector3, from original 4D0C0 copying immutable21DDF20. */
    static float[] originalVector3() { return new float[] {0, 0, 0, 1}; }

    /** Scope55 vector2; the absent branch is selected by original render ID0. */
    static float[] distortionScale(boolean actualOriginalTargetPresent, int fullWidth, int fullHeight) {
        requireU16(fullWidth);
        requireU16(fullHeight);
        if (!actualOriginalTargetPresent) return new float[] {0, 0, 0, 0};
        float horizontal = 0.1328125f;
        float vertical = ((float) fullWidth * horizontal) / (float) fullHeight;
        return new float[] {horizontal, vertical, 0, 0};
    }

    /** 7BC040 chooses the source radial pipeline only on a positive radial record. */
    static int radialPipeline(boolean originalFeature3468630, float actualRadialStrength) {
        if (!(actualRadialStrength > 0.0f)) {
            throw new IllegalArgumentException("The original radial branch requires positive strength");
        }
        return originalFeature3468630 ? 0x167 : 0x165;
    }

    private static void requireByte(int value) {
        if (value < 0 || value > 0xff) throw new IllegalArgumentException("Original byte required");
    }

    private static void requireU16(int value) {
        if (value < 0 || value > 0xffff) throw new IllegalArgumentException("Original u16 dimension required");
    }
}
