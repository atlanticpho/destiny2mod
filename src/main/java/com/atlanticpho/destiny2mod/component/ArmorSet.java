package com.atlanticpho.destiny2mod.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * 护甲套装标记：seriesId 标识所属系列（空字符串 = 无套装效果）。
 * 护甲为固定物品（固定稀有度/系列），不随机 roll。
 */
public record ArmorSet(String seriesId) {
    public static final ArmorSet EMPTY = new ArmorSet("");

    public static final Codec<ArmorSet> CODEC = Codec.STRING.xmap(ArmorSet::new, ArmorSet::seriesId);
    public static final StreamCodec<ByteBuf, ArmorSet> STREAM_CODEC =
        ByteBufCodecs.STRING_UTF8.map(ArmorSet::new, ArmorSet::seriesId);

    public boolean isEmpty() {
        return this.seriesId.isEmpty();
    }
}
