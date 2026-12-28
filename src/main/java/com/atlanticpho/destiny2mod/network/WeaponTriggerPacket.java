package com.atlanticpho.destiny2mod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record WeaponTriggerPacket(boolean down,ResourceLocation gun,int slot,String instance) implements CustomPacketPayload {
    public static final Type<WeaponTriggerPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:weapon_trigger"));
    public static final StreamCodec<FriendlyByteBuf,WeaponTriggerPacket> CODEC=StreamCodec.of(
        (b,m)->{b.writeBoolean(m.down);b.writeResourceLocation(m.gun);b.writeByte(m.slot);b.writeUtf(m.instance,64);},
        b->new WeaponTriggerPacket(b.readBoolean(),b.readResourceLocation(),b.readUnsignedByte(),b.readUtf(64)));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(WeaponTriggerPacket m,IPayloadContext c){
        if(c.flow().isServerbound()&&c.player() instanceof ServerPlayer p)
            com.atlanticpho.destiny2mod.combat.WeaponTriggerState.accept(p,m.down,m.gun,m.slot,m.instance);
}
}
