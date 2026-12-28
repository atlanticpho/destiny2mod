package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.NativeIcarusDash;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual directional keys only. Eligibility, speed, clock and payment are server-owned. */
public record IcarusDashRequestPacket(int phase,long instance,int forward,int left) implements CustomPacketPayload {
    public static final int START=0,CANCEL=1;
    public IcarusDashRequestPacket(int forward,int left){this(START,0,forward,left);}
    public static IcarusDashRequestPacket cancel(long actualInstance){return new IcarusDashRequestPacket(CANCEL,actualInstance,0,0);}
    public static final Type<IcarusDashRequestPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:icarus_dash_request"));
    public static final StreamCodec<ByteBuf,IcarusDashRequestPacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,IcarusDashRequestPacket::phase,ByteBufCodecs.VAR_LONG,IcarusDashRequestPacket::instance,
        ByteBufCodecs.VAR_INT,IcarusDashRequestPacket::forward,ByteBufCodecs.VAR_INT,IcarusDashRequestPacket::left,IcarusDashRequestPacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(IcarusDashRequestPacket packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player){
            if(packet.phase()==CANCEL&&packet.instance()>0)NativeIcarusDash.cancel(player,packet.instance());
            else if(packet.phase()==START&&packet.instance()==0)NativeIcarusDash.request(player,packet.forward(),packet.left());
        }
}
}
