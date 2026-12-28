package com.atlanticpho.destiny2mod.mixin.client;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Use vanilla's slot sync and its cached index before a dependent gun packet. */
@Mixin(MultiPlayerGameMode.class)
public interface MultiPlayerGameModeAccessor {
    @Invoker("ensureHasSentCarriedItem") void destiny2mod$ensureHasSentCarriedItem();
}
