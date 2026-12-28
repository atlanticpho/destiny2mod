package com.atlanticpho.destiny2mod.equipment;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.LightConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * 怪物死亡掉落（整合设计方案 3.5）。
 * 仅在服务端、由玩家击杀的怪物触发：
 * 普通怪物 15% 掉装备，精英（有自定义名称）30% 掉装备；稀有度按权重抽取。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class MonsterDropHandler {

    @SubscribeEvent
    public static void onDeath(LivingDropsEvent event) {
        if(com.atlanticpho.destiny2mod.patrol.PatrolService.managed(event.getEntity()))return;
        if (event.isCanceled()) return;
        if (event.getEntity() instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker
                && !com.atlanticpho.destiny2mod.enemy.walker.WalkerRewards.allowsSharedRewards(walker, event.getSource())) return;
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) return;
        if (!dead.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT)) return;
        // 敌对生物（Monster）与 Boss（凋零/末影龙）均参与掉落
        if (!(dead instanceof Monster)
            && dead.getType() != EntityType.WITHER
            && dead.getType() != EntityType.ENDER_DRAGON) return;

        DamageSource src = event.getSource();
        if (src == null || !(src.getEntity() instanceof ServerPlayer player)) return;

        boolean elite = dead instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker
            ? com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterSupport.config(walker).rank()
                != com.atlanticpho.destiny2mod.difficulty.EnemyRank.MINOR : dead.hasCustomName();
        double chance = elite ? 0.30 : 0.15;
        if (LightConfig.random().nextDouble() > chance) return;

        ItemStack drop = EquipmentGenerator.rollMonsterDrop(player, elite,
            (ServerLevel) dead.level(), dead.blockPosition(), dead.getType());
        com.atlanticpho.destiny2mod.loot.LootDrops.mob(event,drop,null);
    }
}
