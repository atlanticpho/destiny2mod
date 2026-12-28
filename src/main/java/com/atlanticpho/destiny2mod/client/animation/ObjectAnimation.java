package com.atlanticpho.destiny2mod.client.animation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.api.client.animation.ObjectAnimation 逐字一致。 */
public class ObjectAnimation {
    /** A per-runner pose stage after authored hip/ADS sampling and before the
     * MC action crossfade. Implementations receive an owned value array and
     * must leave clip clocks, listeners and sound dispatch unchanged.
     * A frozen transition fixes timeSeconds while live runtime inputs remain
     * the sampler's responsibility. */
    @FunctionalInterface
    public interface PoseSampler {
        float[] sample(String node, ObjectAnimationChannel.ChannelType type, float timeSeconds, float[] blendedBase);

        /** Snapshot inputs that belong to the retiring action. Live ADS and
         * progressive inputs retain their existing behavior by default. */
        default PoseSampler freeze() { return this; }
    }
    public enum PlayType {
        PLAY_ONCE_HOLD,
        PLAY_ONCE_STOP,
        LOOP
    }

    public final String name;
    private final Map<String, List<ObjectAnimationChannel>> channels = new HashMap<>();
    @Nullable
    private ObjectAnimationSoundChannel soundChannel;
    @Nonnull
    public PlayType playType = PlayType.PLAY_ONCE_HOLD;
    private float maxEndTimeS = 0.0f;

    protected ObjectAnimation(@Nonnull String name) {
        this.name = Objects.requireNonNull(name);
    }

    /**
     * Retain the compiled curves, not a second set of controllers at the reload
     * barrier. Track order is the original map iteration order, including the
     * order of translation/rotation/scale channels within each node.
     */
    public static final class Template {
        private record Track(ObjectAnimationChannel.ChannelType type, AnimationChannelContent content,
                             com.atlanticpho.destiny2mod.client.animation.interpolator.Interpolator interpolator) {}
        private record Node(String name, Track[] tracks) {}
        private final Node[] nodes;
        private final String name;
        private final PlayType mode;
        private final float duration;
        private final AnimationSoundChannelContent sound;

        public Template(ObjectAnimation source) {
            name = source.name;
            mode = source.playType;
            duration = source.maxEndTimeS;
            sound = source.soundChannel == null ? null : source.soundChannel.content;
            nodes = new Node[source.channels.size()];
            int i = 0;
            for (var entry : source.channels.entrySet()) {
                Track[] tracks = new Track[entry.getValue().size()];
                int k = 0;
                for (var c : entry.getValue()) {
                    if (!entry.getKey().equals(c.node)) throw new IllegalArgumentException("Channel node differs from track");
                    tracks[k++] = new Track(c.type, c.content, c.interpolator);
                }
                nodes[i++] = new Node(entry.getKey(), tracks);
            }
        }

        public String name() { return name; }

        public ObjectAnimation instantiate() {
            var animation = new ObjectAnimation(name);
            animation.playType = mode;
            animation.maxEndTimeS = duration;
            for (Node node : nodes) {
                var channels = new ArrayList<ObjectAnimationChannel>(node.tracks.length);
                for (Track track : node.tracks) {
                    var channel = new ObjectAnimationChannel(track.type, track.content);
                    channel.node = node.name;
                    channel.interpolator = track.interpolator;
                    channels.add(channel);
                }
                animation.channels.put(node.name, channels);
            }
            if (sound != null) animation.soundChannel = new ObjectAnimationSoundChannel(sound);
            return animation;
        }
    }

    public ObjectAnimation(ObjectAnimation source) {
        this.name = source.name;
        this.playType = source.playType;
        this.maxEndTimeS = source.maxEndTimeS;
        for (Map.Entry<String, List<ObjectAnimationChannel>> entry : source.channels.entrySet()) {
            ArrayList<ObjectAnimationChannel> newList = new ArrayList<>(entry.getValue().size());
            for (ObjectAnimationChannel channel : entry.getValue()) {
                ObjectAnimationChannel newChannel = new ObjectAnimationChannel(channel.type, channel.content);
                newChannel.node = channel.node;
                newChannel.interpolator = channel.interpolator;
                newList.add(newChannel);
            }
            this.channels.put(entry.getKey(), newList);
        }
        if (source.soundChannel != null) {
            this.soundChannel = new ObjectAnimationSoundChannel(source.soundChannel.content);
        }
    }

    protected void addChannel(ObjectAnimationChannel channel) {
        if(channel.content.keyframeTimeS.length==0)return;
        this.channels.compute(channel.node, (node, list) -> {
            if (list == null) {
                list = new ArrayList<>(3);
            }
            list.add(channel);
            return list;
        });
        if (channel.getEndTimeS() > this.maxEndTimeS) {
            this.maxEndTimeS = channel.getEndTimeS();
        }
    }

    protected void setSoundChannel(@Nonnull ObjectAnimationSoundChannel soundChannel) {
        if (soundChannel.getEndTimeS() > (double) this.maxEndTimeS) {
            this.maxEndTimeS = (float) soundChannel.getEndTimeS();
        }
        this.soundChannel = soundChannel;
    }

    public Map<String, List<ObjectAnimationChannel>> getChannels() {
        return this.channels;
    }

    /** Bind only to an instantiated runner, never an animation prototype. */
    public void bindPoseSampler(PoseSampler sampler) {
        bindPoseSampler(sampler, false);
    }

    /** Enable only for recovered source-activity contributions, whose native
     * compositor rejects weights at or below 0.0001 (1044FE0 / 1BA64E4). */
    public void bindPoseSampler(PoseSampler sampler, boolean sourceActivityThreshold) {
        Objects.requireNonNull(sampler);
        for (var list : channels.values()) for (var channel : list) channel.bindPoseSampler(sampler, sourceActivityThreshold);
    }

