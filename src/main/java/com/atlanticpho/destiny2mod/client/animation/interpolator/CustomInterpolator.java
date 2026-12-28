package com.atlanticpho.destiny2mod.client.animation.interpolator;

import com.atlanticpho.destiny2mod.client.animation.AnimationChannelContent;
import com.atlanticpho.destiny2mod.client.animation.AnimationChannelContent.LerpMode;
import com.atlanticpho.destiny2mod.util.math.MathUtil;
import org.joml.Quaternionf;

/** Interpolates the prepared Bedrock XYZ tracks. */
public class CustomInterpolator implements Interpolator {
    private AnimationChannelContent content;

    @Override
    public void compile(AnimationChannelContent content) {
        this.content = content;
    }

    @Override
    public float[] interpolate(int indexFrom, int indexTo, float alpha) {
        if (content.lerpModes == null) return doOtherLerp(indexFrom, indexTo, alpha);
        LerpMode fromLerpMode = this.content.lerpModes[indexFrom];
        LerpMode toLerpMode = this.content.lerpModes[indexTo];
        if (fromLerpMode == LerpMode.SPHERICAL_LINEAR && toLerpMode == LerpMode.SPHERICAL_LINEAR) {
            return this.doSphericalLinear(indexFrom, indexTo, alpha);
        }
        if (fromLerpMode == LerpMode.SPHERICAL_SQUAD || toLerpMode == LerpMode.SPHERICAL_SQUAD) {
            return this.doSphericalSquad(indexFrom, indexTo, alpha);
        }
        if (fromLerpMode == LerpMode.CATMULLROM || toLerpMode == LerpMode.CATMULLROM) {
            return this.doCatmullromLerp(indexFrom, indexTo, alpha);
        }
        return this.doOtherLerp(indexFrom, indexTo, alpha);
    }

    private float[] getAsQuaternion(int index, boolean outgoing) {
        float[] v = outgoing && content.post != null ? content.post : content.xyz;
        int i = index * 3;
        return MathUtil.toQuaternion(v[i], v[i+1], v[i+2]);
    }

    private float[] getValue(int index, boolean outgoing) {
        float[] v = outgoing && content.post != null ? content.post : content.xyz;
        int i = index * 3;
        return new float[]{v[i], v[i+1], v[i+2]};
    }

    private float[] doOtherLerp(int indexFrom, int indexTo, float alpha) {
        if (indexFrom == indexTo) return getValue(indexTo, alpha > 0);
        float[] from = content.post == null ? content.xyz : content.post;
        float[] to = content.xyz;
        float[] result = new float[3];
        for (int i = 0; i < 3; i++)
            result[i] = from[indexFrom*3+i] * (1.0f - alpha) + to[indexTo*3+i] * alpha;
        return result;
    }

    private float[] doCatmullromLerp(int indexFrom, int indexTo, float alpha) {
        if (content.keyframeTimeS.length == 1) {
            return this.getValue(0, alpha > 0.0f);
        }
        float[] vx = new float[4];
        float[] vy = new float[4];
        float[] vz = new float[4];
        int prev = indexFrom == 0 ? 0 : indexFrom - 1;
        int next = indexTo == content.keyframeTimeS.length - 1 ? content.keyframeTimeS.length - 1 : indexTo + 1;
        float[] valuePrev = this.getValue(prev, true);
        float[] valueFrom = this.getValue(indexFrom, false);
        float[] valueTo = this.getValue(indexTo, false);
        float[] valueNext = this.getValue(next, false);
        vx[0] = valuePrev[0];
        vy[0] = valuePrev[1];
        vz[0] = valuePrev[2];
        vx[1] = valueFrom[0];
        vy[1] = valueFrom[1];
        vz[1] = valueFrom[2];
        vx[2] = valueTo[0];
        vy[2] = valueTo[1];
        vz[2] = valueTo[2];
        vx[3] = valueNext[0];
        vy[3] = valueNext[1];
        vz[3] = valueNext[2];
        return new float[]{MathUtil.splineCurve(vx, 0.5f, alpha), MathUtil.splineCurve(vy, 0.5f, alpha), MathUtil.splineCurve(vz, 0.5f, alpha)};
    }

