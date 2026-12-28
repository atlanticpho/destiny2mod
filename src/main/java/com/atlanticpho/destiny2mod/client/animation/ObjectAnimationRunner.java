package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.util.math.MathUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** TACZ animation runner with a per-action clock shared by poses and sound markers. */
public class ObjectAnimationRunner {
    @Nonnull
    private final ObjectAnimation animation;
    protected long transitionTimeNs;
    protected ArrayList<PoseSnapshot> valueFrom;
    protected ArrayList<PoseSnapshot> valueRecover;
    protected ArrayList<ObjectAnimationChannel> transitionFromChannels;
    protected ArrayList<ObjectAnimationChannel> transitionToChannels;
    protected ArrayList<ObjectAnimationChannel> recoverChannels;
    private boolean running = false;
    private boolean pausing = false;
    private long lastUpdateNs;
    private long progressNs;
    private double playbackRate = 1.0;
    private boolean isTransitioning = false;
    @Nullable
    private ObjectAnimationRunner transitionTo;
    private long transitionProgressNs;
    private java.util.function.DoubleSupplier transitionClock;

    /** Fixed shot phases with live pose inputs. Re-entries are evaluated iteratively. */
    protected static final class PoseSnapshot {
        private static final double ERROR_LIMIT = 1.0E-6;
        private record Step(ObjectAnimationChannel.FrozenPose pose, float fraction) {}
        private final ArrayList<Step> steps;
        private double errorBound;
        private double[] cachedStaticInputs;
        private float[] cachedStaticValue;

        PoseSnapshot(ObjectAnimationChannel.FrozenPose pose) {
            steps = new ArrayList<>(); steps.add(new Step(pose, 1));
        }

        private PoseSnapshot(PoseSnapshot previous) {
            steps = new ArrayList<>(previous.steps); errorBound = previous.errorBound;
        }

        float[] read() {
            boolean rotation = steps.getFirst().pose.type == ObjectAnimationChannel.ChannelType.ROTATION;
            int prefix = 0;
            while (prefix < steps.size() && steps.get(prefix).pose.sampler == null
                    && steps.get(prefix).pose.sourceActivityThreshold) prefix++;
            // A retired native callback leaves an exact authored/live-ADS
            // prefix. Cache its result only while every input is bitwise
            // unchanged; changing ADS recomputes the original ordered chain.
            // This neither drops history nor asserts a quaternion error bound.
            float[] value = prefix > 0 ? staticPrefix(prefix, rotation) : steps.getFirst().pose.read();
            for (int i = Math.max(1,prefix); i < steps.size(); i++) {
                var step = steps.get(i); float[] next = step.pose.read();
                if (rotation) slerp(value, next, step.fraction, value);
                else lerp(value, next, step.fraction, value);
            }
            return value;
        }

        private float[] staticPrefix(int length, boolean rotation) {
            boolean unchanged=cachedStaticInputs!=null && cachedStaticInputs.length==length;
            if (!unchanged) cachedStaticInputs=new double[length];
            for (int i=0;i<length;i++) {
                double input=steps.get(i).pose.readWeight();
                if (!Double.isFinite(input)) throw new IllegalArgumentException("Nonfinite cached source ADS input");
                unchanged &= Double.doubleToLongBits(input)==Double.doubleToLongBits(cachedStaticInputs[i]);
                cachedStaticInputs[i]=input;
            }
            if (unchanged && cachedStaticValue!=null) return cachedStaticValue.clone();
            float[] value=steps.getFirst().pose.readStaticWithWeight(cachedStaticInputs[0]);
            for (int i=1;i<length;i++) {
                var step=steps.get(i);var next=step.pose.readStaticWithWeight(cachedStaticInputs[i]);
                if (rotation) slerp(value, next, step.fraction, value);
                else lerp(value, next, step.fraction, value);
            }
            cachedStaticValue=value.clone();return value;
        }

