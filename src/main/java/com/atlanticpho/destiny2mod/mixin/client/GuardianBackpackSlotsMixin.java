package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.gui.GuardianBackpackScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Sophisticated keeps upgrade slots outside menu.slots; retain their original indices in rendering/hit testing. */
@Mixin(AbstractContainerScreen.class)
public abstract class GuardianBackpackSlotsMixin {
    @Redirect(method={"render","findSlot","mouseReleased"},at=@At(value="FIELD",target="Lnet/minecraft/world/inventory/AbstractContainerMenu;slots:Lnet/minecraft/core/NonNullList;"))
    private NonNullList<Slot> destiny2mod$backpackSlots(AbstractContainerMenu menu){return (Object)this instanceof GuardianBackpackScreen screen?screen.displayedSlots():menu.slots;}
}
