package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Signed HUD percent. Negative is shield energy remaining, positive is overcharge progress. */
public record VoidChargeState(int progress,boolean spareCharging) implements CustomPacketPayload {
    public static final VoidChargeState IDLE=new VoidChargeState(0,false);
    public static final Type<VoidChargeState> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:void_charge"));
    public static final StreamCodec<ByteBuf,VoidChargeState> STREAM_CODEC=StreamCodec.of(
        (b,p)->b.writeByte(p.progress()).writeBoolean(p.spareCharging()),b->new VoidChargeState(b.readByte(),b.readBoolean()));
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(VoidChargeState state,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.AbilityClient.receive(state);
    }
}
