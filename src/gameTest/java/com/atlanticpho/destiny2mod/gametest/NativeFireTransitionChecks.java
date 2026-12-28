package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.animation.interpolator.Linear;
import org.joml.Quaternionf;
import java.util.*;

/** Checks listener output, including the transition path getResult alone misses. */
final class NativeFireTransitionChecks {
    static int listenerSamples, repeatedShots, maximumHistory;

    public static void main(String[] args) {
        checkPair(new Fixture("hip",1,false),new Fixture("ads",.7f,true),true);
        checkThousandReentries();
        System.out.println("{\"passed\":true,\"listener_samples\":" + listenerSamples
            + ",\"reentries\":" + repeatedShots + ",\"maximum_history\":" + maximumHistory + "}");
    }

    private static String key(ObjectAnimationChannel c) { return c.node + ":" + c.type; }
    private static float[] mixed(float[] a, float[] b, float fraction, ObjectAnimationChannel.ChannelType type) {
        if (type == ObjectAnimationChannel.ChannelType.ROTATION) {
            Quaternionf q = NativeFirePoseBlendSmoke.rotation(a).slerp(NativeFirePoseBlendSmoke.rotation(b), fraction);
            return new float[]{q.x, q.y, q.z, q.w};
        }
        float[] result = new float[a.length];
        for (int i = 0; i < result.length; i++) result[i] = a[i] + (b[i] - a[i]) * fraction;
        return result;
    }
    private static ObjectAnimationRunner runner(ObjectAnimation hip, ObjectAnimation ads, float[] aim,
            boolean normalized, float phase, Map<String,float[]> delivered) {
        var animation = new ObjectAnimation(hip);
        animation.bindPoseBlend(ads, () -> aim[0], normalized);
        animation.applyAnimationListeners((bone, type) -> new AnimationListener() {
            public void update(float[] value, boolean blend) { delivered.put(bone + ":" + type, value.clone()); }
            public float[] initialValue() { return new float[]{0,0,0}; }
            public ObjectAnimationChannel.ChannelType getType() { return type; }
        });
        var runner = new ObjectAnimationRunner(animation);
        runner.pause(); runner.setProgressNs(Math.round(hip.getMaxEndTimeS() * phase * 1e9));
        return runner;
    }
    private static float[] source(ObjectAnimation hip, ObjectAnimation ads, String bone,
            ObjectAnimationChannel.ChannelType type, float time, boolean normalized, float aim) {
        return mixed(NativeFirePoseBlendSmoke.channel(hip,bone,type).getResult(time),
            NativeFirePoseBlendSmoke.channel(ads,bone,type).getResult(NativeFirePoseBlendSmoke.adsTime(hip,ads,time,normalized)),aim,type);
    }
    private static void equal(float[] actual, float[] expected, ObjectAnimationChannel.ChannelType type, String reason) {
        NativeFirePoseBlendSmoke.require(actual != null,"Transition omitted listener: " + reason);
        if (type == ObjectAnimationChannel.ChannelType.ROTATION) {
            var a = NativeFirePoseBlendSmoke.rotation(actual).normalize();
            var b = NativeFirePoseBlendSmoke.rotation(expected).normalize();
            NativeFirePoseBlendSmoke.require(Math.abs(Math.abs(a.dot(b)) - 1) < .000002,"Transition rotation mismatch: " + reason);
        } else for (int i = 0; i < actual.length; i++)
            NativeFirePoseBlendSmoke.require(Math.abs(actual[i]-expected[i]) < .00002,"Transition pose mismatch: " + reason);
        listenerSamples++;
    }

