package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.atlanticpho.destiny2mod.client.resource.InternalAssetLoader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

/** Native reload-round mesh and original atlas, centered by the asset pipeline. */
public final class MountaintopGrenadeRenderer extends EntityRenderer<MountaintopGrenade> {
    private static final ResourceLocation TEXTURE=ResourceLocation.parse("destiny2_gunpack:textures/gun/uv/mountaintop.png");
    public MountaintopGrenadeRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public void render(MountaintopGrenade entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        if(RenegadesEnergyRenderer.bolt(entity,partial,pose,buffers)){super.render(entity,yaw,partial,pose,buffers,light);return;}
        var texture=entity.projectileTexture();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partial,entity.yRotO,entity.getYRot())-180));
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partial,entity.xRotO,entity.getXRot())));
        pose.scale(-1,-1,1);
        pose.translate(0,-1.5,0); // BedrockModel adds 24/16 to a root bone's Y.
        var previousSurface=GunSurfaceProfiles.current;
        var previousMesh=com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE;
        boolean previousFirstPerson=GunSurfaceProfiles.firstPerson;
        try {
            GunSurfaceProfiles.firstPerson=false;
            GunSurfaceProfiles.current=new GunSurfaceProfiles.Surface(texture,null,false);
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE=MeshRenderTypes.entityCutoutTriangles(texture);
            InternalAssetLoader.getBedrockModel(entity.projectileModel()).ifPresent(model->
                model.render(pose,ItemDisplayContext.NONE,RenderType.entityCutout(texture),light,OverlayTexture.NO_OVERLAY));
        } finally {
            GunSurfaceProfiles.current=previousSurface;
            GunSurfaceProfiles.firstPerson=previousFirstPerson;
            com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE=previousMesh;
            pose.popPose();
        }
        super.render(entity,yaw,partial,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(MountaintopGrenade entity){return entity.projectileTexture();}
}
