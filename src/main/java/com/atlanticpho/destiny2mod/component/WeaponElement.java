package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Damage affinity is independent of primary/special/heavy ammunition. */
public enum WeaponElement implements net.minecraft.util.StringRepresentable {
    KINETIC("kinetic", "动能", 0xffe7e7e7), ARC("arc", "电弧", 0xff86d9f7),
    SOLAR("solar", "烈日", 0xffed8350), VOID("void", "虚空", 0xffb699e5),
    STASIS("stasis", "冰影", 0xff648cde), STRAND("strand", "缚丝", 0xff73cc91);
    @Override public String getSerializedName(){return id;}
    public final String id, label; public final int color;
    WeaponElement(String id,String label,int color){this.id=id;this.label=label;this.color=color;}
    public static WeaponElement byName(String name) {
        if (ARC.id.equalsIgnoreCase(name)) return ARC;
        if (SOLAR.id.equalsIgnoreCase(name)) return SOLAR;
        if (VOID.id.equalsIgnoreCase(name)) return VOID;
        if (STASIS.id.equalsIgnoreCase(name)) return STASIS;
        if (STRAND.id.equalsIgnoreCase(name)) return STRAND;
        return KINETIC;
    }
    private static final net.minecraft.util.StringRepresentable.EnumCodec<WeaponElement> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(WeaponElement::values);
    public static final Codec<WeaponElement> CODEC = Codec.STRING.comapFlatMap(text -> {
        var value = NAMES.byName(text.toLowerCase(java.util.Locale.ROOT));
        return value == null ? com.mojang.serialization.DataResult.error(() -> "Unknown weapon element " + text)
                : com.mojang.serialization.DataResult.success(value);
    }, WeaponElement::getSerializedName);
    public static final StreamCodec<ByteBuf, WeaponElement> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name.toLowerCase(java.util.Locale.ROOT));
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown WeaponElement " + name);
        return value;
    }, WeaponElement::getSerializedName);
}
