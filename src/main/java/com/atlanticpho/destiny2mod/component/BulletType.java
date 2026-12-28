package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * 子弹类型（Phase 6 扩展）：
 * HITSCAN 射线命中（如神性）；PROJECTILE 实体子弹（如土卫十三）。
 */
public enum BulletType implements StringRepresentable {
    HITSCAN("hitscan"),
    PROJECTILE("projectile");

    private static final net.minecraft.util.StringRepresentable.EnumCodec<BulletType> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(BulletType::values);
    public static final Codec<BulletType> CODEC = NAMES;
    public static final StreamCodec<ByteBuf, BulletType> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name);
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown BulletType " + name);
        return value;
    }, BulletType::getSerializedName);

    private final String name;

    BulletType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static BulletType byName(String name) {
        return NAMES.byName(name, HITSCAN);
    }
}
