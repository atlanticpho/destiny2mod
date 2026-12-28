package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Acknowledges one actually spawned Blade Barrage fan. The cast is the
 * accepted Guardian identity; the ordinal is zero based and is not a timer. */
public record BladeBarrageSalvoPacket(int ownerId,long castIdentity,int salvoIndex,long serverTick,boolean lastSalvo)
        implements CustomPacketPayload {
    public static final Type<BladeBarrageSalvoPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:blade_barrage_salvo"));
    public static final StreamCodec<ByteBuf,BladeBarrageSalvoPacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public BladeBarrageSalvoPacket decode(ByteBuf buffer){
            return new BladeBarrageSalvoPacket(ByteBufCodecs.VAR_INT.decode(buffer),ByteBufCodecs.VAR_LONG.decode(buffer),
                ByteBufCodecs.VAR_INT.decode(buffer),ByteBufCodecs.VAR_LONG.decode(buffer),ByteBufCodecs.BOOL.decode(buffer));
        }
        @Override public void encode(ByteBuf buffer,BladeBarrageSalvoPacket packet){
            ByteBufCodecs.VAR_INT.encode(buffer,packet.ownerId());ByteBufCodecs.VAR_LONG.encode(buffer,packet.castIdentity());
            ByteBufCodecs.VAR_INT.encode(buffer,packet.salvoIndex());ByteBufCodecs.VAR_LONG.encode(buffer,packet.serverTick());
            ByteBufCodecs.BOOL.encode(buffer,packet.lastSalvo());
        }
    };
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void send(ServerPlayer owner,long identity,int salvo,long tick,boolean last){
        if(!GuardianActionIdentity.valid(identity)||salvo<0||salvo>1||last!=(salvo==1)||tick!=owner.level().getGameTime())
            throw new IllegalArgumentException("Actual Blade Barrage cast/fan event required");
        NetworkHandler.sendToTrackingEntityAndSelf(new BladeBarrageSalvoPacket(owner.getId(),identity,salvo,tick,last),owner);
    }
    public static void handle(BladeBarrageSalvoPacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.receive(packet);
    }
}
