package com.atlanticpho.destiny2mod.workshop;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import com.atlanticpho.destiny2mod.loot.LootDrops;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameRules;

@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class WorkshopLoot {
    public static boolean adeptSource(EntityType<?> type){return type==EntityType.WITHER || type==EntityType.ENDER_DRAGON;}
    public static ItemStack adeptGun(int light,ResourceLocation source) {
        var gun=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());
        var item=(GunItem)gun.getItem();
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkRegistry.roll(item.getGunId(gun),Rarity.LEGENDARY,
            new WeaponRollContext(5,source,java.util.List.of(),com.atlanticpho.destiny2mod.light.LightConfig.random())));
        gun.set(ModDataComponents.ADEPT.get(),true);gun.set(ModDataComponents.TIER.get(),5);
        gun.set(ModDataComponents.RARITY.get(),Rarity.LEGENDARY);
        gun.set(net.minecraft.core.component.DataComponents.RARITY,item.toMcRarity());
        gun.set(ModDataComponents.LIGHT_LEVEL.get(),light);gun.set(ModDataComponents.WEAPON_SOURCE.get(),source.toString());
        ShotContext.ensureWeaponId(gun);return gun;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onKill(LivingDropsEvent event) {
        if(com.atlanticpho.destiny2mod.patrol.PatrolService.managed(event.getEntity()))return;
        if(event.getEntity() instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker
                && !com.atlanticpho.destiny2mod.enemy.walker.WalkerRewards.allowsSharedRewards(walker,event.getSource()))return;
        if(event.isCanceled() || !(event.getSource().getEntity() instanceof ServerPlayer player))return;
        boolean boss=adeptSource(event.getEntity().getType());
        if(!(event.getEntity() instanceof Enemy) && !boss)return;
        if(!event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        PENDING.add(event);
        if(boss) {
            var source=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
            for(var stack:java.util.List.of(adeptGun(com.atlanticpho.destiny2mod.light.LightLevelCalculator.computeLightLevel(player),source),new ItemStack(Workshop.material("ascendant_alloy")))){
                LootDrops.mob(event,stack,player.getUUID());
            }
        }
    }
    private static final java.util.List<LivingDropsEvent> PENDING=new java.util.ArrayList<>();
    // Currency is not an ItemEntity. Wait until the entire drops event has finished, including late cancellations.
    @SubscribeEvent public static void flush(ServerTickEvent.Post tick){
        var it=PENDING.iterator();while(it.hasNext()){
            var event=it.next();if(event.getEntity().getServer()!=tick.getServer())continue;it.remove();
            if(event.isCanceled()||!event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))continue;
            var player=(ServerPlayer)event.getSource().getEntity();
            LootDrops.glimmer((ServerLevel)event.getEntity().level(),event.getEntity().position().add(0,.25,0),
                adeptSource(event.getEntity().getType())?WorkshopRules.server.bossGlimmer():WorkshopRules.server.killGlimmer(),player.getUUID());
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){PENDING.clear();}
}
