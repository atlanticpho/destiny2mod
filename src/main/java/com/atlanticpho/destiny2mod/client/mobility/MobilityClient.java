package com.atlanticpho.destiny2mod.client.mobility;
import com.atlanticpho.destiny2mod.mobility.*;
import com.atlanticpho.destiny2mod.client.ghost.GhostClient;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.*;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class MobilityClient {
 public static final KeyMapping SPARROW=new KeyMapping("key.destiny2mod.sparrow",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_X,"key.categories.destiny2mod");
 public static final KeyMapping[] GESTURES={gestureKey("left",GLFW.GLFW_KEY_LEFT),gestureKey("right",GLFW.GLFW_KEY_RIGHT),gestureKey("front",GLFW.GLFW_KEY_UP),gestureKey("back",GLFW.GLFW_KEY_DOWN)};
 private static KeyMapping gestureKey(String name,int key){return new KeyMapping("key.destiny2mod.sparrow_gesture_"+name,KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,key,"key.categories.destiny2mod");}
 private static CameraType previous,automatic;private static int ticks;private static boolean riding,cameraActive;
 private static boolean leftDown,rightDown,jumpDown;private static int lastLeft=-100,lastRight=-100;
 private static MobilityStatus status;private static net.minecraft.client.multiplayer.ClientLevel statusLevel;private static long statusTick;
 public static void receiveStatus(MobilityStatus value){status=value;statusLevel=Minecraft.getInstance().level;statusTick=statusLevel==null?0:statusLevel.getGameTime();}
 public static String summonReason(){var mc=Minecraft.getInstance();var ghost=GhostClient.ownGhost();
  if(mc.player!=null&&com.atlanticpho.destiny2mod.ghost.GhostInteraction.target(mc.player)!=null)return "瞄准目标时优先交互";
  if(mc.player!=null&&MobilityService.parkedTarget(mc.player)!=null)return "骑乘已停靠快雀";
  return status==null||statusLevel!=mc.level||ghost==null||status.ghostId()!=ghost.getId()||mc.level.getGameTime()-statusTick>30?"检查召唤空间…":status.reason();}
 @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
 public static final class Registration {
  @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(SPARROW);for(var key:GESTURES)e.register(key);}
  @SubscribeEvent public static void resources(RegisterClientReloadListenersEvent e){e.registerReloadListener(new SparrowAssets());e.registerReloadListener(new PikeAssets());e.registerReloadListener(new SparrowExhaust());e.registerReloadListener(new SparrowPresentationClient());}
  @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MobilityEntities.SPARROW.get(),SparrowRenderer::new);
   for(var type:pikeTypes())e.registerEntityRenderer(type,PikeRenderer::new);}
 }
 @SubscribeEvent public static void endFrame(RenderFrameEvent.Post event){
  NativeBladeBarrageThirdPersonHands.endFrame();
  NativeHunterGoldenThirdPersonHands.endFrame();
 }
 static java.util.List<net.minecraft.world.entity.EntityType<PikeEntity>> pikeTypes(){
  return java.util.List.of(MobilityEntities.PIKE.get(),MobilityEntities.HEAVY_PIKE.get());
 }
 public static void summon(){NetworkHandler.sendToServer(new MobilityRequest(MobilityRequest.SUMMON,0,0,false));}
 @SubscribeEvent public static void tick(ClientTickEvent.Post event){
  SparrowPresentationClient.tick();
  var mc=Minecraft.getInstance();boolean now=mc.player!=null&&mc.player.getVehicle() instanceof SparrowEntity;
  boolean cameraNow=now||mc.player!=null&&(EmoteClient.sample(mc.player,0)!=null||com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.active(mc.player));
  if(cameraNow&&!cameraActive){previous=mc.options.getCameraType();automatic=CameraType.THIRD_PERSON_BACK;mc.options.setCameraType(automatic);}
  if(!cameraNow&&cameraActive){if(previous!=null&&mc.options.getCameraType()==automatic)mc.options.setCameraType(previous);previous=automatic=null;}cameraActive=cameraNow;riding=now;
  while(SPARROW.consumeClick())if(mc.player!=null&&mc.screen==null){
   NetworkHandler.sendToServer(new MobilityRequest(MobilityRequest.RECALL,0,0,false));
  }
  ticks++;
  for(int i=0;i<GESTURES.length;i++)while(GESTURES[i].consumeClick())if(now&&mc.screen==null)
   NetworkHandler.sendToServer(new MobilityRequest(MobilityRequest.GESTURE,i,0,false));
  if(now){boolean enabled=mc.screen==null;
   int forward=enabled?(mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0):0;
   int turn=enabled?(mc.options.keyRight.isDown()?1:0)-(mc.options.keyLeft.isDown()?1:0):0;
   boolean left=enabled&&mc.options.keyLeft.isDown(),right=enabled&&mc.options.keyRight.isDown(),jump=enabled&&mc.options.keyJump.isDown();
   int dodge=0;
   if(left&&!leftDown){if(ticks-lastLeft<=6){dodge=-1;lastLeft=-100;}else lastLeft=ticks;}
   if(right&&!rightDown){if(ticks-lastRight<=6){dodge=1;lastRight=-100;}else lastRight=ticks;}
   if(jump&&!jumpDown)NetworkHandler.sendToServer(new MobilityRequest(MobilityRequest.DISMOUNT,0,0,false));
   boolean armed=mc.player.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.PikeEntity;
   if(armed&&enabled&&ticks%2==0&&mc.options.keyAttack.isDown())
    NetworkHandler.sendToServer(new MobilityRequest(MobilityRequest.FIRE,0,0,mc.options.keyUse.isDown()));
   if(ticks%2==0||dodge!=0||left!=leftDown||right!=rightDown)
    NetworkHandler.sendToServer(new MobilityRequest(MobilityRequest.INPUT,forward,turn,enabled&&mc.options.keyUse.isDown()&&!(armed&&mc.options.keyAttack.isDown()),!enabled||!armed&&mc.options.keyAttack.isDown(),dodge));
   leftDown=left;rightDown=right;jumpDown=jump;
   if(!enabled)lastLeft=lastRight=-100;
  }else{leftDown=rightDown=jumpDown=false;lastLeft=lastRight=-100;}
 }
 @SubscribeEvent public static void onPikeJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
  if(event.getLevel().isClientSide()&&event.getEntity() instanceof com.atlanticpho.destiny2mod.mobility.PikeEntity bike)PikeAssets.body(bike).attach();
 }
 @SubscribeEvent public static void interaction(InputEvent.InteractionKeyMappingTriggered event){
  var p=Minecraft.getInstance().player;if(p!=null&&p.getVehicle() instanceof SparrowEntity){event.setCanceled(true);event.setSwingHand(false);}
 }
 @SubscribeEvent public static void hud(RenderGuiEvent.Post event){var mc=Minecraft.getInstance();if(!riding||mc.player==null||!(mc.player.getVehicle() instanceof SparrowEntity vehicle)||mc.screen!=null||mc.options.hideGui)return;
  var g=event.getGuiGraphics();
  int x=Math.max(12,g.guiWidth()-192),y=g.guiHeight()-48;
  float health=vehicle.healthFraction();
  g.drawString(mc.font,String.format(java.util.Locale.ROOT,"%.1f 格/秒",vehicle.groundSpeed()*20),x,y,0xffeef3f6,false);
  String state=vehicle.boosting()?"推进中":"耐久 "+Math.round(health*100)+"%";
  g.drawString(mc.font,state,x+180-mc.font.width(state),y,health<.25f?0xffff7065:0xffb5e6eb,false);
  g.fill(x,y+13,x+180,y+16,0xaa263a43);g.fill(x,y+13,x+Math.round(180*health),y+16,health<.25f?0xffff7065:0xffb5e6eb);

 }
    public static void releaseWorld(Object world){if(statusLevel==world){status=null;statusLevel=null;statusTick=0;}}
}
