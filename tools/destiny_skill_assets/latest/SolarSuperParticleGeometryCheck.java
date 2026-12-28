package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.*;

/** Tool-only source geometry/ABI checks. This constructs no GL device and
 * executes neither original GPU prepare nor raster output. */
public final class SolarSuperParticleGeometryCheck {
    // Historical layouts are used exclusively by legacyRegressions.
    enum SegmentLayout implements NativeSolarGrenadeSourceGeometry.SegmentFields {
        SOURCE_80C356FB(2, 6, 4, 8, 3, -1),
        SOURCE_80C35709(4, 9, 12, 16, 11, 20),
        SOURCE_80C3571B(4, 8, 8, 12, 7, 20),
        SOURCE_80C33EBE(2, 7, 8, 12, 7, -1),
        SOURCE_80C35D7C(2, 5, 4, 8, 3, -1),
        SOURCE_80C35D9B(4, 6, 4, 8, 3, 12),
        // D91C44/C34265: geometry2, bank1 eight rows; descriptor6/28/29
        // select scalar8/12/7. Their VS t2 reads differ only in row7 lanes.
        SOURCE_80D91C50(2, 8, 8, 12, 7, -1),
        SOURCE_80C34268(2, 8, 8, 12, 7, -1),
        // Each selected Hunter CPU descriptor6/28/29/37 was reread from
        // its own source+88 table; the seven rows retain separate identities.
        SOURCE_80C33F3C(2, 4, 4, 8, 3, -1),
        SOURCE_80C33F40(2, 4, 4, 8, 3, -1),
        SOURCE_80C33F48(4, 9, 12, 16, 11, 20),
        SOURCE_80C3DCCA(4, 9, 12, 16, 11, 20),
        SOURCE_80C3DCD8(2, 5, 4, 8, 3, -1),
        SOURCE_80C3DCE2(2, 5, 4, 8, 3, -1),
        SOURCE_80C3DCFB(2, 9, 12, 16, 11, -1),
        SOURCE_80C3478A(4, 9, 12, 16, 11, 20),
        SOURCE_80C3D64B(2, 8, 8, 12, 7, -1),
        SOURCE_80C3D64D(2, 8, 8, 12, 7, -1),
        // Each new Maul CPU was independently decoded at descriptors6/28/29/37.
        SOURCE_80C3B3F7(2, 7, 8, 12, 7, -1),
        SOURCE_80C3B404(2, 7, 8, 12, 7, -1),
        SOURCE_80C3B407(2, 5, 4, 8, 3, -1),
        // Golden's own C354C2/C9/DA descriptor6/28/29/37 and record stride.
        SOURCE_80C354C8(4, 10, 16, 20, 15, 28),
        SOURCE_80C354D7(3, 6, 4, 8, 3, 16),
        SOURCE_80C354E0(4, 9, 12, 16, 11, 24),
        // Daybreak: each own CPU descriptor6/28/29/37 and original VS t2 ABI.
        SOURCE_80C35CB9(2, 5, 4, 8, 3, -1),
        SOURCE_80C35CC0(2, 5, 4, 8, 3, -1),
        SOURCE_80C35CD0(4, 5, 4, 8, 3, 12),
        SOURCE_80C35CD7(2, 7, 8, 12, 7, -1),
        SOURCE_80C35CDD(2, 5, 4, 8, 3, -1),
        SOURCE_80C35D13(2, 12, 16, 20, 15, 28);

        final int geometryMode, rows, center, next, distance, angles;
        SegmentLayout(int geometryMode, int rows, int center, int next, int distance, int angles) {
            this.geometryMode=geometryMode; this.rows=rows; this.center=center;
            this.next=next; this.distance=distance; this.angles=angles;
        }
        public int geometryMode(){return geometryMode;}
        public int rows(){return rows;}
        public int center(){return center;}
        public int next(){return next;}
        public int distance(){return distance;}
        public int angles(){return angles;}
        public int scalarStride() { return rows*4; }
        public int byteStride() { return rows*16; }
    }

