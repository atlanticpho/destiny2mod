package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;

/** Exact own root0 named-grip point, not an inferred palm or camera offset.
 * 80C2E042 / 8080819D typed locator row768: name2E085C75, parent0.
 * Retained raw1296B SHA270c69c5a01d9ef427385f404f21bc02b35b0fd03aac6ffed8efc59fdaa8acc4.
 * The selected palette0 must transform this source-SU point before attachment.
 */
public final class NativeHunterGoldenSourceGrip {
    public static Vector3f sourceSU(){
        return new Vector3f(Float.intBitsToFloat(0xBDCAA414),
            Float.intBitsToFloat(0xBD1014BD),Float.intBitsToFloat(0x3D219A5C));
    }
    /** C maps the original model axes; U converts source lengths only once.
     * The real binding matrix is then applied, including its original grip.
     * This method is TP metric; FP's explicit38px bridge is handled separately.
     */
    public static Vector3f inLocator(NativeSkillMeshAssets.Binding binding,Vector3f animatedSourceGripSU){
        if(binding==null||animatedSourceGripSU==null||!animatedSourceGripSU.isFinite()
            ||!"80C3342C".equals(binding.mesh().sourceModelTag()))return null;
        var p=new Vector3f(animatedSourceGripSU.y,-animatedSourceGripSU.z,-animatedSourceGripSU.x)
            .mul(1f/(float)NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        return binding.meshToLocator().transformPosition(p);
    }
    /** The four admitted TP bindings share one original mesh-to-locator frame.
     * Resolve that actual common frame, rather than guess which cast curve is
     * borrowed for an unregistered completed body. Its palette comes only from
     * the owned controller API; no body pose or independent clock is sampled.
     */
    public static Vector3f currentThirdPersonInLocator(Player player,float partial){
        if(!(player instanceof AbstractClientPlayer actor)||!Float.isFinite(partial))return null;
        var source=NativeHunterGoldenHeldSource.currentGripInSourceModel(actor,false,partial);
        if(source==null)return null;
        return inLocator(NativeSkillMeshAssets.crackshot(),source);
    }
    /** Current original opaque surface in the same metric locator frame as
     * currentThirdPersonInLocator. The completed MC contact solver owns the
     * adaptation; neither source palette nor original held binding is edited. */
    public static com.atlanticpho.destiny2mod.client.animation.NativeHunterGoldenPoseClearance.Surface
            currentThirdPersonSurfaceInLocator(Player player,float partial){
        if(!(player instanceof AbstractClientPlayer actor)||!Float.isFinite(partial))return null;
        var source=NativeHunterGoldenHeldSource.currentThirdPersonOpaqueInSourceModel(actor,partial);
        var framing=NativeHunterGoldenHeldSource.currentThirdPersonFramingInSourceModel(actor,partial);
        if(source==null||framing==null)return null;
        var selected=NativeSkillMeshAssets.crackshot();
        if(selected==null)return null;
        float[] points=new float[source.length];var p=new Vector3f();
        for(int i=0;i<source.length;i+=3){
            p.set(source[i+1],-source[i+2],-source[i]).div(NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            selected.meshToLocator().transformPosition(p);points[i]=p.x;points[i+1]=p.y;points[i+2]=p.z;
        }
        var forward=selected.meshToLocator().transformDirection(new Vector3f(0,0,-1)).normalize();
        float[] front=new float[framing.length];
        for(int i=0;i<framing.length;i+=3){
            p.set(framing[i+1],-framing[i+2],-framing[i]).div(NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            selected.meshToLocator().transformPosition(p);front[i]=p.x;front[i+1]=p.y;front[i+2]=p.z;
        }
        return new com.atlanticpho.destiny2mod.client.animation.NativeHunterGoldenPoseClearance.Surface(points,forward,front);
    }
    private NativeHunterGoldenSourceGrip(){}
}
