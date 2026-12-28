package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Explicit source + one-use snapshot for stored weapons; legacy commands remain main-hand only. */
public record SkinRequestPacket(String weaponId,String shader,String source,String token) implements CustomPacketPayload {
    public SkinRequestPacket(String weaponId,String shader){this(weaponId,shader,"","");}
    public static final Type<SkinRequestPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:weapon_shader"));
    public static final StreamCodec<ByteBuf,SkinRequestPacket> CODEC=StreamCodec.composite(
        ByteBufCodecs.stringUtf8(64),SkinRequestPacket::weaponId,ByteBufCodecs.stringUtf8(128),SkinRequestPacket::shader,
        ByteBufCodecs.stringUtf8(16),SkinRequestPacket::source,ByteBufCodecs.stringUtf8(64),SkinRequestPacket::token,SkinRequestPacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(SkinRequestPacket packet,IPayloadContext context){
        if(context.player() instanceof net.minecraft.server.level.ServerPlayer player){
            if(packet.source.isEmpty()&&packet.token.isEmpty())com.atlanticpho.destiny2mod.item.WeaponShaderService.applyMainHand(player,packet.weaponId,packet.shader);
            else com.atlanticpho.destiny2mod.menu.ArmoryService.applyShader(player,packet.token,packet.source,packet.weaponId,packet.shader);
        }
}
}
