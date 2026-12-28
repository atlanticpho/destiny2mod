package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.nio.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.lwjgl.opengl.*;

/** Original geometry1 float8 stream. Float NORMAL is deliberately independent
 * of Minecraft's byte-normal format; original indices and model rows survive. */
final class NativeSkillSourceMesh implements AutoCloseable {
    private static final VertexFormatElement FLOAT_NORMAL=VertexFormatElement.register(VertexFormatElement.findNextId(),0,
        VertexFormatElement.Type.FLOAT,VertexFormatElement.Usage.NORMAL,3);
    static final VertexFormat FORMAT=VertexFormat.builder().add("Position",VertexFormatElement.POSITION)
        .add("UV0",VertexFormatElement.UV0).add("NativeNormal",FLOAT_NORMAL).build();
    static final class Descriptor {
        public int mode;
        public String vertex_resource,index_resource;
        public float[][] source_cb1_rows;
    }
    private final Descriptor description;
    private final int indexCount;
    private byte[] vertices,indices;
    private int vao,vertexBuffer,indexBuffer;
    NativeSkillSourceMesh(Descriptor d,ResourceProvider resources)throws Exception {
        vertices=read(resources,d.vertex_resource);
        indices=read(resources,d.index_resource);
        indexCount=indices.length/Short.BYTES;
        description=d;
    }
    private static byte[] read(ResourceProvider resources,String name)throws java.io.IOException {
        try(var stream=resources.open(ResourceLocation.parse(name))){return stream.readAllBytes();}
    }
    void modelRows(float[] frame) {
        for(int row=0;row<3;row++)System.arraycopy(description.source_cb1_rows[row],0,frame,(row+4)*4,4);
    }
    /** Only selected source meshes reach the GPU. Keep their original float normal
     * and UInt16 layout, which differs from a NEW_ENTITY vertex. */
    void upload(){
        RenderSystem.assertOnRenderThread();
        if(vao!=0)return;
        int previousVao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int previousArray=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        var scratch=org.lwjgl.system.MemoryUtil.memAlloc(Math.max(vertices.length,indices.length));
        try{
            vao=GL30.glGenVertexArrays();
            vertexBuffer=GL15.glGenBuffers();
            indexBuffer=GL15.glGenBuffers();
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,vertexBuffer);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER,scratch.put(vertices).flip(),GL15.GL_STATIC_DRAW);
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER,indexBuffer);
            GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER,scratch.clear().put(indices).flip(),GL15.GL_STATIC_DRAW);
            for(int i=0;i<3;i++){
                GL20.glEnableVertexAttribArray(i);
                GL20.glVertexAttribPointer(i,i==1?2:3,GL11.GL_FLOAT,false,32,i==0?0L:i==1?12L:20L);
            }
            RenderUploads.meshUploaded((long)vertices.length+indices.length);
            vertices=indices=null;
        }catch(RuntimeException|Error error){
            close();
            throw error;
        }finally{
            org.lwjgl.system.MemoryUtil.memFree(scratch);
            GL30.glBindVertexArray(previousVao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,previousArray);
        }
    }
    int draw(NativeSkillSourceShader shader) {
        RenderSystem.assertOnRenderThread();
        int previousVao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int previousArray=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        try {
            GL30.glBindVertexArray(vao);
            RenderSystem.setShader(()->shader);shader.apply();GL11.glDrawElements(GL11.GL_TRIANGLES,indexCount,GL11.GL_UNSIGNED_SHORT,0L);return indexCount;
        }finally {shader.clear();GL30.glBindVertexArray(previousVao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,previousArray);}
    }
    @Override public void close(){RenderSystem.assertOnRenderThread();if(vao!=0)GL30.glDeleteVertexArrays(vao);if(vertexBuffer!=0)GL15.glDeleteBuffers(vertexBuffer);if(indexBuffer!=0)GL15.glDeleteBuffers(indexBuffer);vao=vertexBuffer=indexBuffer=0;}
}
