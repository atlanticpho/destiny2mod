package com.atlanticpho.destiny2mod.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client requests a charge; never supplies a duration or a completion time. */
public record ClientMessageWeaponCharge(String request, boolean start, ResourceLocation gunId,
        int slot, String instance) implements CustomPacketPayload {
    public static final Type<ClientMessageWeaponCharge> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod","weapon_charge"));
    public static final StreamCodec<FriendlyByteBuf,ClientMessageWeaponCharge> CODEC = StreamCodec.of(
        (b,m) -> { b.writeUtf(m.request,64); b.writeBoolean(m.start); b.writeResourceLocation(m.gunId); b.writeByte(m.slot); b.writeUtf(m.instance,64); },
        b -> new ClientMessageWeaponCharge(b.readUtf(64),b.readBoolean(),b.readResourceLocation(),b.readUnsignedByte(),b.readUtf(64)));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public void apply(ServerPlayer player) {
        if (!ClientMessagePlayerShoot.matchesWeapon(player,gunId,slot,instance)) return;
        com.atlanticpho.destiny2mod.combat.WeaponChargeService.request(player,this);
    }
    public static void handle(ClientMessageWeaponCharge m, IPayloadContext c) {
        if(c.flow().isServerbound() && c.player() instanceof ServerPlayer p) m.apply(p);
    }
}
