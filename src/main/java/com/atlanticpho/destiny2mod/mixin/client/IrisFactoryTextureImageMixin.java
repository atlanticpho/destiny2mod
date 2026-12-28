package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureUploads;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Exact CPU-image handoff; outside a prepared scope the original reader runs. */
@Mixin(SimpleTexture.class)
public abstract class IrisFactoryTextureImageMixin extends AbstractTexture implements IrisFactoryPbrImages.Source {
    @Shadow @Final protected ResourceLocation location;
    @Unique @Override public ResourceLocation destiny2mod$sourceLocation(){return location;}

    @WrapMethod(method="load")
    private void destiny2mod$loadBodyBlocks(ResourceManager resources,Operation<Void> original) throws java.io.IOException {
        if(com.atlanticpho.destiny2mod.client.render.WeaponBodyMips.load(resources,location,this::getId,name->id==name))return;
        if(PreparedTextureImages.loadModel(resources,location,this::getId,name->id==name,
                ()->net.minecraft.client.Minecraft.getInstance().getTextureManager().getTexture(location,null)==this))return;
        original.call(resources);
    }

    @Inject(method="getTextureImage(Lnet/minecraft/server/packs/resources/ResourceManager;)Lnet/minecraft/client/renderer/texture/SimpleTexture$TextureImage;",
        at=@At("HEAD"),cancellable=true)
    private void destiny2mod$preparedCompanion(ResourceManager resources,CallbackInfoReturnable<Object> result){
        var image=PreparedTextureImages.take(resources,location);
        if(image!=null)result.setReturnValue(image);
    }

    @WrapMethod(method="doLoad")
    private void destiny2mod$stageUpload(NativeImage image,boolean blur,boolean clamp,Operation<Void> original){
        var transfers=PreparedTextureUploads.current();
        
        int texture=getId();
        if(transfers==null){original.call(image,blur,clamp);return;}
        
            transfers.simple(image,texture,blur,clamp,()->id==texture);
    }
}
