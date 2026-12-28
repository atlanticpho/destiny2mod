package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback;
import com.atlanticpho.destiny2mod.gametest.SkinReloginClientSmoke;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Read the real renderer's result; calling the selector from a test would itself prewarm the skin. */
@Mixin(value = SourceOpaqueFallback.class, remap = false)
public abstract class SkinReloginSelectionProbe {
    @Inject(method = "textureFor", at = @At("RETURN"), require = 1)
    private static void observe(ItemStack stack, ResourceLocation base, ResourceLocation geometry,
            ItemDisplayContext context, boolean realtimeAvailable, CallbackInfoReturnable<ResourceLocation> callback) {
        SkinReloginClientSmoke.observeRendererSelection(stack, base, context, callback.getReturnValue());
    }
}
