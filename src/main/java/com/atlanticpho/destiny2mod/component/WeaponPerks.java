package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * 武器三槽 perk（命运 2 武器 perk 3.0）：
 * perk1 = 固有特性/起源特性（Intrinsic / Origin Trait，固定，决定底层框架），
 * perk2 = 功能 perk（手感/续航/触发），perk3 = 伤害 perk（增伤/爆发/Debuff）。
 * 存储在实际 roll 出的 perk（id + 数值）。
 */
public record WeaponPerks(Perk perk1, Perk perk2, Perk perk3) {
    public static final Codec<WeaponPerks> CODEC = RecordCodecBuilder.create(inst -> inst.group(
        Perk.CODEC.optionalFieldOf("perk1").forGetter(w -> Optional.ofNullable(w.perk1)),
        Perk.CODEC.optionalFieldOf("perk2").forGetter(w -> Optional.ofNullable(w.perk2)),
        Perk.CODEC.optionalFieldOf("perk3").forGetter(w -> Optional.ofNullable(w.perk3))
    ).apply(inst, (p1, p2, p3) -> new WeaponPerks(p1.orElse(null), p2.orElse(null), p3.orElse(null))));

    public static final StreamCodec<ByteBuf, WeaponPerks> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.optional(Perk.STREAM_CODEC), w -> Optional.ofNullable(w.perk1),
        ByteBufCodecs.optional(Perk.STREAM_CODEC), w -> Optional.ofNullable(w.perk2),
        ByteBufCodecs.optional(Perk.STREAM_CODEC), w -> Optional.ofNullable(w.perk3),
        (p1, p2, p3) -> new WeaponPerks(p1.orElse(null), p2.orElse(null), p3.orElse(null))
    );
}
