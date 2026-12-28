package com.atlanticpho.destiny2mod.util.math;

/**
 * 与 TACZ com.tacz.guns.util.math.Easing 一致。
 */
public class Easing {
    public static double easeOutCubic(double x) {
        return 1.0d - Math.pow(1.0d - x, 3.0d);
    }
}
