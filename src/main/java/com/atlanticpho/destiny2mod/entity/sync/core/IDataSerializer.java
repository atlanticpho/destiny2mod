package com.atlanticpho.destiny2mod.entity.sync.core;

import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

/** 与 TACZ com.tacz.guns.entity.sync.core.IDataSerializer 逐字一致。 */
public interface IDataSerializer<T> {
    void write(FriendlyByteBuf var1, T var2);

    T read(FriendlyByteBuf var1);

    Tag write(T var1);

    T read(Tag var1);
}
