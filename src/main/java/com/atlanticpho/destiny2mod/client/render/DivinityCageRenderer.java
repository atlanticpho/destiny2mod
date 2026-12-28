package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.entity.DivinityCageEntity;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Target-attached MC precision surface, composed after the Iris world pass
 * with the overload sequence geometry1 model and its three material inputs. */
public final class DivinityCageRenderer extends EntityRenderer<DivinityCageEntity> {
    private static final ResourceLocation BEAM=ResourceLocation.parse("destiny2_gunpack:weapon_4103414242");
    public static final long[] workDraws=new long[15];
    public static long modelTriangles,renderedCages,maskedCages,pulsedCages;
    public DivinityCageRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=0;}
    @Override public void render(DivinityCageEntity entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        super.render(entity,yaw,partial,pose,buffers,light);
    }
    static void field(DivinityCageEntity entity,PoseStack pose,MultiBufferSource.BufferSource buffers,Vec3 camera,float partial){
        long now=entity.level().getGameTime();
        var host=entity.target();
        if(host==null||!host.isAlive()||host.isRemoved()||entity.until()<=now)return;
        var profile=NativeWeaponEffectDefinitions.beam(BEAM);
        if(profile==null||profile.fieldLayer==null||profile.field_model==null)return;
        var center=entity.center(partial);
        var eye=camera.subtract(center);
        int seed=entity.getUUID().hashCode();
        float age=Math.max(0,((now-entity.born())+partial)*.05f);
        long last=entity.pulse();
        pose.pushPose();
        try{
            pose.translate(center.x,center.y,center.z);
            var core=OverloadParticle.sample(seed,age,false);
            var type=NativePerkParticles.fieldType(profile.fieldLayer,core);
            if(type==null){WeaponResourcePreparation.requestEffects(BEAM);return;}
            var values=new float[profile.fieldLayer.vertices.length*2];
            profile.field_model.emit(profile.fieldLayer,pose,buffers.getBuffer(type),eye,entity.radius(),values);
            buffers.endBatch(type);
            modelTriangles+=profile.fieldLayer.indices.length/3;maskedCages++;renderedCages++;

            // The server publishes group 3 on the B720FA9F threshold crossing.
            if(last==Long.MIN_VALUE||last<entity.born()||last>now)return;
            float elapsed=((now-last)+partial)*.05f;
            var mc=net.minecraft.client.Minecraft.getInstance();
            if(profile.field_model.secondary!=null)for(var work:profile.field_model.secondary){
                if(work.work==14)continue;
                workDraws[work.work]+=work.emit(pose,buffers,seed^Long.hashCode(last),elapsed,eye,
                        mc.player!=null&&mc.player.getId()==entity.casterId());
            }
            if(elapsed>=OverloadParticle.BURST_SECONDS)return;
            var burst=OverloadParticle.sample(seed^Long.hashCode(last),elapsed,true);
            type=NativePerkParticles.fieldType(profile.fieldLayer,burst);
            if(type==null)return;
            profile.field_model.emit(profile.fieldLayer,pose,buffers.getBuffer(type),eye,entity.radius()*burst.scale(),values);
            buffers.endBatch(type);
            pulsedCages++;
        }finally{pose.popPose();}
    }
    @Override public ResourceLocation getTextureLocation(DivinityCageEntity entity){return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;}
}
