package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class OrbEvents {
 public static void spawn(ServerPlayer p,Vec3 at,boolean superOrb){
  spawn(p,at,superOrb,false,false);
 }
 public static void breach(ServerPlayer p,Vec3 at){spawn(p,at,false,true,true);}
 private static void spawn(ServerPlayer p,Vec3 at,boolean superOrb,boolean breach,boolean label){
  spawn(p,at,superOrb,breach,label,0);
 }
 public static void elemental(ServerPlayer p,Vec3 at,com.atlanticpho.destiny2mod.component.WeaponElement element){
  spawn(p,at,false,element==com.atlanticpho.destiny2mod.component.WeaponElement.VOID,false,0,element);
 }
 private static void spawn(ServerPlayer p,Vec3 at,boolean superOrb,boolean breach,boolean label,int energy){
  spawn(p,at,superOrb,breach,label,energy,null);
 }
 private static void spawn(ServerPlayer p,Vec3 at,boolean superOrb,boolean breach,boolean label,int energy,com.atlanticpho.destiny2mod.component.WeaponElement element){

  var orb=new OrbOfPower(breach?ModRegistry.VOID_BREACH.get():ModRegistry.ORB_OF_POWER.get(),p.level());
  orb.configure(p,superOrb);orb.element=element;orb.energy(energy);orb.setPos(at.add(0,.25,0));
  if(label){
   orb.setCustomName(net.minecraft.network.chat.Component.translatable(breach?"entity.destiny2mod.void_breach":"entity.destiny2mod.orb_of_power"));
   orb.setCustomNameVisible(true);
  }
        var nearby=p.serverLevel().getEntitiesOfClass(OrbOfPower.class,orb.getBoundingBox().inflate(96),x->x.breach()==breach&&p.getUUID().equals(x.creator()));
        if(p.level().addFreshEntity(orb)&&nearby.size()>=32)
            nearby.stream().max(java.util.Comparator.comparingInt(x->x.tickCount)).ifPresent(OrbOfPower::discard);
 }
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void kill(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){
  if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())||e.getEntity()==p||p.isAlliedTo(e.getEntity())||e.getEntity() instanceof net.minecraft.world.entity.player.Player other&&!p.canHarmPlayer(other))return;
  // Harvest owns this kill's one normal, self-collectible orb, even on a super kill.
  if(com.atlanticpho.destiny2mod.ability.StasisPassives.kill(e)
      ||com.atlanticpho.destiny2mod.ability.VoidPassives.harvest(p,e.getEntity())){
   spawn(p,e.getEntity().position(),false,false,true);return;
  }
  var data=p.getPersistentData();long now=p.level().getGameTime();boolean superOrb=e.getSource() instanceof ArmorEffects.AbilityDamageSource a&&a.stat==ArmorStat.SUPER;
  if(!superOrb){
   int amount=com.atlanticpho.destiny2mod.ability.ArmorModEvents.orbOnKill(p,e.getSource());
   if(amount>0)spawn(p,e.getEntity().position(),false,false,false,amount);
   return;
  }
  if(data.contains("d2_orb_spawn")&&now-data.getLong("d2_orb_spawn")<20)return;
  if(superOrb){int count=data.getInt("d2_super_orbs");if(count>=7)return;data.putInt("d2_super_orbs",count+1);}
  data.putLong("d2_orb_spawn",now);spawn(p,e.getEntity().position(),superOrb);
 }
 @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p){com.atlanticpho.destiny2mod.ability.ArmorModEvents.maintain(p);if(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0)p.getPersistentData().remove("d2_super_orbs");}}
 @SubscribeEvent public static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking e){if(e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof OrbOfPower orb&&orb.collected(p.getUUID()))com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.OrbCollectedPacket(orb.getUUID()),p);}
}
