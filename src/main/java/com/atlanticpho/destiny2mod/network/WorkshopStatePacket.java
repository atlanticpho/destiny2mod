package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record WorkshopStatePacket(String weaponId,int glimmer,boolean station,String notice) implements CustomPacketPayload {
    public static final Type<WorkshopStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:workshop_state"));
    public static final StreamCodec<ByteBuf,WorkshopStatePacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.stringUtf8(64),WorkshopStatePacket::weaponId,ByteBufCodecs.VAR_INT,WorkshopStatePacket::glimmer,
        ByteBufCodecs.BOOL,WorkshopStatePacket::station,
        ByteBufCodecs.stringUtf8(256),WorkshopStatePacket::notice,WorkshopStatePacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(WorkshopStatePacket packet,IPayloadContext context) {
        com.atlanticpho.destiny2mod.client.gui.WeaponWorkshopScreen.receive(packet);
    }
}
