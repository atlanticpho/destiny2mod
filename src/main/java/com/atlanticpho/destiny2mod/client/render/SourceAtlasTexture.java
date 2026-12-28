package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.*;

/** An owned level-zero atlas copied from an already uploaded RGBA or BC source.
 * The read framebuffer is private; there is no CPU image or texture readback. */
public class SourceAtlasTexture extends AbstractTexture {
    private final int width,height,sourceWidth,sourceHeight;
    private int copyFramebuffer,copyTargetFramebuffer,sampledSource;
    private AbstractTexture sourceOwner;
    private boolean closed;
    public SourceAtlasTexture(int source)throws IOException {
        this(source,null,0,0);
    }
    /** The source stays borrowed until its queued copy finishes or is canceled. */
    public SourceAtlasTexture(AbstractTexture source)throws IOException {
        this(source.getId(),source,0,0);
    }
    /** Writable PBR attachments share the colour atlas's pixel coordinates.
     * Iris's constant 1x1 defaults are expanded from their actual GPU pixels. */
    public SourceAtlasTexture(AbstractTexture source,int width,int height)throws IOException {
        this(source.getId(),source,width,height);
    }
    private SourceAtlasTexture(int source,AbstractTexture sourceOwner,int targetWidth,int targetHeight)throws IOException {
        RenderSystem.assertOnRenderThreadOrInit();
        this.sourceOwner=sourceOwner;
        int texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int unpack=GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING);
        var transfers=PreparedTextureUploads.current();
        try {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,source);
            if(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL13.GL_TEXTURE_COMPRESSED)!=0)sampledSource=source;
            sourceWidth=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH);
            sourceHeight=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);
            if(sourceWidth<=0||sourceHeight<=0)throw new IOException("Source atlas has no uploaded level zero");
            width=targetWidth>0?targetWidth:sourceWidth;height=targetHeight>0?targetHeight:sourceHeight;
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,getId());
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,width,height,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,(java.nio.ByteBuffer)null);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
            if(sampledSource==0){
            copyFramebuffer=GL30.glGenFramebuffers();
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,copyFramebuffer);
            GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,source,0);
            GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
            if(GL30.glCheckFramebufferStatus(GL30.GL_READ_FRAMEBUFFER)!=GL30.GL_FRAMEBUFFER_COMPLETE)
                throw new IOException("Source atlas is not a readable color image");
            }
            if(sampledSource!=0||width!=sourceWidth||height!=sourceHeight){
                copyTargetFramebuffer=GL30.glGenFramebuffers();
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,copyTargetFramebuffer);
                GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,getId(),0);
                GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);
                if(GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER)!=GL30.GL_FRAMEBUFFER_COMPLETE)
                    throw new IOException("Writable atlas copy target is incomplete");
            }
            if(transfers==null)copyImage(getId());
            else{
                int target=getId();
                // GPU-to-GPU copies do not stream host image rows. Submit one
                // image operation instead of hundreds of host-upload slices.
                transfers.after(()->copyDeferred(target));
                transfers.after(this::finishCopy);
                transfers.texture(this,this::close);
            }
        }catch(IOException|RuntimeException|Error error){close();throw error;}
        finally {
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
            if(transfers==null)finishCopy();
            GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,unpack);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
        }
    }
    private void copyDeferred(int texture){
        if(closed)throw new IllegalStateException("Source atlas copy is closed");
        int previousTexture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int previousDraw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        try{copyImage(texture);}finally{
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,previousRead);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,previousDraw);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,previousTexture);
        }
    }
    private void copyImage(int texture){
        if(sampledSource!=0){AtlasBlockCopy.draw(sampledSource,copyTargetFramebuffer,width,height);return;}
        GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,copyFramebuffer);
        if(copyTargetFramebuffer==0){GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,0,0,width,height);return;}
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,copyTargetFramebuffer);
        boolean scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if(scissor)GL11.glDisable(GL11.GL_SCISSOR_TEST);
        try{GL30.glBlitFramebuffer(0,0,sourceWidth,sourceHeight,0,0,width,height,GL11.GL_COLOR_BUFFER_BIT,
                sourceWidth==1&&sourceHeight==1?GL11.GL_NEAREST:GL11.GL_LINEAR);}
        finally{if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);}
    }
    private void finishCopy(){
        if(copyFramebuffer!=0){GL30.glDeleteFramebuffers(copyFramebuffer);copyFramebuffer=0;}
        if(copyTargetFramebuffer!=0){GL30.glDeleteFramebuffers(copyTargetFramebuffer);copyTargetFramebuffer=0;}
        sourceOwner=null;
    }
    public int width(){return width;}
    public int height(){return height;}
    @Override public void load(ResourceManager ignored){}
    @Override public void close(){closed=true;try{finishCopy();}finally{releaseId();}}
}
