package com.atlanticpho.destiny2mod.armor;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.workshop.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class ArmorLoot {
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void kill(net.neoforged.neoforge.event.entity.living.LivingDropsEvent e){
  if(com.atlanticpho.destiny2mod.patrol.PatrolService.managed(e.getEntity()))return;
  if(e.isCanceled())return;
  if(!e.getEntity().level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT))return;
  if(e.getEntity() instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker
    && !com.atlanticpho.destiny2mod.enemy.walker.WalkerRewards.allowsSharedRewards(walker,e.getSource()))return;
  if(!(e.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer p)||!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())||p.isAlliedTo(e.getEntity()))return;
  boolean boss=WorkshopLoot.adeptSource(e.getEntity().getType());if(!boss&&!(e.getEntity() instanceof net.minecraft.world.entity.monster.Enemy))return;
  var rng=LightConfig.random();if(!boss&&rng.nextInt(20)!=0)return;var clazz=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());var slot=ArmorSlot.values()[rng.nextInt(5)];
  int tier=boss?4+rng.nextInt(2):1+rng.nextInt(e.getEntity().getMaxHealth()>=40?3:2);
  String set=switch(clazz){case TITAN->"brave_titan";case WARLOCK->"wise_warlock";case HUNTER->"daring_hunter";};
  boolean exotic=boss&&clazz==GuardianClass.TITAN&&rng.nextInt(4)==0;String selected=exotic?"actium_war_rig":set;
  var rarity=ArmorCatalog.get(selected).rarity();int light=LootLightGenerator.generate(LightLevelCalculator.computeLightLevel(p),rarity,PlayerLightData.getCap(p));
  var stack=ArmorItems.create(p,selected,exotic?ArmorSlot.CHEST:slot,tier,light,rng);com.atlanticpho.destiny2mod.loot.LootDrops.mob(e,stack,null);
 }
}
