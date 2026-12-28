package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.vertex.*;
import java.io.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/** Source 80C3BAF6, forward rendering in the MC entity pass. No I/O on draw. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class StasisCrystalSurface extends SimplePreparableReloadListener<List<StasisCrystalSurface.Chain>> {
    record Chain(ResourceLocation id,List<NativeImage> images){
        void release(){images.forEach(NativeImage::close);}
    }
    private static final class SurfaceMap extends AbstractTexture {
        @Override public void load(ResourceManager manager){}
        void apply(List<NativeImage> levels){
            var first=levels.getFirst();
            TextureUtil.prepareImage(getId(),levels.size()-1,first.getWidth(),first.getHeight());
            bind();
            for(int i=0;i<levels.size();i++){
                var im=levels.get(i);
                im.upload(i,0,0,0,0,im.getWidth(),im.getHeight(),true,false,true,false);
            }
            setFilter(true,true);
        }
    }
    static RenderType type;
    private static ShaderInstance shader;
    private static boolean alternate;
    private static Set<ResourceLocation> resident=Set.of();
    private static ResourceLocation file(String path){
        return ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/stasis/"+path);
    }
    @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_stasis_crystal"),
                DefaultVertexFormat.NEW_ENTITY),value->shader=value);
    }
    @Override protected List<Chain> prepare(ResourceManager manager,ProfilerFiller profiler){
        var result=new ArrayList<Chain>();
        try(var reader=manager.openAsReader(file("surface/surface.json"))){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            if(!data.get("shader").getAsString().equalsIgnoreCase("80C3BAF6"))throw new IOException("Crystal pixel program mismatch");
            for(var v:data.getAsJsonArray("textures")){
                var t=v.getAsJsonObject();
                if(t.get("slot").getAsInt()!=result.size())throw new IOException("Crystal sampler order");
                var images=new ArrayList<NativeImage>();
                result.add(new Chain(file("surface/"+t.get("tag").getAsString().toLowerCase(Locale.ROOT)),images));
                int w=t.get("width").getAsInt(),h=t.get("height").getAsInt();
                for(var mip:t.getAsJsonArray("mips")){
                    try(var stream=manager.open(file(mip.getAsString()))){
                        var im=NativeImage.read(stream);images.add(im);
                        if(im.getWidth()!=w||im.getHeight()!=h)throw new IOException("Crystal mip dimensions");
                        if(w==1&&h==1)break;
                        w=Math.max(1,w/2);h=Math.max(1,h/2);
                    }
                }
                if(images.isEmpty()||images.getLast().getWidth()!=1||images.getLast().getHeight()!=1)throw new IOException("Crystal mip tail");
            }
            if(result.size()!=5)throw new IOException("Crystal material requires five inputs");
            return result;
        }catch(Exception failure){result.forEach(Chain::release);throw new IllegalStateException("Crystal material preparation",failure);}
    }
    @Override protected void apply(List<Chain> chains,ResourceManager manager,ProfilerFiller profiler){
        var maps=RenderStateShard.MultiTextureStateShard.builder();
        var textures=Minecraft.getInstance().getTextureManager();
        Set<ResourceLocation> next=new HashSet<>();
        try{
            for(var chain:chains){
                var id=chain.id().withPrefix(alternate?"crystal_a/":"crystal_b/");
                var texture=new SurfaceMap();
                try{texture.apply(chain.images());textures.register(id,texture);}
                catch(Throwable error){texture.releaseId();throw error;}
                next.add(id);
                maps.add(id,true,true);
            }
            var nextType=RenderType.create("stasis_crystal",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,262144,false,false,
                RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
                .setTextureState(maps.build()).setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE).createCompositeState(false));
            var old=resident;
            resident=Set.copyOf(next);
            type=nextType;
            alternate=!alternate;
            next=old;
        }finally{next.forEach(textures::release);chains.forEach(Chain::release);}
    }
}
