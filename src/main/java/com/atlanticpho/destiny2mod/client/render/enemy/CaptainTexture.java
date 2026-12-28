package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.client.render.PreparedTextureUploads;
import com.atlanticpho.destiny2mod.client.render.PendingRgba;
import com.atlanticpho.destiny2mod.client.render.ModelBlocks;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.Executor;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** One resource version. Source pixels are prepared before tracking begins.
 * Full-size transfers are requested only for material slots of tracked variants. */
final class CaptainTexture extends SimpleTexture {
    private NativeImage full;
    private NativeImage small;
    private java.nio.ByteBuffer preview;
    private void releasePreview(){
        if(preview!=null){
            org.lwjgl.system.MemoryUtil.memFree(preview);
            preview=null;
        }
    }
    private int mipWidth,mipHeight;
    private PendingRgba pending;
    private ModelBlocks blocks;
    private final int level;
    private final boolean linear, clampEdges;
    private boolean registered;

    CaptainTexture(ResourceLocation key,ResourceManager resources) {
        super(key);
        var binding=ModelBlocks.builtIn(resources,key);
        if(binding!=null){
            try {
                blocks=binding.prepare(resources);
                var metadata=ModelBlocks.metadata(resources,key,null);
                linear=metadata!=null&&metadata.isBlur();
                clampEdges=metadata!=null&&metadata.isClamp();
                int n=0;
                while((Math.max(blocks.width,blocks.height)>>n)>256)n++;
                level=n;
                mipWidth=Math.max(1,blocks.width>>n);
                mipHeight=Math.max(1,blocks.height>>n);
                if(n>0)preview=binding.small(resources,mipWidth,mipHeight);
                return;
            } catch(IOException e) {
                throw new UncheckedIOException(key.toString(),e);
            }
        }
        var image=TextureImage.load(resources,key);
        try {
            full=image.getImage();
            var metadata=image.getTextureMetadata();
            linear=metadata!=null && metadata.isBlur();
            clampEdges=metadata!=null && metadata.isClamp();
            int n=0;
            while ((Math.max(full.getWidth(),full.getHeight())>>n)>256) n++;
            level=n;
            mipWidth=Math.max(1,full.getWidth()>>n);
            mipHeight=Math.max(1,full.getHeight()>>n);
            if (n>0) {
                small=new NativeImage(full.format(),mipWidth,mipHeight,false);
                full.resizeSubRectTo(0,0,full.getWidth(),full.getHeight(),small);
                pending=PendingRgba.prepare(full);
                if(pending!=null){full.close();full=null;}
            }
        } catch(IOException e) {
            image.close();
            throw new UncheckedIOException(key.toString(),e);
        } catch(RuntimeException|Error e) {
            close();
            throw e;
        }
    }

    // Entity residency, before drawing. At most 256 x 256 per requested texture.
    private void installMip() {
        if(level==0&&blocks!=null){
            blocks.install(getId(),linear,clampEdges);
            blocks=null;
            return;
        }
        GlStateManager._bindTexture(getId());
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_BASE_LEVEL,level);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,level);
        // Define and populate this level in one call. SubImage on an isolated nonzero
        // mip before level zero exists produces INVALID_VALUE on the tested AMD driver.
        setFilter(linear,false);
        int wrap=clampEdges?GL12.GL_CLAMP_TO_EDGE:GL11.GL_REPEAT;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,wrap);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,wrap);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT,4);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH,0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS,0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS,0);
        if(preview!=null){
            try{
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,level,GL11.GL_RGBA8,mipWidth,mipHeight,0,
                        GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,preview);
            }finally{releasePreview();}
        }else{
            // TextureImage and its resized preview are already native RGBA.
            // Keep the owner alive through the GL call and retire it here.
            var mip=level==0?full:small;
            if(level==0)full=null;else small=null;
            try(mip){
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,level,GL11.GL_RGBA8,mipWidth,mipHeight,0,
                        GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,
                        ((com.atlanticpho.destiny2mod.mixin.client.PreparedImageAccess)(Object)mip).destiny2mod$rgbaAddress());
            }
        }
    }

    void request(PreparedTextureUploads.Batch uploads) {
        // Installing the preview consumes its storage. A level-zero source
        // has only this one transfer and never enters the refinement queue.
        if(blocks!=null){
            installMip();
            if(level==0)return;
            int target=getId();
            uploads.model(blocks,target,linear,clampEdges,()->id==target);
            blocks=null;
        }else if(pending!=null){
            installMip();
            int target=getId();
            uploads.refine(pending,target,linear,clampEdges,()->id==target);
            pending=null;
        }else if (full!=null) {
            installMip();
            if(level==0)return;
            int target=getId();
            uploads.refine(full,target,linear,clampEdges,()->id==target);
            full=null;
        }
    }
    @Override public void load(ResourceManager resources) {
        // TextureManager takes ownership of the prepared GL name, without another codec pass.
        registered=true;
    }
    @Override public void reset(TextureManager manager,ResourceManager resources,ResourceLocation key,Executor executor) {
        // The captain reload listener owns replacement. Retain the previous mip until apply.
    }
    void retire(TextureManager manager) {
        if (registered && manager.getTexture(location,null)==this) manager.release(location);
        else { close(); releaseId(); }
    }
    @Override public void close() {
        if (full!=null) full.close();
        if(pending!=null){pending.close();pending=null;}
        blocks=null;
        releasePreview();
        if(small!=null)small.close();
        small=null;full=null;
    }
}
