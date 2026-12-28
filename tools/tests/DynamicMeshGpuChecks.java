package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.bedrock.pojo.PolyMeshItem;
import com.atlanticpho.destiny2mod.mixin.client.VertexBufferAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.nio.file.*;
import java.nio.*;
import java.util.*;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

/** Real compute shader and MC VertexBuffer. Supply only the accessors that
 * would normally be woven by Mixin. No game bootstrap or visible window. */
public final class DynamicMeshGpuChecks {
    static void check(boolean value,String what){if(!value)throw new AssertionError(what);}
    static class Output extends VertexBuffer implements VertexBufferAccessor {
        final int id;
        Output(){
            super(Usage.STATIC);
            try(var memory=new ByteBufferBuilder(512)){
                var b=new BufferBuilder(memory,VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
                for(int i=0;i<3;i++)b.addVertex(0,0,0,-1,0,0,0,0,0,0,1);
                bind();upload(b.buildOrThrow());
                id=GL20.glGetVertexAttribi(0,GL15.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING);
                unbind();check(id!=0,"VAO");
            }
        }
        public int destiny2mod$vertexBufferId(){return id;}
        public int destiny2mod$indexCount(){return 3;}
        public VertexFormat.Mode destiny2mod$mode(){return VertexFormat.Mode.TRIANGLES;}
        public RenderSystem.AutoStorageIndexBuffer destiny2mod$sequentialIndices(){return null;}
        void verify(float dx){
            GL42.glMemoryBarrier(GL42.GL_BUFFER_UPDATE_BARRIER_BIT);
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,id);
            var bytes=ByteBuffer.allocateDirect(108).order(ByteOrder.nativeOrder());
            GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,0,bytes);
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,0);
            for(int i=0;i<3;i++){
                int k=i*36;
                check(bytes.getFloat(k)==dx+(i==1?1:0),"stale pose "+i+" @"+dx+" actual "+bytes.getFloat(k));
                check(bytes.getFloat(k+4)==(i==2?1:0)&&bytes.getFloat(k+8)==0,"coordinates");
                check(bytes.getFloat(k+16)==.25f&&bytes.getFloat(k+20)==.875f,"UV flip");
                check(bytes.get(k+34)==127,"normal");
            }
        }
    }
    static List<Float> identity(){return List.of(1f,0f,0f,0f,0f,1f,0f,0f,0f,0f,1f,0f,0f,0f,0f,1f);}
    static void stream(){
        int vao=GL30.glGenVertexArrays(),vbo=GL15.glGenBuffers(),write=GL15.glGenBuffers();
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,vbo);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,write);
        int[] bindings={0},layouts=new int[3];int out=0;
        try(var stream=new MeshStream((program,stride)->{
            bindings[0]++;
            GL20.glEnableVertexAttribArray(0);GL20.glVertexAttribPointer(0,3,GL11.GL_FLOAT,false,stride,0);
        })){
            ByteBuffer first=null;
            for(int pass=0;pass<12;pass++){
                int slot=pass%3,stride=new int[]{24,64,80}[slot],size=stride*(pass==2?300:3);
                var bytes=stream.begin(size);
                if(pass==2)first=bytes;
                if(pass>2)check(bytes==first,"staging not retained");
                for(int i=0;i<size;i++)bytes.put((byte)(i+pass));
                bytes.flip();
                int layout=stream.upload(bytes,1,stride);
                if(pass<3)layouts[slot]=layout;
                check(layout==layouts[slot],"VAO reuse");
                check(GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING)==vao,"VAO restore");
                check(GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING)==vbo,"array restore");
                check(GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER)==write,"copy restore");
                GL30.glBindVertexArray(layout);
                check(GL20.glGetVertexAttribi(0,GL20.GL_VERTEX_ATTRIB_ARRAY_STRIDE)==stride,"wrong stride");
                int id=GL20.glGetVertexAttribi(0,GL15.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING);
                if(pass==0)out=id;
                check(out==id,"new stream buffer");
                GL30.glBindVertexArray(vao);
                GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,id);
                check(GL15.glGetBufferParameteri(GL31.GL_COPY_READ_BUFFER,GL15.GL_BUFFER_SIZE)==size,"upload range");
                var readback=ByteBuffer.allocateDirect(size);
                GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,0,readback);
                check(readback.equals(bytes),"upload content");
                GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,0);
            }
            check(stream.prepare(2,24)!=layouts[0]&&bindings[0]==4,"program layout isolation");
        }finally{
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,0);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,0);
            GL15.glDeleteBuffers(vbo);GL15.glDeleteBuffers(write);GL30.glDeleteVertexArrays(vao);
        }
        check(!GL15.glIsBuffer(out),"stream leak");
        for(int handle:layouts)check(!GL30.glIsVertexArray(handle),"VAO leak");
        check(GL11.glGetError()==0,"stream GL error");
        System.out.println("PASS 12 stream uploads, 24/64/80 byte layouts, program isolation, retained staging, state restore, deletion");
    }
    static void run(Path root){
        stream();
        var resources=new ResourceProvider(){
            public Optional<net.minecraft.server.packs.resources.Resource> getResource(net.minecraft.resources.ResourceLocation id){return Optional.empty();}
            public java.io.InputStream open(net.minecraft.resources.ResourceLocation id)throws java.io.IOException{
                return Files.newInputStream(root.resolve(id.getPath()));
            }
        };
        var s=new PolyMeshItem.Skinning();s.schema=1;s.space="json_model_pixels";s.bind_axes="flat_object_bind_axes";
        s.bones=List.of("one","two");s.inverse_bind=List.of(identity(),identity());
        s.weights=List.of(List.of(List.of(0f,.25f),List.of(1f,.75f)));
        var skin=new SourceMeshSkinning(s,1,List.of(0,0,0));
        float[] data={0,0,0,.25f,.125f,0,0,1,16,0,0,.25f,.125f,0,0,1,0,16,0,.25f,.125f,0,0,1};
        var palette=new float[64];
        for(int k=0;k<64;k+=16)new Matrix4f().get(palette,k);
        palette[12]=4;
        try(var gpu=skin.createGpu(data,new int[]{0,1,2});var out=new Output()){
            for(int cycle=0;cycle<2;cycle++){
                SourceSkinGpu.reload(resources);
                check(SourceSkinGpu.supported(),"GL 4.3 compute");
                gpu.prepareOutput(out,64);
                var a=gpu.new Draw(palette,new Matrix4f(),new Matrix3f(),true);
                var b=gpu.new Draw(palette,new Matrix4f().translation(3,0,0),new Matrix3f(),true);
                check(a.compatible(out),"actual MC output");
                a.prepare(out);out.verify(1);
                a.prepare(out);out.verify(1);
                b.prepare(out);out.verify(4);
                a.prepare(out);out.verify(1);
                check(GL11.glGetError()==0,"GL failure");
            }
            check(SourceSkinGpu.dispatches==6&&SourceSkinGpu.paletteUploads==6&&SourceSkinGpu.reusedPasses==2,"write count");
            check(SourceSkinGpu.restUploads==4,"resource ownership");
            System.out.println("PASS actual compute A/A/B/A x2, 6 dispatches, 2 reuses, two generations, mixed weights, UV, normals");
        }finally{SourceSkinGpu.reload();}
    }
    public static void main(String[] args){
        check(GLFW.glfwInit(),"GLFW");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long w=GLFW.glfwCreateWindow(16,16,"Mesh compute verification",0,0);
        check(w!=0,"hidden context");
        try{
            GLFW.glfwMakeContextCurrent(w);GL.createCapabilities();RenderSystem.initRenderThread();
            run(Path.of(args[0]));
        }finally{GLFW.glfwDestroyWindow(w);GLFW.glfwTerminate();}
    }
}
