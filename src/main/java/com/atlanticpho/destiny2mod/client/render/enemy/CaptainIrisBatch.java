package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.mixin.client.VertexBufferAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.neoforged.fml.ModList;
import org.lwjgl.opengl.*;

/** Iris keeps ownership of the cutout pass and shader. Its segment carries
 * complete pose records, so a flush, shadow pass or second camera never
 * depends on the last entity rendered or an out-of-band instance queue. */
final class CaptainIrisBatch extends RenderType implements AutoCloseable {
    private static final int STORAGE=GL43.GL_SHADER_STORAGE_BUFFER;
    private static final int STRIDE=54;
    private static Pipeline pipeline;
    private final Input input;
    private final int capacity,recordBytes;
    private final int[] bindings=new int[3];
    private final long[] starts=new long[3],sizes=new long[3];
    private int rest,poses;
    private final boolean extended;
    private final RenderType cloak;
    private org.joml.Vector3f[] centers=new org.joml.Vector3f[0];
    private VertexBuffer output;

    /** Prepared on the reload worker. Only reference joints used by this part. */
    static final class Input {
        final int[] data,rows;
        final int quads;
        Input(float[] attributes,int[] offsets,int[] joints,float[] weights,boolean cloak){
            quads=(offsets.length-1)/4;
            data=new int[quads*(cloak?52:40)];
            int[] slots=new int[CaptainMesh.MAX_BONES],used=new int[slots.length];
            Arrays.fill(slots,-1);
            int count=0;
            for(int i=0;i<offsets.length-1;i++){
                int at=i*10;
                for(int j=0;j<5;j++)data[at+j]=Float.floatToRawIntBits(attributes[i*8+j]);
                if(cloak)for(int j=0;j<3;j++)
                    data[quads*40+3*i+j]=Float.floatToRawIntBits(attributes[i*8+5+j]);
                int first=offsets[i],end=offsets[i+1];
                for(int j=first;j<end;j++){
                    int bone=joints[j]/12;
                    if(slots[bone]<0){slots[bone]=count;used[count++]=joints[j];}
                    data[at+5]|=slots[bone]<<((j-first)*8);
                    data[at+6+j-first]=Float.floatToRawIntBits(end==first+1?1f:weights[j]);
                }
            }
            rows=Arrays.copyOf(used,count);
        }
    }

    private record Pipeline(int program,int count,int stride,int offset,int sort,int vanilla,MeshShaders.IrisBatch batch) {}

