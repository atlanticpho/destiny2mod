package com.atlanticpho.destiny2mod.world.quarry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid="destiny2mod",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class QuarryRingRenderer implements BlockEntityRenderer<QuarryRing.Anchor> {
    private static final ResourceLocation METAL=ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(QuarryRing.TYPE.get(),ctx->new QuarryRingRenderer());
    }
    @Override public int getViewDistance(){return 224;}
    @Override public AABB getRenderBoundingBox(QuarryRing.Anchor anchor){return new AABB(anchor.getBlockPos()).inflate(10);}
    @Override public void render(QuarryRing.Anchor anchor,float partial,PoseStack poses,MultiBufferSource buffers,int light,int overlay) {
        var state=anchor.getBlockState();
        var site=QuarryRing.sites[state.getValue(QuarryRing.SITE)];
        poses.pushPose();
        poses.translate(.5,0,.5);
        poses.mulPose(Axis.YP.rotationDegrees(-90f*state.getValue(QuarryRing.TURN)));
        poses.translate(-.5,0,-.5);
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(METAL));
        var pose=poses.last();
        float pulse=.91f+.09f*(float)Math.sin((anchor.getLevel().getGameTime()+partial)*.22);
        var normal=new org.joml.Vector3f();
        for (var face:site.faces()) {
            pose.transformNormal(face.nx(),face.ny(),face.nz(),normal);
            var v=face.vertices();
            int rgb=face.rgb();
            float f=face.glow()?pulse:1;
            int red=(int)((rgb>>16)*f),green=(int)(((rgb>>8)&255)*f),blue=(int)((rgb&255)*f);
            int packed=face.glow()?LightTexture.FULL_BRIGHT:light;
            for (int j=0;j<4;j++) {
                out.addVertex(pose,v[j*3],v[j*3+1],v[j*3+2]).setColor(red,green,blue,255)
                    .setUv(j==0||j==3?0:1,j<2?0:1).setOverlay(overlay).setLight(packed)
                    .setNormal(normal.x,normal.y,normal.z);
            }
        }
        poses.popPose();
    }
}