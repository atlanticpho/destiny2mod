package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.TrueTypeGlyphProvider;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.font.FontOption;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

/** One provider chain owns its CPU selection between FontManager preparation and
 * FontSet reload. Never cache a face or an atlas outside that resource version. */
public final class PreparedFontIndex extends ArrayList<GlyphProvider.Conditional> {
    public interface Builder {
        List<GlyphProvider> destiny2mod$buildIndex(List<GlyphProvider.Conditional> chain,
                                                   Int2ObjectMap<IntList> destination,Set<FontOption> options);
    }
    private final ResourceLocation id;
    private final Set<FontOption> options;
    private final boolean exclusive;

    public boolean exclusive(){return exclusive;}
    private Int2ObjectMap<IntList> widths;
    private List<GlyphProvider> selected;

    private PreparedFontIndex(ResourceLocation id, List<GlyphProvider.Conditional> providers,
                              Set<FontOption> options,boolean exclusive) {
        super(providers);
        this.options=options;
        this.exclusive=exclusive;
        this.id=id;
    }

    public static void identify(Map<ResourceLocation,List<GlyphProvider.Conditional>> chains,Set<FontOption> options) {
        // A referenced face can also be used by a different worker. Do not
        // introduce a second concurrent owner of any FreeType face.
        var seen=Collections.newSetFromMap(new IdentityHashMap<GlyphProvider,Boolean>());
        var shared=Collections.newSetFromMap(new IdentityHashMap<GlyphProvider,Boolean>());
        chains.values().forEach(list->list.forEach(c->{if(!seen.add(c.provider()))shared.add(c.provider());}));
        chains.replaceAll((id,list)->{
            if(list.isEmpty())return list;
            // Shared bitmap and Unicode tables are read-only after resolution.
            // Do not make assumptions about subclasses or third-party providers.
            boolean onlyFaces=true;
            for(var entry:list){
                var type=entry.provider().getClass();
                if(type==net.minecraft.client.gui.font.providers.UnihexProvider.class
                        ||type==net.minecraft.client.gui.font.providers.BitmapProvider.class
                        ||type==com.mojang.blaze3d.font.SpaceProvider.class){
                    onlyFaces=false;
                    continue;
                }
                if(!id.getNamespace().equals(Destiny2Mod.MODID)||type!=TrueTypeGlyphProvider.class
                        ||shared.contains(entry.provider()))return list;
                if(!entry.filter().apply(Set.of())||!entry.filter().apply(java.util.EnumSet.allOf(FontOption.class)))
                    onlyFaces=false;
            }
            // A mixed chain can reference the default font. Keep vanilla's
            // warmup for those shared tables, then select with the real filters.
            return new PreparedFontIndex(id,list,options,onlyFaces);
        });
    }

    public void prepare(TextureManager textures,GlyphProvider.Conditional fallback) {
        add(0,fallback);
        index(textures);
    }

    public void index(TextureManager textures) {
        // Construction only sets up empty CPU maps. Never call reload, stitch
        // or resetTextures on a worker. Vanilla selection computes the exact
        // provider priority and width lists, including obfuscated-text order.
        var scratch=new FontSet(textures,id);
        widths=new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
        selected=((Builder)(Object)scratch).destiny2mod$buildIndex(Lists.reverse(this),widths,options);
    }

    public List<GlyphProvider> transfer(Int2ObjectMap<IntList> target,Set<FontOption> current) {
        if(selected==null)return null;
        if(!options.equals(current)){
            selected=null;
            widths=null;
            return null;
        }
        target.putAll(widths);
        var active=selected;
        selected=null;
        widths=null;
        Destiny2Mod.LOGGER.debug("Applied prepared font index {} with {} active providers",id,active.size());
        return active;
    }
}
