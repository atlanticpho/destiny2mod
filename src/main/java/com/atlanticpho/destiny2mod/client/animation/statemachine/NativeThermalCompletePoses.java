package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.combat.HeatWeapons;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.joml.Quaternionf;

/** Complete current-native thermal action outputs. Every stored point already
 * contains the selected source layer stack, FK and auxiliary IK. MC supplies
 * heat/stage and an independent presentation clock; it never edits controls or
 * substitutes a primary-only delta for a completed hand/weapon pose. */
public final class NativeThermalCompletePoses {
    private final Map<String,Grid> grids;
    private final Map<String,Route> routes;
    private final NativeParameterInterpolation.Spec filter;
    private final NativeObjectChannels.Expression heatPose,clockSpeed,overheatWeight;
    private final float[] initialFilter;
    private float[] filtered,velocity;
    private String instance,actor,stage;
    private net.minecraft.client.player.LocalPlayer owner;
    private net.minecraft.client.multiplayer.ClientLevel level;
    private net.minecraft.world.item.ItemStack unassignedStack;
    private boolean lifecycleChanged;
    private int slot=-1;
    private long nanos,epoch;
    private float heat,dt,thermalPhase,speed,hotWeight;
    private boolean overheated;
    private Binding applied;

    private record Route(String action,String clip,int index,float duration,int scalarFrames,float[] scalar,
                         NativeAnimationLayerClock.Spec clock43,float duration43,
                         NativeAnimationLayerClock.Spec clock45,float duration45) {
        float actionScalar(float seconds){
            float source=Math.clamp(seconds/duration,0,1)*scalarFrames;
            int lo=Math.min(scalar.length-1,(int)source),hi=Math.min(scalar.length-1,lo+1);
            float alpha=source-lo;return scalar[lo]+(scalar[hi]-scalar[lo])*alpha;
        }
    }

    /** Immutable source grids and expression program for one prepared profile.
     * Construction resolves only the binary references declared by its grids. */
    public static final class Definition {
        private final Map<String,Grid> grids=new HashMap<>();
        private final Map<String,Route> routes=new HashMap<>();
        private final NativeParameterInterpolation.Spec filter;
        private final NativeObjectChannels.Expression heatPose,clockSpeed,overheatWeight;
        private final float[] initialFilter;
        public Definition(JsonObject bundle,java.util.function.Function<String,byte[]> payloads){
            filter=new NativeParameterInterpolation.Spec(bundle.getAsJsonObject("heat_filter").getAsJsonObject("spec"));
            initialFilter=array(bundle.getAsJsonObject("heat_filter").getAsJsonArray("initial"));
            var gson=new Gson();var expressions=bundle.getAsJsonObject("expressions");
            heatPose=gson.fromJson(expressions.get("heat_pose_phase"),NativeObjectChannels.Expression.class);
            clockSpeed=gson.fromJson(expressions.get("clock_speed"),NativeObjectChannels.Expression.class);
            overheatWeight=gson.fromJson(expressions.get("overheat_weight"),NativeObjectChannels.Expression.class);
            for(var entry:bundle.getAsJsonArray("grids")){
                var grid=new Grid(entry.getAsJsonObject(),payloads);
                grids.put(grid.name,grid);
            }
            for(var entry:bundle.getAsJsonArray("routes")){
                var row=entry.getAsJsonObject();var clocks=row.getAsJsonObject("clocks");
                var scalar=row.getAsJsonObject("action_scalar");
                var route=new Route(row.get("action").getAsString(),row.get("clip").getAsString(),row.get("route_index").getAsInt(),
                    row.get("duration").getAsFloat(),scalar.get("source_frames").getAsInt(),array(scalar.getAsJsonArray("values")),
                    clocks.has("43")?NativeAnimationLayerClock.Spec.read(clocks.getAsJsonObject("43")):null,
                    clocks.has("43")?clocks.getAsJsonObject("43").get("duration").getAsFloat():0,
                    clocks.has("45")?NativeAnimationLayerClock.Spec.read(clocks.getAsJsonObject("45")):null,
                    clocks.has("45")?clocks.getAsJsonObject("45").get("duration").getAsFloat():0);
                routes.put(route.clip,route);
            }
        }

    }

