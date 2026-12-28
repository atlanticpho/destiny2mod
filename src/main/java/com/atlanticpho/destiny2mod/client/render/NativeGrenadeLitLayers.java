package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.*;

/** Original work[57]/[60] shaders with explicit full-resolution Minecraft scene inputs. */
final class NativeGrenadeLitLayers {
    private static final Layer FLASH=new Layer("lit_core",4,78,new String[]{"80c23fd9"},new int[]{72});
    private static final Layer CLOUD=new Layer("volume_core",12,94,new String[]{"80c70ba6","80c7093b","80c709ea"},new int[]{72,80,83});
    private static int zero,ambient,atmosphere,volume;
    private NativeGrenadeLitLayers(){}
    static void load()throws IOException {
        FLASH.load();CLOUD.load();
        int binding=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),binding3=GL11.glGetInteger(GL12.GL_TEXTURE_BINDING_3D);
        try(var ignored=UploadState.packed3D()) {
            // These are scene input surfaces, not replacement effect artwork.
            zero=surface(GL11.GL_TEXTURE_2D,new float[4]);
            ambient=surface(GL11.GL_TEXTURE_2D,new float[]{0,0,0,1});
            atmosphere=surface(GL11.GL_TEXTURE_2D,new float[]{0,0,0,1});
            volume=surface(GL12.GL_TEXTURE_3D,new float[4]);
        } finally {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,binding);GL11.glBindTexture(GL12.GL_TEXTURE_3D,binding3);
        }
    }
    private static int surface(int target,float[] value) {
        int id=GL11.glGenTextures();GL11.glBindTexture(target,id);
        if(target==GL12.GL_TEXTURE_3D)GL12.glTexImage3D(target,0,GL30.GL_RGBA32F,1,1,1,0,GL11.GL_RGBA,GL11.GL_FLOAT,value);
        else GL11.glTexImage2D(target,0,GL30.GL_RGBA32F,1,1,0,GL11.GL_RGBA,GL11.GL_FLOAT,value);
        GL11.glTexParameteri(target,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
        GL11.glTexParameteri(target,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
        GL11.glTexParameteri(target,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);GL11.glTexParameteri(target,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
        if(target==GL12.GL_TEXTURE_3D)GL11.glTexParameteri(target,GL12.GL_TEXTURE_WRAP_R,GL12.GL_CLAMP_TO_EDGE);
        return id;
    }
    static void draw(Vec3 origin,Vec3 delta,double age,RenderLevelStageEvent event) {
        // Timing is still the explicit preview clock; source emitter scheduling is separate.
        if(age<0||age>=1)return;
        var level=Minecraft.getInstance().level;var pos=BlockPos.containing(origin);
        int light=Math.max(level.getBrightness(LightLayer.BLOCK,pos),level.getBrightness(LightLayer.SKY,pos)-level.getSkyDarken());
        float brightness=LightTexture.getBrightness(level.dimensionType(),Math.clamp(light,0,15));
        // Original blend table entry 8 is premultiplied alpha. Selecting it for this
        // full-resolution reduction is a host choice, not a recovered D2 pass order.
        GL14.glBlendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ZERO,GL11.GL_ONE);
        try {CLOUD.draw(delta,(float)age,brightness,event);FLASH.draw(delta,(float)age,brightness,event);}
        finally {GL14.glBlendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE,GL11.GL_ZERO,GL11.GL_ONE);}
    }
    private static final class Layer {
        final String folder;final int stride,vsCount;final String[] tags;final int[] formats;
        int curves,graphics,buffer;NativeDdsTexture[] textures;
        Layer(String folder,int stride,int vsCount,String[] tags,int[] formats){this.folder=folder;this.stride=stride;this.vsCount=vsCount;this.tags=tags;this.formats=formats;}
        void load()throws IOException {
            curves=NativeGrenadeExplosionPreview.program(folder+"/curves.comp");
            graphics=NativeGrenadeExplosionPreview.program(folder+"/vertex.vert",folder+"/pixel.frag");textures=new NativeDdsTexture[tags.length];
            for(int i=0;i<tags.length;i++) {
                textures[i]=new NativeDdsTexture(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_vfx/"+folder+"/"+tags[i]+".dds"),formats[i]);
                textures[i].load(Minecraft.getInstance().getResourceManager());
            }
        }
        void draw(Vec3 delta,float phase,float brightness,RenderLevelStageEvent event) {
            boolean cloud=stride==12;
            if(buffer==0){buffer=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,buffer);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,stride*16,GL15.GL_DYNAMIC_DRAW);}
            GL20.glUseProgram(curves);GL20.glUniform1f(GL20.glGetUniformLocation(curves,"NormalizedAge"),phase);
            if(cloud){GL20.glUniform4f(GL20.glGetUniformLocation(curves,"HostRandom"),.5f,.5f,.5f,.5f);GL20.glUniform1f(GL20.glGetUniformLocation(curves,"HostEmitterRandom"),.5f);}
            else GL20.glUniform1f(GL20.glGetUniformLocation(curves,"HostRandom"),.5f);
            GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,1,buffer);GL43.glDispatchCompute(1,1,1);GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
            GL20.glUseProgram(graphics);
            float[] vs=new float[vsCount*4];vs[(cloud?4:0)*4]=vs[(vsCount-1)*4]=1;uniform("vs_cb0",vs);uniform("vs_cb11",identity(new float[16]));
            float[] view=identity(new float[32]);Vector3f right=new Vector3f(1,0,0).rotate(event.getCamera().rotation()),up=new Vector3f(0,1,0).rotate(event.getCamera().rotation()),forward=new Vector3f(0,0,1).rotate(event.getCamera().rotation());
            view[16]=right.x;view[17]=right.y;view[18]=right.z;view[20]=up.x;view[21]=up.y;view[22]=up.z;
            view[24]=forward.x;view[25]=forward.y;view[26]=forward.z;view[28]=(float)-delta.x;view[29]=(float)-delta.y;view[30]=(float)-delta.z;uniform("vs_cb12",view);
            if(cloud){float[] ps=new float[122*4];ps[0]=1;ps[4*4+2]=1;ps[76*4]=ps[76*4+1]=ps[77*4]=.5f;ps[77*4+1]=.25f;ps[80*4]=3;ps[118*4]=1;uniform("ps_cb0",ps);}
            float[] depth=new float[24];depth[20]=1;uniform("ps_cb2",depth);
            float[] lighting=new float[32];lighting[28]=lighting[29]=lighting[30]=brightness;uniform("ps_cb8",lighting);
            uniform("ps_cb13",new float[]{1,1,1,1,1,1,1,1});
            GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"HostUseSingleDepth"),1);NativeGrenadeSceneDepth.bind(graphics);
            var target=Minecraft.getInstance().getMainRenderTarget();GL20.glUniform2f(GL20.glGetUniformLocation(graphics,"HostViewport"),target.width,target.height);
            Matrix4f clip=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).mul(event.getPoseStack().last().pose()).translate((float)delta.x,(float)delta.y,(float)delta.z);
            GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(graphics,"HostClip"),false,clip.get(new float[16]));
            for(int i=0;i<textures.length;i++)bind(i,i,textures[i].getId(),GL11.GL_TEXTURE_2D);
            bind(4,11,zero,GL11.GL_TEXTURE_2D);for(int i=12;i<=15;i++)bind(i-7,i,i==15?zero:ambient,GL11.GL_TEXTURE_2D);
            bind(9,16,atmosphere,GL11.GL_TEXTURE_2D);bind(10,17,volume,GL12.GL_TEXTURE_3D);
            GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"t10"),3);
            GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,buffer);GL31.glDrawArraysInstanced(GL11.GL_TRIANGLE_STRIP,0,4,1);
        }
        void bind(int unit,int slot,int texture,int target){GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);GL11.glBindTexture(target,texture);GL33.glBindSampler(unit,0);GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"t"+slot),unit);}
        void uniform(String name,float[] value){GL20.glUniform4fv(GL20.glGetUniformLocation(graphics,name),value);}
        void release(){if(curves!=0)GL20.glDeleteProgram(curves);if(graphics!=0)GL20.glDeleteProgram(graphics);if(buffer!=0)GL15.glDeleteBuffers(buffer);if(textures!=null)for(var texture:textures)if(texture!=null)texture.releaseId();curves=graphics=buffer=0;textures=null;}
    }
    private static float[] identity(float[] a){for(int i=0;i<4;i++)a[i*4+i]=1;return a;}
    static void release(){FLASH.release();CLOUD.release();for(int texture:new int[]{zero,ambient,atmosphere,volume})if(texture!=0)GL11.glDeleteTextures(texture);zero=ambient=atmosphere=volume=0;}
}
