package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.EmissionCoverageTextures;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A derived image retires with its actual source, never with an item switch. */
@Mixin(TextureManager.class)
public abstract class EmissionCoverageOwnerMixin {
    @Inject(method="register",at=@At("HEAD"))
    private void destiny2mod$replaceCoverageSource(ResourceLocation source,AbstractTexture replacement,CallbackInfo ci){
        var old=((TextureManager)(Object)this).getTexture(source,null);
        if(old!=replacement)EmissionCoverageTextures.retire(source,old);
    }
    @Inject(method="release",at=@At("HEAD"))
    private void destiny2mod$releaseCoverageSource(ResourceLocation source,CallbackInfo ci){
        EmissionCoverageTextures.retire(source,((TextureManager)(Object)this).getTexture(source,null));
    }
    @Inject(method="close",at=@At("HEAD"))
    private void destiny2mod$closeCoverageSources(CallbackInfo ci){
        // Remove derived entries before TextureManager iterates its own map.
        EmissionCoverageTextures.clear();
    }
}
