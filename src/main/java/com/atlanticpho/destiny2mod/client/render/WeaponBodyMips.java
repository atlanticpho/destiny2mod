package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Small source mip levels are CPU assets. Only an owned material installs one
 * on the actual SimpleTexture, including Iris's own companion textures. */
public final class WeaponBodyMips extends com.atlanticpho.destiny2mod.client.BulkAssetReloadListener<Map<ResourceLocation,WeaponBodyMips.Tail>> {
    public static final WeaponBodyMips INSTANCE=new WeaponBodyMips();
    private static final String PREFIX="weapon_body_mips/";
    record Tail(int level,int width,int height,int[] rgba,TextureMetadataSection metadata,BlockTexture blocks,boolean installed){
        void upload(int texture,boolean blur,boolean clamp){
            GlStateManager._bindTexture(texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL,level);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,level);
            int filter=blur?GL11.GL_LINEAR:GL11.GL_NEAREST;
            int wrap=clamp?GL12.GL_CLAMP_TO_EDGE:GL11.GL_REPEAT;
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,filter);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,filter);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,wrap);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,wrap);
            UploadState.tightlyPacked2D(4);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,level,GL11.GL_RGBA8,width,height,0,
                GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,rgba);
            PreparedTextureUploads.recordTransfer((long)width*height*4);
        }
    }
    private static volatile Map<ResourceLocation,Tail> tails=Map.of();
    // Active full-resolution producers only; the texture manager owns finished images.
    private static final Map<ResourceLocation,Integer> refining=new HashMap<>();
    static boolean fullResolution(ResourceLocation source){return !refining.containsKey(source);}
    private static final ThreadLocal<Binding> CURRENT=new ThreadLocal<>();

    @Override protected Map<ResourceLocation,Tail> prepare(ResourceManager manager,ProfilerFiller profiler){
        var found=new HashMap<ResourceLocation,Tail>();
        var previous=tails;
        var reader=new BlockTexture.Reader();
        manager.listResources("weapon_body_mips",id->id.getPath().endsWith(".bin")).forEach((file,resource)->{
            String path=file.getPath();
            var id=file.withPath(path.substring(PREFIX.length(),path.length()-4));
            var source=DyeBlockPixels.resource(manager,id);
            if(source.isEmpty()||!source.get().sourcePackId().equals(resource.sourcePackId()))return;
            boolean dds=manager.getResource(id).isEmpty();
            boolean fixed=ModelBlocks.installed(resource)&&ModelBlocks.installed(source.get());
            var prior=previous.get(id);
            // Packet and body belong to the same archive. Metadata may still be
            // overridden by a higher pack, even when neither payload is replaced.
            if(fixed&&prior!=null&&prior.installed&&dds==(prior.blocks!=null)){
                try{
                    var meta=source.get().metadata().getSection(TextureMetadataSection.SERIALIZER).orElse(null);
                    found.put(id,new Tail(prior.level,prior.width,prior.height,prior.rgba,meta,prior.blocks,true));
                }catch(IOException error){throw new UncheckedIOException("Reading body metadata "+id,error);}
                return;
            }
            if(dds){
                try(var stream=source.get().open()){
                    reader.read(stream);
                    var blocks=reader.prepared();
                    var metadata=source.get().metadata().getSection(TextureMetadataSection.SERIALIZER).orElse(null);
                    found.put(id,new Tail(0,blocks.width,blocks.height,null,metadata,blocks,fixed));
                }catch(IOException error){throw new UncheckedIOException("Reading weapon DDS "+id,error);}
                return;
            }
            try(var in=new DataInputStream(new java.io.BufferedInputStream(resource.open()))){
                int originalWidth=in.readInt(),originalHeight=in.readInt(),level=in.readInt();
                if(level<0||level>30)throw new IOException("Invalid mip level: "+id);
                int w=Math.max(1,originalWidth>>level),h=Math.max(1,originalHeight>>level);
                if(w>128||h>128)throw new IOException("Invalid mip dimensions: "+id);
                int[] pixels=new int[w*h];
                for(int i=0;i<pixels.length;i++){
                    int argb=in.readInt();
                    pixels[i]=(argb&0xff00ff00)|((argb&255)<<16)|((argb>>16)&255);
                }
                var metadata=source.get().metadata().getSection(TextureMetadataSection.SERIALIZER).orElse(null);
                found.put(id,new Tail(level,w,h,pixels,metadata,null,fixed));
            }catch(IOException error){throw new UncheckedIOException("Reading authored body mip "+file,error);}
        });
        return Map.copyOf(found);
    }
    @Override protected void apply(Map<ResourceLocation,Tail> prepared,ResourceManager manager,ProfilerFiller profiler){tails=prepared;}
    public static boolean compressed(ResourceLocation id){
        var tail=tails.get(id);
        return tail!=null&&tail.blocks!=null;
    }
    public static void shutdown(){AtlasBlockCopy.release();tails=Map.of();}
    static boolean available(ResourceLocation id){return tails.containsKey(id);}
    static Binding bind(ResourceManager resources,Consumer<Refinement> refinements){return new Binding(resources,refinements);}

    static final class Binding implements AutoCloseable {
        final ResourceManager resources;
        final Consumer<Refinement> refinements;
        final Binding previous;
        Binding(ResourceManager resources,Consumer<Refinement> refinements){
            this.resources=resources;this.refinements=refinements;previous=CURRENT.get();CURRENT.set(this);
        }
        public void close(){if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
    }

    /** Hand the prepared blocks straight to the render queue. The texture
     * manager still owns the SimpleTexture and Iris still sees the same ID. */
    public static boolean load(ResourceManager resources,ResourceLocation id,java.util.function.IntSupplier name,
                                     java.util.function.IntPredicate active){
        var tail=tails.get(id);
        if(tail==null)return false;
        var blocks=tail.blocks;
        boolean blur=tail.metadata!=null&&tail.metadata.isBlur();
        boolean clamp=tail.metadata!=null&&tail.metadata.isClamp();
        if(blocks==null){
            var binding=CURRENT.get();
            if(binding==null||binding.resources!=resources)return false;
            int texture=name.getAsInt();
            tail.upload(texture,blur,clamp);
            if(tail.level>0)binding.refinements.accept(new Refinement(resources,id,texture,blur,clamp,()->active.test(texture)));
        }else if(!com.mojang.blaze3d.systems.RenderSystem.isOnRenderThreadOrInit()){
            com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(()->{
                if(tails.get(id)==tail)submitBlocks(blocks,name.getAsInt(),blur,clamp,active);
            });
        }else submitBlocks(blocks,name.getAsInt(),blur,clamp,active);
        return true;
    }
    private static void submitBlocks(BlockTexture blocks,int texture,boolean blur,boolean clamp,
                                     java.util.function.IntPredicate active){
        var uploads=PreparedTextureUploads.current();
        if(uploads==null)blocks.upload(texture,blur,clamp);
        else uploads.after(()->{if(active.test(texture))blocks.upload(texture,blur,clamp);});
    }


    static final class Refinement implements AutoCloseable{
        final ResourceLocation source;final int texture;final boolean blur,clamp;final BooleanSupplier alive;
        final CompletableFuture<NativeImage> pixels;
        boolean claimed,finished;
        Refinement(ResourceManager resources,ResourceLocation source,int texture,boolean blur,boolean clamp,BooleanSupplier alive){
            this.source=source;this.texture=texture;this.blur=blur;this.clamp=clamp;this.alive=alive;
            refining.merge(source,1,Integer::sum);
            pixels=CompletableFuture.supplyAsync(()->{
                try(var in=resources.open(source)){return NativeImage.read(in);}
                catch(IOException error){throw new UncheckedIOException("Decoding "+source,error);}
            },Util.backgroundExecutor());
        }
        void submit(PreparedTextureUploads.Batch transfers){
            var image=pixels.join();claimed=true;
            transfers.refine(image,texture,blur,clamp,alive);
            transfers.after(()->{
                finish();
                if(alive.getAsBoolean())EmissionCoverageTextures.refined(source,texture);
            });
        }
        private void finish(){
            if(!finished){finished=true;refining.computeIfPresent(source,(key,count)->count==1?null:count-1);}
        }
        public void close(){finish();if(!claimed){claimed=true;pixels.thenAccept(NativeImage::close);}}
    }
}
