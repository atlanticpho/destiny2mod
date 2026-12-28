package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlCompositor;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyAuxiliary;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRetarget;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyRig;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeCurrentBodyPoseSpace;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.world.entity.player.Player;

/** Daybreak row1426's original control-space activation layers. The action's
 * own source phase selects its own named scalar114CDC1E. Its three direction
 * filters remain independent and their controls are composed before the
 * current body rig, original default auxiliary chains and MC retarget. */
final class NativeDaybreakActivationMotion {
    private static final long INVENTORY=2274196886L;
    private static final String PRIMARY="80A8A738";
    private static final float END=70f*20/30;
    private record Curve(NativeControlClip source,int accepted){}
    private record Layer(int id,String clip,String parameter,NativeCurrentBodyPoseSpace sampler){}
    private record Input(double clock,float[] intent,List<float[]> directions){}
    private record Pose(float time,long movement,Input input,float actionWeight,List<List<NativeCurrentBodyPoseSpace.Sample>> selected,Map<String,float[]> values){}
    private final NativeAnimationParameters.Program program;
    private final Map<String,Curve> curves=new HashMap<>();
    private final List<Layer> layers=new ArrayList<>();
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;
    private final int weaponParent;
    private final float[][] rest;
    private final float[] actionValues;
    private final Map<Player,History> histories=new WeakHashMap<>();
    void clear(){histories.clear();}
    private final class History {
        final Object level;final long parent;
        final NativeAnimationParameters parameters=program.newState();
        final SourceSwordPoseCache<Input> inputs=new SourceSwordPoseCache<>();
        final SourceSwordPoseCache<Pose> poses=new SourceSwordPoseCache<>();
        double last=Double.NaN;Input latest;Pose rendered;long consumedFrame=Long.MIN_VALUE,updates,reads;
        History(Player player,long parent){level=player.level();this.parent=parent;}
    }

