package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.mixin.client.VertexBufferAccessor;
import com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** GPU LBS prepass. Rest corners/weights stay resident; only the bone palette is
 * uploaded for a draw. Its output has the same posed position and packed normal
 * space as the shared CPU emitter, so existing NativeGear/Iris shaders stay intact.
 * Unsupported contexts retain the caller's CPU path; there is no vertex readback. */
public final class SourceSkinGpu implements AutoCloseable, com.atlanticpho.destiny2mod.client.render.ResidentEntityMesh.SkinOutput {
    private static final Set<SourceSkinGpu> LIVE=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final int TARGET=GL43.GL_SHADER_STORAGE_BUFFER;
    private static int program;
    private static int countLocation,strideLocation,positionLocation,normalLocation,uvLocation,midLocation,tangentLocation,invertLocation,poseLocation,normalPoseLocation;
    private static int previousValidLocation,previousClipLocation;
    public static long restUploads,restBytes,paletteUploads,paletteBytes,dispatches,preparedVertices,verticesReadbacks;
    public static long shaderCompilations,programLinks;
    public static long previousPaletteUploads,previousPaletteBytes,previousVertices;
    private final int[] rest,influences;
    private long outputVersion;
    public static long reusedPasses;

    /** One captured pose may feed several materials. Reuse only the last write
     * to the exact output. Iris needs its own temporal publication on every pass. */
    final class Draw implements SourceSwordMeshRender.VertexPreparation {
        private final float[] palette;
        private final Matrix4f pose;
        private final Matrix3f normal;
        private final boolean invert;
        private long written=-1;
        private VertexBuffer last;
        Draw(float[] palette,Matrix4f pose,Matrix3f normal,boolean invert){
            this.palette=palette;this.pose=new Matrix4f(pose);this.normal=new Matrix3f(normal);this.invert=invert;
        }
        public boolean compatible(VertexBuffer buffer){return SourceSkinGpu.this.compatible(buffer);}
        public void prepare(VertexBuffer buffer){
            boolean reuse=!MeshShaders.isIrisShaderPackInUse();
            if(reuse&&last==buffer&&written==outputVersion){reusedPasses++;return;}
            update(buffer,palette,pose,normal,invert);
            if(reuse){last=buffer;written=outputVersion;}
        }
    }
    // update is synchronous on the render thread. Empty slots need no range queries.
    private final int[] bindings=new int[6];
    private final long[] starts=new long[6],sizes=new long[6];
    private final int cornerCount,maxBone;
    private final Map<VertexBuffer,Layout> layouts=new IdentityHashMap<>();
    private int restBuffer,weightBuffer,paletteBuffer,paletteCapacity;
    private int previousPaletteBuffer,previousPaletteCapacity,previousClipBuffer;
    private FloatBuffer paletteMemory;

    private record Layout(int buffer,int stride,int position,int normal,int uv,int mid,int tangent) {}

    SourceSkinGpu(float[] vertices,int[] indices,SourceMeshSkinning.Definition definition) {
        int[] sourcePosition=definition.sourcePosition,offsets=definition.offsets;
        if(vertices.length%8!=0||indices.length==0||indices.length%3!=0||sourcePosition.length!=vertices.length/8)
            throw new IllegalArgumentException("Invalid GPU source skin topology");
        cornerCount=indices.length;
        maxBone=definition.inverseBind.length-1;
        influences=definition.pairs;
        rest=new int[Math.multiplyExact(cornerCount,10)];
        for(int corner=0;corner<cornerCount;corner++){
            int vertex=indices[corner];
            if(vertex<0||vertex>=sourcePosition.length)throw new IllegalArgumentException("Invalid GPU source skin corner");
            int row=sourcePosition[vertex];
            for(int c=0;c<8;c++){
                float value=vertices[vertex*8+c];
                if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite GPU rest vertex");
                rest[corner*10+c]=Float.floatToRawIntBits(value);
            }
            rest[corner*10+8]=offsets[row];rest[corner*10+9]=offsets[row+1]-offsets[row];
        }
    }

