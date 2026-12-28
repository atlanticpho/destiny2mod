package com.atlanticpho.destiny2mod.difficulty;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** 敌人等级（整合设计方案 Phase 5）：MINOR 普通 / MAJOR 精英 / ULTRA 高级 / BOSS 首领。 */
public enum EnemyRank implements StringRepresentable {
    MINOR("minor"),
    MAJOR("major"),
    ULTRA("ultra"),
    BOSS("boss");

    private static final net.minecraft.util.StringRepresentable.EnumCodec<EnemyRank> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(EnemyRank::values);
    public static final Codec<EnemyRank> CODEC = NAMES;
    public static final StreamCodec<ByteBuf, EnemyRank> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name);
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown EnemyRank " + name);
        return value;
    }, EnemyRank::getSerializedName);

    private final String name;

    EnemyRank(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static EnemyRank byName(String name) {
        return NAMES.byName(name, MINOR);
    }
}
