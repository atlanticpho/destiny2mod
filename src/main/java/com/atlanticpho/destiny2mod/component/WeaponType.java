package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public enum WeaponType implements StringRepresentable {
    AUTO_RIFLE("auto_rifle"),
    PULSE_RIFLE("pulse_rifle"),
    SCOUT_RIFLE("scout_rifle"),
    HAND_CANNON("hand_cannon"),
    SNIPER_RIFLE("sniper_rifle"),
    SHOTGUN("shotgun"),
    FUSION_RIFLE("fusion_rifle"),
    LINEAR_FUSION_RIFLE("linear_fusion_rifle"),
    TRACE_RIFLE("trace_rifle"),
    SMG("smg"),
    SIDEARM("sidearm"),
    GRENADE_LAUNCHER("grenade_launcher"),
    ROCKET_LAUNCHER("rocket_launcher"),
    MACHINE_GUN("machine_gun"),
    SWORD("sword"),
    BOW("bow");

    private static final net.minecraft.util.StringRepresentable.EnumCodec<WeaponType> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(WeaponType::values);
    public static final Codec<WeaponType> CODEC = NAMES;
    public static final StreamCodec<ByteBuf, WeaponType> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name);
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown WeaponType " + name);
        return value;
    }, WeaponType::getSerializedName);

    private final String name;

    WeaponType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static WeaponType byName(String name) {
        return NAMES.byName(name, AUTO_RIFLE);
    }
}
