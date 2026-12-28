package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.interpolator.Interpolator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** TACZ-style channel sampling with per-runner source hip/ADS pose blending. */
public class ObjectAnimationChannel {
    public enum ChannelType {
        TRANSLATION,
        ROTATION,
        SCALE
    }

    public final ChannelType type;
    private List<AnimationListener> listeners;
    public String node;
    public AnimationChannelContent content;
    public Interpolator interpolator;
    boolean transitioning = false;
    public float amplitude = 1f;
    public float yawAmplitude = 1f;
    private ObjectAnimationChannel poseAlternative;
    private java.util.function.DoubleSupplier poseWeight;
    private float poseTimeScale = 1;
    private ObjectAnimation.PoseSampler poseSampler;
    private boolean sourceActivityThreshold;

    void bindPoseSampler(ObjectAnimation.PoseSampler sampler, boolean sourceActivityThreshold) {
        this.poseSampler = sampler; this.sourceActivityThreshold = sourceActivityThreshold;
    }

    // Per-runner binding. Prototypes and their interpolators remain immutable.
    void bindPoseBlend(ObjectAnimationChannel alternative, java.util.function.DoubleSupplier weight, float timeScale) {
        this.poseAlternative = alternative;
        this.poseWeight = weight;
        this.poseTimeScale = timeScale;
    }

    /** Freeze the two clip samples, not the externally driven ADS weight. */
    FrozenPose freezePose(float timeS) {
        return new FrozenPose(type, sample(timeS), poseAlternative == null ? null
            : poseAlternative.sample(timeS * poseTimeScale), poseWeight, poseSampler == null ? null : poseSampler.freeze(), node, timeS, sourceActivityThreshold);
    }

    static final class FrozenPose {
        final ChannelType type;
        final float[] from, to;
        final java.util.function.DoubleSupplier weight;
        final ObjectAnimation.PoseSampler sampler;
        final String node;
        final float timeSeconds;
        final boolean sourceActivityThreshold;

        FrozenPose(ChannelType type, float[] from, float[] to, java.util.function.DoubleSupplier weight) {
            this(type, from, to, weight, null, null, 0, false);
        }

        FrozenPose(ChannelType type, float[] from, float[] to, java.util.function.DoubleSupplier weight,
                   ObjectAnimation.PoseSampler sampler, String node, float timeSeconds, boolean sourceActivityThreshold) {
            this.type = type;
            this.from = normalized(type, from);
            this.to = to == null ? null : normalized(type, to);
            this.weight = weight;
            this.sampler = sampler;
            this.node = node;
            this.timeSeconds = timeSeconds;
            this.sourceActivityThreshold = sourceActivityThreshold;
        }

        private static float[] normalized(ChannelType type, float[] value) {
            if (type != ChannelType.ROTATION) return value.clone();
            if (value.length == 3) value = com.atlanticpho.destiny2mod.util.math.MathUtil.toQuaternion(value[0], value[1], value[2]);
            var q = new org.joml.Quaternionf(value[0], value[1], value[2], value[3]).normalize();
            return new float[]{q.x, q.y, q.z, q.w};
        }

        float[] read() {
            float[] value = readBase();
            return sampler == null ? value : normalized(type, checkedSample(sampler, node, type, timeSeconds, value));
        }

        boolean hasLiveInput() { return to != null || sampler != null; }

        FrozenPose withoutSampler() {
            return new FrozenPose(type, from, to, weight, null, node, timeSeconds, sourceActivityThreshold);
        }

        double readWeight() { return to == null ? 0 : weight.getAsDouble(); }

        float[] readStaticWithWeight(double input) {
            if (sampler != null) throw new IllegalStateException("Cannot cache a dynamic pose program");
            return readBase(input);
        }

        private float[] readBase() {
            return readBase(readWeight());
        }

        private float[] readBase(double input) {
            if (to == null) return from.clone();
            if (!Double.isFinite(input)) throw new IllegalArgumentException("Nonfinite frozen pose weight");
            float alpha = (float)Math.clamp(input, 0, 1);
            if (type == ChannelType.ROTATION) {
                var q = new org.joml.Quaternionf(from[0], from[1], from[2], from[3])
                    .slerp(new org.joml.Quaternionf(to[0], to[1], to[2], to[3]), alpha);
                return new float[]{q.x, q.y, q.z, q.w};
            }
            float[] result = new float[from.length];
            for (int i = 0; i < result.length; i++) result[i] = from[i] + (to[i] - from[i]) * alpha;
            return result;
        }
    }

    public ObjectAnimationChannel(ChannelType type) {
        this.type = type;
        this.content = new AnimationChannelContent();
    }

    public ObjectAnimationChannel(ChannelType type, AnimationChannelContent content) {
        this.type = type;
        this.content = content;
    }

    public void addListener(AnimationListener listener) {
        if (!listener.getType().equals(this.type)) {
            throw new RuntimeException("trying to add wrong type of listener to channel.");
        }
        getListeners().add(listener);
    }

