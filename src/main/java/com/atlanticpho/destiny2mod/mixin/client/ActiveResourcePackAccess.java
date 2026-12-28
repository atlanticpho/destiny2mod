package com.atlanticpho.destiny2mod.mixin.client;

import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The exact pack generation currently served by the texture manager's facade. */
@Mixin(ReloadableResourceManager.class)
public interface ActiveResourcePackAccess {
    @Accessor("resources") CloseableResourceManager destiny2mod$activePacks();
}