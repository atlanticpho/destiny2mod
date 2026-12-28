package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Own C34226 main-view material path on the actual paid MC roaming prop.
 * No Work5 exists in C33606. Stage0/7 are the original model parts themselves.
 * 4474 is an explicit actual remaining-super-budget bridge, not recovered heat. */
final class NativeHammerOfSolHeldSource {
    private static NativeSolarGrenadeFactory.Resources resources;
    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException {
        clear();
        resources=actual;
    }
    static void clear(){resources=null;}
    static boolean supports(long hash){return hash==2747500761L&&NativeHammerOfSolCastHeldSourceAssetPins.RUNTIME_ADMITTED;}
    static boolean ready(int owner,long cast){return resources!=null&&NativeHammerOfSolPresentation.heldSourceActive(owner,cast);}
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,
            NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent)throws IOException {
        if(!supports(held.inventoryHash()))throw new IllegalArgumentException("Unselected Hammer of Sol held source");
        // No separate original FP binding has been proved for this super.
        if(held.view()!=NativeSkillMeshAssets.View.TP)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||held.level()!=mc.level||held.frame()!=GuardianPoseSockets.frame()
                ||held.cast()<=0||!Float.isFinite(held.sourceTime())||held.sourceTime()<0)
            throw new IllegalStateException("Current same-cast paid roaming prop capture required");
        var owner=mc.level.getEntity(held.ownerId());
        if(owner==null||owner.isRemoved()||!owner.isAlive()||!ready(held.ownerId(),held.cast()))return;
        var inputs=new LinkedHashMap<String,float[]>(NativeHammerOfSolPresentation.heldSourceInputs(held.ownerId(),held.cast()));
        float[] remaining=inputs.get("4474A41E");
        if(remaining==null||remaining.length!=4)throw new IllegalStateException("Explicit actual MC remaining-super fraction required; no unknown fallback");
        for(float value:remaining)if(!Float.isFinite(value)||value<0||value>1)
            throw new IllegalArgumentException("Actual remaining-super-budget fraction outside MC policy");
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        int submitted=meshes.heldSource("80C34226",pose,inputs,Map.of(),shared,targets,scene,transparent,sourceModelToSourceWorld(held,space),false);

    }
    /** Original converted prop frame R*source/U -> its actual final MC draw
     * -> source world. This bridge changes no MC skeleton or source model size. */
    static float[] sourceModelToSourceWorld(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space){
        Matrix4f actual=held.heldLocalBlocksToWorldRelative();Vec3 camera=held.cameraOrigin();
        if(!actual.isFinite()||!Double.isFinite(camera.x)||!Double.isFinite(camera.y)||!Double.isFinite(camera.z))
            throw new IllegalArgumentException("Finite actual held transform required");
        float[] out=new float[16];
        Vector3f[] axes={new Vector3f(0,0,-1),new Vector3f(1,0,0),new Vector3f(0,-1,0)};
        for(int column=0;column<3;column++){
            var mc=actual.transformDirection(axes[column]);
            Vec3 source=space.vectorFromMc(new Vec3(mc.x,mc.y,mc.z)).scale(1./NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            out[column*4]=(float)source.x;out[column*4+1]=(float)source.y;out[column*4+2]=(float)source.z;
        }
        var t=actual.getTranslation(new Vector3f());var origin=space.positionFromMc(camera.add(t.x,t.y,t.z));
        out[12]=(float)origin.x;out[13]=(float)origin.y;out[14]=(float)origin.z;out[15]=1;return out;
    }
    private NativeHammerOfSolHeldSource(){}
}
