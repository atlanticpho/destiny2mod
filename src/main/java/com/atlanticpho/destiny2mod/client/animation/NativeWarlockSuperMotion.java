package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeWarlockSuperMovement;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.mobility.EmotePose;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.Player;

/** Own Daybreak category and completed source wrist pair. Shared ground/air
 * caches remain the one consumer for skin, armor and the current sword pose. */
public final class NativeWarlockSuperMotion {
    public static boolean completedAction(int action){return com.atlanticpho.destiny2mod.ability.NativeDaybreakActions.isFire(action)
        ||com.atlanticpho.destiny2mod.ability.NativeDaybreakEquipmentActions.action(action);}
    private record Completed(Object level,GuardianMotionClips.Clip source,float time,float weight,
                             GuardianActionClient.MotionFrame frame) {}
    private static final Map<Player,Completed> ACTIONS=new WeakHashMap<>();
    private record ActionSamples(Object level,long tick,long renderFrame,List<Completed> values) {}
    private static final Map<Player,ActionSamples> ACTION_SAMPLES=new WeakHashMap<>();
    private static final class Movement {
        final Object level;
        final NativeDaybreakLandingClock landing=new NativeDaybreakLandingClock();
        long consumedFrame=Long.MIN_VALUE;float consumedTime=Float.NaN;
        Movement(Player player){level=player.level();}
    }
    private static final Map<Player,Movement> MOVEMENT=new WeakHashMap<>();
    private static NativeGuardianAimMotion aim;
    private static NativeDaybreakAirMotion air;
    private static NativeDaybreakActivationMotion activation;
    private static NativeDaybreakJumpMotion jump;
    private static NativeDaybreakGlideMotion glide;
    static void resources(NativeGuardianAimMotion preparedAim,NativeDaybreakAirMotion preparedAir,
            NativeDaybreakActivationMotion preparedActivation,NativeDaybreakJumpMotion preparedJump,NativeDaybreakGlideMotion preparedGlide){
        clear();aim=preparedAim;air=preparedAir;activation=preparedActivation;jump=preparedJump;glide=preparedGlide;
    }
    static void observeAim(Player player,float partial){
        var state=NativeRoamingSuperClient.state(player);
        if(aim!=null)aim.observe(player,partial);
        if(air!=null)air.observe(player,partial);
        if(activation!=null)activation.observe(player,partial);
        if(state==null||state.inventoryHash()!=NativeWarlockSuperMovement.DAYBREAK||!state.consumesWeapons()
            ||!player.isAlive()||player.isRemoved()){MOVEMENT.remove(player);return;}
        var movement=MOVEMENT.get(player);
        if(movement==null||movement.level!=player.level()){movement=new Movement(player);MOVEMENT.put(player,movement);}
        movement.landing.observe(player.level().getGameTime(),state.castId(),player.onGround(),player.fallDistance,
            (float)player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE));
    }
    /** The actual native land_hard choice, consumed once at its original rate.
     * Caller still owns support fitting and the shared skin/armor/prop cache. */
    static GuardianMotionClips.Clip landing(Player player,float partial,GuardianMotionClips.Clip base){
        var active=NativeRoamingSuperClient.state(player);var movement=MOVEMENT.get(player);
        if(active==null||active.inventoryHash()!=NativeWarlockSuperMovement.DAYBREAK||movement==null
            ||movement.level!=player.level()||!player.onGround())return base;
        var profile=NativeGuardianAirAssets.get("daybreak");
        var source=profile==null?null:profile.action("land_hard");if(source==null)return base;
        float time=movement.landing.time(active.castId(),player.level().getGameTime()+(double)SourceSwordPoseCache.partial(partial),source.end());
        if(!Float.isFinite(time))return base;
        var clip=GuardianMotionClips.get(source.clip());
        if(clip==null||!clip.localRig()||!clip.tracks().containsKey("weapon.wrist_source_contract"))return base;
        movement.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();movement.consumedTime=time;
        return GuardianPoseComposition.connected(NativeGuardianBodySockets.snapshot(source.clip(),clip,time));
    }
    public static Map<String,Object> movementSnapshot(Player player){
        var movement=MOVEMENT.get(player);if(movement==null||movement.level!=player.level())return Map.of();
        var result=new java.util.LinkedHashMap<String,Object>(Map.of("actual_paid_parent",movement.landing.parent(),"landed_tick",movement.landing.landed(),
            "source_clip","80A8AD46","source_bank_row",429,"source_action","land_hard",
            "consumed_frame",movement.consumedFrame,
            "trigger_origin","MC_adapter_actual_ground_edge_and_safe_fall_distance"));
        if(Float.isFinite(movement.consumedTime))result.put("consumed_time",movement.consumedTime);
        if(air!=null)result.put("air_motion",air.snapshot(player));
        if(activation!=null)result.put("glide_activation",activation.snapshot(player));
        if(jump!=null)result.put("double_jump",jump.snapshot(player));
        if(glide!=null)result.put("sustained_glide",glide.snapshot(player));
        return result;
    }
    static Map<String,float[]> dynamicCycle(Player player,float partial,String clip,float time){
        if(clip.equals("warlock/daybreak_row_1425")){
            return glide.sample(player,partial,time,activation.directions(player,partial));
        }
        if(clip.equals("warlock/daybreak_row_76")){
            return jump.sample(player,partial,time);
        }
        if(clip.equals("warlock/daybreak_row_1426")){
            return activation.sample(player,partial,time);
        }
        if(clip.equals("warlock/daybreak_row_1428")){
            return air.sample(player,partial,time);
        }
        if(!clip.equals("warlock/daybreak_row_1458"))return null;
        return aim.sample(player,partial,time);
    }
    static Map<String,Object> aimSnapshot(Player player){
        return aim==null?Map.of("input_observed",false):aim.snapshot(player);
    }
    public static String context(Player player){
        var state=NativeRoamingSuperClient.state(player);
        return state!=null&&state.inventoryHash()==NativeWarlockSuperMovement.DAYBREAK
            &&NativeGuardianGroundAssets.get("daybreak")!=null?"daybreak":null;
    }
    static JsonArray profiles(ResourceManager manager,String kind)throws IOException{
        var location=ResourceLocation.parse("destiny2mod:warlock/daybreak_"+kind+"_profiles.json");
        var resource=manager.getResource(location);
        if(resource.isEmpty())return new JsonArray();
        try(var reader=resource.get().openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            return root.getAsJsonArray("profiles");
        }
    }
    public static GuardianActionClient.MotionFrame fullBody(Player player,GuardianActionClient.MotionFrame frame){
        if(!frame.sample().active()||!completedAction(frame.definition().action()))return frame;
        var sample=frame.sample();long tick=player.level().getGameTime();
        long renderFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        var samples=ACTION_SAMPLES.get(player);
        if(samples==null||samples.level()!=player.level()||samples.tick()!=tick||samples.renderFrame()!=renderFrame){
            samples=new ActionSamples(player.level(),tick,renderFrame,new ArrayList<>());ACTION_SAMPLES.put(player,samples);
        }
        // Activity queries at partial zero must not evict an already consumed render pose.
        for(var old:samples.values())if(old.source()==frame.clip()&&old.frame().definition().equals(frame.definition())
            &&old.time()==sample.time()&&old.weight()==sample.weight()){
            ACTIONS.put(player,old);return old.frame();
        }
        var pose=EmotePose.sample(frame.clip(),sample.time(),1);
        var values=GuardianPoseComposition.snapshot(pose,0);
        if(NativeSuperWristConstraint.fit(values,
            com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry.palmPixels(player,false),
            com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry.palmPixels(player,true)))
            pose=GuardianPoseComposition.frozen(values);
        if(sample.weight()<1)pose=EmotePose.sample(pose,0,sample.weight());
        var result=new GuardianActionClient.MotionFrame(frame.definition(),pose,new GuardianActionPlayback.Sample(sample.time(),1,true));
        var completed=new Completed(player.level(),frame.clip(),sample.time(),sample.weight(),result);
        samples.values().add(completed);ACTIONS.put(player,completed);return result;
    }
    public static EmoteClient.Sample presentation(Player player,float partial){
        var motion=GuardianActionClient.motion(player);
        if(motion==null||!completedAction(motion.definition().action()))return null;
        var frame=GuardianActionClient.motionFrame(player,partial);
        return frame==null?null:new EmoteClient.Sample(frame.clip(),frame.sample().time(),frame.sample().weight());
    }
    static void clear(){
        ACTIONS.clear();ACTION_SAMPLES.clear();MOVEMENT.clear();
        if(aim!=null)aim.clear();if(air!=null)air.clear();if(activation!=null)activation.clear();if(jump!=null)jump.clear();if(glide!=null)glide.clear();
    }
    private NativeWarlockSuperMotion(){}
}
