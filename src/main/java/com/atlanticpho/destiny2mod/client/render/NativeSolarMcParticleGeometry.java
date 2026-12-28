package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.lwjgl.opengl.GL11;

/** Final owned particle records and their original geometry consumers.
 * MC owns the buffer identities. Source14C is the CPU record stride; source14D
 * is the GPU prepared stride and is never substituted for a CPU record.
 * Stage 5 expands geometry 5 and 6 before the record arenas are uploaded.
 */
final class NativeSolarMcParticleGeometry implements AutoCloseable {
    record Part(int groupIndex,NativeSolarMcParticleRenderer.Geometry geometry,
                Map<String,float[]> particleScalars,Map<String,float[]> actualConstantBuffers) {
        // Frame-owned arrays remain read-only until material binding captures
        // the upload. Model-specific CB1 edits copy that one array beforehand.
        Part {particleScalars=Map.copyOf(particleScalars);actualConstantBuffers=Map.copyOf(actualConstantBuffers);}
    }
    /** Stream bytes are borrowed until the next upload on this geometry. */
    record Packed(ByteBuffer stream,List<Part> draws) {
        Packed {stream=stream.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);draws=List.copyOf(draws);}
        @Override public ByteBuffer stream(){return stream.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);}
    }
    private record Mesh(float[] modelRows,NativeSolarMcParticleRenderer.Vertex position,
            NativeSolarMcParticleRenderer.Vertex uv,NativeSolarMcParticleRenderer.Vertex normal,
            int indices,int indexCount,long indexOffset) {}
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarOriginalMath math;
    private final Map<String,Mesh> models=new HashMap<>();
    private final Map<String,NativeSolarGrenadeSourceGeometry.DescriptorSegment> segments=new HashMap<>();
    private record InputRow(String semantic,int row) {}
    /** Immutable layout for a registered particle of this resource generation.
     * Only particle buffers, group spans and descriptor contents vary at draw. */
    private record Layout(String material,int mode,int cpuRows,int rasterRows,boolean gpu,boolean prepared,boolean packArena,
                          float scalar72,float scalar73,List<InputRow> inputs,int[] masks,
                          NativeSolarGrenadeSourceGeometry.DescriptorSegment segment,Mesh mesh) {}
    private final Map<String,Layout> layouts=new HashMap<>();
    // One render-thread scratch area for the generation. Each contiguous
    // run of emitter records borrows disjoint slices until the GL upload.
    private ByteBuffer run;
    void beginRun(int bytes){
        if(run!=null)throw new IllegalStateException("Nested particle upload");
        run=stagingBytes(bytes);
    }
    ByteBuffer completedRun(){
        if(run.hasRemaining())throw new IllegalStateException("Incomplete particle upload");
        return run.flip();
    }
    void endRun(){run=null;}
    private static final ByteBuffer EMPTY=ByteBuffer.allocate(0);
    private ByteBuffer staging;
    private ByteBuffer stagingBytes(int bytes) {
        if(closed)throw new IllegalStateException("Particle geometry closed");
        if(run!=null){
            var slice=run.slice(run.position(),bytes).order(ByteOrder.LITTLE_ENDIAN);
            run.position(run.position()+bytes);
            return slice;
        }
        if(staging==null||staging.capacity()<bytes) {
            int previous=staging==null?0:staging.capacity();
            staging=ByteBuffer.allocateDirect(Math.max(bytes,previous+(previous>>>1)));
        }
        return staging.slice(0,bytes).order(ByteOrder.LITTLE_ENDIAN);
    }
    private final int quadIndices;
    private boolean closed;

    NativeSolarMcParticleGeometry(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                                  NativeSolarOriginalMath math) throws IOException {
        this.assets=Objects.requireNonNull(assets);this.device=Objects.requireNonNull(device);this.math=Objects.requireNonNull(math);
        //MC index transport preserves the original four SV_VertexID corners
        //and two triangle-list primitives. No authored vertex is generated.
        ByteBuffer quad=ByteBuffer.allocateDirect(12).order(ByteOrder.LITTLE_ENDIAN);
        for(int index:new int[]{0,1,2,2,1,3})quad.putShort((short)index);quad.flip();
        quadIndices=device.uploadResourceStorage(quad);
    }

    void prepareRegisteredParticle(String tag)throws IOException {
        var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));
        if("80C338E3".equals(tag))cpuInputs.put(tag,actual->packCpuRows(actual,MAUL_ROWS));
        else if(prepareOwnCpu(particle,cpu))cpuInputs.put(tag,actual->packCpuRows(actual,THREE_ROWS));
        else if((cpu.flags()&0x10)==0&&!particle.requireSlot(20).equals("FFFFFFFF")
                &&assets.hasStage(particle.requireSlot(20),"Compute")){
            // The CPU producer declares its transport and output strides, independently
            // of material naming. The fourth row supplies only the scalar read by CS.
            if(cpu.sourceByte(0x14C)==4&&cpu.sourceByte(0x14D)==10&&cpu.sourceByte(0x154)==0)
                cpuInputs.put(tag,actual->packCpuRows(actual,FOUR_ROWS));
        }
        int geometry=Byte.toUnsignedInt(cpu.sourceByte(0x154));
        if((cpu.flags()&0x10)==0&&(geometry==2||geometry==3||geometry==4))
            segments.computeIfAbsent(particle.requireSlot(0),key->NativeSolarGrenadeSourceGeometry.segmentDescriptor(cpu.originalSource()));
        try{
            layouts.put(tag,prepareLayout(particle,cpu,geometry));
        }catch(IllegalArgumentException invalid){
            throw new IOException("Invalid registered particle layout "+tag,invalid);
        }
    }

    private Layout prepareLayout(NativeSolarSourceAssets.Particle particle,NativeSolarSourceAssets.Cpu cpu,int mode)throws IOException {
        requireGeometryMode(mode);
        if(mode!=5&&mode!=6&&!cpu.stageEmpty(5))
            throw new IllegalArgumentException("A new nonempty stage5 requires its actual geometry consumer");
        var raw=ByteBuffer.wrap(particle.original72()).order(ByteOrder.LITTLE_ENDIAN);
        if(raw.remaining()!=72)throw new IllegalArgumentException("Original particle72 declaration required");
        boolean gpu=(cpu.flags()&0x10)!=0,prepared=cpuInputs.containsKey(particle.tag());
        int cpuRows=Byte.toUnsignedInt(cpu.sourceByte(0x14C));
        int rasterRows=gpu||prepared?Byte.toUnsignedInt(cpu.sourceByte(0x14D)):cpuRows;
        String material=particle.requireSlot(24);
        var vertex=assets.stage(material,"Vertex");
        var inputs=new ArrayList<InputRow>();
        if(mode==0||mode==1||mode==5)for(var input:vertex.vertexInputs()){
            var semantic=input.semantic();
            if(!semantic.startsWith("TEXCOORD"))continue;
            int index=Integer.parseInt(semantic.substring(8));
            if(index<0||index>=rasterRows)throw new IllegalArgumentException("Source VS exceeds actual render stride");
            inputs.add(new InputRow(semantic,index));
        }
        int[] masks;
        if(prepared)masks=new int[cpuRows];
        else if(!gpu&&(mode==2||mode==3||mode==4||mode==6))
            masks=vertex.segmentMasks(cpuRows);
        else masks=consumedMasks(vertex.vertexInputs(),rasterRows);
        var segment=!gpu&&!prepared&&(mode==2||mode==3||mode==4)
                ?Objects.requireNonNull(segments.get(particle.requireSlot(0)),"Registered segment layout required"):null;
        // Prepared attributes already reside in the compute output. Only
        // typed buffer fetches can also consume the CPU arena. GPU strips
        // bind their t2 to that same prepared output. Keep endpoint expansion.
        boolean packArena=!(gpu||prepared)||mode==5||mode==6
                ||(!(gpu&&mode==2)&&(vertex.source().layout().hasLoads()
                    ||assets.stage(material,"Pixel").source().layout().hasLoads()));
        return new Layout(material,mode,cpuRows,rasterRows,gpu,prepared,packArena,raw.getShort(0x10)*.0625f,
                raw.getShort(0x12)*.0625f,List.copyOf(inputs),masks,segment,mode==1?prepareMesh(particle.tag()):null);
    }

    /** The prepared address is the actual prepare output allocation, not an
     * input-arena offset. Each attached group advances it by count*14D*16.
     * Source72/73 come from original particle72 resource+10/+12.212890 copies
     * those shorts to draw descriptor+0E/+14;38E8C0 scales them by1/16.
     */
    @FunctionalInterface private interface CpuInput {ByteBuffer pack(NativeSolarMcParticleRecords.Updated actual);}
    private final Map<String,CpuInput> cpuInputs=new HashMap<>();
    boolean cpuPrepare(NativeSolarMcParticleRecords.Updated actual) {
        return cpuInputs.containsKey(actual.collected().source().tag());
    }
    private boolean prepareOwnCpu(NativeSolarSourceAssets.Particle particle,NativeSolarSourceAssets.Cpu cpu)throws IOException {
        if(!particle.tag().equals("80C347EF"))return false;
        var raw=cpu.originalSource();
        if((cpu.flags()&0x10)!=0||!particle.requireSlot(0).equals("80C347E9")||!particle.requireSlot(20).equals("80C347EC")
                ||!particle.requireSlot(24).equals("80C347ED")||Byte.toUnsignedInt(raw[0x14C])!=3||Byte.toUnsignedInt(raw[0x14D])!=5
                ||Byte.toUnsignedInt(raw[0x154])!=0||ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).getInt(0x44)!=0x10004)
            throw new IOException("Own CPU-birth prepare source selection differs");
        {
            int[] masks=consumedMasks(assets.stage("80C347EC","Vertex").vertexInputs(),3);
            if(!java.util.Arrays.equals(masks,new int[]{15,15,7}))throw new IOException("Actual own prepare input consumers differ");
        }
        return true;
    }
    /** Upload genuine updated CPU rows before executing the unchanged source CS.
     * This is a separate stream from its five generated raster rows. */
    ByteBuffer cpuPrepareInput(NativeSolarMcParticleRecords.Updated actual) {
        var input=cpuInputs.get(actual.collected().source().tag());
        if(input==null||actual.gpuBirth())throw new IllegalArgumentException("Unselected CPU prepare input");
        return input.pack(actual);
    }
    private static final int[] MAUL_ROWS={15,15,15,15,3},THREE_ROWS={15,15,7},FOUR_ROWS={15,15,15,1};
    private ByteBuffer packCpuRows(NativeSolarMcParticleRecords.Updated actual,int[] masks) {
        int count=actual.groups().stream().mapToInt(g->g.records.size()).sum();
        var out=stagingBytes(Math.multiplyExact(count,masks.length*16));
        for(var group:actual.groups())for(var record:group.records){
            var state=record.state;NativeSolarParticleRecordUpdate.finishOriginalRenderRecord(state,false);
            if(actual.collected().cpuSource().descriptorBank(46)==0)originalAbsentSceneProbe(state);
            for(int row=0;row<masks.length;row++)state.putOriginalTransportRow(1,row,masks[row],out);
        }
        return out.flip();
    }
    Packed assemble(NativeSolarMcParticleRecords.Updated actual,String rasterMaterial,
                    int cpuRenderBuffer,long cpuRenderByteOffset,Integer preparedVertexBuffer,
                    long preparedByteOffset,List<Map<String,float[]>> actualGroupScopeBuffers) throws IOException {
        Objects.requireNonNull(actual);Objects.requireNonNull(rasterMaterial);Objects.requireNonNull(actualGroupScopeBuffers);
        if(closed)throw new IllegalStateException("Retired particle geometry transport");
        if(actualGroupScopeBuffers.size()!=actual.groups().size())throw new IllegalArgumentException("Each actual group requires its own source scope buffers");
        if(cpuRenderBuffer<=0||cpuRenderByteOffset<0||preparedByteOffset<0||(cpuRenderByteOffset&15)!=0||(preparedByteOffset&15)!=0)
            throw new IllegalArgumentException("Actual owned stream and source draw scalars required");
        var plan=Objects.requireNonNull(layouts.get(actual.collected().source().tag()),"Unregistered particle");
        var program=actual.collected().cpuSource();
        boolean gpu=actual.gpuBirth(),cpuPrepared=!gpu&&preparedVertexBuffer!=null;
        if(plan.gpu()!=gpu||plan.prepared()!=cpuPrepared||!rasterMaterial.equals(plan.material()))
            throw new IllegalArgumentException("Particle draw differs from registered layout");
        if(gpu&&(preparedVertexBuffer==null||preparedVertexBuffer<=0))throw new IllegalArgumentException("Actual GPU prepare output required");
        int mode=plan.mode(),cpuRows=plan.cpuRows(),rasterRows=plan.rasterRows();
        var inputs=plan.inputs();var masks=plan.masks();var layout=plan.segment();
        float source72=plan.scalar72(),source73=plan.scalar73();
        ByteBuffer stream=null;
        if(plan.packArena()){
            int records=0;
            for(var group:actual.groups())records+=group.records.size();
            stream=stagingBytes(Math.multiplyExact(Math.multiplyExact(records,cpuRows),16));
        }
        List<Part> draws=new ArrayList<>();long cpuOffset=cpuRenderByteOffset,preparedOffset=preparedByteOffset;
        for(int groupIndex=0;groupIndex<actual.groups().size();groupIndex++) {
            var group=actual.groups().get(groupIndex);int count=group.records.size();
            Map<String,float[]> actualScopeBuffers=Objects.requireNonNull(actualGroupScopeBuffers.get(groupIndex),"Actual group source scope buffers missing");
            if(stream!=null)writeRecords(actual,groupIndex,masks,layout,math,cpuPrepared,stream);
            if(count>0) {
                int buffer=preparedVertexBuffer!=null?preparedVertexBuffer:cpuRenderBuffer;long offset=preparedVertexBuffer!=null?preparedOffset:cpuOffset;
                // Original t2 addresses pass through float arithmetic. The
                // modulo-row proof requires exactly represented integers.
                if(Math.addExact(offset/16,Math.multiplyExact((long)count+1,rasterRows))>=(1L<<24))
                    throw new IllegalArgumentException("Original particle float address exceeds its exact integer domain");
                Map<String,float[]> scalars=new LinkedHashMap<>();scalar(scalars,72,source72);scalar(scalars,73,source73);
                scalar(scalars,74,count);scalar(scalars,75,rasterRows);scalar(scalars,76,(float)(offset/16));
                // Geometry 5 (80C36424) uses SV_VertexID & 3 and four instance rows.
                if(mode==0||mode==5)draws.add(new Part(groupIndex,new NativeSolarMcParticleRenderer.Geometry(
                        attributes(inputs,buffer,offset,rasterRows,0),GL11.GL_TRIANGLES,0,6,count,
                        quadIndices,GL11.GL_UNSIGNED_SHORT,0,0),scalars,actualScopeBuffers));
                else if(mode==1) {
                    Mesh mesh=plan.mesh();var vertices=attributes(inputs,buffer,offset,rasterRows,3);
                    vertices.add(mesh.position());vertices.add(mesh.uv());vertices.add(mesh.normal());
                    Map<String,float[]> constants=new HashMap<>(actualScopeBuffers);float[] rigid=Objects.requireNonNull(constants.get("C_cb1"),"Actual source Rigid8 required").clone();
                    if(rigid.length<32)throw new IllegalArgumentException("Original model Rigid8 requires eight actual rows");
                    System.arraycopy(mesh.modelRows(),0,rigid,16,12);constants.put("C_cb1",rigid);
                    draws.add(new Part(groupIndex,new NativeSolarMcParticleRenderer.Geometry(vertices,GL11.GL_TRIANGLES,0,
                            mesh.indexCount(),count,mesh.indices(),GL11.GL_UNSIGNED_SHORT,mesh.indexOffset(),0),scalars,constants));
                } else if(gpu) {
                    // Mode 2 emits a vertex pair per record. 80C391C2 prepares
                    // seven rows for 80C34079, the original charged strips eight.
                    // Scalar 75 and the arena offset both use the program stride.
                    // 80A5B59C uses five CPU rows. 80C364B8 prepares seven
                    // raster rows and 80C364BC still reads a pair per record.
                    if(mode!=2||!(cpuRows==4&&(rasterRows==7||rasterRows==8)||cpuRows==5&&rasterRows==7))
                        throw new IllegalArgumentException("Unadapted GPU strip geometry");
                    if(count>1)draws.add(new Part(groupIndex,new NativeSolarMcParticleRenderer.Geometry(List.of(),GL11.GL_TRIANGLE_STRIP,
                            0,Math.multiplyExact(count,2),1,null,null,0,0),scalars,actualScopeBuffers));
                } else {
                    if(mode==6&&cpuPrepared)throw new IllegalArgumentException("Original endpoint strip requires its CPU source arena");
                    var strips=mode==6
                            ?NativeSolarGrenadeSourceGeometry.endpointStripDraws(program.sourceView(),count,group.geometrySpan)
                            :NativeSolarGrenadeSourceGeometry.sourceStripDraws(layout,program.sourceView(),count);
                    for(var draw:strips){
                        var angular=new LinkedHashMap<>(scalars);
                        if(draw.particle69()!=null)scalar(angular,69,draw.particle69());
                        if(draw.particle70()!=null)scalar(angular,70,draw.particle70());
                        draws.add(new Part(groupIndex,new NativeSolarMcParticleRenderer.Geometry(List.of(),GL11.GL_TRIANGLE_STRIP,
                                draw.firstVertex(),draw.vertexCount(),1,null,null,0,0),angular,actualScopeBuffers));
                    }
                }
            }
            cpuOffset+=Math.multiplyExact(Math.multiplyExact(count,cpuRows),16);
            preparedOffset+=Math.multiplyExact(Math.multiplyExact(count,rasterRows),16);
        }
        return new Packed(stream==null?EMPTY:stream.flip(),draws);
    }

    /** Same final CPU arena used by the real draw path, without GL allocation.
     * Offline checks supply records produced by the actual birth/update code. */
    static float[] packGroup(NativeSolarMcParticleRecords.Updated actual,int groupIndex,int[] masks,
                            NativeSolarGrenadeSourceGeometry.SegmentFields layout,NativeSolarOriginalMath math){
        if(actual.gpuBirth())throw new IllegalArgumentException("CPU packing requires actual CPU records");
        int count=actual.groups().get(groupIndex).records.size();
        int rows=Byte.toUnsignedInt(actual.collected().cpuSource().sourceByte(0x14C));
        var bytes=ByteBuffer.allocate(Math.multiplyExact(count,rows*16)).order(ByteOrder.LITTLE_ENDIAN);
        writeRecords(actual,groupIndex,masks,layout,math,false,bytes);
        float[] result=new float[bytes.flip().remaining()/4];
        bytes.asFloatBuffer().get(result);
        return result;
    }
    @NativeRenderLayout.FrameEntry
    private static void writeRecords(NativeSolarMcParticleRecords.Updated actual,int groupIndex,int[] masks,
                                      NativeSolarGrenadeSourceGeometry.SegmentFields layout,NativeSolarOriginalMath math,
                                      boolean cpuPrepared,ByteBuffer stream){
        var group=actual.groups().get(groupIndex);int count=group.records.size();
        int rows=Byte.toUnsignedInt(actual.collected().cpuSource().sourceByte(0x14C));
        boolean gpu=actual.gpuBirth();
        if(!gpu&&masks.length!=rows)throw new IllegalArgumentException("Actual CPU render stride differs from consumed lanes");
        if(NativeSolarParticleEndpointGeometry.selected(actual.collected()))NativeSolarParticleEndpointGeometry.expand(actual,groupIndex,math);
        boolean join=layout!=null&&(actual.collected().effect().flagsAC&(1<<18))!=0&&count>1;
        boolean distance=layout!=null&&actual.active()&&(actual.state().source.flags44()&(1<<11))==0;
        int[] inputMasks=join?masks.clone():masks;
        // A single history record produces no strip and has no VS reader.
        if(layout!=null&&count<=1)inputMasks=new int[masks.length];
        //76F220 supplies adjacency after the CPU record postpass. Require the
        //other real VS inputs now, and retain its written lanes below.
        if(join)for(int lane=0;lane<3;lane++){
            int scalar=layout.next()+lane;inputMasks[scalar/4]&=~(1<<(scalar%4));
            int center=layout.center()+lane;inputMasks[center/4]|=1<<(center%4);
        }
        if(join&&distance)inputMasks[layout.distance()/4]|=1<<(layout.distance()%4);
        // Only history joins require random access to neighboring records.
        float[] packed=layout==null?null:new float[Math.multiplyExact(Math.multiplyExact(count,rows),4)];
        for(int index=0;index<count;index++){
            var state=group.records.get(index).state;
            if(!cpuPrepared)NativeSolarParticleRecordUpdate.finishOriginalRenderRecord(state,gpu);
            if(!gpu&&!cpuPrepared&&actual.collected().cpuSource().descriptorBank(46)==0)
                originalAbsentSceneProbe(state);
            for(int row=0;row<rows;row++){
                // Actual GPU inputs come from the unchanged source CS.
                if(layout==null)state.putOriginalTransportRow(1,row,gpu?0:inputMasks[row],stream);
                else state.copyOriginalTransportRow(1,row,gpu?0:inputMasks[row],packed,(index*rows+row)*4);
            }
        }
        if(layout!=null){
            packed=NativeSolarGrenadeSourceGeometry.joinHistory(layout,packed,count,
                new NativeSolarGrenadeSourceGeometry.SourceHistoryFlags(join,distance),new NativeSolarGrenadeSourceGeometry.OriginalMath(){
                    @Override public float atan2f(float y,float x){return math.arcTangent2(y,x);}
                    @Override public float lengthXYZ(float x,float y,float z){return length(x,y,z,math);}
                });
            if(join){
                float[] next=new float[3];
                for(int index=0;index<count;index++){
                    int record=index*layout.scalarStride();
                    System.arraycopy(packed,record+layout.next(),next,0,3);
                    var state=group.records.get(index).state;
                    state.originalDescriptorComponents(28,next,3);
                    if(distance&&index==count-1){
                        next[0]=packed[record+layout.distance()];
                        state.originalDescriptorComponents(29,next,1);
                    }
                }
            }
            for(float value:packed)stream.putFloat(value);
        }
    }

    /** MC has no original probe-atlas queue.18F8AC0's unavailable/full result
     * isFFFF;770933 skips UV conversion and770964 writes source(1,1).
     * This is the original absent scene provider branch, not a zero fallback.
     */
    static void requireGeometryMode(int mode){
        if(mode!=0&&mode!=1&&mode!=2&&mode!=3&&mode!=4&&mode!=5&&mode!=6)throw new IllegalArgumentException("Unowned particle geometry: "+mode);
    }
    private static void originalAbsentSceneProbe(NativeSolarParticleCpu.State state) {
        state.originalDescriptorComponents(46,new float[]{65535.0f},1);
        if(!state.originalDescriptorPresent(39))throw new IllegalArgumentException("Source probe output descriptor39 required");
        state.originalDescriptorComponents(39,new float[]{1.0f,1.0f},2);
    }
    private Mesh prepareMesh(String particle) throws IOException {
        String model=Objects.requireNonNull(assets.registeredParticleModels().get(particle),"Owned geometry1 original model missing");
        Mesh previous=models.get(model);if(previous!=null)return previous;
        JsonObject source=assets.model(model),mesh=source.getAsJsonArray("meshes").get(0).getAsJsonObject();
        String vertex=null,index=null;
        for(var entry:mesh.getAsJsonArray("buffers")){var row=entry.getAsJsonObject();if(row.get("role").getAsString().equals("vertex0"))vertex=row.get("tag").getAsString();if(row.get("role").getAsString().equals("indices"))index=row.get("tag").getAsString();}
        if(vertex==null||index==null||assets.modelBufferStride(vertex)!=32)throw new IllegalArgumentException("Original geometry1 layout12 buffers required");
        //38D010/38EB42 consume the first original mesh/part, not both the
        //deferred stage0 and its duplicate stage3 model declarations.
        var part=mesh.getAsJsonArray("parts").get(0).getAsJsonObject();
        if(part.get("primitive_type").getAsInt()!=3)throw new IllegalArgumentException("New original geometry1 topology");
        int indexBytes=assets.modelBufferBytes(index);
        int vb=assets.uploadModelBuffer(device,vertex),ib=assets.uploadModelBuffer(device,index),count=part.get("index_count").getAsInt();long offset=part.get("index_offset").getAsLong()*2;
        if(offset+count*2L>indexBytes)throw new IllegalArgumentException("Original geometry1 part exceeds its index stream");
        float[] rows=new float[12];
        putRow(rows,0,source.getAsJsonArray("source_model_scale"));
        putRow(rows,1,source.getAsJsonArray("source_model_translation"));
        putRow(rows,2,source.getAsJsonArray("source_UV_transform"));
        Mesh result=new Mesh(rows,
                new NativeSolarMcParticleRenderer.Vertex("POSITION0",vb,3,GL11.GL_FLOAT,false,32,0,0,false),
                new NativeSolarMcParticleRenderer.Vertex("POSITION1",vb,2,GL11.GL_FLOAT,false,32,12,0,false),
                new NativeSolarMcParticleRenderer.Vertex("POSITION2",vb,3,GL11.GL_FLOAT,false,32,20,0,false),
                ib,count,offset);models.put(model,result);return result;
    }
    //The shared MC allocator uses aligned capacities. Authored payload length,
    //index count and vertex stride remain exact; alignment adds no draw data.
    private static long storageCapacity(int bytes){return Math.max(16L,(bytes+15L)&~15L);}
    private static List<NativeSolarMcParticleRenderer.Vertex> attributes(List<InputRow> inputs,int buffer,long offset,int rows,int extra) {
        List<NativeSolarMcParticleRenderer.Vertex> result=new ArrayList<>(inputs.size()+extra);
        for(var input:inputs)
            result.add(new NativeSolarMcParticleRenderer.Vertex(input.semantic(),buffer,4,GL11.GL_FLOAT,false,rows*16,offset+input.row()*16L,1,false));
        return result;
    }
    private static int[] consumedMasks(List<NativeSolarSourceAssets.VertexInput> inputs,int rows) {
        int[] masks=new int[rows];
        for(var input:inputs){
            String semantic=input.semantic();
            if(!semantic.startsWith("TEXCOORD"))continue;
            int index=Integer.parseInt(semantic.substring(8));if(index>=rows)throw new IllegalArgumentException("Source VS consumes unavailable "+semantic+"; actual row stride="+rows);
            String lanes=input.mask();
            for(int i=0;i<lanes.length();i++)masks[index]|=1<<"xyzw".indexOf(lanes.charAt(i));
        }return masks;
    }
    private static float length(float x,float y,float z,NativeSolarOriginalMath math){float square=(y*y+x*x)+z*z,estimate=math.reciprocalSqrtEstimate(square);float correction=(estimate*estimate)*(0.5f*square),inverse=(0.5f-correction)*estimate+estimate;if(Float.isNaN(inverse))inverse=estimate;return inverse==Float.POSITIVE_INFINITY?0.0f:inverse*square;}
    private static void scalar(Map<String,float[]> target,int index,float value){target.put("27:"+index+":float",new float[]{value,value,value,value});}
    private static void putRow(float[] target,int index,com.google.gson.JsonArray source){if(source.size()!=4)throw new IllegalArgumentException("Original model row must contain four lanes");for(int lane=0;lane<4;lane++)target[index*4+lane]=source.get(lane).getAsFloat();}
    @Override public void close(){if(closed)return;closed=true;staging=null;device.releaseMcStorage(quadIndices,null);models.clear();layouts.clear();segments.clear();cpuInputs.clear();}
}