        PoseSnapshot then(ObjectAnimationChannel.FrozenPose next, float fraction) {
            if (fraction <= 0) return this;
            if (fraction >= 1) return new PoseSnapshot(next);
            var result = new PoseSnapshot(this); result.steps.add(new Step(next, fraction));
            result.cullNativeActivitySamplers();
            // Ordinary clips have no live input: retain the previous exact,
            // constant-pose behavior without building any history.
            if (result.steps.stream().noneMatch(s -> s.pose.hasLiveInput())) {
                return new PoseSnapshot(new ObjectAnimationChannel.FrozenPose(next.type, result.read(), null, null));
            }
            result.trimNegligiblePrefix();
            return result;
        }

        private void cullNativeActivitySamplers() {
            double remaining = 1;
            for (int i=steps.size()-1;i>=0;i--) {
                var step=steps.get(i);
                double contribution=remaining*step.fraction;
                if (step.pose.sampler!=null && step.pose.sourceActivityThreshold && contribution<=.0001f)
                    steps.set(i,new Step(step.pose.withoutSampler(),step.fraction));
                remaining*=1-step.fraction;
            }
        }

        private void trimNegligiblePrefix() {
            // The previous endpoint bound covers authored hip/ADS samples.
            // An arbitrary live control program may leave that bound later;
            // retain its phase/input history rather than freezing or dropping
            // dynamic values under an unproved error estimate.
            if (steps.stream().anyMatch(s -> s.pose.sampler != null)) return;
            boolean rotation = steps.getFirst().pose.type == ObjectAnimationChannel.ChannelType.ROTATION;
            double extent = 0;
            float[] anchor = steps.getLast().pose.from;
            for (var step : steps) {
                var pose = step.pose;
                for (int end=0; end<2; end++) {
                    var value = end == 0 ? pose.from : pose.to;
                    if (value == null) continue;
                    if (rotation) {
                        double dot = 0, aa = 0, bb = 0;
                        for (int j = 0; j < 4; j++) { dot += (double)anchor[j] * value[j]; aa += (double)anchor[j] * anchor[j]; bb += (double)value[j] * value[j]; }
                        extent = Math.max(extent, Math.acos(Math.clamp(Math.abs(dot) / Math.sqrt(aa * bb), 0, 1)));
                    } else for (int j = 0; j < value.length; j++) extent = Math.max(extent, Math.abs((double)value[j] - anchor[j]));
                }
            }
            // A quaternion cap smaller than pi/4 is geodesically convex and
            // keeps every pair away from the shortest-arc branch boundary.
            // Outside it retain the ordered iterative chain, never flatten
            // noncommuting rotations or guess an error bound.
            double angle = 2 * extent + errorBound;
            if (rotation && angle >= Math.PI / 2 - 1.0E-6) return;
            double last = steps.getLast().fraction;
            errorBound *= contraction(last, rotation, angle);
            double diameter = rotation ? 4 * extent : 2 * extent;
            double retained = 1;
            for (int i = steps.size() - 1; i > 0; i--) {
                retained *= contraction(steps.get(i).fraction, rotation, angle);
                double droppedError = diameter * retained;
                if (errorBound + droppedError <= ERROR_LIMIT) {
                    steps.subList(0, i).clear();
                    steps.set(0, new Step(steps.getFirst().pose, 1));
                    errorBound += droppedError;
                    return;
                }
            }
        }

        private static double contraction(double fraction, boolean rotation, double angle) {
            // Lipschitz factor for interpolation towards a fixed endpoint on
            // the unit sphere: sin((1-a)*theta)/sin(theta). Vector lerp uses 1-a.
            return !rotation || angle < 1.0E-8 ? 1 - fraction : Math.sin((1 - fraction) * angle) / Math.sin(angle);
        }
    }

    /** Diagnostic bound for repeated-fire transition regression tests. */
    public int getTransitionPoseSampleCount() {
        int maximum = 0;
        if (valueFrom != null) for (var value : valueFrom) maximum = Math.max(maximum, value.steps.size());
        if (valueRecover != null) for (var value : valueRecover) maximum = Math.max(maximum, value.steps.size());
        return maximum;
    }

