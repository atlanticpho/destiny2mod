package com.atlanticpho.destiny2mod.util.math;

import java.util.Random;

/**
 * 按单调时间在随机端点间插值。
 */
public class PerlinNoise {
    private final Random random = new Random();
    private final float rangeDown;
    private final float rangeUp;
    private final long periodMs;
    private float prevNum;
    private float num;
    private long prevTime = System.nanoTime() / 1_000_000L;
    private boolean reverse;

    public PerlinNoise(float rangeDown, float rangeUp, long periodMs) {
        this.rangeDown = rangeDown;
        this.rangeUp = rangeUp;
        if (periodMs <= 0) throw new IllegalArgumentException("Noise period must be positive");
        this.periodMs = periodMs;
        this.prevNum = this.random.nextFloat() * (this.rangeUp - this.rangeDown) + this.rangeDown;
        this.num = this.random.nextFloat() * (this.rangeUp - this.rangeDown) + this.rangeDown;
    }

    private static double easeInterpolate(double x) {
        return 3.0d * Math.pow(x, 2.0d) - 2.0d * Math.pow(x, 3.0d);
    }

    public void setReverse(boolean reverse) {
        if (reverse && !this.reverse && this.prevNum * this.num > 0) this.num = -this.num;
        this.reverse = reverse;
    }

    public float getValue() {
        long dt = System.nanoTime() / 1_000_000L - this.prevTime;
        long period = dt / this.periodMs;
        long rem = dt % this.periodMs;
        this.prevTime += period * this.periodMs;
        double ease = easeInterpolate((double) rem / (double) this.periodMs);
        if (period == 1) {
            this.prevNum = this.num;
            this.num = this.random.nextFloat() * (this.rangeUp - this.rangeDown) + this.rangeDown;
            if (this.reverse && this.prevNum * this.num > 0) {
                this.num = -this.num;
            }
        } else if (period > 1) {
            this.prevNum = this.random.nextFloat() * (this.rangeUp - this.rangeDown) + this.rangeDown;
            this.num = this.random.nextFloat() * (this.rangeUp - this.rangeDown) + this.rangeDown;
            if (this.reverse && this.prevNum * this.num > 0) {
                this.num = -this.num;
            }
        }
        return (float) ((double) this.prevNum * (1.0d - ease) + (double) this.num * ease);
    }
}
