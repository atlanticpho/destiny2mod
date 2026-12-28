package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions;
import com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.google.gson.JsonObject;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Golden's own layer47 and grip contacts. Source ADS expressions and samples
 * feed the existing MC body-delta/two-segment adapter, independently of the
 * hidden inventory gun. The separate original sprint grid remains its owner. */
final class NativeHunterGoldenMotion {
    private static final String[] LOCATORS={"weapon.position","weapon.left_wrist_position"};
    private static final String[] HANDS={"leftHand.rotation","rightHand.rotation"};
    private static final float RAD=(float)(Math.PI/180);
    private static final Map<Player,State> STATES=new WeakHashMap<>();
    private static NativeAnimationParameters.Program program;
    private static NativeAnimationLayerClock.Spec clock;
    private static GuardianMotionClips.Clip clip,reference;
    private static Map<GuardianMotionClips.Clip,GuardianMotionClips.Clip> actionReferences;
    private static float end;
    private static final class State {
        final Object level;final long cast;final NativeAnimationParameters parameters;
        final Map<GuardianMotionClips.Clip,GuardianMotionClips.Clip> poses=new WeakHashMap<>();
        double updated=Double.NaN;float time,weight;
        State(Player player,long cast){level=player.level();this.cast=cast;parameters=program.newState();}
    }
    static void clear(){STATES.clear();NativeHunterGoldenLookMotion.clear();}
    /** Only these three original additive actions were exported over standing36.
     * Their reference is the initialization pose, not an absolute replacement
     * for the current Golden locomotion/ADS body. */
    static GuardianMotionClips.Clip actionDelta(GuardianMotionClips.Clip base,
            GuardianMotionClips.Clip action,float time,float weight){
        // Each actual selected body cycle already consumed this accepted
        // sparse source action before rig/auxiliary evaluation. Never add the
        // old completed-MC delta on top of that same source result.
        var applied=base.sample(NativeHunterGoldenLookMotion.ACTION_CONTRACT,0);
        if(applied!=null&&Float.compare(applied[1],time)==0&&Float.compare(applied[2],weight)==0)
            if((applied[0]==186&&action==GuardianMotionClips.get("native_245114_priority_action_dca2827a_adb5"))
                    ||(applied[0]==187&&action==GuardianMotionClips.get("native_245114_priority_action_425966ed_ad56"))
                    ||(applied[0]==188&&action==GuardianMotionClips.get("native_245114_priority_action_f38df485_ada9")))return base;
        var origin=actionReferences.get(action);
        return origin==null?null:additive(base,action,origin,time,weight);
    }
    record Resources(NativeAnimationParameters.Program program,NativeAnimationLayerClock.Spec clock,float end,String clip,String reference){}
    static Resources prepare(JsonObject root){
        var clock=NativeAnimationLayerClock.Spec.read(root.getAsJsonObject("clock"));float end=root.get("end_ticks").getAsFloat();
        var program=NativeAnimationParameters.compileProgram(root.getAsJsonObject("parameter_program"));
        return new Resources(program,clock,end,root.get("clip").getAsString(),root.get("reference").getAsString());
    }
    static void resources(Resources prepared){
        clear();program=prepared.program();clock=prepared.clock();end=prepared.end();
        clip=GuardianMotionClips.get(prepared.clip());reference=GuardianMotionClips.get(prepared.reference());
        var refs=new IdentityHashMap<GuardianMotionClips.Clip,GuardianMotionClips.Clip>();
        for(String suffix:new String[]{"dca2827a_adb5","425966ed_ad56","f38df485_ada9"}){
            String name="native_245114_priority_action_"+suffix;
            var selected=GuardianMotionClips.get(name);var origin=GuardianMotionClips.get(name+"_reference");
            refs.put(selected,origin);
        }
        actionReferences=refs;
    }
    static GuardianMotionClips.Clip aim(Player player,GuardianMotionClips.Clip base,float partial){
        // The current-body source stack already consumed its own layer47
        // before the rig and auxiliary solve; do not add a second ADS delta.
        if(base.tracks().containsKey(NativeHunterGoldenLookMotion.CONTRACT))return base;
        var active=NativeRoamingSuperClient.state(player);
        if(active==null||!NativeHunterGoldenActions.owns(active.inventoryHash())){STATES.remove(player);return base;}

        var state=STATES.get(player);
        if(state==null||state.level!=player.level()||state.cast!=active.castId()){
            state=new State(player,active.castId());STATES.put(player,state);
        }
        partial=NativeGuardianViewInput.partial(partial);
        double now=player.level().getGameTime()+(double)partial;
        if(Double.isNaN(state.updated)||now>state.updated){
            float dt=Double.isNaN(state.updated)?0:(float)((now-state.updated)/20);
            float yaw=Mth.wrapDegrees(NativeGuardianViewInput.yaw(player,partial)-NativeGuardianViewInput.bodyYaw(player,partial))*RAD;
            float pitch=-NativeGuardianViewInput.pitch(player,partial)*RAD;
            state.parameters.begin(dt,Map.of("43A361CE",NativeAnimationParameters.scalar(NativeHunterGoldenAim.aiming(player)?1:0)),
                Map.of(10,new float[]{yaw,pitch,0,0}),Map.of());
            state.time=NativeAnimationLayerClock.advance(clock,0,end,0,true,Math.clamp(state.parameters.read("1:19")[0],0,1));
            state.weight=Math.clamp(state.parameters.read("1:15")[0],0,1);state.updated=now;state.poses.clear();
        }
        // Its selected sprint source has no layer47: ADC2 owns that pose.
        if(state.weight<=0||player.isSprinting()&&!player.isCrouching())return base;
        var cached=state.poses.get(base);if(cached!=null)return cached;
        if(state.poses.containsValue(base))return base;
        var result=additive(base,clip,reference,state.time,state.weight,false);state.poses.put(base,result);return result;
    }
    /** Retargeted source deltas, including the two source wrist positions in
     * their actual forearm bases. This is shared only by Golden ADS/actions. */
    static GuardianMotionClips.Clip additive(GuardianMotionClips.Clip base,GuardianMotionClips.Clip target,
            GuardianMotionClips.Clip originClip,float time,float weight){
        return additive(base,target,originClip,time,weight,true);
    }
    private static GuardianMotionClips.Clip additive(GuardianMotionClips.Clip base,GuardianMotionClips.Clip target,
            GuardianMotionClips.Clip originClip,float time,float weight,boolean retainSourceHands){
        if(weight<=0)return base;
        var result=GuardianPoseComposition.weaponDelta(base,target,originClip,time,weight,false);
        var values=GuardianPoseComposition.snapshot(result,0);
        // These two tracks are source lengths in the right forearm frame.
        // Map their actual source displacement through the current forearm,
        // then express it in the composed one; never add a camera offset.
        var row=new float[3];
        var oldArm=forearm(base,0,row);var sourceArm=forearm(originClip,0,row);var aimArm=forearm(target,time,row);
        var outArm=forearm(result,0,row).invert();
        var mapping=sourceArm.invert(new Quaternionf());oldArm.mul(mapping,mapping);
        var sourceDelta=new Vector3f();var world=new Vector3f();
        for(String key:LOCATORS){
            aimArm.transform(sourceDelta.set(target.sample(key,time,row)));
            sourceDelta.sub(sourceArm.transform(world.set(originClip.sample(key,0,row))));
            oldArm.transform(world.set(base.sample(key,0,row))).add(mapping.transform(sourceDelta).mul(weight));
            outArm.transform(world);values.put(key,new float[]{world.x,world.y,world.z});
        }
        // Missing additive Hand tracks leave the existing source semantic
        // channel untouched. READY's independently completed Hand samples have
        // no reference track; retain those same actual samples as before.
        if(retainSourceHands)for(String key:HANDS){
            if(target.tracks().containsKey(key)&&originClip.tracks().containsKey(key))continue;
            var value=target.sample(key,time);if(value==null)value=base.sample(key,0);
            if(value==null)values.remove(key);else values.put(key,value);
        }
        return GuardianPoseComposition.frozen(values);
    }
    private static Quaternionf rotation(float[] v){
        return new Quaternionf().rotationZYX(v[2]*RAD,v[1]*RAD,v[0]*RAD);
    }
    private static Quaternionf forearm(GuardianMotionClips.Clip clip,float time,float[] row){
        return rotation(clip.sample("rightArm.rotation",time,row)).mul(rotation(clip.sample("rightArm.joint_rotation",time,row)));
    }
    private NativeHunterGoldenMotion(){}
}
