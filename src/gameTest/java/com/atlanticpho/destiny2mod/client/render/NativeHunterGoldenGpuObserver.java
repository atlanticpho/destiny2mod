package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.opengl.*;

/** Bounded input observation after unchanged real Golden draws. No TF linkage,
 * pose/frame producer, replay, extra raster, screenshot or media advancement. */
public final class NativeHunterGoldenGpuObserver {
    /** The batch owns collection. Null means no capture allocation or GL reads. */
    public static Consumer<JsonObject> sampleProbe;
    private static final int LIMIT=24;
    private static final Gson JSON=new Gson();
    private record Key(int owner,long parent,NativeSkillMeshAssets.View view) {}
    private static final class Selection {final long frame;int parts;Selection(long frame){this.frame=frame;}}
    private record Context(NativeSkillHeldSourceCapture.Held held,long inventory,String source,String phase,float time,
            NativeSolarMcSpace space,Selection selection) {}
    private static final Map<Key,Selection> SELECTED=new LinkedHashMap<>();
    private static final Set<Key> REQUESTED=new LinkedHashSet<>();
    private static Consumer<JsonObject> observedProbe;
    private static Context current;
    private static int samples;
    private NativeHunterGoldenGpuObserver(){}
    public static void reset(){SELECTED.clear();REQUESTED.clear();current=null;samples=0;observedProbe=sampleProbe;}
    /** Register observation eligibility only; no frame, pose or draw is produced.
     * Repeated requests keep the first subsequent eligible actual-draw frame. */
    public static boolean requestObservation(LivingEntity owner,long parent,boolean firstPerson){
        if(sampleProbe==null)return false;
        if(observedProbe!=sampleProbe)reset();
        var mc=Minecraft.getInstance();
        if(owner==null||owner!=mc.player||owner.level()!=mc.level||parent<=0)return false;
        var key=new Key(owner.getId(),parent,firstPerson?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP);
        if(REQUESTED.contains(key))return true;
        if(REQUESTED.size()>=8)return false;
        REQUESTED.add(key);return true;
    }
    static void begin(NativeSkillHeldSourceCapture.Held held,long inventory,String source,String phase,float time,NativeSolarMcSpace space){
        current=null;if(sampleProbe==null)return;
        if(observedProbe!=sampleProbe)reset();
        if(samples>=LIMIT)return;
        var local=Minecraft.getInstance().player;
        if(local==null||local.getId()!=held.ownerId()||local.level()!=held.level()
                ||held.level()!=Minecraft.getInstance().level||held.frame()!=GuardianPoseSockets.frame())return;
        if(held.view()==NativeSkillMeshAssets.View.FP&&!Set.of("fire","iron_sight_fire").contains(phase))return;
        var key=new Key(held.ownerId(),held.cast(),held.view());if(!REQUESTED.contains(key))return;var selected=SELECTED.get(key);
        if(selected==null){selected=new Selection(held.frame());SELECTED.put(key,selected);}
        if(selected.frame!=held.frame()||selected.parts==7)return;
        current=new Context(held,inventory,source,phase,time,space,selected);
    }
    static void end(){current=null;}
    private static int partBit(JsonObject part,String material){
        int index=part.get("part").getAsInt();
        return index==0&&material.equals("80C33417")?1:index==4&&material.equals("80C3341F")?2:index==17&&material.equals("80C33424")?4:0;
    }
    static boolean wanted(JsonObject part,String material){
        if(sampleProbe==null||current==null||samples>=LIMIT)return false;
        int bit=partBit(part,material);return bit!=0&&(current.selection().parts&bit)==0;
    }
    /** Called by the existing successful-draw callback, before any next draw. */
    static void record(NativeSolarSourceAssets assets,JsonObject mesh,JsonObject part,String material,
            NativeSolarMcFrameBindings.Frame frame,NativeSolarOwnedMaterialBindings.BoundStage bound,
            NativeSolarMaterialGl.RasterPipeline pipeline,int expectedVb0,int expectedVb1,int expectedEbo,
            NativeSolarMaterialGl.TextureView expectedSkin,NativeSolarMaterialGl.Framebuffer output){
        if(!wanted(part,material))return;
        var c=current;int bit=partBit(part,material);c.selection().parts|=bit;samples++;
        var held=c.held();var row=new JsonObject();
        row.addProperty("owner",held.ownerId());row.addProperty("parent",held.cast());row.addProperty("cast",held.cast());row.addProperty("inventory",c.inventory());row.addProperty("binding_inventory",held.inventoryHash());
        row.addProperty("view",held.view().name());row.addProperty("frame",held.frame());row.addProperty("source_clip",c.source());row.addProperty("actual_phase",c.phase());
        row.addProperty("actual_palette_source_time",c.time());row.addProperty("actual_held_source_time",held.sourceTime());row.addProperty("actual_action",held.actionKind());
        row.addProperty("part",part.get("part").getAsInt());row.addProperty("material",material);row.addProperty("sample",samples);row.addProperty("limit",LIMIT);
        row.addProperty("screenshot_same_frame_claim",false);row.addProperty("original_draw_unchanged",true);row.addProperty("original_program_relinked",false);
        row.addProperty("TF_enabled",false);row.addProperty("GPU_VS_output_observed",false);row.addProperty("visual_acceptance",false);
        row.add("actual_held_affine",JSON.toJsonTree(held.heldLocalBlocksToWorldRelative().get(new float[16])));
        row.add("actual_held_projection",JSON.toJsonTree(held.projection().get(new float[16])));row.add("actual_world_view",JSON.toJsonTree(held.worldView().get(new float[16])));
        row.add("actual_camera_MC",JSON.toJsonTree(new double[]{held.cameraOrigin().x,held.cameraOrigin().y,held.cameraOrigin().z}));
        row.add("actual_source_clip_from_world",JSON.toJsonTree(frame.camera().sourceClipFromWorld()));row.add("actual_MC_clip_from_source",JSON.toJsonTree(frame.camera().mcClipFromSource()));
        row.add("actual_source_camera",JSON.toJsonTree(frame.camera().cameraSource()));row.add("actual_source_space_origin_MC",JSON.toJsonTree(c.space().positionToMc(net.minecraft.world.phys.Vec3.ZERO)));
        row.addProperty("actual_source_units_per_block",c.space().unitsPerBlock());
        try {
            int program=pipeline.vertex().program();row.addProperty("vertex_program",program);row.addProperty("pipeline",GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING));row.addProperty("current_program",GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM));
            row.addProperty("vertex_wrapper_resource",pipeline.vertex().source().wrapperId());
            row.addProperty("expected_pipeline",pipeline.pipeline());row.addProperty("VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));
            row.addProperty("EBO",GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING));row.addProperty("expected_EBO",expectedEbo);
            row.addProperty("index_type",GL11.GL_UNSIGNED_SHORT);row.addProperty("index_byte_offset",2L*part.get("index_offset").getAsInt());row.addProperty("index_count",part.get("index_count").getAsInt());
            row.addProperty("primitive",part.get("primitive_type").getAsInt());
            row.addProperty("restart_fixed_at_observer",GL11.glIsEnabled(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX));
            row.addProperty("restart_observer_boundary","Existing draw restores restart before this after-draw callback; this is observer-time state, not asserted during-draw state");
            var host=bound.originalConstantBuffers();var driver=new LinkedHashMap<String,float[]>();var comparisons=new JsonObject();
            for(String name:List.of("C_cb1","C_cb12","C_cb0"))if(host.containsKey(name)){
                float[] before=host.get(name),actual=uniforms(program,name,activeRows(program,name));driver.put(name,actual);double error=0;int hostNonfinite=0,driverNonfinite=0,bitMismatches=0,numericLanes=0;
                for(float value:before)if(!Float.isFinite(value))hostNonfinite++;
                for(float value:actual)if(!Float.isFinite(value))driverNonfinite++;
                for(int i=0;i<Math.min(before.length,actual.length);i++){
                    if(Float.floatToRawIntBits(before[i])!=Float.floatToRawIntBits(actual[i]))bitMismatches++;
                    if(Float.isFinite(before[i])&&Float.isFinite(actual[i])){numericLanes++;error=Math.max(error,Math.abs((double)before[i]-actual[i]));}
                }
                var cb=new JsonObject();cb.addProperty("host_floats",before.length);cb.addProperty("driver_floats",actual.length);cb.addProperty("driver_active_rows",actual.length/4);cb.addProperty("uncompared_length_lanes",Math.abs(before.length-actual.length));
                cb.addProperty("nonfinite_host_lanes",hostNonfinite);cb.addProperty("nonfinite_driver_lanes",driverNonfinite);cb.addProperty("common_lane_bit_mismatches",bitMismatches);cb.addProperty("finite_numeric_lanes",numericLanes);cb.addProperty("max_abs_finite_host_driver_error",error);
                cb.addProperty("nonfinite_bit_lanes_alone_are_not_a_failure",true);cb.add("host",values(before));cb.add("driver",values(actual));
                if(hostNonfinite>0||driverNonfinite>0){cb.add("host_u32_bits",bits(before));cb.add("driver_u32_bits",bits(actual));}comparisons.add(name,cb);
            }
            row.add("constant_buffers",comparisons);row.add("VAO_attributes",attributes(program,expectedVb0,expectedVb1));var srv=skin(program);
            if(expectedSkin!=null){srv.addProperty("expected_texture",expectedSkin.texture());srv.addProperty("expected_buffer",expectedSkin.storage().allocation());srv.addProperty("expected_dimension",expectedSkin.dimension());srv.addProperty("expected_scalar_kind",expectedSkin.scalarKind());}
            row.add("skin_SRV",srv);
            var sourcePayloads=sourcePayloads(assets,mesh);
            row.add("actual_GPU_buffer_payloads",bufferPayloads(program,sourcePayloads,srv));
            row.addProperty("GPU_payload_boundary","Synchronous post-draw storage readback may stall; it does not observe GPU VS output or establish cached visibility during the preceding draw.");
            int partIndex=part.get("part").getAsInt();
            if(partIndex==0||partIndex==4)row.add("actual_opaque_normal_band_samples",normalBand(output,partIndex));
            row.add("CPU_source_projection_from_actual_driver_constants",project(sourcePayloads,part,driver));
            row.addProperty("CPU_projection_boundary","Original pinned streams and same actual driver constants; CPU reference is not actual GPU VS output or pixel coverage");
        }catch(Exception error){row.addProperty("observer_error",error.toString());}
        var probe=sampleProbe;if(probe!=null)probe.accept(row);
    }
    private static float[] uniforms(int program,String name,int rows){
        float[] values=new float[rows*4];for(int i=0;i<rows;i++){
            int location=GL20.glGetUniformLocation(program,name+"["+i+"]");if(location<0)throw new IllegalStateException("Actual uniform unavailable: "+name+"["+i+"]");
            float[] value=new float[4];GL20.glGetUniformfv(program,location,value);System.arraycopy(value,0,values,i*4,4);
        }return values;
    }
    private static int activeRows(int program,String name){
        for(int i=0;i<GL20.glGetProgrami(program,GL20.GL_ACTIVE_UNIFORMS);i++){
            IntBuffer size=ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder()).asIntBuffer(),type=ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder()).asIntBuffer();
            String actual=GL20.glGetActiveUniform(program,i,size,type);if(actual.equals(name+"[0]")||actual.equals(name))return size.get(0);
        }throw new IllegalStateException("Actual uniform array unavailable: "+name);
    }
    private static JsonArray values(float[] values){var result=new JsonArray();for(float value:values)if(Float.isFinite(value))result.add(value);else result.add(JsonNull.INSTANCE);return result;}
    private static JsonArray bits(float[] values){var result=new JsonArray();for(float value:values)result.add(String.format(Locale.ROOT,"%08X",Float.floatToRawIntBits(value)));return result;}
    private static JsonArray attributes(int program,int vb0,int vb1){
        var rows=new JsonArray();for(String semantic:List.of("POSITION0","NORMAL0","TANGENT0","TEXCOORD0")){
            int location=GL20.glGetAttribLocation(program,"Attribute_"+semantic);var row=new JsonObject();row.addProperty("semantic",semantic);row.addProperty("location",location);
            row.addProperty("expected_buffer",semantic.equals("TEXCOORD0")?vb1:vb0);
            if(location>=0){for(int property:new int[]{GL20.GL_VERTEX_ATTRIB_ARRAY_ENABLED,GL20.GL_VERTEX_ATTRIB_ARRAY_SIZE,GL20.GL_VERTEX_ATTRIB_ARRAY_TYPE,GL20.GL_VERTEX_ATTRIB_ARRAY_NORMALIZED,GL20.GL_VERTEX_ATTRIB_ARRAY_STRIDE,GL20.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING,GL30.GL_VERTEX_ATTRIB_ARRAY_INTEGER,GL33.GL_VERTEX_ATTRIB_ARRAY_DIVISOR})row.addProperty("0x"+Integer.toHexString(property),GL20.glGetVertexAttribi(location,property));row.addProperty("byte_pointer",GL20.glGetVertexAttribPointer(location,GL20.GL_VERTEX_ATTRIB_ARRAY_POINTER));}rows.add(row);
        }return rows;
    }
    private static JsonObject skin(int program){
        int location=GL20.glGetUniformLocation(program,"C_t1_load");if(location<0)throw new IllegalStateException("Actual Golden skin sampler unavailable");
        int unit=GL20.glGetUniformi(program,location),active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);var row=new JsonObject();row.addProperty("sampler_unit",unit);
        try {GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);row.addProperty("texture",GL11.glGetInteger(GL31.GL_TEXTURE_BINDING_BUFFER));
            row.addProperty("buffer",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL31.GL_TEXTURE_BUFFER_DATA_STORE_BINDING));
            row.addProperty("internal_format",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL11.GL_TEXTURE_INTERNAL_FORMAT));
            row.addProperty("texels",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL11.GL_TEXTURE_WIDTH));
            row.addProperty("view_byte_offset",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL43.GL_TEXTURE_BUFFER_OFFSET));
            row.addProperty("view_byte_size",GL11.glGetTexLevelParameteri(GL31.GL_TEXTURE_BUFFER,0,GL43.GL_TEXTURE_BUFFER_SIZE));
        }finally{GL13.glActiveTexture(active);}return row;
    }
    /** Local to this selected callback; no retained source/model cache or raw dump. */
    private static Map<String,byte[]> sourcePayloads(NativeSolarSourceAssets assets,JsonObject mesh)throws Exception{
        var payloads=new LinkedHashMap<String,byte[]>();
        for(var item:mesh.getAsJsonArray("buffers")){
            var buffer=item.getAsJsonObject();String role=buffer.get("role").getAsString();
            if(Set.of("vertex0","vertex1","indices","single_pass_skinning").contains(role))
                payloads.put(role,assets.modelBufferData(buffer.get("tag").getAsString()).payload());
        }
        return payloads;
    }
    private static JsonArray bufferPayloads(int program,Map<String,byte[]> source,JsonObject skin)throws Exception{
        var rows=new JsonArray();
        for(String role:List.of("vertex0","vertex1","indices","single_pass_skinning")){
            int buffer;
            if(role.equals("indices"))buffer=GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING);
            else if(role.equals("single_pass_skinning"))buffer=skin.get("buffer").getAsInt();
            else{
                int location=GL20.glGetAttribLocation(program,"Attribute_"+(role.equals("vertex0")?"POSITION0":"TEXCOORD0"));
                buffer=location<0?0:GL20.glGetVertexAttribi(location,GL20.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING);
            }
            rows.add(bufferPayload(role,buffer,Objects.requireNonNull(source.get(role),"Actual Golden source role missing: "+role)));
        }
        return rows;
    }
    private static JsonObject bufferPayload(String role,int buffer,byte[] expected)throws Exception{
        var row=new JsonObject();row.addProperty("role",role);row.addProperty("actual_buffer",buffer);
        row.addProperty("expected_bytes",expected.length);row.addProperty("expected_sha256",sha(expected));
        row.addProperty("read_byte_offset",0);row.addProperty("actual_payload_read",false);
        row.add("actual_sha256",JsonNull.INSTANCE);row.add("mismatch_count",JsonNull.INSTANCE);row.add("first_mismatch_offset",JsonNull.INSTANCE);
        if(buffer==0){row.add("actual_storage_bytes",JsonNull.INSTANCE);row.addProperty("not_read_reason","actual_buffer_unbound");return row;}
        int previous=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER);
        try{
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,buffer);
            long size=GL32.glGetBufferParameteri64(GL31.GL_COPY_READ_BUFFER,GL15.GL_BUFFER_SIZE);
            row.addProperty("actual_storage_bytes",size);row.addProperty("size_matches_expected",size==expected.length);
            if(size!=expected.length){row.addProperty("not_read_reason","actual_size_differs_from_exact_expected_length");return row;}
            var bytes=ByteBuffer.allocateDirect(expected.length);
            GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,0,bytes);byte[] actual=new byte[expected.length];bytes.get(actual);
            int mismatches=0,first=-1;for(int i=0;i<expected.length;i++)if(expected[i]!=actual[i]){if(first<0)first=i;mismatches++;}
            row.addProperty("actual_payload_read",true);row.addProperty("actual_sha256",sha(actual));row.addProperty("mismatch_count",mismatches);
            if(first>=0)row.addProperty("first_mismatch_offset",first);
        }finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,previous);}
        return row;
    }
    private static String sha(byte[] bytes)throws Exception{
        return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    /** Nine point observations of the original normal RGB coverage input.
     * Part4 includes part0; transparent17 has no isolated target here. */
    private static JsonObject normalBand(NativeSolarMaterialGl.Framebuffer output,int part){
        var row=new JsonObject();row.addProperty("framebuffer",output.framebuffer());
        row.addProperty("attachment",1);row.addProperty("width",output.originalWidth());row.addProperty("height",output.originalHeight());
        row.addProperty("scope",part==0?"part0_after_original_draw":"cumulative_part0_plus_part4_after_original_draw");
        row.addProperty("coverage_input","composeSurface uses normal.rgb != vec3(0); alpha is recorded without interpreting it as coverage");
        row.addProperty("coordinate_origin","OpenGL framebuffer lower-left; screenshot_top_left_y = height-1-pixel_y");
        row.addProperty("full_frame_readback",false);row.addProperty("coverage_bounds_or_pixel_count_claim",false);
        var points=new JsonArray();row.add("points",points);
        if(output.colors().size()!=3){row.addProperty("not_read_reason","original_three_opaque_attachments_missing");return row;}
        row.addProperty("normal_texture",output.colors().get(1).actualView().texture());
        int oldFbo=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldRead=GL11.glGetInteger(GL11.GL_READ_BUFFER);
        int pack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING),align=GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
        int length=GL11.glGetInteger(GL11.GL_PACK_ROW_LENGTH),skipX=GL11.glGetInteger(GL11.GL_PACK_SKIP_PIXELS),skipY=GL11.glGetInteger(GL11.GL_PACK_SKIP_ROWS);
        int targetRead=oldRead;boolean targetBound=false;
        try{
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,output.framebuffer());targetBound=true;
            targetRead=GL11.glGetInteger(GL11.GL_READ_BUFFER);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT1);
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,4);
            GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,0);
            for(double x:new double[]{.05,.20,.35})for(double y:new double[]{.25,.5,.75}){
                int px=(int)Math.round(x*(output.originalWidth()-1)),py=(int)Math.round(y*(output.originalHeight()-1));float[] rgba=new float[4];
                GL11.glReadPixels(px,py,1,1,GL11.GL_RGBA,GL11.GL_FLOAT,rgba);
                var point=new JsonObject();point.addProperty("normalized_x",x);point.addProperty("normalized_y",y);
                point.addProperty("pixel_x",px);point.addProperty("pixel_y",py);point.addProperty("screenshot_top_left_y",output.originalHeight()-1-py);
                point.add("rgba",values(rgba));point.add("rgba_u32_bits",bits(rgba));boolean finite=true;for(float value:rgba)finite&=Float.isFinite(value);
                point.addProperty("finite",finite);point.addProperty("normal_rgb_nonzero",rgba[0]!=0||rgba[1]!=0||rgba[2]!=0);points.add(point);
            }
        }finally{
            if(targetBound)GL11.glReadBuffer(targetRead);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldFbo);GL11.glReadBuffer(oldRead);
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pack);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,align);
            GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,length);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,skipX);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,skipY);
        }
        return row;
    }
    private static JsonObject project(Map<String,byte[]> source,JsonObject part,Map<String,float[]> driver)throws Exception{
        var vb=ByteBuffer.wrap(Objects.requireNonNull(source.get("vertex0"))).order(ByteOrder.LITTLE_ENDIAN);
        var ib=ByteBuffer.wrap(Objects.requireNonNull(source.get("indices"))).order(ByteOrder.LITTLE_ENDIAN);
        float[] model=driver.get("C_cb1"),view=driver.get("C_cb12");if(model==null||model.length!=128||view==null||view.length!=64)throw new IllegalStateException("Actual Golden32/16 rows required");
        boolean gated=driver.containsKey("C_cb0")&&driver.get("C_cb0")[12]<Float.intBitsToFloat(0x358637bd);
        var unique=new HashSet<Integer>();double[] clipMin={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY},clipMax={-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY};
        double[] ndcMin={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY},ndcMax={-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY,-Double.POSITIVE_INFINITY};int front=0,nonfinite=0,first=part.get("index_offset").getAsInt(),count=part.get("index_count").getAsInt();var bones=new TreeSet<Integer>();
        for(int i=0;i<count;i++){int index=Short.toUnsignedInt(ib.getShort(2*(first+i)));if(index==65535||!unique.add(index))continue;
            int bone=(int)(Math.max(-1,vb.getShort(index*24+6)/32767f)*Float.intBitsToFloat(0x46fffe33));if(bone<0||bone>7)throw new IllegalStateException("Actual source bone outside certified8: "+bone);bones.add(bone);
            float[] position=new float[3],relative=new float[3],clip=new float[4];for(int axis=0;axis<3;axis++)position[axis]=Math.fma(Math.max(-1,vb.getShort(index*24+axis*2)/32767f),model[23],model[20+axis]);
            for(int axis=0;axis<3;axis++){int at=32+bone*12+axis*4;relative[axis]=((model[at]*position[0]+model[at+1]*position[1])+model[at+2]*position[2])+(model[at+3]+view[60+axis]);}
            if(!gated){for(int lane=0;lane<4;lane++)clip[lane]=((view[lane]*relative[0]+view[4+lane]*relative[1])+view[8+lane]*relative[2])+view[56+lane];clip[2]=2*clip[2]-clip[3];}
            boolean finite=true;for(float value:clip)finite&=Float.isFinite(value);if(!finite){nonfinite++;continue;}
            for(int lane=0;lane<4;lane++){clipMin[lane]=Math.min(clipMin[lane],clip[lane]);clipMax[lane]=Math.max(clipMax[lane],clip[lane]);}
            if(clip[3]>0){front++;for(int lane=0;lane<3;lane++){double ndc=clip[lane]/clip[3];ndcMin[lane]=Math.min(ndcMin[lane],ndc);ndcMax[lane]=Math.max(ndcMax[lane],ndc);}}
        }
        var row=new JsonObject();row.addProperty("unique_vertices",unique.size());row.add("bones",JSON.toJsonTree(bones));row.addProperty("source_vertex_gate_early_return",gated);row.addProperty("positive_w_vertices",front);row.addProperty("nonfinite_vertices",nonfinite);
        row.addProperty("clip_convention","effective Golden GL vertex after TextureOriginAdapter: x,+y,2*z-w,w");
        row.addProperty("prior_observer_Y_boundary","Original wrapper -Y is canceled by TextureOriginAdapter; +Y matches the effective vertex program. Prior -Y references require reflection for analysis only.");
        row.add("clip_min",finite(clipMin));row.add("clip_max",finite(clipMax));row.add("positive_w_NDC_min",finite(ndcMin));row.add("positive_w_NDC_max",finite(ndcMax));return row;
    }
    private static JsonArray finite(double[] values){var result=new JsonArray();for(double value:values)if(Double.isFinite(value))result.add(value);else result.add(JsonNull.INSTANCE);return result;}
}
