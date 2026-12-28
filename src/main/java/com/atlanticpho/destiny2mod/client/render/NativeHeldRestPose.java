package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.*;
import com.atlanticpho.destiny2mod.util.math.MathUtil;
import com.google.gson.Gson;
import java.util.*;
import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The mesh bind pose can have a straight feed belt. World draws need the
 * weapon's owned folded hold, isolated from both FP placement and other items. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeHeldRestPose implements AutoCloseable {
    private static final class Part {String bone;float[] position,rotation,scale;}
    private static final class Profile {int schema;String weapon;Part[] parts;}
    private static final String SUFFIX="_held_rest_pose.json";
    private static final Gson GSON=new Gson();
    private static volatile Map<ResourceLocation,Pose> poses=Map.of();
    private static final int STRIDE=10;
    private record Pose(String[] bones,float[] values) {}
    private static final NativeHeldRestPose EMPTY=new NativeHeldRestPose(0);
    private final BedrockPart[] nodes;
    private final float[] saved;
    public static long appliedFrames;

    private NativeHeldRestPose(int count){
        nodes=new BedrockPart[count];
        saved=new float[count*STRIDE];
    }

    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SimplePreparableReloadListener<Map<ResourceLocation,Pose>>(){
            @Override protected Map<ResourceLocation,Pose> prepare(ResourceManager manager,ProfilerFiller profiler) {
                return load(manager);
            }
            @Override protected void apply(Map<ResourceLocation,Pose> prepared,ResourceManager manager,ProfilerFiller profiler){
                poses=prepared;
            }
        });
    }

    private static Map<ResourceLocation,Pose> load(ResourceManager manager) {
        var result=new HashMap<ResourceLocation,Pose>();
        for(var entry:NativeResourceIndex.json(manager,id->id.getPath().endsWith(SUFFIX)).entrySet()){
            var location=entry.getKey();
            try(var reader=entry.getValue().openAsReader()){
                String path=location.getPath();
                String weapon=path.substring("native/".length(),path.length()-SUFFIX.length());
                var key=ResourceLocation.fromNamespaceAndPath(location.getNamespace(),weapon);
                result.put(key,compile(weapon,GSON.fromJson(reader,Profile.class)));
            }catch(java.io.IOException|RuntimeException error){
                Destiny2Mod.LOGGER.error("Invalid owned world hold {}",location,error);
            }
        }
        return Map.copyOf(result);
    }

    private static Pose compile(String weapon,Profile p){
        if(p.schema!=1||!weapon.equals(p.weapon)||p.parts==null)throw new IllegalArgumentException("World hold owner");
        var names=new HashSet<String>();
        var bones=new String[p.parts.length];
        var values=new float[p.parts.length*STRIDE];
        var rotation=new org.joml.Quaternionf();
        for(int i=0;i<p.parts.length;i++){
            var part=p.parts[i];
            if(!part.bone.startsWith("native_")||!names.add(part.bone))throw new IllegalArgumentException("World hold bone");
            for(var vector:List.of(part.position,part.rotation,part.scale)){
                if(vector.length!=3)throw new IllegalArgumentException("World hold channel");
                for(float value:vector)if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite world hold");
            }
            bones[i]=part.bone;
            int at=i*STRIDE;
            values[at]=part.position[0]/16;
            values[at+1]=-part.position[1]/16;
            values[at+2]=part.position[2]/16;
            MathUtil.toQuaternion((float)Math.toRadians(part.rotation[0]),(float)Math.toRadians(part.rotation[1]),
                    (float)Math.toRadians(part.rotation[2]),rotation);
            values[at+3]=rotation.x;values[at+4]=rotation.y;values[at+5]=rotation.z;values[at+6]=rotation.w;
            System.arraycopy(part.scale,0,values,at+7,3);
        }
        return new Pose(bones,values);
    }

    private static void apply(BedrockPart p,float[] data,int at){
        p.offsetX=data[at];p.offsetY=data[at+1];p.offsetZ=data[at+2];
        p.additionalQuaternion.set(data[at+3],data[at+4],data[at+5],data[at+6]);
        p.xScale=data[at+7];p.yScale=data[at+8];p.zScale=data[at+9];
    }

    public static NativeHeldRestPose begin(BedrockGunModel model,ItemStack stack){
        var gun=IGun.getIGunOrNull(stack);
        if(gun==null)return EMPTY;
        var pose=poses.get(gun.getGunId(stack));
        if(pose==null)return EMPTY;
        var scope=new NativeHeldRestPose(pose.bones.length);
        // LOD and model can change independently of the pose version. Resolve
        // all nodes before changing any of them, then restore the exact input.
        for(int i=0;i<scope.nodes.length;i++){
            String bone=pose.bones[i];
            var p=model.getNode(bone);
            if(p==null||p.getParent()==null||!p.getParent().name.startsWith("native_"))
                throw new IllegalStateException("World hold requires an internal owned bone: "+bone);
            scope.nodes[i]=p;
        }
        var saved=scope.saved;
        for(int i=0;i<scope.nodes.length;i++){
            var p=scope.nodes[i];
            int at=i*STRIDE;
            saved[at]=p.offsetX;saved[at+1]=p.offsetY;saved[at+2]=p.offsetZ;
            saved[at+3]=p.additionalQuaternion.x;saved[at+4]=p.additionalQuaternion.y;
            saved[at+5]=p.additionalQuaternion.z;saved[at+6]=p.additionalQuaternion.w;
            saved[at+7]=p.xScale;saved[at+8]=p.yScale;saved[at+9]=p.zScale;
            apply(p,pose.values,at);
        }
        appliedFrames++;
        return scope;
    }

    @Override public void close(){
        for(int i=nodes.length-1;i>=0;i--){
            if(nodes[i]!=null)apply(nodes[i],saved,i*STRIDE);
            nodes[i]=null;
        }
    }
}
