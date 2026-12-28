package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Accepted Well cast and actual field lifecycle, retaining their distinct clocks. */
public record WellOfRadianceFxPacket(int phase,int owner,long cast,long acceptedStart,long publishedTick,
        long fieldEvent,Vec3 point,float fieldHealth,float fieldMaxHealth) implements CustomPacketPayload {
    public static final long INVENTORY=2274196887L;
    public static final int START=0,DEPLOY=1,END=2,STOP=3;
    public static final Type<WellOfRadianceFxPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:well_of_radiance_fx"));

    public WellOfRadianceFxPacket {
        if(phase<START||phase>STOP||owner<0||!GuardianActionIdentity.valid(cast)
            ||acceptedStart<0||publishedTick<0||fieldEvent<0||point==null||!Double.isFinite(point.lengthSqr())
            ||(phase==START?(publishedTick<acceptedStart||fieldEvent!=0):acceptedStart!=0)
            ||(phase==DEPLOY?fieldEvent<=0:fieldEvent!=0)
            ||!Float.isFinite(fieldHealth)||!Float.isFinite(fieldMaxHealth)
            ||(phase==DEPLOY?fieldMaxHealth<=0||fieldHealth<0||fieldHealth>fieldMaxHealth:fieldHealth!=0||fieldMaxHealth!=0))
            throw new IllegalArgumentException("Invalid accepted Well lifecycle");
    }

    public static final StreamCodec<ByteBuf,WellOfRadianceFxPacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public WellOfRadianceFxPacket decode(ByteBuf b){
            try{return new WellOfRadianceFxPacket(ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b),
                ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
                ByteBufCodecs.VAR_LONG.decode(b),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat(),b.readFloat());}
            catch(IllegalArgumentException|IndexOutOfBoundsException e){throw new DecoderException("Invalid Well lifecycle",e);}
        }
        @Override public void encode(ByteBuf b,WellOfRadianceFxPacket p){
            ByteBufCodecs.VAR_INT.encode(b,p.phase);ByteBufCodecs.VAR_INT.encode(b,p.owner);
            ByteBufCodecs.VAR_LONG.encode(b,p.cast);ByteBufCodecs.VAR_LONG.encode(b,p.acceptedStart);
            ByteBufCodecs.VAR_LONG.encode(b,p.publishedTick);ByteBufCodecs.VAR_LONG.encode(b,p.fieldEvent);
            b.writeDouble(p.point.x);b.writeDouble(p.point.y);b.writeDouble(p.point.z);
            b.writeFloat(p.fieldHealth);b.writeFloat(p.fieldMaxHealth);
        }
    };

    public static WellOfRadianceFxPacket start(ServerPlayer owner,GuardianActionPacket paid){
        if(paid.entityId()!=owner.getId())throw new IllegalArgumentException("Accepted Well cast belongs to another actor");
        long tick=owner.level().getGameTime();
        return new WellOfRadianceFxPacket(START,owner.getId(),paid.instance(),
            paid.start(),tick,0,owner.position(),0,0);
    }

    public static WellOfRadianceFxPacket deploy(ServerPlayer owner,long cast,long actualFieldEvent,Vec3 point,float actualHealth,float actualMaxHealth){
        long tick=owner.level().getGameTime();
        return new WellOfRadianceFxPacket(DEPLOY,owner.getId(),cast,0,tick,actualFieldEvent,point,actualHealth,actualMaxHealth);
    }

    public static void end(ServerPlayer owner,long cast){
        long tick=owner.level().getGameTime();
        NetworkHandler.sendToTrackingEntityAndSelf(new WellOfRadianceFxPacket(END,owner.getId(),cast,0,tick,0,owner.position(),0,0),owner);
    }

    public static void stop(ServerPlayer owner,long cast){
        long tick=owner.level().getGameTime();
        NetworkHandler.sendToTrackingEntityAndSelf(new WellOfRadianceFxPacket(STOP,owner.getId(),cast,0,tick,0,owner.position(),0,0),owner);
    }

    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}

    public static void handle(WellOfRadianceFxPacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeWellOfRadianceParticles.receive(packet);
    }
}
