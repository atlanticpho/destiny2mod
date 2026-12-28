package com.atlanticpho.destiny2mod.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Validated MC trigger input, independent of successful projectile events. */
public record ServerWeaponTriggerPacket(int entityId, UUID entityUuid, boolean down,
        ResourceLocation gun, int slot, String instance) implements CustomPacketPayload {
    public static final Type<ServerWeaponTriggerPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:server_weapon_trigger"));
    public static final StreamCodec<FriendlyByteBuf,ServerWeaponTriggerPacket> CODEC=StreamCodec.of(
        (b,m)->{b.writeVarInt(m.entityId);b.writeUUID(m.entityUuid);b.writeBoolean(m.down);b.writeResourceLocation(m.gun);b.writeByte(m.slot);b.writeUtf(m.instance,64);},
        b->new ServerWeaponTriggerPacket(b.readVarInt(),b.readUUID(),b.readBoolean(),b.readResourceLocation(),b.readUnsignedByte(),b.readUtf(64)));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ServerWeaponTriggerPacket m,IPayloadContext c){com.atlanticpho.destiny2mod.client.input.NativeTriggerInput.accept(m);}
}
