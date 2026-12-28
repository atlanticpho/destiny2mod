package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.atlanticpho.destiny2mod.armor.GuardianSlideEvents;

/** 0: release, 1: request slide, 2: jump out. No client velocity is trusted. */
public record GuardianSlidePacket(int action) implements CustomPacketPayload {
    public static final Type<GuardianSlidePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_slide"));
    public static final StreamCodec<ByteBuf,GuardianSlidePacket> STREAM_CODEC=ByteBufCodecs.VAR_INT.map(GuardianSlidePacket::new,GuardianSlidePacket::action);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianSlidePacket packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)GuardianSlideEvents.request(player,packet.action());
}
}
