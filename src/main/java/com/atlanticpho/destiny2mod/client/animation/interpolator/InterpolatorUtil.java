package com.atlanticpho.destiny2mod.client.animation.interpolator;

/** 与 TACZ com.tacz.guns.api.client.animation.interpolator.InterpolatorUtil 逐字一致。 */
public class InterpolatorUtil {
    public enum InterpolatorType {
        LINEAR,
        SLERP,
        SPLINE,
        STEP
    }

    public static Interpolator fromInterpolation(InterpolatorType interpolation) {
        switch (interpolation) {
            case SPLINE: {
                return new Spline();
            }
            case STEP: {
                return new Step();
            }
            case SLERP: {
                return new SLerp();
            }
        }
        return new Linear();
    }
}
