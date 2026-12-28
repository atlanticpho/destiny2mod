package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL30;

/** Independent depth-only snapshot. Its owner decides when the source changes.
 * The current draw FBO (Iris hand pass) may differ from Minecraft's main FBO. */
final class SceneDepth implements AutoCloseable {
    private final FrameTarget.Attachments owned=new FrameTarget.Attachments();
    private int texture,framebuffer,width,height,format;
    static void allocate(int w,int h,int format){
        int transfer=packed(format)?GL30.GL_DEPTH_STENCIL:GL11.GL_DEPTH_COMPONENT;
        int type=format==GL30.GL_DEPTH32F_STENCIL8?GL30.GL_FLOAT_32_UNSIGNED_INT_24_8_REV:
            packed(format)?GL30.GL_UNSIGNED_INT_24_8:GL11.GL_FLOAT;
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,format,w,h,0,transfer,type,0L);
        FrameTarget.configure(GL11.GL_NEAREST,true);
    }

    static int attachment(int format){
        return packed(format)?GL30.GL_DEPTH_STENCIL_ATTACHMENT:GL30.GL_DEPTH_ATTACHMENT;
    }

    int texture(){return texture;}
    int width(){return width;}
    int height(){return height;}

    int capture(){return capture(Minecraft.getInstance().getMainRenderTarget(),false);}
    int captureDraw(){return capture(Minecraft.getInstance().getMainRenderTarget(),true);}

    int capture(RenderTarget main,boolean fromDraw){
        RenderSystem.assertOnRenderThread();
        try(var state=new State()){
            int source=fromDraw&&state.draw!=0?state.draw:main.frameBufferId;
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);
            int kind=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_READ_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,
                    GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE);
            // A color-only pass has no world depth of its own. Read the MC attachment itself.
            if(kind==GL11.GL_NONE&&source!=main.frameBufferId){
                source=main.frameBufferId;
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source);
                kind=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_READ_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,
                        GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE);
            }
            int actual=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_READ_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,
                    GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_NAME);
            int sourceFormat,sourceWidth,sourceHeight;
            if(fromDraw&&kind==GL30.GL_RENDERBUFFER){
                int previous=GL11.glGetInteger(GL30.GL_RENDERBUFFER_BINDING);
                GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER,actual);
                try{
                    sourceFormat=GL30.glGetRenderbufferParameteri(GL30.GL_RENDERBUFFER,GL30.GL_RENDERBUFFER_INTERNAL_FORMAT);
                    sourceWidth=GL30.glGetRenderbufferParameteri(GL30.GL_RENDERBUFFER,GL30.GL_RENDERBUFFER_WIDTH);
                    sourceHeight=GL30.glGetRenderbufferParameteri(GL30.GL_RENDERBUFFER,GL30.GL_RENDERBUFFER_HEIGHT);
                }finally{GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER,previous);}
            }else{
                if(kind!=GL11.GL_TEXTURE||actual<=0||actual==texture||(framebuffer!=0&&source==framebuffer))
                    throw new IllegalStateException("Missing or aliased scene depth");
                if(!fromDraw&&actual!=main.getDepthTextureId())
                    throw new IllegalStateException("Unexpected MC depth attachment");
                int level=fromDraw?GL30.glGetFramebufferAttachmentParameteri(GL30.GL_READ_FRAMEBUFFER,
                        GL30.GL_DEPTH_ATTACHMENT,GL30.GL_FRAMEBUFFER_ATTACHMENT_TEXTURE_LEVEL):0;
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,actual);
                sourceFormat=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,level,GL11.GL_TEXTURE_INTERNAL_FORMAT);
                sourceWidth=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,level,GL11.GL_TEXTURE_WIDTH);
                sourceHeight=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,level,GL11.GL_TEXTURE_HEIGHT);
            }
            if(!supported(sourceFormat)||sourceWidth<=0||sourceHeight<=0
                ||(!fromDraw && (sourceWidth!=main.width||sourceHeight!=main.height)))
                throw new IllegalStateException("Unsupported MC depth texture dimensions/format");
            // A shader pack may back the active viewport with a larger texture.
            // Preserve the original blit extent and normalized viewport UVs.
            sourceWidth=Math.min(sourceWidth,main.width);
            sourceHeight=Math.min(sourceHeight,main.height);
            if(texture==0)texture=owned.texture();
            if(framebuffer==0)framebuffer=owned.framebuffer();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
            if(width!=sourceWidth||height!=sourceHeight||format!=sourceFormat){
                // Reallocate the same texture ID: deleting a formerly sampled
                // texture during resize could disturb bindings on other units.
                int unpack=GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING);
                if(unpack!=0)GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
                try{allocate(sourceWidth,sourceHeight,sourceFormat);}
                finally{if(unpack!=0)GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,unpack);}
                if(GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT)!=sourceFormat)
                    throw new IllegalStateException("Scene depth copy internal format differs");
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,framebuffer);
                FrameTarget.attach(GL30.GL_DEPTH_STENCIL_ATTACHMENT,0);
                FrameTarget.attach(attachment(sourceFormat),texture);
                GL11.glReadBuffer(GL11.GL_NONE);GL11.glDrawBuffer(GL11.GL_NONE);
                FrameTarget.checkDraw();
                width=sourceWidth;height=sourceHeight;format=sourceFormat;
            }
            // Blits obey scissor; copying the full attachment must not inherit
            // a HUD/weapon scissor rectangle. No viewport/clear state changes.
            if(state.scissor)GL11.glDisable(GL11.GL_SCISSOR_TEST);
            FrameTarget.blit(source,framebuffer,width,height,GL11.GL_DEPTH_BUFFER_BIT);
            return texture;
        }
    }

    static boolean packed(int format){return format==GL30.GL_DEPTH24_STENCIL8||format==GL30.GL_DEPTH32F_STENCIL8;}
    static boolean supported(int format){
        return format==GL11.GL_DEPTH_COMPONENT||format==GL14.GL_DEPTH_COMPONENT16||format==GL14.GL_DEPTH_COMPONENT24
            ||format==GL14.GL_DEPTH_COMPONENT32||format==GL30.GL_DEPTH_COMPONENT32F||packed(format);
    }

    private static final class State implements AutoCloseable {
        final int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        final int bound=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        final boolean scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        @Override public void close(){
            FrameTarget.restore(read,draw);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,bound);
            if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);else GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }

    @Override public void close(){
        RenderSystem.assertOnRenderThreadOrInit();
        owned.close();
        texture=framebuffer=width=height=format=0;
    }
}
