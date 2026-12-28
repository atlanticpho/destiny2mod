package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.CreativeTabPreparation;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeTabOpenMixin {
    @Inject(method="tryRebuildTabContents",at=@At("HEAD"))
    private void destiny2$finishPendingTabs(CallbackInfoReturnable<Boolean> result){CreativeTabPreparation.opening();}
}
