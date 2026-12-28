package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.armor.OrbOfPower;
import com.atlanticpho.destiny2mod.client.effects.SnowstormEffects;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
/** Same world particle phase as the accepted arc effects, so shader depth stays consistent. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class OrbRenderer extends EntityRenderer<OrbOfPower> {
 private static final Set<UUID> HIDDEN=new HashSet<>();
 private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(65536));
 public OrbRenderer(EntityRendererProvider.Context c){super(c);}
 public static void collected(UUID id){HIDDEN.add(id);}
 @Override protected boolean shouldShowName(OrbOfPower orb){
  var player=net.minecraft.client.Minecraft.getInstance().player;
  return player!=null&&!HIDDEN.contains(orb.getUUID())&&player.distanceToSqr(orb)<=144&&super.shouldShowName(orb);
 }
 @net.neoforged.bus.api.SubscribeEvent public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){
  if(e.getLevel().isClientSide&&e.getEntity() instanceof OrbOfPower orb)HIDDEN.remove(orb.getUUID());
 }
 public ResourceLocation getTextureLocation(OrbOfPower e){return ResourceLocation.parse("destiny2mod:textures/particle/light_core.png");}
 @net.neoforged.bus.api.SubscribeEvent public static void draw(net.neoforged.neoforge.client.event.RenderLevelStageEvent e){
  if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed())return;
  if(e.getStage()!=net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
  var mc=net.minecraft.client.Minecraft.getInstance();if(mc.level==null)return;
  var camera=e.getCamera().getPosition();var pose=e.getPoseStack();float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
  try{for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).orbs())if(entity instanceof OrbOfPower orb&&!orb.breach()&&!HIDDEN.contains(orb.getUUID())&&orb.distanceToSqr(camera)<64*64&&e.getFrustum().isVisible(orb.getBoundingBox().inflate(.5))){
   var position=orb.position().add(0,.16+Math.sin((orb.tickCount+partial)*.12)*.035,0);pose.pushPose();try{pose.translate(position.x-camera.x,position.y-camera.y,position.z-camera.z);
   SnowstormEffects.draw("orb_of_power",orb.tickCount+partial,true,orb.getId(),pose,BUFFERS,camera.subtract(position));SnowstormEffects.draw("orb_halo",orb.tickCount+partial,true,orb.getId(),pose,BUFFERS,camera.subtract(position));}finally{pose.popPose();}
  }}finally{BUFFERS.endBatch();}
 }
 @net.neoforged.bus.api.SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e){HIDDEN.clear();}
}
