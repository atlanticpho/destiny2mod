package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual Golden ADS input, scoped to the paid server cast rather than the hidden inventory gun. */
public record GoldenGunAimPacket(int entityId,long castId,boolean aiming,long serverTick) implements CustomPacketPayload {
    public static final Type<GoldenGunAimPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:golden_gun_aim"));
    public static final StreamCodec<ByteBuf,GoldenGunAimPacket> STREAM_CODEC=new StreamCodec<>() {
        public GoldenGunAimPacket decode(ByteBuf b){return new GoldenGunAimPacket(ByteBufCodecs.VAR_INT.decode(b),
            ByteBufCodecs.VAR_LONG.decode(b),b.readBoolean(),ByteBufCodecs.VAR_LONG.decode(b));}
        public void encode(ByteBuf b,GoldenGunAimPacket p){ByteBufCodecs.VAR_INT.encode(b,p.entityId());
            ByteBufCodecs.VAR_LONG.encode(b,p.castId());b.writeBoolean(p.aiming());ByteBufCodecs.VAR_LONG.encode(b,p.serverTick());}
    };
    public GoldenGunAimPacket {
        if(entityId<0||!GuardianActionIdentity.valid(castId)||serverTick<0)throw new IllegalArgumentException("Invalid Golden ADS owner");
    }
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GoldenGunAimPacket p,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.receive(p);
    }
}
