package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Rendering leases contain identities only, never inventory contents or menu capabilities. */
public record WeaponResourceOwnersPacket(UUID player,long revision,List<String> weapons) implements CustomPacketPayload {
    public static final Type<WeaponResourceOwnersPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:weapon_resource_owners"));
    public static final StreamCodec<ByteBuf,WeaponResourceOwnersPacket> CODEC=StreamCodec.of((buffer,value)->{
        buffer.writeLong(value.player.getMostSignificantBits());buffer.writeLong(value.player.getLeastSignificantBits());
        buffer.writeLong(value.revision);ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).encode(buffer,value.weapons);
    },buffer->new WeaponResourceOwnersPacket(new UUID(buffer.readLong(),buffer.readLong()),buffer.readLong(),
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).decode(buffer)));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(WeaponResourceOwnersPacket packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.owners(packet);
    }
}
