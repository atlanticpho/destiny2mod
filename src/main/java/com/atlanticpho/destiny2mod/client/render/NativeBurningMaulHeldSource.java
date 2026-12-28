package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Actual paid Maul prop, using its own selected source material/geometry.
 * The native 96B4D901 producer remains unresolved. Its required material is
 * explicitly withheld rather than evaluated with a made-up object channel. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeBurningMaulHeldSource {
    private static NativeSolarGrenadeFactory.Resources resources;
    private static final Set<String> ADMITTED=Set.of("80C3B38E","80C3B38B");
    private static final Set<String> CERTIFIED=Set.of("0:80C3B38E:0:639:4069","8:80C3B38B:7:4709:803","12:80C3B38F:7:5513:2331");
    private static CameraType previousCamera;
    private static Object cameraWorld;
    private static long cameraCast;
    private static boolean cameraReleased;
    private static net.minecraft.client.player.AbstractClientPlayer cameraOwner;

    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException {
        clear();
        resources=actual;
    }
    private static String key(JsonObject part){return part.get("part").getAsInt()+":"+part.get("material").getAsString()+":"
        +(part.has("stage")?part.get("stage"):part.get("render_stage")).getAsInt()+":"+part.get("index_offset").getAsInt()+":"+part.get("index_count").getAsInt();}
    static boolean certified(JsonObject model,JsonObject mesh,JsonObject part,String material){
        return resources!=null&&"80C3B392".equals(model.get("model").getAsString())&&mesh.get("mesh").getAsInt()==0
            &&"MainGeom0".equals(part.get("lod").getAsString())&&material.equals(part.get("material").getAsString())&&CERTIFIED.contains(key(part));
    }
    static boolean supports(long hash){return hash==2747500760L&&NativeBurningMaulHeldSourceAssetPins.RUNTIME_ADMITTED;}
    static boolean ready(int owner,long cast){
        var mc=Minecraft.getInstance();if(resources==null||mc.level==null)return false;
        var actor=mc.level.getEntity(owner);if(!(actor instanceof net.minecraft.world.entity.LivingEntity living))return false;
        var state=NativeRoamingSuperClient.state(living);return state!=null&&supports(state.inventoryHash())&&state.castId()==cast;
    }
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException {
        if(!supports(held.inventoryHash())||held.view()!=NativeSkillMeshAssets.View.TP||!ready(held.ownerId(),held.cast()))return;
        var mc=Minecraft.getInstance();if(held.frame()!=GuardianPoseSockets.frame()||held.level()!=mc.level)throw new IllegalStateException("Actual current Maul held capture required");
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});

            int submitted=meshes.heldSourceSelectedMaterials("80C3B392",pose,Map.of(),ADMITTED,shared,targets,scene,transparent,sourceModelToWorld(held,space));

    }
    private static float[] sourceModelToWorld(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space){
        Matrix4f actual=held.heldLocalBlocksToWorldRelative();Vec3 camera=held.cameraOrigin();
        if(!actual.isFinite()||!Double.isFinite(camera.x)||!Double.isFinite(camera.y)||!Double.isFinite(camera.z))throw new IllegalArgumentException("Actual finite Maul held affine required");
        float[] out=new float[16];Vector3f[] axes={new Vector3f(0,0,-1),new Vector3f(1,0,0),new Vector3f(0,-1,0)};
        for(int column=0;column<3;column++){
            var mc=actual.transformDirection(axes[column]);var source=space.vectorFromMc(new Vec3(mc.x,mc.y,mc.z)).scale(1./NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            out[column*4]=(float)source.x;out[column*4+1]=(float)source.y;out[column*4+2]=(float)source.z;
        }
        var t=actual.getTranslation(new Vector3f());var origin=space.positionFromMc(camera.add(t.x,t.y,t.z));
        out[12]=(float)origin.x;out[13]=(float)origin.y;out[14]=(float)origin.z;out[15]=1;return out;
    }
    /** Own same-cast camera origin, acquired before the temporary cast policy. */
    public static void beginCamera(net.minecraft.client.player.AbstractClientPlayer owner,long cast){
        var mc=Minecraft.getInstance();if(owner!=mc.player||cast<=0)return;
        if(cameraCast!=0&&cameraCast!=cast)restoreCamera();
        if(cameraCast==0){cameraOwner=owner;cameraWorld=mc.level;cameraCast=cast;cameraReleased=false;
            var origin=com.atlanticpho.destiny2mod.client.GuardianActionClient.takeCastCameraOrigin(owner);
            previousCamera=origin==null?mc.options.getCameraType():origin;}
        if(mc.options.getCameraType().isFirstPerson())mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }
    public static boolean cameraOwned(net.minecraft.client.player.AbstractClientPlayer owner){return cameraCast>0&&cameraOwner==owner&&cameraWorld==owner.level();}
    /** MC roaming camera lifetime, independent of the short original cast clip. */
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
        if(cameraCast==0)return;
        var mc=Minecraft.getInstance();var state=mc.player==null?null:NativeRoamingSuperClient.state(mc.player);
        boolean valid=mc.player==cameraOwner&&cameraWorld==mc.level&&mc.player!=null&&mc.player.isAlive()&&!mc.player.isRemoved();
        boolean active=valid&&state!=null&&supports(state.inventoryHash())&&state.castId()==cameraCast;
        boolean casting=valid&&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(mc.player)==cameraCast
            &&com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(mc.player)==119;
        if(active)cameraReleased=true;
        if(!valid||!active&&(cameraReleased||!casting)){restoreCamera();return;}
        if(mc.options.getCameraType().isFirstPerson())mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }
    private static void restoreCamera(){if(previousCamera!=null)Minecraft.getInstance().options.setCameraType(previousCamera);cameraCast=0;cameraWorld=null;cameraOwner=null;cameraReleased=false;previousCamera=null;}
    static void clear(){resources=null;restoreCamera();}
    private NativeBurningMaulHeldSource(){}
}
