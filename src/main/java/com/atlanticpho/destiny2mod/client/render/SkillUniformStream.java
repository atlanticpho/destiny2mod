package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Map;
import java.util.regex.Pattern;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Only dual-input particle kernels need a shared parameter stream. All inputs are vec4 banks,
 * so std140 has the exact original 16 byte stride (including packed integers).
 * No allocation, mapping, driver reflection or resource lookup during a bind. */
final class SkillUniformStream implements AutoCloseable {
    private static final int MAX_BLOCK=16384, PAGE=256*1024;
    private static final int TARGET=GL31.GL_UNIFORM_BUFFER;
    private static final Pattern DECL=Pattern.compile("\\buniform vec4 (C_cb[0-9]+)\\[([0-9]+)\\];");
    private static final String LOAD="vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}";
    private static final String LOAD_PAIR="uniform samplerBuffer McSecondSource;\nvec4 sourceLoad_t0(uvec4 address){if(McSecondPacket){if(address.x>=uint(textureSize(McSecondSource)))return C_t0_outOfBounds;return texelFetch(McSecondSource,int(address.x));}"+LOAD.substring(LOAD.indexOf('{')+1);
    private static boolean parallel(String code){
        if(!code.contains("layout(local_size_x=32,local_size_y=1,local_size_z=1)in;")
                ||!code.contains(LOAD)||!code.contains("writeonly buffer OriginalUav_u0")
                ||code.contains("OriginalUav_u1")||code.contains("gl_WorkGroup")||code.contains("gl_Local")
                ||code.contains("imageStore")||code.contains("atomic")||code.contains("barrier")
                ||code.contains("shared ")||code.contains(SkillParticleKernels.SELECT))return false;
        String access="gl_GlobalInvocationID,0u))).xxxx";
        int start=code.indexOf("gl_GlobalInvocationID");
        if(start<0||code.indexOf("sourceLoad_t0(")==code.lastIndexOf("sourceLoad_t0("))return false;
        for(int i=start;i>=0;i=code.indexOf("gl_GlobalInvocationID",i+access.length()))
            if(!code.startsWith(access,i))return false;
        return true;
    }

    // Last lowering, after identical-source grouping and material routing.
    static String lower(String code,String stage,boolean motion){
        // Per-draw UBO updates caused long raster submission tails on the GPU.
        // Leave ordinary vertex, pixel and single-input compute programs intact.
        if(!motion||!stage.equals("Compute")||!parallel(code))return code;
        var matcher=DECL.matcher(code);
        if(!matcher.find())return code;
        int first=matcher.start(),rows=0;
        var fields=new StringBuilder();
        var aliases=new StringBuilder();
        do{
            String bank=matcher.group(1);
            int count=Integer.parseInt(matcher.group(2));
            if(count<=0||count>MAX_BLOCK/16-rows)return code;
            rows+=count;
            fields.append("vec4 ").append(bank).append('[').append(count).append("];\n");
            aliases.append("#define ").append(bank).append(" mcPackets[McSecondPacket?1:0].v_").append(bank).append('\n');
        }while(matcher.find());
        var body=matcher.replaceAll("");
        String header="layout(std140,binding=0) uniform McBankCompute {\n";
        if(rows>=MAX_BLOCK/32)return code;
        String block="struct McMotionPacket {\n"+fields.toString().replace("vec4 C_cb","vec4 v_C_cb")+"};\n"+header+"uvec4 mcSplit;\nMcMotionPacket mcPackets[2];\n};\n"
                    +"#define McSecondPacket (gl_GlobalInvocationID.x>=mcSplit.x)\n"
                    +"#define McLocalId uvec3(gl_GlobalInvocationID.x-(McSecondPacket?mcSplit.x:0u),0u,0u)\n"+aliases;
        body=body.replace("gl_GlobalInvocationID","McLocalId").replace(LOAD,LOAD_PAIR);
        return body.substring(0,first)+block+body.substring(first);
    }

