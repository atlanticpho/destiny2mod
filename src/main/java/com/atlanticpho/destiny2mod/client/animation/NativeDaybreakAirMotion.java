package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Daybreak's actual row1428 secondary layer. The host supplies MC movement
 * intent and physical velocity to the original parameter graph. Stored knots
 * include the original compositor/rig/auxiliary solver; interpolation between
 * those completed outputs is an explicit MC adapter, not live D2 simulation. */
final class NativeDaybreakAirMotion {
    private static final long INVENTORY=2274196886L;
    private final NativeAnimationParameters.Program program;
    private final float[] times,weights,data;
    private final float[][] points;
    private final int[][] triangles;
    private final List<String> channels;
    private final String payloadHash;
    private final Map<Player,History> histories=new WeakHashMap<>();
    private record Input(double clock,float[] intent,float[] velocity,float[] direction,float rawStrength,float strength,float rootYaw){}
    private record Source(int frame,float weight){}
    private record Pose(float time,Input input,List<Source> sources,Map<String,float[]> values){}
    private final class History {
        final Object level;final long cast;
        final NativeAnimationParameters parameters=program.newState();
        final SourceSwordPoseCache<Input> inputs=new SourceSwordPoseCache<>();
        final SourceSwordPoseCache<Pose> poses=new SourceSwordPoseCache<>();
        double last=Double.NaN;Input latest;Pose rendered;long updates,reads,consumedFrame=Long.MIN_VALUE;
        History(Player player,long cast){level=player.level();this.cast=cast;}
    }

