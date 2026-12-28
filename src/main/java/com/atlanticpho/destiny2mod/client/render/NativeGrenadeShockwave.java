package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.*;

/** Native work[59] graphics plus extracted curves; emitter externs are explicit test inputs. */
final class NativeGrenadeShockwave {
    // Candidate initialization constant, not yet a verified native lifetime binding.
    private static final double HOST_LIFETIME=.215;
    private static int curves,graphics,attributes;
    private static NativeDdsTexture mask,noise;
    private NativeGrenadeShockwave() {}

    static void load() throws IOException {
        curves=NativeGrenadeExplosionPreview.program("shockwave/curves.comp");
        graphics=NativeGrenadeExplosionPreview.program("shockwave/vertex.vert","shockwave/pixel.frag");
        mask=new NativeDdsTexture(resource("80c704c6.dds"),80);
        noise=new NativeDdsTexture(resource("80c709ea.dds"),83);
        var manager=Minecraft.getInstance().getResourceManager();mask.load(manager);noise.load(manager);
        // Allocate on first draw inside the owning renderer's GL state scope.
    }
    private static ResourceLocation resource(String file){return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_vfx/shockwave/"+file);}

    static void draw(Vec3 delta,double age,RenderLevelStageEvent event) {
        if(graphics==0 || age<0 || age>=HOST_LIFETIME || delta.lengthSqr()<1e-8)return;
        if(attributes==0){attributes=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,attributes);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,64,GL15.GL_DYNAMIC_DRAW);}
        GL20.glUseProgram(curves);
        GL20.glUniform1f(GL20.glGetUniformLocation(curves,"NormalizedAge"),(float)(age/HOST_LIFETIME));
        GL20.glUniform1f(GL20.glGetUniformLocation(curves,"ExternalRadius"),0);
        GL20.glUniform1f(GL20.glGetUniformLocation(curves,"ExternalScale"),0);
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,1,attributes);
        GL43.glDispatchCompute(1,1,1);GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
        GL20.glUseProgram(graphics);
        float[] vs=new float[77*4];vs[2*4+2]=1;vs[76*4]=1;
        uniform("vs_cb0",vs);uniform("vs_cb11",identity(new float[16]));
        float[] view=identity(new float[8*4]);
        // Supply Minecraft's camera basis to the original camera-facing billboard program.
        Vector3f right=new Vector3f(1,0,0).rotate(event.getCamera().rotation());
        Vector3f up=new Vector3f(0,1,0).rotate(event.getCamera().rotation());
        view[16]=right.x;view[17]=right.y;view[18]=right.z;
        view[20]=up.x;view[21]=up.y;view[22]=up.z;
        view[28]=(float)-delta.x;view[29]=(float)-delta.y;view[30]=(float)-delta.z;
        uniform("vs_cb12",view);
        // Retain the original pixel program. Unknown UV animation is held at the source base scale.
        uniform("ps_cb0",new float[]{1.5f,1.5f,0,0});
        uniform("ps_cb2",new float[]{1e-6f,0,0,0});uniform("ps_cb8",new float[20]);
        uniform("ps_cb12",new float[52]);uniform("ps_cb13",new float[]{1,1,1,1,1,1,1,1});
        NativeGrenadeSceneDepth.bind(graphics);
        var target=Minecraft.getInstance().getMainRenderTarget();
        GL20.glUniform2f(GL20.glGetUniformLocation(graphics,"HostViewport"),target.width,target.height);
        Matrix4f clip=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix())
            .mul(event.getPoseStack().last().pose()).translate((float)delta.x,(float)delta.y,(float)delta.z);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(graphics,"HostClip"),false,clip.get(new float[16]));
        GL13.glActiveTexture(GL13.GL_TEXTURE0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,mask.getId());GL33.glBindSampler(0,0);
        GL13.glActiveTexture(GL13.GL_TEXTURE1);GL11.glBindTexture(GL11.GL_TEXTURE_2D,noise.getId());GL33.glBindSampler(1,0);
        GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"t0"),0);GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"t1"),1);
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,attributes);
        GL31.glDrawArraysInstanced(GL11.GL_TRIANGLE_STRIP,0,4,1);
    }
    private static void uniform(String name,float[] data){GL20.glUniform4fv(GL20.glGetUniformLocation(graphics,name),data);}
    private static float[] identity(float[] values){for(int i=0;i<4;i++)values[i*4+i]=1;return values;}
    static void release(){
        if(curves!=0)GL20.glDeleteProgram(curves);if(graphics!=0)GL20.glDeleteProgram(graphics);
        if(attributes!=0)GL15.glDeleteBuffers(attributes);if(mask!=null)mask.releaseId();if(noise!=null)noise.releaseId();
        curves=graphics=attributes=0;mask=noise=null;
    }
}
