package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.GuardianMobility;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Actual movement keys for the already server-accepted ordinary glide.
 * Carries no client velocity, target position, camera pitch or duration. */
public record GuardianGlideInputPacket(long instance,long start,int forward,int left) implements CustomPacketPayload {
    public static final Type<GuardianGlideInputPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_glide_input"));
    public static final StreamCodec<ByteBuf,GuardianGlideInputPacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_LONG,GuardianGlideInputPacket::instance,ByteBufCodecs.VAR_LONG,GuardianGlideInputPacket::start,
        ByteBufCodecs.VAR_INT,GuardianGlideInputPacket::forward,ByteBufCodecs.VAR_INT,GuardianGlideInputPacket::left,GuardianGlideInputPacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianGlideInputPacket packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)GuardianMobility.glideInput(player,packet);
}
}
