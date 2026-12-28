package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;

/** Original work[58] arc sheet. Visually a shell candidate, not the center lightning layer. */
final class NativeGrenadeCore {
    // Diagnostic inputs, not decoded native emitter timing or random initialization.
    private static final double HOST_LIFETIME=1.0;
    private static int curves,graphics,attributes;
    private static final String[] SAMPLERS={"t0","t1","t2"};
    private static final NativeDdsTexture[] textures=new NativeDdsTexture[3];
    private NativeGrenadeCore() {}

    static void load() throws IOException {
        curves=NativeGrenadeExplosionPreview.program("core/curves.comp");
        graphics=NativeGrenadeExplosionPreview.program("core/vertex.vert","core/pixel.frag");
        String[] names={"80c709f4","80c709ea","80c23fcf"};int[] formats={80,83,29};
        for(int i=0;i<3;i++){
            textures[i]=new NativeDdsTexture(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_vfx/core/"+names[i]+".dds"),formats[i]);
            textures[i].load(Minecraft.getInstance().getResourceManager());
        }
    }

    static void draw(Vec3 delta,double age,RenderLevelStageEvent event) {
        if(graphics==0 || age<0 || age>=HOST_LIFETIME || delta.lengthSqr()<1e-8)return;
        if(attributes==0){attributes=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,attributes);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,160,GL15.GL_DYNAMIC_DRAW);}
        GL20.glUseProgram(curves);
        GL20.glUniform1f(GL20.glGetUniformLocation(curves,"NormalizedAge"),(float)(age/HOST_LIFETIME));
        GL20.glUniform3f(GL20.glGetUniformLocation(curves,"HostRandom"),.5f,.15f,.5f);
        GL20.glUniform3f(GL20.glGetUniformLocation(curves,"HostAxis"),0,1,0);
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,1,attributes);
        GL43.glDispatchCompute(1,1,1);GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
        GL20.glUseProgram(graphics);
        float[] vs=new float[114*4];vs[0]=vs[103*4]=vs[113*4]=1;vs[105*4]=90;
        uniform("vs_cb0",vs);uniform("vs_cb11",identity(new float[16]));
        float[] view=identity(new float[32]);view[28]=(float)-delta.x;view[29]=(float)-delta.y;view[30]=(float)-delta.z;
        uniform("vs_cb12",view);
        float[] ps=new float[78*4];ps[77*4]=ps[77*4+1]=1;
        uniform("ps_cb0",ps);uniform("ps_cb2",new float[]{1e-6f,0,0,0});
        uniform("ps_cb12",new float[52]);uniform("ps_cb13",new float[]{1,1,1,1,1,1,1,1});
        NativeGrenadeSceneDepth.bind(graphics);
        var target=Minecraft.getInstance().getMainRenderTarget();
        GL20.glUniform2f(GL20.glGetUniformLocation(graphics,"HostViewport"),target.width,target.height);
        Matrix4f clip=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix())
            .mul(event.getPoseStack().last().pose()).translate((float)delta.x,(float)delta.y,(float)delta.z);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(graphics,"HostClip"),false,clip.get(new float[16]));
        for(int i=0;i<3;i++){
            GL13.glActiveTexture(GL13.GL_TEXTURE0+i);GL11.glBindTexture(GL11.GL_TEXTURE_2D,textures[i].getId());GL33.glBindSampler(i,0);
            GL20.glUniform1i(GL20.glGetUniformLocation(graphics,SAMPLERS[i]),i);
        }
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,attributes);
        GL31.glDrawArraysInstanced(GL11.GL_TRIANGLE_STRIP,0,4,1);
    }

    private static void uniform(String name,float[] data){GL20.glUniform4fv(GL20.glGetUniformLocation(graphics,name),data);}
    private static float[] identity(float[] values){for(int i=0;i<4;i++)values[i*4+i]=1;return values;}
    static void release(){
        if(curves!=0)GL20.glDeleteProgram(curves);if(graphics!=0)GL20.glDeleteProgram(graphics);
        if(attributes!=0)GL15.glDeleteBuffers(attributes);
        for(int i=0;i<3;i++){if(textures[i]!=null)textures[i].releaseId();textures[i]=null;}
        curves=graphics=attributes=0;
    }
}
