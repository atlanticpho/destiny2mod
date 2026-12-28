package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class TechsecEffect {
 public static final TagKey<Item> KINETIC=TagKey.create(Registries.ITEM,ResourceLocation.parse("destiny2mod:kinetic_weapons"));
 public static boolean kinetic(DamageSource source){return source instanceof ShotContext.GunDamageSource g&&g.shot().weaponSnapshot().is(KINETIC);}
 public static int count(ServerPlayer p){return ArmorEquipment.sets(p).getOrDefault("techsec",0);}
 public static float constructDamage(DamageSource s,float amount){return kinetic(s)&&s.getEntity() instanceof ServerPlayer p&&count(p)>=2?amount*1.5f:amount;}
 @SubscribeEvent public static void hit(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e){
  if(e.getEntity() instanceof Player||!kinetic(e.getSource())||!(e.getSource().getEntity() instanceof ServerPlayer p))return;
  float pool=e.getEntity().getAbsorptionAmount();
  // Extra damage is confined to the shield; it cannot spill through into health.
  if(pool>0&&count(p)>=2)e.setAmount(e.getAmount()+Math.min(Math.max(0,pool-e.getAmount()),e.getAmount()*.5f));
 }
 @SubscribeEvent public static void broke(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e){
  if(e.getReduction(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.ABSORPTION)>0&&e.getEntity().getAbsorptionAmount()==0&&kinetic(e.getSource())&&e.getSource().getEntity() instanceof ServerPlayer p&&count(p)>=4)wave(p,e.getEntity().position());
 }
 @SubscribeEvent public static void kill(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){
  if(kinetic(e.getSource())&&e.getSource().getEntity() instanceof ServerPlayer p&&count(p)>=4&&e.getEntity() instanceof net.minecraft.world.entity.monster.Enemy&&e.getEntity().getMaxHealth()>=40&&!p.isAlliedTo(e.getEntity()))wave(p,e.getEntity().position());
 }
 private static void wave(ServerPlayer p,net.minecraft.world.phys.Vec3 center){
  long now=p.level().getGameTime();var n=p.getPersistentData();if(n.contains("d2_concussive")&&now-n.getLong("d2_concussive")<20)return;n.putLong("d2_concussive",now);
  for(var v:p.level().getEntitiesOfClass(LivingEntity.class,net.minecraft.world.phys.AABB.ofSize(center,8,8,8),x->com.atlanticpho.destiny2mod.ability.MeleeCombat.enemy(p,x)&&!(x instanceof Player)))
   if(v.distanceToSqr(center)<16&&com.atlanticpho.destiny2mod.ability.MeleeCombat.visible(p,center.add(0,.5,0),v.getBoundingBox().getCenter())){v.setData(ModAttachmentTypes.ARC_BLIND.get(),60);v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS,60));}
  var visual=new com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity(com.atlanticpho.destiny2mod.registry.ModRegistry.PULSE_GRENADE.get(),p.level());visual.setStyle(6);visual.setImpact();visual.setPos(center);visual.detonate();p.level().addFreshEntity(visual);
 }
}