    /** OpenGL 4.3 is an explicit capability boundary, not a new MC requirement. */
    public static boolean supported(){
        RenderSystem.assertOnRenderThread();
        return GL.getCapabilities().OpenGL43&&program!=0;
    }
    private static void prepare(net.minecraft.server.packs.resources.ResourceProvider resources){
        if(!GL.getCapabilities().OpenGL43)return;
        int shader=0,candidate=0;
        try{
            String source;
            try(var input=resources.open(ResourceLocation.fromNamespaceAndPath("destiny2mod","shaders/source_skin.comp"))){
                source=new String(input.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
            }
            shader=GL20.glCreateShader(GL43.GL_COMPUTE_SHADER);GL20.glShaderSource(shader,source);GL20.glCompileShader(shader);shaderCompilations++;
            if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==GL11.GL_FALSE)throw new IOException(GL20.glGetShaderInfoLog(shader));
            candidate=GL20.glCreateProgram();GL20.glAttachShader(candidate,shader);GL20.glLinkProgram(candidate);programLinks++;
            if(GL20.glGetProgrami(candidate,GL20.GL_LINK_STATUS)==GL11.GL_FALSE)throw new IOException(GL20.glGetProgramInfoLog(candidate));
            GL20.glDetachShader(candidate,shader);
            countLocation=uniform(candidate,"CornerCount");strideLocation=uniform(candidate,"VertexStride");
            positionLocation=uniform(candidate,"PositionOffset");normalLocation=uniform(candidate,"NormalOffset");uvLocation=uniform(candidate,"UvOffset");
            midLocation=uniform(candidate,"MidOffset");tangentLocation=uniform(candidate,"TangentOffset");invertLocation=uniform(candidate,"InvertV");
            poseLocation=uniform(candidate,"Pose");normalPoseLocation=uniform(candidate,"PoseNormal");
            previousValidLocation=uniform(candidate,"PreviousValid");previousClipLocation=uniform(candidate,"PreviousClip");
            program=candidate;candidate=0;
        }catch(IOException|RuntimeException error){
            Destiny2Mod.LOGGER.warn("GPU source skinning unavailable; retaining CPU deformation",error);
        }finally{
            if(candidate!=0)GL20.glDeleteProgram(candidate);
            if(shader!=0)GL20.glDeleteShader(shader);
        }
    }
    private static int uniform(int shader,String name)throws IOException{
        int location=GL20.glGetUniformLocation(shader,name);if(location<0)throw new IOException("Missing GPU source skin uniform "+name);return location;
    }

    /** Cold layout admission. Offsets come from the actual MC/Iris format rather
     * than a hardcoded 36/54-byte ABI. Two triangles own each 4-byte output word. */
    public boolean compatible(VertexBuffer buffer){
        if(buffer==null||buffer.isInvalid()||!supported()||!(buffer instanceof VertexBufferAccessor access))return false;
        Layout existing=layouts.get(buffer);
        if(existing!=null&&existing.buffer==access.destiny2mod$vertexBufferId())return true;
        // Resource/format outputs are retired by the mesh cache owner.
        // Discard closed outputs on admission rather than retaining those
        // handles for this mesh's entire resource lifetime or scanning hot draws.
        layouts.keySet().removeIf(VertexBuffer::isInvalid);
        if(access.destiny2mod$mode()!=VertexFormat.Mode.TRIANGLES||access.destiny2mod$indexCount()!=cornerCount)return false;
        var format=buffer.getFormat();if(format==null)return false;
        int stride=format.getVertexSize();
        // 6*stride must end on a uint boundary. MC NEW_ENTITY and Iris ENTITY
        // satisfy this; an unfamiliar odd-byte format falls back safely.
        if(stride<32||(stride&1)!=0)return false;
        var mapping=format.getElementMapping();
        if(!element(mapping.get("Position"),VertexFormatElement.Type.FLOAT,3)
            ||!element(mapping.get("Normal"),VertexFormatElement.Type.BYTE,3)
            ||!element(mapping.get("UV0"),VertexFormatElement.Type.FLOAT,2))return false;
        var mid=mapping.get("mc_midTexCoord");var tangent=mapping.get("at_tangent");
        if((mid==null)!=(tangent==null)||mid!=null&&(!element(mid,VertexFormatElement.Type.FLOAT,2)||!element(tangent,VertexFormatElement.Type.BYTE,4)))return false;
        int position=format.getOffset(mapping.get("Position")),normal=format.getOffset(mapping.get("Normal")),uv=format.getOffset(mapping.get("UV0"));
        int midOffset=mid==null?-1:format.getOffset(mid),tangentOffset=tangent==null?-1:format.getOffset(tangent);
        if(position<0||normal<0||uv<0||position+12>stride||normal+3>stride||uv+8>stride
            ||mid!=null&&(midOffset<0||tangentOffset<0||midOffset+8>stride||tangentOffset+4>stride))return false;
        int id=access.destiny2mod$vertexBufferId();if(id<=0)return false;
        long expected=(long)cornerCount*stride;
        if(expected>Integer.MAX_VALUE-4)return false;
        if(!padOutput(id,expected))return false;
        ensureRest();layouts.put(buffer,new Layout(id,stride,position,normal,uv,midOffset,tangentOffset));return true;
    }
    private static boolean element(VertexFormatElement e,VertexFormatElement.Type type,int count){return e!=null&&e.type()==type&&e.count()==count;}

