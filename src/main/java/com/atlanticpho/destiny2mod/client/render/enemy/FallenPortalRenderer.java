package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.fallen.FallenPortalEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;

/** Nine actual vanilla portal block models, including their animated texture. */
public final class FallenPortalRenderer extends EntityRenderer<FallenPortalEntity> {
    public FallenPortalRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public ResourceLocation getTextureLocation(FallenPortalEntity e){return TextureAtlas.LOCATION_BLOCKS;}
    @Override public void render(FallenPortalEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.translate(-1.5,0,-.5);
        var state=Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS,Direction.Axis.X);
        for(int y=0;y<3;y++)for(int x=0;x<3;x++){
            pose.pushPose();pose.translate(x,y,0);Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state,pose,buffers,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);pose.popPose();
        }
        pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
    }
}