    private float[] doSphericalLinear(int indexFrom, int indexTo, float alpha) {
        if (content.keyframeTimeS.length == 1) {
            return this.getAsQuaternion(0, alpha > 0.0f);
        }
        float[] q0 = this.getAsQuaternion(indexFrom, true);
        float[] q1 = this.getAsQuaternion(indexTo, false);
        return MathUtil.slerp(q0, q1, alpha);
    }

    private float[] doSphericalSquad(int indexFrom, int indexTo, float alpha) {
        if (content.keyframeTimeS.length == 1) {
            return this.getAsQuaternion(0, alpha > 0.0f);
        }
        int prev = indexFrom == 0 ? 0 : indexFrom - 1;
        int next = indexTo == content.keyframeTimeS.length - 1 ? content.keyframeTimeS.length - 1 : indexTo + 1;
        float[] q0 = this.getAsQuaternion(prev, true);
        float[] q1 = this.getAsQuaternion(indexFrom, false);
        float[] q2 = this.getAsQuaternion(indexTo, false);
        float[] q3 = this.getAsQuaternion(next, false);
        return squad(q0, q1, q2, q3, alpha);
    }

    public static float[] squad(float[] q0, float[] q1, float[] q2, float[] q3, float t) {
        float[] s1 = intermediate(MathUtil.toQuaternion(q0), MathUtil.toQuaternion(q1), MathUtil.toQuaternion(q2));
        float[] s2 = intermediate(MathUtil.toQuaternion(q1), MathUtil.toQuaternion(q2), MathUtil.toQuaternion(q3));
        float[] slerp1 = MathUtil.slerp(q1, q2, t);
        float[] slerp2 = MathUtil.slerp(s1, s2, t);
        return MathUtil.slerp(slerp1, slerp2, 2.0f * t * (1.0f - t));
    }

    private static float[] intermediate(Quaternionf q0, Quaternionf q1, Quaternionf q2) {
        if (q1.dot(q0) < 0.0f) {
            q0 = reverse(q0);
        }
        if (q1.dot(q2) < 0.0f) {
            q2 = reverse(q2);
        }
        Quaternionf q0Conj = q0.conjugate(new Quaternionf());
        Quaternionf q1Conj = q1.conjugate(new Quaternionf());
        Quaternionf m0 = q0Conj.mul(q1);
        Quaternionf m1 = q1Conj.mul(q2);
        Quaternionf m0Log = log(m0);
        Quaternionf m1Log = log(m1);
        Quaternionf mLogSum = m0Log.add(m1Log.mul(-1.0f));
        Quaternionf exp = exp(mLogSum.mul(0.25f));
        Quaternionf result = q1.mul(exp);
        return new float[]{result.x, result.y, result.z, result.w};
    }

    private static Quaternionf log(Quaternionf q) {
        double sin = Math.sqrt(q.x * q.x + q.y * q.y + q.z * q.z);
        double theta = Math.atan2(sin, q.w);
        Quaternionf result = new Quaternionf(q);
        if (sin > 5.0E-4f) {
            result.mul((float) (theta / sin));
        }
        result.w = 0.0f;
        return result;
    }

    private static Quaternionf exp(Quaternionf q) {
        double theta = Math.sqrt(q.x * q.x + q.y * q.y + q.z * q.z);
        double cos = Math.cos(theta);
        Quaternionf result = new Quaternionf(q);
        if (cos < 0.9995) {
            result.mul((float) (Math.sin(theta) / theta));
        }
        result.w = (float) cos;
        return result;
    }

    private static Quaternionf reverse(Quaternionf q) {
        Quaternionf result = new Quaternionf(q);
        result.mul(-1.0f);
        return result;
    }

    @Override
    public CustomInterpolator clone() {
        try {
            CustomInterpolator interpolator = (CustomInterpolator) super.clone();
            interpolator.content = this.content;
            return interpolator;
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
