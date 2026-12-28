package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.*;

/** One viewport attachment set per owner. No global pool: a scissored chain
 * retains the previous frame's untouched pixels, even between draw calls. */
final class FrameTarget implements AutoCloseable {
    private final int format,filter;
    private TextureTarget target;

    FrameTarget(int format,int filter){
        this.format=format;
        this.filter=filter;
    }

    boolean matches(int w,int h,boolean depth,boolean stencil){
        return target!=null && target.width==w && target.height==h
            && target.useDepth==depth && target.isStencilEnabled()==(depth && stencil);
    }

    TextureTarget get(int w,int h,boolean depth,boolean stencil){
        if(matches(w,h,depth,stencil))return target;
        close();
        var next=new TextureTarget(w,h,depth,Minecraft.ON_OSX);
        try{
            if(depth && stencil)next.enableStencil();
            if(format!=GL11.GL_RGBA8){
                GlStateManager._bindTexture(next.getColorTextureId());
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,format,w,h,0,GL11.GL_RGBA,GL11.GL_FLOAT,0L);
            }
            next.setFilterMode(filter);
            next.setClearColor(0,0,0,0);
            next.bindWrite(false);
            checkDraw();
            return target=next;
        }catch(RuntimeException|Error failure){
            next.destroyBuffers();
            throw failure;
        }
    }

    TextureTarget current(){return target;}

    @Override public void close(){
        if(target!=null)target.destroyBuffers();
        target=null;
    }

    /** Objects created here share a resize/reload lifetime. External depth and
     * color attachments are only attached, never added to the ownership set. */
    static final class Attachments implements AutoCloseable {
        private final IntArrayList textures=new IntArrayList();
        private final IntArrayList framebuffers=new IntArrayList();

        int texture(){
            int id=GL11.glGenTextures();
            textures.add(id);
            return id;
        }

        int framebuffer(){
            int id=GL30.glGenFramebuffers();
            framebuffers.add(id);
            return id;
        }

        @Override public void close(){
            for(int i=0;i<framebuffers.size();i++)GL30.glDeleteFramebuffers(framebuffers.getInt(i));
            framebuffers.clear();
            for(int i=0;i<textures.size();i++)GlStateManager._deleteTexture(textures.getInt(i));
            textures.clear();
        }
    }

    // Raw MRT callers retain their own binding/state scope and attachment layout.
    static void configure(int filter,boolean depth){
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
        if(depth)GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL14.GL_TEXTURE_COMPARE_MODE,GL11.GL_NONE);
    }

    static void allocateColor(int w,int h,int format,int filter){
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,format,w,h,0,GL11.GL_RGBA,GL11.GL_FLOAT,0L);
        configure(filter,false);
    }

    static void attach(int point,int texture){
        GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,point,GL11.GL_TEXTURE_2D,texture,0);
    }

    static void checkDraw(){
        int status=GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER);
        if(status!=GL30.GL_FRAMEBUFFER_COMPLETE)
            throw new IllegalStateException("Incomplete render target 0x"+Integer.toHexString(status));
    }

    /** Full-size copy from the current render pass, preserving both FBO bindings. */
    int copyDrawColor(){
        int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        if(draw==target.frameBufferId)return -1;
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        try{
            blit(draw,target.frameBufferId,target.width,target.height,GL11.GL_COLOR_BUFFER_BIT);
            return target.getColorTextureId();
        }finally{
            restore(read,draw);
        }
    }

    static void restore(int read,int draw){
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
    }

    /** Leaves the two bindings in place for the owning pass. */
    static void blit(int source,int destination,int w,int h,int mask){
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,destination);
        GL30.glBlitFramebuffer(0,0,w,h,0,0,w,h,mask,GL11.GL_NEAREST);
    }
}
