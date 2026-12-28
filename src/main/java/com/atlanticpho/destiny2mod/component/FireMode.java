package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** 枪械射击模式（整合设计方案 Phase 6）：AUTO 全自动 / SEMI 半自动 / BURST 三连发 / CHARGE 蓄力。 */
public enum FireMode implements StringRepresentable {
    AUTO("auto"),
    SEMI("semi"),
    BURST("burst"),
    CHARGE("charge");

    private static final net.minecraft.util.StringRepresentable.EnumCodec<FireMode> NAMES =
            net.minecraft.util.StringRepresentable.fromEnum(FireMode::values);
    public static final Codec<FireMode> CODEC = NAMES;
    public static final StreamCodec<ByteBuf, FireMode> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(name -> {
        var value = NAMES.byName(name);
        if (value == null) throw new io.netty.handler.codec.DecoderException("Unknown FireMode " + name);
        return value;
    }, FireMode::getSerializedName);

    private final String name;

    FireMode(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static FireMode byName(String name) {
        return NAMES.byName(name, SEMI);
    }
}
