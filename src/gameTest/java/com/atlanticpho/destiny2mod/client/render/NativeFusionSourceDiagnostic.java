package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.*;
import java.util.*;

/** Pure source/group development diagnostic; no GL, Minecraft or visual acceptance. */
public final class NativeFusionSourceDiagnostic {
    private static final class Host implements NativeThermiteSourceTimeline.Host {
        final float gate;double now,first=Double.NaN;int starts;final Set<Integer> live=new HashSet<>();
        Host(float gate){this.gate=gate;}
        @Override public float scalar(int key){return key==0x42771EB3?gate:key==0xE729F6E8?1:0;}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float d){return d;}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){if(w.kind()==4){starts++;live.add(w.index());if(Double.isNaN(first))first=now;}if(w.kind()==29)clock.remainingTicks=0;}
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){live.remove(w.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){live.remove(w.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float dt){}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,boolean hidden){}
        @Override public void completed(){}
    }
    public static void main(String[] args)throws Exception {
        var root=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        for(float gate:new float[]{0,1}){
            var host=new Host(gate);var timeline=timeline(sequence(root,"80C3CABF"),host);timeline.start(0);
            for(int i=1;i<=180;i++){host.now=i/60.0;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
            if(gate==0&&host.starts!=0||gate==1&&(host.starts<20||host.first<.50||host.first>.56))throw new AssertionError("Selected source predicate/timing differs: "+host.starts+" first="+host.first);
            System.out.println("before MC scope stop active="+timeline.active()+" particle Works="+host.live);
            timeline.stopAll();if(timeline.active()||!host.live.isEmpty())throw new AssertionError("Source Works survived explicit MC retirement");
            System.out.println("C3CABF gate="+gate+" Work4 starts="+host.starts+" first="+host.first+"; source .4 delay/.1 wait retained");
        }
        var host=new Host(0);var hand=timeline(sequence(root,"80C3CAA2"),host);hand.start(0);
        if(host.starts==0)throw new AssertionError("Expected actual basic hand work branch");
        hand.stopAll();if(hand.active()||!host.live.isEmpty())throw new AssertionError("Nonblocking hand Work survived scope retirement");
        if(args.length>1)contactFrames(new com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath()));
        System.out.println("PASS MC stop includes nonblocking Works; DEVELOPMENT DIAGNOSTIC, visual_acceptance_passed=false");
    }
    private static void contactFrames(com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math) {
        for(float[] normal:new float[][]{{0,0,1,0},{0,1,0,0},{1,0,0,0},{.6f,.8f,0,0}}) {
            var q=NativeFusionContactFrame.rotation(new float[]{0,0,0,1},normal,math);
            for(float lane:q)if(!Float.isFinite(lane))throw new AssertionError("Nonfinite MC contact frame");
            var forward=NativeSolarSpawnTransform.axes(q).forward();float dot=0,length=0;
            for(int i=0;i<3;i++){if(!Float.isFinite(q[i]))throw new AssertionError("Nonfinite MC contact frame");dot+=forward[i]*normal[i];length+=forward[i]*forward[i];}
            if(!Float.isFinite(dot)||!Float.isFinite(length)||Math.abs(dot-1)>.002||Math.abs(length-1)>.002)throw new AssertionError("MC surface frame lost its normal");
        }
        System.out.println("PASS MC ground/wall/parallel/diagonal contact frames; no original contact writer parity claimed");
    }
    private static NativeThermiteSourceTimeline timeline(JsonObject source,Host host){return new NativeThermiteSourceTimeline(source,123,host);}
    private static JsonObject sequence(JsonObject root,String tag){for(var r:root.getAsJsonArray("sequences"))if(r.getAsJsonObject().get("sequence").getAsString().equals(tag))return r.getAsJsonObject();throw new IllegalArgumentException(tag);}
}
