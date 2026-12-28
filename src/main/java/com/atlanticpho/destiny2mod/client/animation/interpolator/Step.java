package com.atlanticpho.destiny2mod.client.animation.interpolator;

import com.atlanticpho.destiny2mod.client.animation.AnimationChannelContent;
import java.util.Arrays;

/** 与 TACZ com.tacz.guns.api.client.animation.interpolator.Step 逐字一致。 */
public class Step implements Interpolator {
    private AnimationChannelContent content;

    @Override
    public void compile(AnimationChannelContent content) {
        this.content = content;
    }

    @Override
    public float[] interpolate(int indexFrom, int indexTo, float alpha) {
        int offset = switch (this.content.values[indexFrom].length) {
            case 8 -> 4;
            case 6 -> 3;
            default -> 0;
        };
        float[] result;
        if (alpha < 1.0f || indexFrom == indexTo) {
            result = Arrays.copyOfRange(this.content.values[indexFrom], offset, this.content.values[indexFrom].length);
        } else {
            int length = switch (this.content.values[indexTo].length) {
                case 8 -> 4;
                case 6 -> 3;
                default -> this.content.values[indexTo].length;
            };
            result = Arrays.copyOfRange(this.content.values[indexTo], 0, length);
        }
        return result;
    }

    @Override
    public Step clone() {
        try {
            Step step = (Step) super.clone();
            step.content = this.content;
            return step;
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
