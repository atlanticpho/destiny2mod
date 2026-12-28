package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** 武器 perk 槽位：PERK1 固有/起源特性，PERK2 功能 perk，PERK3 伤害 perk。 */
public enum WeaponPerkSlot implements StringRepresentable {
    PERK1("perk1"),
    PERK2("perk2"),
    PERK3("perk3");

    private final String name;

    WeaponPerkSlot(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    private static final net.minecraft.util.StringRepresentable.EnumCodec<WeaponPerkSlot> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(WeaponPerkSlot::values);
    public static final Codec<WeaponPerkSlot> CODEC = NAMES;
    public static final StreamCodec<ByteBuf, WeaponPerkSlot> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name);
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown WeaponPerkSlot " + name);
        return value;
    }, WeaponPerkSlot::getSerializedName);

    public static WeaponPerkSlot byName(String name) {
        return NAMES.byName(name, PERK1);
    }
}