    /** Drive a crossfade with the same normalized input as camera and FOV. */
    public void setTransitionClock(java.util.function.DoubleSupplier clock) { this.transitionClock = clock; }

    private float transitionFraction() {
        return transitionClock == null ? (transitionTimeNs <= 0 ? 1 : easeOutCubic(Math.clamp((double) transitionProgressNs / transitionTimeNs,0,1)))
            : (float)Math.clamp(transitionClock.getAsDouble(), 0, 1);
    }

    public ObjectAnimationRunner(@Nonnull ObjectAnimation animation) {
        this.animation = Objects.requireNonNull(animation);
    }

    @Nonnull
    public ObjectAnimation getAnimation() {
        return this.animation;
    }

    @Nullable
    public ObjectAnimationRunner getTransitionTo() {
        return this.transitionTo;
    }

    public boolean isTransitioning() {
        return this.isTransitioning;
    }

    public void run() {
        if (!this.running) {
            this.running = true;
            this.lastUpdateNs = System.nanoTime();
        }
        this.pausing = false;
    }

    public void pause() {
        this.running = false;
        this.pausing = true;
    }

    public void hold() {
        this.progressNs = (long) ((double) this.animation.getMaxEndTimeS() * 1.0E9) + 1L;
        this.running = false;
    }

    public void stop() {
        this.progressNs = (long) ((double) this.animation.getMaxEndTimeS() * 1.0E9) + 2L;
        this.running = false;
    }

    public void reset() {
        this.progressNs = 0L;
    }

    public long getProgressNs() {
        return this.progressNs;
    }

    public void setProgressNs(long progressNs) {
        this.progressNs = progressNs;
    }

    /** Initial authoritative phase seek, preserving all crossed original
     * sound markers. Subsequent updates continue after this cursor. */
    public void seekWithSoundCatchup(long progressNs) {
        long target=Math.max(0,progressNs);
        var sound=animation.getSoundChannel();
        var player=Minecraft.getInstance().player;
        if(target>this.progressNs && sound!=null && player!=null)
            sound.playSound(this.progressNs/1e9,target/1e9,player,16,1,(float)playbackRate);
        this.progressNs=target;this.lastUpdateNs=System.nanoTime();
    }

    /** Scale the clip clock, including sound markers; crossfade time stays real time. */
    public void setPlaybackRate(double rate) {
        if (!Double.isFinite(rate) || rate <= 0) throw new IllegalArgumentException("Invalid animation playback rate");
        this.playbackRate = rate;
    }

    public double getPlaybackRate() { return playbackRate; }

