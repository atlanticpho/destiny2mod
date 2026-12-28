package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.*;

/** Passive, bounded witnesses for Staff base stage0 and the distinct W7/8/12
 * source layers. No draw replay, source evaluation, pose sampling or camera
 * changes. Pixel reads use PBOs and zero-timeout fence polling. GBuffer and
 * encoded distortion attachments never receive scene-RGB interpretation. */
public final class ArcStaffSurfacePixelObserver {
    public static final String BASE_FEATURE="arc_staff_original_base_stage0_GBuffer";
    public static final String LAYERS_FEATURE="arc_staff_native_Work7_Work8_distortion_Work12";
    private static final String BASE_MATERIAL="80C33607";
    private static final Map<String,String> WRAPPERS=Map.of(
        "80C33607_vertex","fe20d3a7fcd25f7bcb2db1e7b159caf43a80d3114aa29d546f0a9d5c4726c783",
        "80C33607_pixel","87e4cea3d9030cef449222ccbe56784853bc9469375bc185a13fbdc820086631",
        "80C33639_vertex","5a0ce5c0e24d3d82d63ab8e213c252fc2c4fd82291e32d5d9a658b8935cf8124",
        "80C33639_pixel","77ac7ad7991c7c3bd4d068c7e1241199625f3eaafc7ceb29fa3e9b82d04ab3f7",
        "80C3364C_vertex","9a57e22c8101af47ca5088f6d6d97c7354e449e29376915efe53b5fbca0bbbc2",
        "80C3364C_pixel","7456ad66daac8f7784980433d789fe2a1e49ce333f6e5332eaf49b12f4180b71");
    private record Skin(long cast,long frame,List<Map<String,Object>> rows){}
    private record Producer(int work,long cast,int owner,long frame,Object geometry,Object effect,Map<String,Object> facts){}
    private record Context(String key,String material,int work,long cast,long frame,int width,int height,int expectedFbo,
            Object geometry,Map<String,Object> facts){}
    private record Sample(Context context,int fbo,int x,int y,int width,int height,int[] before,int[] after,
            Map<String,Object> call,long createdNanos){}
    private record Pending(Sample sample,long fence,long frame){}
    private static final Map<Object,Producer> PRODUCERS=new IdentityHashMap<>();
    private static final Map<Long,Skin> SKIN=new LinkedHashMap<>();
    private static final Map<String,Integer> ATTEMPTS=new LinkedHashMap<>(),GATED=new LinkedHashMap<>();
    private static final Set<String> PUBLICATION_ATTEMPTS=new HashSet<>(),POSITIVE=new LinkedHashSet<>();
    private static final List<Map<String,Object>> ROWS=new ArrayList<>(),CPU_FACTS=new ArrayList<>(),CLEANUP=new ArrayList<>();
    private static final List<Pending> PENDING=new ArrayList<>();
    private static final Map<String,String> FAILURES=new LinkedHashMap<>();
    private static long paidParent,paidIdentity,producerFrame=Long.MIN_VALUE,lastCleanupTick=Long.MIN_VALUE;
    private static boolean running,expected,cleaned;private static int cleanupTicks;
    private static Object held;private static Context modelContext,particleContext;private static Map<String,Object> heldFacts;
    private static final int MAX_SIDE=512,MAX_PENDING=4,MAX_BASE=2,MAX_LAYER=4;
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.arcNativePixelChecks");}
    private static Object call(Object o,String name)throws ReflectiveOperationException{var m=o.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}
    private static Object field(Object o,String name)throws ReflectiveOperationException{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static Object stat(String type,String name)throws ReflectiveOperationException{var f=Class.forName("com.atlanticpho.destiny2mod.client.render."+type).getDeclaredField(name);f.setAccessible(true);return f.get(null);}
    private static long number(Object x){return ((Number)x).longValue();}
    private static long number(Map<String,Object> m,String key){return m.get(key)instanceof Number n?n.longValue():Long.MIN_VALUE;}
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static String feature(String key){return key.equals("base")?BASE_FEATURE:LAYERS_FEATURE;}
    private static void fail(String key,Throwable e){FAILURES.putIfAbsent(feature(key),e.toString());}
    public static void beginRun(){
        require(PENDING.isEmpty(),"A previous passive Staff PBO observation has not drained");
        PRODUCERS.clear();SKIN.clear();ATTEMPTS.clear();GATED.clear();PUBLICATION_ATTEMPTS.clear();POSITIVE.clear();ROWS.clear();CPU_FACTS.clear();CLEANUP.clear();FAILURES.clear();
        held=null;heldFacts=null;modelContext=particleContext=null;paidParent=paidIdentity=0;producerFrame=lastCleanupTick=Long.MIN_VALUE;cleanupTicks=0;running=enabled();expected=cleaned=false;
    }
    public static void paid(long identity){if(!running)return;try{require(GuardianActionIdentity.valid(identity),"Invalid authoritative Staff paid identity");paidIdentity=identity;paidParent=GuardianActionIdentity.cast(identity);}catch(Throwable e){fail("base",e);fail("layers",e);}}
    public static void expect(Map<String,Object> receipt){if(!running)return;expected=true;if(number(receipt,"paid_F_identity")!=paidIdentity){var e=new IllegalStateException("Different authoritative Staff segment receipt");fail("base",e);fail("layers",e);}}
    public static void skin(String kind,Map<String,Object> source,int clip){
        if(!running||paidParent==0||!GuardianPoseSockets.worldPass()||!Set.of("arc_staff_standing","arc_staff_attack").contains(kind))return;
        long cast=kind.equals("arc_staff_attack")?GuardianActionIdentity.cast(number(source,"identity")):number(source,"cast");
        long declared=number(source,kind.equals("arc_staff_attack")?"actual_completed_clip_identity":"completed_clip_identity");
        if(cast!=paidParent||declared!=clip)return;long frame=GuardianPoseSockets.frame();
        var prior=SKIN.get(frame);var rows=new ArrayList<Map<String,Object>>(prior==null?List.of():prior.rows());
        rows.add(Map.of("kind",kind,"actual_clip_identity",clip,"source",new LinkedHashMap<>(source)));
        SKIN.put(frame,new Skin(cast,frame,List.copyOf(rows)));SKIN.keySet().removeIf(f->f<frame-2);poll();
    }
    /** Reads completed producer state only: no snapshot(), collect(), current(),
     * paidCast(), or other state-producing helper is invoked. */
    private static Map<String,Object> joined(AbstractClientPlayer p,long frame)throws ReflectiveOperationException{
        if(p==null||!p.isAlive()||p.isRemoved()||p.isInvisible()||p.isSpectator()||!SuperClient.active(p)||SuperClient.selection(p)!=2
                ||Minecraft.getInstance().options.getCameraType().isFirstPerson())return null;
        var body=SKIN.get(frame);if(body==null||body.cast()!=paidParent)return null;
        var captures=(Map<?,?>)stat("NativeSkillHeldSourceCapture","CURRENT");Object d=null;
        for(var candidate:captures.values())if(number(call(candidate,"ownerId"))==p.getId()
            &&number(call(candidate,"inventoryHash"))==3769507633L&&number(call(candidate,"cast"))==paidParent
            &&number(call(candidate,"frame"))==frame&&call(candidate,"level")==p.level()){d=candidate;break;}
        if(d==null)return null;
        long accepted=GuardianActionClient.actionInstance(p);if(GuardianActionIdentity.cast(accepted)!=paidParent)return null;
        var mesh=(Matrix4f)call(d,"heldLocalBlocksToWorldRelative");require(mesh.isFinite(),"Nonfinite actual Staff mesh matrix");
        var out=new LinkedHashMap<String,Object>();out.put("owner",p.getId());out.put("paid_F_identity",paidIdentity);out.put("paid_parent",paidParent);out.put("accepted_identity",accepted);
        out.put("actual_held_capture_frame",frame);out.put("capture_is_draw_evidence",false);out.put("actual_held_capture_matrix",mesh.get(new float[16]));
        out.put("actual_held_capture_object_identity",System.identityHashCode(d));out.put("same_frame_original_skin",body.rows());out.put("normal_third_person",true);
        out.put("native_actor_lifecycle_verified",false);out.put("MC_paid_parent_adapter",true);return out;
    }
    public static void heldBegin(Object actualHeld,boolean transparent){
        held=null;heldFacts=null;modelContext=null;poll();if(!running||paidParent==0||transparent)return;
        try{if(number(call(actualHeld,"inventoryHash"))!=3769507633L||number(call(actualHeld,"cast"))!=paidParent||number(call(actualHeld,"frame"))!=GuardianPoseSockets.frame())return;
            var p=Minecraft.getInstance().player;var facts=joined(p,GuardianPoseSockets.frame());if(facts==null||number(call(actualHeld,"ownerId"))!=p.getId())return;
            var actual=(Matrix4f)call(actualHeld,"heldLocalBlocksToWorldRelative");require(actual.equals(new Matrix4f().set((float[])facts.get("actual_held_capture_matrix")),0.000001f),"Base held matrix differs from same-frame shared capture");
            var map=(Map<?,?>)stat("NativeSkillHeldSourceCapture","CURRENT");require(map.containsValue(actualHeld),"Base renderer did not receive its actual captured held record");
            facts.put("actual_held_record_identity",System.identityHashCode(actualHeld));facts.put("same_final_gray_mesh_matrix",true);held=actualHeld;heldFacts=facts;
        }catch(Throwable e){fail("base",e);}
    }
    public static void heldEnd(){held=null;heldFacts=null;modelContext=null;}
    public static void modelBegin(Object renderer,String tag,Object shared,Object targets,boolean transparent,float[] matrix,boolean firstPerson){
        modelContext=null;if(held==null||transparent||firstPerson||!tag.equals("80C33608"))return;
        try{require(matrix!=null&&matrix.length==16,"Actual raw Staff sourceModel affine missing");for(float v:matrix)require(Float.isFinite(v),"Nonfinite actual sourceModel affine");
            var facts=new LinkedHashMap<>(heldFacts);facts.put("actual_source_model","80C33608");facts.put("actual_source_model_matrix",matrix.clone());facts.put("source_material",BASE_MATERIAL);
            facts.put("source_part",0);facts.put("source_stage",0);facts.put("actual_sourceModel_scope",true);
            // The original model's decoded center and the already captured
            // shared source camera select the observation region. No source
            // pose, model draw, frame capture or camera update is requested.
            var cached=((Map<?,?>)field(renderer,"models")).get(tag);if(cached==null)return;
            var source=(com.google.gson.JsonObject)call(cached,"source");
            var translation=source.getAsJsonArray("source_model_translation");
            require(translation!=null&&translation.size()==4,"Actual decoded Staff model center missing");
            float[] center={translation.get(0).getAsFloat(),translation.get(1).getAsFloat(),translation.get(2).getAsFloat(),1};
            Object camera=call(call(shared,"values"),"camera");float[] clipFromSource=(float[])call(camera,"mcClipFromSource");
            require(clipFromSource.length==16,"Actual shared source camera matrix missing");
            var clip=new Vector4f(center[0],center[1],center[2],1).mul(new Matrix4f().set(matrix)).mul(new Matrix4f().set(clipFromSource));
            if(!clip.isFinite()||clip.w<=0)return;
            int width=(int)number(call(targets,"width")),height=(int)number(call(targets,"height"));
            float[] pixel={(clip.x/clip.w*.5f+.5f)*width,(clip.y/clip.w*.5f+.5f)*height};
            if(!Float.isFinite(pixel[0])||!Float.isFinite(pixel[1]))return;
            facts.put("actual_decoded_model_center",center);facts.put("actual_shared_mcClipFromSource",clipFromSource.clone());
            facts.put("actual_model_center_clip",new float[]{clip.x,clip.y,clip.z,clip.w});facts.put("actual_model_center_pixel",pixel);
            facts.put("ROI_projection","Already captured shared source camera * actual sourceModel affine * original decoded model center; GL bottom-left pixel coordinates");
            modelContext=new Context("base",BASE_MATERIAL,-1,paidParent,GuardianPoseSockets.frame(),(int)number(call(targets,"width")),(int)number(call(targets,"height")),0,null,facts);
        }catch(Throwable e){fail("base",e);}
    }
    public static void modelEnd(int submitted){if(modelContext!=null)modelContext.facts().put("sourceModel_returned_submitted_passes",submitted);modelContext=null;}
    public static void produced(Object work,List<?> rasters){
        if(!running||paidParent==0)return;try{
            long frame=GuardianPoseSockets.frame();if(producerFrame!=frame){PRODUCERS.clear();producerFrame=frame;}
            var cast=call(call(work,"view"),"cast");if(!cast.getClass().getName().equals("com.atlanticpho.destiny2mod.client.render.NativeArcStaffEnergyPresentation$Cast"))return;
            var identity=call(cast,"identity");if(number(call(identity,"cast"))!=paidParent)return;
            var updated=call(work,"frame");var collected=call(updated,"collected");var effect=call(collected,"effect");var source=call(collected,"source");var cpuSource=call(collected,"cpuSource");
            int index=-1;Object request=null;var entries=(Map<?,?>)field(field(cast,"batch"),"entries");
            for(Object entry:entries.values())if(field(entry,"effect")==effect){request=field(entry,"request");index=(int)number(call(request,"workIndex"));break;}
            if(index!=7&&index!=8&&index!=12)return;
            String particle=index==12?"80C3364D":"80C3363A",cpu=index==12?"80C33647":"80C33635",material=index==12?"80C3364C":"80C33639";
            require(particle.equals(call(source,"tag")),"Wrong actual Staff Work particle");var slot=source.getClass().getDeclaredMethod("requireSlot",int.class);slot.setAccessible(true);
            require(cpu.equals(slot.invoke(source,0))&&material.equals(slot.invoke(source,24)),"Wrong actual Staff CPU/material dependency chain");
            byte[] bytes=(byte[])call(cpuSource,"originalSource");int geometry=index==12?0:2,category=index==12?7:8;
            require(Byte.toUnsignedInt(bytes[0x154])==geometry&&Byte.toUnsignedInt(bytes[0x14E])==category,"Different original Staff particle geometry/category");
            var definition=call(request,"definition");require((int)number(call(definition,"sequence"))==0x80C3A431,"Different actual Staff parent sequence");
            var detail=new LinkedHashMap<String,Object>();detail.put("work",index);detail.put("sequence","80C3A431");detail.put("particle",particle);detail.put("CPU",cpu);detail.put("material",material);
            detail.put("actual_effect_identity",System.identityHashCode(effect));detail.put("actual_request_identity",System.identityHashCode(request));detail.put("actual_CPU_record_count",call(work,"recordCount"));
            detail.put("actual_CPU_group_record_counts",((List<?>)call(updated,"groups")).stream().map(g->{try{return ((List<?>)field(g,"records")).size();}catch(Exception e){throw new IllegalStateException(e);}}).toList());
            detail.put("source_geometry",geometry);detail.put("source_category",category);detail.put("source_resolution_group",Byte.toUnsignedInt(bytes[0x151]));detail.put("actual_source_age_seconds",field(cast,"age"));
            detail.put("source_resource_version","245114");detail.put("source_reader_version","245048");detail.put("current245114_reader_verified",false);
            final int selectedWork=index;
            for(var raster:rasters){if(!material.equals(call(raster,"material")))continue;var g=call(raster,"geometry");var facts=new LinkedHashMap<>(detail);
                facts.put("actual_raster_pass",call(raster,"sourcePass"));facts.put("actual_geometry_identity",System.identityHashCode(g));
                require((int)number(call(raster,"sourcePass"))==category,"Source raster pass differs from original CPU category");
                if(index==12)actualWork12PositionAnchors(work,updated,raster,g,Byte.toUnsignedInt(bytes[0x14C]),facts);
                PRODUCERS.put(g,new Producer(index,paidParent,(int)number(call(identity,"owner")),frame,g,effect,facts));
                if(CPU_FACTS.stream().noneMatch(r->number(r,"work")==selectedWork)&&CPU_FACTS.size()<3)CPU_FACTS.add(facts);
            }
        }catch(Throwable e){fail("layers",e);}
    }
    /** Pure reads of the actual completed CPU arena and returned raster inputs.
     * W12 v3.xyz is bank1 row3 (= original descriptor6); its original VS
     * transforms that position by C_cb1[0..3]. This anchor is not a replay of
     * the billboard shader or a claim about its full quad bounds. */
    private static void actualWork12PositionAnchors(Object work,Object updated,Object raster,Object geometry,int rows,Map<String,Object> facts)throws ReflectiveOperationException{
        require(!((Boolean)call(updated,"gpuBirth")),"W12 observation requires its actual CPU records");
        Object positionStream=null;for(Object v:(List<?>)call(geometry,"vertices"))if("TEXCOORD3".equals(call(v,"semantic"))){require(positionStream==null,"Duplicate W12 position stream");positionStream=v;}
        require(positionStream!=null&&number(call(positionStream,"components"))==4&&number(call(positionStream,"glType"))==GL11.GL_FLOAT&&number(call(positionStream,"divisor"))==1,"Actual W12 TEXCOORD3 CPU position stream missing");
        require(number(call(positionStream,"stride"))==rows*16L,"W12 stream is not its original direct CPU arena");
        List<?> groups=(List<?>)call(updated,"groups");long offset=number(call(work,"cpuOffset")),actualOffset=number(call(positionStream,"offset"));int groupIndex=-1;
        for(int i=0;i<groups.size();i++){List<?> records=(List<?>)field(groups.get(i),"records");if(actualOffset==offset+3*16L){require(groupIndex<0,"Ambiguous W12 position group");groupIndex=i;}offset+=records.size()*rows*16L;}
        require(groupIndex>=0,"W12 actual position stream does not join a completed CPU group");
        List<?> records=(List<?>)field(groups.get(groupIndex),"records");require(records.size()==number(call(geometry,"instances")),"W12 draw instances differ from its actual CPU group");
        var buffers=(Map<?,?>)call(call(raster,"vertex"),"buffers");float[] rigid=(float[])buffers.get("C_cb1");require(rigid!=null&&rigid.length>=16,"Actual W12 raster rigid matrix missing");
        Object camera=call(call(call(call(work,"view"),"shared"),"values"),"camera");float[] cameraMatrix=(float[])call(camera,"mcClipFromSource");require(cameraMatrix.length==16,"Actual W12 shared source camera missing");
        var anchors=new ArrayList<Map<String,Object>>();float minX=Float.POSITIVE_INFINITY,minY=minX,maxX=Float.NEGATIVE_INFINITY,maxY=maxX;int projected=0;
        for(int i=0;i<records.size();i++){Object state=field(records.get(i),"state");var getter=state.getClass().getDeclaredMethod("originalTransportRow",int.class,int.class,int.class);getter.setAccessible(true);
            float[] row=(float[])getter.invoke(state,1,3,7);var world=new Vector4f(row[0],row[1],row[2],1).mul(new Matrix4f().set(rigid));var clip=new Vector4f(world).mul(new Matrix4f().set(cameraMatrix));
            var anchor=new LinkedHashMap<String,Object>();anchor.put("record_index",i);anchor.put("actual_post_update_bank1_row3",row);anchor.put("actual_source_position",new float[]{world.x,world.y,world.z,world.w});anchor.put("actual_clip",new float[]{clip.x,clip.y,clip.z,clip.w});
            boolean finite=clip.isFinite()&&clip.w>0;anchor.put("finite_in_front",finite);if(finite){float x=clip.x/clip.w,y=clip.y/clip.w;anchor.put("actual_NDC",new float[]{x,y});minX=Math.min(minX,x);minY=Math.min(minY,y);maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);projected++;}anchors.add(anchor);}
        facts.put("actual_CPU_group_index",groupIndex);facts.put("actual_CPU_position_stream_offset",actualOffset);facts.put("actual_CPU_record_stride_bytes",rows*16);facts.put("actual_CPU_post_update_position_anchors",anchors);
        facts.put("actual_CPU_raster_rigid_matrix",Arrays.copyOf(rigid,16));facts.put("actual_CPU_shared_mcClipFromSource",cameraMatrix.clone());facts.put("actual_CPU_projected_anchor_count",projected);
        if(projected>0)facts.put("actual_CPU_projected_group_center_NDC",new float[]{(minX+maxX)*.5f,(minY+maxY)*.5f});
        facts.put("actual_CPU_projection_scope","Completed actual W12 bank1 row3 -> returned raster C_cb1 -> already captured Work.view shared source camera; position anchors only, no shader/pose/source evaluation");
    }
    public static void particleBegin(Object draw){
        particleContext=null;poll();if(!running||paidParent==0)return;try{
            var producer=PRODUCERS.get(call(draw,"geometry"));if(producer==null||producer.frame()!=GuardianPoseSockets.frame())return;
            var p=Minecraft.getInstance().player;var facts=joined(p,producer.frame());if(facts==null||producer.owner()!=p.getId())return;
            require(producer.facts().get("material").equals(call(draw,"material")),"Real particle draw material differs from actual producer");
            facts.putAll(producer.facts());var targets=call(draw,"targets");
            if(producer.work()==12){var center=(float[])facts.get("actual_CPU_projected_group_center_NDC");if(center==null)return;
                int width=(int)number(call(targets,"originalWidth")),height=(int)number(call(targets,"originalHeight"));
                facts.put("actual_CPU_projected_group_center_pixel",new float[]{(center[0]*.5f+.5f)*width,(center[1]*.5f+.5f)*height});facts.put("actual_CPU_projection_target_size",List.of(width,height));}
            particleContext=new Context("work"+producer.work(),String.valueOf(call(draw,"material")),producer.work(),producer.cast(),producer.frame(),
                (int)number(call(targets,"originalWidth")),(int)number(call(targets,"originalHeight")),(int)number(call(targets,"framebuffer")),producer.geometry(),facts);
        }catch(Throwable e){fail("layers",e);}
    }
    public static void particleEnd(){particleContext=null;}
    private static float[] uniform(int program,String name){int loc=GL20.glGetUniformLocation(program,name);if(loc<0)return null;var v=new float[4];GL20.glGetUniformfv(program,loc,v);return v;}
    private static boolean definiteZero(Context d,int vertex,Map<String,Object> facts){
        if(d.work()<0)return false;
        String a=d.work()==12?"C_cb0[9]":"C_cb0[11]",b=d.work()==12?"C_cb0[136]":"C_cb0[125]";
        float[] x=uniform(vertex,a),y=uniform(vertex,b);var values=new LinkedHashMap<String,Object>();values.put(a,x);values.put(b,y);facts.put("actual_original_opacity_uniform_rows",values);
        // These exact original VS MUL operands can independently prove zero.
        // Unknown uniforms and distance/angle functions are not reconstructed.
        return x!=null&&x[1]==0||y!=null&&y[0]==0;
    }
    public static Object before(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){
        Context d=modelContext!=null?modelContext:particleContext;if(!running||d==null||POSITIVE.contains(d.key())||PENDING.stream().anyMatch(p->p.sample().context().key().equals(d.key())))return null;
        if(ATTEMPTS.getOrDefault(d.key(),0)>=(d.work()<0?MAX_BASE:MAX_LAYER)||PENDING.size()>=MAX_PENDING)return null;
        String publication=d.key()+":"+number(d.facts(),"accepted_identity");if(PUBLICATION_ATTEMPTS.contains(publication))return null;
        try{
            if(d.frame()!=GuardianPoseSockets.frame())return null;
            // heldSource also invokes its GBuffer compositor. Only the actual
            // selected source material's draw receives a base witness token.
            var pipeline=field(device,"boundRaster");if(pipeline==null||!d.material().equals(call(call(call(pipeline,"vertex"),"source"),"material")))return null;
            if(d.work()>=0&&(number(d.facts(),"actual_CPU_record_count")<1||((Number)d.facts().get("actual_source_age_seconds")).doubleValue()<.02))return null;
            var facts=new LinkedHashMap<String,Object>();facts.put("indexed",indexed);facts.put("mode",mode);facts.put("first",first);facts.put("count",count);facts.put("instances",instances);
            facts.put("index_type",indexed?type:null);facts.put("index_offset",indexed?offset:null);facts.put("base_vertex",indexed?base:null);facts.put("actual_bound_VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));facts.put("actual_bound_index_buffer",GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING));
            int fbo=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);require(fbo!=0&&(d.expectedFbo()==0||d.expectedFbo()==fbo),"Different actual source draw target");
            if(d.work()<0)require(indexed&&mode==GL11.GL_TRIANGLE_STRIP&&count==14156&&type==GL11.GL_UNSIGNED_SHORT&&offset==0&&base==0&&instances==1,"Staff base real GL arguments differ from selected raw part0");
            else {Object g=d.geometry();boolean same=number(call(g,"mode"))==mode&&number(call(g,"first"))==first&&number(call(g,"count"))==count&&number(call(g,"instances"))==instances;
                same&=indexed?Objects.equals(call(g,"indexType"),type)&&number(call(g,"indexOffset"))==offset&&number(call(g,"baseVertex"))==base&&Objects.equals(call(g,"indexBuffer"),GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING)):call(g,"indexBuffer")==null;
                require(same,"Actual GL call does not consume the same source geometry record");
                require(d.work()==12?indexed&&mode==GL11.GL_TRIANGLES&&count==6&&type==GL11.GL_UNSIGNED_SHORT&&offset==0&&base==0&&instances>0
                    :!indexed&&mode==GL11.GL_TRIANGLE_STRIP&&count>=4&&(count&1)==0&&instances==1,"Different original Staff particle geometry draw");
                facts.put("same_actual_geometry_object",true);facts.put("actual_geometry_identity",System.identityHashCode(g));}
            int pipelineId=(int)number(call(pipeline,"pipeline"));require(pipelineId==GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING),"Original pipeline not bound");
            var programs=new LinkedHashMap<String,Object>();int vertex=0;
            for(String stage:List.of("vertex","pixel")){var program=call(pipeline,stage);var source=call(program,"source");require(d.material().equals(call(source,"material")),"Observed shader does not belong to selected material");
                require(WRAPPERS.get(d.material()+"_"+stage).equals(call(source,"wrapperSha256")),"Actual shader wrapper differs from this frozen source candidate");
                int id=(int)number(call(program,"program"));if(stage.equals("vertex"))vertex=id;
                programs.put(stage,Map.of("program",id,"source_material",call(source,"material"),"source_stage",call(source,"stage"),"wrapper_sha256",call(source,"wrapperSha256")));}
            facts.put("actual_bound_pipeline",pipelineId);facts.put("actual_bound_source_stages",programs);
            if(definiteZero(d,vertex,facts)){GATED.merge(d.key(),1,Integer::sum);return null;}
            int attachments=d.work()<0?3:1;var metadata=new ArrayList<Map<String,Object>>();
            for(int i=0;i<attachments;i++){int attachment=GL30.GL_COLOR_ATTACHMENT0+i;require(GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i)==attachment,"Actual output location does not map to its original attachment");
                int component=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_COMPONENT_TYPE);
                require(component==(d.work()==7||d.work()==8?GL30.GL_UNSIGNED_NORMALIZED:GL11.GL_FLOAT),"Wrong Staff source attachment component type");
                if(d.work()==7||d.work()==8)for(int size:List.of(GL30.GL_FRAMEBUFFER_ATTACHMENT_RED_SIZE,GL30.GL_FRAMEBUFFER_ATTACHMENT_GREEN_SIZE,GL30.GL_FRAMEBUFFER_ATTACHMENT_BLUE_SIZE,GL30.GL_FRAMEBUFFER_ATTACHMENT_ALPHA_SIZE))
                    require(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,size)==8,"Source signed-pair attachment must retain RGBA8");
                metadata.add(Map.of("attachment",i,"component_type",component,"R_bits",GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_RED_SIZE),"G_bits",GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_GREEN_SIZE),"B_bits",GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_BLUE_SIZE),"A_bits",GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_ALPHA_SIZE)));}
            facts.put("attachments",metadata);facts.put("framebuffer",fbo);facts.put("observer_scheduling_min_source_age_seconds",d.work()<0?null:.02);
            int w=Math.min(MAX_SIDE,d.width()),h=Math.min(MAX_SIDE,d.height()),x=(d.width()-w)/2,y=(d.height()-h)/2;
            if(d.work()<0){
                var center=(float[])d.facts().get("actual_model_center_pixel");require(center!=null&&center.length==2,"Base observation has no actual projected source model center");
                x=Math.max(0,Math.min(d.width()-w,(int)Math.floor(center[0]-w*.5f)));
                y=Math.max(0,Math.min(d.height()-h,(int)Math.floor(center[1]-h*.5f)));
            }else if(d.work()==12){
                var center=(float[])d.facts().get("actual_CPU_projected_group_center_pixel");require(center!=null&&center.length==2,"W12 observation has no actual post-update CPU group projection");
                x=Math.max(0,Math.min(d.width()-w,(int)Math.floor(center[0]-w*.5f)));
                y=Math.max(0,Math.min(d.height()-h,(int)Math.floor(center[1]-h*.5f)));
            }
            facts.put("ROI",List.of(x,y,w,h));facts.put("ROI_policy",d.work()<0?"Bounded actual-viewport region centered on the actual projected original Staff model; no camera/geometry/source change":d.work()==12?"Bounded actual-viewport region centered on completed actual W12 CPU position anchors; no source/pose/shader evaluation or camera change; not whole-screen coverage":"Bounded central actual-viewport region; a missing contribution stays unobserved and is not whole-screen absence");
            int[] before=new int[attachments],after=new int[attachments];var sample=new Sample(d,fbo,x,y,w,h,before,after,facts,System.nanoTime());
            try{for(int i=0;i<attachments;i++){before[i]=allocate(w,h);after[i]=allocate(w,h);readAsync(sample,i,before[i]);}}
            catch(Throwable e){release(sample);throw e;}
            ATTEMPTS.merge(d.key(),1,Integer::sum);PUBLICATION_ATTEMPTS.add(publication);return sample;
        }catch(Throwable e){fail(d.key(),e);return null;}
    }
    private static int allocate(int w,int h){int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING),p=GL15.glGenBuffers();try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,p);GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER,(long)w*h*16,GL15.GL_STREAM_READ);return p;}catch(Throwable e){GL15.glDeleteBuffers(p);throw e;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static void readAsync(Sample s,int attachment,int pbo){
        int oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] params={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SWAP_BYTES};int[] values=new int[params.length];for(int i=0;i<params.length;i++)values[i]=GL11.glGetInteger(params[i]);
        try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);for(int i=0;i<params.length;i++)GL11.glPixelStorei(params[i],i==0?4:0);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,s.fbo());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0+attachment);GL11.glReadPixels(s.x(),s.y(),s.width(),s.height(),GL11.GL_RGBA,GL11.GL_FLOAT,0L);
        }finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);GL11.glReadBuffer(oldBuffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);for(int i=0;i<params.length;i++)GL11.glPixelStorei(params[i],values[i]);}
    }
    public static void originalReturned(Object token,long nanos){if(token instanceof Sample s)s.call().put("actual_original_GL_call_nanos",nanos);}
    public static void discard(Object token){if(token instanceof Sample s){fail(s.context().key(),new IllegalStateException("Original GL call threw before source witness completion"));release(s);}}
    public static void after(Object token){if(!(token instanceof Sample s))return;try{for(int i=0;i<s.after().length;i++)readAsync(s,i,s.after()[i]);long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);require(fence!=0,"No passive readback fence");PENDING.add(new Pending(s,fence,GuardianPoseSockets.frame()));ArcIntegrationClientSmoke.nativeStaffSourceDrawQueued(s.context().cast(),s.context().material(),s.context().key(),s.context().frame());}catch(Throwable e){fail(s.context().key(),e);release(s);}}
    private static float[] download(int pbo,int count){var v=new float[count];int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER,0L,v);return v;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static void release(Sample s){for(int p:s.before())if(p!=0)GL15.glDeleteBuffers(p);for(int p:s.after())if(p!=0)GL15.glDeleteBuffers(p);}
    private static void poll(){
        if(!RenderSystem.isOnRenderThread())return;
        for(var p:List.copyOf(PENDING)){int status=GL32.glClientWaitSync(p.fence(),0,0L);boolean ready=status==GL32.GL_ALREADY_SIGNALED||status==GL32.GL_CONDITION_SATISFIED;
            if(!ready&&status!=GL32.GL_WAIT_FAILED&&System.nanoTime()-p.sample().createdNanos()<10_000_000_000L)continue;
            try{require(ready,"Passive Staff PBO fence failed or exceeded ten seconds; no pixel result inferred");finish(p.sample());}
            catch(Throwable e){fail(p.sample().context().key(),e);}finally{GL32.glDeleteSync(p.fence());release(p.sample());PENDING.remove(p);}
        }
    }
    private static void finish(Sample s){
        var d=s.context();var attachments=new ArrayList<Map<String,Object>>();boolean accepted=d.work()>=0||number(d.facts(),"sourceModel_returned_submitted_passes")>0;int count=s.width()*s.height()*4;
        for(int a=0;a<s.before().length;a++){float[] before=download(s.before()[a],count),after=download(s.after()[a],count);int[] changed=new int[4];float[] peak=new float[4];int nonfinite=0,changedPixels=0,changedRG=0,signedChanged=0,cancelled=0,signedAfter=0,peakX=0,peakY=0;
            for(int i=0;i<count;i+=4){boolean any=false,rg=false;for(int c=0;c<4;c++){float x=before[i+c],y=after[i+c];if(!Float.isFinite(x)||!Float.isFinite(y)){nonfinite++;continue;}
                float delta=Math.abs(y-x);peak[c]=Math.max(peak[c],delta);if(delta>1e-5f){changed[c]++;any=true;if(c<2)rg=true;}}
                if(any)changedPixels++;if(rg)changedRG++;
                if(d.work()==7||d.work()==8){int bx=Math.round(before[i]*255)-Math.round(before[i+2]*255),by=Math.round(before[i+1]*255)-Math.round(before[i+3]*255);
                    int ax=Math.round(after[i]*255)-Math.round(after[i+2]*255),ay=Math.round(after[i+1]*255)-Math.round(after[i+3]*255),dx=ax-bx,dy=ay-by;
                    if(dx!=0||dy!=0)signedChanged++;else if(any)cancelled++;if(ax!=0||ay!=0)signedAfter++;peakX=Math.max(peakX,Math.abs(dx));peakY=Math.max(peakY,Math.abs(dy));}}
            var stats=new LinkedHashMap<String,Object>();stats.put("attachment",a);stats.put("changed_channels",changed);stats.put("maximum_absolute_channel_delta",peak);stats.put("changed_pixels",changedPixels);stats.put("changed_RG_pixels",changedRG);stats.put("nonfinite_channels",nonfinite);
            if(d.work()==7||d.work()==8){stats.put("signed_decode","D=(R-B,G-A)/255 using actual UNORM8 channel integers");stats.put("changed_decoded_signed_displacement_pixels",signedChanged);stats.put("RGBA_changed_but_signed_cancelled_pixels",cancelled);stats.put("nonzero_after_decoded_signed_displacement_pixels",signedAfter);stats.put("peak_signed_delta_UNORM8_steps",List.of(peakX,peakY));}
            attachments.add(stats);accepted&=nonfinite==0&&(d.work()==7||d.work()==8?signedChanged>0:d.work()==12?changed[0]+changed[1]+changed[2]>0:changedPixels>0);
        }
        var row=new LinkedHashMap<String,Object>(d.facts());row.put("key",d.key());row.put("paid_parent",d.cast());row.put("source_render_frame",d.frame());row.put("actual_GL_draw",s.call());row.put("attachment_deltas",attachments);
        row.put("interpretation",d.work()<0?"Three original GBuffer attachments: colour/material, normal encoding, surface data; not an RGB screenshot":d.work()==12?"This Work12 material's own floating-point source contribution":"This Work7/8 material's own signed field D=(R-B,G-A); positive/negative pairs that cancel do not pass, and no channel is blue RGB energy");
        row.put("asynchronous_PBO_readback",true);row.put("zero_timeout_fence_poll",true);row.put("no_draw_replay",true);row.put("no_source_evaluation",true);row.put("observed_contribution",accepted);row.put("final_picture_trigger_enabled",Boolean.getBoolean("destiny2mod.arcStaffSourcePictures"));row.put("visual_acceptance",false);ROWS.add(row);
        if(accepted)POSITIVE.add(d.key());
    }
    public static void tick(){
        if(!running)return;poll();if(!expected||paidParent==0)return;
        try{var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;long tick=mc.level.getGameTime();if(tick==lastCleanupTick)return;lastCleanupTick=tick;
            boolean anySuperActive=SuperClient.active(mc.player);int selected=SuperClient.selection(mc.player);
            long currentCast=GuardianActionIdentity.cast(GuardianActionClient.actionInstance(mc.player));
            boolean paidBudgetActive=anySuperActive&&selected==2&&currentCast==paidParent;
            if(paidBudgetActive){cleanupTicks=0;cleaned=false;return;}int allocation=0,heldCount=0,heldRetained=0,drawCount=0;
            for(Object v:((Map<?,?>)stat("NativeArcStaffEnergyPresentation","CASTS")).values())if(number(call(field(v,"key"),"cast"))==paidParent)allocation++;
            for(Object v:((Map<?,?>)stat("NativeSkillHeldSourceCapture","CURRENT")).values())if(number(call(v,"inventoryHash"))==3769507633L&&number(call(v,"cast"))==paidParent){heldRetained++;if(number(call(v,"frame"))==GuardianPoseSockets.frame())heldCount++;}
            for(Object v:(Iterable<?>)stat("NativeSkillHeldSourceCapture","DRAWS")){
                var captured=call(v,"held");if(number(call(captured,"inventoryHash"))==3769507633L
                    &&number(call(captured,"cast"))==paidParent&&number(call(captured,"frame"))==GuardianPoseSockets.frame())drawCount++;}

            var row=new LinkedHashMap<String,Object>();row.put("client_tick",tick);row.put("budget_active",paidBudgetActive);row.put("current_super_active",anySuperActive);row.put("current_super_selection",selected);row.put("current_action_parent",currentCast);row.put("actual_CASTS_for_paid_parent",allocation);row.put("current_frame_held_records",heldCount);row.put("retained_inactive_held_capture_records",heldRetained-heldCount);row.put("current_frame_native_draw_records",drawCount);row.put("pending_PBOs",PENDING.size());
            CLEANUP.add(row);while(CLEANUP.size()>8)CLEANUP.removeFirst();if(allocation==0&&heldCount==0&&drawCount==0){cleanupTicks++;cleaned=cleanupTicks>=2;}else{cleanupTicks=0;cleaned=false;}
        }catch(Throwable e){fail("base",e);fail("layers",e);}
    }
    private static Map<String,Object> result(String key,String name,Set<String> required){
        String reason=FAILURES.get(name);if(reason==null&&!expected)reason="No actual paid Staff terminal receipt";
        if(reason==null&&!POSITIVE.containsAll(required))reason="Source contribution was not observed in bounded real-draw windows: "+required.stream().filter(k->!POSITIVE.contains(k)).toList();
        long pending=PENDING.stream().filter(p->required.contains(p.sample().context().key())).count();
        if(reason==null&&(!cleaned||pending>0))reason="Actual paid parent cleanup was not observed for two client ticks, or this feature's PBO remained pending";
        var out=new LinkedHashMap<String,Object>();out.put("case",name);out.put("attempted",running);out.put("all_logic_passed",reason==null);out.put("failure",reason);out.put("paid_F_identity",paidIdentity);out.put("paid_parent",paidParent);
        out.put("required_source_keys",required);out.put("observed_source_keys",POSITIVE.stream().filter(required::contains).toList());out.put("observations",ROWS.stream().filter(r->required.contains(r.get("key"))).toList());
        out.put("source_CPU_geometry_facts",key.equals("base")?List.of():List.copyOf(CPU_FACTS));out.put("actual_cleanup_observed",cleaned);out.put("cleanup_witnesses",List.copyOf(CLEANUP));out.put("pending_readbacks",pending);
        out.put("bounded_attempts",Map.copyOf(ATTEMPTS));out.put("omitted_guaranteed_zero_opacity",Map.copyOf(GATED));out.put("maximum_ROI_side",MAX_SIDE);out.put("visual_acceptance",false);return out;
    }
    public static Map<String,Object> baseResult(){return result("base",BASE_FEATURE,Set.of("base"));}
    public static Map<String,Object> layersResult(){return result("layers",LAYERS_FEATURE,Set.of("work7","work8","work12"));}
    private ArcStaffSurfacePixelObserver(){}
}
