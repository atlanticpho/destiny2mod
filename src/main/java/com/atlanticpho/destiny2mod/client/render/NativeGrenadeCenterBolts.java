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

/** Separate original lightning atlas layer: 80F2F014/work[2], not work[58]'s arc sheet. */
final class NativeGrenadeCenterBolts {
    // Bounded diagnostic emitter. Source duration is 0.4 s; source emitter shape/count are unresolved.
    private static final int COUNT=160;
    private static int curves,graphics,births,attributes,lutSampler;
    private static long renderedFrames;
    private static final String[] SAMPLERS={"t0","t1","t2","t3"};
    private static final NativeDdsTexture[] textures=new NativeDdsTexture[4];
    private NativeGrenadeCenterBolts() {}

    static void load() throws IOException {
        curves=NativeGrenadeExplosionPreview.program("center_bolts/curves.comp");
        graphics=NativeGrenadeExplosionPreview.program("center_bolts/vertex.vert","center_bolts/pixel.frag");
        String[] names={"80c70b91","80c23fc1","80c23c13","80c70ba6"};int[] formats={72,29,72,72};
        for(int i=0;i<4;i++) {
            textures[i]=new NativeDdsTexture(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_vfx/center_bolts/"+names[i]+".dds"),formats[i]);
            textures[i].load(Minecraft.getInstance().getResourceManager());
        }
        lutSampler=GL33.glGenSamplers();
        GL33.glSamplerParameteri(lutSampler,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
        GL33.glSamplerParameteri(lutSampler,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
        GL33.glSamplerParameteri(lutSampler,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
        GL33.glSamplerParameteri(lutSampler,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
    }

    static void draw(Vec3 delta,double age,int seed,RenderLevelStageEvent event) {
        if(graphics==0 || age<0 || age>=.5 || delta.lengthSqr()<1e-8)return;
        if(births==0) {
            float[] inputs=new float[COUNT*4];
            for(int i=0;i<COUNT;i++) {
                double angle=i*2.399963229728653,z=((i*37)%101)/50.0-1,r=Math.sqrt(Math.max(0,1-z*z));
                inputs[i*4]=(float)(r*Math.cos(angle));inputs[i*4+1]=(float)(r*Math.sin(angle));inputs[i*4+2]=(float)z;
                inputs[i*4+3]=(i/8)*.02f;
            }
            births=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,births);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,inputs,GL15.GL_STATIC_DRAW);
            attributes=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,attributes);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,COUNT*9L*16,GL15.GL_DYNAMIC_DRAW);
        }
        GL20.glUseProgram(curves);GL20.glUniform1f(GL20.glGetUniformLocation(curves,"Elapsed"),(float)age);
        GL30.glUniform1ui(GL20.glGetUniformLocation(curves,"Seed"),seed);
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,births);GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,1,attributes);
        GL43.glDispatchCompute(COUNT,1,1);GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
        GL20.glUseProgram(graphics);
        float[] vs=new float[97*4];vs[0]=vs[96*4]=1;
        uniform("vs_cb0",vs);uniform("vs_cb11",identity(new float[16]));
        float[] view=identity(new float[32]);view[28]=(float)-delta.x;view[29]=(float)-delta.y;view[30]=(float)-delta.z;
        uniform("vs_cb12",view);
        // Original material constants select one of four native lightning atlas variants.
        float[] ps=new float[82*4];ps[77*4]=ps[78*4]=1;ps[77*4+1]=ps[78*4+1]=.25f;ps[81*4]=4;
        uniform("ps_cb0",ps);uniform("ps_cb8",new float[20]);uniform("ps_cb13",new float[]{1,1,1,1,1,1,1,1});
        Matrix4f clip=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix())
            .mul(event.getPoseStack().last().pose()).translate((float)delta.x,(float)delta.y,(float)delta.z);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(graphics,"HostClip"),false,clip.get(new float[16]));
        for(int i=0;i<4;i++) {
            GL13.glActiveTexture(GL13.GL_TEXTURE0+i);GL11.glBindTexture(GL11.GL_TEXTURE_2D,textures[i].getId());
            GL33.glBindSampler(i,i==1?lutSampler:0);GL20.glUniform1i(GL20.glGetUniformLocation(graphics,SAMPLERS[i]),i);
        }
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,attributes);
        GL31.glDrawArraysInstanced(GL11.GL_TRIANGLE_STRIP,0,4,COUNT);renderedFrames++;
        // Subsequent native layers use their own sampler-1 binding.
        GL33.glBindSampler(1,0);
    }

    private static void uniform(String name,float[] data){GL20.glUniform4fv(GL20.glGetUniformLocation(graphics,name),data);}
    private static float[] identity(float[] data){for(int i=0;i<4;i++)data[i*4+i]=1;return data;}
    static void release() {
        if(curves!=0)GL20.glDeleteProgram(curves);if(graphics!=0)GL20.glDeleteProgram(graphics);
        if(births!=0)GL15.glDeleteBuffers(births);if(attributes!=0)GL15.glDeleteBuffers(attributes);
        if(lutSampler!=0)GL33.glDeleteSamplers(lutSampler);
        for(int i=0;i<4;i++){if(textures[i]!=null)textures[i].releaseId();textures[i]=null;}
        curves=graphics=births=attributes=lutSampler=0;renderedFrames=0;
    }
}
