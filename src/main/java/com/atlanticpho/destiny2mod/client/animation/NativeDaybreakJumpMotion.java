package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Original row76 controls for explicitly adapted actual MC takeoff direction.
 * A1ACD60E's native writer is not recovered. Its four MC cardinal inputs feed
 * the original speed multiply and independent source filters before the rig. */
final class NativeDaybreakJumpMotion {
    private static final long ITEM=2274196886L;
    private static final List<String> TAGS=List.of("80A8AA4D","80A8AA4C","80A8AA49","80A8AA4E");
    private record Curve(NativeControlClip source,int accepted){}
    private record Input(double clock,float[] velocity,float[] cardinal,float[] weights){}
    private record Pose(float time,long movement,Input input,Map<String,float[]> values){}
    private final NativeAnimationParameters.Program program;
    private final Map<String,Curve> curves=new HashMap<>();
    private final NativeCurrentBodyRig rig;
    private final NativeCurrentBodyAuxiliary auxiliary;
    private final NativeCurrentBodyRetarget retarget;
    private final float[][] rest;
    private final int weaponParent;
    private final float end;
    private final Map<Player,History> histories=new WeakHashMap<>();
    void clear(){histories.clear();}
    private final class History {
        final Object level;final long parent;
        final NativeAnimationParameters parameters=program.newState();
        final SourceSwordPoseCache<Input> inputs=new SourceSwordPoseCache<>();
        final SourceSwordPoseCache<Pose> poses=new SourceSwordPoseCache<>();
        double last=Double.NaN;Input latest;Pose rendered;long consumedFrame=Long.MIN_VALUE;
        History(Player p,long parent){level=p.level();this.parent=parent;}
    }
    NativeDaybreakJumpMotion(JsonObject source){
        end=(source.get("source_frames").getAsInt()-1)*20f/30;
        var definition=source.getAsJsonObject("parameter_program");
        program=NativeAnimationParameters.compileProgram(definition);
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        weaponParent=source.get("weapon_parent").getAsInt();double[] locator=new double[8];
        for(int i=0;i<8;i++)locator[i]=source.getAsJsonArray("weapon_locator").get(i).getAsDouble();
        retarget=new NativeCurrentBodyRetarget(schema,weaponParent,locator);
        for(var entry:source.getAsJsonObject("curves").entrySet()){
            var row=entry.getValue().getAsJsonObject();curves.put(entry.getKey(),new Curve(new NativeControlClip(row),row.get("accepted_controls").getAsInt()));
        }
    }
    private History history(Player p){
        var active=NativeRoamingSuperClient.state(p);
        if(active==null||active.inventoryHash()!=ITEM||!active.consumesWeapons()||p.isRemoved()||!p.isAlive()){histories.remove(p);return null;}
        var h=histories.get(p);if(h==null||h.level!=p.level()||h.parent!=active.castId()){h=new History(p,active.castId());histories.put(p,h);}return h;
    }
    void observe(Player p,float partial){
        var h=history(p);if(h==null)return;partial=SourceSwordPoseCache.partial(partial);long tick=p.level().getGameTime();h.inputs.begin(tick);h.poses.begin(tick);
        if(h.inputs.get(partial)!=null)return;double clock=tick+(double)partial;
        if(!Double.isNaN(h.last)&&clock<=h.last){h.inputs.put(partial,h.latest);return;}
        float dt=Double.isNaN(h.last)?0:(float)((clock-h.last)/20);var v=p.getDeltaMovement();
        float[] velocity=NativeDaybreakAirMotion.physicsVelocity(v.x,v.y,v.z,Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot));
        float[] cardinal=cardinal(velocity);h.parameters.begin(dt,Map.of("A1ACD60E",cardinal),Map.of(5,velocity),Map.of());
        float[] weights={Math.clamp(h.parameters.read("1:37")[0],0,1),
                Math.clamp(h.parameters.read("1:38")[0],0,1),
                Math.clamp(h.parameters.read("1:39")[0],0,1),
                Math.clamp(h.parameters.read("1:40")[0],0,1)};
        h.latest=new Input(clock,velocity,cardinal,weights);h.last=clock;h.inputs.put(partial,h.latest);
    }
    static float[] cardinal(float[] velocity){
        float length=(float)Math.sqrt(velocity[0]*velocity[0]+velocity[1]*velocity[1]);
        if(length==0)return new float[4];float forward=velocity[0]/length,left=velocity[1]/length;
        // Explicit host convention, not a recovered A1ACD60E writer.
        return new float[]{Math.max(0,forward),Math.max(0,-forward),Math.max(0,left),Math.max(0,-left)};
    }
    Map<String,float[]> sample(Player p,float partial,float time){
        observe(p,partial);var h=histories.get(p);if(h==null)return null;
        var motion=GuardianActionClient.airMovementMotion(p);long movement=GuardianActionClient.airMovementInstance(p);
        // The real Warlock second press owns38 (1426/1425). Row76 is an
        // explicitly selected ordinary takeoff base, with no synthetic1/34.
        if(p.onGround()||motion!=null&&motion.definition().action()!=1)return null;
        partial=SourceSwordPoseCache.partial(partial);var input=h.inputs.get(partial);if(input==null)return null;var old=h.poses.get(partial);
        if(old!=null&&old.time()==time&&old.movement()==movement&&old.input()==input){h.rendered=old;h.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();return old.values();}
        var pose=new Pose(time,movement,input,Map.copyOf(sampleInput(input.weights(),time)));h.poses.put(partial,pose);h.rendered=pose;
        h.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();return pose.values();
    }
    Map<String,float[]> sampleInput(float[] weights,float time){
        if(weights.length!=4||!Float.isFinite(time))throw new IllegalArgumentException("Actual jump time/directional weights required");
        float phase=Math.clamp(time/end,0,1);var layers=new ArrayList<NativeControlCompositor.Layer>();
        layers.add(layer(0,"80A8A6DC",1,phase));layers.add(layer(10,"80A8A812",1,phase));
        for(int i=0;i<4;i++)layers.add(layer(27+i,TAGS.get(i),Math.clamp(weights[i],0,1),phase));
        var primary=rig.evaluate(NativeControlCompositor.composeCurrent(rest,layers),new float[]{1,0,0,0},new float[]{1,0,0,0});
        return retarget.map(auxiliary.evaluate(primary,weaponParent),true);
    }
    private NativeControlCompositor.Layer layer(int id,String tag,float weight,float phase){var c=curves.get(tag);return new NativeControlCompositor.Layer(id,weight,List.of(new NativeControlCompositor.Source(c.source().sample(phase,c.accepted()),1)));}
    Map<String,Object> snapshot(Player p){
        var h=histories.get(p);if(h==null||h.rendered==null||h.level!=p.level())return Map.of("pose_consumed",false);
        var pose=h.rendered;var out=new LinkedHashMap<String,Object>();out.put("pose_consumed",true);out.put("actual_paid_parent",h.parent);out.put("source_bank_row",76);
        out.put("actual_movement_instance",pose.movement());out.put("source_clip","80A8A6DC");out.put("source_time_ticks",pose.time());out.put("consumed_frame",h.consumedFrame);
        out.put("actual_source_local_velocity_per_second",pose.input().velocity());out.put("MC_cardinal_property_A1ACD60E",pose.input().cardinal());out.put("original_filtered_weights_1_37_to_40",pose.input().weights());
        out.put("native_A1ACD60E_writer_recovered",false);out.put("original_main_air_scheduler_recovered",false);out.put("MC_selection","ordinary actual ground-to-air rising edge; real second press remains38");out.put("source_control_rig_aux_then_retarget",true);return out;
    }
}