    public NativeThermalCompletePoses(Definition definition){
        grids=definition.grids;routes=definition.routes;filter=definition.filter;
        heatPose=definition.heatPose;clockSpeed=definition.clockSpeed;overheatWeight=definition.overheatWeight;
        initialFilter=definition.initialFilter;reset();
    }

    private void reset(){filtered=initialFilter.clone();velocity=new float[4];nanos=0;epoch++;applied=null;stage=null;lifecycleChanged=true;}

    /** Called while ordinarily holding this physical weapon as well as venting.
     * The original filter must not restart at R or stop during passive cooling. */
    private boolean refreshInputs(net.minecraft.world.item.ItemStack stack){
        var minecraft=net.minecraft.client.Minecraft.getInstance();var player=minecraft.player;
        if(player==null)return false;
        String nextInstance=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack);
        String nextActor=player.getUUID().toString();int nextSlot=player.getInventory().selected;
        if(owner!=player||level!=minecraft.level||!java.util.Objects.equals(instance,nextInstance)||!java.util.Objects.equals(actor,nextActor)||slot!=nextSlot
                ||nextInstance.isEmpty()&&unassignedStack!=stack){
            reset();owner=player;level=minecraft.level;instance=nextInstance;actor=nextActor;slot=nextSlot;
        }
        unassignedStack=nextInstance.isEmpty()?stack:null;
        var state=HeatWeapons.state(stack);heat=state.heat();overheated=state.overheated();stage=state.animationStage();
        return true;
    }

    /** The tick route must see the latest stage before binding. It does not
     * consume the render clock's elapsed time or advance source filters. */
    public void refresh(net.minecraft.world.item.ItemStack stack){refreshInputs(stack);}

    public void update(net.minecraft.world.item.ItemStack stack){
        if(!refreshInputs(stack))return;
        var minecraft=net.minecraft.client.Minecraft.getInstance();
        long now=System.nanoTime();dt=nanos==0||minecraft.isPaused()?0:(now-nanos)*1e-9f;nanos=now;epoch++;
        var next=NativeParameterInterpolation.step(filter,filtered,splat(1-heat),dt,velocity);
        filtered=next.value();velocity=next.velocity();
        var input=Map.of("42017A20",filtered);
        thermalPhase=Math.clamp(heatPose.evaluate(input)[0],0,1);speed=clockSpeed.evaluate(input)[0];
        hotWeight=Math.clamp(overheatWeight.evaluate(Map.of("8AF5BCFE",splat(1-heat),"03961246",splat(overheated?1:0)))[0],0,1);
    }

    boolean consumeLifecycleChange(){boolean changed=lifecycleChanged;lifecycleChanged=false;return changed;}

    public boolean bind(ObjectAnimation animation,String action,String clip){
        var route=routes.get(clip);if(route==null)return false;
        if(!route.action.equals(action)||stage==null)throw new IllegalArgumentException("Thermal action/stage identity differs");
        String name=switch(stage){
            case "vent_enter"->overheated?"enter_overheat":"enter_manual";
            case "vent_loop"->overheated?"loop_overheat":"loop_manual";
            case "vent_exit"->"exit";
            default->throw new IllegalArgumentException("Unknown thermal stage");
        };
        animation.bindPoseSampler(new Binding(route,grids.get(name),stage,overheated),true);return true;
    }

    private final class Binding implements ObjectAnimation.PoseSampler {
        final Route route;final Grid grid;final String boundStage;final boolean forced;
        final Set<String> sampledBones=new LinkedHashSet<>();
        float loopSeconds,lastSeconds=Float.NaN,lastLoopPhase;long clockEpoch=-1,poseEpoch=-1;
        boolean clockStarted;float[][] pose;
        Binding(Route route,Grid grid,String boundStage,boolean forced){this.route=route;this.grid=grid;this.boundStage=boundStage;this.forced=forced;}
        int layer(){return boundStage.equals("vent_loop")?(forced?45:0):forced?45:43;}
        float duration(){return layer()==45?route.duration45:route.duration43;}
        float[][] resolve(float seconds){
            if(poseEpoch==epoch&&seconds==lastSeconds)return pose;
            int layer=layer();float weight=route.actionScalar(seconds)*(forced?hotWeight:1);
            if(layer!=0&&weight>.0001f&&clockEpoch!=epoch){
                var spec=layer==45?route.clock45:route.clock43;
                loopSeconds=NativeAnimationLayerClock.advance(spec,loopSeconds,duration(),dt,!clockStarted,speed);
                clockStarted=true;clockEpoch=epoch;
            }
            lastLoopPhase=layer==0?0:loopSeconds/duration();
            Map<String,Float> inputs=Map.of("action_phase",Math.clamp(seconds/route.duration,0,1),"heat",heat,
                "heat_pose_phase",thermalPhase,"loop_phase",lastLoopPhase);
            pose=grid.sample(inputs);lastSeconds=seconds;poseEpoch=epoch;sampledBones.clear();applied=this;return pose;
        }
        @Override public float[] sample(String bone,ObjectAnimationChannel.ChannelType type,float seconds,float[] base){
            Integer index=grid.boneIndex.get(bone);if(index==null)return base;
            float[] value=resolve(seconds)[index];sampledBones.add(bone);
            return component(value,type);
        }
        @Override public ObjectAnimation.PoseSampler freeze(){
            // A transition starts at the actually displayed completed pose.
            // Old heat/filter/clock inputs never keep changing its frozen hand.
            return new Frozen(grid,pose==null?resolve(0):pose);
        }
    }

    private record Frozen(Grid grid,float[][] pose) implements ObjectAnimation.PoseSampler {
        @Override public float[] sample(String bone,ObjectAnimationChannel.ChannelType type,float seconds,float[] base){
            Integer index=grid.boneIndex.get(bone);return index==null?base:component(pose[index],type);
        }
    }

    /** Actual consumer state for the combined live fixture; no visual verdict. */
    public Map<String,Object> snapshot(){
        Map<String,Object> out=new LinkedHashMap<>();out.put("weapon_instance",instance==null?"":instance);out.put("slot",slot);
        out.put("stage",stage==null?"":stage);out.put("heat",heat);out.put("overheated",overheated);
        out.put("filtered_coolant",filtered[0]);out.put("heat_pose_phase",thermalPhase);out.put("clock_parameter_speed",speed);
        out.put("complete_source_stack_before_fk_aux_ik",true);out.put("current_epoch",epoch);
        if(applied!=null){
            out.put("source_action",applied.route.action);out.put("source_clip",applied.route.clip);out.put("route_index",applied.route.index);
            out.put("grid",applied.grid.name);out.put("clock_layer",applied.layer());out.put("loop_phase",applied.lastLoopPhase);
            out.put("loop_seconds",applied.loopSeconds);out.put("applied_epoch",applied.poseEpoch);out.put("applied_source_seconds",applied.lastSeconds);
            out.put("applied_bones",List.copyOf(applied.sampledBones));
        }else out.put("applied_bones",List.of());
        return java.util.Collections.unmodifiableMap(out);
    }

    private static float[] component(float[] pose,ObjectAnimationChannel.ChannelType type){
        return switch(type){case TRANSLATION->Arrays.copyOfRange(pose,0,3);case ROTATION->Arrays.copyOfRange(pose,3,7);case SCALE->Arrays.copyOfRange(pose,7,10);};
    }
    private static float[] splat(float value){return new float[]{value,value,value,value};}
    private static float[] array(com.google.gson.JsonArray values){
        float[] result=new float[values.size()];for(int i=0;i<result.length;i++){
            result[i]=values.get(i).getAsFloat();
        }return result;
    }

    private static final class Grid {
        final String name,resource;final List<String> axes=new ArrayList<>();final List<float[]> coordinates=new ArrayList<>();
        final List<int[]> sourceRows=new ArrayList<>();
        final Map<String,Integer> boneIndex=new LinkedHashMap<>();final int[] strides;final int count;final float[] data;
        Grid(JsonObject row,java.util.function.Function<String,byte[]> payloads){
            name=row.get("name").getAsString();resource=row.get("resource").getAsString();
            for(var entry:row.getAsJsonObject("axes").entrySet()){
                axes.add(entry.getKey());var points=array(entry.getValue().getAsJsonArray());
                var sorted=new java.util.TreeMap<Float,Integer>();
                for(int i=0;i<points.length;i++)sorted.putIfAbsent(points[i]==0?0f:points[i],i);
                var ordered=new float[sorted.size()];var rows=new int[sorted.size()];int j=0;
                for(var point:sorted.entrySet()){ordered[j]=point.getKey();rows[j++]=point.getValue();}
                coordinates.add(ordered);sourceRows.add(rows);
            }
            for(var bone:row.getAsJsonArray("bones"))if(boneIndex.put(bone.getAsString(),boneIndex.size())!=null)
                throw new IllegalArgumentException("Duplicate thermal output bone");
            strides=new int[axes.size()];int size=1;
            for(int i=axes.size()-1;i>=0;i--){strides[i]=size;size=Math.multiplyExact(size,row.getAsJsonObject("axes").getAsJsonArray(axes.get(i)).size());}
            count=Math.multiplyExact(Math.multiplyExact(size,boneIndex.size()),10);
            if(size!=row.get("points").getAsInt()||axes.isEmpty()||axes.size()>3||boneIndex.isEmpty())
                throw new IllegalArgumentException("Invalid complete thermal grid extent");
            data=decode(payloads.apply(resource),count);
            if(size==0)boneIndex.clear();
        }
        private static float[] decode(byte[] bytes,int count){
                float[] values=new float[count];ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(values);
                return values;
        }
        float[][] sample(Map<String,Float> inputs){
            int[] lower=new int[axes.size()];float[] alpha=new float[axes.size()];
            for(int i=0;i<axes.size();i++){
                float x=Math.clamp(inputs.get(axes.get(i)),0,1);float[] axis=coordinates.get(i);
                if(axis.length==1)continue;
                int found=Arrays.binarySearch(axis,x);int lo=found>=0?Math.min(found,axis.length-2):Math.clamp(-found-2,0,axis.length-2);
                lower[i]=lo;alpha[i]=(x-axis[lo])/(axis[lo+1]-axis[lo]);
            }
            float[] values=data;float[][] result=new float[boneIndex.size()][];
            for(int bone=0;bone<result.length;bone++)result[bone]=interpolate(values,bone,0,0,lower,alpha);
            return result;
        }
        float[] interpolate(float[] data,int bone,int axis,int point,int[] lower,float[] alpha){
            if(axis==axes.size())return Arrays.copyOfRange(data,(point*boneIndex.size()+bone)*10,(point*boneIndex.size()+bone+1)*10);
            int start=point+sourceRows.get(axis)[lower[axis]]*strides[axis];float weight=alpha[axis];
            float[] a=interpolate(data,bone,axis+1,start,lower,alpha);
            if(weight==0)return a;
            float[] b=interpolate(data,bone,axis+1,point+sourceRows.get(axis)[lower[axis]+1]*strides[axis],lower,alpha);
            if(weight==1)return b;
            var q=new Quaternionf(a[3],a[4],a[5],a[6]).slerp(new Quaternionf(b[3],b[4],b[5],b[6]),weight).normalize();
            for(int i=0;i<10;i++)a[i]+=(b[i]-a[i])*weight;
            a[3]=q.x;a[4]=q.y;a[5]=q.z;a[6]=q.w;return a;
        }
    }
}
