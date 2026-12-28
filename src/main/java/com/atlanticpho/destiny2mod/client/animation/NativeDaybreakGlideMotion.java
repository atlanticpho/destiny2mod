package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.world.entity.player.Player;

/** Row1425's original sustained directional stack. The actual paid movement
 * action supplies an explicitly adapted normalized clock for64460169. Its
 * native writer is not recovered; the original spline and controls are. */
final class NativeDaybreakGlideMotion {
    private record Curve(NativeControlClip source,int accepted){}
    private record ClockLayer(int id,float weight,Curve curve){}
    private record Layer(int id,Curve curve,int direction,boolean complementary,NativeCurrentBodyPoseSpace sampler){}
    private record Input(double clock,float progress,float weight,List<float[]> directions){}
    private record Pose(float time,long movement,Input input,Map<String,float[]> values){}
    private final NativeAnimationParameters.Program program;private final List<ClockLayer> clockLayers=new ArrayList<>();
    private final List<Layer> layers=new ArrayList<>();private final float durationTicks;
    private final NativeCurrentBodyRig rig;private final NativeCurrentBodyAuxiliary auxiliary;private final NativeCurrentBodyRetarget retarget;
    private final float[][] rest;private final int weaponParent;private final Map<Player,History> histories=new WeakHashMap<>();
    void clear(){histories.clear();}
    private final class History {
        final Object level;final long parent,movement;
        final NativeAnimationParameters parameters=program.newState();
        final SourceSwordPoseCache<Input> inputs=new SourceSwordPoseCache<>();final SourceSwordPoseCache<Pose> poses=new SourceSwordPoseCache<>();
        double last=Double.NaN;Input latest;Pose rendered;long consumedFrame=Long.MIN_VALUE;
        History(Player p,long parent,long movement){level=p.level();this.parent=parent;this.movement=movement;}
    }
    NativeDaybreakGlideMotion(JsonObject source){
        var definitions=source.getAsJsonObject("parameter_program");
        program=NativeAnimationParameters.compileProgram(definitions);
        var schema=source.getAsJsonObject("source_rig");rig=NativeCurrentBodyRig.fromJson(schema);auxiliary=NativeCurrentBodyAuxiliary.fromJson(schema,rig);
        var defaults=schema.getAsJsonArray("rest");rest=new float[defaults.size()][8];for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=defaults.get(i).getAsJsonArray().get(k).getAsFloat();
        weaponParent=source.get("weapon_parent").getAsInt();double[] locator=new double[8];for(int i=0;i<8;i++)locator[i]=source.getAsJsonArray("weapon_locator").get(i).getAsDouble();retarget=new NativeCurrentBodyRetarget(schema,weaponParent,locator);
        var curves=new HashMap<String,Curve>();
        for(var entry:source.getAsJsonObject("curves").entrySet()){var row=entry.getValue().getAsJsonObject();curves.put(entry.getKey(),new Curve(new NativeControlClip(row),row.get("accepted_controls").getAsInt()));}
        durationTicks=curves.get(source.get("primary_clip").getAsString()).source().duration()*20;
        for(var value:source.getAsJsonArray("clock_layers")){
            var row=value.getAsJsonObject();
            clockLayers.add(new ClockLayer(row.get("id").getAsInt(),row.get("weight").getAsFloat(),
                    Objects.requireNonNull(curves.get(row.get("clip").getAsString()))));
        }
        for(var value:source.getAsJsonArray("secondary_layers")){
            var row=value.getAsJsonObject();
            int direction=switch(row.get("vector_parameter").getAsString()){
                case "1:1"->0;case "1:3"->1;case "1:4"->2;
                default->throw new IllegalArgumentException("Unbound sustained glide direction");
            };
            boolean complementary=switch(row.get("weight_parameter").getAsString()){
                case "1:44"->false;case "1:45"->true;
                default->throw new IllegalArgumentException("Unbound sustained glide weight");
            };
            layers.add(new Layer(row.get("layer_id").getAsInt(),Objects.requireNonNull(curves.get(row.get("clip").getAsString())),
                    direction,complementary,new NativeCurrentBodyPoseSpace(row)));
        }
    }
    private void observe(Player p,float partial,long movement,List<float[]> directions){
        var active=NativeRoamingSuperClient.state(p);if(active==null||active.inventoryHash()!=2274196886L||!active.consumesWeapons()||!p.isAlive()||p.isRemoved()){histories.remove(p);return;}
        var motion=GuardianActionClient.airMovementMotion(p);if(motion==null||(motion.definition().action()!=38&&motion.definition().action()!=5))return;
        var h=histories.get(p);if(h==null||h.level!=p.level()||h.parent!=active.castId()||h.movement!=movement){h=new History(p,active.castId(),movement);histories.put(p,h);}
        partial=SourceSwordPoseCache.partial(partial);long tick=p.level().getGameTime();h.inputs.begin(tick);h.poses.begin(tick);if(h.inputs.get(partial)!=null)return;double clock=tick+(double)partial;
        if(!Double.isNaN(h.last)&&clock<=h.last){h.inputs.put(partial,h.latest);return;}
        float dt=Double.isNaN(h.last)?0:(float)((clock-h.last)/20),progress=Math.clamp(motion.elapsedTicks(tick,partial)/motion.duration(),0,1);
        h.parameters.begin(dt,Map.of("64460169",new float[]{progress,progress,progress,progress}),Map.of(),Map.of());
        h.latest=new Input(clock,progress,Math.clamp(h.parameters.read("1:44")[0],0,1),directions);h.last=clock;h.inputs.put(partial,h.latest);
    }
    Map<String,float[]> sample(Player p,float partial,float time,List<float[]> directions){
        long movement=GuardianActionClient.airMovementInstance(p);
        if(movement==0||directions.isEmpty())return null;
        observe(p,partial,movement,directions);
        var h=histories.get(p);if(h==null||h.movement!=movement)return null;
        partial=SourceSwordPoseCache.partial(partial);var input=h.inputs.get(partial);if(input==null)return null;var old=h.poses.get(partial);
        if(old!=null&&old.time()==time&&old.movement()==movement&&old.input()==input){h.rendered=old;h.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();return old.values();}
        var pose=new Pose(time,movement,input,Map.copyOf(sampleInput(input.directions().toArray(float[][]::new),input.weight(),time)));h.poses.put(partial,pose);h.rendered=pose;h.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();return pose.values();
    }
    Map<String,float[]> sampleInput(float[][] directions,float weight,float time){
        if(directions.length!=3||!Float.isFinite(weight)||!Float.isFinite(time))throw new IllegalArgumentException("Actual sustained glide inputs required");
        float phase=Math.clamp(time/durationTicks,0,1);
        var stack=new ArrayList<NativeControlCompositor.Layer>(clockLayers.size()+layers.size());
        for(var layer:clockLayers){
            var c=layer.curve();
            stack.add(new NativeControlCompositor.Layer(layer.id(),layer.weight(),List.of(new NativeControlCompositor.Source(c.source().sample(phase,c.accepted()),1))));
        }
        for(var l:layers){float contribution=l.complementary()?1-weight:weight;if(contribution==0)continue;var direction=directions[l.direction()];var c=l.curve();var selected=l.sampler().sample(direction[0],direction[1]);var sources=new ArrayList<NativeControlCompositor.Source>(selected.size());float end=c.source().duration()*30;
            for(var point:selected)sources.add(new NativeControlCompositor.Source(c.source().sample(point.frame()/end,c.accepted()),point.weight()));
            stack.add(new NativeControlCompositor.Layer(l.id(),contribution,sources));}
        var primary=rig.evaluate(NativeControlCompositor.composeCurrent(rest,stack),new float[]{1,0,0,0},new float[]{1,0,0,0});return retarget.map(auxiliary.evaluate(primary,weaponParent),true);
    }
    Map<String,Object> snapshot(Player p){var h=histories.get(p);if(h==null||h.rendered==null||h.level!=p.level())return Map.of("pose_consumed",false);var pose=h.rendered;var out=new LinkedHashMap<String,Object>();
        out.put("pose_consumed",true);out.put("actual_paid_parent",h.parent);out.put("source_bank_row",1425);out.put("source_clip","80A8A6A6");out.put("source_time_ticks",pose.time());out.put("actual_movement_instance",pose.movement());out.put("consumed_frame",h.consumedFrame);
        out.put("MC_actual_glide_progress_64460169",pose.input().progress());out.put("original_spline_weight_1_44",pose.input().weight());out.put("original_complement_weight_1_45",1-pose.input().weight());out.put("independent_directions_1_1_1_3_1_4",pose.input().directions());out.put("native_64460169_writer_recovered",false);out.put("original_main_air_scheduler_recovered",false);return out;}
}
