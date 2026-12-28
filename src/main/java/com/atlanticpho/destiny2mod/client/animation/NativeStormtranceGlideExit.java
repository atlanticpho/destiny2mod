package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRetarget;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRig;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyPoseSpace;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Stormtrance glide activities share layer 5's independent 0.2x clock.
 * Activation additionally owns three direction layers and a named weight curve. */
public final class NativeStormtranceGlideExit {
    private static final Map<GuardianActionMotion,Playback> ACTIVE=new WeakHashMap<>();
    private static final float[] FORWARD={1,0,0,0};
    private static NativeStormtranceGlideExit prepared;
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;
    private final float[][] rest;
    private final int weaponParent,primaryCount,overlayCount,overlayLayer;
    private final NativeControlClip primary,overlay;
    private final NativeAnimationLayerClock.Spec clock;
    private final NativeControlClip activation,sustain;
    private final int activationCount,sustainCount;
    private final float[] actionWeights;
    private final NativeAnimationParameters.Program directions;
    private record Direction(int id,String parameter,NativeCurrentBodyPoseSpace space,NativeControlClip clip,int count){}
    private final List<Direction> layers=new ArrayList<>();

    private static final class Playback {
        final long glideTicks;
        float time=Float.NaN,weight;
        GuardianActionClient.MotionFrame frame;
        NativeAnimationParameters filter;
        float[][] filtered;
        double inputClock=Double.NaN;
        Playback(long glideTicks){this.glideTicks=glideTicks;}
    }