    record Plan(int slot,int bytes,String[] keys,int[] starts,int[] lengths,int second) {
        static Plan reflect(int id,String stage,String prefix,Iterable<String> banks){
            int index=GL31.glGetUniformBlockIndex(id,"McBank"+stage);
            if(index<0)return null;
            int size=GL31.glGetActiveUniformBlocki(id,index,GL31.GL_UNIFORM_BLOCK_DATA_SIZE);
            int second=stage.equals("Compute")?GL20.glGetUniformLocation(id,"McSecondSource"):-1;
            if(size<=0||size>MAX_BLOCK||size%16!=0)throw new IllegalStateException("Invalid skill parameter range");
            int n=0;
            for(String key:banks)n++;
            String[] keys=new String[n];int[] starts=new int[n],lengths=new int[n];
            int i=0;
            for(String key:banks){
                String name=(second<0?prefix:"mcPackets[0].v_")+key+"[0]";
                int member=GL31.glGetUniformIndices(id,name);
                if(member<0)throw new IllegalStateException("Missing parameter bank "+stage+" "+name);
                int offset=GL31.glGetActiveUniformsi(id,member,GL31.GL_UNIFORM_OFFSET);
                int length=GL31.glGetActiveUniformsi(id,member,GL31.GL_UNIFORM_SIZE)*4;
                if(offset<0||offset%16!=0||length<=0||offset+length*4>(second<0?size:16+(size-16)/2))
                    throw new IllegalStateException("Invalid std140 layout "+name);
                keys[i]=key;starts[i]=offset/4;lengths[i++]=length;
            }
            return new Plan(0,size,keys,starts,lengths,second);
        }
        void pack(FloatBuffer out,int base,Map<String,float[]> rows){
            for(int i=0;i<keys.length;i++){
                float[] bank=rows.get(keys[i]);
                // Material routes may use only a prefix of the physical array.
                // Static index proof in SkillParticleKernels covers this case.
                if(bank==null||bank.length>lengths[i])throw new IllegalArgumentException("Invalid parameter bank "+keys[i]);
                out.put(base+starts[i],bank,0,bank.length);
            }
        }
    }
    // GL 4.4 coherent pages avoid a buffer transfer between every draw and
    // dispatch. GL 4.3 and a full in-flight ring use the same orphan stream.
    private static final int RING=4;
    private static final int FLAGS=GL30.GL_MAP_WRITE_BIT|GL44.GL_MAP_PERSISTENT_BIT|GL44.GL_MAP_COHERENT_BIT;
    private final int alignment;
    private final boolean coherent;
    private int page,mapped,end,active,next;
    private final long[] fences=new long[RING];
    private ByteBuffer memory;
    private FloatBuffer mappedRows;
    private ByteBuffer staging;
    private FloatBuffer rows;
    SkillUniformStream(){
        alignment=GL11.glGetInteger(GL31.GL_UNIFORM_BUFFER_OFFSET_ALIGNMENT);
        coherent=GL.getCapabilities().OpenGL44||GL.getCapabilities().GL_ARB_buffer_storage;
    }
    void prepare(){
        if(page!=0)return;
        int previous=GL11.glGetInteger(GL31.GL_UNIFORM_BUFFER_BINDING);
        try{
            page=GL15.glGenBuffers();
            if(coherent)mapped=GL15.glGenBuffers();
            GL15.glBindBuffer(TARGET,page);
            GL15.glBufferData(TARGET,PAGE,GL15.GL_STREAM_DRAW);
            if(coherent){
                GL15.glBindBuffer(TARGET,mapped);
                GL44.glBufferStorage(TARGET,PAGE*RING,FLAGS);
                memory=GL30.glMapBufferRange(TARGET,0,PAGE*RING,FLAGS);
                if(memory==null)throw new IllegalStateException("Cannot map skill parameters");
                mappedRows=memory.order(ByteOrder.nativeOrder()).asFloatBuffer();
            }
            active=coherent?0:-1;
            next=1;
            staging=MemoryUtil.memCalloc(MAX_BLOCK).order(ByteOrder.nativeOrder());
            rows=staging.asFloatBuffer();
        }catch(RuntimeException|Error failure){
            close();
            throw failure;
        }finally{GL15.glBindBuffer(TARGET,previous);}
    }
    private void advance(){
        // Fence once per page, never per draw. A busy page stays untouched.
        // A separate orphanable buffer absorbs bursts without waiting.
        if(coherent){
            int used=active;
            if(used>=0){
                long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);
                if(fence==0)throw new IllegalStateException("Skill uniform fence");
                fences[used]=fence;
            }
            int candidate=next;
            long fence=fences[candidate];
            int status=fence==0?GL32.GL_ALREADY_SIGNALED:GL32.glClientWaitSync(fence,0,0L);
            if(status==GL32.GL_WAIT_FAILED)throw new IllegalStateException("Skill uniform fence query");
            if(status!=GL32.GL_TIMEOUT_EXPIRED){
                if(fence!=0)GL32.glDeleteSync(fence);
                fences[candidate]=0;
                active=candidate;
                next=(candidate+1)%RING;
                return;
            }
        }
        active=-1;
        GL15.glBindBuffer(TARGET,page);
        GL15.glBufferData(TARGET,PAGE,GL15.GL_STREAM_DRAW);
    }
    void bind(Plan plan,Map<String,float[]> first,Map<String,float[]> other,int firstGroups){
        int slot=plan.slot(),cursor=end,length=plan.bytes();
        if(cursor>PAGE-length){
            advance();
            cursor=0;
        }
        boolean direct=active>=0;
        int offset=direct?active*PAGE+cursor:0;
        var data=direct?memory:staging;
        var target=direct?mappedRows:rows;
        plan.pack(target,offset/4,first);
        if(plan.second()>=0){
            // No padding invocations between spans. The second X starts
            // again at zero and each original count gate masks its own tail.
            if(other!=null)plan.pack(target,offset/4+(length-16)/8,other);
            data.putInt(offset,other==null?-1:firstGroups*32);
            if(other==null)length=16+(length-16)/2;
        }
        if(!direct){
            GL15.glBindBuffer(TARGET,page);
            staging.limit(length);
            GL15.glBufferSubData(TARGET,cursor,staging);
        }
        GL30.glBindBufferRange(TARGET,slot,direct?mapped:page,direct?offset:cursor,plan.bytes());
        end=cursor+((plan.bytes()+alignment-1)/alignment)*alignment;
    }
    public void close(){
        for(int i=0;i<RING;i++)if(fences[i]!=0){
            GL32.glDeleteSync(fences[i]);
            fences[i]=0;
        }
        memory=null;
        mappedRows=null;
        // Deleting a buffer also releases its persistent mapping.
        GL15.glDeleteBuffers(mapped);
        GL15.glDeleteBuffers(page);
        if(staging!=null)MemoryUtil.memFree(staging);
        mapped=page=end=0;
        staging=null;rows=null;
    }
}
