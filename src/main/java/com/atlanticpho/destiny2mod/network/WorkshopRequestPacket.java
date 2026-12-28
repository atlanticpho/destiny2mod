package com.atlanticpho.destiny2mod.network;
import com.atlanticpho.destiny2mod.workshop.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record WorkshopRequestPacket(String weaponId,int revision,int operation,int argument) implements CustomPacketPayload {
    public static final Type<WorkshopRequestPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:workshop_request"));
    public static final StreamCodec<ByteBuf,WorkshopRequestPacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.stringUtf8(64),WorkshopRequestPacket::weaponId,ByteBufCodecs.VAR_INT,WorkshopRequestPacket::revision,
        ByteBufCodecs.VAR_INT,WorkshopRequestPacket::operation,ByteBufCodecs.VAR_INT,WorkshopRequestPacket::argument,WorkshopRequestPacket::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(WorkshopRequestPacket packet,IPayloadContext context) {
        if(context.player() instanceof ServerPlayer player) {
            String notice=Workshop.execute(player,packet.weaponId,packet.revision,packet.operation,packet.argument);
            NetworkHandler.sendToClientPlayer(new WorkshopStatePacket(packet.weaponId,Workshop.balance(player),Workshop.nearStation(player),notice),player);
        }
    }
}
