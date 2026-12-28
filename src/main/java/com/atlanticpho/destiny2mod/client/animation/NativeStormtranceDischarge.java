package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyPoseSpace;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** The equipped Stormtrance discharge child selects three body activities.
 * Standing requests own the body. The other physical request writes only
 * upper controls; the actor's pelvis, root and legs keep their current pose. */
public final class NativeStormtranceDischarge {
    private record Curve(NativeControlClip clip,int count) {
        Curve(JsonObject row){this(new NativeControlClip(row),row.get("accepted_controls").getAsInt());}
        NativeControlCompositor.Source at(float phase,float weight){
            return new NativeControlCompositor.Source(clip.sample(phase,count),weight);
        }
    }
    private record Phase(Curve standing,Curve sparse,boolean loop){}
    private record Direction(int id,String input,Curve curve,NativeCurrentBodyPoseSpace space){}
    private static final class Playback {
        final NativeAnimationParameters parameters;
        float elapsed=Float.NaN,weight;
        boolean sparse;
        GuardianActionClient.MotionFrame frame;
        Playback(NativeAnimationParameters parameters){this.parameters=parameters;}
    }
    private static NativeStormtranceDischarge prepared;
    private final Map<GuardianActionMotion,Playback> playbacks=new WeakHashMap<>();
    private final NativeAnimationParameters.Program parameters;
    private final Map<Integer,Phase> phases=new HashMap<>();
    private final List<Direction> directions=new ArrayList<>();
    private final Curve overlay;
    private final int overlayId;
    private final Direction aim;
    private final float aimSeconds;
    private NativeStormtranceGlideExit body;

    NativeStormtranceDischarge(JsonObject source){
        var definitions=source.getAsJsonObject("curves");
        var bound=new HashMap<String,Curve>();
        java.util.function.Function<String,Curve> curves=key->bound.computeIfAbsent(key,
                name->new Curve(definitions.getAsJsonObject(name)));
        for(var e:source.getAsJsonObject("phases").entrySet()){
            var row=e.getValue().getAsJsonObject();
            phases.put(Integer.parseInt(e.getKey()),new Phase(curves.apply(row.get("standing").getAsString()),
                    curves.apply(row.get("sparse").getAsString()),row.get("loop").getAsBoolean()));
        }
        for(var element:source.getAsJsonArray("standing_directions")){
            var row=element.getAsJsonObject();
            directions.add(new Direction(row.get("id").getAsInt(),row.get("parameter").getAsString(),
                    curves.apply(row.get("clip").getAsString()),new NativeCurrentBodyPoseSpace(row)));
        }
        var held=source.getAsJsonObject("hold_layer");
        overlayId=held.get("id").getAsInt();overlay=curves.apply(held.get("clip").getAsString());
        var target=source.getAsJsonObject("target_layer");
        aimSeconds=target.get("hold_seconds").getAsFloat();
        aim=new Direction(target.get("id").getAsInt(),"1:69",curves.apply(target.get("clip").getAsString()),new NativeCurrentBodyPoseSpace(target));
        parameters=NativeAnimationParameters.compileProgram(source.getAsJsonObject("parameter_program"));
    }

    static void publish(NativeStormtranceDischarge value,NativeStormtranceGlideExit solver){
        value.body=solver;prepared=value;
    }

    private static float phase(Curve curve,float ticks,boolean loop){
        float time=ticks/(curve.clip().duration()*20);
        return loop?time-(float)Math.floor(time):Math.clamp(time,0,1);
    }

    private static NativeControlCompositor.Layer direction(Direction d,float[] axis,float weight){
        var sources=new ArrayList<NativeControlCompositor.Source>();
        for(var point:d.space().sample(axis[0],axis[1]))
            sources.add(d.curve().at(point.frame()/(30*d.curve().clip().duration()),point.weight()));
        return new NativeControlCompositor.Layer(d.id(),weight,sources);
    }

    // 176A560 inverse-rotates the world direction by the actor basis. 231820
    // returns yaw and down-positive pitch in radians. The MC body has yaw only.
    static float[] angles(float[] world,float yaw){
        double a=Math.toRadians(yaw),c=Math.cos(a),s=Math.sin(a);
        double forward=world[0]*c-world[1]*s,left=world[0]*s+world[1]*c;
        return new float[]{(float)Math.atan2(left,forward),(float)Math.atan2(-world[2],Math.hypot(forward,left))};
    }

