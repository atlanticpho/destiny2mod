package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.GuardianElementFx;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Private mark set. Reacquisition can change targets without advancing the sound selector. */
public record SolarMark(long event,int first,int second,int third) implements CustomPacketPayload {
    public static final Type<SolarMark> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:solar_mark"));
    public static final StreamCodec<ByteBuf,SolarMark> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_LONG,SolarMark::event,ByteBufCodecs.VAR_INT,SolarMark::first,
        ByteBufCodecs.VAR_INT,SolarMark::second,ByteBufCodecs.VAR_INT,SolarMark::third,SolarMark::new);
    public Type<SolarMark> type(){return TYPE;}
    public static void send(ServerPlayer owner,java.util.List<net.minecraft.world.entity.Mob> targets){
        if(owner instanceof net.neoforged.neoforge.common.util.FakePlayer||!owner.connection.hasChannel(TYPE))return;
        NetworkHandler.sendToClientPlayer(new SolarMark(GuardianElementFx.nextId(),
                targets.isEmpty()?-1:targets.get(0).getId(),targets.size()<2?-1:targets.get(1).getId(),
                targets.size()<3?-1:targets.get(2).getId()),owner);
    }
    public static void handle(SolarMark packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.marks(packet);
    }
}
