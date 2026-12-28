package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Exact float32 UV correspondence; image encoders must never quantize this map as RGB. */
public final class NativeFloatMapTexture extends AbstractTexture {
    /** Direct upload storage belongs to async preparation through the final transfer.
     * TextureManager resets do not re-upload stale maps: the skin reload owner
     * retires the entire material and publishes new inputs for the next generation. */
    public static final class Staging implements AutoCloseable {
        private final int width,height;
        private java.nio.FloatBuffer pixels;
        public Staging(int width,int height){
            if(width<=0||height<=0||width>8192||height>8192)
                throw new IllegalArgumentException("Invalid native UV map size");
            this.width=width;this.height=height;
            pixels=MemoryUtil.memCallocFloat(width*height*4);
        }
        public java.nio.FloatBuffer pixels(){return pixels;}
        public long bytes(){return (long)width*height*16;}
        @Override public void close(){
            if(pixels!=null){MemoryUtil.memFree(pixels);pixels=null;}
        }
    }
    private final Staging staging;
    private boolean staged;
    public NativeFloatMapTexture(Staging staging){this.staging=staging;}
    @Override public void reset(net.minecraft.client.renderer.texture.TextureManager manager,ResourceManager resources,
                                net.minecraft.resources.ResourceLocation id,java.util.concurrent.Executor executor){}
    @Override public void load(ResourceManager resources){
        RenderSystem.assertOnRenderThreadOrInit();
        if(staged)return; // Already staged before TextureManager.register calls load.
        stage(PreparedTextureUploads.current());
    }
    public void stage(PreparedTextureUploads.Batch batch){
        RenderSystem.assertOnRenderThreadOrInit();
        if(staged)return;
        var pixels=java.util.Objects.requireNonNull(staging.pixels,"Retired native UV map");
        if(batch!=null)batch.floatMap(getId(),staging.width,staging.height,pixels);
        else try(var state=UploadState.textures()){
            UploadState.tightlyPacked2D(1);
            GlStateManager._bindTexture(getId());
            allocate(staging.width,staging.height,pixels);
            PreparedTextureUploads.recordTransfer(staging.bytes());
        }
        staged=true;
    }
    static void allocate(int width,int height,java.nio.FloatBuffer pixels){
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL30.GL_RGBA32F,width,height,0,GL11.GL_RGBA,GL11.GL_FLOAT,pixels);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL,0);GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
    }
}
