package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public enum AmmoType implements StringRepresentable {
    PRIMARY("primary"),
    SPECIAL("special"),
    HEAVY("heavy");

    private static final net.minecraft.util.StringRepresentable.EnumCodec<AmmoType> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(AmmoType::values);
    public static final Codec<AmmoType> CODEC = NAMES;
    public static final StreamCodec<ByteBuf, AmmoType> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name);
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown AmmoType " + name);
        return value;
    }, AmmoType::getSerializedName);

    private final String name;

    AmmoType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static AmmoType byName(String name) {
        return NAMES.byName(name, PRIMARY);
    }
}
