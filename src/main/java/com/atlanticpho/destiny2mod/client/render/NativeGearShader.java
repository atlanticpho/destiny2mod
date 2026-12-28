package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.lwjgl.opengl.*;

/** The source dye needs sixteen samplers; Mojang's texture-state cache owns only units 0..11.
 * Keep the normal twelve in ShaderInstance and scope the four extra GL bindings to a draw
 * or an explicitly bounded run of resident draws of the same material. */
public final class NativeGearShader extends ShaderInstance {
    private static final org.joml.Matrix4f DEFAULT_MESH_POSE=new org.joml.Matrix4f();
    private static final org.joml.Matrix3f DEFAULT_MESH_NORMAL=new org.joml.Matrix3f();
    private static final int FIRST_EXTRA=12,EXTRA_COUNT=4;
    private final Object[] extraTextures=new Object[EXTRA_COUNT];
    private final int[] locations=new int[EXTRA_COUNT],previousTextures=new int[EXTRA_COUNT],previousSamplers=new int[EXTRA_COUNT],resolvedTextures=new int[EXTRA_COUNT];
    private final boolean[] captured=new boolean[EXTRA_COUNT];
    private final boolean samplerObjects;
    // A generation identifies the caller's group even across an aborted draw.
    private long nextGroup,residentGroup;
    long beginResidentGroup(){
        RenderSystem.assertOnRenderThread();
        if(residentGroup!=0)throw new IllegalStateException("Nested native material group");
        for(boolean owned:captured)if(owned)throw new IllegalStateException("Native material group overlaps a streamed draw");
        if(++nextGroup==0)nextGroup++;
        return residentGroup=nextGroup;
    }
    void endResidentGroup(long group){
        if(residentGroup!=group||group==0)return;
        residentGroup=0;
        restoreExtraBindings();
    }
    private void abortResidentGroup(){residentGroup=0;}
    public NativeGearShader(ResourceProvider resources)throws IOException{
        super(resources,ResourceLocation.withDefaultNamespace("d2_gear_surface"),DefaultVertexFormat.NEW_ENTITY);
        if(GL11.glGetInteger(GL20.GL_MAX_TEXTURE_IMAGE_UNITS)<FIRST_EXTRA+EXTRA_COUNT){super.close();throw new IOException("Native gear requires sixteen fragment texture units");}
        var capabilities=GL.getCapabilities();samplerObjects=capabilities.OpenGL33||capabilities.GL_ARB_sampler_objects;
        for(int i=0;i<EXTRA_COUNT;i++)locations[i]=GL20.glGetUniformLocation(getId(),"Sampler"+(FIRST_EXTRA+i));
    }
    private static int extraIndex(String name){return switch(name){case "Sampler12"->0;case "Sampler13"->1;case "Sampler14"->2;case "Sampler15"->3;default->-1;};}
    @Override public void setSampler(String name,Object texture){
        int i=extraIndex(name);if(i<0){super.setSampler(name,texture);return;}
        extraTextures[i]=texture;markDirty();
    }
    /** Start a complete material configuration. Extra samplers contain borrowed
     * texture IDs, so they must not outlive the material that supplied them.
     * A factory/legacy draw may not call any of these four setters. */
    /** The shader's fsh still consumes posed CPU space, not bone-local space.
     * Every buffered/material draw starts at identity and resident draws restore it. */
    public void residentMeshPose(org.joml.Matrix4f pose,org.joml.Matrix3f normal){
        safeGetUniform("MeshPose").set(pose);safeGetUniform("MeshNormal").set(normal);
    }
    public void resetResidentMeshPose(){
        safeGetUniform("MeshPose").set(DEFAULT_MESH_POSE);
        safeGetUniform("MeshNormal").set(DEFAULT_MESH_NORMAL);
    }
    public void beginMaterial(){
        resetResidentMeshPose();
        java.util.Arrays.fill(extraTextures,null);
        java.util.Arrays.fill(resolvedTextures,0);
        markDirty();
    }
    private static int textureId(Object texture){
        if(texture instanceof Integer id)return id;
        if(texture instanceof AbstractTexture image)return image.getId();
        if(texture instanceof RenderTarget target)return target.getColorTextureId();
        return 0;
    }
    @Override public void apply(){
        RenderSystem.assertOnRenderThread();
        int cachedActive=GlStateManager._getActiveTexture(),active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        try{
            // Resolve before selecting raw units: lazy texture creation may use Mojang's cache.
            for(int i=0;i<EXTRA_COUNT;i++)resolvedTextures[i]=textureId(extraTextures[i]);
            super.apply();
            for(int i=0;i<EXTRA_COUNT;i++)if(locations[i]>=0){
                int unit=FIRST_EXTRA+i;GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);
                if(!captured[i]){
                    previousTextures[i]=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                    if(samplerObjects)previousSamplers[i]=GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING,unit);
                    captured[i]=true;
                }
                if(samplerObjects)GL33.glBindSampler(unit,0);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,Math.max(0,resolvedTextures[i]));GL20.glUniform1i(locations[i],unit);
            }
        }catch(RuntimeException|Error error){abortResidentGroup();restoreExtraBindings();throw error;}
        finally{GlStateManager._activeTexture(cachedActive);GL13.glActiveTexture(active);}
    }
    private void restoreExtraBindings(){
        boolean owned=false;for(boolean value:captured)owned|=value;if(!owned)return;
        int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        try{
            for(int i=0;i<EXTRA_COUNT;i++)if(captured[i]){
                int unit=FIRST_EXTRA+i;GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,previousTextures[i]);
                if(samplerObjects)GL33.glBindSampler(unit,previousSamplers[i]);captured[i]=false;
            }
        }finally{GL13.glActiveTexture(active);}
    }
    @Override public void clear(){
        int cachedActive=GlStateManager._getActiveTexture(),active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        boolean completed=false;
        try{super.clear();completed=true;}finally{
            try{
                if(!completed)abortResidentGroup();
                if(residentGroup==0)restoreExtraBindings();
            }finally{GlStateManager._activeTexture(cachedActive);GL13.glActiveTexture(active);}
        }
    }
    @Override public void close(){abortResidentGroup();try{restoreExtraBindings();}finally{super.close();}}
}
