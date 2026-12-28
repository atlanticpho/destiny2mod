package com.atlanticpho.destiny2mod.client.patrol;

import com.atlanticpho.destiny2mod.patrol.PatrolStationEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class PatrolStationRenderer extends GeoEntityRenderer<PatrolStationEntity> {
    private static ResourceLocation asset(String p){return ResourceLocation.fromNamespaceAndPath("destiny2mod",p);}
    public PatrolStationRenderer(EntityRendererProvider.Context context){super(context,new GeoModel<>(){
        @Override public ResourceLocation getModelResource(PatrolStationEntity e){return asset("geo/patrol/"+(e.kind()==0?"patrol_beacon":e.kind()==1?"scan_point":"reward_chest")+".geo.json");}
        @Override public ResourceLocation getTextureResource(PatrolStationEntity e){return asset("textures/entity/patrol/"+(e.kind()==0?"patrol_beacon":"patrol_station")+".png");}
        @Override public ResourceLocation getAnimationResource(PatrolStationEntity e){return asset("animations/fallen_static.animation.json");}
    });shadowRadius=.18f;}
    @Override public void render(PatrolStationEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(e.kind()!=0&&!PatrolClient.owns(e.ownerId()))return;
        super.render(e,yaw,partial,pose,buffers,light);
        boolean target=PatrolClient.target(e.blockPosition());double dist=entityRenderDispatcher.distanceToSqr(e);
        if((target||e.kind()==0)&&dist<80*80){
            pose.pushPose();pose.translate(0,e.kind()==0?1.65:1.1,0);pose.mulPose(entityRenderDispatcher.cameraOrientation());pose.scale(.018f,-.018f,.018f);
            String text=target?"◇ "+(e.kind()==1?(PatrolClient.state.getInt("Kind")==4?"调查":PatrolClient.state.getInt("Kind")==5?"取样":"扫描"):e.kind()==2?"领取奖励":"巡逻信标"):"◇ 巡逻";
            var font=getFont();float x=-font.width(text)/2f;font.drawInBatch(Component.literal(text),x,0,target?0xff9ef3d0:0xffe2eded,false,pose.last().pose(),buffers,net.minecraft.client.gui.Font.DisplayMode.SEE_THROUGH,0x33102028,LightTexture.FULL_BRIGHT);pose.popPose();
        }
    }
}
