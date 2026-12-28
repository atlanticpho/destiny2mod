package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.render.armor.*;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Quaternionf;

/** Menu-only skeleton. No live player model or player-animation mixin is rendered. */
final class GuardianPreview {
 private net.minecraft.client.model.PlayerModel<net.minecraft.client.player.AbstractClientPlayer> skin;
 private boolean slimSkin;
 private float effectAge=-1;private boolean effectPowered;
 void effects(float age,boolean powered){effectAge=age;effectPowered=powered;}
 private record Arm(Matrix4f upper,Matrix4f lower,Vector3f hand) {}
 private static Arm arm(float side,Vector3f hand,Vector3f pole) {
  Vector3f shoulder=new Vector3f(side*.3125f,.125f,0), direction=new Vector3f(hand).sub(shoulder);
  float distance=Math.clamp(direction.length(),.126f,.624f);direction.normalize();
  float along=(.25f*.25f-.375f*.375f+distance*distance)/(2*distance);
  Vector3f radial=new Vector3f(pole).sub(shoulder);radial.fma(-radial.dot(direction),direction).normalize();
  Vector3f elbow=new Vector3f(shoulder).fma(along,direction).fma((float)Math.sqrt(Math.max(0,.25f*.25f-along*along)),radial);
  Vector3f wrist=new Vector3f(shoulder).fma(distance,direction);
  Quaternionf upper=new Quaternionf().rotationTo(new Vector3f(0,1,0),new Vector3f(elbow).sub(shoulder).normalize());
  Quaternionf lower=new Quaternionf().rotationTo(new Vector3f(0,1,0),new Vector3f(wrist).sub(elbow).normalize());
  return new Arm(new Matrix4f().translation(shoulder).rotate(upper),new Matrix4f().translation(elbow).rotate(lower).translate(0,-.25f,0),wrist);
 }
 private record Stance(Arm right,Arm left,Quaternionf aim){
        Stance(Vector3f right,Vector3f left,Vector3f forward){
            this(arm(-1,right,new Vector3f(-.7f,.5f,.05f)),arm(1,left,new Vector3f(.7f,.5f,.05f)),
                    new Quaternionf().rotationTo(new Vector3f(0,0,-1),forward.normalize()));
        }
    }
    private static final Stance DEFAULT=new Stance(new Vector3f(-.35f,.747f,-.025f),new Vector3f(.35f,.747f,-.025f),new Vector3f(0,0,-1));
    private static final Stance TITAN=new Stance(new Vector3f(-.17f,.53f,-.28f),new Vector3f(.28f,.66f,-.36f),new Vector3f(.95f,.27f,-.17f));
    private static final Stance HUNTER=new Stance(new Vector3f(-.47f,.43f,-.15f),new Vector3f(.40f,.43f,-.2f),new Vector3f(-.72f,-.60f,-.34f));
    private static final Stance WARLOCK=new Stance(new Vector3f(-.37f,.70f,-.10f),new Vector3f(.42f,.35f,-.2f),new Vector3f(-.30f,.94f,-.17f));
    private static final ArmorSlot[] SLOTS=ArmorSlot.values();
    static ArmorArtAssets.Art presetArt(GuardianClass preset,ArmorSlot slot){
  String set=switch(preset){case TITAN->"brave_titan";case HUNTER->"daring_hunter";case WARLOCK->"wise_warlock";};
  return ArmorArtAssets.get(set+"/"+(preset==GuardianClass.HUNTER?"female":"male")+"/"+slot.suffix);
 }
 void draw(GuiGraphics g,int x,int bottom,float size,float yaw,GuardianClass preset,ArmorSlot focus){draw(g,x,bottom,size,yaw,preset,focus,net.minecraft.world.item.ItemStack.EMPTY);}
 void draw(GuiGraphics g,int x,int bottom,float size,float yaw,GuardianClass preset,ArmorSlot focus,net.minecraft.world.item.ItemStack override){
  var mc=Minecraft.getInstance();if(mc.player==null)return;
        var stance=switch(preset){case null->DEFAULT;case TITAN->TITAN;case HUNTER->HUNTER;case WARLOCK->WARLOCK;};
        Arm ra=stance.right(),la=stance.left();
  if(preset!=null){var b=SelectionPoseAssets.bounds(preset);if(b!=null){size=Math.min(size,Math.min(307f/Math.max(.1f,b[3]-b[0]),309f/Math.max(.1f,b[4]-b[1])));x=Math.round(161.5f-size*(b[0]+b[3])*.5f);bottom=Math.round(170.5f-size*(b[1]+b[4])*.5f+size*1.5f);}}
  g.flush();var pose=g.pose();pose.pushPose();try{pose.translate(x,bottom-size*1.5,140);pose.scale(size,size,-size);pose.mulPose(Axis.YP.rotationDegrees(preset==null?yaw:0));
  Lighting.setupForEntityInInventory();var buffers=mc.renderBuffers().bufferSource();
  var equippedArt=preset==null?new ArmorArtAssets.Art[SLOTS.length]:null;
        if(preset==null){
   boolean slim=mc.player.getSkin().model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM;
   if(skin==null||slim!=slimSkin){slimSkin=slim;skin=new net.minecraft.client.model.PlayerModel<>(mc.getEntityModels().bakeLayer(slim?net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM:net.minecraft.client.model.geom.ModelLayers.PLAYER),slim);}
   skin.setAllVisible(true);
   int armCoverage=0;
   ArmorArtAssets.Art chest=null,glove=null;
   for(var slot:SLOTS){
    var equipped=ArmorPlayerLayer.art(mc.player,slot==focus&&!override.isEmpty()?override:ArmorEquipment.get(mc.player,slot));
    equippedArt[slot.ordinal()]=equipped;
            if(equipped==null)continue;
    if(slot==ArmorSlot.GAUNTLET||slot==ArmorSlot.CHEST)armCoverage|=equipped.armCoverage();
    if(slot==ArmorSlot.CHEST)chest=equipped;
    if(slot==ArmorSlot.GAUNTLET)glove=equipped;
    switch(slot){
    case HEAD->{skin.head.visible=false;skin.hat.visible=false;}
    case CHEST->{skin.body.visible=false;skin.jacket.visible=false;}

    case LEGS->{skin.leftLeg.visible=false;skin.rightLeg.visible=false;skin.leftPants.visible=false;skin.rightPants.visible=false;}
    default->{}
   }
   }
   var fit=FittedArm.select(chest,glove);
   ArmorBodyMask.arms(skin,fit==null?armCoverage:3);
   if(fit!=null){
    var surface=buffers.getBuffer(RenderType.entityCutoutNoCull(mc.player.getSkin().texture()));
                pose.pushPose();try{pose.mulPose(fit.lower()?ra.lower:ra.upper);
    fit.draw(mc.player,false,pose,surface,LightTexture.FULL_BRIGHT);}finally{pose.popPose();}
                pose.pushPose();try{pose.mulPose(fit.lower()?la.lower:la.upper);
    fit.draw(mc.player,true,pose,surface,LightTexture.FULL_BRIGHT);}finally{pose.popPose();}
   }
   skin.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(mc.player.getSkin().texture())),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
  }
  for(var slot:SLOTS){
   ArmorArtAssets.Art art;
            if(preset==null)art=equippedArt[slot.ordinal()];
   else art=presetArt(preset,slot);
   if(art==null)continue;int color=focus==null||slot==focus?-1:0xffbbbbbb;
   for(var batch:art.batches()){
                pose.pushPose();try{
    if(preset!=null){String key=switch(batch.bone()){case "right_arm"->batch.segment().equals("lower")?"right_forearm":"right_upper_arm";case "left_arm"->batch.segment().equals("lower")?"left_forearm":"left_upper_arm";case "head"->"head";case "right_leg"->"right_leg";case "left_leg"->"left_leg";default->"body";};pose.mulPose(SelectionPoseAssets.get(preset,key));}
    switch(batch.bone()){
     case "right_arm"->pose.mulPose(batch.segment().equals("lower")?ra.lower:ra.upper);
     case "left_arm"->pose.mulPose(batch.segment().equals("lower")?la.lower:la.upper);
     case "right_leg"->pose.translate(-.11875,.75,0);
     case "left_leg"->pose.translate(.11875,.75,0);
    }
    try(var mesh=batch.mesh().pose(pose.last())){
     mesh.emit(buffers.getBuffer(RenderType.entityCutoutNoCull(art.texture())),color,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT);
     if(art.emissiveTexture()!=null)
      mesh.emit(buffers.getBuffer(ArmorEmissionRenderType.get(art.emissiveTexture())),color,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT);
    }
                }finally{pose.popPose();}
   }
  }
  if(preset!=null){pose.pushPose();try{pose.mulPose(SelectionPoseAssets.get(preset,"weapon_"+(preset==GuardianClass.TITAN?"sweetbusiness":preset==GuardianClass.HUNTER?"sunshot":"riskrunner")));pose.translate(ra.hand.x,ra.hand.y,ra.hand.z);
            pose.mulPose(stance.aim());ClassWeaponPreview.draw(pose,buffers,preset,effectAge,effectPowered);
            }finally{pose.popPose();}
        }
        buffers.endBatch();com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);
        }finally{pose.popPose();Lighting.setupFor3DItems();}
 }
}