    void clear(){histories.clear();}
    NativeDaybreakAirMotion(JsonObject row,net.minecraft.server.packs.resources.ResourceManager resources)throws IOException {
        times=axis(row,"time_ticks");weights=axis(row,"weight_coordinates");
        var coordinates=row.getAsJsonArray("source_points");var faces=row.getAsJsonArray("source_triangles");
        points=new float[coordinates.size()][2];triangles=new int[faces.size()][3];
        for(int i=0;i<points.length;i++){
            var point=coordinates.get(i).getAsJsonArray();
            for(int k=0;k<2;k++)points[i][k]=point.get(k).getAsFloat();
        }
        for(int i=0;i<triangles.length;i++){
            var face=faces.get(i).getAsJsonArray();
            for(int k=0;k<3;k++)triangles[i][k]=face.get(k).getAsInt();
        }
        channels=new ArrayList<>();row.getAsJsonArray("channels").forEach(value->channels.add(value.getAsString()));
        program=NativeAnimationParameters.compileProgram(row.getAsJsonObject("parameter_program"));
        payloadHash=row.get("sha256").getAsString();
        int count=times.length*weights.length*points.length*channels.size()*3;
        data=new float[count];
        NativeGuardianAimMotion.readGrid(resources,row.get("resource").getAsString(),data);
    }
    private static float[] axis(JsonObject row,String key){
        var values=row.getAsJsonArray(key);float[] out=new float[values.size()];
        for(int i=0;i<out.length;i++)out[i]=values.get(i).getAsFloat();
        return out;
    }
    private History history(Player player){
        var active=NativeRoamingSuperClient.state(player);
        if(active==null||active.inventoryHash()!=INVENTORY||!active.consumesWeapons()||!player.isAlive()||player.isRemoved()){
            histories.remove(player);return null;
        }
        var history=histories.get(player);
        if(history==null||history.level!=player.level()||history.cast!=active.castId()){
            history=new History(player,active.castId());histories.put(player,history);
        }
        return history;
    }
    void observe(Player player,float partial){
        var history=history(player);if(history==null)return;
        partial=SourceSwordPoseCache.partial(partial);long tick=player.level().getGameTime();
        history.inputs.begin(tick);history.poses.begin(tick);if(history.inputs.get(partial)!=null)return;
        double clock=tick+(double)partial;
        // A later render can precede an activity query at partial0. That query
        // reuses the same observed input, never integrates the filter backward.
        if(!Double.isNaN(history.last)&&clock<=history.last){history.inputs.put(partial,history.latest);return;}
        float dt=Double.isNaN(history.last)?0:(float)((clock-history.last)/20);
        float rootYaw=Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot);
        var motion=player.getDeltaMovement();
        // Native engine5 returns inverse-root-rotated physics velocity in
        // source z-up space. MC blocks/tick become blocks/second exactly once.
        float[] velocity=physicsVelocity(motion.x,motion.y,motion.z,rootYaw);
        // The original engine4 reader reaches the character input packet.
        // MC forward/left intent is the explicit host binding, not D2 state.
        float[] intent={player.zza,player.xxa,0,0};
        if(!finite(velocity)||!finite(intent)){histories.remove(player);return;}
        history.parameters.begin(dt,Map.of(),Map.of(4,intent,5,velocity),Map.of());
        float[] direction=history.parameters.read("1:1");float rawStrength=history.parameters.read("1:42")[0],strength=Math.clamp(rawStrength,0,1);
        history.latest=new Input(clock,intent,velocity,direction,rawStrength,strength,rootYaw);history.last=clock;history.updates++;
        history.inputs.put(partial,history.latest);
    }
    static float[] physicsVelocity(double x,double y,double z,float rootYaw){
        double yaw=Math.toRadians(rootYaw),sin=Math.sin(yaw),cos=Math.cos(yaw);
        return new float[]{(float)((-sin*x+cos*z)*20),(float)((cos*x+sin*z)*20),(float)(y*20),0};
    }
    private static boolean finite(float[] vector){for(float value:vector)if(!Float.isFinite(value))return false;return true;}
    Map<String,float[]> sample(Player player,float partial,float time){
        observe(player,partial);var history=histories.get(player);if(history==null)return null;
        partial=SourceSwordPoseCache.partial(partial);var input=history.inputs.get(partial);if(input==null)return null;
        var cached=history.poses.get(partial);
        if(cached!=null&&cached.time()==time&&cached.input()==input){history.rendered=cached;history.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();history.reads++;return cached.values();}
        var sources=select(input.direction()[0],input.direction()[1]);
        var values=compose(sources,input.strength(),time);
        var pose=new Pose(time,input,sources,Map.copyOf(values));history.poses.put(partial,pose);history.rendered=pose;
        history.consumedFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();history.reads++;return pose.values();
    }
    Map<String,float[]> sampleInput(float x,float y,float strength,float time){return compose(select(x,y),Math.clamp(strength,0,1),time);}
    private Map<String,float[]> compose(List<Source> sources,float strength,float time){
        int found=Arrays.binarySearch(weights,strength);int lo=found>=0?found:Math.max(0,-found-2),hi=found>=0?found:Math.min(weights.length-1,lo+1);
        float alpha=lo==hi?0:(strength-weights[lo])/(weights[hi]-weights[lo]);
        var values=sampleDirections(sources,lo,time);
        return alpha>0?SourceSwordPose.mix(values,sampleDirections(sources,hi,time),alpha):values;
    }
    private List<Source> select(float x,float y){
        double closest=Double.POSITIVE_INFINITY;int first=-1,second=-1;double fraction=0;
        for(var triangle:triangles){
            var a=points[triangle[0]];var b=points[triangle[1]];var c=points[triangle[2]];
            double ax=a[0]-c[0],ay=a[1]-c[1],bx=b[0]-c[0],by=b[1]-c[1],det=ax*by-ay*bx;
            double px=x-c[0],py=y-c[1],wa=(px*by-py*bx)/det,wb=(ax*py-ay*px)/det,wc=1-wa-wb;
            if(Math.min(wa,Math.min(wb,wc))>=-1e-7){
                wa=Math.max(0,wa);wb=Math.max(0,wb);wc=Math.max(0,wc);double total=wa+wb+wc;
                Source firstSource=null,secondSource=null;
                for(int k=0;k<3;k++){
                    double value=k==0?wa:k==1?wb:wc;
                    if(value<=1e-7)continue;
                    var source=new Source(triangle[k],(float)(value/total));
                    if(firstSource==null)firstSource=source;
                    else if(secondSource==null)secondSource=source;
                    else return List.of(firstSource,secondSource,source);
                }
                return secondSource==null?List.of(firstSource):List.of(firstSource,secondSource);
            }
            for(int edge=0;edge<3;edge++){
                int i=triangle[edge],j=triangle[(edge+1)%3];var start=points[i];var end=points[j];double dx=end[0]-start[0],dy=end[1]-start[1];
                double t=Math.clamp(((x-start[0])*dx+(y-start[1])*dy)/(dx*dx+dy*dy),0,1);
                double ex=start[0]+dx*t-x,ey=start[1]+dy*t-y,distance=ex*ex+ey*ey;
                if(distance<closest){closest=distance;first=i;second=j;fraction=t;}
            }
        }
        if(fraction<=1e-7)return List.of(new Source(first,1));
        if(fraction>=1-1e-7)return List.of(new Source(second,1));
        return List.of(new Source(first,(float)(1-fraction)),new Source(second,(float)fraction));
    }
    private Map<String,float[]> sampleDirections(List<Source> sources,int weight,float time){
        Map<String,float[]> result=null;float total=0;
        for(var source:sources){var next=sampleTime(source.frame(),weight,time);total+=source.weight();result=result==null?next:SourceSwordPose.mix(result,next,source.weight()/total);}
        return result;
    }
    private Map<String,float[]> sampleTime(int direction,int weight,float time){
        float t=Math.clamp(time,times[0],times[times.length-1]);int found=Arrays.binarySearch(times,t);
        int lo=found>=0?found:Math.max(0,-found-2),hi=found>=0?found:Math.min(times.length-1,lo+1);
        float alpha=lo==hi?0:(t-times[lo])/(times[hi]-times[lo]);var out=new HashMap<String,float[]>();
        for(int channel=0;channel<channels.size();channel++){
            int a=(((lo*weights.length+weight)*points.length+direction)*channels.size()+channel)*3;
            int b=(((hi*weights.length+weight)*points.length+direction)*channels.size()+channel)*3;
            float[] value=new float[3];for(int k=0;k<3;k++)value[k]=data[a+k]+(data[b+k]-data[a+k])*alpha;out.put(channels.get(channel),value);
        }
        return out;
    }
    /** Facts from the actual consumer only; does not load, observe or sample. */
    Map<String,Object> snapshot(Player player){
        var history=histories.get(player);if(history==null||history.latest==null||history.level!=player.level())return Map.of("input_observed",false);
        var input=history.latest;var out=new LinkedHashMap<String,Object>();
        out.put("input_observed",true);out.put("actual_paid_parent",history.cast);out.put("level_identity",System.identityHashCode(history.level));
        out.put("consumed_frame",history.consumedFrame);out.put("inventory_hash",INVENTORY);out.put("source_bank_row",1428);
        out.put("source_clip","80A8AD3B");out.put("secondary_clip","80A8A77E");out.put("input_clock",input.clock());out.put("root_yaw",input.rootYaw());
        out.put("mc_movement_intent",vector(input.intent()));out.put("source_local_physics_velocity_per_second",vector(input.velocity()));
        out.put("filtered_parameter_1_1",vector(input.direction()));out.put("raw_parameter_1_42",input.rawStrength());out.put("clamped_parameter_1_42",input.strength());out.put("input_updates",history.updates);out.put("pose_reads",history.reads);
        out.put("input_binding","MC_adapter_actual_movement_intent_and_root_local_physics_velocity");out.put("glide_property_1_43_recovered",false);
        var active=NativeRoamingSuperClient.state(player);out.put("actual_cast_matches_history",active!=null&&active.inventoryHash()==INVENTORY&&active.castId()==history.cast&&active.consumesWeapons());
        if(history.rendered!=null){var rendered=history.rendered;out.put("pose_time_ticks",rendered.time());out.put("pose_input_clock",rendered.input().clock());
            out.put("pose_source_weight_1_42",rendered.input().strength());out.put("pose_filtered_parameter_1_1",vector(rendered.input().direction()));
            out.put("pose_source_local_physics_velocity_per_second",vector(rendered.input().velocity()));
            out.put("source_direction_samples",rendered.sources());out.put("pose_channels",rendered.values().size());
            out.put("dynamic_output_source","completed_daybreak_air_grid");out.put("dynamic_output_sha256",payloadHash);}
        return out;
    }
    private static List<Float> vector(float[] value){return List.of(value[0],value[1],value[2],value[3]);}
}
