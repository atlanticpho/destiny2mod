package com.atlanticpho.destiny2mod.mixin.client;

import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import net.minecraft.world.level.chunk.DataLayer;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.Mixin;

/** Read-only access to the published client lighting snapshot. */
@Mixin(LayerLightSectionStorage.class)
public interface LightSectionAccessor {
    @org.spongepowered.asm.mixin.gen.Accessor("visibleSectionData")
    net.minecraft.world.level.lighting.DataLayerStorageMap<?> destiny2mod$published();
    @Invoker("getDataLayer") DataLayer destiny2mod$layer(long section,boolean updating);
}
