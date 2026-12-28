package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.Gson;
import java.lang.reflect.*;
import java.nio.*;
import java.util.*;
import java.util.regex.*;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.*;

/** Disposable observation of the existing existing standing paid F. No source sampler,
 * socket, clock, shader, view or ability state is manufactured by this helper. */
public final class ArcNativeFistsStartObserver {
    public static final String FEATURE="arc_fists_shared_start_six_source_layers";
    private static final String PRESENT="com.atlanticpho.destiny2mod.client.render.NativeFistsStartPresentation";
    private static final Gson JSON=new Gson();
    private record Layer(int work,String particle,String cpu,String material,List<Integer> selectors){}
    private static final List<Layer> LAYERS=List.of(
        new Layer(17,"80C3D857","80C3D853","80C32D67",List.of(4)),new Layer(19,"80C3492B","80C4423D","80C3492A",List.of(4)),
        new Layer(20,"80C34930","80C4423A","80C3492C",List.of(7,6)),new Layer(21,"80C3A2FC","80C4432B","80C3A2E8",List.of(7,6)),
        new Layer(22,"80C34934","80C3150C","80C34922",List.of(7)),new Layer(29,"80C3A353","80C31589","80C34955",List.of(7)));
    private record Producer(Layer layer,long cast,long frame,long serial,Object geometry,double seconds,Map<String,Object> facts){}
    private record Draw(Producer source,Object actual){}
    private record Read(Producer source,int fbo,int[] viewport,int[] attachments,int[] before,int[] after,Map<String,Object> facts,long started,long bytes){}
    private record Pending(Read read,long fence){}
    private static final long MAX_PENDING=192L*1024*1024;
    private static ArcNativeFistsStartObserver current;
    private final UUID owner;private final int ownerId;private final Object level;private final long armTick;
    private final ArcNativeStartCameraWitness camera;
    private final StartupResourceProbe localResources=new StartupResourceProbe(LAYERS.stream().map(Layer::work).toList());
    private final IdentityHashMap<Object,Producer> producers=new IdentityHashMap<>();
    private final List<Map<String,Object>> snapshots=new ArrayList<>(),producerRows=new ArrayList<>(),frames=new ArrayList<>(),pixels=new ArrayList<>(),cleanup=new ArrayList<>(),paid=new ArrayList<>(),photos=new ArrayList<>();
    private final Set<String> snapshotKeys=new HashSet<>();private final Set<Long> frameKeys=new HashSet<>(),paidParents=new LinkedHashSet<>();
    private final List<String> errors=new ArrayList<>();private final List<Pending> pending=new ArrayList<>();
    private final Map<Integer,Integer> attempts=new HashMap<>();private final Map<Integer,Double> firstAttemptAge=new HashMap<>();
    private final Set<Integer> cpuSeen=new HashSet<>(),glSeen=new HashSet<>(),rgbSeen=new HashSet<>(),tailSeen=new HashSet<>();
    private long producerFrame=-1,pendingBytes,paidIdentity,lastHostTick=-1,pictureFrame=-1,lastLiveSerial=-1,lastLiveWorldFrame=-1;
    private int lastCpuLive;private boolean hostActive,pictureQueued,finished;private Draw draw;private Map<String,Object> result,firstActualGl;
    private ArcNativeFistsStartObserver(long tick,int charge,int active){var p=Minecraft.getInstance().player;if(p==null)throw new IllegalStateException("No local owner before shared Fists F");
        owner=p.getUUID();ownerId=p.getId();level=p.level();armTick=tick;camera=new ArcNativeStartCameraWitness(119041299L,"80C3D860",1,"80C36DEA");require(charge==FistsRules.CHARGE&&active==0,"shared Fists F starts idle with one real full charge");}
    public static void arm(long tick,int charge,int active){if(current!=null)throw new IllegalStateException("Fists observer armed more than once");current=new ArcNativeFistsStartObserver(tick,charge,active);}
    public static boolean attempted(){return current!=null;}
    private static void require(boolean value,String text){if(!value)throw new IllegalStateException(text);}
    private static Object call(Object o,String name)throws ReflectiveOperationException{var m=o.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}
    private static Object field(Object o,String name)throws ReflectiveOperationException{var c=o instanceof Class<?> k?k:o.getClass();var f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o instanceof Class<?>?null:o);}
    private static Object stat(String type,String method)throws ReflectiveOperationException{var m=Class.forName(type).getDeclaredMethod(method);m.setAccessible(true);return m.invoke(null);}
    private static long number(Object n){return ((Number)n).longValue();}
    private static Map<String,Object> copy(Map<String,Object> row){return new LinkedHashMap<>(row);}
    /** Published receipts/poses are immutable witnesses. Keep original numeric
     * arrays until the one strict standalone serialization boundary. */
    private static Object raw(Object value){return value;}

    private final Map<Long,Map<String,Map<String,Object>>> publications=new LinkedHashMap<>();
    public static void published(Object routes,int selector,List<?> poses){
        var s=current;if(s==null||s.finished||poses.isEmpty())return;
        try{
            Object cast=field(routes,"cast");
            var player=(net.minecraft.world.entity.LivingEntity)field(cast,"owner");
            if(player.getId()!=s.ownerId||!s.owner.equals(player.getUUID())||player.level()!=s.level)return;
            long identity=number(call(field(cast,"id"),"cast"));
            Object route=((Map<?,?>)field(routes,"selected")).get(selector);
            var source=((List<?>)call(field(route,"definition"),"routes")).getFirst();
            int kind=(int)number(call(source,"kind")),hash=(int)number(call(source,"name"));
            long frame=GuardianPoseSockets.frame();
            var mc=Minecraft.getInstance();
            Object socket=((Map<?,?>)field(cast,"actualSockets")).get(selector);
            for(var pose:poses){
                var row=new LinkedHashMap<String,Object>();
                row.put("selector",selector);row.put("actual_frame",frame);
                row.put("source_route_kind",kind);row.put("source_route_name",String.format("%08X",hash));
                row.put("original_identity_route",kind==1);row.put("missing_socket_fallback",kind==2&&socket==null);
                row.put("source_pose_rotation",call(pose,"rotation"));row.put("source_pose_position_scale",call(pose,"positionScale"));
                if(socket!=null){
                    row.put("socket_name",switch(hash){case 0x98DA9A6B->"LEFT_HAND";case 0xBB30B1A8->"RIGHT_HAND";case 0x6DFE676D->"CHEST";default->"UNKNOWN";});
                    row.put("cache_frame",call(socket,"cacheFrame"));row.put("action_instance",call(socket,"actionInstance"));
                    row.put("action_kind",call(socket,"actionKind"));
                    row.put("view",player==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson()?"FIRST_PERSON":"THIRD_PERSON");
                }
                s.publications.computeIfAbsent(identity,k->new LinkedHashMap<>()).put(selector+":"+frame,Map.copyOf(row));
            }
        }catch(Throwable e){s.errors.add("actual route return observation: "+e);}
    }
    @SuppressWarnings("unchecked") private List<Map<String,Object>> sourceSnapshots()throws ReflectiveOperationException{
        var result=new ArrayList<Map<String,Object>>();
        for(var source:(List<Map<String,Object>>)stat(PRESENT,"snapshot")){
            var row=new LinkedHashMap<>(source);
            row.put("placement_rows",List.copyOf(publications.getOrDefault(number(source.get("cast")),Map.of()).values()));
            result.add(row);
        }
        return result;
    }
    private Map<String,Object> source(long cast)throws ReflectiveOperationException{return sourceSnapshots().stream().filter(r->number(r.get("owner"))==ownerId&&owner.toString().equals(r.get("owner_uuid"))&&number(r.get("cast"))==cast).findFirst().orElse(null);}
    public static void serverSnapshot(long tick,long inventory,long identity,int charge,int active){var s=current;if(s==null||s.finished)return;
        s.lastHostTick=tick;s.hostActive=inventory==119041299L&&GuardianActionIdentity.valid(identity)&&active>0&&charge<FistsRules.CHARGE;
        if(s.hostActive){long parent=GuardianActionIdentity.cast(identity);s.paidParents.add(parent);if(s.paid.stream().noneMatch(r->number(r.get("tick"))==tick))s.paid.add(Map.of("tick",tick,"inventory",inventory,"identity",identity,"parent",parent,"charge",charge,"active",active));}}
    public static void tick(){var s=current;if(s==null||s.finished)return;try{s.poll();s.captureSnapshots();s.camera.observe("client_tick");s.observeCleanup();}catch(Throwable e){s.errors.add(e.toString());}}
    public static void frame(){var s=current;if(s==null||s.finished)return;try{s.poll();s.captureSnapshots();s.camera.observe("completed_render_frame");s.captureFrame();s.requestPicture();s.observeCleanup();}catch(Throwable e){s.errors.add(e.toString());}}
    private void captureSnapshots()throws ReflectiveOperationException{for(var row:sourceSnapshots())if(number(row.get("owner"))==ownerId&&owner.toString().equals(row.get("owner_uuid"))){if(paidIdentity==0)paidIdentity=number(row.get("cast"));require(GuardianActionIdentity.cast(paidIdentity)==GuardianActionIdentity.cast(number(row.get("cast"))),"one actual Fists startup source cast");String key=ArcIntegrationClientSmoke.recordedJson(row);if(snapshotKeys.add(key))snapshots.add(copy(row));}}
    private static int count(Map<String,Object> snapshot,String field,int work){Object raw=snapshot.get(field);if(!(raw instanceof Map<?,?> m))return 0;Object n=m.get(work);return n instanceof Number v?v.intValue():0;}
    private static void sameVector(Object expected,Object actual,String name){
        require(expected instanceof float[]&&actual instanceof float[],"Actual source vector arrays required: "+name);
        var x=(float[])expected;var y=(float[])actual;require(x.length==4&&y.length==4,"Actual source vec4 required: "+name);
        for(int i=0;i<4;i++)require(Float.isFinite(x[i])&&Float.isFinite(y[i])&&Float.floatToRawIntBits(x[i])==Float.floatToRawIntBits(y[i]),"Collector location uses this actual returned route "+name+" lane "+i);
    }
    private static boolean vectorsMatch(Object x,Object y){return x instanceof float[] a&&y instanceof float[] b&&Arrays.equals(a,b);}
    private List<Map<String,Object>> placementFacts(Map<String,Object> row,Layer layer,long frame,int births,Object collected,Object actualWork)throws ReflectiveOperationException{
        Object locations=call(collected,"locations");var inputs=(List<?>)call(locations,"inputLocations");
        require(inputs.size()==layer.selectors().size(),"Actual Work4 selector input count retained");
        var state=call(call(actualWork,"frame"),"state");var retained=(List<?>)field(state,"lastLocations");Object packed=call(actualWork,"transforms");
        float[] cb9=(float[])call(packed,"transformsCb9"),cb10=(float[])call(packed,"locationCb10");int transformRows=(int)number(call(packed,"writtenTransformRows")),locationRows=(int)number(call(packed,"writtenLocationRows"));
        var out=new ArrayList<Map<String,Object>>();int input=0;for(int selector:layer.selectors()){
            int slot=input++;var currentLocations=(List<?>)inputs.get(slot);boolean detached=currentLocations.isEmpty();
            require(currentLocations.size()==1||detached&&births==0,"Actual birth route remains current count1: Work"+layer.work()+" selector"+selector+" frame"+frame);
            if(detached)require(number(call(locations,"birthCount"))==0,"Detached source tail has no new physical-location births");
            var actualLocations=detached?(List<?>)retained.get(slot):currentLocations;
            require(actualLocations.size()==1,"Actual collector retains exactly one previously sampled location for this tail");Object actualPose=actualLocations.getFirst();
            require(slot<locationRows&&Float.isFinite(cb10[slot*4])&&cb10[slot*4]==Math.rint(cb10[slot*4]),"Actual compiled source location row addresses its transform");
            int transform=(int)cb10[slot*4];require(transform>=0&&transform<transformRows,"Actual collector CB9 transform row exists");
            float[] actualRotation=(float[])call(actualPose,"rotation"),actualPosition=(float[])call(actualPose,"positionScale");
            for(int lane=0;lane<3;lane++)require(Float.floatToRawIntBits(cb9[transform*4+lane])==Float.floatToRawIntBits(actualPosition[lane]),"Actual retained source position enters this collector CB9");
            for(int lane=0;lane<4;lane++)require(Float.floatToRawIntBits(cb9[(32+transform)*4+lane])==Float.floatToRawIntBits(actualRotation[lane]),"Actual retained source rotation enters this collector CB9");
            require(Float.floatToRawIntBits(cb9[transform*4+3])==Float.floatToRawIntBits(1f),"Original TransformPack position W transport literal retained");
            Map<String,Object> pose=null;for(Object value:(List<?>)row.get("placement_rows")){
                @SuppressWarnings("unchecked") var candidate=(Map<String,Object>)value;
                if(number(candidate.get("selector"))==selector&&number(candidate.get("actual_frame"))<=frame
                    &&vectorsMatch(candidate.get("source_pose_rotation"),call(actualPose,"rotation"))&&vectorsMatch(candidate.get("source_pose_position_scale"),call(actualPose,"positionScale"))
                    &&(pose==null||number(candidate.get("actual_frame"))>number(pose.get("actual_frame"))))pose=candidate;
            }
            require(pose!=null,"Actual collector location has its source route/socket publication "+selector);
            if(detached)require(number(pose.get("actual_frame"))<frame,"Detached tail uses a real prior actual route publication, never missing-socket identity");
            if(selector==6){require(number(pose.get("source_route_kind"))==1&&Boolean.TRUE.equals(pose.get("original_identity_route")),"selector6 is the declared original identity route, never a missing-socket fallback");}
            else {String hash=selector==4?"BB30B1A8":"6DFE676D",name=selector==4?"RIGHT_HAND":"CHEST";
                require(number(pose.get("source_route_kind"))==2&&hash.equals(pose.get("source_route_name"))&&name.equals(pose.get("socket_name")),"actual original named startup route");
                require(number(pose.get("cache_frame"))>=number(pose.get("actual_frame"))-1&&number(pose.get("cache_frame"))<=number(pose.get("actual_frame"))&&Boolean.FALSE.equals(pose.get("missing_socket_fallback")),"actual source socket cache publication under matchesCurrentDraw frame policy, no identity fallback");
                if(births>0)require(Set.of(10L,11L,12L,13L,16L).contains(number(pose.get("action_kind")))&&GuardianActionIdentity.cast(number(pose.get("action_instance")))==GuardianActionIdentity.cast(number(row.get("cast"))),"startup CPU births use the actual paid Fists phase");
                require("THIRD_PERSON".equals(String.valueOf(pose.get("view"))),"startup source socket uses the actual normal TP draw");
                if(births>0)require(number(pose.get("actual_frame"))==frame,"actual new CPU births use that same socket-cache frame");}
            sameVector(pose.get("source_pose_rotation"),call(actualPose,"rotation"),"rotation");sameVector(pose.get("source_pose_position_scale"),call(actualPose,"positionScale"),"position/scale");
            var fact=copy(pose);fact.put("actual_current_route_count",currentLocations.size());fact.put("actual_retained_location_count",actualLocations.size());fact.put("detached_tail_with_zero_births",detached);fact.put("actual_native_location_birth_count",call(locations,"birthCount"));fact.put("actual_collector_CB9_transform_index",transform);fact.put("actual_collector_CB9_position",java.util.Arrays.copyOfRange(cb9,transform*4,transform*4+4));fact.put("actual_collector_CB9_rotation",java.util.Arrays.copyOfRange(cb9,(32+transform)*4,(32+transform)*4+4));fact.put("actual_collector_location_rotation",call(actualPose,"rotation"));fact.put("actual_collector_location_position_scale",call(actualPose,"positionScale"));fact.put("actual_CPU_births_in_this_frame",births);fact.put("placement_is_retained_prior_actual_source",number(pose.get("actual_frame"))<frame);out.add(fact);
        }
        require(out.stream().map(p->(int)number(p.get("selector"))).collect(java.util.stream.Collectors.toSet()).containsAll(layer.selectors()),"all selected original source selectors are observed");return out;
    }
    /** Collector.rasters RETURN. No producer/CPU/scene is invoked again. */
    public static void produced(Object work,List<?> rasters){var s=current;if(s==null||s.finished)return;try{
        Object view=call(work,"view"),cast=call(view,"cast");if(!cast.getClass().getName().equals(PRESENT+"$Cast"))return;Object id=call(cast,"identity");long identity=number(call(id,"cast"));
        if(number(call(id,"owner"))!=s.ownerId)return;var snapshot=s.source(identity);if(snapshot==null)return;
        long frame=GuardianPoseSockets.frame();if(s.producerFrame!=frame){s.producerFrame=frame;s.producers.clear();}
        Object updated=call(work,"frame"),collected=call(updated,"collected"),particle=call(collected,"source");String tag=String.valueOf(call(particle,"tag"));int actualWork=s.localResources.produced(cast,collected);Layer layer=LAYERS.stream().filter(l->l.work()==actualWork).findFirst().orElse(null);if(layer==null)return;
        require(layer.particle().equals(tag),"Actual D860 Work owns its original particle");
        var slot=particle.getClass().getDeclaredMethod("requireSlot",int.class);slot.setAccessible(true);require(layer.cpu().equals(slot.invoke(particle,0))&&layer.material().equals(slot.invoke(particle,24)),"actual selected particle CPU/material slots");
        byte[] cpu=(byte[])call(call(collected,"cpuSource"),"originalSource");require(Byte.toUnsignedInt(cpu[0x154])==0&&Byte.toUnsignedInt(cpu[0x14E])==7&&!Boolean.TRUE.equals(call(updated,"gpuBirth")),"actual original CPU geometry0/category7 route");
        int live=0,births=0;for(Object group:(List<?>)call(updated,"groups")){live+=((List<?>)field(group,"records")).size();births+=((Number)field(group,"newBirths")).intValue();}
        long serial=number(stat("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt","pendingSerial"));require(serial>0,"actual source frame owns the submitted draw");
        var facts=new LinkedHashMap<String,Object>();facts.put("work",layer.work());facts.put("particle",tag);facts.put("CPU",layer.cpu());facts.put("material",layer.material());facts.put("owner",s.ownerId);facts.put("owner_uuid",s.owner.toString());facts.put("cast",identity);
        facts.put("world_frame",frame);facts.put("source_submit_serial",serial);facts.put("actual_CPU_records",live);facts.put("actual_CPU_births",births);facts.put("actual_resolution_group",Byte.toUnsignedInt(cpu[0x151]));facts.put("actual_source_time_seconds",snapshot.get("source_time_seconds"));facts.put("actual_effect_identity",StartupResourceProbe.effectIdentity(call(collected,"effect")));
        facts.put("actual_placement_rows",s.placementFacts(snapshot,layer,frame,births,collected,work));facts.put("actual_collector_birth_poses",raw(call(collected,"poses")));facts.put("actual_location_source",raw(call(call(collected,"locations"),"source")));facts.put("actual_work_already_ended",count(snapshot,"work_ends",layer.work())>0);facts.put("actual_returned_rasters",rasters.size());
        s.producerRows.add(facts);if(live>0){s.cpuSeen.add(layer.work());if(Boolean.TRUE.equals(facts.get("actual_work_already_ended")))s.tailSeen.add(layer.work());}
        for(Object raster:rasters)if(layer.material().equals(call(raster,"material"))){Object geometry=call(raster,"geometry");s.producers.put(geometry,new Producer(layer,identity,frame,serial,geometry,((Number)snapshot.get("source_time_seconds")).doubleValue(),facts));}
    }catch(Throwable e){s.errors.add(e.toString());}}
    private void captureFrame()throws ReflectiveOperationException{Object f=stat("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt","latest");if(f==null)return;long serial=number(call(f,"serial"));if(frameKeys.contains(serial))return;
        for(Object r:(List<?>)stat("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer","particleReceipts")){
            Object id=call(r,"cast");long cast=number(call(id,"cast"));if(number(call(id,"owner"))!=ownerId||number(call(r,"frameSerial"))!=serial||source(cast)==null)continue;
            for(var layer:LAYERS)if(((Collection<?>)call(r,"cpuTags")).contains(layer.particle())&&((Collection<?>)call(r,"rasterTags")).contains(layer.material())){
                boolean submission=false;for(Object sub:(Collection<?>)call(f,"submissions"))if("particles".equals(call(sub,"domain"))&&"Raster".equals(call(sub,"stage"))&&layer.material().equals(call(sub,"material"))&&number(call(sub,"commands"))>0&&number(call(sub,"elements"))>0)submission=true;
                if(submission&&producerRows.stream().anyMatch(p->number(p.get("source_submit_serial"))==serial&&number(p.get("cast"))==cast&&number(p.get("work"))==layer.work()&&number(p.get("actual_CPU_records"))>0))glSeen.add(layer.work());}
            frames.add(Map.of("serial",serial,"world_frame",GuardianPoseSockets.frame(),"owner_uuid",owner.toString(),"cast",cast,"actual_particle_receipt",raw(r),"actual_completed_frame",raw(f)));
            frameKeys.add(serial);lastLiveSerial=serial;lastLiveWorldFrame=GuardianPoseSockets.frame();lastCpuLive=(int)number(call(r,"cpuLive"));
        }
    }
    public static void pixelBegin(Object draw){var s=current;if(s==null)return;s.draw=null;if(s.finished)return;try{Object g=call(draw,"geometry");var p=s.producers.get(g);if(p!=null&&p.frame()==GuardianPoseSockets.frame()&&p.layer().material().equals(call(draw,"material")))s.draw=new Draw(p,draw);}catch(Throwable e){s.errors.add(e.toString());}}
    public static void pixelEnd(){if(current!=null)current.draw=null;}
    private static Map<String,Object> boundInputs(Object device,Object geometry)throws ReflectiveOperationException{
        Object pipeline=field(device,"boundRaster");var out=new LinkedHashMap<String,Object>();out.put("pipeline",call(pipeline,"pipeline"));var stages=new LinkedHashMap<String,Object>();
        for(String stage:List.of("vertex","pixel")){Object program=call(pipeline,stage),source=call(program,"source");int id=(int)number(call(program,"program"));
            var uniforms=new LinkedHashMap<String,Object>();var matcher=Pattern.compile("\\b(C_cb(?:0|1|12)\\[\\d+\\])").matcher(String.valueOf(call(source,"originalWrapper")));var names=new LinkedHashSet<String>();while(matcher.find())names.add(matcher.group(1));
            for(String name:names){int location=GL20.glGetUniformLocation(id,name);if(location>=0){float[] value=new float[4];GL20.glGetUniformfv(id,location,value);uniforms.put(name,value);}}
            stages.put(stage,Map.of("actual_program",id,"material",call(source,"material"),"wrapper_sha256",call(source,"wrapperSha256"),"actual_active_original_uniform_rows",uniforms));}
        out.put("actual_bound_stages",stages);var attributes=new ArrayList<Map<String,Object>>();int old=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        try{for(Object a:(List<?>)call(geometry,"vertices")){var row=new LinkedHashMap<String,Object>();for(String k:List.of("semantic","sourceBuffer","components","glType","stride","offset","divisor"))row.put(k,call(a,k));
                if(number(row.get("glType"))==GL11.GL_FLOAT){float[] value=new float[(int)number(row.get("components"))];GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,(int)number(row.get("sourceBuffer")));GL15.glGetBufferSubData(GL15.GL_ARRAY_BUFFER,number(row.get("offset")),value);row.put("actual_first_record",value);}attributes.add(row);}}
        finally{GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,old);}out.put("actual_vertex_streams",attributes);return out;
    }
    public static Object pixelBefore(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){var s=current;if(s==null||s.finished||s.draw==null)return null;var d=s.draw;var p=d.source();int work=p.layer().work();
        if(s.rgbSeen.contains(work)||s.attempts.getOrDefault(work,0)>=2||s.attempts.getOrDefault(work,0)==1&&p.seconds()-s.firstAttemptAge.get(work)<.05)return null;
        try{Object g=p.geometry();require(count>0&&instances>0&&number(call(g,"mode"))==mode&&number(call(g,"count"))==count&&number(call(g,"instances"))==instances,"actual Fists GL draw matches the returned owned geometry");
            if(indexed)require(call(g,"indexBuffer")!=null&&number(call(g,"indexType"))==type&&number(call(g,"indexOffset"))==offset&&number(call(g,"baseVertex"))==base,"actual indexed source geometry");else require(call(g,"indexBuffer")==null&&number(call(g,"first"))==first,"actual source array geometry");
            Object targets=call(d.actual(),"targets");int fbo=(int)number(call(targets,"framebuffer"));require(fbo==GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),"actual source draw FBO");
            int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);require(viewport[2]>0&&viewport[3]>0,"actual source viewport dimensions");
            var formats=new ArrayList<Map<String,Object>>();var rgbAttachments=new ArrayList<Integer>();int index=0;
            for(Object a:(List<?>)call(targets,"colors")){Object v=call(a,"actualView");int texture=(int)number(call(v,"texture")),level=(int)number(call(a,"level"));int fmt=GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_INTERNAL_FORMAT);
                int red=GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_RED_SIZE),green=GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_GREEN_SIZE),blue=GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_BLUE_SIZE);
                var row=new LinkedHashMap<String,Object>();row.put("attachment",index);row.put("texture",texture);row.put("internal_format",fmt);row.put("component_bits_RGB",List.of(red,green,blue));row.put("blend_enabled",GL30.glIsEnabledi(GL11.GL_BLEND,index));
                row.put("blend_RGB",List.of(GL30.glGetIntegeri(GL14.GL_BLEND_SRC_RGB,index),GL30.glGetIntegeri(GL14.GL_BLEND_DST_RGB,index),GL30.glGetIntegeri(GL20.GL_BLEND_EQUATION_RGB,index)));formats.add(row);if(red>0&&green>0&&blue>0)rgbAttachments.add(index);index++;}
            require(!rgbAttachments.isEmpty(),"actual category7 source target has an RGB-capable attachment");long bytes=(long)viewport[2]*viewport[3]*8*2*rgbAttachments.size();if(s.pendingBytes+bytes>MAX_PENDING)return null;
            var facts=new LinkedHashMap<String,Object>(p.facts());facts.putAll(boundInputs(device,g));facts.put("actual_target_formats",formats);facts.put("actual_target_size",List.of(call(targets,"originalWidth"),call(targets,"originalHeight")));facts.put("actual_full_draw_viewport",viewport.clone());facts.put("actual_GL_arguments",List.of(indexed,mode,first,count,type,offset,base,instances));
            int[] attachments=rgbAttachments.stream().mapToInt(Integer::intValue).toArray(),before=new int[attachments.length],after=new int[attachments.length];var r=new Read(p,fbo,viewport,attachments,before,after,facts,System.nanoTime(),bytes);
            try{for(int a=0;a<attachments.length;a++){before[a]=allocate(viewport);after[a]=allocate(viewport);read(r,a,before[a]);}}catch(Throwable e){release(r);throw e;}
            s.pendingBytes+=bytes;s.attempts.merge(work,1,Integer::sum);s.firstAttemptAge.putIfAbsent(work,p.seconds());return r;
        }catch(Throwable e){s.errors.add(e.toString());return null;}}
    private static int allocate(int[] v){int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING),id=GL15.glGenBuffers();try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,id);GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER,(long)v[2]*v[3]*8,GL15.GL_STREAM_READ);return id;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static void read(Read r,int a,int pbo){int oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);int[] props={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SWAP_BYTES},saved=new int[props.length];for(int i=0;i<props.length;i++)saved[i]=GL11.glGetInteger(props[i]);
        try{for(int i=0;i<props.length;i++)GL11.glPixelStorei(props[i],i==0?4:0);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,r.fbo());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0+r.attachments()[a]);var v=r.viewport();GL11.glReadPixels(v[0],v[1],v[2],v[3],GL11.GL_RGBA,GL30.GL_HALF_FLOAT,0L);}
        finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);GL11.glReadBuffer(oldBuffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);for(int i=0;i<props.length;i++)GL11.glPixelStorei(props[i],saved[i]);}}
    public static void pixelAfter(Object token){if(!(token instanceof Read r))return;var s=current;try{for(int i=0;i<r.after().length;i++)read(r,i,r.after()[i]);long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);require(fence!=0,"actual post-draw readback fence");s.pending.add(new Pending(r,fence));if(s.firstActualGl==null){
            var proof=new LinkedHashMap<String,Object>();for(String key:List.of("work","particle","CPU","material","owner","owner_uuid","cast","world_frame","source_submit_serial","actual_source_time_seconds"))proof.put(key,r.facts().get(key));
            proof.put("actual_original_GL_returned",true);proof.put("actual_target_formats",r.facts().get("actual_target_formats"));proof.put("actual_full_draw_viewport",r.facts().get("actual_full_draw_viewport"));s.firstActualGl=proof;
        }}catch(Throwable e){s.errors.add(e.toString());release(r);s.pendingBytes-=r.bytes();}}
    public static void pixelDiscard(Object token){if(token instanceof Read r){release(r);if(current!=null){current.pendingBytes-=r.bytes();current.errors.add("Original source GL draw threw");}}}
    private static short[] download(int pbo,int count){int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);short[] v=new short[count];GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER,0L,v);return v;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static float half(short value){int u=value&65535,s=(u&32768)<<16,e=(u>>>10)&31,m=u&1023;if(e==0)return Math.copySign(Math.scalb((float)m,-24),(u&32768)==0?1f:-1f);return Float.intBitsToFloat(s|(e==31?0x7f800000|(m<<13):((e+112)<<23)|(m<<13)));}
    private static void release(Read r){for(int x:r.before())if(x!=0)GL15.glDeleteBuffers(x);for(int x:r.after())if(x!=0)GL15.glDeleteBuffers(x);}
    private void poll(){if(!RenderSystem.isOnRenderThread())return;for(var p:List.copyOf(pending)){int status=GL32.glClientWaitSync(p.fence(),0,0);if(status!=GL32.GL_ALREADY_SIGNALED&&status!=GL32.GL_CONDITION_SATISFIED){if(status==GL32.GL_WAIT_FAILED||System.nanoTime()-p.read().started()>10_000_000_000L){errors.add("Source PBO fence failed/timed out; no RGB inferred");GL32.glDeleteSync(p.fence());release(p.read());pendingBytes-=p.read().bytes();pending.remove(p);}continue;}
            try{finishRead(p.read());}catch(Throwable e){errors.add(e.toString());}finally{GL32.glDeleteSync(p.fence());release(p.read());pendingBytes-=p.read().bytes();pending.remove(p);}}}
    private void finishRead(Read r){var stats=new ArrayList<Map<String,Object>>();boolean contribution=false,positiveContribution=false,negativeContribution=false;int values=r.viewport()[2]*r.viewport()[3]*4;
        for(int a=0;a<r.before().length;a++){short[] before=download(r.before()[a],values),after=download(r.after()[a],values);long changed=0,positive=0,negative=0,nonfinite=0;float min=0,max=0,peakAfter=0;
            for(int i=0;i<values;i+=4){boolean any=false;for(int c=0;c<3;c++){float x=half(before[i+c]),y=half(after[i+c]);if(!Float.isFinite(x)||!Float.isFinite(y)){nonfinite++;continue;}float delta=y-x;min=Math.min(min,delta);max=Math.max(max,delta);peakAfter=Math.max(peakAfter,y);if(delta!=0){any=true;if(delta>0)positive++;else negative++;}}if(any)changed++;}
            stats.add(Map.of("attachment",r.attachments()[a],"changed_RGB_pixels",changed,"positive_RGB_delta_channels",positive,"negative_RGB_delta_channels",negative,"minimum_signed_delta",min,"maximum_signed_delta",max,"maximum_after_RGB",peakAfter,"nonfinite_RGB_channels",nonfinite));
            contribution|=changed>0&&nonfinite==0;positiveContribution|=positive>0&&nonfinite==0;negativeContribution|=negative>0&&nonfinite==0;}
        var row=new LinkedHashMap<String,Object>(r.facts());row.put("attachment_RGB_deltas",stats);row.put("observed_finite_nonzero_RGB_contribution",contribution);row.put("positive_HDR_RGB_delta_observed",positiveContribution);row.put("negative_HDR_RGB_delta_observed",negativeContribution);row.put("RGB_contribution_class",positiveContribution?(negativeContribution?"mixed_positive_and_darkening":"positive"):negativeContribution?"darkening":"none");row.put("alpha_excluded",true);row.put("readback_conversion","RGBA/HALF_FLOAT; actual storage formats recorded separately");row.put("asynchronous_PBO",true);row.put("zero_timeout_poll",true);row.put("no_draw_replay",true);row.put("visual_acceptance",false);pixels.add(row);
        if(contribution)rgbSeen.add(r.source().layer().work());}
    private void requestPicture()throws ReflectiveOperationException{
        long actualFrame=GuardianPoseSockets.frame();
        if(pictureQueued||lastLiveWorldFrame!=actualFrame||lastCpuLive<=0)return;
        var actualWorks=producerRows.stream().filter(r->number(r.get("world_frame"))==actualFrame&&number(r.get("actual_CPU_records"))>0&&glSeen.contains((int)number(r.get("work")))).toList();
        if(actualWorks.isEmpty())return;
        var mc=Minecraft.getInstance();require(mc.options.getCameraType()==net.minecraft.client.CameraType.THIRD_PERSON_BACK,"normal standing TP view retained");
        var output=(java.nio.file.Path)field(ArcIntegrationClientSmoke.class,"output");require(output!=null,"existing evidence output directory");
        var path=output.resolve("fists-start-shared-F-normal-frame-"+actualFrame+".png");
        var capture=ArcIntegrationClientSmoke.class.getDeclaredMethod("queueScreenshot",java.nio.file.Path.class);capture.setAccessible(true);capture.invoke(null,path);
        pictureQueued=true;pictureFrame=actualFrame;
        var fact=new LinkedHashMap<String,Object>();fact.put("path",path.toString());fact.put("source_world_frame",actualFrame);fact.put("final_capture_frame",GuardianPoseSockets.frame());
        fact.put("source_submit_serial",lastLiveSerial);fact.put("actual_source_work_rows",List.copyOf(actualWorks));fact.put("first_eligible_actual_GL_frame",true);
        fact.put("waited_for_all_six_or_async_RGB",false);fact.put("normal_camera_unchanged",true);fact.put("visual_acceptance",false);photos.add(fact);
    }
    /** Shared passive query for the selected D860 Works. Only original weak
     * generation/handle values survive a sample; no production object is retained. */
    static final class StartupResourceProbe {
        private final Set<Integer> works;
        private final Map<Long,Integer> effectWorks=new LinkedHashMap<>();
        StartupResourceProbe(Collection<Integer> selectedWorks){works=Set.copyOf(selectedWorks);}
        private static long effectKey(Object effect)throws ReflectiveOperationException{return number(call(field(effect,"identity"),"packed"));}
        static Map<String,Object> effectIdentity(Object effect)throws ReflectiveOperationException{
            long key=effectKey(effect);return Map.of("generation",(int)key,"pool_handle",(int)(key>>>32));
        }
        private int observeEntry(Object cast,Object entry,Object effect)throws ReflectiveOperationException{
            require(field(entry,"effect")==effect,"Collector and batch must reference the same actual effect object");
            Object phase=field(field(entry,"owner"),"phase");if(phase!=field(cast,"scene"))return -1;
            Object request=field(entry,"request");int work=(int)number(call(request,"workIndex"));if(!works.contains(work))return -1;
            require((int)number(call(call(request,"definition"),"sequence"))==0x80C3D860,"Selected effect belongs to the original D860 sequence");
            long key=effectKey(effect);Integer prior=effectWorks.putIfAbsent(key,work);
            require(prior==null||prior==work,"Original effect identity cannot cross startup Works");return work;
        }
        int produced(Object cast,Object collected)throws ReflectiveOperationException{
            Object effect=call(collected,"effect");int handle=(int)number(call(field(effect,"identity"),"poolHandle"));
            Object entry=((Map<?,?>)field(call(cast,"particles"),"entries")).get(handle);
            require(entry!=null,"Actual returned particle still has its allocator entry");return observeEntry(cast,entry,effect);
        }
        private Map<Integer,Integer> zeroCounts(){var counts=new LinkedHashMap<Integer,Integer>();for(int work:works.stream().sorted().toList())counts.put(work,0);return counts;}
        private Map<String,Object> sample(UUID owner,int ownerId,long paid)throws ReflectiveOperationException{
            Object cast=null;
            for(var row:((Map<?,?>)field(Class.forName(PRESENT),"CASTS")).entrySet()){
                Object key=row.getKey();if(!owner.equals(call(key,"owner"))||number(call(key,"parent"))!=GuardianActionIdentity.cast(paid))continue;
                Object candidate=row.getValue(),identity=call(candidate,"identity");
                require(number(call(identity,"owner"))==ownerId&&number(call(identity,"cast"))==paid,"Exact live paid startup carrier required");
                require(cast==null,"One actual paid carrier only");cast=candidate;
            }
            if(cast==null)return Map.of();
            var entries=zeroCounts();var records=zeroCounts();
            for(Object entry:((Map<?,?>)field(call(cast,"particles"),"entries")).values()){
                int work=observeEntry(cast,entry,field(entry,"effect"));if(work>=0)entries.merge(work,1,Integer::sum);
            }
            Object session=field(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer"),"session"),collectorState=null;
            if(session!=null)collectorState=((Map<?,?>)field(field(session,"particles"),"casts")).get(cast);
            if(collectorState!=null)for(var row:((Map<?,?>)field(field(collectorState,"records"),"effects")).entrySet()){
                Object effect=row.getKey();Integer work=effectWorks.get(effectKey(effect));if(work==null)continue;
                require(field(row.getValue(),"identity")==effect,"CPU state must retain this actual allocator effect identity");
                for(Object group:(Collection<?>)field(row.getValue(),"groups"))records.merge(work,((Collection<?>)field(group,"records")).size(),Integer::sum);
            }
            var observed=new ArrayList<Map<String,Object>>();for(var entry:effectWorks.entrySet())observed.add(Map.of("work",entry.getValue(),"generation",(int)(long)entry.getKey(),"pool_handle",(int)(entry.getKey()>>>32)));
            var out=new LinkedHashMap<String,Object>();out.put("source_sequence","80C3D860");out.put("selected_works",works.stream().sorted().toList());
            out.put("published_entries_by_Work",entries);out.put("CPU_records_by_Work",records);out.put("observed_original_effect_identities",List.copyOf(observed));
            out.put("selected_published_entries",entries.values().stream().mapToInt(Integer::intValue).sum());out.put("selected_CPU_records",records.values().stream().mapToInt(Integer::intValue).sum());
            out.put("all_selected_Work_effects_observed",effectWorks.values().containsAll(works));out.put("paid_carrier_present",true);out.put("collector_carrier_present",collectorState!=null);
            out.put("observation_is_passive",true);out.put("whole_paid_carrier_release_required",false);return Map.copyOf(out);
        }
        void observeCleanup(UUID owner,int ownerId,long paid,Map<String,Object> live,boolean hostActive,int pending,long tick,long frame,List<Map<String,Object>> rows)throws ReflectiveOperationException{
            if(rows.stream().anyMatch(r->number(r.get("client_tick"))==tick))return;var local=sample(owner,ownerId,paid);if(local.isEmpty())return;
            boolean ended=works.stream().allMatch(work->count(live,"work_starts",work)==1&&count(live,"work_ends",work)==1);
            boolean drained=ended&&Boolean.TRUE.equals(local.get("all_selected_Work_effects_observed"))&&number(local.get("selected_published_entries"))==0&&number(local.get("selected_CPU_records"))==0;
            var row=new LinkedHashMap<String,Object>();row.put("client_tick",tick);row.put("world_frame",frame);row.put("reason",drained?"selected_startup_Work_resources_drained":"selected_startup_Work_resources_live");
            row.put("local_resources",local);row.put("selected_Work_callbacks_complete",ended);row.put("selected_Work_resources_drained",drained);row.put("pending_PBOs",pending);row.put("hard_STOP_exercised",false);row.put("host_still_active",hostActive);rows.add(Map.copyOf(row));
        }
        static boolean drainedForTwoTicks(List<Map<String,Object>> rows){
            long previous=Long.MIN_VALUE;int quiet=0;
            for(var row:rows){long tick=number(row.get("client_tick"));boolean drained=Boolean.TRUE.equals(row.get("selected_Work_resources_drained"))&&number(row.get("pending_PBOs"))==0&&Boolean.TRUE.equals(row.get("host_still_active"));
                quiet=drained?(previous!=Long.MIN_VALUE&&tick==previous+1?quiet+1:1):0;previous=tick;}
            return quiet>=2;
        }
    }
    private void observeCleanup()throws ReflectiveOperationException{if(paidIdentity==0)return;var row=source(paidIdentity);var p=Minecraft.getInstance().player;if(row==null||Boolean.TRUE.equals(row.get("stopped"))||p==null||p.level()!=level)return;
        localResources.observeCleanup(owner,ownerId,paidIdentity,row,hostActive,pending.size(),p.level().getGameTime(),GuardianPoseSockets.frame(),cleanup);}
    public static Map<String,Object> receipt(){return current==null?Map.of("case",FEATURE,"attempted",false,"complete",false,"all_logic_passed",false):current.result;}
    public static Map<String,Object> finish(){return finish(null);}
    public static Map<String,Object> finish(String externalFailure){var s=current;
        if(s==null)return receipt();if(s.finished)return s.result;if(externalFailure!=null)s.errors.add("Standing/Main interruption: "+externalFailure);
        try{s.poll();s.captureSnapshots();s.captureFrame();s.observeCleanup();
            require(s.paidIdentity!=0&&s.paidParents.equals(Set.of(GuardianActionIdentity.cast(s.paidIdentity))),"same single real paid standing F");
            var live=s.source(s.paidIdentity);require(live!=null&&number(live.get("inventory_hash"))==119041299L&&"80C3D860".equals(live.get("source_sequence")),"actual Fists selected source owner/sequence");
            for(var l:LAYERS){require(s.cpuSeen.contains(l.work())&&s.glSeen.contains(l.work())&&s.rgbSeen.contains(l.work())&&s.tailSeen.contains(l.work()),"actual CPU/GL/signed RGB/independent Work tail "+l.work());
                require(count(live,"work_starts",l.work())==1&&count(live,"work_ends",l.work())==1,"each selected original Work started/ended once "+l.work());}
            require(!Boolean.TRUE.equals(live.get("stopped"))&&s.hostActive,"whole paid carrier remains live after the selected startup Works end");
            require(StartupResourceProbe.drainedForTwoTicks(s.cleanup),"selected startup effect entries and CPU records naturally drained over two consecutive ticks while paid standing remains active");
            require(s.pictureQueued&&!s.photos.isEmpty(),"first eligible actual GL frame normal picture captured");
            Object writes=field(ArcIntegrationClientSmoke.class,"actualImageWrites");
            for(var photo:s.photos){require(number(photo.get("source_world_frame"))==number(photo.get("final_capture_frame")),"normal main-target pixels read on exact actual source frame");
                boolean saved=false;for(Object value:(Collection<?>)writes){var row=(Map<?,?>)value;if(Objects.equals(row.get("path"),photo.get("path"))&&Boolean.TRUE.equals(row.get("success"))&&number(row.get("source_capture_frame"))==number(photo.get("source_world_frame")))saved=true;}
                require(saved,"same-frame immutable normal pixels successfully written to PNG");}
            require(s.pending.isEmpty(),"actual PBO observations drained");
        }catch(Throwable error){s.errors.add(error.toString());}
        var cameraEvidence=s.camera.finish(s.paidIdentity,s.paidParents);
        if(!Boolean.TRUE.equals(cameraEvidence.get("all_logic_passed")))s.errors.add("Actual source camera: "+cameraEvidence.get("failure"));
        var out=new LinkedHashMap<String,Object>();out.put("actual_source_camera_Work21",cameraEvidence);out.put("case",FEATURE);out.put("attempted",true);out.put("complete",true);out.put("all_logic_passed",s.errors.isEmpty());out.put("failure",s.errors.isEmpty()?null:String.join("; ",s.errors));
        out.put("owner_id",s.ownerId);out.put("owner_uuid",s.owner.toString());out.put("actual_paid_F_identity",s.paidIdentity);out.put("actual_paid_parent_casts",Set.copyOf(s.paidParents));out.put("arm_server_tick",s.armTick);
        out.put("paid_server_snapshots",List.copyOf(s.paid));out.put("actual_source_snapshots",List.copyOf(s.snapshots));out.put("actual_work_producers",List.copyOf(s.producerRows));out.put("actual_completed_source_frames",List.copyOf(s.frames));
        out.put("actual_per_material_HDR",List.copyOf(s.pixels));out.put("actual_cleanup",List.copyOf(s.cleanup));out.put("cleanup_scope","D860 selected Work effect entries and CPU record groups");out.put("whole_paid_carrier_release_required",false);out.put("actual_picture_requests",List.copyOf(s.photos));out.put("new_paid_F_requests",0);out.put("loadout_or_element_changes",0);
        out.put("maximum_attempts_per_Work",2);out.put("pending_PBOs",s.pending.size());out.put("pending_PBO_byte_budget",MAX_PENDING);out.put("CPU_observed_works",Set.copyOf(s.cpuSeen));out.put("GL_observed_works",Set.copyOf(s.glSeen));
        out.put("signed_RGB_contribution_works",Set.copyOf(s.rgbSeen));out.put("independent_Work_tail_works",Set.copyOf(s.tailSeen));out.put("host_still_active_at_finish",s.hostActive);
        out.put("hard_STOP_exercised",false);out.put("native_full_super_and_runtime_selector_recovered",false);out.put("MC_paid_F_and_joint_correspondence_adapter",true);
        out.put("original_standing_165_frame_body_checks_changed",false);out.put("original_feature_count_changed",false);out.put("visual_acceptance",false);out.put("audible_acceptance",false);
        s.result=out;s.finished=true;for(var pending:List.copyOf(s.pending)){GL32.glDeleteSync(pending.fence());release(pending.read());}s.pending.clear();s.pendingBytes=0;
        ArcNativeStandaloneReceipt.save("fists-start-source-observer",out);return out;
    }
}