    static void checkPair(ObjectAnimation hip, ObjectAnimation ads, boolean normalized) {
        float[] aim = {.85f}; Map<String,float[]> delivered = new HashMap<>();
        var origin = runner(hip,ads,aim,normalized,.6f,delivered);
        var target = runner(hip,ads,aim,normalized,.13f,delivered);
        float frozenTime = origin.getProgressNs()/1e9f;
        origin.transition(target,1_000_000_000L); origin.setTransitionClock(() -> .37);
        // Changing the retired runner's clock must not advance its shot phase.
        origin.setProgressNs(0);
        for (float weight : new float[]{1,0,.5f,1}) {
            aim[0] = weight; delivered.clear(); origin.update(false);
            for (var entry : hip.getChannels().entrySet()) for (var channel : entry.getValue()) {
                float[] expected = mixed(source(hip,ads,entry.getKey(),channel.type,frozenTime,normalized,weight),
                    source(hip,ads,entry.getKey(),channel.type,target.getProgressNs()/1e9f,normalized,weight),.37f,channel.type);
                equal(delivered.get(key(channel)),expected,channel.type,"live ADS origin " + key(channel));
            }
        }
        float previousTargetTime = target.getProgressNs()/1e9f;
        var third = runner(hip,ads,aim,normalized,.41f,delivered);
        origin.transition(third,1_000_000_000L); origin.setTransitionClock(() -> .23);
        target.setProgressNs(0); // The nested target phase was frozen at re-entry.
        for (float weight : new float[]{0,1,.25f}) {
            aim[0] = weight; delivered.clear(); origin.update(false);
            for (var entry : hip.getChannels().entrySet()) for (var channel : entry.getValue()) {
                float[] prior = mixed(source(hip,ads,entry.getKey(),channel.type,frozenTime,normalized,weight),
                    source(hip,ads,entry.getKey(),channel.type,previousTargetTime,normalized,weight),.37f,channel.type);
                float[] expected = mixed(prior,source(hip,ads,entry.getKey(),channel.type,third.getProgressNs()/1e9f,normalized,weight),.23f,channel.type);
                equal(delivered.get(key(channel)),expected,channel.type,"re-entered live ADS origin " + key(channel));
            }
        }
    }

    private static final class Fixture extends ObjectAnimation {
        Fixture(String name, float seconds, boolean aim) {
            super(name);
            for (var type : ObjectAnimationChannel.ChannelType.values()) {
                var c = new ObjectAnimationChannel(type); c.node = "gun";
                c.content.keyframeTimeS = new float[]{0,seconds};
                c.content.values = switch (type) {
                    case TRANSLATION -> aim ? new float[][]{{4.17f,2,0},{4.17f,2,3}} : new float[][]{{0,-1,0},{1,2,2}};
                    case ROTATION -> aim ? new float[][]{{.02f,.04f,0},{.07f,0,.05f}} : new float[][]{{0,0,0},{.11f,.06f,-.05f}};
                    case SCALE -> aim ? new float[][]{{1,1,1},{1.02f,1,1}} : new float[][]{{1,1,1},{1,1.01f,1}};
                };
                c.interpolator = new Linear(); c.interpolator.compile(c.content); addChannel(c);
            }
        }
    }

    static void checkThousandReentries() {
        ObjectAnimation hip = new Fixture("hip",1,false), ads = new Fixture("ads",.7f,true);
        float[] aim = {.85f}; Map<String,float[]> delivered = new HashMap<>();
        var origin = runner(hip,ads,aim,true,.2f,delivered);
        var target = runner(hip,ads,aim,true,.6f,delivered);
        List<Float> phases = new ArrayList<>(); phases.add(origin.getProgressNs()/1e9f);
        origin.transition(target,1_000_000_000L); origin.setTransitionClock(() -> .37);
        for (int shot = 0; shot < 1000; shot++) {
            aim[0] = switch (shot % 4) { case 0 -> 0; case 1 -> .85f; case 2 -> 1; default -> .25f; };
            delivered.clear(); origin.update(false);
            // Independent, unpruned, ordered reference; no recursive evaluation.
            for (var c : hip.getChannels().get("gun")) {
                float[] expected = source(hip,ads,"gun",c.type,phases.getFirst(),true,aim[0]);
                for (int j = 1; j < phases.size(); j++)
                    expected = mixed(expected,source(hip,ads,"gun",c.type,phases.get(j),true,aim[0]),.37f,c.type);
                expected = mixed(expected,source(hip,ads,"gun",c.type,target.getProgressNs()/1e9f,true,aim[0]),.37f,c.type);
                equal(delivered.get(key(c)),expected,c.type,"high-frequency shot " + shot);
            }
            phases.add(target.getProgressNs()/1e9f);
            target = runner(hip,ads,aim,true,(shot % 7 + 1) / 10f,delivered);
            origin.transition(target,1_000_000_000L); origin.setTransitionClock(() -> .37);
            maximumHistory = Math.max(maximumHistory,origin.getTransitionPoseSampleCount()); repeatedShots++;
        }
        NativeFirePoseBlendSmoke.require(maximumHistory < 64,"High-frequency origin history did not converge: " + maximumHistory);
    }
}
