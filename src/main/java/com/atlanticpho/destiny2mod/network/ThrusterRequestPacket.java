package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record ThrusterRequestPacket(int forward,int strafe) implements CustomPacketPayload {
    public static final Type<ThrusterRequestPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:thruster_request"));
    public static final StreamCodec<ByteBuf,ThrusterRequestPacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,ThrusterRequestPacket::forward,ByteBufCodecs.VAR_INT,ThrusterRequestPacket::strafe,ThrusterRequestPacket::new);
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ThrusterRequestPacket p,IPayloadContext c){if(c.player() instanceof net.minecraft.server.level.ServerPlayer player){if(com.atlanticpho.destiny2mod.ability.NativeClassAnimations.request(player,0))return;if(player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER)com.atlanticpho.destiny2mod.ability.ArcClassAbilities.dodge(player,p.forward,p.strafe);else com.atlanticpho.destiny2mod.ability.ArcMobility.thrust(player,p.forward,p.strafe);}}
}
