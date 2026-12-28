package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.item.ItemStack;

/** One attack edge retained while its weapon has no ready round. No timer
 * guesses a feed deadline and no queued edge may migrate to another weapon. */
public final class ReloadAttackBuffer {
    private WeaponActionIdentity owner;

    public void remember(ItemStack stack, int slot) { owner = WeaponActionIdentity.of(stack, slot); }
    public boolean pending(ItemStack stack, int slot) {
        if (owner != null && !owner.matches(stack, slot)) clear();
        return owner != null;
    }
    public void clear() { owner = null; }
}
