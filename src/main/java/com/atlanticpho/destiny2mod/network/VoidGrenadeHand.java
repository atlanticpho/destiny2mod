package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Changes to the held actor only. No HUD, cooldown or per-frame progress replication. */
public record VoidGrenadeHand(int player, UUID subject, long cast, long inventory, Stage stage) implements CustomPacketPayload {
    public enum Stage { END, CHARGE, CHARGED, BLAST, BLAST_READY, CONSUMING, CHARGED_THROW, CANCEL }
    public static final Type<VoidGrenadeHand> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:void_grenade_hand"));
    public static final StreamCodec<ByteBuf,VoidGrenadeHand> STREAM_CODEC=StreamCodec.of(
        (b,p)->b.writeInt(p.player).writeLong(p.subject.getMostSignificantBits()).writeLong(p.subject.getLeastSignificantBits())
            .writeLong(p.cast).writeLong(p.inventory).writeByte(p.stage.ordinal()),
        b->new VoidGrenadeHand(b.readInt(),new UUID(b.readLong(),b.readLong()),b.readLong(),b.readLong(),
                    switch(b.readUnsignedByte()){
                        case 0 -> Stage.END;
                        case 1 -> Stage.CHARGE;
                        case 2 -> Stage.CHARGED;
                        case 3 -> Stage.BLAST;
                        case 4 -> Stage.BLAST_READY;
                        case 5 -> Stage.CONSUMING;
                        case 6 -> Stage.CHARGED_THROW;
                        case 7 -> Stage.CANCEL;
                        default -> throw new io.netty.handler.codec.DecoderException("Unknown held grenade stage");
                    }));
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(VoidGrenadeHand state,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.held(state);
    }
}
