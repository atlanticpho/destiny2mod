package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryUtil;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.util.function.Function;

/** Render-thread transfer only. The caller retains the storage backing MeshData
 * and owns the returned resource. Never share VAOs across material layouts. */
public final class ResidentMeshBuffers {
    private ResidentMeshBuffers() {}

    /** Worker-side assembly. MeshData otherwise creates sequential indices.
     * Use the actual entity encoder for UVs, normals and format padding. */
    public static MeshData indexedTriangles(ByteBufferBuilder storage,MeshData encoded,int[] order){
        var layout=encoded.drawState();
        var type=VertexFormat.IndexType.least(layout.vertexCount());
        var data=encoded.vertexBuffer();
        MemoryUtil.memCopy(MemoryUtil.memAddress(data),storage.reserve(data.remaining()),data.remaining());
        var points=storage.build();
        int size=Math.multiplyExact(order.length,type.bytes);
        var bytes=MemoryUtil.memByteBuffer(storage.reserve(size),size);
        if(type==VertexFormat.IndexType.SHORT)for(int i:order)bytes.putShort((short)i);
        else bytes.asIntBuffer().put(order);
        var indices=storage.build();
        var state=new MeshData.DrawState(layout.format(),layout.vertexCount(),order.length,VertexFormat.Mode.TRIANGLES,type);
        return new MeshData(points,state){
            @Override public ByteBuffer indexBuffer(){return indices.byteBuffer();}
            @Override public void close(){try{super.close();}finally{indices.close();}}
        };
    }

    public static VertexBuffer upload(MeshData data) {
        return upload(data, Function.identity());
    }

    // Extra attributes have to be installed on this VAO before unbinding.
    public static <T> T upload(MeshData data, Function<VertexBuffer,T> finishBound) {
        long bytes=data.vertexBuffer().remaining();
        var indices=data.indexBuffer();
        if(indices!=null) bytes+=indices.remaining();
        var buffer=new VertexBuffer(VertexBuffer.Usage.STATIC);
        try {
            buffer.bind();
            buffer.upload(data);
            RenderUploads.meshUploaded(bytes);
            return finishBound.apply(buffer);
        } catch (RuntimeException | Error error) {
            buffer.close();
            throw error;
        } finally {
            VertexBuffer.unbind();
        }
    }
}
