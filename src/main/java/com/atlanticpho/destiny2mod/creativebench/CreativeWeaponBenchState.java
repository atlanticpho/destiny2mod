package com.atlanticpho.destiny2mod.creativebench;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CreativeWeaponBenchState(int menuId,CompoundTag data) implements CustomPacketPayload {
    public static final Type<CreativeWeaponBenchState> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:creative_weapon_bench_state"));
    public static final StreamCodec<ByteBuf,CreativeWeaponBenchState> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,CreativeWeaponBenchState::menuId,
        ByteBufCodecs.COMPOUND_TAG,CreativeWeaponBenchState::data,CreativeWeaponBenchState::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(CreativeWeaponBenchState packet,IPayloadContext context){com.atlanticpho.destiny2mod.client.gui.CreativeWeaponBenchScreen.receive(packet);}
}