    public void transition(ObjectAnimationRunner transitionTo, long transitionTimeNS) {
        if (!this.isTransitioning) {
            this.valueFrom = new ArrayList<>();
            this.valueRecover = new ArrayList<>();
            this.transitionFromChannels = new ArrayList<>();
            this.transitionToChannels = new ArrayList<>();
            this.recoverChannels = new ArrayList<>();
            this.transitionTo = transitionTo;
            this.running = false;
            for (Map.Entry<String, List<ObjectAnimationChannel>> entry : this.animation.getChannels().entrySet()) {
                List<ObjectAnimationChannel> toChannels = transitionTo.animation.getChannels().get(entry.getKey());
                if (toChannels != null) {
                    for (ObjectAnimationChannel channel : entry.getValue()) {
                        var toChannel = findChannel(toChannels, channel.type);
                        PoseSnapshot value = new PoseSnapshot(channel.freezePose((float) this.progressNs / 1.0E9f));
                        if (toChannel != null) {
                            this.valueFrom.add(value);
                            this.transitionFromChannels.add(channel);
                            this.transitionToChannels.add(toChannel);
                            toChannel.transitioning = true;
                            continue;
                        }
                        this.valueRecover.add(value);
                        this.recoverChannels.add(channel);
                    }
                    continue;
                }
                for (ObjectAnimationChannel channel : entry.getValue()) {
                    PoseSnapshot value = new PoseSnapshot(channel.freezePose((float) this.progressNs / 1.0E9f));
                    this.valueRecover.add(value);
                    this.recoverChannels.add(channel);
                }
            }
        } else if (this.isTransitioning) {
            ArrayList<PoseSnapshot> newValueFrom = new ArrayList<>();
            ArrayList<PoseSnapshot> newValueRecover = new ArrayList<>();
            ArrayList<ObjectAnimationChannel> newTransitionFromChannels = new ArrayList<>();
            ArrayList<ObjectAnimationChannel> newTransitionToChannels = new ArrayList<>();
            ArrayList<ObjectAnimationChannel> newRecoverChannels = new ArrayList<>();
            float progress = this.transitionFraction();
            int paired = this.transitionFromChannels.size();
            for (int i = 0; i < paired + this.recoverChannels.size(); ++i) {
                ObjectAnimationChannel fromChannel;
                PoseSnapshot result;
                if (i < paired) {
                    fromChannel = this.transitionFromChannels.get(i);
                    var toChannel = this.transitionToChannels.get(i);
                    result = this.valueFrom.get(i).then(toChannel.freezePose((float) this.transitionTo.progressNs / 1.0E9f),progress);
                    toChannel.transitioning = false;
                } else {
                    int recover = i - paired;
                    fromChannel = this.recoverChannels.get(recover);
                    float[] neutral = switch (fromChannel.type) {
                        case ROTATION -> IDENTITY_ROTATION;
                        case SCALE -> UNIT_SCALE;
                        case TRANSLATION -> ZERO_TRANSLATION;
                    };
                    result = this.valueRecover.get(recover).then(new ObjectAnimationChannel.FrozenPose(fromChannel.type,neutral,null,null),progress);
                }
                List<ObjectAnimationChannel> newToChannels = transitionTo.animation.getChannels().get(fromChannel.node);
                if (newToChannels != null) {
                    var newToChannel = findChannel(newToChannels, fromChannel.type);
                    if (newToChannel != null) {
                        newValueFrom.add(result);
                        newTransitionFromChannels.add(fromChannel);
                        newTransitionToChannels.add(newToChannel);
                        newToChannel.transitioning = true;
                    } else {
                        newValueRecover.add(result);
                        newRecoverChannels.add(fromChannel);
                    }
                } else {
                    newValueRecover.add(result);
                    newRecoverChannels.add(fromChannel);
                }

            }
            this.valueFrom = newValueFrom;
            this.valueRecover = newValueRecover;
            this.transitionToChannels = newTransitionToChannels;
            this.transitionFromChannels = newTransitionFromChannels;
            this.recoverChannels = newRecoverChannels;
            this.transitionTo = transitionTo;
        }
        this.transitionTimeNs = transitionTimeNS;
        this.transitionProgressNs = 0L;
        this.transitionClock = null;
        this.isTransitioning = true;
    }

    public long getTransitionTimeNs() {
        return this.transitionTimeNs;
    }

    public long getTransitionProgressNs() {
        return this.transitionProgressNs;
    }

    public void setTransitionProgressNs(long progressNs) {
        this.transitionProgressNs = progressNs;
    }

    public void stopTransition() {
        this.isTransitioning = false;
        for (ObjectAnimationChannel channel : this.transitionToChannels) {
            channel.transitioning = false;
        }
        this.transitionTimeNs = 0L;
        this.transitionProgressNs = 0L;
        this.transitionClock = null;
        this.transitionFromChannels = null;
        this.transitionToChannels = null;
        this.recoverChannels = null;
        this.valueFrom = null;
        this.valueRecover = null;
    }

