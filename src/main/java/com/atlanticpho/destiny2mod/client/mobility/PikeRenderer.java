package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.atlanticpho.destiny2mod.mobility.PikeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

final class PikeRenderer extends EntityRenderer<PikeEntity> {
    PikeRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=.85f;}
    @Override public ResourceLocation getTextureLocation(PikeEntity bike){
        return PikeAssets.body(bike).levels[0][0].color();
    }
    @Override public void render(PikeEntity bike,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light){
        var body=PikeAssets.body(bike);
        int lod=entityRenderDispatcher.distanceToSqr(bike)>24*24?1:0;
        stack.pushPose();
        try{
            stack.mulPose(Axis.YP.rotationDegrees(-yaw));
            FixedMesh.drawCharts(body.levels[lod],stack.last(),buffers,light,null,null,null,null);
        }finally{stack.popPose();}
        super.render(bike,yaw,partial,stack,buffers,light);
    }
}