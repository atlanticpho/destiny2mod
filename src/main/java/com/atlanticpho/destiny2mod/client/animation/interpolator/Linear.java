package com.atlanticpho.destiny2mod.client.animation.interpolator;

import com.atlanticpho.destiny2mod.client.animation.AnimationChannelContent;

/** 与 TACZ com.tacz.guns.api.client.animation.interpolator.Linear 逐字一致。 */
public class Linear implements Interpolator {
    private AnimationChannelContent content;

    @Override
    public void compile(AnimationChannelContent content) {
        this.content = content;
    }

    @Override
    public float[] interpolate(int indexFrom, int indexTo, float alpha) {
        int offset = this.content.values[indexFrom].length == 6 ? 3 : 0;
        float[] from = this.content.values[indexFrom];
        float[] to = this.content.values[indexTo];
        float[] result = new float[from.length - offset];
        for (int i = 0; i < result.length; ++i) {
            result[i] = indexFrom == indexTo ? from[i + offset] : from[i + offset] * (1.0f - alpha) + to[i] * alpha;
        }
        return result;
    }

    @Override
    public Linear clone() {
        try {
            Linear linear = (Linear) super.clone();
            linear.content = this.content;
            return linear;
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
