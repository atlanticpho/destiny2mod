package com.atlanticpho.destiny2mod.client.mobility;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
public final class SparrowRenderer extends EntityRenderer<SparrowEntity> {
 public SparrowRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=.7f;}
 @Override public ResourceLocation getTextureLocation(SparrowEntity entity){return SparrowAssets.COLOR;}
 @Override public void render(SparrowEntity entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  if(entity.collectionId().isEmpty())draw(pose,buffers,light,yaw);
  else {pose.pushPose();try{pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.translate(0,.12,-.485);com.atlanticpho.destiny2mod.client.collection.CollectionAssets.draw(entity.collectionAppearance(),pose,buffers,light,null);}finally{pose.popPose();}}
  super.render(entity,yaw,partial,pose,buffers,light);
 }
 public static void draw(PoseStack pose,MultiBufferSource buffers,int light,float yaw){
  var mesh=SparrowAssets.current();if(mesh==null)return;pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.translate(0,.12,-.485);
  try{FixedMesh.drawCharts(mesh,pose.last(),buffers,light,null,null,null,null);}
  finally{pose.popPose();}
 }
}
