package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.*;

/** Minecraft POSITION_TEX passes only. Raw gl_VertexID programs keep their own VAO. */
final class PostProcess {
    private PostProcess(){}

    static void quad(ShaderInstance shader){
        fullscreen(shader,VertexFormat.Mode.QUADS);
    }

    static void fullscreen(ShaderInstance shader,VertexFormat.Mode mode){
        RenderSystem.setShader(()->shader);
        var v=Tesselator.getInstance().begin(mode,DefaultVertexFormat.POSITION_TEX);
        v.addVertex(-1,-1,0).setUv(0,0);
        v.addVertex(1,-1,0).setUv(1,0);
        v.addVertex(1,1,0).setUv(1,1);
        if(mode==VertexFormat.Mode.TRIANGLES){
            v.addVertex(-1,-1,0).setUv(0,0);
            v.addVertex(1,1,0).setUv(1,1);
        }
        v.addVertex(-1,1,0).setUv(0,1);
        BufferUploader.drawWithShader(v.buildOrThrow());
    }

    static void scissor(ProjectileHdrRegion.Rect region){
        RenderSystem.enableScissor(region.left(),region.bottom(),region.right()-region.left(),region.top()-region.bottom());
    }
    static void clear(TextureTarget target,ProjectileHdrRegion.Rect region){
        target.bindWrite(true);scissor(region);RenderSystem.clearColor(0,0,0,0);
        // COLOR only, even in the copied-depth fallback. The source depth must
        // neither be cleared nor receive depth/stencil writes.
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT,Minecraft.ON_OSX);
    }

    static final class State implements AutoCloseable {
        private final ShaderInstance previousShader=RenderSystem.getShader();
        private final boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),
            blend=GL11.glIsEnabled(GL11.GL_BLEND),write=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK),
            scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST),stencil=GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
        private final int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),
            srcA=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstA=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA),
            depthFunc=GL11.glGetInteger(GL11.GL_DEPTH_FUNC),eq=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB),
            eqA=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        private final int[] textures=new int[12];
        private final int[] scissorBox=new int[4],viewport=new int[4];
        State(){
            for(int i=0;i<textures.length;i++)textures[i]=RenderSystem.getShaderTexture(i);

            GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX,scissorBox);
            GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        }
        @Override public void close(){
            RenderSystem.depthMask(write);RenderSystem.depthFunc(depthFunc);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            if(stencil)GL11.glEnable(GL11.GL_STENCIL_TEST);else GL11.glDisable(GL11.GL_STENCIL_TEST);
            GL20.glBlendEquationSeparate(eq,eqA);RenderSystem.blendFuncSeparate(src,dst,srcA,dstA);
            for(int i=0;i<textures.length;i++)RenderSystem.setShaderTexture(i,textures[i]);
            RenderSystem.setShader(()->previousShader);
            RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            if(scissor)RenderSystem.enableScissor(scissorBox[0],scissorBox[1],scissorBox[2],scissorBox[3]);else RenderSystem.disableScissor();
        }
    }

    /** RGBA16F with two half-sized passes. Scratch contents belong to this chain. */
    static final class Bloom implements AutoCloseable {
        private final FrameTarget color=target(),horizontal=target(),vertical=target();
        private boolean sourceStencil;
        private int validatedDepth=-1;

        private static FrameTarget target(){return new FrameTarget(GL30.GL_RGBA16F,GL11.GL_LINEAR);}

        boolean matches(RenderTarget main){
            var hdr=color.current();
            return hdr!=null && hdr.width==main.width && hdr.height==main.height
                && sourceStencil==main.isStencilEnabled();
        }

        void resize(RenderTarget main,boolean ownDepth){
            close();
            sourceStencil=main.isStencilEnabled();
            int w=main.width,h=main.height;
            int hw=Math.max(1,w/2),hh=Math.max(1,h/2);
            try{
                var hdr=color.get(w,h,ownDepth,sourceStencil);
                var a=horizontal.get(hw,hh,false,false);
                var b=vertical.get(hw,hh,false,false);
                // Scissored passes must start with zero even outside the first footprint.
                if(!ownDepth){
                    hdr.clear(Minecraft.ON_OSX);
                    a.clear(Minecraft.ON_OSX);
                    b.clear(Minecraft.ON_OSX);
                }
            }catch(RuntimeException|Error failure){
                close();
                throw failure;
            }
        }

        TextureTarget hdr(){return color.current();}
        TextureTarget first(){return horizontal.current();}
        TextureTarget second(){return vertical.current();}

        /** Read-only depth test. A borrowed texture is never cleared or owned. */
        boolean bindReadOnlyDepth(RenderTarget main){
            var hdr=hdr();
            if(!hdr.useDepth){
                hdr.bindWrite(false);
                int texture=main.getDepthTextureId();
                if(texture>0){
                    FrameTarget.attach(GL30.GL_DEPTH_ATTACHMENT,texture);
                    if(texture==validatedDepth || GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER)==GL30.GL_FRAMEBUFFER_COMPLETE){
                        validatedDepth=texture;
                        return true;
                    }
                    FrameTarget.attach(GL30.GL_DEPTH_ATTACHMENT,0);
                }
                // Preserve copied depth on incompatible targets until the next resize.
                hdr=color.get(main.width,main.height,true,sourceStencil);
                RenderSystem.disableScissor();
                hdr.clear(Minecraft.ON_OSX);
            }
            hdr.copyDepthFrom(main);
            return false;
        }

        void detachDepth(){
            hdr().bindWrite(false);
            FrameTarget.attach(GL30.GL_DEPTH_ATTACHMENT,0);
        }

        void blur(ShaderInstance shader,ProjectileHdrRegion.Rect bounds){
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            blurPass(shader,hdr(),first(),bounds,1f/hdr().width,0f,1f);
            blurPass(shader,first(),second(),bounds,0f,1f/first().height,0f);
        }

        private static void blurPass(ShaderInstance shader,TextureTarget source,TextureTarget destination,
                                     ProjectileHdrRegion.Rect bounds,float dx,float dy,float extract){
            destination.bindWrite(true);
            if(bounds!=null)scissor(bounds);else RenderSystem.disableScissor();
            RenderSystem.setShaderTexture(0,source.getColorTextureId());
            shader.getUniform("Direction").set(dx,dy);
            shader.getUniform("Extract").set(extract);
            quad(shader);
        }

        @Override public void close(){
            color.close();
            horizontal.close();
            vertical.close();
            validatedDepth=-1;
        }
    }
}