    private long updateProgress(long alphaProgress) {
        long loops = 0;
        if (this.running) {
            this.progressNs += Math.round(alphaProgress * playbackRate);
        }
        switch (this.animation.playType) {
            case PLAY_ONCE_HOLD -> {
                if ((double) this.progressNs / 1.0E9 > (double) this.animation.getMaxEndTimeS()) {
                    this.hold();
                }
            }
            case PLAY_ONCE_STOP -> {
                if ((double) this.progressNs / 1.0E9 > (double) this.animation.getMaxEndTimeS()) {
                    this.stop();
                }
            }
            case LOOP -> {
                if ((double) this.progressNs / 1.0E9 > (double) this.animation.getMaxEndTimeS()) {
                    if (this.animation.getMaxEndTimeS() == 0.0f) {
                        this.progressNs = 0L;
                    } else {
                        long period = Math.max(1L, (long) ((double) this.animation.getMaxEndTimeS() * 1.0E9));
                        loops = this.progressNs / period;
                        this.progressNs %= period;
                    }
                }
            }
        }
        return loops;
    }

    private void playCrossedSounds(ObjectAnimationSoundChannel soundChannel, long fromTimeNs, long loops) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        double from = fromTimeNs / 1.0E9;
        if (loops > 0) {
            soundChannel.playSound(from, Double.POSITIVE_INFINITY, player, 16, 1, (float)playbackRate);
            for (long loop=1;loop<loops;loop++)
                soundChannel.playSound(0, Double.POSITIVE_INFINITY, player, 16, 1, (float)playbackRate);
            from = 0;
        }
        soundChannel.playSound(from, progressNs / 1.0E9, player, 16, 1, (float)playbackRate);
    }

    public void update(boolean blend) {
        long fromTimeNs = this.progressNs;
        long currentNs = System.nanoTime();
        long alphaProgress = currentNs - this.lastUpdateNs;
        long loops=this.updateProgress(alphaProgress);
        this.lastUpdateNs = currentNs;
        if (this.isTransitioning) {
            if (this.transitionClock == null) this.transitionProgressNs += alphaProgress;
            float transitionProgress = this.transitionFraction();
            if (transitionProgress >= 1) {
                this.stopTransition();
            } else {
                this.updateTransition(transitionProgress, blend);
            }
        } else {
            this.animation.update(blend, this.progressNs);
            ObjectAnimationSoundChannel soundChannel = this.animation.getSoundChannel();
            if (soundChannel != null && Minecraft.getInstance().player != null) {
                playCrossedSounds(soundChannel,fromTimeNs,loops);
            }
        }
    }

    public void updateSoundOnly() {
        long fromTimeNs = this.progressNs;
        long currentNs = System.nanoTime();
        long loops=this.updateProgress(currentNs - this.lastUpdateNs);
        this.lastUpdateNs = currentNs;
        ObjectAnimationSoundChannel soundChannel = this.animation.getSoundChannel();
        if (soundChannel != null && Minecraft.getInstance().player != null) {
            playCrossedSounds(soundChannel,fromTimeNs,loops);
        }
    }

    public boolean isRunning() {
        return this.running;
    }

    public boolean isPausing() {
        return this.pausing;
    }

    public boolean isHolding() {
        return this.progressNs == (long) ((double) this.getAnimation().getMaxEndTimeS() * 1.0E9) + 1L;
    }

    public boolean isStopped() {
        return this.progressNs == (long) ((double) this.getAnimation().getMaxEndTimeS() * 1.0E9) + 2L;
    }

    private static ObjectAnimationChannel findChannel(List<ObjectAnimationChannel> channels, ObjectAnimationChannel.ChannelType type) {
        for (var channel : channels) if (channel.type == type) return channel;
        return null;
    }

    private static final float[] ZERO_TRANSLATION = {0,0,0};
    private static final float[] IDENTITY_ROTATION = {0,0,0,1};
    private static final float[] UNIT_SCALE = {1,1,1};

    private void updateTransition(float progress, boolean blend) {
        float[] to;
        int i;
        assert this.transitionTo != null;
        for (i = 0; i < this.transitionToChannels.size(); ++i) {
            ObjectAnimationChannel fromChannel = this.transitionFromChannels.get(i);
            ObjectAnimationChannel toChannel = this.transitionToChannels.get(i);
            float[] from = this.valueFrom.get(i).read();
            to = toChannel.getResult((float) this.transitionTo.progressNs / 1.0E9f);
            if (fromChannel.type.equals(ObjectAnimationChannel.ChannelType.TRANSLATION)) {
                this.lerp(from, to, progress, from);
            } else if (fromChannel.type.equals(ObjectAnimationChannel.ChannelType.ROTATION)) {
                if (to.length == 3) {
                    to = MathUtil.toQuaternion(to[0], to[1], to[2]);
                }
                this.slerp(from, to, progress, from);
            } else {
                this.lerp(from, to, progress, from);
            }
            for (AnimationListener listener : fromChannel.getListeners()) {
                listener.update(from, blend);
            }
        }
        if (this.animation.playType != ObjectAnimation.PlayType.PLAY_ONCE_STOP) {
            for (i = 0; i < this.recoverChannels.size(); ++i) {
                float[] result;
                ObjectAnimationChannel channel = this.recoverChannels.get(i);
                float[] from = this.valueRecover.get(i).read();
                if (channel.type.equals(ObjectAnimationChannel.ChannelType.TRANSLATION)) {
                    result = new float[3];
                    to = ZERO_TRANSLATION;
                    for (AnimationListener listener : channel.getListeners()) {
                        this.lerp(from, to, progress, result);
                        listener.update(result, blend);
                    }
                    continue;
                }
                if (channel.type.equals(ObjectAnimationChannel.ChannelType.ROTATION)) {
                    result = new float[4];
                    to = IDENTITY_ROTATION;
                    for (AnimationListener listener : channel.getListeners()) {
                        this.slerp(from, to, progress, result);
                        listener.update(result, blend);
                    }
                    continue;
                }
                if (!channel.type.equals(ObjectAnimationChannel.ChannelType.SCALE)) {
                    continue;
                }
                result = new float[3];
                to = UNIT_SCALE;
                for (AnimationListener listener : channel.getListeners()) {
                    this.lerp(from, to, progress, result);
                    listener.update(result, blend);
                }
            }
        }
    }

    private float easeOutCubic(double x) {
        return (float) (1.0 - Math.pow(1.0 - x, 4.0));
    }

    private static void lerp(float[] from, float[] to, float alpha, float[] result) {
        for (int i = 0; i < result.length; ++i) {
            result[i] = from[i] * (1.0f - alpha) + to[i] * alpha;
        }
    }

    private static void slerp(float[] from, float[] to, float alpha, float[] result) {
        float s1;
        float s0;
        float epsilon;
        float ax = from[0];
        float bx = to[0];
        float ay = from[1];
        float by = to[1];
        float az = from[2];
        float bz = to[2];
        float aw = from[3];
        float bw = to[3];
        float dot = ax * bx + ay * by + az * bz + aw * bw;
        if (dot < 0.0f) {
            bx = -bx;
            by = -by;
            bz = -bz;
            bw = -bw;
            dot = -dot;
        }
        if (1.0 - (double) dot > (double) (epsilon = 1.0E-6f)) {
            float omega = (float) Math.acos(dot);
            float invSinOmega = 1.0f / (float) Math.sin(omega);
            s0 = (float) Math.sin((1.0 - (double) alpha) * (double) omega) * invSinOmega;
            s1 = (float) Math.sin(alpha * omega) * invSinOmega;
        } else {
            s0 = 1.0f - alpha;
            s1 = alpha;
        }
        float rx = s0 * ax + s1 * bx;
        float ry = s0 * ay + s1 * by;
        float rz = s0 * az + s1 * bz;
        float rw = s0 * aw + s1 * bw;
        result[0] = rx;
        result[1] = ry;
        result[2] = rz;
        result[3] = rw;
    }
}
