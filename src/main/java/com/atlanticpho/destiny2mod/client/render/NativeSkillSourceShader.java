package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL41;

/** Uploads original float4 register arrays for the normal shader path or an
 * explicit shared-scene source-program draw. Material ownership, TFX inputs
 * and draw admission belong to the caller; this bridge emits no skill effect. */
public final class NativeSkillSourceShader extends ShaderInstance {
    private record Slot(int location,int rows) {}
    private final Map<String,Slot> slots=new LinkedHashMap<>();
    private final Map<String,float[]> pending=new LinkedHashMap<>();
    private final Map<String,Integer> sourceSamplers=new LinkedHashMap<>();
    private final Map<String,Integer> pendingSamplers=new LinkedHashMap<>();

    NativeSkillSourceShader(ResourceProvider resources,ResourceLocation shader,
            NativeSolarLayerRuntime.Material material,VertexFormat format)throws IOException {
        super(resources,shader,format);
        var registerArrays=material.register_arrays;
        for(var entry:registerArrays.entrySet()) {
            String name=entry.getKey();int rows=entry.getValue();
            slots.put(name,new Slot(GL20.glGetUniformLocation(getId(),name+"[0]"),rows));
        }
        // The raw pass sets the texture unit for every active sampler itself.
        for(var texture:material.textures)
            sourceSamplers.put(texture.uniform,GL20.glGetUniformLocation(getId(),texture.uniform));
        if(material.requires_scene_depth)
            sourceSamplers.put("P_t10_load",GL20.glGetUniformLocation(getId(),"P_t10_load"));
    }

    /** Start one draw with a complete array set. An unresolved provider must
     * reject that draw, rather than retaining a previous actor's registers. */
    public void beginSourceDraw(){
        RenderSystem.assertOnRenderThread();pending.clear();pendingSamplers.clear();markDirty();
    }

    /** The caller publishes this draw's actual source texture, for both the
     * ordinary shader path and the shared source-program submission. */
    public void sourceSampler(String name,int texture){
        RenderSystem.assertOnRenderThread();
        if(!sourceSamplers.containsKey(name)||texture<=0)
            throw new IllegalArgumentException("Source sampler differs: "+name);
        setSampler(name,texture);pendingSamplers.put(name,texture);
    }

    public void registers(String name,float[] values){
        RenderSystem.assertOnRenderThread();var slot=slots.get(name);
        if(slot==null||values==null||values.length!=slot.rows()*4)
            throw new IllegalArgumentException("Source register array differs: "+name);
        // Each submitter supplies immutable rows or a draw-owned array through apply().
        pending.put(name,values);markDirty();
    }

    @Override public void apply(){
        RenderSystem.assertOnRenderThread();
        requireRegisters();
        super.apply();
        uploadRegisters();
    }

    /** Use the already linked, unchanged source wrapper in the shared scene.
     * ShaderInstance.apply/clear may redirect an Iris draw to the host FBO;
     * this entry binds only the source program, arrays and current samplers.
     * The enclosing source-device scope restores all touched GL state. */
    public void bindRawSource(){
        RenderSystem.assertOnRenderThread();requireRegisters();
        for(var entry:sourceSamplers.entrySet())if(entry.getValue()>=0&&!pendingSamplers.containsKey(entry.getKey()))
            throw new IllegalStateException("Unbound source sampler provider: "+entry.getKey());
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(getId());uploadRegisters();
        int unit=0;
        for(var entry:sourceSamplers.entrySet())if(entry.getValue()>=0){
            GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);GL33.glBindSampler(unit,0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,pendingSamplers.get(entry.getKey()));
            GL20.glUniform1i(entry.getValue(),unit++);
        }
    }

    private void requireRegisters(){
        for(var entry:slots.entrySet())if(entry.getValue().location()>=0&&!pending.containsKey(entry.getKey()))
            throw new IllegalStateException("Unbound source register provider: "+entry.getKey());
    }
    private void uploadRegisters(){
        for(var entry:pending.entrySet()) {
            var slot=slots.get(entry.getKey());
            if(slot.location()>=0)GL20.glUniform4fv(slot.location(),entry.getValue());
        }
    }

    @Override public void clear(){try{super.clear();}finally{pending.clear();pendingSamplers.clear();}}
    @Override public void close(){pending.clear();pendingSamplers.clear();slots.clear();sourceSamplers.clear();super.close();}
}