    /** Padding is a GPU-to-GPU cold copy. It never maps or reads vertex bytes. */
    private static boolean padOutput(int output,long expected){
        int read=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER),write=GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER),temp=0;
        try{
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,output);
            long size=GL32.glGetBufferParameteri64(GL31.GL_COPY_READ_BUFFER,GL15.GL_BUFFER_SIZE),padded=(expected+3L)&~3L;
            if(size<expected)return false;
            if(size>=padded)return true;
            temp=GL15.glGenBuffers();GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,temp);GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,padded,GL15.GL_DYNAMIC_DRAW);
            GL31.glCopyBufferSubData(GL31.GL_COPY_READ_BUFFER,GL31.GL_COPY_WRITE_BUFFER,0,0,expected);
            GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,output);GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,padded,GL15.GL_DYNAMIC_DRAW);
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,temp);GL31.glCopyBufferSubData(GL31.GL_COPY_READ_BUFFER,GL31.GL_COPY_WRITE_BUFFER,0,0,expected);
            return true;
        }finally{
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,read);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,write);
            if(temp!=0)GL15.glDeleteBuffers(temp);
        }
    }
    private void ensureRest(){
        if(restBuffer!=0)return;
        int binding=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
        try{
            restBuffer=GL15.glGenBuffers();weightBuffer=GL15.glGenBuffers();paletteBuffer=GL15.glGenBuffers();
            GL15.glBindBuffer(TARGET,restBuffer);GL15.glBufferData(TARGET,rest,GL15.GL_STATIC_DRAW);
            GL15.glBindBuffer(TARGET,weightBuffer);GL15.glBufferData(TARGET,influences,GL15.GL_STATIC_DRAW);
            com.atlanticpho.destiny2mod.client.render.RenderUploads.meshUploaded(((long)rest.length+influences.length)*4);
            restUploads+=2;restBytes+=(long)(rest.length+influences.length)*4;LIVE.add(this);
        }catch(RuntimeException|Error error){close();throw error;}
        finally{GL15.glBindBuffer(TARGET,binding);}
    }

    /** Admit the actual output ABI and allocate the pose destination during residency.
     * Bone matrices are still captured from the live pose immediately before drawing. */
    @Override public void prepareOutput(VertexBuffer output,int floats){
        if(!compatible(output))return;
        int previous=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
        try{
            GL15.glBindBuffer(TARGET,paletteBuffer);
            sizePalette(floats);
        }finally{GL15.glBindBuffer(TARGET,previous);}
    }

    private void sizePalette(int floats){
        if(paletteCapacity==floats)return;
        var replacement=MemoryUtil.memAllocFloat(floats);
        try{GL15.glBufferData(TARGET,(long)floats*Float.BYTES,GL15.GL_DYNAMIC_DRAW);}
        catch(RuntimeException|Error failure){MemoryUtil.memFree(replacement);throw failure;}
        var old=paletteMemory;
        paletteMemory=replacement;
        paletteCapacity=floats;
        if(old!=null)MemoryUtil.memFree(old);
    }

    /** palette: column-major position mat4, followed by a normal mat4 whose
     * upper 3x3 is the existing per-bone inverse transpose; 32 floats per bone.
     * Call immediately before drawing this output, never before another queued
     * pose can overwrite it. The caller draws it with identity MeshPose. */
    public void update(VertexBuffer buffer,float[] palette,Matrix4f pose,Matrix3f normal,boolean invertV){
        RenderSystem.assertOnRenderThread();
        if(!compatible(buffer))throw new IllegalArgumentException("Unsupported GPU source skin output");
        if(palette==null||palette.length%32!=0||palette.length/32<=maxBone)throw new IllegalArgumentException("Invalid GPU source skin palette");
        for(float value:palette)if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite GPU source skin palette");
        if(!pose.isFinite()||!normal.isFinite())throw new IllegalArgumentException("Nonfinite GPU source skin pose");
        outputVersion++;
        Layout layout=layouts.get(buffer);
        // gl_VertexID is the expanded corner only for the actual sequential triangle index source.
        var history=buffer instanceof VertexBufferAccessor access && access.destiny2mod$sequentialIndices()!=null
            ? IrisWeaponMotionBridge.captureSkin(palette,pose):null;
        boolean previousValid=history!=null && history.valid();
        int previousProgram=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),generic=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
        for(int i=0;i<6;i++){
            bindings[i]=GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,i);
            if(bindings[i]==0)continue;
            starts[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,i);sizes[i]=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,i);
        }
        try(var stack=MemoryStack.stackPush()){
            GL15.glBindBuffer(TARGET,paletteBuffer);
            sizePalette(palette.length);
            paletteMemory.clear();paletteMemory.put(palette).flip();GL15.glBufferSubData(TARGET,0,paletteMemory);
            paletteUploads++;paletteBytes+=(long)palette.length*4;
            if(history!=null){
                if(previousClipBuffer==0){
                    previousClipBuffer=GL15.glGenBuffers();GL15.glBindBuffer(TARGET,previousClipBuffer);
                    GL15.glBufferData(TARGET,(long)cornerCount*16,GL15.GL_DYNAMIC_DRAW);
                }
                if(previousValid){
                    if(previousPaletteBuffer==0)previousPaletteBuffer=GL15.glGenBuffers();
                    GL15.glBindBuffer(TARGET,previousPaletteBuffer);
                    if(previousPaletteCapacity!=palette.length){
                        GL15.glBufferData(TARGET,(long)palette.length*4,GL15.GL_DYNAMIC_DRAW);
                        previousPaletteCapacity=palette.length;
                    }
                    paletteMemory.clear();paletteMemory.put(history.previousPalette()).flip();GL15.glBufferSubData(TARGET,0,paletteMemory);
                    previousPaletteUploads++;previousPaletteBytes+=(long)palette.length*4;
                }
            }
            GL20.glUseProgram(program);
            GL30.glBindBufferBase(TARGET,0,restBuffer);GL30.glBindBufferBase(TARGET,1,weightBuffer);
            GL30.glBindBufferBase(TARGET,2,paletteBuffer);GL30.glBindBufferBase(TARGET,3,layout.buffer);
            GL30.glBindBufferBase(TARGET,4,previousValid?previousPaletteBuffer:0);
            GL30.glBindBufferBase(TARGET,5,history!=null?previousClipBuffer:0);
            GL20.glUniform1i(previousValidLocation,previousValid?1:0);
            if(previousValid)GL20.glUniformMatrix4fv(previousClipLocation,false,history.previousClip().get(stack.mallocFloat(16)));
            GL20.glUniform1i(countLocation,cornerCount);GL20.glUniform1i(strideLocation,layout.stride);
            GL20.glUniform1i(positionLocation,layout.position);GL20.glUniform1i(normalLocation,layout.normal);GL20.glUniform1i(uvLocation,layout.uv);
            GL20.glUniform1i(midLocation,layout.mid);GL20.glUniform1i(tangentLocation,layout.tangent);GL20.glUniform1i(invertLocation,invertV?1:0);
            GL20.glUniformMatrix4fv(poseLocation,false,pose.get(stack.mallocFloat(16)));
            GL20.glUniformMatrix3fv(normalPoseLocation,false,normal.get(stack.mallocFloat(9)));
            // This retained output may have just been read by a previous draw
            // (a second material/pose in this scope). Do not overwrite it until
            // those vertex fetches have completed; the post-dispatch barrier
            // covers the opposite producer-to-vertex-fetch dependency.
            GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);
            GL43.glDispatchCompute((cornerCount+383)/384,1,1);
            GL42.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT|GL42.GL_VERTEX_ATTRIB_ARRAY_BARRIER_BIT);
            dispatches++;preparedVertices+=cornerCount;
            if(previousValid)previousVertices+=cornerCount;
            if(history!=null)IrisWeaponMotionBridge.publishSkinBuffer(previousClipBuffer,cornerCount,previousValid);
        }finally{
            for(int i=0;i<6;i++){
                if(bindings[i]!=0&&sizes[i]>0)GL30.glBindBufferRange(TARGET,i,bindings[i],starts[i],sizes[i]);
                else GL30.glBindBufferBase(TARGET,i,bindings[i]);
            }
            GL15.glBindBuffer(TARGET,generic);GL20.glUseProgram(previousProgram);
        }
    }
    public static void reload(net.minecraft.server.packs.resources.ResourceProvider resources){
        reload();prepare(resources);
    }
    public static void reload(){
        RenderSystem.assertOnRenderThread();
        for(var skin:java.util.List.copyOf(LIVE))skin.close();LIVE.clear();
        if(program!=0)GL20.glDeleteProgram(program);program=0;
    }
    @Override public void close(){
        RenderSystem.assertOnRenderThread();
        if(restBuffer!=0)GL15.glDeleteBuffers(restBuffer);if(weightBuffer!=0)GL15.glDeleteBuffers(weightBuffer);if(paletteBuffer!=0)GL15.glDeleteBuffers(paletteBuffer);
        if(previousPaletteBuffer!=0)GL15.glDeleteBuffers(previousPaletteBuffer);if(previousClipBuffer!=0)GL15.glDeleteBuffers(previousClipBuffer);
        previousPaletteBuffer=previousClipBuffer=previousPaletteCapacity=0;
        outputVersion++;
        restBuffer=weightBuffer=paletteBuffer=paletteCapacity=0;layouts.clear();
        if(paletteMemory!=null){MemoryUtil.memFree(paletteMemory);paletteMemory=null;}LIVE.remove(this);
    }
}
