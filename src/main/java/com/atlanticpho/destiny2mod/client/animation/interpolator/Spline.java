package com.atlanticpho.destiny2mod.client.animation.interpolator;

import com.atlanticpho.destiny2mod.client.animation.AnimationChannelContent;

/** glTF cubic Hermite interpolation, with derivatives per second. */
public class Spline implements Interpolator {
    private AnimationChannelContent content;

    @Override public void compile(AnimationChannelContent content) {
        this.content = content;
    }

    @Override public float[] interpolate(int from, int to, float t) {
        var a = content.values[from];
        var b = content.values[to];
        int n = a.length / 3;
        float dt = content.keyframeTimeS[to] - content.keyframeTimeS[from];
        float t2 = t*t, t3 = t2*t;
        float[] out = new float[n];
        for (int i=0; i<n; i++) {
            out[i] = (2*t3-3*t2+1)*a[n+i] + (t3-2*t2+t)*dt*a[2*n+i]
                    + (3*t2-2*t3)*b[n+i] + (t3-t2)*dt*b[i];
        }
        if (n==4) {
            float length = (float)Math.hypot(Math.hypot(out[0],out[1]),Math.hypot(out[2],out[3]));
            for (int i=0;i<n;i++) out[i]/=length;
        }
        return out;
    }

    @Override public Spline clone() {
        var copy = new Spline();
        copy.compile(content);
        return copy;
    }
}
