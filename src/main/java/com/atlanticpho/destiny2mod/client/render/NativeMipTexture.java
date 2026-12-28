package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.*;

/** Uploaded source mip levels, never generated from the exported top image.
 * Raw and BC7 inputs retain authored LOD, wrap and linear/sRGB sampling.
 */
final class NativeMipTexture extends AbstractTexture {
    private record Key(List<ResourceLocation> levels,boolean srgb,List<Float> lod,int anisotropy,List<Boolean> wrap,int minFilter) {}
    /** Immutable source sampler identity, shared by preparation and resolve.
     * Keep Key.toString for the existing generated resource location. */
    static final class Sampler {
        private final Key key;
        private final BlockTexture blocks;
        private Sampler(Key key){this(key,null);}
        private Sampler(Key key,BlockTexture blocks){this.key=key;this.blocks=blocks;}
        Sampler blockResource(ResourceManager manager,Map<ResourceLocation,BlockTexture> decoded,
                              ResourceLocation id,int width,int height)throws IOException{
            return blockResource(manager,decoded,id,width,height,0);
        }
        Sampler blockResource(ResourceManager manager,Map<ResourceLocation,BlockTexture> decoded,
                              ResourceLocation id,int width,int height,int maskFormat)throws IOException{
            var asset=manager.getResourceOrThrow(id);
            // Pack overrides can replace individual mip levels. Never combine
            // one pack's precompressed chain with another pack's raw levels.
            for(var level:key.levels)if(manager.getResourceOrThrow(level).source()!=asset.source())return this;
            var data=decoded.get(id);
            if(data==null){
                try(var stream=asset.open()){
                    data=maskFormat==0?BlockTexture.read(stream):
                        BlockTexture.maskChain(width,height,maskFormat,key.levels.size(),stream.readAllBytes());
                }
                decoded.put(id,data);
            }
            return new Sampler(key,data);
        }
        List<ResourceLocation> levels(){return key.levels;}
        boolean srgb(){return key.srgb;}
        List<Float> lod(){return key.lod;}
        int anisotropy(){return key.anisotropy;}
        List<Boolean> wrap(){return key.wrap;}
        int minFilter(){return key.minFilter;}
        @Override public boolean equals(Object other){return other instanceof Sampler sampler&&key.equals(sampler.key);}
        @Override public int hashCode(){return key.hashCode();}
        @Override public String toString(){return key.toString();}
    }
    private static final Map<Key,ResourceLocation> CACHE=new HashMap<>();
    private final Key key;
    private Map<ResourceLocation,NativeImage> prepared;
    private BlockTexture blocks;
    private NativeMipTexture(Sampler sampler,Map<ResourceLocation,NativeImage> prepared){
        this.key=sampler.key;this.blocks=sampler.blocks;this.prepared=prepared;
    }
    /** Null identifies the original direct SimpleTexture path. */
    static Sampler sampled(NativeLensRenderer.Texture texture){
        return texture.mips==null||texture.mips.length<2?null:new Sampler(new Key(levels(texture.mips),false,List.of(),0,List.of(),GL11.GL_NEAREST_MIPMAP_LINEAR));
    }
    static Sampler sampled(NativeLensRenderer.Texture texture,boolean srgb,float[] lod,int anisotropy,boolean[] wrap){
        return anisotropy==0?sampled(texture):authored(texture,srgb,lod,anisotropy,wrap,21);
    }
    static Sampler nativeLinear(NativeLensRenderer.Texture texture,boolean srgb,boolean[] wrap){
        return new Sampler(new Key(levels(texture.mips),srgb,List.of(0f,0f,texture.mips.length-1f,1f),1,List.of(wrap[0],wrap[1]),GL11.GL_LINEAR_MIPMAP_LINEAR));
    }
    static Sampler authored(NativeLensRenderer.Texture texture,boolean srgb,float[] lod,int anisotropy,boolean[] wrap,int sourceFilter){
        int minFilter=sourceFilter==20?GL11.GL_LINEAR_MIPMAP_NEAREST:GL11.GL_LINEAR_MIPMAP_LINEAR;
        return new Sampler(new Key(levels(texture.mips),srgb,List.of(lod[0],lod[1],lod[2],lod[3]),anisotropy,List.of(wrap[0],wrap[1]),minFilter));
    }
    static ResourceLocation resolve(ResourceLocation base,NativeLensRenderer.Texture[] mips){
        if(mips==null||mips.length<2)return base;
        return resolve(new Sampler(new Key(levels(mips),false,List.of(),0,List.of(),GL11.GL_NEAREST_MIPMAP_LINEAR)));
    }
    /** An authored anisotropic sampler needs hardware filtering and an sRGB
     * internal format. Separate texture objects avoid changing a shared atlas
     * or the RGBA8 texel-fetch path used by the other native materials. */
    static ResourceLocation resolve(NativeLensRenderer.Texture texture,boolean srgb,float[] lod,int anisotropy,boolean[] wrap){
        return resolve(texture,srgb,lod,anisotropy,wrap,21);
    }
    /** D3D filter20 uses linear texels with a nearest mip; filter21/85 use
     * linear mip interpolation. Keep them in separate immutable cache keys. */
    static ResourceLocation resolve(NativeLensRenderer.Texture texture,boolean srgb,float[] lod,int anisotropy,boolean[] wrap,int sourceFilter){
        return resolve(authored(texture,srgb,lod,anisotropy,wrap,sourceFilter));
    }
    /** Vanilla entity passes expect the same encoded color samples as a PNG.
     * Keep native sRGB bytes in BC storage without adding hardware decoding;
     * source material shaders use authored(..., srgb, ...) separately. */
    static Sampler blockSampler(ResourceLocation id,BlockTexture blocks,boolean wrap){
        var key=new Key(Collections.nCopies(blocks.levels,id),blocks.format==72||blocks.format==99,
            List.of(-.5f,0f,blocks.levels-1f,1f),1,List.of(wrap,wrap),
            wrap?GL11.GL_LINEAR_MIPMAP_LINEAR:GL11.GL_LINEAR_MIPMAP_NEAREST);
        return new Sampler(key,blocks);
    }
    static Sampler colorTable(ResourceLocation id,BlockTexture blocks){
        return new Sampler(new Key(List.of(id),true,List.of(-.5f,0f,0f,1f),1,
            List.of(false,false),GL11.GL_LINEAR_MIPMAP_NEAREST),blocks);
    }
    static Sampler entityColorBlocks(ResourceLocation id,BlockTexture blocks) throws IOException {
        var levels=Collections.nCopies(blocks.levels,id);
        return new Sampler(new Key(levels,false,List.of(0f,0f,blocks.levels-1f,1f),1,
            List.of(true,true),GL11.GL_LINEAR_MIPMAP_LINEAR),blocks);
    }
    private static List<ResourceLocation> levels(NativeLensRenderer.Texture[] mips){
        return Arrays.stream(mips).map(t->{var id=ResourceLocation.parse(t.texture);return ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png");}).toList();
    }
    static ResourceLocation location(Sampler sampler){
        return ResourceLocation.fromNamespaceAndPath("destiny2mod","native_mips/"+UUID.nameUUIDFromBytes(sampler.key.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString());
    }
    static boolean uploaded(Sampler sampler){return CACHE.containsKey(sampler.key);}
    static boolean registered(Sampler sampler,TextureManager textures){
        var id=CACHE.get(sampler.key);return id!=null&&textures.getTexture(id,null)!=null;
    }
    /** A draw may inspect residency; it must not invoke the lazy decoder. */
    static ResourceLocation resident(Sampler sampler){
        var id=CACHE.get(sampler.key);if(id==null)return null;
        var texture=Minecraft.getInstance().getTextureManager().getTexture(id,null);
        return texture!=null&&PreparedTextureUploads.ready(texture)?id:null;
    }
    static void dependency(Sampler sampler,TextureManager textures,PreparedTextureUploads.Batch transfers){
        var id=CACHE.get(sampler.key);if(id==null)return;
        var texture=textures.getTexture(id,null);if(texture==null)return;
        transfers.texture(texture,()->{
            if(textures.getTexture(id,null)==texture){CACHE.remove(sampler.key,id);textures.release(id);}
        });
    }
    private static ResourceLocation resolve(Sampler sampler){
        return register(sampler,Minecraft.getInstance().getTextureManager(),null);
    }
    private static ResourceLocation register(Sampler sampler,TextureManager textures,Map<ResourceLocation,NativeImage> prepared){
        var id=CACHE.get(sampler.key);if(id!=null&&textures.getTexture(id,null)!=null)return id;
        id=location(sampler);textures.register(id,new NativeMipTexture(sampler,prepared));CACHE.put(sampler.key,id);return id;
    }
    static void clear(){for(var id:CACHE.values())Minecraft.getInstance().getTextureManager().release(id);CACHE.clear();}
    /** CPU-only raw source levels. The resource owner schedules this method on
     * Util.backgroundExecutor; no texture IDs or GL state are touched here. */
    static Batch prepare(net.minecraft.server.packs.resources.ResourceProvider resources,Collection<Sampler> requested)throws IOException{
        return prepareSelected(resources,new LinkedHashSet<>(requested));
    }
    // The caller transfers its already unique work list. It is never mutated after scheduling.
    static Batch prepareSelected(net.minecraft.server.packs.resources.ResourceProvider resources,Set<Sampler> samplers)throws IOException{
        var images=new LinkedHashMap<ResourceLocation,NativeImage>();
        try{
            for(var sampler:samplers){
                if(sampler.blocks!=null)continue;
                for(int level=0;level<sampler.key.levels.size();level++){
                    var location=sampler.key.levels.get(level);var image=images.get(location);
                    if(image==null){try(var stream=resources.open(location)){image=NativeImage.read(stream);images.put(location,image);}}
                }
            }
            return new Batch(samplers,images);
        }catch(IOException|RuntimeException|Error failure){images.values().forEach(NativeImage::close);throw failure;}
    }
    static final class Batch implements AutoCloseable {
        private final Set<Sampler> samplers;
        private final Map<ResourceLocation,NativeImage> images;
        private boolean closed;
        private Batch(Set<Sampler> samplers,Map<ResourceLocation,NativeImage> images){this.samplers=samplers;this.images=images;}
        void upload(TextureManager textures){
            if(closed)throw new IllegalStateException("Native mip preparation is closed");
            com.mojang.blaze3d.systems.RenderSystem.assertOnRenderThreadOrInit();
            for(var sampler:samplers)register(sampler,textures,images);
        }
        @Override public void close(){if(closed)return;closed=true;images.values().forEach(NativeImage::close);images.clear();}
    }
    @Override public void load(ResourceManager manager)throws IOException{
        com.mojang.blaze3d.systems.RenderSystem.assertOnRenderThreadOrInit();
        var images=prepared;prepared=null;
        var source=blocks;
        blocks=null;
        if(source!=null){
            int texture=getId();
            var transfers=PreparedTextureUploads.current();
            Runnable submit=()->{
                int previous=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                try{
                    GlStateManager._bindTexture(texture);
                    source.uploadBound(true,false,key.srgb);
                    configure();
                }finally{GlStateManager._bindTexture(previous);}
            };
            if(transfers==null)submit.run();else transfers.after(submit);
            return;
        }
        if(images!=null){upload(images);return;}
        // Non-selected consumers retain the original raw reader. Selected
        // resource preparation registers the same sampler before its first draw.
        try(var state=UploadState.textures()){
            for(int level=0;level<key.levels.size();level++){
                try(var stream=manager.open(key.levels.get(level));var image=NativeImage.read(stream)){
                    uploadLevel(level,image);
                }
            }
            configure();
        }
    }
    private void upload(Map<ResourceLocation,NativeImage> images)throws IOException{
        var transfers=PreparedTextureUploads.current();
        if(transfers!=null){
            int texture=getId();
            for(int level=0;level<key.levels.size();level++)
                transfers.image(images.get(key.levels.get(level)),texture,level,key.anisotropy>0&&key.srgb?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8,false,false,false);
            transfers.after(()->{
                int previous=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                try{
                    GlStateManager._bindTexture(texture);
                    configure();
                }finally{GlStateManager._bindTexture(previous);}
            });
            return;
        }
        uploadImmediate(images);
    }
    private void uploadImmediate(Map<ResourceLocation,NativeImage> images)throws IOException{
        try(var state=UploadState.textures()){
            for(int level=0;level<key.levels.size();level++)uploadLevel(level,images.get(key.levels.get(level)));
            configure();
        }
    }
    private void uploadLevel(int level,NativeImage image){
        GlStateManager._bindTexture(getId());
        // Authored rectangular chains continue with a one-texel short side.
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,level,key.anisotropy>0&&key.srgb?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8,image.getWidth(),image.getHeight(),0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,(java.nio.ByteBuffer)null);
        image.upload(level,0,0,false);
    }
    // These generated IDs are retired by NativeLensRenderer when the resource generation changes.
    @Override public void reset(TextureManager textures,ResourceManager manager,ResourceLocation id,java.util.concurrent.Executor executor){}
    private void configure(){
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,key.levels.size()-1);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MIN_LOD,0);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LOD,key.levels.size()-1);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL14.GL_TEXTURE_LOD_BIAS,0.0f);
        if(key.anisotropy>0){
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,key.minFilter);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,key.wrap.get(0)?GL11.GL_REPEAT:GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,key.wrap.get(1)?GL11.GL_REPEAT:GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D,GL14.GL_TEXTURE_LOD_BIAS,key.lod.get(0));
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MIN_LOD,key.lod.get(1));
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LOD,key.lod.get(2));
            if(GL.getCapabilities().GL_EXT_texture_filter_anisotropic)
                GL11.glTexParameterf(GL11.GL_TEXTURE_2D,EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT,
                    Math.min(key.anisotropy,GL11.glGetFloat(EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT)));
        }
    }
}
