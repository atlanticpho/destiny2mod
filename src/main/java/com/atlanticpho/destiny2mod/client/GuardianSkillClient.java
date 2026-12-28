package com.atlanticpho.destiny2mod.client;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class GuardianSkillClient {
 public static final KeyMapping KEY=new KeyMapping("key.destiny2mod.skill_selection",org.lwjgl.glfw.GLFW.GLFW_KEY_K,"key.categories.destiny2mod");
 // H remains the primary character binding. Only relinquish our secondary
 // default when Iris actually owns the same key. Keep user remaps on either side.
 @SubscribeEvent public static void resolveMenuConflict(ClientPlayerNetworkEvent.LoggingIn event){
  if(!KEY.isDefault())return;
  for(var binding:Minecraft.getInstance().options.keyMappings){
   if(binding.getName().equals("iris.keybind.toggleShaders")&&binding.getKey().equals(KEY.getKey())){
    KEY.setKey(com.mojang.blaze3d.platform.InputConstants.UNKNOWN);
    KeyMapping.resetMapping();
    break;
   }
  }
 }
 public static SkillLoadoutPacket loadout;
 private static GuardianLoadoutStatePacket branches;
 public static com.atlanticpho.destiny2mod.ability.GuardianLoadout elementalLoadout;
 public static String loadoutNotice="";
 private static long noticeAt;
 public static GuardianLoadoutStatePacket.Branch branch(com.atlanticpho.destiny2mod.armor.GuardianClass kind,com.atlanticpho.destiny2mod.ability.GuardianElement element){
  return branches==null||branches.loadout().guardianClass()!=kind?null:branches.branches().get(element.ordinal());
 }
 public static void receive(GuardianLoadoutStatePacket p){
  var next=p.loadout();
  var before=loadout;
  branches=p;loadout=p.active().skills();
  boolean changed=!next.equals(elementalLoadout)||!java.util.Objects.equals(before,loadout);
  elementalLoadout=next;
  var player=Minecraft.getInstance().player;
  if(player!=null)player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_LOADOUT.get(),next);
  if(changed){
   com.atlanticpho.destiny2mod.client.render.NativeSourceAudioResources.equipmentChanged();
   com.atlanticpho.destiny2mod.client.render.NativeRenderLayout.requestEquippedPreparation();
   com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets.prepareEquippedSuper();
  }
  if(!p.notice().isEmpty()){loadoutNotice=p.notice();noticeAt=System.nanoTime();}
 }
 public static String notice(){return System.nanoTime()-noticeAt<4_000_000_000L?loadoutNotice:"";}
 public static com.atlanticpho.destiny2mod.ability.GuardianElement element(){return elementalLoadout==null?com.atlanticpho.destiny2mod.ability.GuardianElement.ARC:elementalLoadout.element();}
 public static void query(){NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.QUERY,0,0));}
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();if(mc.player!=null&&mc.level!=null)com.atlanticpho.destiny2mod.client.render.NativeRenderLayout.prepareEquipped();while(KEY.consumeClick())if(mc.player!=null&&mc.screen==null)mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.ArmorOverviewScreen());}
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){branches=null;loadout=null;elementalLoadout=null;loadoutNotice="";com.atlanticpho.destiny2mod.client.render.NativeSourceAudioResources.equipmentChanged();}
}
