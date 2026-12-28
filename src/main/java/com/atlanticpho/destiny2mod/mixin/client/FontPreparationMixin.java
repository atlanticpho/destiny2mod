package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.PreparedFontIndex;
import com.mojang.blaze3d.font.GlyphProvider;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FontManager.class)
abstract class FontPreparationMixin {
    @Shadow @Final private TextureManager textureManager;

    @Shadow private static java.util.Set<net.minecraft.client.gui.font.FontOption> getFontOptions(
            net.minecraft.client.Options options){throw new AssertionError();}

    @Inject(method="resolveProviders",at=@At("RETURN"))
    private void destiny2mod$markChains(CallbackInfoReturnable<Map<ResourceLocation,List<GlyphProvider.Conditional>>> result){
        var options=net.minecraft.client.Minecraft.getInstance().options;
        if(options!=null)PreparedFontIndex.identify(result.getReturnValue(),java.util.Set.copyOf(getFontOptions(options)));
    }

    @Inject(method="finalizeProviderLoading",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$prepareWidths(List<GlyphProvider.Conditional> chain,GlyphProvider.Conditional fallback,
                                           CallbackInfo callback){
        if(chain instanceof PreparedFontIndex prepared&&prepared.exclusive()){
            prepared.prepare(textureManager,fallback);
            callback.cancel();
        }
    }

    @Inject(method="finalizeProviderLoading",at=@At("RETURN"))
    private void destiny2mod$indexResolvedChain(List<GlyphProvider.Conditional> chain,GlyphProvider.Conditional fallback,
                                               CallbackInfo callback){
        // Preserve vanilla warmup and fallback insertion for shared providers.
        if(chain instanceof PreparedFontIndex prepared&&!prepared.exclusive())prepared.index(textureManager);
    }
}
