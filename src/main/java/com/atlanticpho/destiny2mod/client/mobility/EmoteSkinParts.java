package com.atlanticpho.destiny2mod.client.mobility;

import java.util.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Quaternionf;
import com.atlanticpho.destiny2mod.client.render.HingedMesh;

/** Consume exact MC skin hinges, including the installed PlayerAnimator path.
 * Geometry and UVs come from the actual model, including slim arms and skin overlays.
 */
public final class EmoteSkinParts {
    private record Bend(float pivot,Quaternionf rotation,Quaternionf seam,boolean upper){}
    private static final Bend REST_ARM=new Bend(.25f,new Quaternionf(),new Quaternionf(),false);
    private static final Map<ModelPart,Bend> BENDS=new WeakHashMap<>();
    private static final Map<ModelPart,HingedMesh> MESHES=new WeakHashMap<>();
    public static void track(HumanoidModel<?> m,EmoteClient.Sample sample,net.minecraft.world.entity.LivingEntity entity,float partial){
        NativeHunterGoldenThirdPersonHands.track(m,sample,entity);
        NativeBladeBarrageThirdPersonHands.track(m,entity,partial);
        PlayerModel<?> player=m instanceof PlayerModel<?> p?p:null;
        put(m.leftArm,player==null?null:player.leftSleeve,"leftArm",.25f,sample);
        put(m.rightArm,player==null?null:player.rightSleeve,"rightArm",.25f,sample);
        put(m.leftLeg,player==null?null:player.leftPants,"leftLeg",.375f,sample);
        put(m.rightLeg,player==null?null:player.rightPants,"rightLeg",.375f,sample);
        put(m.body,player==null?null:player.jacket,"torso",.375f,sample);
    }
    public static void prepare(PlayerModel<?> model){
        for(var part:java.util.List.of(model.leftArm,model.rightArm,model.leftSleeve,model.rightSleeve))
            MESHES.put(part,HingedMesh.bake(part,.25f,false));
        for(var part:java.util.List.of(model.body,model.jacket,model.leftLeg,model.rightLeg,model.leftPants,model.rightPants))
            MESHES.put(part,HingedMesh.bake(part,.375f,false));
    }
    private static void put(ModelPart p,ModelPart outer,String name,float pivot,EmoteClient.Sample sample){
        var rotation=EmoteClient.joint(sample,name);
        if(rotation==null){BENDS.remove(p);if(outer!=null)BENDS.remove(outer);return;}
        var bend=new Bend(pivot,rotation,new Quaternionf().slerp(rotation,.5f),name.equals("torso"));
        BENDS.put(p,bend);if(outer!=null)BENDS.put(outer,bend);
    }
    public static boolean render(ModelPart part,PoseStack pose,VertexConsumer buffer,int light,int overlay,int color){
        int covered=com.atlanticpho.destiny2mod.client.render.armor.ArmorBodyMask.armCoverage(part);
        if(covered==0 && NativeHunterGoldenThirdPersonHands.render(part,pose,buffer,light,overlay,color))return true;
        if(covered==0 && NativeBladeBarrageThirdPersonHands.render(part,pose,buffer,light,overlay,color))return true;
        var active=BENDS.get(part);
        if(covered==0&&(active==null||Math.abs(active.rotation.x())+Math.abs(active.rotation.y())+Math.abs(active.rotation.z())<.0001))return false;
        var bend=active!=null?active:REST_ARM;
        if(!part.visible||part.skipDraw)return true;
        var quads=MESHES.computeIfAbsent(part,p->HingedMesh.bake(p,bend.pivot,false));if(quads.isEmpty())return false;
        try(var rest=com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.beginModelPart(part,buffer)){
            pose.pushPose();
            try{
                part.translateAndRotate(pose);
                try(var geometry=com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.beginJointModelPartGeometry(part,pose.last(),buffer,bend.pivot,bend.rotation,bend.seam)){
                    quads.draw(pose.last(),buffer,color,overlay,light,covered,0,bend.upper,bend.rotation,bend.seam,geometry);
                }
            }finally{pose.popPose();}
        }
        return true;
    }
    public static void armHalfLocal(ModelPart part,boolean lower,PoseStack pose,VertexConsumer buffer,int light,int overlay) {
        var quads=MESHES.computeIfAbsent(part,p->HingedMesh.bake(p,.25f,false));
        quads.draw(pose.last(),buffer,-1,overlay,light,lower?1:2,0,false,null,null,null);
    }
}
