package com.atlanticpho.destiny2mod.client.animation.statemachine;

import java.util.function.DoubleSupplier;

/** MC RNG adapter over decoded source child weights and channel constants.
 *  Native RNG/repeat avoidance is deliberately not claimed. */
public final class NativeAnimationRandomInput {
    /** Resource-owned weights, separate from a held instance's selected value. */
    public static final class Choices {
        private final float[] values;
        private final double[] cumulative;
        private final double total;
        public Choices(float[] values,float[] weights){
            if (values.length == 0 || values.length != weights.length) throw new IllegalArgumentException("Missing source sequence choices");
            this.values = values.clone();
            cumulative = new double[weights.length];
            double sum = 0;
            for (int i = 0; i < weights.length; i++) {
                if (!Float.isFinite(values[i]) || !Float.isFinite(weights[i]) || weights[i] < 0) throw new IllegalArgumentException("Invalid source sequence choice");
                cumulative[i] = sum += weights[i];
            }
            if (sum <= 0) throw new IllegalArgumentException("Zero source sequence weight");
            total = sum;
        }
    }
    private final Choices choices;
    private float value;

    public NativeAnimationRandomInput(float[] values, float[] weights) {this(new Choices(values,weights));}
    public NativeAnimationRandomInput(Choices choices){this.choices=java.util.Objects.requireNonNull(choices);}

    /** Call on the selected source clip event, never once per rendered frame. */
    public float onEvent(DoubleSupplier minecraftRandom) {
        double random = minecraftRandom.getAsDouble();
        if (!(random >= 0 && random < 1)) throw new IllegalArgumentException("RNG value outside [0,1)");
        double target = random * choices.total;
        for (int i = 0; i < choices.cumulative.length; i++) {
            if (target < choices.cumulative[i]) return value = choices.values[i];
        }
        throw new IllegalStateException("Weighted selection lost precision");
    }

    public float value() { return value; }
}