    private static float[] baseChannel(ObjectAnimationChannel channel,float timeSeconds) {
        float[] value = channel.getBaseResult(timeSeconds);
        if (channel.type == ObjectAnimationChannel.ChannelType.ROTATION) {
            if (value.length == 3) value = com.atlanticpho.destiny2mod.util.math.MathUtil.toQuaternion(value[0],value[1],value[2]);
            var q = new org.joml.Quaternionf(value[0],value[1],value[2],value[3]).normalize();
            value = new float[]{q.x,q.y,q.z,q.w};
        }
        return value;
    }

    /** Bind by node and channel once on this runner. Do not resample all
     * three TRS tracks every time the caller requests just one channel. */
    public void bindHeldPose(ObjectAnimation held) {
        var pairs=new java.util.ArrayList<java.util.Map.Entry<ObjectAnimationChannel,ObjectAnimationChannel>>();
        for (var entry:channels.entrySet()) {
            String node=entry.getKey();
            var candidates=held.channels.get(node);
            if(candidates==null)throw new IllegalArgumentException("Missing held bone: "+node);
            for(var dst:entry.getValue()) {
                ObjectAnimationChannel match=null;
                for(var src:candidates)if(src.type==dst.type){
                    if(match!=null)throw new IllegalArgumentException("Duplicate held channel: "+node+"/"+dst.type);
                    match=src;
                }
                if(match==null)throw new IllegalArgumentException("Missing held channel: "+node+"/"+dst.type);
                pairs.add(java.util.Map.entry(dst,match));
            }
        }
        for(var pair:pairs){
            var source=pair.getValue();
            pair.getKey().bindPoseSampler((name,type,time,base)->baseChannel(source,Math.min(time,held.maxEndTimeS)).clone(),true);
        }
    }

    /** Unmodified authored/live-ADS TRS for one bone, without invoking its
     * PoseSampler. Order: translation (MC block units), quaternion xyzw, scale.
     * A complete pose is required for matrix composition; missing channels
     * are rejected rather than supplied a guessed identity. */
    public float[][] sampleBasePose(String node, float timeSeconds) {
        var list = channels.get(node);
        if (list == null) throw new IllegalArgumentException("Missing pose bone: " + node);
        float[][] result = new float[3][];
        for (var channel : list) {
            int index = channel.type.ordinal();
            if (result[index] != null) throw new IllegalArgumentException("Duplicate pose channel: " + node + "/" + channel.type);
            result[index] = baseChannel(channel,timeSeconds).clone();
        }
        for (int i=0;i<3;i++) if (result[i] == null) throw new IllegalArgumentException("Incomplete pose TRS: " + node);
        return result;
    }

    public float[] sampleBaseChannel(String node,ObjectAnimationChannel.ChannelType type,float seconds){
        for(var channel:channels.get(node))if(channel.type==type)return baseChannel(channel,seconds);
        throw new IllegalArgumentException("Missing pose channel: "+node+"/"+type);
    }

    /** Blend two views of the same shot at one playback time. Only this
     * instance owns listeners and sound; changing ADS never restarts a shot.
     * This is an MC pose adapter, not the original game's layer scheduler. */
    public void bindPoseBlend(ObjectAnimation alternative, java.util.function.DoubleSupplier weight) {
        bindPoseBlend(alternative, weight, false);
    }

    /** E2FDD0/F527F0 -> E32E10 transfers the action's normalized phase to
     * the independently authored ADS clip. Source durations need not match. */
    public void bindPoseBlend(ObjectAnimation alternative, java.util.function.DoubleSupplier weight, boolean normalizedPhase) {
        Objects.requireNonNull(weight);
        if ((!normalizedPhase && Math.abs(maxEndTimeS - alternative.maxEndTimeS) > .00001f)
                || normalizedPhase && (maxEndTimeS <= 0 || alternative.maxEndTimeS <= 0)
                || !channels.keySet().equals(alternative.channels.keySet()))
            throw new IllegalArgumentException("Pose blend requires matching duration and bones: " + name + " / " + alternative.name
                + "; durations=" + maxEndTimeS + "/" + alternative.maxEndTimeS + "; bones=" + channels.keySet() + "/" + alternative.channels.keySet());
        float timeScale = normalizedPhase ? alternative.maxEndTimeS / maxEndTimeS : 1;
        for(var entry:channels.entrySet()){
            var other=alternative.channels.get(entry.getKey());
            for(var channel:entry.getValue()){
                for(var candidate:other)if(candidate.type==channel.type){
                    channel.bindPoseBlend(candidate,weight,timeScale);
                    break;
                }
            }
        }
    }

    @Nullable
    public ObjectAnimationSoundChannel getSoundChannel() {
        return this.soundChannel;
    }

    public void applyAnimationListeners(AnimationListenerSupplier supplier) {
        for (List<ObjectAnimationChannel> channelList : this.channels.values()) {
            for (ObjectAnimationChannel channel : channelList) {
                AnimationListener listener = supplier.supplyListeners(channel.node, channel.type);
                if (listener == null) {
                    continue;
                }
                channel.addListener(listener);
            }
        }
    }

    public void update(boolean blend, float timeNs) {
        for (List<ObjectAnimationChannel> channels : this.channels.values()) {
            for (ObjectAnimationChannel channel : channels) {
                channel.update(timeNs / 1.0E9f, blend);
            }
        }
    }

    public float getMaxEndTimeS() {
        return this.maxEndTimeS;
    }
}
