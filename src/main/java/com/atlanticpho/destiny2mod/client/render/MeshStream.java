package com.atlanticpho.destiny2mod.client.render;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Render-owner storage for changing triangle streams. Each upload is consumed
 * before the next write. Never let the staging view escape the owning draw. */
final class MeshStream implements AutoCloseable {
    interface Layout { void bind(int program,int stride); }
    private final Layout layout;
    private final Long2IntOpenHashMap arrays=new Long2IntOpenHashMap();
    private ByteBuffer staging;
    private int buffer;
    MeshStream(Layout layout){this.layout=layout;}

    ByteBuffer begin(int bytes){
        if(staging==null||staging.capacity()<bytes){
            int size=Math.max(bytes,256);
            staging=staging==null?MemoryUtil.memAlloc(size):MemoryUtil.memRealloc(staging,size);
        }
        return staging.clear().limit(bytes).order(ByteOrder.LITTLE_ENDIAN);
    }

    int prepare(int program,int stride){
        long key=((long)program<<32)|(stride&0xffffffffL);
        int vao=arrays.get(key);
        if(vao!=0)return vao;
        int old=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int previous=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        if(buffer==0)buffer=GL15.glGenBuffers();
        vao=GL30.glGenVertexArrays();
        try{
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,buffer);
            layout.bind(program,stride);
            arrays.put(key,vao);
            return vao;
        }catch(RuntimeException|Error e){
            GL30.glDeleteVertexArrays(vao);
            throw e;
        }finally{
            GL30.glBindVertexArray(old);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,previous);
        }
    }

    /** Replace the backing store so a queued draw may finish reading the old one. */
    int upload(ByteBuffer vertices,int program,int stride){
        if(stride<=0||vertices.remaining()%stride!=0)throw new IllegalArgumentException("Incomplete mesh stream");
        int vao=prepare(program,stride);
        int saved=GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER);
        try{
            GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);
            GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,vertices,GL15.GL_STREAM_DRAW);
        }finally{GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,saved);}
        return vao;
    }
    @Override public void close(){
        for(int vao:arrays.values())GL30.glDeleteVertexArrays(vao);
        arrays.clear();
        if(buffer!=0)GL15.glDeleteBuffers(buffer);
        buffer=0;
        if(staging!=null)MemoryUtil.memFree(staging);
        staging=null;
    }
}
