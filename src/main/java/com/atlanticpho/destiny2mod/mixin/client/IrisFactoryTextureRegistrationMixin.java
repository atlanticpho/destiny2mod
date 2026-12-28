package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages;
import com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Register owns the full original load, ID tracking and byPath publication. */
@Mixin(TextureManager.class)
public abstract class IrisFactoryTextureRegistrationMixin {
    @Shadow @Final private ResourceManager resourceManager;

    @Inject(method="reload",at=@At("HEAD"))
    private void destiny2mod$retirePreparedGeneration(CallbackInfoReturnable<java.util.concurrent.CompletableFuture<Void>> result){
        WeaponResourcePreparation.clear();
    }
    @Inject(method="close",at=@At("HEAD"))
    private void destiny2mod$retirePreparedTextures(CallbackInfo result){WeaponResourcePreparation.clear();com.atlanticpho.destiny2mod.client.render.NativeWeaponEffectDefinitions.releaseAreaMeshes();com.atlanticpho.destiny2mod.client.render.WeaponBodyMips.shutdown();}

    @WrapMethod(method="register(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)V")
    private void destiny2mod$parallelFactory(ResourceLocation path,AbstractTexture texture,Operation<Void> original){
        // GeckoLib probes every newly requested SimpleTexture for PNG animation.
        // Only skip the probe for built-in DDS. Pack PNGs retain animation metadata. Its ordinary SimpleTexture
        // registration follows immediately and owns the actual transfer.
        if(texture instanceof software.bernie.geckolib.cache.texture.AnimatableTexture
            && (com.atlanticpho.destiny2mod.client.render.WeaponBodyMips.compressed(path)
                || com.atlanticpho.destiny2mod.client.render.ModelBlocks.builtIn(resourceManager,path)!=null))return;
        boolean holder=IrisFactoryPbrImages.wantsHolder(texture);
        original.call(path,texture);
        if(holder)IrisFactoryPbrImages.registered((TextureManager)(Object)this,path,texture);
    }
}
