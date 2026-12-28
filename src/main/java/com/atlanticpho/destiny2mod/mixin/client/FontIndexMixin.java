package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.PreparedFontIndex;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.font.GlyphProvider;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.font.FontOption;
import net.minecraft.client.gui.font.FontSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FontSet.class)
abstract class FontIndexMixin implements PreparedFontIndex.Builder {
    @Shadow @Final private Int2ObjectMap<IntList> glyphsByWidth;
    @Shadow protected abstract List<GlyphProvider> selectProviders(List<GlyphProvider.Conditional> chain,Set<FontOption> options);

    @Override public List<GlyphProvider> destiny2mod$buildIndex(List<GlyphProvider.Conditional> chain,
                                                              Int2ObjectMap<IntList> destination,Set<FontOption> options){
        var active=selectProviders(chain,options);
        destination.putAll(glyphsByWidth);
        return active;
    }

    @Inject(method="selectProviders",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$publishWidths(List<GlyphProvider.Conditional> chain,Set<FontOption> options,
                                          CallbackInfoReturnable<List<GlyphProvider>> result){
        // FontManager supplies a reversed view of the resolved list.
        if(Lists.reverse(chain) instanceof PreparedFontIndex prepared){
            var active=prepared.transfer(glyphsByWidth,options);
            if(active!=null)result.setReturnValue(active);
        }
    }
}
