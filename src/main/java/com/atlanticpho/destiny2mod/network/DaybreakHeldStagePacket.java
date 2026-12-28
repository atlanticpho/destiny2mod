package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** MC ownership metadata for the already accepted Daybreak262. It never
 * starts an action or extends the paid super or its four-tick visual. */
public record DaybreakHeldStagePacket(int owner,long parent,long identity,long start,int duration)
        implements CustomPacketPayload {
    public static final Type<DaybreakHeldStagePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:daybreak_held_stage"));
    public DaybreakHeldStagePacket {
        if(owner<0||!GuardianActionIdentity.valid(parent)||!GuardianActionIdentity.valid(identity)
                ||parent==identity||start<0||duration!=4)
            throw new IllegalArgumentException("Invalid accepted Daybreak262 ownership");
    }
    public static final StreamCodec<ByteBuf,DaybreakHeldStagePacket> STREAM_CODEC=new StreamCodec<>() {
        public DaybreakHeldStagePacket decode(ByteBuf b){
            try{return new DaybreakHeldStagePacket(ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
                ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_INT.decode(b));}
            catch(IllegalArgumentException|IndexOutOfBoundsException e){throw new DecoderException("Invalid Daybreak262 ownership",e);}
        }
        public void encode(ByteBuf b,DaybreakHeldStagePacket p){
            ByteBufCodecs.VAR_INT.encode(b,p.owner);ByteBufCodecs.VAR_LONG.encode(b,p.parent);
            ByteBufCodecs.VAR_LONG.encode(b,p.identity);ByteBufCodecs.VAR_LONG.encode(b,p.start);
            ByteBufCodecs.VAR_INT.encode(b,p.duration);
        }
    };
    public static DaybreakHeldStagePacket accepted(ServerPlayer owner,long parent,GuardianActionPacket actual){
        if(actual.entityId()!=owner.getId()||actual.action()!=262)
            throw new IllegalArgumentException("Daybreak ownership requires the actual262 packet");
        return new DaybreakHeldStagePacket(owner.getId(),parent,actual.instance(),actual.start(),actual.duration());
    }
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(DaybreakHeldStagePacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeDaybreakHeldOwner.receive(p);}
}
