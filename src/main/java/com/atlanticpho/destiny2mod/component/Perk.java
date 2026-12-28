package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record Perk(String id, double value) {
    public static final Codec<Perk> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        Codec.STRING.fieldOf("id").forGetter(Perk::id),
        Codec.DOUBLE.fieldOf("value").forGetter(Perk::value)
    ).apply(inst, Perk::new));

    public static final StreamCodec<ByteBuf, Perk> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, Perk::id,
        ByteBufCodecs.DOUBLE, Perk::value,
        Perk::new
    );
}
