package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.animation.interpolator.Linear;
import org.joml.Quaternionf;
import java.util.*;

/** Listener-level regression: clip phase freezes, ADS and control input do not. */
public final class NativeLivePoseSamplerChecks {
    private static final float[] AIM={.2f}, LIVE={.4f};
    private static int assertions;
    private static int samplerCalls;
    private static final class Fixture extends ObjectAnimation {
        Fixture(boolean ads) {
            super(ads?"ads":"hip");
            for(var type:ObjectAnimationChannel.ChannelType.values()) {
                var c=new ObjectAnimationChannel(type);c.node="gun";
                c.content.keyframeTimeS=new float[]{0,ads?2:1};
                c.content.values=switch(type) {
                    case TRANSLATION -> new float[][]{{ads?4:0,1,2},{ads?6:2,2,3}};
                    case ROTATION -> new float[][]{{0,0,0},{ads?.3f:.1f,.04f,.02f}};
                    case SCALE -> new float[][]{{1,1,1},{ads?1.1f:1.03f,1,1}};
                };
                c.interpolator=new Linear();c.interpolator.compile(c.content);addChannel(c);
            }
        }
    }
    private static float[] dynamic(String node,ObjectAnimationChannel.ChannelType type,float time,float[] base) {
        samplerCalls++;
        float v=LIVE[0]*LIVE[0]*(1+time);
        if(type==ObjectAnimationChannel.ChannelType.ROTATION) {
            var q=NativeFirePoseBlendSmoke.rotation(base).mul(new Quaternionf().rotationXYZ(v*.12f,0,v*.04f));
            return new float[]{q.x,q.y,q.z,q.w};
        }
        base[0]+=type==ObjectAnimationChannel.ChannelType.SCALE?v*.01f:v;
        return base;
    }
    private static ObjectAnimationRunner runner(ObjectAnimation hip,ObjectAnimation ads,float phase,Map<String,float[]> delivered) {
        return runner(hip,ads,phase,delivered,false);
    }
    private static ObjectAnimationRunner runner(ObjectAnimation hip,ObjectAnimation ads,float phase,Map<String,float[]> delivered,boolean sourceThreshold) {
        var a=new ObjectAnimation(hip);a.bindPoseBlend(ads,()->AIM[0],true);a.bindPoseSampler(NativeLivePoseSamplerChecks::dynamic);
        if(sourceThreshold)a.bindPoseSampler(NativeLivePoseSamplerChecks::dynamic,true);
        a.applyAnimationListeners((bone,type)->new AnimationListener(){
            public void update(float[] v,boolean blend){delivered.put(type.name(),v.clone());}
            public float[] initialValue(){return new float[]{0,0,0};}
            public ObjectAnimationChannel.ChannelType getType(){return type;}
        });
        var r=new ObjectAnimationRunner(a);r.pause();r.setProgressNs(Math.round(phase*1e9));return r;
    }
    private static float[] source(ObjectAnimation hip,ObjectAnimation ads,ObjectAnimationChannel.ChannelType type,float phase) {
        return source(hip,ads,type,phase,true);
    }
    private static float[] source(ObjectAnimation hip,ObjectAnimation ads,ObjectAnimationChannel.ChannelType type,float phase,boolean live) {
        var from=NativeFirePoseBlendSmoke.channel(hip,"gun",type).getResult(phase);
        var to=NativeFirePoseBlendSmoke.channel(ads,"gun",type).getResult(phase*2);
        var base=mix(from,to,AIM[0],type);return live?dynamic("gun",type,phase,base):base;
    }
    private static float[] mix(float[] from,float[] to,float weight,ObjectAnimationChannel.ChannelType type) {
        if(type==ObjectAnimationChannel.ChannelType.ROTATION) {
            var q=NativeFirePoseBlendSmoke.rotation(from).slerp(NativeFirePoseBlendSmoke.rotation(to),weight);
            return new float[]{q.x,q.y,q.z,q.w};
        }
        float[] out=new float[3];for(int i=0;i<3;i++)out[i]=from[i]+weight*(to[i]-from[i]);return out;
    }
    private static void equal(float[] got,float[] expected,ObjectAnimationChannel.ChannelType type) {
        if(got==null)throw new AssertionError("Missing listener");
        if(type==ObjectAnimationChannel.ChannelType.ROTATION) {
            if(Math.abs(Math.abs(NativeFirePoseBlendSmoke.rotation(got).dot(NativeFirePoseBlendSmoke.rotation(expected)))-1)>2e-6)throw new AssertionError("Live rotation changed");
        } else for(int i=0;i<3;i++)if(Math.abs(got[i]-expected[i])>2e-5)throw new AssertionError("Live scalar changed "+got[i]+" != "+expected[i]);
        assertions++;
    }
    public static void main(String[] args) {
        var hip=new Fixture(false);var ads=new Fixture(true);Map<String,float[]> delivered=new HashMap<>();
        var origin=runner(hip,ads,.6f,delivered);var target=runner(hip,ads,.13f,delivered);
        origin.transition(target,1_000_000_000L);origin.setTransitionClock(()->.37);origin.setProgressNs(0);
        var phases=new ArrayList<Float>();phases.add(.6f);
        for(int shot=0;shot<120;shot++) {
            AIM[0]=switch(shot%4){case 0->0;case 1->1;case 2->.25f;default->.8f;};
            LIVE[0]=(shot%7+1)/5f;delivered.clear();origin.update(false);
            for(var type:ObjectAnimationChannel.ChannelType.values()) {
                float[] expected=source(hip,ads,type,phases.getFirst());
                for(int i=1;i<phases.size();i++)expected=mix(expected,source(hip,ads,type,phases.get(i)),.37f,type);
                expected=mix(expected,source(hip,ads,type,target.getProgressNs()/1e9f),.37f,type);
                equal(delivered.get(type.name()),expected,type);
            }
            float frozen=target.getProgressNs()/1e9f;phases.add(frozen);
            var next=runner(hip,ads,(shot%9+1)/10f,delivered);
            origin.transition(next,1_000_000_000L);origin.setTransitionClock(()->.37);
            target.setProgressNs(0);target=next;
        }
        if(origin.getTransitionPoseSampleCount()!=121)throw new AssertionError("Dynamic history was discarded using a static endpoint bound");
        System.out.println("{\"passed\":true,\"dynamic_listener_checks\":"+assertions+",\"reentries\":120,\"retained_live_history\":121}");
        checkNativeThreshold(hip,ads);
    }