    NativeStormtranceGlideExit(JsonObject source,JsonObject enter){
        var schema=source.getAsJsonObject("source_rig");
        rig=NativeCurrentBodyRig.fromJson(schema);
        auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");
        rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int j=0;j<8;j++)rest[i][j]=defaults.get(i).getAsJsonArray().get(j).getAsFloat();
        weaponParent=source.get("weapon_parent").getAsInt();
        var locator=source.getAsJsonArray("weapon_locator");double[] transform=new double[8];
        for(int i=0;i<8;i++)transform[i]=locator.get(i).getAsDouble();
        retarget=new NativeCurrentBodyRetarget(schema,weaponParent,transform);
        var body=source.getAsJsonObject("primary");var hand=source.getAsJsonObject("overlay");
        primary=new NativeControlClip(body);overlay=new NativeControlClip(hand);
        primaryCount=body.get("accepted_controls").getAsInt();overlayCount=hand.get("accepted_controls").getAsInt();
        overlayLayer=source.get("overlay_layer").getAsInt();
        clock=NativeAnimationLayerClock.Spec.read(source.getAsJsonObject("overlay_clock"));
        var curves=enter.getAsJsonObject("curves");
        var first=curves.getAsJsonObject(enter.get("primary_clip").getAsString());
        activation=new NativeControlClip(first);
        activationCount=first.get("accepted_controls").getAsInt();
        var active=curves.getAsJsonObject(enter.get("sustain_clip").getAsString());
        sustain=new NativeControlClip(active);
        sustainCount=active.get("accepted_controls").getAsInt();
        var weights=enter.getAsJsonArray("action_weights");
        actionWeights=new float[weights.size()];
        for(int i=0;i<actionWeights.length;i++)actionWeights[i]=weights.get(i).getAsFloat();
        directions=NativeAnimationParameters.compileProgram(enter.getAsJsonObject("parameter_program"));
        for(var entry:enter.getAsJsonArray("directional_layers")){
            var row=entry.getAsJsonObject();
            var curve=curves.getAsJsonObject(row.get("clip").getAsString());
            layers.add(new Direction(row.get("layer_id").getAsInt(),row.get("vector_parameter").getAsString(),
                    new NativeCurrentBodyPoseSpace(row),new NativeControlClip(curve),curve.get("accepted_controls").getAsInt()));
        }
    }

    static void resources(NativeStormtranceGlideExit value){
        prepared=value;
        for(var session:ACTIVE.values()){session.frame=null;session.filter=null;session.inputClock=Double.NaN;}
    }

    public static void accept(GuardianActionMotion motion,long glideTicks){
        ACTIVE.put(motion,new Playback(glideTicks));
    }

    Map<String,float[]> sample(float exitTicks,long glideTicks){
        float phase=Math.clamp(exitTicks/(20*primary.duration()),0,1);
        var layers=List.of(
                new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(primary.sample(phase,primaryCount),1))),
                overlay(glideTicks+exitTicks));
        return pose(layers);
    }

    private NativeControlCompositor.Layer overlay(float elapsed){
        float seconds=NativeAnimationLayerClock.advance(clock,0,overlay.duration(),elapsed/20,false,null);
        return new NativeControlCompositor.Layer(overlayLayer,1,List.of(
                new NativeControlCompositor.Source(overlay.sample(seconds/overlay.duration(),overlayCount),1)));
    }

    Map<String,float[]> pose(List<NativeControlCompositor.Layer> stack){
        var body=rig.evaluate(NativeControlCompositor.composeCurrent(rest,stack),FORWARD,FORWARD);
        return retarget.map(auxiliary.evaluate(body,weaponParent),true);
    }

    Map<String,float[]> sampleActivation(float ticks,float[][] direction){
        float phase=Math.clamp(ticks/(20*activation.duration()),0,1);
        var stack=new ArrayList<NativeControlCompositor.Layer>(2+layers.size());
        stack.add(new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(activation.sample(phase,activationCount),1))));
        stack.add(overlay(ticks));
        if(actionWeights.length==0)return pose(stack);
        float frame=Math.min(phase*actionWeights.length,actionWeights.length-1);
        int a=(int)frame,b=Math.min(a+1,actionWeights.length-1);
        float weight=Math.clamp(actionWeights[a]+(actionWeights[b]-actionWeights[a])*(frame-a),0,1);
        for(int i=0;i<layers.size();i++){
            var layer=layers.get(i);float[] axis=direction[i];
            var selected=layer.space().sample(axis[0],axis[1]);
            var sources=new ArrayList<NativeControlCompositor.Source>(selected.size());
            for(var point:selected)sources.add(new NativeControlCompositor.Source(layer.clip().sample(
                    point.frame()/(layer.clip().duration()*30),layer.count()),point.weight()));
            stack.add(new NativeControlCompositor.Layer(layer.id(),weight,sources));
        }
        return pose(stack);
    }

    Map<String,float[]> sampleSustain(float ticks){
        float phase=Math.clamp((ticks-activation.duration()*20)/(20*sustain.duration()),0,1);
        // The original row's direction blends query 35F8 property 64460169.
        // The accepted MC super glide supplies no such property.
        return pose(List.of(new NativeControlCompositor.Layer(0,1,
                List.of(new NativeControlCompositor.Source(sustain.sample(phase,sustainCount),1))),overlay(ticks)));
    }

    private float[][] directions(Playback playback,Player player,double current){
        if(playback.filter==null)playback.filter=directions.newState();
        if(Double.isNaN(playback.inputClock)||current>playback.inputClock){
            float dt=Double.isNaN(playback.inputClock)?0:(float)((current-playback.inputClock)/20);
            playback.filter.begin(dt,Map.of(),Map.of(4,new float[]{player.zza,player.xxa,0,0}),Map.of());
            playback.filtered=new float[layers.size()][];
            for(int i=0;i<layers.size();i++)playback.filtered[i]=playback.filter.read(layers.get(i).parameter());
            playback.inputClock=current;
        }
        return playback.filtered;
    }

    static GuardianActionClient.MotionFrame frame(Player player,float partial){
        var motion=GuardianActionClient.motion(player);if(motion==null)return null;
        int action=motion.definition().action();if(action!=38&&action!=39)return null;
        var playback=ACTIVE.get(motion);if(playback==null||prepared==null)return null;
        var mc=Minecraft.getInstance();
        if(player.level()!=mc.level||!player.isAlive()||player.isRemoved()||player==mc.player&&mc.options.getCameraType().isFirstPerson())return null;
        var life=motion.sample(player.level().getGameTime(),partial,true);
        if(!life.active())return null;
        if(action==38&&GuardianActionClient.airMovementMotion(player)!=motion)return null;
        if(playback.frame==null||life.time()!=playback.time||life.weight()!=playback.weight){
            Map<String,float[]> values;
            if(action==39)values=prepared.sample(life.time(),playback.glideTicks);
            else if(life.time()<=prepared.activation.duration()*20)
                values=prepared.sampleActivation(life.time(),prepared.directions(playback,player,life.time()));
            else values=prepared.sampleSustain(life.time());
            var clip=GuardianPoseComposition.connected(values);
            playback.frame=new GuardianActionClient.MotionFrame(motion.definition(),clip,
                    new GuardianActionPlayback.Sample(0,life.weight(),true),life.time());
            playback.time=life.time();playback.weight=life.weight();
        }
        return playback.frame;
    }
}
