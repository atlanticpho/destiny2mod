package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/** Source-owned movement layer32. Stored knots include source composition, rig and
 * auxiliary/IK before the existing MC body retarget. Blending those completed
 * outputs between knots is an MC adapter; the accepted palm/prop fit follows
 * unchanged. Resource metadata selects each owned route and its grid domain. */
final class NativeGuardianAimMotion {
    static final String CLIP="super_layered/solar_2747500761_row_1467";
    static final String MAUL_CLIP="super_layered/solar_2747500760_row_1503";
    static final String GOLDEN_MARKSMAN_CLIP="super_layered/solar_375052468_row_1492";
    static final String GOLDEN_DEADSHOT_CLIP="super_layered/solar_375052469_row_1492";
    private static final String PROPERTY="A35489CA";
    private final long inventory;
    private final String clip;
    private final String ownerContext;
    private final int bank,route;
    private final NativeAnimationParameters.Program program;
    private final float[] times,coordinates,data;
    private final List<String> channels;
    private final Map<Player,History> histories=new WeakHashMap<>();

    record Input(double clock,float dt,float[] raw,float[] filtered,float coordinate){}
    private record Pose(float time,double requestedClock,Input input,Map<String,float[]> values,int first,int second,float weight){}
    private final class History {
        final Object level;final long cast;
        final ViewInput viewInput=new ViewInput(program);
        final SourceSwordPoseCache<Input> inputs=new SourceSwordPoseCache<>();
        final SourceSwordPoseCache<Pose> poses=new SourceSwordPoseCache<>();
        Input latest;Pose rendered;
        long updates,reads;
        History(Player player,long cast){this.level=player.level();this.cast=cast;}
    }

    NativeGuardianAimMotion(String selectedClip,JsonObject row,net.minecraft.server.packs.resources.ResourceManager resources) throws IOException,NoSuchAlgorithmException {
        inventory=row.get("inventory_hash").getAsLong();bank=row.get("bank_row").getAsInt();route=row.get("route_index").getAsInt();
        clip=selectedClip;ownerContext=row.has("owner_context")?row.get("owner_context").getAsString():null;
        times=axis(row,"time_ticks");coordinates=axis(row,"aim_coordinates");
        channels=new ArrayList<>();
        for(var value:row.getAsJsonArray("channels")){
            String key=value.getAsString();
            channels.add(key);
        }
        var sourceProgram=row.getAsJsonObject("parameter_program");
        program=NativeAnimationParameters.compileProgram(sourceProgram);
        String resource=row.get("resource").getAsString();
        int count=Math.multiplyExact(Math.multiplyExact(times.length,coordinates.length),Math.multiplyExact(channels.size(),3));
        data=new float[count];
        readGrid(resources,resource,data);
    }

    static void readGrid(net.minecraft.server.packs.resources.ResourceManager resources,String resource,float[] data)throws IOException {
        try(var input=resources.getResourceOrThrow(ResourceLocation.parse(resource)).open()){
            int count=data.length;
            var bytes=new byte[32768];
            var values=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
            for(int offset=0;offset<count;){
                int n=Math.min(values.capacity(),count-offset);
                if(input.readNBytes(bytes,0,n*4)!=n*4)throw new java.io.EOFException(resource);
                values.get(0,data,offset,n);
                offset+=n;
            }
        }
    }

    void clear(){histories.clear();}

    private static float[] axis(JsonObject row,String key){
        var values=row.getAsJsonArray(key);float[] result=new float[values.size()];
        for(int i=0;i<result.length;i++){
            result[i]=values.get(i).getAsFloat();
        }
        return result;
    }

