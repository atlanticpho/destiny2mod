package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public enum Rarity implements StringRepresentable {
    COMMON("common"),
    UNCOMMON("uncommon"),
    RARE("rare"),
    LEGENDARY("legendary"),
    EXOTIC("exotic");

    private static final net.minecraft.util.StringRepresentable.EnumCodec<Rarity> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(Rarity::values);
    public static final Codec<Rarity> CODEC = NAMES;
    public static final StreamCodec<ByteBuf, Rarity> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name);
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown Rarity " + name);
        return value;
    }, Rarity::getSerializedName);

    private final String name;

    Rarity(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static Rarity byName(String name) {
        return NAMES.byName(name, COMMON);
    }
}
