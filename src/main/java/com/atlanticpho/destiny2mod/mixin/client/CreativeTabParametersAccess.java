package com.atlanticpho.destiny2mod.mixin.client;

import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTabs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreativeModeTabs.class)
public interface CreativeTabParametersAccess {
    @Accessor("CACHED_PARAMETERS") static ItemDisplayParameters destiny2$current(){throw new AssertionError();}
    @Accessor("CACHED_PARAMETERS") static void destiny2$publish(ItemDisplayParameters parameters){throw new AssertionError();}
}
