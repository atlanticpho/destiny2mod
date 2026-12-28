package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.*;

/** Original six-face mip chain. CPU pixels belong to preparation; the resident
 * cube belongs to the resource generation. Draw only binds that resident cube. */
final class NativeBowCubeTexture {
    record Source(List<List<ResourceLocation>> faces,boolean srgb) {
        Source { faces=faces.stream().map(List::copyOf).toList(); }
    }
    private static final Map<Source,Integer> CACHE=new HashMap<>();
    private NativeBowCubeTexture(){}
    static Source source(NativeLensRenderer.Texture[] faces,boolean srgb){
        return new Source(Arrays.stream(faces).map(face->Arrays.stream(face.mips).map(mip->{
            var id=ResourceLocation.parse(mip.texture);
            return ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png");
        }).toList()).toList(),srgb);
    }
    static boolean uploaded(Source source){return CACHE.containsKey(source);}
    static void clear(){for(int texture:CACHE.values())GL11.glDeleteTextures(texture);CACHE.clear();}
    static Binding bind(NativeLensRenderer.Texture[] faces,boolean srgb){return bind(source(faces,srgb));}
    static Binding bind(Source source){
        Integer texture=CACHE.get(source);
        return texture==null?null:new Binding(texture);
    }
    /** Decode and pack on the preparation worker. Identical face/mip resources
     * share pixels even when several cube declarations reference them. */
    static Batch prepare(ResourceManager resources,Collection<Source> requested)throws IOException{
        var batch=new Batch();
        try{
            for(var source:requested)batch.add(resources,source);
            return batch;
        }catch(IOException|RuntimeException|Error failure){batch.close();throw failure;}
    }
    static final class Batch implements AutoCloseable {
        private final Set<Source> sources=new LinkedHashSet<>();
        private final Map<ResourceLocation,NativeImage> images=new LinkedHashMap<>();
        // A cancelled resource reload can discard its prepared value before apply.
        private final java.lang.ref.Cleaner.Cleanable ownership=PreparedTextureImages.imageCleaner().register(this,new Faces(images));
        private record Faces(Map<ResourceLocation,NativeImage> images) implements Runnable{
            public void run(){images.values().forEach(NativeImage::close);images.clear();}
        }
        private boolean closed;
        void add(ResourceManager resources,Source source)throws IOException{
            if(source.faces.size()!=6)throw new IOException("Native cube requires six faces");
            int levels=source.faces.getFirst().size(),width=0;
            if(levels==0)throw new IOException("Native cube has no mip levels");
            for(var face:source.faces){
                if(face.size()!=levels)throw new IOException("Native cube mip count differs");
                for(int mip=0;mip<levels;mip++){
                    var location=face.get(mip);
                    var image=images.get(location);
                    if(image==null){
                        image=NativeImage.read(resources.open(location));
                        images.put(location,image);
                    }
                    if(image.getWidth()!=image.getHeight())throw new IOException("Non-square cube upload "+location);
                    if(width==0)width=image.getWidth();
                    if(image.getWidth()!=Math.max(1,width>>mip))throw new IOException("Invalid native cube face dimensions "+location);
                }
            }
            sources.add(source);
        }
        void upload(){upload(sources);}
        void upload(Collection<Source> selected){
            if(closed)throw new IllegalStateException("Native cube preparation is closed");
            RenderSystem.assertOnRenderThreadOrInit();
            for(var source:selected)if(!CACHE.containsKey(source))CACHE.put(source,uploadCube(source,images));
        }
        @Override public void close(){if(closed)return;closed=true;ownership.clean();sources.clear();}
    }
    private static int uploadCube(Source source,Map<ResourceLocation,NativeImage> images){
        int previous=GL11.glGetInteger(GL13.GL_TEXTURE_BINDING_CUBE_MAP),id=GL11.glGenTextures();
        try(var ignored=UploadState.packed2D()){
            GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,id);
            int levels=source.faces.getFirst().size();
            for(int face=0;face<6;face++)for(int mip=0;mip<levels;mip++){
                var pixels=images.get(source.faces.get(face).get(mip));
                GL11.glTexImage2D(GL13.GL_TEXTURE_CUBE_MAP_POSITIVE_X+face,mip,source.srgb?GL21.GL_SRGB8_ALPHA8:GL11.GL_RGBA8,
                    pixels.getWidth(),pixels.getHeight(),0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,((com.atlanticpho.destiny2mod.mixin.client.PreparedImageAccess)(Object)pixels).destiny2mod$rgbaAddress());
            }
            GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL12.GL_TEXTURE_MAX_LEVEL,levels-1);
            GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR_MIPMAP_LINEAR);
            GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
            GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL12.GL_TEXTURE_WRAP_R,GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameterf(GL13.GL_TEXTURE_CUBE_MAP,GL14.GL_TEXTURE_LOD_BIAS,0);
            return id;
        }catch(RuntimeException|Error failure){GL11.glDeleteTextures(id);throw failure;}
        finally{
            GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,previous);
        }
    }
    static final class Binding implements AutoCloseable{
        private final int active,previous;private final boolean seamless;
        private Binding(int texture){
            active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);GlStateManager._activeTexture(GL13.GL_TEXTURE0+12);
            previous=GL11.glGetInteger(GL13.GL_TEXTURE_BINDING_CUBE_MAP);GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,texture);
            seamless=GL11.glIsEnabled(GL32.GL_TEXTURE_CUBE_MAP_SEAMLESS);GL11.glEnable(GL32.GL_TEXTURE_CUBE_MAP_SEAMLESS);
            GlStateManager._activeTexture(active);
        }
        public void close(){GlStateManager._activeTexture(GL13.GL_TEXTURE0+12);GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,previous);if(!seamless)GL11.glDisable(GL32.GL_TEXTURE_CUBE_MAP_SEAMLESS);GlStateManager._activeTexture(active);}
    }
}
