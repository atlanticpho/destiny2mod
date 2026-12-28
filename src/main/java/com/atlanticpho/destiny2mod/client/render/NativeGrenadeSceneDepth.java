package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;

/** Supplies native fades/collisions with a scene snapshot, never the attached depth texture. */
final class NativeGrenadeSceneDepth {
    private static int texture,width,height,format;
    private static boolean available;
    private static final Matrix4f inverseProjection=new Matrix4f();
    private NativeGrenadeSceneDepth() {}

    // The owning renderer saves texture/sampler units 0..3 before capture and all draws.
    static void capture() {
        available=false;
        var target=Minecraft.getInstance().getMainRenderTarget();
        int source=target.getDepthTextureId();
        if(source<=0 || target.width<=0 || target.height<=0)return;
        GL13.glActiveTexture(GL13.GL_TEXTURE3);GL11.glBindTexture(GL11.GL_TEXTURE_2D,source);
        int sourceFormat=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT);
        if(sourceFormat!=GL14.GL_DEPTH_COMPONENT16 && sourceFormat!=GL14.GL_DEPTH_COMPONENT24
            && sourceFormat!=GL14.GL_DEPTH_COMPONENT32 && sourceFormat!=GL30.GL_DEPTH_COMPONENT32F)return;
        if(texture==0 || width!=target.width || height!=target.height || format!=sourceFormat) {
            release();width=target.width;height=target.height;format=sourceFormat;
            texture=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
            int unpack=GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING);
            try {
                GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,0);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,format,width,height,0,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,0L);
            } finally {GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER,unpack);}
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL12.GL_TEXTURE_MAX_LEVEL,0);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL14.GL_TEXTURE_COMPARE_MODE,GL11.GL_NONE);
        }
        // Identical formats and dimensions avoid depth blit conversion and framebuffer feedback.
        GL43.glCopyImageSubData(source,GL11.GL_TEXTURE_2D,0,0,0,0,texture,GL11.GL_TEXTURE_2D,0,0,0,0,width,height,1);
        inverseProjection.set(RenderSystem.getProjectionMatrix()).invert();available=true;
    }

    static void bind(int program) {
        GL20.glUniform1i(GL20.glGetUniformLocation(program,"HostUseSceneDepth"),available?1:0);
        GL20.glUniform4f(GL20.glGetUniformLocation(program,"ps_cb2"),available?0:1e-6f,available?1:0,0,0);
        float[] view=new float[52];view[48]=width;view[49]=height;
        view[50]=width>0?1f/width:0;view[51]=height>0?1f/height:0;
        GL20.glUniform4fv(GL20.glGetUniformLocation(program,"ps_cb12"),view);
        if(!available)return;
        GL13.glActiveTexture(GL13.GL_TEXTURE3);GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);GL33.glBindSampler(3,0);
        GL20.glUniform1i(GL20.glGetUniformLocation(program,"HostSceneDepth"),3);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(program,"HostInverseProjection"),false,inverseProjection.get(new float[16]));
    }

    static void bindCollision(int program,Matrix4f clip,float[] cb,float[] view,float[] camera) {
        GL20.glUniform1i(GL20.glGetUniformLocation(program,"HostUseSceneCollision"),available?1:0);
        if(!available)return; // Retain the explicit empty-scene inputs supplied by the caller.
        // Native compute projects local positions to top-left pixels using CB12.xy/w.
        clip.get(view);view[28]=camera[28];view[29]=camera[29];view[30]=camera[30];
        view[48]=width;view[49]=height;view[50]=1f/width;view[51]=1f/height;
        cb[0]=1e-6f;cb[1]=1;
        GL13.glActiveTexture(GL13.GL_TEXTURE3);GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);GL33.glBindSampler(3,0);
        GL20.glUniform1i(GL20.glGetUniformLocation(program,"HostSceneDepth"),3);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(program,"HostInverseProjection"),false,inverseProjection.get(new float[16]));
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(program,"HostInverseClip"),false,new Matrix4f(clip).invert().get(new float[16]));
    }

    static void release(){if(texture!=0)GL11.glDeleteTextures(texture);texture=width=height=format=0;available=false;}
}