    public void removeListener(AnimationListener listener) {
        if (listeners != null) listeners.remove(listener);
    }

    public void clearListeners() {
        if (listeners != null) listeners.clear();
    }

    public List<AnimationListener> getListeners() {
        if (listeners == null) listeners = new ArrayList<>(1);
        return listeners;
    }

    public float getEndTimeS() {
        if (this.content.keyframeTimeS.length == 0) {
            return 0.0f;
        }
        return this.content.keyframeTimeS[this.content.keyframeTimeS.length - 1];
    }

    public void update(float timeS, boolean blend) {
        if (!this.transitioning) {
            float[] result = this.getResult(timeS);
            if(blend&&yawAmplitude!=1f&&type==ChannelType.ROTATION) {
                result=result.clone();
                if(result.length==4) {
                    var q=new org.joml.Quaternionf(result[0],result[1],result[2],result[3]);
                    var e=q.getEulerAnglesXYZ(new org.joml.Vector3f());q.rotationXYZ(e.x,e.y*yawAmplitude,e.z);
                    result[0]=q.x;result[1]=q.y;result[2]=q.z;result[3]=q.w;
                } else if(result.length>=2)result[1]*=yawAmplitude;
            }
            if (amplitude != 1f && type != ChannelType.SCALE) {
                result = result.clone();
                if (type == ChannelType.ROTATION && result.length == 4) {
                    var q = new org.joml.Quaternionf().slerp(new org.joml.Quaternionf(result[0], result[1], result[2], result[3]), amplitude);
                    result[0] = q.x; result[1] = q.y; result[2] = q.z; result[3] = q.w;
                } else {
                    for (int i = 0; i < result.length; i++) result[i] *= amplitude;
                }
            }
            if (listeners != null) for (AnimationListener listener : listeners) {
                listener.update(result, blend);
            }
        }
    }

    public float[] getResult(float timeS) {
        float[] value = getBaseResult(timeS);
        return poseSampler == null ? value : checkedSample(poseSampler, node, type, timeS, value.clone());
    }

    private static float[] checkedSample(ObjectAnimation.PoseSampler sampler, String node, ChannelType type, float timeS, float[] base) {
        float[] value = sampler.sample(node, type, timeS, base);
        if (value == null || (type == ChannelType.ROTATION ? value.length != 3 && value.length != 4 : value.length != 3))
            throw new IllegalArgumentException("Invalid dynamic pose dimensions: " + node + "/" + type);
        for (float v : value) if (!Float.isFinite(v)) throw new IllegalArgumentException("Nonfinite dynamic pose: " + node);
        return value;
    }

    float[] getBaseResult(float timeS) {
        if (poseAlternative == null) return sample(timeS);
        double input = poseWeight.getAsDouble();
        if (!Double.isFinite(input)) throw new IllegalArgumentException("Nonfinite pose blend weight");
        float weight = (float)Math.clamp(input, 0, 1);
        if (weight == 0) return sample(timeS);
        float[] to = poseAlternative.sample(timeS * poseTimeScale);
        if (weight == 1) return to;
        float[] from = sample(timeS);
        if (type == ChannelType.ROTATION) {
            if (from.length == 3) from = com.atlanticpho.destiny2mod.util.math.MathUtil.toQuaternion(from[0], from[1], from[2]);
            if (to.length == 3) to = com.atlanticpho.destiny2mod.util.math.MathUtil.toQuaternion(to[0], to[1], to[2]);
            var q = new org.joml.Quaternionf(from[0], from[1], from[2], from[3])
                .slerp(new org.joml.Quaternionf(to[0], to[1], to[2], to[3]), weight);
            return new float[]{q.x, q.y, q.z, q.w};
        }
        float[] result = new float[from.length];
        for (int i = 0; i < result.length; i++) result[i] = from[i] + (to[i] - from[i]) * weight;
        return result;
    }

    private float[] sample(float timeS) {
        int indexFrom = this.computeIndex(timeS);
        int indexTo = Math.min(this.content.keyframeTimeS.length - 1, indexFrom + 1);
        float alpha = this.computeAlpha(timeS, indexFrom);
        return this.interpolator.interpolate(indexFrom, indexTo, alpha);
    }

    private int computeIndex(float timeS) {
        int index = Arrays.binarySearch(this.content.keyframeTimeS, timeS);
        if (index >= 0) {
            return index;
        }
        return Math.max(0, -index - 2);
    }

    private float computeAlpha(float timeS, int indexFrom) {
        if (timeS <= this.content.keyframeTimeS[0]) {
            return 0.0f;
        }
        if (timeS >= this.content.keyframeTimeS[this.content.keyframeTimeS.length - 1]) {
            return 1.0f;
        }
        float local = timeS - this.content.keyframeTimeS[indexFrom];
        float delta = this.content.keyframeTimeS[indexFrom + 1] - this.content.keyframeTimeS[indexFrom];
        return local / delta;
    }
}
