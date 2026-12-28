package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions;
import com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRetarget;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeHunterGoldenBodyControls;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;

/** Real selected TP cycles enter Golden's original look controls, current
 * body rig, default auxiliary jobs and the existing two-segment MC mapper.
 * Native actor controller transition weights remain a separate input boundary;
 * the current MC owned-cycle publishes their fully active endpoint. */
final class NativeHunterGoldenLookMotion {
    static final String CONTRACT="weapon.golden_look_contract";
    static final String ACTION_CONTRACT="weapon.golden_action_contract";
    private static final Map<Player,History> HISTORIES=new WeakHashMap<>();
    private static NativeHunterGoldenBodyControls controls;
    private static NativeCurrentBodyAuxiliary auxiliary;
    private static NativeCurrentBodyRetarget mapper;
    private static NativeAnimationParameters.Program program;
    private record Action(String clip,int id,long instance,float time,float weight) {}
    private record Key(String clip,float time,Input input,Action action,float sprintCoordinate) {}
    private record Input(double clock,float adsPhase,float adsWeight,float yaw,float pitch,float[] direction) {}
    private record Pose(NativeHunterGoldenBodyControls.Sample source,Map<String,float[]> values) {}
    private static final class History {
        final Object level;final long cast;
        final NativeAnimationParameters parameters;
        final SourceSwordPoseCache<Input> inputs=new SourceSwordPoseCache<>();
        final Map<Key,Pose> poses=new HashMap<>();
        double newest=Double.NaN;Input latest,consumed;NativeHunterGoldenBodyControls.Sample source;
        String selectedClip;float selectedTime;long consumedFrame;
        Action action;float sprintCoordinate=Float.NaN;
        History(Player player,long cast){level=player.level();this.cast=cast;parameters=program.newState();}
    }
    static void clear(){HISTORIES.clear();}
    record Resources(NativeHunterGoldenBodyControls controls,NativeCurrentBodyAuxiliary auxiliary,
                     NativeCurrentBodyRetarget mapper,NativeAnimationParameters.Program program){}
    static Resources prepare(com.google.gson.JsonObject root){
        var owned=new NativeHunterGoldenBodyControls(root);
        var schema=root.getAsJsonObject("rig");
        var jobs=NativeCurrentBodyAuxiliary.fromJson(schema,owned.rig());
        var target=new NativeCurrentBodyRetarget(schema,owned.weaponParent(),owned.locator());
        var parameters=NativeAnimationParameters.compileProgram(root.getAsJsonObject("parameter_program"));
        return new Resources(owned,jobs,target,parameters);
    }
    static void resources(Resources prepared){clear();controls=prepared.controls();auxiliary=prepared.auxiliary();mapper=prepared.mapper();program=prepared.program();}
    static Map<String,float[]> cycle(Player player,float partial,String clip,float time){
        var presentation=NativeGuardianSuperMotion.goldenPresentation(player,partial);
        if(presentation==null||!NativeHunterGoldenActions.owns(presentation.inventoryHash())){
            HISTORIES.remove(player);return null;
        }
        String prefix="super_layered/solar_"+presentation.inventoryHash()+"_row_";
        if(!clip.startsWith(prefix)||!Float.isFinite(time))return null;
        int bank;try{bank=Integer.parseInt(clip.substring(prefix.length()));}catch(NumberFormatException error){return null;}
        if(!controls.supports(bank))return null;
        partial=NativeGuardianViewInput.partial(partial);long tick=player.level().getGameTime();
        var history=HISTORIES.get(player);
        if(history==null||history.level!=player.level()||history.cast!=presentation.castId()){
            history=new History(player,presentation.castId());HISTORIES.put(player,history);
        }
        history.inputs.begin(tick);Input input=history.inputs.get(partial);
        if(input==null){
            double now=tick+(double)partial;
            if(history.latest!=null&&now<=history.newest)input=history.latest;
            else {
                float dt=Double.isNaN(history.newest)?0:(float)((now-history.newest)/20);
                var view=NativeGuardianViewInput.view(player,partial);
                // All four admitted Golden ground profiles have no turn
                // cycles. GroundPose.facingYaw therefore publishes this view
                // yaw to the actual body renderer, independently of vanilla
                // yBodyRot's lag. Calling facingYaw here would recurse base().
                double body=Math.toRadians(NativeGuardianViewInput.facingYaw(player,partial));
                // Native +X is forward, +Y left, +Z up. Derive actual
                // body-relative direction from vectors instead of appending a
                // pitch/yaw quaternion to an already completed MC arm.
                double forward=Math.cos(body)*view.z-Math.sin(body)*view.x;
                double left=Math.cos(body)*view.x+Math.sin(body)*view.z;
                float yaw=(float)Math.atan2(left,forward),pitch=(float)Math.atan2(view.y,Math.hypot(forward,left));
                float[] direction={(float)forward,(float)left,(float)view.y,0};
                history.parameters.begin(dt,Map.of("43A361CE",NativeAnimationParameters.scalar(NativeHunterGoldenAim.aiming(player)?1:0)),
                    Map.of(10,new float[]{yaw,pitch,0,0}),Map.of());
                input=new Input(now,Math.clamp(history.parameters.read("1:19")[0],0,1),
                    Math.clamp(history.parameters.read("1:15")[0],0,1),yaw,pitch,direction);
                history.latest=input;history.newest=now;history.poses.clear();
            }
            history.inputs.put(partial,input);
        }
        float sprintCoordinate=Float.NaN;
        if(bank==1492){
            // GroundPose.observeAim already advanced the original 1:60/1:61
            // producer for this actual view clock. Read that committed input;
            // do not integrate a second filter or reuse a different cast.
            var observed=NativeGuardianSuperMotion.goldenAimInput(player,presentation.inventoryHash());
            if(observed==null||Math.abs(observed.clock()-input.clock())>1e-5)return null;
            sprintCoordinate=observed.coordinate();if(!Float.isFinite(sprintCoordinate))return null;
        }
        Action action=null;var motion=com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(player);
        if(motion!=null&&motion.definition().upperBodyOnly()&&controls.supportsAction(motion.definition().clip())){
            var sampled=motion.sample(tick,partial,com.atlanticpho.destiny2mod.client.SuperClient.active(player));
            if(sampled.active())action=new Action(motion.definition().clip(),motion.definition().action(),com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player),sampled.time(),sampled.weight());
        }
        Key key=new Key(clip,time,input,action,sprintCoordinate);var cached=history.poses.get(key);
        if(cached==null){
            var source=controls.sample(bank,time,input.adsPhase,input.adsWeight,input.yaw,input.pitch,sprintCoordinate);
            if(action!=null)source=controls.action(source,action.clip(),action.time(),action.weight());
            var primary=controls.rig().evaluate(source.controls(),input.direction,input.direction);
            var completed=auxiliary.evaluate(primary,controls.weaponParent());
            var values=mapper.map(completed,true);
            if(action!=null)values.put(ACTION_CONTRACT,new float[]{action.id(),action.time(),action.weight()});
            values.put(CONTRACT,new float[]{1,bank,1});cached=new Pose(source,Map.copyOf(values));history.poses.put(key,cached);
        }
        history.consumed=input;history.source=cached.source;history.selectedClip=clip;history.selectedTime=time;
        history.action=action;
        history.sprintCoordinate=sprintCoordinate;
        history.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        return cached.values;
    }
    /** Read-only evidence from the real dynamicCycle result; never samples or
     * advances either the parameter filter or the selected action clock. */
    static Map<String,Object> snapshot(Player player){
        var history=HISTORIES.get(player);if(history==null||history.consumed==null)return Map.of("consumed",false);
        var presentation=NativeGuardianSuperMotion.goldenPresentation(player,Float.NaN);
        if(presentation==null||history.level!=player.level()||history.cast!=presentation.castId()
                ||!NativeHunterGoldenActions.owns(presentation.inventoryHash()))return Map.of("consumed",false);
        var input=history.consumed;var source=history.source;var out=new LinkedHashMap<String,Object>();
        out.put("consumed",true);out.put("level_identity",System.identityHashCode(history.level));out.put("cast_id",history.cast);
        out.put("frame",history.consumedFrame);out.put("clip",history.selectedClip);out.put("time_ticks",history.selectedTime);
        out.put("bank",source.bank());out.put("source_frame",source.sourceFrame());out.put("source_layers",source.layerIds());
        out.put("input_clock",input.clock);out.put("yaw_radians",input.yaw);out.put("pitch_radians",input.pitch);
        out.put("source_direction",List.of(input.direction[0],input.direction[1],input.direction[2],input.direction[3]));
        out.put("ADS_parameter_1_19",input.adsPhase);out.put("ADS_parameter_1_15",input.adsWeight);
        out.put("ADS_layer_time_ticks",source.adsPhase()*controls.adsEndTicks());out.put("ADS_layer_end_ticks",controls.adsEndTicks());
        out.put("ADS_layer_weight",source.adsWeight());out.put("ADS_layer_present",source.layerIds().contains(47));
        out.put("ADS_layer_time_expression","clamp(1:19,0,1) * original_80A8A724_duration_ticks");
        out.put("normal_look_controller_MC_endpoint",1);out.put("native_actor_controller_transitions_recovered",false);
        out.put("actual_cast_matches_history",true);
        out.put("original_control_rig_auxiliary_before_MC_mapping",true);
        if(Float.isFinite(history.sprintCoordinate))out.put("sprint_original_1_61_coordinate",history.sprintCoordinate);
        if(history.action!=null){var action=history.action;out.put("independent_action",Map.of("action",action.id(),"instance",action.instance(),"clip",action.clip(),"time_ticks",action.time(),"weight",action.weight(),"source_composition_mode",1,"before_primary_and_auxiliary",true));}
        return out;
    }
    private NativeHunterGoldenLookMotion(){}
}