    Map<String,float[]> sample(int action,boolean sparse,float ticks,float[][] inputs,float firstWeight,float[] target,float targetWeight){
        var stage=phases.get(action);
        var primary=sparse?stage.sparse():stage.standing();
        // A nonlooping sparse hold is requested again by the native held
        // controller when its existing clip finishes.
        float time=phase(primary,ticks,stage.loop());
        var stack=new ArrayList<NativeControlCompositor.Layer>();
        stack.add(new NativeControlCompositor.Layer(0,1,List.of(primary.at(time,1))));
        if(!sparse){
            if(action==36)stack.add(new NativeControlCompositor.Layer(overlayId,1,List.of(overlay.at(phase(overlay,ticks,true),1))));
            for(int i=0;i<directions.size();i++){
                stack.add(direction(directions.get(i),inputs[i],i==0?firstWeight:1));
            }
            if(action==36&&targetWeight>0)stack.add(direction(aim,target,targetWeight));
        }
        var tracks=body.pose(stack);
        // 3656's crouched/airborne clips omit source controls for root, pelvis,
        // both thighs, calves, feet and toes. Keep those MC channels unowned.
        if(sparse)tracks.keySet().removeIf(k->k.startsWith("leftLeg.")||k.startsWith("rightLeg.")
                ||k.equals("torso.rotation")||k.equals("torso.position")||k.equals("body.bend"));
        return tracks;
    }

    /** The kind-31 action admits its child after resolving the selected body request.
     * Register that fact at action installation, even when the camera hides the body. */
    public static void accepted(net.minecraft.client.player.AbstractClientPlayer player,
                                com.atlanticpho.destiny2mod.network.GuardianActionPacket action,GuardianActionMotion motion){
        if(prepared==null)return;
        var phase=prepared.phases.get(motion.definition().action());
        if(phase==null)return;
        var selected=player.isCrouching()||!player.onGround()?phase.sparse():phase.standing();
        if(selected!=null)com.atlanticpho.destiny2mod.client.render.NativeArcSuperAudio.dischargeAction(player,action);
    }
    static GuardianActionClient.MotionFrame frame(Player player,float partial){
        var model=prepared;if(model==null)return null;
        var motion=GuardianActionClient.motion(player);
        if(motion==null||!model.phases.containsKey(motion.definition().action()))return null;
        var mc=Minecraft.getInstance();
        if(player.level()!=mc.level||!player.isAlive()||player.isRemoved()||player==mc.player&&mc.options.getCameraType().isFirstPerson())return null;
        var life=motion.sample(player.level().getGameTime(),partial,true);
        if(!life.active())return null;
        int action=motion.definition().action();boolean sparse=player.isCrouching()||!player.onGround();
        var state=model.playbacks.computeIfAbsent(motion,k->new Playback(model.parameters.newState()));
        if(state.frame!=null&&state.elapsed==life.time()&&state.sparse==sparse&&state.weight==life.weight())return state.frame;
        float time=life.time();var phase=model.phases.get(action);float[][] axes=null;float first=1,weight=0;float[] target=null;
        if(!sparse){
            float dt=Float.isNaN(state.elapsed)?0:Math.max(0,(time-state.elapsed)/20);
            Map<String,float[]> properties=Map.of();
            if(action==36){
                var live=com.atlanticpho.destiny2mod.client.render.NativeArcWarlockBodyEffect.dischargeAim(player,partial,model.aimSeconds);
                var v=live.direction();
                properties=Map.of("A09292FD",new float[]{(float)v.z,(float)v.x,(float)v.y,0},
                        "4CB26149",NativeAnimationParameters.scalar(live.hit()?1:0));
            }
            state.parameters.begin(dt,properties,Map.of(1,NativeAnimationParameters.scalar(phase(phase.standing(),time,phase.loop())),
                    4,new float[]{player.zza,player.xxa,0,0}),Map.of());
            axes=new float[model.directions.size()][];
            for(int i=0;i<axes.length;i++)axes[i]=state.parameters.read(model.directions.get(i).input());
            if(action==33)first=state.parameters.read("0:24","69C00EB6")[0];
            if(action==36){
                weight=state.parameters.read("1:70")[0];
                float yaw=net.minecraft.util.Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot);
                target=angles(state.parameters.read(model.aim.input()),yaw);
            }
        }
        var tracks=model.sample(action,sparse,time,axes,first,target,weight);
        var clip=sparse?GuardianPoseComposition.frozen(tracks):GuardianPoseComposition.connected(tracks);
        state.frame=new GuardianActionClient.MotionFrame(motion.definition(),clip,new GuardianActionPlayback.Sample(0,life.weight(),true),time);
        state.sparse=sparse;state.elapsed=time;state.weight=life.weight();return state.frame;
    }
}
