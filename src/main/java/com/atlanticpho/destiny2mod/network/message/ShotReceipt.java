package com.atlanticpho.destiny2mod.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Correlates a local prediction only. Server cadence never trusts this value. */
public record ShotReceipt(long id,boolean accepted) implements CustomPacketPayload {
    public static final Type<ShotReceipt> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","shot_receipt"));
    public static final StreamCodec<FriendlyByteBuf,ShotReceipt> CODEC=StreamCodec.of(
        (buf,msg)->{buf.writeLong(msg.id);buf.writeBoolean(msg.accepted);},
        buf->new ShotReceipt(buf.readLong(),buf.readBoolean()));
    public Type<ShotReceipt> type(){return TYPE;}
    public static void handle(ShotReceipt msg,IPayloadContext ctx){
        com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.receipt(msg.id,msg.accepted);
    }
}
