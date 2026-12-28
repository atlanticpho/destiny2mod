package com.atlanticpho.destiny2mod.difficulty;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 敌人光等 / 等级的 Attachment 存储（整合设计方案 Phase 5）。
 * serialize 用于存档持久化；sync 用于同步到客户端（血条/名字显示）。
 */
public final class EnemyAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Destiny2Mod.MODID);

    /** Activity encounter metadata. Unconfigured encounters have no power ceiling. */
    public static final Supplier<AttachmentType<Integer>> ACTIVITY_DEFICIT =
        ATTACHMENT_TYPES.register("activity_light_deficit", () -> AttachmentType.<Integer>builder(() -> -1)
            .serialize(Codec.intRange(-1, Integer.MAX_VALUE)).build());

    public static int effectivePlayerLight(net.minecraft.world.entity.Entity enemy, int actual) {
        return DamageScaler.effectiveLight(actual, getLight(enemy), enemy.getData(ACTIVITY_DEFICIT.get()));
    }

    /** 敌人光等，默认 0（0 表示未参与动态难度）。 */
    public static final Supplier<AttachmentType<Integer>> ENEMY_LIGHT =
        ATTACHMENT_TYPES.register("enemy_light",
            () -> AttachmentType.<Integer>builder(() -> 0)
                .serialize(Codec.INT)
                .sync(ByteBufCodecs.INT)
                .build());

    /** 敌人等级（MINOR/MAJOR/ULTRA/BOSS），默认 MINOR。 */
    public static final Supplier<AttachmentType<EnemyRank>> ENEMY_RANK =
        ATTACHMENT_TYPES.register("enemy_rank",
            () -> AttachmentType.<EnemyRank>builder(() -> EnemyRank.MINOR)
                .serialize(EnemyRank.CODEC)
                .sync(EnemyRank.STREAM_CODEC)
                .build());

    /** 便捷读取：实体光等。 */
    public static int getLight(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof ILightLevelEntity l) return l.getEnemyLightLevel();
        return entity.getData(ENEMY_LIGHT.get());
    }

    /** 便捷写入：实体光等。 */
    public static void setLight(net.minecraft.world.entity.Entity entity, int light) {
        if (entity instanceof ILightLevelEntity l) {
            l.setEnemyLightLevel(light);
        } else {
            entity.setData(ENEMY_LIGHT.get(), light);
        }
    }

    /** 便捷读取：实体等级。 */
    public static EnemyRank getRank(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof ILightLevelEntity l) return l.getRank();
        return entity.getData(ENEMY_RANK.get());
    }

    /** 便捷写入：实体等级。 */
    public static void setRank(net.minecraft.world.entity.Entity entity, EnemyRank rank) {
        if (entity instanceof ILightLevelEntity l) {
            l.setRank(rank);
        } else {
            entity.setData(ENEMY_RANK.get(), rank);
        }
    }
}
