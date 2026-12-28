package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.api.item.IGun;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Input ownership, independent of mutable ammunition and perk components. */
public record WeaponActionIdentity(ResourceLocation gunId, int slot, String instance) {
    public static final StreamCodec<FriendlyByteBuf, WeaponActionIdentity> STREAM_CODEC = StreamCodec.of(
        (buffer, value) -> { buffer.writeResourceLocation(value.gunId); buffer.writeByte(value.slot); buffer.writeUtf(value.instance, 64); },
        buffer -> new WeaponActionIdentity(buffer.readResourceLocation(), buffer.readUnsignedByte(), buffer.readUtf(64)));

    public static WeaponActionIdentity of(ItemStack stack, int slot) {
        var gun = IGun.getIGunOrNull(stack);
        if (gun == null) throw new IllegalArgumentException("Weapon action requires a gun");
        return new WeaponActionIdentity(gun.getGunId(stack), slot, ShotContext.weaponId(stack));
    }

    public boolean matches(ItemStack stack, int selected) {
        var gun = IGun.getIGunOrNull(stack);
        return slot >= 0 && slot < 9 && slot == selected && gun != null
            && gunId.equals(gun.getGunId(stack)) && !instance.isEmpty()
            && instance.equals(ShotContext.weaponId(stack));
    }

    public boolean matches(ServerPlayer player) {
        return player.isAlive() && matches(player.getMainHandItem(), player.getInventory().selected);
    }
}