    static void reload(ResourceProvider provider){
        if(pipeline!=null){GL20.glDeleteProgram(pipeline.program);pipeline=null;}
        activeFormat=null;
        if(!GL.getCapabilities().OpenGL43)return;
        var batch=MeshShaders.IRIS_BATCH;
        if(ModList.get().isLoaded("iris")&&batch==null)return;
        int program=0,shader=0;
        try(var in=provider.open(CaptainMesh.resource("shaders/captain_iris.comp"))){
            shader=GL20.glCreateShader(GL43.GL_COMPUTE_SHADER);
            GL20.glShaderSource(shader,new String(in.readAllBytes(),StandardCharsets.UTF_8));
            GL20.glCompileShader(shader);
            if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==0)throw new IOException(GL20.glGetShaderInfoLog(shader));
            program=GL20.glCreateProgram();
            GL20.glAttachShader(program,shader);
            GL20.glLinkProgram(program);
            if(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)==0)throw new IOException(GL20.glGetProgramInfoLog(program));
            GL20.glDetachShader(program,shader);
            int count=GL20.glGetUniformLocation(program,"QuadCount"),stride=GL20.glGetUniformLocation(program,"PoseStride");
            int offset=GL20.glGetUniformLocation(program,"PoseBase");
            int sort=GL20.glGetUniformLocation(program,"OrderStart"),vanilla=GL20.glGetUniformLocation(program,"Vanilla");
            if(count<0||stride<0||offset<0||sort<0||vanilla<0)throw new IOException("Incomplete captain pose program");
            pipeline=new Pipeline(program,count,stride,offset,sort,vanilla,batch);
            program=0;
        }catch(IOException|LinkageError e){
            Destiny2Mod.LOGGER.warn("Cannot prepare Iris captain batches, using the entity consumer",e);
        }finally{
            if(shader!=0)GL20.glDeleteShader(shader);
            if(program!=0)GL20.glDeleteProgram(program);
        }
    }

    static boolean canCloak(){
        return pipeline!=null&&DefaultVertexFormat.NEW_ENTITY.getVertexSize()==36
                &&SourceMeshDrawAttributes.effectiveFormat()==DefaultVertexFormat.NEW_ENTITY;
    }

    static boolean accepts(MultiBufferSource source){
        return pipeline!=null&&pipeline.batch!=null&&pipeline.batch.accepts(source)
                &&SourceMeshDrawAttributes.effectiveFormat()==activeFormat;
    }

    private static VertexFormat activeFormat;
    static boolean available(){
        if(pipeline==null||pipeline.batch==null)return false;
        var format=SourceMeshDrawAttributes.effectiveFormat();
        if(activeFormat==format)return true;
        if(format.getVertexSize()!=STRIDE||format.getElements().size()!=9)return false;
        String[] names={"Position","Color","UV0","UV1","UV2","Normal","iris_Entity","mc_midTexCoord","at_tangent"};
        int[] offsets={0,12,16,24,28,32,36,42,50};
        var mapping=format.getElementMapping();
        for(int i=0;i<names.length;i++){
            var element=mapping.get(names[i]);
            if(element==null||format.getOffset(element)!=offsets[i]||format.getElements().get(i)!=element)return false;
        }
        activeFormat=format;
        return true;
    }

    CaptainIrisBatch(RenderType material,Input input,RenderType translucent,boolean extended){
        super("captain_pose",DefaultVertexFormat.POSITION,VertexFormat.Mode.QUADS,65536,
                material.affectsCrumbling(),false,material::setupRenderState,material::clearRenderState);
        this.input=input;
        this.extended=extended;
        // Keep the original translucent state and Iris pass. Only the material's
        // actual quads may be sorted, never the POSITION records carrying poses.
        cloak=translucent==null?null:new RenderType("fallen_cloak",DefaultVertexFormat.POSITION,
                VertexFormat.Mode.QUADS,65536,translucent.affectsCrumbling(),false,
                translucent::setupRenderState,translucent::clearRenderState){
            @Override public void draw(MeshData data){drawBatch(data,true);}
        };
        // Bound scratch space by geometry, not by the number of visible actors.
        capacity=Math.min(8,65536/(input.quads*4));
        recordBytes=(input.rows.length+1)*48;
        int previous=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
        try{
            if(pipeline.batch!=null){
                pipeline.batch.copyPass(material,this);
                if(cloak!=null)pipeline.batch.copyPass(translucent,cloak);
            }
            rest=GL15.glGenBuffers();
            GL15.glBindBuffer(STORAGE,rest);
            GL15.glBufferData(STORAGE,input.data,GL15.GL_STATIC_DRAW);
            RenderUploads.meshUploaded(input.data.length*4L);
            poses=GL15.glGenBuffers();
            var format=extended?activeFormat:DefaultVertexFormat.NEW_ENTITY;
            int vertices=input.quads*4*capacity,bytes=vertices*format.getVertexSize();
            try(var storage=new ByteBufferBuilder(bytes)){
                storage.reserve(bytes);
                var state=new MeshData.DrawState(format,vertices,vertices/4*6,
                        VertexFormat.Mode.QUADS,VertexFormat.IndexType.least(vertices));
                output=ResidentMeshBuffers.upload(new MeshData(storage.build(),state));
            }
        }catch(ReflectiveOperationException e){
            throw new IllegalStateException("Iris entity pass unavailable",e);
        }catch(RuntimeException|Error e){
            close();throw e;
        }finally{GL15.glBindBuffer(STORAGE,previous);}
    }

    void submit(MultiBufferSource buffers,float[] palette,int light,int overlay,IrisEntityVertexContext.Snapshot id){
        recordPose(buffers.getBuffer(this),palette,light,overlay,id);
    }
    void submitCloak(MultiBufferSource buffers,float[] palette,int light,int overlay,IrisEntityVertexContext.Snapshot id){
        recordPose(buffers.getBuffer(cloak),palette,light,overlay,id);
    }
    private void recordPose(VertexConsumer out,float[] palette,int light,int overlay,IrisEntityVertexContext.Snapshot id){
        // Four POSITION entries = 48 bytes, exactly one complete 3x4 matrix.
        out.addVertex(light&65535,light>>>16,overlay&65535);
        out.addVertex(overlay>>>16,id==null?0:id.entity(),id==null?0:id.blockEntity());
        out.addVertex(id==null?0:id.item(),0,0);
        out.addVertex(0,0,0);
        for(int r:input.rows){
            for(int i=r;i<r+12;i+=3)out.addVertex(palette[i],palette[i+1],palette[i+2]);
        }
    }

    // MeshData.sortQuads uses the midpoint of corners 0 and 2. Reconstruct
    // only those positions, across the *whole* segment before slicing the GPU
    // work. Preserve the game's sorting strategy, including shadow projections.
    private int[] order(ByteBuffer stream){
        int n=stream.remaining()/recordBytes*input.quads;
        if(centers.length<n){
            centers=Arrays.copyOf(centers,n);
            for(int i=n-1;i>=0&&centers[i]==null;i--)centers[i]=new org.joml.Vector3f();
        }
        var poses=stream.asFloatBuffer();
        int[] src=input.data;
        for(int i=0;i<n;i++){
            int q=i%input.quads;
            int base=i/input.quads*(recordBytes/4)+12;
            float cx=0,cy=0,cz=0;
            for(int at=q*40;at<=q*40+20;at+=20){
                float x=Float.intBitsToFloat(src[at]),y=Float.intBitsToFloat(src[at+1]),z=Float.intBitsToFloat(src[at+2]);
                int slots=src[at+5];
                float px=0,py=0,pz=0;
                for(int j=0;j<4;j++,slots>>>=8){
                    float weight=Float.intBitsToFloat(src[at+6+j]);
                    if(weight==0)break;
                    int m=base+(slots&255)*12;
                    px+=weight*(poses.get(m)*x+poses.get(m+1)*y+poses.get(m+2)*z+poses.get(m+3));
                    py+=weight*(poses.get(m+4)*x+poses.get(m+5)*y+poses.get(m+6)*z+poses.get(m+7));
                    pz+=weight*(poses.get(m+8)*x+poses.get(m+9)*y+poses.get(m+10)*z+poses.get(m+11));
                }
                cx+=px;cy+=py;cz+=pz;
            }
            centers[i].set(cx*.5f,cy*.5f,cz*.5f);
        }
        return RenderSystem.getVertexSorting().sort(centers.length==n?centers:Arrays.copyOf(centers,n));
    }

    @Override public void draw(MeshData data){drawBatch(data,false);}
    private void drawBatch(MeshData data,boolean sorted){
        try(data){
            ByteBuffer stream=data.vertexBuffer();
            if(stream.remaining()%recordBytes!=0)throw new IllegalStateException("Split captain pose");
            int generic=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
            try{
                // Orphan once per Iris segment. Slices never overwrite a pose
                // buffer that is still being read by a previous dispatch.
                GL15.glBindBuffer(STORAGE,poses);
                if(sorted){
                    int[] order=order(stream);
                    GL15.glBufferData(STORAGE,stream.remaining()+4L*order.length,GL15.GL_STREAM_DRAW);
                    GL15.glBufferSubData(STORAGE,0,stream);
                    GL15.glBufferSubData(STORAGE,stream.remaining(),order);
                }else GL15.glBufferData(STORAGE,stream,GL15.GL_STREAM_DRAW);
            }finally{GL15.glBindBuffer(STORAGE,generic);}
            BufferUploader.invalidate();
            output.bind();
            var shader=RenderSystem.getShader();
            try{
                shader.setDefaultUniforms(VertexFormat.Mode.QUADS,RenderSystem.getModelViewMatrix(),
                        RenderSystem.getProjectionMatrix(),Minecraft.getInstance().getWindow());
                shader.apply();
                int previous=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
                generic=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
                for(int i=0;i<3;i++){
                    bindings[i]=GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,i);
                    if(bindings[i]!=0){
                        starts[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,i);
                        sizes[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,i);
                    }
                }
                int instances=stream.remaining()/recordBytes;
                var indices=((VertexBufferAccessor)output).destiny2mod$sequentialIndices();
                for(int first=0;first<instances;first+=capacity){
                    int count=Math.min(capacity,instances-first);
                    expand(first,count,previous,generic,sorted?stream.remaining()/4:-1);
                    RenderSystem.drawElements(GL11.GL_TRIANGLES,count*input.quads*6,indices.type().asGLType);
                }
            }finally{VertexBuffer.unbind();shader.clear();}
        }
    }

    private void expand(int first,int count,int previous,int generic,int orderStart){
        try{
            GL30.glBindBufferBase(STORAGE,0,rest);
            GL30.glBindBufferBase(STORAGE,1,poses);
            GL30.glBindBufferBase(STORAGE,2,((VertexBufferAccessor)output).destiny2mod$vertexBufferId());
            GL20.glUseProgram(pipeline.program);
            GL20.glUniform1i(pipeline.count,input.quads);
            GL20.glUniform1i(pipeline.stride,recordBytes/4);
            GL20.glUniform1i(pipeline.offset,first);
            GL20.glUniform1i(pipeline.sort,orderStart);
            GL20.glUniform1i(pipeline.vanilla,extended?0:1);
            GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
            GL43.glDispatchCompute((input.quads+63)/64,count,1);
            GL42.glMemoryBarrier(GL42.GL_VERTEX_ATTRIB_ARRAY_BARRIER_BIT);
        }finally{
            // Restore the shader pack's SSBO ranges before each draw.
            for(int i=0;i<3;i++){
                if(bindings[i]!=0&&sizes[i]>0)GL30.glBindBufferRange(STORAGE,i,bindings[i],starts[i],sizes[i]);
                else GL30.glBindBufferBase(STORAGE,i,bindings[i]);
            }
            GL15.glBindBuffer(STORAGE,generic);
            GL20.glUseProgram(previous);
        }
    }

    @Override public void close(){
        if(output!=null){output.close();output=null;}
        if(rest!=0){GL15.glDeleteBuffers(rest);rest=0;}
        if(poses!=0){GL15.glDeleteBuffers(poses);poses=0;}
    }
}