    private static void checkNativeThreshold(ObjectAnimation hip,ObjectAnimation ads) {
        Map<String,float[]> delivered=new HashMap<>();
        var origin=runner(hip,ads,.6f,delivered,true);var target=runner(hip,ads,.13f,delivered,true);
        origin.transition(target,1_000_000_000L);origin.setTransitionClock(()->.37);
        var phases=new ArrayList<Float>();phases.add(.6f);
        long before=System.nanoTime();
        for(int shot=1;shot<=10000;shot++) {
            phases.add(target.getProgressNs()/1e9f);
            var next=runner(hip,ads,(shot%9+1)/10f,delivered,true);
            origin.transition(next,1_000_000_000L);origin.setTransitionClock(()->.37);target=next;
            if(shot!=1000&&shot!=10000)continue;
            AIM[0]=.63f;LIVE[0]=1.4f;samplerCalls=0;
            long start=System.nanoTime();origin.update(false);long elapsed=System.nanoTime()-start;int actualCalls=samplerCalls;
            long cachedStart=System.nanoTime();origin.update(false);long cachedElapsed=System.nanoTime()-cachedStart;
            if(actualCalls>66)throw new AssertionError("Original threshold did not bound expensive source calls: "+actualCalls);
            boolean[] live=new boolean[phases.size()];double remaining=1;
            for(int i=phases.size()-1;i>=0;i--) {
                float fraction=i==0?1:.37f;live[i]=remaining*fraction>.0001f;remaining*=1-fraction;
            }
            for(var type:ObjectAnimationChannel.ChannelType.values()) {
                var expected=source(hip,ads,type,phases.getFirst(),live[0]);
                for(int i=1;i<phases.size();i++)expected=mix(expected,source(hip,ads,type,phases.get(i),live[i]),.37f,type);
                expected=mix(expected,source(hip,ads,type,target.getProgressNs()/1e9f),.37f,type);
                equal(delivered.get(type.name()),expected,type);
            }
            System.gc();long memory=Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory();
            System.out.println("{\"source_threshold_passed\":true,\"reentries\":"+shot+",\"retained_history\":"+origin.getTransitionPoseSampleCount()
                +",\"live_sampler_calls_per_three_channels\":"+actualCalls+",\"listener_frame_ms\":"+(elapsed/1e6)
                +",\"same_ADS_cached_frame_ms\":"+(cachedElapsed/1e6)
                +",\"heap_used_bytes_process\":"+memory+",\"elapsed_ms\":"+((System.nanoTime()-before)/1e6)+"}");
        }
    }
}
