package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.perk.MasterworkTracker;
import com.atlanticpho.destiny2mod.perk.WeaponPerkEvents;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Intent only: no candidate ids or writable item data accepted from the client. */
public record RefitRequestPacket(String weaponId, int column, int expected, int selection) implements CustomPacketPayload {
    public static final Type<RefitRequestPacket> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:refit"));
    public static final StreamCodec<ByteBuf, RefitRequestPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(64), RefitRequestPacket::weaponId,
        ByteBufCodecs.VAR_INT, RefitRequestPacket::column,
        ByteBufCodecs.VAR_INT, RefitRequestPacket::expected,
        ByteBufCodecs.VAR_INT, RefitRequestPacket::selection, RefitRequestPacket::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(RefitRequestPacket packet, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && apply(player, packet)) player.inventoryMenu.broadcastChanges();
    }
    public static boolean apply(ServerPlayer player, RefitRequestPacket packet) {
        var stack = player.getMainHandItem();
        if (!player.isAlive() || player.isSpectator() || player.containerMenu != player.inventoryMenu
            || !(stack.getItem() instanceof GunItem gun) || packet.weaponId.isEmpty()
            || !packet.weaponId.equals(ShotContext.weaponId(stack))) return false;
        if (player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get()) > player.level().getGameTime()) return false;
        int matches = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++)
            if (packet.weaponId.equals(ShotContext.weaponId(player.getInventory().getItem(i)))) matches++;
        if (matches != 1) return false;
        return change(player,stack,packet.column,packet.expected,packet.selection);
    }
    /** Used after the armory has validated ownership, source snapshot and combat state. */
    public static boolean change(ServerPlayer player,net.minecraft.world.item.ItemStack stack,int column,int expected,int selection) {
        if(!(stack.getItem() instanceof GunItem gun))return false;
        WeaponPerkData data = stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null) return false;
        if (column == 0) {
            if (selection != expected + 1 || !MasterworkTracker.confirm(stack, expected)) return false;
            MasterworkTracker.announceLevelUp(player, stack);
            return true;
        }
        var candidates = switch (column) {
            case 1 -> data.trait1(); case 2 -> data.trait2(); case 3 -> data.originTrait(); default -> java.util.List.<ResourceLocation>of();
        };
        int current = switch (column) { case 1 -> data.trait1Selected(); case 2 -> data.trait2Selected(); case 3 -> data.originSelected(); default -> -1; };
        if (current != expected || selection == current || selection < 0 || selection >= candidates.size()) return false;
        var id = candidates.get(selection);
        if (!id.getNamespace().equals("destiny2mod") || WeaponPerkRegistry.getPerk(id.getPath()) == null) return false;
        if (column <= 2 && !WeaponPerkRegistry.traitCandidates(gun.getGunId(stack), column).contains(id)) return false;
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(), new WeaponPerkData(data.archetype(), data.barrel(), data.magazine(),
            data.trait1(), column == 1 ? selection : data.trait1Selected(),
            data.trait2(), column == 2 ? selection : data.trait2Selected(),
            data.originTrait(), column == 3 ? selection : data.originSelected(),
            data.masterworkTier(), data.masterworkProgress(), data.masterworkKills(), data.masterworkStat(), data.mods()));
        WeaponPerkEvents.clear(player);
        return true;
    }
}
