package com.atlanticpho.destiny2mod.gametest.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Loaded only by runCollectionBatchSmoke. Closing a preview normally grabs
 * and warps the desktop cursor before the next client tick can release it. */
@Mixin(MouseHandler.class)
public abstract class CollectionSmokeMouse {
    @Inject(method="grabMouse()V", at=@At("HEAD"), cancellable=true)
    private void collectionSmoke$keepCursorFree(CallbackInfo ci) {
        if (Boolean.getBoolean("destiny2mod.collectionBatchSmoke") || Boolean.getBoolean("destiny2mod.isolatedAbilitySmoke")) ci.cancel();
    }
}
