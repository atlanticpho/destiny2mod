package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Shared ordered quad stream. Instances own their arena, parameter texture and
 * live draw list. A layer transition is the only place that starts a new draw. */
abstract class NativeQuadBatch<D extends NativeQuadBatch.Draw> implements AutoCloseable {
    static final int CAPACITY=512;
    static abstract class Draw {
        final VertexBuffer vertices=new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        int quads;
        void render(RenderType type,ShaderInstance shader,int texture){
            type.setupRenderState();
            try{
                shader.setSampler("SourceParameters",texture);vertices.bind();
                vertices.drawWithShader(RenderSystem.getModelViewMatrix(),RenderSystem.getProjectionMatrix(),shader);
            }finally{VertexBuffer.unbind();type.clearRenderState();}
        }
    }
    private final List<D> pool=new ArrayList<>();
    private final int texels;
    final FloatBuffer parameters;
    private final ByteBufferBuilder memory;
    final Matrix4f pose=new Matrix4f();
    BufferBuilder builder;
    D current;
    int states;
    private int used,texture;
    private boolean textureAllocated;
    private final UploadState.Pixels pixels=new UploadState.Pixels();
    long uploads,uploadedVertices,parameterUploads;

    NativeQuadBatch(int texels,int arenaBytes){
        this.texels=texels;
        parameters=MemoryUtil.memAllocFloat(CAPACITY*texels*4);
        memory=new ByteBufferBuilder(arenaBytes);
    }
    abstract D newDraw();
    final void nextDraw(){
        flush();
        if(used==pool.size())pool.add(newDraw());
        current=pool.get(used++);
        current.quads=0;
        builder=new BufferBuilder(memory,VertexFormat.Mode.QUADS,DefaultVertexFormat.NEW_ENTITY);
    }
    void begin(Matrix4f framePose){
        if(builder!=null)throw new IllegalStateException("Unfinished quad batch");
        used=states=0;current=null;parameters.clear();pose.set(framePose);
    }
    private void flush(){
        if(builder==null)return;
        current.vertices.bind();
        try(var mesh=builder.buildOrThrow()){
            current.vertices.upload(mesh);uploads++;uploadedVertices+=current.quads*4L;
        }finally{VertexBuffer.unbind();builder=null;memory.clear();}
    }
    void finish(){
        flush();if(states==0)return;
        int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        int old=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try(var ignored=pixels.packed()){
            if(texture==0)texture=GlStateManager._genTexture();GlStateManager._bindTexture(texture);
            if(!textureAllocated){
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL30.GL_RGBA32F,texels,CAPACITY,0,GL11.GL_RGBA,GL11.GL_FLOAT,(FloatBuffer)null);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);textureAllocated=true;
            }
            parameters.flip();GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,texels,states,GL11.GL_RGBA,GL11.GL_FLOAT,parameters);parameterUploads++;
        }finally{
            GlStateManager._bindTexture(old);RenderSystem.activeTexture(active);
        }
    }
    int size(){return used;}
    D get(int index){return pool.get(index);}
    int texture(){return texture;}
    @Override public void close(){
        try{reset();}finally{memory.close();MemoryUtil.memFree(parameters);}
    }
    void reset(){
        builder=null;current=null;used=states=0;memory.clear();
        for(var draw:pool)draw.vertices.close();pool.clear();
        if(texture!=0)GlStateManager._deleteTexture(texture);texture=0;textureAllocated=false;
    }
}