    static void check(NativeSolarSourceAssets assets,Set<String> inventory)throws Exception {
        legacyRegressions(assets);
        var modes=new TreeMap<Integer,Integer>();var failures=new ArrayList<String>();
        var models=new HashMap<String,String>();for(String parameter:List.of("hunter_blade_fx_geometry","daybreak_fx_geometry"))
            for(var binding:assets.parameter(parameter).getAsJsonObject("particle_models").entrySet())models.put(binding.getKey(),binding.getValue().getAsString());
        int segments=0,endpoints=0,modelCount=0,gpu=0;
        for(String tag:inventory)try{
            var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));var bytes=cpu.originalSource();var raw=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            int mode=Byte.toUnsignedInt(bytes[0x154]),rows=Byte.toUnsignedInt(bytes[0x14C]);modes.merge(mode,1,Integer::sum);
            if(mode!=0&&mode!=1&&mode!=2&&mode!=3&&mode!=4&&mode!=6)throw new IllegalArgumentException("Unprovided source geometry mode"+mode);
            if(rows<=0)throw new IllegalArgumentException("Empty original record stride");
            if(mode!=6&&!cpu.stageEmpty(5))throw new IllegalArgumentException("Unprovided original nonempty stage5");
            boolean isGpu=(raw.getInt(0x44)&0x10)!=0;if(isGpu)gpu++;
            var stage=assets.stage(particle.requireSlot(24),"Vertex");int[] masks;
            if(mode==2||mode==3||mode==4){
                if(isGpu)throw new IllegalArgumentException("GPU strip requires its actual prepare output; not executed by this check");
                var fields=NativeSolarGrenadeSourceGeometry.segmentDescriptor(bytes);
                if(fields.rows()!=rows||fields.geometryMode()!=mode)throw new IllegalArgumentException("Original descriptor layout differs");
                masks=stage.segmentMasks(rows);segments++;
                // Real original topology/count preconditions; no generated
                // record values are substituted for unavailable CPU lanes.
                for(int count:new int[]{0,1,2,5})NativeSolarGrenadeSourceGeometry.sourceStripDraws(fields,bytes,count);
            }else if(mode==6){
                if(isGpu)throw new IllegalArgumentException("GPU endpoint requires actual prepare output");
                endpointDraws(raw);
                for(int descriptor:new int[]{6,29,34,35})if(cpu.descriptorBank(descriptor)==0)
                    throw new IllegalArgumentException("Missing original endpoint descriptor"+descriptor);
                masks=stage.segmentMasks(rows);endpoints++;
            }else {
                int rasterRows=isGpu||cpuPrepare(assets,particle,cpu)?Byte.toUnsignedInt(bytes[0x14D]):rows;if(rasterRows<=0)throw new IllegalArgumentException("Empty source prepare stride");
                masks=signature(stage.abi(),rasterRows);
                if(mode==1){model(assets,Objects.requireNonNull(models.get(tag),"Actual original particle model binding missing"));modelCount++;}
            }
            System.out.println("SOURCE_GEOMETRY_DECLARATION particle="+tag+" cpu="+particle.requireSlot(0)+" mode="+mode+" rows="+rows+" gpu_prepare_not_executed="+isGpu+" masks="+Arrays.toString(masks));
        }catch(Throwable error){failures.add(tag+": "+error);}
        regressions(assets);
        for(String failure:failures)System.out.println("SOURCE_GEOMETRY_FAILURE "+failure);
        System.out.println("SOLAR_SUPER_GEOMETRY_INVENTORY particles="+inventory.size()+" segment_abi="+segments+" endpoint_abi="+endpoints+" model_references="+modelCount+" GPU_prepare_not_executed="+gpu+" failures="+failures.size()+" actual_record_pack=false GL=false client=false visual=false modes="+modes);
        if(!failures.isEmpty())throw new IllegalStateException("Actual source geometry declarations failed: "+failures.size());
    }
    /** The generic replacement also serves previously integrated Solar/Maul
     * segments. Inspect the actual loaded catalog, rather than a new particle
     * allowlist. Existing enum entries are comparison evidence only. */
    private static void legacyRegressions(NativeSolarSourceAssets assets)throws Exception{
        var field=NativeSolarSourceAssets.class.getDeclaredField("particles");field.setAccessible(true);
        var loaded=(Map<?,?>)field.get(assets);var tags=new TreeSet<String>();for(var tag:loaded.keySet())tags.add(tag.toString());
        var old=new HashMap<String,SegmentLayout>();
        for(var layout:SegmentLayout.values())old.put(layout.name().substring("SOURCE_".length()),layout);
        int segments=0,endpoints=0,gpu=0,previous=0;var failures=new ArrayList<String>();
        for(String tag:tags)try{
            var particle=assets.particle(tag);byte[] bytes=assets.cpu(particle.requireSlot(0)).originalSource();
            int mode=Byte.toUnsignedInt(bytes[0x154]);if(mode!=2&&mode!=3&&mode!=4&&mode!=6)continue;
            var raw=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);int rows=Byte.toUnsignedInt(bytes[0x14C]);
            var stage=assets.stage(particle.requireSlot(24),"Vertex");
            if((raw.getInt(0x44)&0x10)!=0){
                // Original C320BD has real GPU4->8 prepare. Its output is
                // neither a CPU descriptor strip nor supplied by this tool.
                int prepared=Byte.toUnsignedInt(bytes[0x14D]);signature(stage.abi(),prepared);gpu++;
                System.out.println("SOURCE_GEOMETRY_SHARED_GPU_BOUNDARY particle="+tag+" mode="+mode+" CPU_rows="+rows+" prepared_rows="+prepared+" GPU_prepare_executed=false");continue;
            }
            int[] masks=stage.segmentMasks(rows);
            if(mode==6){endpointDraws(raw);endpoints++;}
            else{
                var descriptor=NativeSolarGrenadeSourceGeometry.segmentDescriptor(bytes);segments++;
                var prior=old.get(tag);if(prior!=null){
                    if(descriptor.geometryMode()!=prior.geometryMode()||descriptor.rows()!=prior.rows()||descriptor.center()!=prior.center()
                            ||descriptor.next()!=prior.next()||descriptor.distance()!=prior.distance()||mode!=2&&descriptor.angles()!=prior.angles())
                        throw new IllegalArgumentException("Dynamic descriptor differs from previously integrated source layout");
                    if(mode==2&&descriptor.angles()!=prior.angles())System.out.println("SOURCE_GEOMETRY_SHARED_UNUSED_METADATA particle="+tag+" field=angles old="+prior.angles()+" descriptor="+descriptor.angles()+" reason=mode2_has_no_angles_postpass_consumer_original_record_and_VS_lanes_preserved");
                    previous++;
                }
                for(int count:new int[]{0,1,2,5})NativeSolarGrenadeSourceGeometry.sourceStripDraws(descriptor,bytes,count);
            }
            System.out.println("SOURCE_GEOMETRY_SHARED_ABI particle="+tag+" cpu="+particle.requireSlot(0)+" mode="+mode+" rows="+rows+" old_layout="+old.containsKey(tag)+" masks="+Arrays.toString(masks));
        }catch(Throwable error){failures.add(tag+": "+error);}
        for(String prior:old.keySet())if(!tags.contains(prior))failures.add(prior+": previously integrated source particle is not loaded");
        for(String failure:failures)System.out.println("SOURCE_GEOMETRY_SHARED_FAILURE "+failure);
        System.out.println("SOURCE_GEOMETRY_SHARED_REGRESSION loaded_particles="+tags.size()+" CPU_segments="+segments+" CPU_endpoints="+endpoints+" previous_layouts="+previous+" GPU_prepare_not_executed="+gpu+" failures="+failures.size()+" actual_record_pack=false GL=false client=false visual=false");
        if(!failures.isEmpty())throw new IllegalStateException("Previously integrated source geometry regression failed: "+failures.size());
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("Actual resource root required");Path root=Path.of(args[0]);
        ResourceProvider provider=id->{Path file=root.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();};
        legacyRegressions(NativeSolarSourceAssets.read(provider));
    }
    // CPU-born particles can hand their three input rows to a separate five-row GPU prepare.
    private static boolean cpuPrepare(NativeSolarSourceAssets assets,NativeSolarSourceAssets.Particle source,NativeSolarSourceAssets.Cpu cpu){
        return cpu.sourceByte(0x14C)==3&&cpu.sourceByte(0x14D)==5&&assets.hasStage(source.requireSlot(20),"Compute");
    }
    private static void endpointDraws(ByteBuffer program){
        // Mode 6 now draws flat, sliced and paired-slice strips, using the source slice count.
        int strips=program.get(0x155)==0?1:Byte.toUnsignedInt(program.get(0x150));
        if(strips==0||NativeSolarGrenadeSourceGeometry.endpointStripDraws(program,6,3).size()!=2*strips)
            throw new IllegalArgumentException("Unprovided source endpoint policy");
    }
    static void packSample(NativeSolarSourceAssets assets,NativeSolarMcParticleRecords.Updated actual,NativeSolarOriginalMath math){
        var source=actual.collected();byte[] cpu=source.cpuSource().originalSource();int mode=Byte.toUnsignedInt(cpu[0x154]),rows=Byte.toUnsignedInt(cpu[0x14C]);
        var stage=assets.stage(source.source().requireSlot(24),"Vertex");
        var layout=mode==2||mode==3||mode==4?NativeSolarGrenadeSourceGeometry.segmentDescriptor(cpu):null;
        int[] masks=layout!=null||mode==6?stage.segmentMasks(rows):
            cpuPrepare(assets,source.source(),source.cpuSource())?signature(assets.stage(source.source().requireSlot(20),"Vertex").abi(),rows):signature(stage.abi(),rows);
        float[] packed=NativeSolarMcParticleGeometry.packGroup(actual,0,masks,layout,math);
        if(packed.length!=actual.groups().getFirst().records.size()*rows*4)throw new IllegalStateException("Actual source record pack stride differs");
        if(layout!=null){int count=actual.groups().getFirst().records.size();
            var draws=NativeSolarGrenadeSourceGeometry.sourceStripDraws(layout,cpu,count);if(count>1&&draws.isEmpty()||count<=1&&!draws.isEmpty())throw new IllegalStateException("Actual segment sample differs from source draw policy");
            // packGroup now writes the actual byte stream through writeRecords before returning its float view.
            if(packed.length*Float.BYTES!=count*layout.scalarStride()*Float.BYTES)throw new IllegalStateException("Source strip transport bytes differ");
        }
        System.out.println("SOURCE_CPU_GEOMETRY_PACK particle="+source.source().tag()+" mode="+mode+" records="+actual.groups().getFirst().records.size()+" actual_producer_history="+((source.effect().flagsAC&(1<<18))!=0)+" source_lane_guards=true GL=false");
    }
    static int[] signature(JsonObject abi,int rows){int[] masks=new int[rows];for(var element:abi.getAsJsonArray("signature")){
        var input=element.getAsJsonObject();String semantic=input.get("semantic").getAsString(),name=input.get("name").getAsString();
        if(input.get("output").getAsBoolean()||!semantic.startsWith("TEXCOORD")||!abi.getAsJsonObject("inputs").has(name))continue;
        int row=Integer.parseInt(semantic.substring(8));if(row>=rows)throw new IllegalArgumentException("Original VS signature exceeds actual record stride");
        for(char lane:abi.getAsJsonObject("inputs").getAsJsonObject(name).get("mask").getAsString().toCharArray())masks[row]|=1<<"xyzw".indexOf(lane);
    }return masks;}
    static void model(NativeSolarSourceAssets assets,String model)throws Exception{
        var source=assets.model(model);var mesh=source.getAsJsonArray("meshes").get(0).getAsJsonObject();String vertex=null,index=null;
        for(var element:mesh.getAsJsonArray("buffers")){var row=element.getAsJsonObject();if(row.get("role").getAsString().equals("vertex0"))vertex=row.get("tag").getAsString();if(row.get("role").getAsString().equals("indices"))index=row.get("tag").getAsString();}
        if(vertex==null||index==null||assets.modelBufferStride(vertex)!=32)throw new IllegalArgumentException("Unprovided original layout12 model buffers");
        var part=mesh.getAsJsonArray("parts").get(0).getAsJsonObject();if(part.get("primitive_type").getAsInt()!=3)throw new IllegalArgumentException("Unprovided original model primitive type");
        byte[] indices=assets.modelBuffer(index);int count=part.get("index_count").getAsInt();long offset=part.get("index_offset").getAsLong()*2;
        if(count<0||offset<0||offset+count*2L>indices.length||assets.modelBuffer(vertex).length%32!=0)throw new IllegalArgumentException("Original model part exceeds source streams");
        for(String key:List.of("source_model_scale","source_model_translation","source_UV_transform"))if(source.getAsJsonArray(key).size()!=4)throw new IllegalArgumentException("Original model scope row missing");
    }
    private static void regressions(NativeSolarSourceAssets assets){
        var original=assets.stage("80C38AB3","Vertex");var abi=original.abi();var tfx=original.tfx();int[] masks=NativeSolarParticleSegmentAbi.consumedMasks(abi,tfx,6);
        if(!Arrays.equals(masks,new int[]{8,15,0,15,15,7}))throw new IllegalStateException("Actual Blade source segment mask differs: "+Arrays.toString(masks));
        var instructions=abi.getAsJsonArray("original_instructions");boolean changed=false;for(var element:instructions){var row=element.getAsJsonObject();if(row.get("opcode").getAsString().startsWith("ld_indexable(buffer)")){
            row.getAsJsonArray("operands").set(1,new JsonPrimitive("v6.xxxx"));changed=true;break;}}
        if(!changed)throw new IllegalStateException("Actual source t2 regression fixture absent");
        try{NativeSolarParticleSegmentAbi.consumedMasks(abi,tfx,6);throw new IllegalStateException("Dynamic source row was incorrectly accepted");}catch(IllegalArgumentException expected){}
        var noOrigin=tfx.deepCopy();for(var e:new ArrayList<>(noOrigin.getAsJsonObject("outputs").entrySet())){var x=e.getValue().getAsJsonObject().getAsJsonObject("expression");if(x.has("index")&&x.get("index").getAsInt()==76)noOrigin.getAsJsonObject("outputs").remove(e.getKey());}
        try{NativeSolarParticleSegmentAbi.consumedMasks(original.abi(),noOrigin,6);throw new IllegalStateException("Absent real stream origin was incorrectly accepted");}catch(IllegalArgumentException expected){}
        System.out.println("SOURCE_GEOMETRY_ABI_REGRESSION_PASS actual_source=true dynamic_row_rejected=true absent_origin_rejected=true GL=false");
    }
    private SolarSuperParticleGeometryCheck(){}
}
