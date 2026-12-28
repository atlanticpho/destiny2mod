package com.atlanticpho.destiny2mod.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A completed server timer permits the matching pending client request to discharge. */
public record ServerMessageWeaponCharge(String request, boolean ready) implements CustomPacketPayload {
    public static final Type<ServerMessageWeaponCharge> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","weapon_charge_ready"));
    public static final StreamCodec<FriendlyByteBuf,ServerMessageWeaponCharge> CODEC = StreamCodec.of(
        (b,m) -> { b.writeUtf(m.request,64); b.writeBoolean(m.ready); },
        b -> new ServerMessageWeaponCharge(b.readUtf(64),b.readBoolean()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(ServerMessageWeaponCharge m, IPayloadContext c) {
        if(c.flow().isClientbound())
            com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.reply(m.request,m.ready);
    }
}
