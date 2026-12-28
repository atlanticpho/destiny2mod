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

/** Work[63] single-depth diagnostic. Original MRT shader and known curves are retained. */
final class NativeGrenadeSmoke {
    private static final double HOST_LIFETIME=1;
    private static int curves,graphics,attributes;
    private static NativeDdsTexture cloud,mask;
    private NativeGrenadeSmoke() {}

    static void load() throws IOException {
        curves=NativeGrenadeExplosionPreview.program("smoke/curves.comp");
        graphics=NativeGrenadeExplosionPreview.program("smoke/vertex.vert","smoke/pixel.frag");
        cloud=new NativeDdsTexture(resource("80c70b9c.dds"),72);
        mask=new NativeDdsTexture(resource("80c70b9a.dds"),80);
        var manager=Minecraft.getInstance().getResourceManager();cloud.load(manager);mask.load(manager);
    }
    private static ResourceLocation resource(String file){return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_vfx/smoke/"+file);}

    static void draw(Vec3 delta,double age,RenderLevelStageEvent event) {
        if(graphics==0 || age<0 || age>=HOST_LIFETIME || delta.lengthSqr()<1e-8)return;
        if(attributes==0){attributes=GL15.glGenBuffers();GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,attributes);GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER,9*16,GL15.GL_DYNAMIC_DRAW);}
        GL20.glUseProgram(curves);
        GL20.glUniform1f(GL20.glGetUniformLocation(curves,"NormalizedAge"),(float)(age/HOST_LIFETIME));
        GL20.glUniform1f(GL20.glGetUniformLocation(curves,"HostEmitterPhase"),(float)(age/HOST_LIFETIME));
        GL20.glUniform4f(GL20.glGetUniformLocation(curves,"HostRandom"),.5f,.5f,.5f,.5f);
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,1,attributes);
        GL43.glDispatchCompute(1,1,1);GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
        GL20.glUseProgram(graphics);
        float[] vs=new float[102*4];vs[0]=vs[81*4]=1;vs[101*4]=.3f;
        uniform("vs_cb0",vs);uniform("vs_cb11",identity(new float[16]));
        float[] view=identity(new float[32]);
        Vector3f right=new Vector3f(1,0,0).rotate(event.getCamera().rotation());
        Vector3f up=new Vector3f(0,1,0).rotate(event.getCamera().rotation());
        view[16]=right.x;view[17]=right.y;view[18]=right.z;view[20]=up.x;view[21]=up.y;view[22]=up.z;
        view[28]=(float)-delta.x;view[29]=(float)-delta.y;view[30]=(float)-delta.z;uniform("vs_cb12",view);
        float[] ps=new float[81*4];ps[76*4]=ps[76*4+1]=ps[77*4]=.5f;ps[77*4+1]=.25f;ps[80*4]=3;
        uniform("ps_cb0",ps);float[] depth=new float[24];depth[20]=1;uniform("ps_cb2",depth);
        uniform("ps_cb8",new float[20]);uniform("ps_cb13",new float[]{1,1,1,1,1,1,1,1});
        GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"HostUseMaterialBuffer"),1);
        GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"HostUseSingleDepth"),1);
        // Both native scene depths receive the same Minecraft surface; target 0 is used.
        // This is the opt-in host additive path, not a reconstruction of the D2 compositor.
        NativeGrenadeSceneDepth.bind(graphics);
        var target=Minecraft.getInstance().getMainRenderTarget();
        GL20.glUniform2f(GL20.glGetUniformLocation(graphics,"HostViewport"),target.width,target.height);
        Matrix4f clip=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix())
            .mul(event.getPoseStack().last().pose()).translate((float)delta.x,(float)delta.y,(float)delta.z);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(graphics,"HostClip"),false,clip.get(new float[16]));
        GL13.glActiveTexture(GL13.GL_TEXTURE0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,cloud.getId());GL33.glBindSampler(0,0);
        GL13.glActiveTexture(GL13.GL_TEXTURE1);GL11.glBindTexture(GL11.GL_TEXTURE_2D,mask.getId());GL33.glBindSampler(1,0);
        GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"t0"),0);GL20.glUniform1i(GL20.glGetUniformLocation(graphics,"t1"),1);
        GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,0,attributes);
        GL31.glDrawArraysInstanced(GL11.GL_TRIANGLE_STRIP,0,4,1);
    }
    private static void uniform(String name,float[] value){GL20.glUniform4fv(GL20.glGetUniformLocation(graphics,name),value);}
    private static float[] identity(float[] values){for(int i=0;i<4;i++)values[i*4+i]=1;return values;}
    static void release(){
        if(curves!=0)GL20.glDeleteProgram(curves);if(graphics!=0)GL20.glDeleteProgram(graphics);
        if(attributes!=0)GL15.glDeleteBuffers(attributes);if(cloud!=null)cloud.releaseId();if(mask!=null)mask.releaseId();
        curves=graphics=attributes=0;cloud=mask=null;
    }
}
