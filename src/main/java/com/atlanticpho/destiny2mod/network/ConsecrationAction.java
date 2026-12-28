package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Authoritative rising strike, optional second input and actual world contact. */
public record ConsecrationAction(int owner,UUID player,long cast,long start,Stage stage) implements CustomPacketPayload {
    public enum Stage { RISE, DESCENT, CONTACT, STOP }
    public static final Type<ConsecrationAction> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:consecration"));
    public static final StreamCodec<ByteBuf,ConsecrationAction> STREAM_CODEC=new StreamCodec<>(){
        public void encode(ByteBuf b,ConsecrationAction m){
            b.writeInt(m.owner).writeLong(m.player.getMostSignificantBits()).writeLong(m.player.getLeastSignificantBits())
                .writeLong(m.cast).writeLong(m.start).writeByte(m.stage.ordinal());
        }
        public ConsecrationAction decode(ByteBuf b){
            int id=b.readInt();
            var uuid=new UUID(b.readLong(),b.readLong());
            long cast=b.readLong(),start=b.readLong();
            int phase=b.readUnsignedByte();
            var stages=Stage.values();
            if(phase>=stages.length||cast<=0)throw new IllegalArgumentException("Invalid Consecration action");
            return new ConsecrationAction(id,uuid,cast,start,stages[phase]);
        }
    };
    public Type<ConsecrationAction> type(){return TYPE;}
    public static void handle(ConsecrationAction m,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.animation.ConsecrationMotion.receive(m);
    }
}
