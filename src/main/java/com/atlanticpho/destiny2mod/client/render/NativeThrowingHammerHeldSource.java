package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.network.ThrowingHammerLifecyclePacket;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** The accepted held prop's actual final pose with C34258's original materials.
 * The native projectile Work5 is an explicit MC held-presentation selection;
 * it is not asserted to be a Work in the original D91C60 casting sequence.
 * Geometry/grip/action/metric are preserved; no replacement texture is used. */
final class NativeThrowingHammerHeldSource {
    private static final NativeSolarWork33.Pose IDENTITY=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
    private static final Map<Integer,String> MATERIAL=Map.of(7,"80C38BB9");
    static boolean supports(long hash){
        return hash==ThrowingHammerLifecyclePacket.INVENTORY_HASH&&NativeThrowingHammerPresentation.enabled();
    }
    static boolean ready(int ownerId,long identity){
        return NativeThrowingHammerPresentation.heldSourceCast(ownerId,identity)!=null;
    }

    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,
            NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent)throws IOException {
        if(!supports(held.inventoryHash()))throw new IllegalArgumentException("Unselected held source model");
        var mc=Minecraft.getInstance();
        if(mc.level==null||held.level()!=mc.level||held.frame()!=GuardianPoseSockets.frame()
                ||held.actionKind()!=63||held.cast()<=0||!Float.isFinite(held.sourceTime())
                ||held.sourceTime()<0||held.sourceTime()>=18)
            throw new IllegalStateException("Actual same-frame accepted Hammer action is required");
        var owner=mc.level.getEntity(held.ownerId());
        if(owner==null||owner.isRemoved()||!owner.isAlive())return;
        var cast=NativeThrowingHammerPresentation.heldSourceCast(held.ownerId(),held.cast());
        if(cast==null||cast.owner!=owner)return; // Lifecycle acceptance may arrive after the first actual hand frame.
        var inputs=new LinkedHashMap<String,float[]>();
        float relation=cast.relationship();
        inputs.put("E729F6E8",new float[]{relation,relation,relation,relation});
        // The existing typed MC REST_AGE_NORMALIZED policy is zero before
        // release/contact. The source 4474 producer remains unresolved.
        inputs.put("4474A41E",new float[]{0,0,0,0});
        // Source C34281 W5+50 is constant1; C38BB9's actual VS/PS consume
        // extern44/index1, not the Work age. Selection while held is MC-owned.
        NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1f);
        meshes.heldSource("80C34258",IDENTITY,inputs,MATERIAL,shared,targets,scene,
            transparent,sourceModelToSourceWorld(held,space),held.view()==NativeSkillMeshAssets.View.FP);

    }

    /** C34258 source-local -> same final accepted held pose -> source world.
     * Converted prop vertices are R*source/U, R(x,y,z)=(y,-z,-x).
     * Left multiply the actual MC matrix by the MC->source Z-up bridge.
     * Source decompression/model translation and UV rows remain in cb1[4..6]. */
    static float[] sourceModelToSourceWorld(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space){
        Matrix4f actual=held.heldLocalBlocksToWorldRelative();
        Vec3 camera=held.cameraOrigin();
        if(!actual.isFinite()||!Double.isFinite(camera.x)||!Double.isFinite(camera.y)||!Double.isFinite(camera.z))
            throw new IllegalArgumentException("Finite actual held transform required");
        float[] result=new float[16];
        double scale=space.unitsPerBlock()/NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
        result[0]=(float)(-actual.m20()*scale);result[1]=(float)(actual.m22()*scale);result[2]=(float)(-actual.m21()*scale);
        result[4]=(float)(actual.m00()*scale);result[5]=(float)(-actual.m02()*scale);result[6]=(float)(actual.m01()*scale);
        result[8]=(float)(-actual.m10()*scale);result[9]=(float)(actual.m12()*scale);result[10]=(float)(-actual.m11()*scale);
        var origin=space.positionFromMc(camera.add(actual.m30(),actual.m31(),actual.m32()));
        result[12]=(float)origin.x;result[13]=(float)origin.y;result[14]=(float)origin.z;result[15]=1;
        return result;
    }
    private NativeThrowingHammerHeldSource(){}
}
