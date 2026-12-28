package com.atlanticpho.destiny2mod.difficulty;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.LightLevelCalculator;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Fixed content power and unified character power. Unconfigured content stays unscaled. */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class EnemyLightHandler {

    private EnemyLightHandler() {}

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) return; // 仅服务端设置光等
        Entity entity = event.getEntity();
        if (!(entity instanceof Monster mob)) return; // 只给敌对生物动态光等

        if (!mob.hasData(EnemyAttachmentTypes.ENEMY_RANK.get())) {
            if (mob instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity)
                EnemyAttachmentTypes.setRank(mob, com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterSupport.config(mob).rank());
            else if (mob instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity cabal)
                EnemyAttachmentTypes.setRank(mob, switch (cabal.profile.rank()) {
                    case 1 -> EnemyRank.MAJOR;
                    case 2 -> EnemyRank.ULTRA;
                    case 3 -> EnemyRank.BOSS;
                    default -> EnemyRank.MINOR;
                });
        }
        // 已设置过的（含存档加载、重复 join）不重复设置，避免存档实体被刷光等。
        if (EnemyAttachmentTypes.getLight(mob) > 0) return;

        int fixedLight = DifficultyConfig.fixedContentLight(mob);
        if (fixedLight <= 0) return;
        EnemyAttachmentTypes.setLight(mob, fixedLight);

    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        if (source == null) return;
        Entity attacker = source.getEntity();
        if (attacker == null) return;

        if (attacker instanceof Player player) {
            // 玩家攻击有光等的敌人 → 按「造成伤害」倍率缩放
            if (!(victim instanceof Player)) {
                int enemyLight = EnemyAttachmentTypes.getLight(victim);
                if (enemyLight > 0) {
                    int playerLight = source instanceof com.atlanticpho.destiny2mod.combat.ShotContext.GunDamageSource gunSource
                        ? gunSource.shot().playerLight() : LightLevelCalculator.computeLightLevel(player);
                    {
                        int diff = EnemyAttachmentTypes.effectivePlayerLight(victim, playerLight) - enemyLight;
                        event.setAmount(event.getAmount() * DamageScaler.dealMultiplier(diff));
                    }
                }
            }
        } else if (victim instanceof Player player && attacker instanceof LivingEntity enemy) {
            // 敌人攻击玩家 → 按「受到伤害」倍率缩放
            int enemyLight = EnemyAttachmentTypes.getLight(enemy);
            if (enemyLight > 0) {
                int playerLight = LightLevelCalculator.computeLightLevel(player);
                {
                    int diff = EnemyAttachmentTypes.effectivePlayerLight(enemy, playerLight) - enemyLight;
                    event.setAmount(event.getAmount() * DamageScaler.takeMultiplier(diff));
                }
            }
        }
    }
}