    /** Actual MC view history is the host input. Source angular units remain
     * radians/second; no camera sensitivity, movement speed or extra gain.
     * Source z-up frame is (+MC z,+MC x,+MC y): the same forward/left basis
     * used by GroundPose travel at MC yaw0, with native forward+X/left+Y. */
    private static double[] direction(Player player,float partial){
        var view=NativeGuardianViewInput.scopedViewOrActual(player,partial);
        double length=view.length();
        if(!Double.isFinite(length)||length<=0)return null;
        return new double[]{view.z/length,view.x/length,view.y/length};
    }
    private static double clampUnit(double value){return Math.clamp(value,-1,1);}
    private static float[] angular(double[] previous,double[] current,float dt){
        float[] result=new float[4];
        result[0]=(float)((Math.asin(clampUnit(previous[2]))-Math.asin(clampUnit(current[2])))/dt);
        double a=Math.hypot(previous[0],previous[1]),b=Math.hypot(current[0],current[1]);
        if(a>0&&b>0){
            double dot=(previous[0]*current[0]+previous[1]*current[1])/(a*b);
            double yaw=Math.acos(clampUnit(dot));
            if(previous[0]*current[1]-current[0]*previous[1]<0)yaw=-yaw;
            result[1]=(float)(yaw/dt);
        }
        result[2]=(float)(Math.acos(clampUnit(previous[0]*current[0]+previous[1]*current[1]+previous[2]*current[2]))/dt);
        return result;
    }
    /** Shared native 1:60/1:61 reader. An owning cast keeps this small mutable
     * state; its validated program belongs to the resource generation. */
    static final class ViewInput {
        final NativeAnimationParameters parameters;
        private double last=Double.NaN;
        private double[] direction;
        private Input latest;
        long updates;
        ViewInput(NativeAnimationParameters.Program program){parameters=program.newState();}
        Input observe(Player player,float partial){
            double now=player.level().getGameTime()+(double)SourceSwordPoseCache.partial(partial);
            if(!Double.isNaN(last)&&now<=last)return latest;
            var current=direction(player,partial);if(current==null)return null;
            float dt=Double.isNaN(last)?0:(float)((now-last)/20);
            float[] raw=direction==null?new float[4]:angular(direction,current,dt);
            parameters.begin(dt,Map.of(PROPERTY,raw),Map.of(),Map.of());
            float[] filtered=parameters.read("1:61");
            latest=new Input(now,dt,raw,filtered,filtered[0]);
            direction=current;last=now;updates++;return latest;
        }
    }
    private History history(Player player){
        long cast=ownerCast(player);
        if(cast==0||!player.isAlive()||player.isRemoved()){
            histories.remove(player);return null;
        }
        var state=histories.get(player);
        if(state==null||state.level!=player.level()||state.cast!=cast){
            state=new History(player,cast);histories.put(player,state);
        }
        return state;
    }
    private long ownerCast(Player player){
        var active=NativeRoamingSuperClient.state(player);
        if(active!=null&&active.inventoryHash()==inventory)return active.castId();
        if(ownerContext!=null&&ownerContext.equals(NativeGuardianSuperMotion.context(player))
            &&NativeFistsStandingMotion.ownsLocomotion(player))
            return com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(
                com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player));
        return 0;
    }
    void observe(Player player,float partial){
        var state=history(player);if(state==null)return;
        partial=SourceSwordPoseCache.partial(partial);long tick=player.level().getGameTime();
        state.inputs.begin(tick);state.poses.begin(tick);
        if(state.inputs.get(partial)!=null)return;
        double now=tick+(double)partial;
        // Activity probes can ask partial0 after a later render. Retain the
        // existing parameter state; never integrate the original filter back.
        state.latest=state.viewInput.observe(player,partial);
        if(state.latest==null){histories.remove(player);return;}
        state.updates=state.viewInput.updates;
        state.inputs.put(partial,state.latest);
    }
    Map<String,float[]> sample(Player player,float partial,float time){
        observe(player,partial);var state=histories.get(player);
        if(state==null||state.latest==null)return null;
        var input=state.inputs.get(partial);if(input==null)return null;
        var cached=state.poses.get(partial);
        if(cached!=null&&cached.time()==time&&cached.input()==input){state.rendered=cached;state.reads++;return cached.values();}
        float coordinate=Math.clamp(input.coordinate(),coordinates[0],coordinates[coordinates.length-1]);
        int found=Arrays.binarySearch(coordinates,coordinate);
        int lo=found>=0?found:Math.max(0,-found-2),hi=found>=0?found:Math.min(coordinates.length-1,lo+1);
        float weight=lo==hi?0:(coordinate-coordinates[lo])/(coordinates[hi]-coordinates[lo]);
        float t=Math.clamp(time,times[0],times[times.length-1]);int key=Arrays.binarySearch(times,t);
        int first=key>=0?key:Math.max(0,-key-2),last=key>=0?key:Math.min(times.length-1,first+1);
        float alpha=first==last?0:Math.clamp((t-times[first])/Math.max(.001f,times[last]-times[first]),0,1);
        var result=sampleTime(lo,first,last,alpha);
        if(weight>0)result=SourceSwordPose.mix(result,sampleTime(hi,first,last,alpha),weight);
        var pose=new Pose(time,player.level().getGameTime()+(double)SourceSwordPoseCache.partial(partial),input,Map.copyOf(result),lo,hi,weight);
        state.poses.put(partial,pose);state.rendered=pose;state.reads++;return pose.values();
    }
    private Map<String,float[]> sampleTime(int coordinate,int lo,int hi,float alpha){
        var result=new HashMap<String,float[]>();
        for(int channel=0;channel<channels.size();channel++){
            int a=((lo*coordinates.length+coordinate)*channels.size()+channel)*3;
            int b=((hi*coordinates.length+coordinate)*channels.size()+channel)*3;
            float[] value=new float[3];for(int k=0;k<3;k++)value[k]=data[a+k]+(data[b+k]-data[a+k])*alpha;
            result.put(channels.get(channel),value);
        }
        return result;
    }
    /** No observe/sample/resource load here. This reports the last real input
     * and completed pose consumer, without making its own evidence succeed. */
    Input currentInput(Player player){
        var state=histories.get(player);
        if(state==null||state.level!=player.level()||state.cast==0||state.cast!=ownerCast(player))return null;
        return state.latest;
    }
    Map<String,Object> snapshot(Player player){
        var state=histories.get(player);if(state==null||state.latest==null)return Map.of("input_observed",false);
        var input=state.latest;var out=new LinkedHashMap<String,Object>();
        out.put("input_observed",true);out.put("owner",player.getUUID().toString());out.put("level_identity",System.identityHashCode(state.level));
        out.put("cast_id",state.cast);out.put("inventory_hash",inventory);out.put("clip",clip);out.put("bank_row",bank);out.put("route_index",route);
        out.put("input_clock",input.clock());out.put("dt_seconds",input.dt());out.put("raw_aim_velocity",vector(input.raw()));
        out.put("filtered_parameter_1_61",vector(input.filtered()));out.put("source_coordinate",input.coordinate());
        out.put("input_updates",state.updates);out.put("pose_reads",state.reads);out.put("parameter_evaluations_last_update",state.viewInput.parameters.evaluations("1:61",null));
        long cast=ownerCast(player);
        out.put("actual_cast_matches_history",cast!=0&&cast==state.cast&&state.level==player.level());
        out.put("complete_pose_consumed",state.rendered!=null);
        if(state.rendered!=null){var pose=state.rendered;out.put("pose_time_ticks",pose.time());out.put("pose_input_clock",pose.input().clock());
            out.put("pose_requested_clock",pose.requestedClock());out.put("pose_raw_aim_velocity",vector(pose.input().raw()));
            out.put("pose_filtered_parameter_1_61",vector(pose.input().filtered()));out.put("pose_source_coordinate",pose.input().coordinate());
            out.put("source_samples",List.of(Map.of("frame",pose.first(),"weight",1-pose.weight()),Map.of("frame",pose.second(),"weight",pose.weight())));
            out.put("pose_channels",pose.values().size());}
        return out;
    }
    private static List<Float> vector(float[] values){return List.of(values[0],values[1],values[2],values[3]);}
}