    NativeDaybreakActivationMotion(JsonObject source){
        var input=source.getAsJsonObject("action_input");
        var scalar=input.getAsJsonArray("values");actionValues=new float[scalar.size()];
        for(int i=0;i<actionValues.length;i++)actionValues[i]=scalar.get(i).getAsFloat();
        var definitions=source.getAsJsonObject("parameter_program");
        program=NativeAnimationParameters.compileProgram(definitions);
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);
        auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        var locator=source.getAsJsonArray("weapon_locator");double[] srt=new double[8];
        for(int i=0;i<8;i++)srt[i]=locator.get(i).getAsDouble();
        weaponParent=source.get("weapon_parent").getAsInt();
        retarget=new NativeCurrentBodyRetarget(schema,weaponParent,srt);
        for(var entry:source.getAsJsonObject("curves").entrySet()){
            var row=entry.getValue().getAsJsonObject();curves.put(entry.getKey(),new Curve(new NativeControlClip(row),row.get("accepted_controls").getAsInt()));
        }
        for(var entry:source.getAsJsonArray("secondary_layers")){
            var row=entry.getAsJsonObject();
            layers.add(new Layer(row.get("layer_id").getAsInt(),row.get("clip").getAsString(),row.get("vector_parameter").getAsString(),new NativeCurrentBodyPoseSpace(row)));
        }
    }

    private History history(Player player){
        var active=NativeRoamingSuperClient.state(player);
        if(active==null||active.inventoryHash()!=INVENTORY||!active.consumesWeapons()||!player.isAlive()||player.isRemoved()){
            histories.remove(player);return null;
        }
        var old=histories.get(player);
        if(old==null||old.level!=player.level()||old.parent!=active.castId()){
            old=new History(player,active.castId());histories.put(player,old);
        }
        return old;
    }

    void observe(Player player,float partial){
        var h=history(player);if(h==null)return;partial=SourceSwordPoseCache.partial(partial);
        long tick=player.level().getGameTime();h.inputs.begin(tick);h.poses.begin(tick);
        if(h.inputs.get(partial)!=null)return;double clock=tick+(double)partial;
        if(!Double.isNaN(h.last)&&clock<=h.last){h.inputs.put(partial,h.latest);return;}
        float dt=Double.isNaN(h.last)?0:(float)((clock-h.last)/20);
        float[] intent={finite(player.zza),finite(player.xxa),0,0};
        h.parameters.begin(dt,Map.of(),Map.of(4,intent),Map.of());var directions=new ArrayList<float[]>();
        for(var layer:layers)directions.add(h.parameters.read(layer.parameter()));
        h.latest=new Input(clock,intent,List.copyOf(directions));h.last=clock;h.updates++;h.inputs.put(partial,h.latest);
    }

    /** Both glide activities read these same three filtered character parameters. */
    List<float[]> directions(Player player,float partial){
        observe(player,partial);
        var history=histories.get(player);
        return history==null?List.of():history.inputs.get(partial).directions();
    }

    Map<String,float[]> sample(Player player,float partial,float sourceTime){
        observe(player,partial);var h=histories.get(player);if(h==null)return null;
        var movement=GuardianActionClient.airMovementMotion(player);long instance=GuardianActionClient.airMovementInstance(player);
        if(movement==null||instance==0||(movement.definition().action()!=38&&movement.definition().action()!=5))return null;
        partial=SourceSwordPoseCache.partial(partial);var input=h.inputs.get(partial);if(input==null)return null;
        var old=h.poses.get(partial);
        if(old!=null&&old.time()==sourceTime&&old.movement()==instance&&old.input()==input){h.rendered=old;h.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();h.reads++;return old.values();}
        var completed=sampleInput(input.directions().toArray(float[][]::new),sourceTime);
        var pose=new Pose(sourceTime,instance,input,completed.actionWeight(),completed.selected(),completed.values());h.poses.put(partial,pose);h.rendered=pose;
        h.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();h.reads++;return pose.values();
    }
    record Completed(float actionWeight,List<List<NativeCurrentBodyPoseSpace.Sample>> selected,float[][] controls,double[][] primary,Map<String,float[]> values){}
    /** Same production composition with explicit finite source inputs. Does
     * not observe player state, manufacture an activity or publish a pose. */
    Completed sampleInput(float[][] directions,float sourceTime){
        if(directions.length!=3||!Float.isFinite(sourceTime))throw new IllegalArgumentException("Invalid actual activation inputs");
        float phase=Math.clamp(sourceTime/END,0,1),weight=actionWeight(phase);var selected=new ArrayList<List<NativeCurrentBodyPoseSpace.Sample>>();
        var stack=new ArrayList<NativeControlCompositor.Layer>();
        stack.add(layer(0,PRIMARY,1,phase));stack.add(layer(5,"80A8A6A8",1,phase));stack.add(layer(10,"80A8A812",1,phase));
        for(int i=0;weight!=0&&i<layers.size();i++){
            var l=layers.get(i);float[] direction=directions[i];var samples=l.sampler().sample(finite(direction[0]),finite(direction[1]));selected.add(samples);
            var c=curves.get(l.clip());var sources=new ArrayList<NativeControlCompositor.Source>(samples.size());
            float end=c.source().duration()*30;
            for(var point:samples)sources.add(new NativeControlCompositor.Source(c.source().sample(point.frame()/end,c.accepted()),point.weight()));
            stack.add(new NativeControlCompositor.Layer(l.id(),weight,sources));
        }
        float[][] controls=NativeControlCompositor.composeCurrent(rest,stack);
        double[][] primary=rig.evaluate(controls,new float[]{1,0,0,0},new float[]{1,0,0,0});
        var values=Map.copyOf(retarget.map(auxiliary.evaluate(primary,weaponParent),true));
        return new Completed(weight,List.copyOf(selected),controls,primary,values);
    }

    private NativeControlCompositor.Layer layer(int id,String tag,float weight,float phase){
        var curve=curves.get(tag);return new NativeControlCompositor.Layer(id,weight,List.of(new NativeControlCompositor.Source(curve.source().sample(phase,curve.accepted()),1)));
    }
    float actionWeight(float phase){
        // The named scalar uses frame COUNT, unlike the skeletal frame-1 time.
        float frame=Math.clamp(phase,0,1)*actionValues.length;int a=Math.min((int)frame,actionValues.length-1),b=Math.min(a+1,actionValues.length-1);
        return Math.clamp(actionValues[a]+(actionValues[b]-actionValues[a])*(frame-a),0,1);
    }
    Map<String,Object> snapshot(Player player){
        var h=histories.get(player);if(h==null||h.level!=player.level()||h.rendered==null)return Map.of("pose_consumed",false);
        var p=h.rendered;var result=new LinkedHashMap<String,Object>();result.put("pose_consumed",true);result.put("actual_paid_parent",h.parent);
        result.put("level_identity",System.identityHashCode(h.level));result.put("consumed_frame",h.consumedFrame);result.put("movement_instance",p.movement());
        result.put("source_bank_row",1426);result.put("source_clip",PRIMARY);result.put("source_time_ticks",p.time());result.put("selected_action_curve_0_27",p.actionWeight());
        result.put("pose_input_clock",p.input().clock());result.put("independent_directions_1_1_1_3_1_4",p.input().directions().stream().map(v->List.of(v[0],v[1],v[2],v[3])).toList());
        result.put("direction_samples",p.selected());result.put("source_control_rig_aux_then_retarget",true);result.put("pose_reads",h.reads);result.put("input_updates",h.updates);
        result.put("input_binding","MC_adapter_actual_movement_intent_and_actual_selected_glide_activation_elapsed");result.put("original_main_air_scheduler_recovered",false);return result;
    }
    private static float finite(float v){if(!Float.isFinite(v))throw new IllegalArgumentException("Nonfinite original activation input");return v;}
}
