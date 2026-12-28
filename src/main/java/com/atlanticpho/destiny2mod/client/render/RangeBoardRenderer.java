package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.range.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid="destiny2mod",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class RangeBoardRenderer implements BlockEntityRenderer<RangeBoardEntity> {
    private static final net.minecraft.resources.ResourceLocation DIGITS=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/block/range_v2/source_digits.png");
    private final Font font;
    public RangeBoardRenderer(BlockEntityRendererProvider.Context context){font=context.getFont();}
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event){event.registerBlockEntityRenderer(RangeBlocks.BOARD_ENTITY.get(),RangeBoardRenderer::new);}
    @Override public void render(RangeBoardEntity board,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        pose.pushPose();try{pose.translate(.5,0,.5);
        float yaw=switch(board.getBlockState().getValue(RangeModelBlock.FACING)){case EAST->-90;case SOUTH->180;case WEST->90;default->0;};
        pose.mulPose(Axis.YP.rotationDegrees(yaw));pose.translate(-.5,0,-.5);
        if(board.distance())line(board.number(),.5,.68,.355,.022,0xfff2d67b,pose,buffers);
        else {
            digits(board.digits(true),1.0375f,.4375f,pose,buffers);
            digits(board.digits(false),.5475f,.29875f,pose,buffers);
            line("DPS",1.1625,.724,.42,.0105,0xffd2e4dc,pose,buffers);
            line("DMG",1.1625,.365,.42,.0105,0xffd2e4dc,pose,buffers);
        }
        }finally{pose.popPose();}
    }
    private void digits(String text,float top,float height,PoseStack pose,MultiBufferSource buffers){
        pose.pushPose();try{pose.translate(.294,top,.421);pose.mulPose(Axis.YP.rotationDegrees(180));
        var out=buffers.getBuffer(RenderType.entityTranslucentEmissive(DIGITS));float width=1.254375f/text.length();
        for(int i=0;i<text.length();i++){
            int digit=text.charAt(i)-'0';float x=-.6271875f+i*width,u=digit/10f,v=(digit+1)/10f;
            vertex(out,pose,x,0,u,0);vertex(out,pose,x,-height,u,1);vertex(out,pose,x+width,-height,v,1);vertex(out,pose,x+width,0,v,0);
        }
        }finally{pose.popPose();}
    }
    private void vertex(com.mojang.blaze3d.vertex.VertexConsumer out,PoseStack pose,float x,float y,float u,float v){out.addVertex(pose.last(),x,y,0).setColor(-1).setUv(u,v).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(),0,0,1);}
    private void line(String text,double x,double y,double z,double scale,int color,PoseStack pose,MultiBufferSource buffers){
        pose.pushPose();try{pose.translate(x,y,z);pose.mulPose(Axis.YP.rotationDegrees(180));
        int width=font.width(text);float s=(float)Math.min(scale,(scale>.02?1.6:1.65)/Math.max(1,width));pose.scale(s,-s,s);
        font.drawInBatch(text,-width/2f,0,color,false,pose.last().pose(),buffers,Font.DisplayMode.NORMAL,0,LightTexture.FULL_BRIGHT);}finally{pose.popPose();}
    }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(RangeBoardEntity board){
        return new net.minecraft.world.phys.AABB(board.getBlockPos()).inflate(board.distance()?.4:.6,.1,board.distance()?.4:.6);
    }
    @Override public int getViewDistance(){return 160;}
}
