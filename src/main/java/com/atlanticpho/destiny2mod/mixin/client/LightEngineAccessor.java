package com.atlanticpho.destiny2mod.mixin.client;

import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mixin;

/** Read-only access to the published client lighting snapshot. */
@Mixin(LightEngine.class)
public interface LightEngineAccessor {
    @Accessor("storage") LayerLightSectionStorage<?> destiny2mod$storage();
}
