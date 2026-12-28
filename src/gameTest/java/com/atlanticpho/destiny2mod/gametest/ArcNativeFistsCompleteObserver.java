package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.opengl.*;

/** Passive full-owner facts. Every GL/PBO/PCM row is downstream of the one
 * real production call. No sampler, source clock, producer, draw, stream or
 * lifecycle operation is invoked again to obtain evidence. */
public final class ArcNativeFistsCompleteObserver {
    private static final String RENDER="com.atlanticpho.destiny2mod.client.render.";
    private static final String CENSUS_SHA256="0e9ee69f42137d2de29447b015c0208ce308991744557c2d19c5adc4ee97d119";
    private static final long MAX_PENDING=192L*1024*1024;
    private static final JsonObject CENSUS=load();
    private record Producer(Object geometry,long frame,Map<String,Object> facts){}
    private record Scope(String kind,String key,String material,Object geometry,Map<String,Object> facts){}
    private record Device(int vao,Object framebuffer){}
    private record Read(Scope scope,int fbo,int[] viewport,int[] before,int[] after,List<Map<String,Object>> attachments,
        Map<String,Object> facts,long started,long bytes){}
    private record Pending(Read read,long fence){}
    private record RasterQuery(int name, Read draw) {}
    private final List<RasterQuery> rasterQueries=new ArrayList<>();
    private final Set<String> hasRasterSamples=new HashSet<>();
    private final Set<String> capturedParticleInputs=new HashSet<>();
    private final Map<String,Long> rasterFrames=new HashMap<>();
    private RasterQuery activeQuery;

    private Read measureRaster(Read draw) {
        String channel=draw.scope().key();
        long frame=GuardianPoseSockets.frame();
        if(hasRasterSamples.contains(channel) && draw.before().length==0)return draw;
        if(Objects.equals(rasterFrames.get(channel),frame) && draw.before().length==0)return draw;
        for(int target:new int[]{GL15.GL_SAMPLES_PASSED,GL33.GL_ANY_SAMPLES_PASSED,GL43.GL_ANY_SAMPLES_PASSED_CONSERVATIVE})
            if(GL15.glGetQueryi(target,GL15.GL_CURRENT_QUERY)!=0)return draw;
        var query=new RasterQuery(GL15.glGenQueries(),draw);
        GL15.glBeginQuery(GL15.GL_SAMPLES_PASSED,query.name());
        activeQuery=query;
        rasterFrames.put(channel,frame);
        return draw;
    }
    private void endRaster(Read draw, boolean completed) {
        var query=activeQuery;
        if(query==null || query.draw()!=draw)return;
        GL15.glEndQuery(GL15.GL_SAMPLES_PASSED);
        activeQuery=null;
        if(completed)rasterQueries.add(query);
        else GL15.glDeleteQueries(query.name());
    }
    private void pollRaster() {
        var iterator=rasterQueries.iterator();
        while(iterator.hasNext()){
            var query=iterator.next();
            if(GL15.glGetQueryObjecti(query.name(),GL15.GL_QUERY_RESULT_AVAILABLE)==0)continue;
            long samples=Integer.toUnsignedLong(GL15.glGetQueryObjectui(query.name(),GL15.GL_QUERY_RESULT));
            query.draw().facts().put("actual_samples_passing_depth_and_stencil",samples);
            if(samples>0)hasRasterSamples.add(query.draw().scope().key());
            GL15.glDeleteQueries(query.name());
            iterator.remove();
        }
    }
    private record Body(String material,Map<String,Object> facts){}
    private final IdentityHashMap<Object,Producer> producers=new IdentityHashMap<>();
    private final IdentityHashMap<Object,Device> devices=new IdentityHashMap<>();
    private final Deque<Body> bodies=new ArrayDeque<>();
    private final Deque<Object> projectionOrder=new ArrayDeque<>();
    private final List<Pending> pending=new ArrayList<>();
    private final List<Map<String,Object>> frames=new ArrayList<>(),producerRows=new ArrayList<>(),pixels=new ArrayList<>(),draws=new ArrayList<>(),cleanups=new ArrayList<>(),skins=new ArrayList<>(),pcm=new ArrayList<>(),projectionReturns=new ArrayList<>();
    private final List<JsonObject> sourceSnapshots=new ArrayList<>();
    private final List<Map<String,Object>> colourFeedbackRows=new ArrayList<>();
    public static void colourFeedback(List<?> feedback,Object parameters){
        var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||s.paid==0)return;
        try{
            var entries=new ArrayList<Map<String,Object>>();
            for(var value:feedback){
                Object source=call(value,"source");var row=new LinkedHashMap<String,Object>();
                row.put("resource",hex((int)number(call(source,"resource"))));
                row.put("source_start_ticks",call(source,"sourceStartTicks"));
                row.put("first",call(source,"first"));row.put("second",call(source,"second"));
                entries.add(row);
            }
            var row=new LinkedHashMap<String,Object>();row.put("actual_frame",GuardianPoseSockets.frame());
            row.put("actual_paid_identity",s.paid);row.put("sampled_entries",entries);
            row.put("actual_overlay_providers",call(parameters,"overlayProviders"));
            row.put("actual_colour_matrix",call(parameters,"colourMatrix"));
            row.put("clock_or_curve_resampled",false);s.colourFeedbackRows.add(row);
        }catch(ReflectiveOperationException e){s.errors.add("actual colour feedback observer: "+e);}
    }
    private JsonObject retiredSummary;
    private final List<Map<String,Object>> work61Callbacks=new ArrayList<>();
    private final List<Map<String,Object>> work65Returns=new ArrayList<>();
    private final Map<String,Map<String,Object>> work65InputReads=new LinkedHashMap<>();
    private final Map<String,Map<String,Object>> work61ItemReads=new LinkedHashMap<>();
    private final Map<Long,Map<String,Object>> cameraFrames=new LinkedHashMap<>();
    private final ConcurrentLinkedQueue<Map<String,Object>> audioQueue=new ConcurrentLinkedQueue<>();
    private final List<NativeFistsHostFactPacket> facts=new ArrayList<>();private final List<String> errors=new ArrayList<>();
    private final Set<String> pixelChanged=new HashSet<>();private final Map<String,Integer> attempts=new HashMap<>();
    private final Map<String,Scope> selectedDraws=new LinkedHashMap<>();private final Map<String,Long> lastAttemptFrame=new HashMap<>();
    private volatile UUID owner;private volatile long paid;private long producerFrame=-1,lastSerial=-1,lastSnapshotFrame=-1,pendingBytes;private int caseIndex;private String caseName;private boolean forceSnapshot;private volatile boolean finished;
    private Scope actualDraw;private Read projectionAwaiting;private Map<String,Object> lastCleanup;
    private static JsonObject load(){try(var in=ArcNativeFistsCompleteObserver.class.getResourceAsStream("/data/destiny2mod/native_fists_complete_client_census.json")){
        if(in==null)throw new IllegalStateException("Complete current Fists source census missing");byte[] b=in.readAllBytes();
        if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(CENSUS_SHA256))throw new IllegalStateException("Complete current Fists census changed");
        var j=JsonParser.parseString(new String(b,StandardCharsets.UTF_8)).getAsJsonObject();if(j.get("source_sequences").getAsInt()!=47||j.get("source_Works").getAsInt()!=442)throw new IllegalStateException("Only the complete Fists source scope is admitted by this observer");return j;
    }catch(Exception e){throw new IllegalStateException(e);}}
    static Object field(Object o,String name)throws ReflectiveOperationException {Class<?> c=o instanceof Class<?> k?k:o.getClass();for(Class<?> at=c;at!=null;at=at.getSuperclass())try{var f=at.getDeclaredField(name);f.setAccessible(true);return f.get(o instanceof Class<?>?null:o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(c.getName()+"."+name);}
    static Object call(Object o,String name,Object...args)throws ReflectiveOperationException {Class<?> c=o instanceof Class<?> k?k:o.getClass();for(Class<?> at=c;at!=null;at=at.getSuperclass())for(var m:at.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length){m.setAccessible(true);return m.invoke(o instanceof Class<?>?null:o,args);}throw new NoSuchMethodException(c.getName()+"."+name);}
    private static Object stat(String type,String method)throws ReflectiveOperationException{return call(Class.forName(RENDER+type),method);}
    private static List<Map<String,Object>> passiveCameraSnapshot()throws ReflectiveOperationException {
        Class<?> type=Class.forName(RENDER+"NativeFistsActionCamera");var rows=new ArrayList<Map<String,Object>>();
        for(Object entry:((Map<?,?>)field(type,"ENTRIES")).values()){
            @SuppressWarnings("unchecked") var row=(Map<String,Object>)call(type,"snapshotEntry",entry);rows.add(row);
        }return List.copyOf(rows);
    }
    private static long number(Object o){return ((Number)o).longValue();}
    private static String hex(int value){return String.format("%08X",value);}
    private static Object actualAllocation(Object cast,Object sourceHost)throws ReflectiveOperationException {
        for(Object state:((Map<?,?>)field(Class.forName(RENDER+"NativeFistsHostFacts"),"STATES")).values()){
            Object runtime=field(state,"runtime");if(runtime==null||field(runtime,"paid")!=cast)continue;
            for(Object phase:(Collection<?>)field(runtime,"phases"))if(field(phase,"scene")==sourceHost||Boolean.TRUE.equals(field(phase,"isStartup"))&&field(cast,"scene")==sourceHost)return call(phase,"actualAllocation");
        }throw new IllegalStateException("Returned Fists producer has no identical actual paid source allocation");
    }
    private static void require(boolean value,String text){if(!value)throw new IllegalStateException(text);}
    private static JsonObject freeze(Map<String,Object> map){return JsonParser.parseString(ArcNativeReceiptJson.encode(map)).getAsJsonObject();}
    private boolean samePaid(long identity){return paid!=0&&GuardianActionIdentity.cast(identity)==GuardianActionIdentity.cast(paid);}
    public void begin(int index,String name,String uuid){require(pending.isEmpty(),"A prior actual PBO read is still pending");caseIndex=index;caseName=name;owner=UUID.fromString(uuid);paid=0;finished=false;facts.clear();frames.clear();cameraFrames.clear();producerRows.clear();pixels.clear();draws.clear();cleanups.clear();skins.clear();colourFeedbackRows.clear();sampledSkinChannels.clear();groundRows.clear();finalGroundParts.clear();groundSkinFrame=-1;groundCycles.clear();groundFrame=-1;movementInput="idle";pcm.clear();sourceSnapshots.clear();retiredSummary=null;work65Returns.clear();work65InputReads.clear();work61Callbacks.clear();work61ItemReads.clear();projectionReturns.clear();errors.clear();pixelChanged.clear();attempts.clear();lastAttemptFrame.clear();rasterFrames.clear();hasRasterSamples.clear();selectedDraws.clear();producers.clear();devices.clear();bodies.clear();projectionOrder.clear();audioQueue.clear();actualDraw=null;projectionAwaiting=null;lastCleanup=null;lastSerial=-1;lastSnapshotFrame=-1;forceSnapshot=true;}
    public void received(NativeFistsHostFactPacket p){if(finished||owner==null||!p.ownerUuid().equals(owner))return;
        if(p.kind()==NativeFistsHostFactPacket.PAID_START){if(paid==0)paid=p.paidIdentity();else if(paid!=p.paidIdentity())return;}
        if(paid!=p.paidIdentity())return;
        if(facts.stream().anyMatch(f->f.eventSequence()==p.eventSequence())){errors.add("Duplicate actual host fact "+p.eventSequence());return;}
        if(!facts.isEmpty()&&p.eventSequence()<=facts.getLast().eventSequence())errors.add("Regressed actual host fact sequence");facts.add(p);forceSnapshot=true;
    }
    public NativeFistsHostFactPacket paidStart(){return facts.stream().filter(f->f.kind()==NativeFistsHostFactPacket.PAID_START).findFirst().orElse(null);}
    public boolean fact(int kind,int action){return facts.stream().anyMatch(f->f.kind()==kind&&(action<0||f.mcAction()==action));}
    public long factCount(int kind){return facts.stream().filter(f->f.kind()==kind).count();}
    /** Actual server hurt result carried by the original contact packet.
     * A rejected/contact-only event remains recorded but earns no damage credit. */
    public boolean actualAcceptedContact(int action){return facts.stream().anyMatch(f->f.kind()==NativeFistsHostFactPacket.CONTACT&&f.mcAction()==action&&f.damageAccepted()&&samePaid(f.actionIdentity()));}
    public boolean actualAcceptedContactIdentity(long identity){return facts.stream().anyMatch(f->f.kind()==NativeFistsHostFactPacket.CONTACT&&f.actionIdentity()==identity&&f.damageAccepted());}
    public boolean samePaidAction(int action){return facts.stream().anyMatch(f->f.kind()==NativeFistsHostFactPacket.ACTION&&f.mcAction()==action&&samePaid(f.actionIdentity()));}
    public boolean airborneHeavyRequest(){return facts.stream().anyMatch(f->f.kind()==NativeFistsHostFactPacket.ACTION&&f.mcAction()==12&&f.airborneAtRequest());}
    public int pendingReads(){return pending.size()+rasterQueries.size();}
    public Map<String,Object> lastCleanup(){return lastCleanup;}
    public JsonObject sourceCensus(){return CENSUS.deepCopy();}
    public void failure(String error){errors.add(error);}
    public void finish(){finished=true;Runnable dispose=()->{for(var p:List.copyOf(pending)){GL32.glDeleteSync(p.fence());release(p.read());pending.remove(p);}for(var q:rasterQueries)GL15.glDeleteQueries(q.name());rasterQueries.clear();pendingBytes=0;};if(RenderSystem.isOnRenderThread())dispose.run();else RenderSystem.recordRenderCall(dispose::run);}
    /** Called after the real shared renderer completed this actual frame.
     * Snapshot is only called after the renderer has synchronized its world;
     * the observer cannot become the production world-change dispatcher. */
    public void frame(){if(finished||owner==null)return;try{pollRaster();poll();for(Map<String,Object> row;(row=audioQueue.poll())!=null;)pcm.add(row);
        var mc=Minecraft.getInstance();if(mc.level==null)return;observeRetirement();
        Object nativeWorld=field(Class.forName(RENDER+"NativeFistsHostFacts"),"world");if(nativeWorld!=mc.level){observeCleanup(GuardianPoseSockets.frame());return;}
        long frame=GuardianPoseSockets.frame();Object done=stat("NativeSolarFrameReceipt","latest");
        var camera=com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera.lastApplied();
        if(camera!=null&&camera.frame()==frame&&mc.player!=null&&owner.equals(mc.player.getUUID())&&camera.owner()==mc.player.getId())
            cameraFrames.put(frame,ArcNativeStartCameraWitness.applied(camera));
        if(done!=null){long serial=number(call(done,"serial"));if(serial!=lastSerial){lastSerial=serial;
            frames.add(Map.of("actual_frame",frame,"actual_client_world",mc.level.dimension().location().toString(),"actual_client_level_object",System.identityHashCode(mc.level),"serial",serial,"actual_final_frame",done));}}
        if(forceSnapshot||frame-lastSnapshotFrame>=12){var row=new LinkedHashMap<String,Object>();row.put("actual_frame",frame);row.put("actual_client_world",mc.level.dimension().location().toString());row.put("actual_client_level_object",System.identityHashCode(mc.level));
            row.put("actual_host_facts",stat("NativeFistsHostFacts","snapshot"));row.put("actual_body_units",stat("NativeFistsBodyMaterialStack","snapshot"));row.put("actual_camera_requests",passiveCameraSnapshot());row.put("actual_FOV",stat("NativeFistsCameraFov","snapshot"));
            Object pool=field(Class.forName(RENDER+"NativeFistsHostFacts"),"surfacePool");row.put("actual_surface_pool",pool==null?Map.of():call(pool,"snapshot"));
            row.put("actual_Work61_allocated_provider_passive_view",passiveWork61());row.put("actual_Work65_allocated_provider_passive_view",passiveWork65());
            row.put("actual_movement_particle_inputs",passiveMovementParticles());
            sourceSnapshots.add(freeze(row));lastSnapshotFrame=frame;forceSnapshot=false;}
        observeCleanup(frame);
    }catch(Throwable error){errors.add("complete frame observer: "+error);}}
    /** Read existing production samples and records; never evaluate a graph,
     * advance an emitter or allocate a production context for observation. */
    private Map<String,Object> passiveMovementParticles()throws ReflectiveOperationException {
        var out=new LinkedHashMap<String,Object>();var mc=Minecraft.getInstance();
        var actor=mc.level.getPlayerByUUID(owner);if(actor==null)return out;
        out.put("game_tick",mc.level.getGameTime());out.put("owner",owner.toString());
        out.put("position",new double[]{actor.getX(),actor.getY(),actor.getZ()});
        out.put("previous_tick_position",new double[]{actor.xo,actor.yo,actor.zo});
        out.put("pending_delta",new double[]{actor.getDeltaMovement().x,actor.getDeltaMovement().y,actor.getDeltaMovement().z});
        out.put("on_ground",actor.onGround());out.put("input",movementInput);
        Object bindings=field(Class.forName(RENDER+"NativeFistsHostFacts"),"bindings");
        if(bindings!=null)for(Object entry:((Map<?,?>)field(bindings,"allocations")).values()){
            Object cached=field(entry,"entityFrame");if(cached==null)continue;
            var controlled=(net.minecraft.world.entity.Entity)call(field(entry,"allocation"),"controlledActor");
            var facts=Map.<String,Object>of("actual_controlled_source_actor_uuid",controlled.getUUID().toString(),
                "actual_frame",field(entry,"entityFrameIndex"),"providers",call(cached,"providers"));
            if(owner.toString().equals(facts.get("actual_controlled_source_actor_uuid"))){
                out.put("cached_actual_body_input",facts);break;
            }
        }
        var rows=new ArrayList<Map<String,Object>>();
        Object session=field(Class.forName(RENDER+"NativeSolarMcRenderer"),"session");
        if(session!=null)for(var entry:((Map<?,?>)field(field(session,"particles"),"casts")).entrySet()){
            Object cast=entry.getKey();if(!cast.getClass().getName().equals(RENDER+"NativeFistsStartPresentation$Cast")||!samePaid(number(call(call(cast,"identity"),"cast"))))continue;
            for(Object effect:((Map<?,?>)field(field(entry.getValue(),"records"),"effects")).values()){
                Object identity=field(effect,"identity");if(number(field(identity,"particle"))!=(int)0x80C3D7FA)continue;
                for(Object group:(Collection<?>)field(effect,"groups"))for(Object record:(Collection<?>)field(group,"records")){
                    Object state=field(record,"state");var row=new LinkedHashMap<String,Object>();
                    row.put("record_identity",System.identityHashCode(record));
                    row.put("age",call(state,"originalUncheckedScalar",42));
                    row.put("lifetime",call(state,"originalUncheckedScalar",5));
                    row.put("source_position",call(state,"originalUncheckedDescriptor",6,3));
                    rows.add(row);
                }
            }
        }
        out.put("D7FA_records",rows);return out;
    }
    /** The scalar retirement DTO is evidence of retirement only. It never
     * enters live resource counts, source execution snapshots or pixel credit. */
    @SuppressWarnings("unchecked") private void observeRetirement()throws ReflectiveOperationException {
        if(paid==0||retiredSummary!=null)return;
        var row=(Map<String,Object>)stat("NativeFistsHostFacts","lastRetiredSnapshot");
        if(!Boolean.TRUE.equals(row.get("retired"))||!owner.toString().equals(row.get("actual_owner_uuid"))
            ||!(row.get("parent_cast")instanceof Number parent)||parent.longValue()!=GuardianActionIdentity.cast(paid))return;
        var whole=(Map<String,Object>)row.get("retired_complete_owner");var startup=(Map<String,Object>)row.get("retired_startup");
        require(whole!=null&&number(whole.get("actual_raw_paid_identity"))==paid&&Boolean.TRUE.equals(whole.get("released")),"Retirement must match the exact paid complete owner");
        require(startup!=null&&owner.toString().equals(startup.get("owner_uuid"))&&number(startup.get("cast"))==paid
            &&number(startup.get("parent_cast"))==GuardianActionIdentity.cast(paid)&&Boolean.TRUE.equals(startup.get("retired")),"Retired startup summary must match the same exact paid owner");
        retiredSummary=freeze(row);
    }
    @SuppressWarnings("unchecked") private void observeCleanup(long frame)throws ReflectiveOperationException {if(paid==0)return;var mc=Minecraft.getInstance();
        int presentation=0,collector=0,cpuRecords=0,body=0,hud=0,audio=0,camera=0,equipment=0,projection=0;
        var casts=(Map<?,?>)field(Class.forName(RENDER+"NativeFistsStartPresentation"),"CASTS");for(Object cast:casts.values())if(samePaid(number(call(call(cast,"identity"),"cast"))))presentation++;
        Object session=field(Class.forName(RENDER+"NativeSolarMcRenderer"),"session");if(session!=null){Object particles=field(session,"particles");for(var entry:((Map<?,?>)field(particles,"casts")).entrySet()){
            Object source=entry.getKey();if(!source.getClass().getName().equals(RENDER+"NativeFistsStartPresentation$Cast")||!samePaid(number(call(call(source,"identity"),"cast"))))continue;collector++;
            Object records=field(entry.getValue(),"records");for(Object effect:((Map<?,?>)field(records,"effects")).values())for(Object group:(Collection<?>)field(effect,"groups"))cpuRecords+=((Collection<?>)field(group,"records")).size();}}
        for(var row:(List<Map<String,Object>>)stat("NativeFistsBodyMaterialStack","snapshot"))if(samePaid(number(row.get("paid_cast")))&&Boolean.TRUE.equals(row.get("active")))body++;
        for(Object unit:(Collection<?>)field(Class.forName(RENDER+"NativeFistsHudOwnership"),"QUEUE"))if(samePaid(number(field(unit,"paid"))))hud++;
        for(Object key:((Map<?,?>)field(Class.forName(RENDER+"NativeFistsWholeAudio"),"OWNERS")).keySet())if(owner.equals(call(key,"owner"))&&samePaid(number(call(key,"paid"))))audio++;
        for(var row:(List<Map<String,Object>>)passiveCameraSnapshot())if(owner.toString().equals(row.get("owner_uuid"))&&samePaid(number(row.get("cast")))&&Boolean.TRUE.equals(row.get("active")))camera++;
        for(Object unit:(Collection<?>)field(Class.forName(RENDER+"NativeFistsEquipmentRequests"),"LEASES")){Object h=field(unit,"host");if(samePaid(number(call(h,"actualPaidCast"))))equipment++;}
        for(Object key:((Map<?,?>)field(Class.forName(RENDER+"NativeFistsWholeEquipmentHost"),"LEASES")).keySet())if(owner.equals(call(key,"owner"))&&samePaid(number(call(key,"rawPaid"))))equipment++;
        Object pool=field(Class.forName(RENDER+"NativeFistsHostFacts"),"surfacePool");if(pool!=null)for(Object stamp:(Collection<?>)call(pool,"stamps")){Object h=field(stamp,"host");if(samePaid(number(call(h,"actualPaidCast"))))projection++;}
        var work61=passiveWork61();int work61Live=liveWork61Channels(work61,owner);
        var work65=passiveWork65();int work65Live=liveWork65Tags(work65,owner);
        var r=new LinkedHashMap<String,Object>();r.put("actual_frame",frame);r.put("actual_current_world",mc.level.dimension().location().toString());r.put("actual_current_client_level_object",System.identityHashCode(mc.level));r.put("paid_identity",paid);r.put("active_presentation_casts",presentation);r.put("collector_source_allocations",collector);r.put("actual_CPU_records",cpuRecords);r.put("active_body_units",body);r.put("active_HUD_leases",hud);r.put("active_audio_paid_owners",audio);r.put("active_camera_requests",camera);r.put("active_equipment_leases",equipment);r.put("active_Work61_source_counter_channels",work61Live);r.put("Work61_final_provider_view_is_passive",true);r.put("actual_Work61_allocated_provider_passive_view",work61);r.put("active_Work65_source_named_tags",work65Live);r.put("Work65_final_provider_view_is_passive",true);r.put("actual_Work65_allocated_provider_passive_view",work65);r.put("independent_projection_stamps",projection);r.put("projection_native_consumed_tails_respected",true);r.put("all_observed_owner_resources_released",presentation+collector+cpuRecords+body+hud+audio+camera+equipment+projection+work61Live+work65Live==0);lastCleanup=Map.copyOf(r);if(cleanups.size()<1600)cleanups.add(lastCleanup);
    }
    /** Exact allocator-entry -> actual sequence/scope/Work, not tag credit. */
    public static void produced(Object work,List<?> rasters){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||s.paid==0)return;try{
        Object cast=call(call(work,"view"),"cast");if(!cast.getClass().getName().equals(RENDER+"NativeFistsStartPresentation$Cast")||!s.samePaid(number(call(call(cast,"identity"),"cast"))))return;
        long frame=GuardianPoseSockets.frame();if(s.producerFrame!=frame){s.producerFrame=frame;s.producers.clear();}
        Object updated=call(work,"frame"),collected=call(updated,"collected"),effect=call(collected,"effect"),batch=call(cast,"particles"),weak=field(effect,"identity");
        Object entry=((Map<?,?>)field(batch,"entries")).get((int)number(call(weak,"poolHandle")));require(entry!=null,"Real Fists collector entry still owns its source allocation");
        Object scene=field(entry,"owner"),phase=field(scene,"phase"),request=field(entry,"request");int seq=(int)number(call(phase,"sequence")),wi=(int)number(call(request,"workIndex"));long scope=number(call(phase,"scope"));
        String particle=String.valueOf(call(call(collected,"source"),"tag"));byte[] cpu=(byte[])call(call(collected,"cpuSource"),"originalSource");int live=0,births=0;for(Object group:(List<?>)call(updated,"groups")){live+=((Collection<?>)field(group,"records")).size();births+=((Number)field(group,"newBirths")).intValue();}
        Object allocation=actualAllocation(cast,phase);var row=new LinkedHashMap<String,Object>();row.put("kind","particle");row.put("paid_identity",s.paid);row.put("source_sequence",hex(seq));row.put("work",wi);row.put("actual_source_scope",scope);row.put("actual_source_allocation",call(allocation,"id"));row.put("actual_source_wrapper",hex((int)number(call(allocation,"wrapper"))));Object parent=call(allocation,"actualParent");row.put("actual_has_parent_allocation",parent!=null);if(parent!=null)row.put("actual_parent_allocation",call(parent,"id"));row.put("actual_effect_handle",number(call(weak,"poolHandle")));row.put("particle",particle);row.put("CPU",call(call(collected,"source"),"requireSlot",0));row.put("actual_CPU_records",live);row.put("actual_CPU_births",births);row.put("source_geometry",Byte.toUnsignedInt(cpu[0x154]));row.put("source_category",Byte.toUnsignedInt(cpu[0x14e]));row.put("actual_source_submit_serial",stat("NativeSolarFrameReceipt","pendingSerial"));row.put("actual_frame",frame);row.put("source_head_active",(((Number)field(effect,"flagsAC")).intValue()&1)!=0);row.put("actual_returned_rasters",rasters.size());
        if(s.producerRows.size()<10000)s.producerRows.add(Map.copyOf(row));
        for(Object raster:rasters){Object g=call(raster,"geometry");var actual=new LinkedHashMap<>(row);actual.put("material",call(raster,"material"));actual.put("source_pass",call(raster,"sourcePass"));s.producers.put(g,new Producer(g,frame,Map.copyOf(actual)));}
    }catch(Throwable e){s.errors.add("actual full particle producer: "+e);}}
    public static void particleBegin(Object draw){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null)return;s.actualDraw=null;try{
        Object geometry=call(draw,"geometry");String material=String.valueOf(call(draw,"material"));var p=s.producers.get(geometry);
        if(p!=null&&p.frame()==GuardianPoseSockets.frame()){var f=new LinkedHashMap<>(p.facts());f.put("material",material);publishedSceneColour(draw,f);String key="particle:"+f.get("source_sequence")+":"+f.get("work")+":"+f.get("particle")+":"+material;s.actualDraw=new Scope("particle",key,material,geometry,f);return;}
        if(!s.projectionOrder.isEmpty()){Object stamp=s.projectionOrder.peek(),host=field(stamp,"host");require(material.equals(field(stamp,"material")),"Actual projection iteration matches its unchanged source material");if(!s.samePaid(number(call(host,"actualPaidCast"))))return;
            var f=new LinkedHashMap<String,Object>();f.put("kind","surface_projection");f.put("paid_identity",s.paid);f.put("actual_frame",GuardianPoseSockets.frame());f.put("material",material);f.put("source_sequence",hex((int)number(field(stamp,"sequence"))));f.put("work",field(stamp,"work"));f.put("actual_source_scope",call(host,"actualSourceOwner"));f.put("actual_stamp_linked",false);s.actualDraw=new Scope("surface_projection","projection:"+f.get("source_sequence")+":"+f.get("work")+":"+material,material,geometry,f);}
    }catch(Throwable e){s.errors.add("actual full particle draw: "+e);}}
    public static void particleEnd(){var s=ArcNativeFistsCompleteClientSegment.observer();if(s!=null)s.actualDraw=null;}
    private final Set<String> bodyReplayRequests=new HashSet<>();
    @SuppressWarnings("unchecked") public static void bodyBegin(LivingEntity target,String material,Map<String,float[]> actualInputs,int stage){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null)return;try{
        var bindings=new ArrayList<Map<String,Object>>();for(var row:(List<Map<String,Object>>)stat("NativeFistsBodyMaterialStack","snapshot")){
            if(!s.samePaid(number(row.get("paid_cast")))||!Boolean.TRUE.equals(row.get("active"))||number(row.get("actual_target"))!=target.getId())continue;
            String sourceKey=row.get("sequence")+"#"+row.get("work");var source=CENSUS.getAsJsonObject("body_works").getAsJsonObject(sourceKey);if(source==null||!source.has(Integer.toString(stage))||!source.get(Integer.toString(stage)).getAsString().equals(material))continue;bindings.add(new LinkedHashMap<>(row));}
        if(bindings.isEmpty()){s.bodies.push(new Body("",Map.of()));return;}
        if(stage==7&&s.caseIndex==5&&Boolean.getBoolean("destiny2mod.fistsBodyDrawReplay")&&s.bodyReplayRequests.add(material)){
            var mc=Minecraft.getInstance();boolean fp=target==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson();
            com.atlanticpho.destiny2mod.client.render.NativeSolarDrawReplay.request(target.getUUID(),fp,material,
                java.nio.file.Path.of(System.getProperty("destiny2mod.arcIntegrationEvidence")).resolve("body-draw-"+material));
        }
        var f=new LinkedHashMap<String,Object>();f.put("kind","body");f.put("paid_identity",s.paid);f.put("source_stage",stage);f.put("actual_target",target.getId());f.put("actual_target_uuid",target.getUUID().toString());f.put("actual_frame",GuardianPoseSockets.frame());f.put("material",material);f.put("actual_original_body_work_candidates",bindings);f.put("actual_body_binding_key",bindings.stream().map(r->r.get("sequence")+"#"+r.get("work")).sorted().toList()+":"+target.getUUID()+":"+stage);var inputs=new LinkedHashMap<String,Object>();actualInputs.forEach((k,v)->inputs.put(k,v.clone()));f.put("actual_already_consumed_material_inputs",inputs);s.bodies.push(new Body(material,f));
    }catch(Throwable e){s.errors.add("actual full body scope: "+e);s.bodies.push(new Body("",Map.of()));}}
    public static void bodyEnd(){var s=ArcNativeFistsCompleteClientSegment.observer();if(s!=null&&!s.bodies.isEmpty())s.bodies.pop();}
    public static void deviceTarget(Object device,int vao,Object framebuffer){var s=ArcNativeFistsCompleteClientSegment.observer();if(s!=null)s.devices.put(device,new Device(vao,framebuffer));}
    public static Object before(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||s.paid==0)return null;try{
        Scope scope=s.actualDraw;if(scope==null&&!s.bodies.isEmpty()&&!s.bodies.peek().material().isEmpty()){var b=s.bodies.peek();scope=new Scope("body","body:"+b.facts().get("actual_body_binding_key")+":"+b.material(),b.material(),null,b.facts());}if(scope==null)return null;
        Object pipeline=field(device,"boundRaster");String bound=String.valueOf(call(call(call(pipeline,"pixel"),"source"),"material"));if(!scope.material().equals(bound))return null;
        var actual=s.devices.get(device);require(actual!=null,"Original full-source GL call has actual targets");int fbo=(int)number(call(actual.framebuffer(),"framebuffer"));require(fbo==GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),"Original source FBO is actually bound");
        if(scope.geometry()!=null){Object g=scope.geometry();require(number(call(g,"mode"))==mode&&number(call(g,"count"))==count&&number(call(g,"instances"))==instances,"Exact returned source geometry reached GL");if(indexed)require(call(g,"indexBuffer")!=null&&number(call(g,"indexType"))==type&&number(call(g,"indexOffset"))==offset&&number(call(g,"baseVertex"))==base,"Exact original indexed call");else require(call(g,"indexBuffer")==null&&number(call(g,"first"))==first,"Exact original arrays call");}
        var facts=new LinkedHashMap<String,Object>(scope.facts());facts.put("actual_source_submit_serial",stat("NativeSolarFrameReceipt","pendingSerial"));facts.put("actual_domain",field(Class.forName(RENDER+"NativeSolarFrameReceipt"),"domain"));facts.put("actual_GL_arguments",List.of(indexed,mode,first,count,type,offset,base,instances));facts.put("actual_vao",actual.vao());facts.put("actual_draw_FBO",fbo);facts.put("actual_original_target_dimensions",List.of(call(actual.framebuffer(),"originalWidth"),call(actual.framebuffer(),"originalHeight")));
        var stages=new LinkedHashMap<String,Object>();for(String stage:List.of("vertex","pixel")){Object program=call(pipeline,stage),source=call(program,"source");stages.put(stage,Map.of("material",call(source,"material"),"program",call(program,"program"),"wrapper_sha256",call(source,"wrapperSha256")));}facts.put("actual_bound_original_stages",stages);facts.put("original_GL_call_returned",false);
        if(scope.geometry()!=null&&scope.material().equals(System.getProperty("destiny2mod.fistsInspectParticle"))
                &&ArcNativeFistsCompleteClientSegment.startupLayerCaptureRequested()
                &&s.capturedParticleInputs.add(scope.material()))
            facts.put("actual_bound_particle_inputs",particleInputs(pipeline,scope.geometry(),instances));
        s.sceneColourBefore(call(call(pipeline,"pixel"),"source"),actual.framebuffer(),scope,facts);
        s.draws.add(facts);if(count<=0||instances<=0){facts.put("empty_original_geometry_no_pixel_claim",true);return new Read(scope,fbo,new int[4],new int[0],new int[0],List.of(),facts,0,0);}s.selectedDraws.put(scope.key(),scope);
        boolean pictures=Boolean.getBoolean("destiny2mod.fistsBodyDrawPictures")&&ArcNativeFistsCompleteClientSegment.stationaryBodyObservation();
        if(!pictures&&!Boolean.getBoolean("destiny2mod.arcNativePixelChecks"))return new Read(scope,fbo,new int[4],new int[0],new int[0],List.of(),facts,0,0);
        if((!pictures&&s.pixelChanged.contains(scope.key()))||s.attempts.getOrDefault(scope.key(),0)>=(pictures?3:8)||GuardianPoseSockets.frame()-s.lastAttemptFrame.getOrDefault(scope.key(),-100L)<(pictures?20:4))return s.measureRaster(new Read(scope,fbo,new int[4],new int[0],new int[0],List.of(),facts,0,0));
        facts.put("actual_draw_picture_requested",pictures);
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);require(viewport[2]>0&&viewport[3]>0,"Actual full-source viewport exists");
        var attachments=new ArrayList<Map<String,Object>>();int index=0;for(Object a:(List<?>)call(actual.framebuffer(),"colors")){Object v=call(a,"actualView");int texture=(int)number(call(v,"texture")),level=(int)number(call(a,"level"));var row=new LinkedHashMap<String,Object>();row.put("attachment",index++);row.put("texture",texture);row.put("internal_format",GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_INTERNAL_FORMAT));row.put("component_bits_RGBA",List.of(GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_RED_SIZE),GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_GREEN_SIZE),GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_BLUE_SIZE),GL45.glGetTextureLevelParameteri(texture,level,GL11.GL_TEXTURE_ALPHA_SIZE)));row.put("blend_enabled",GL30.glIsEnabledi(GL11.GL_BLEND,index-1));row.put("blend_RGB",List.of(GL30.glGetIntegeri(GL14.GL_BLEND_SRC_RGB,index-1),GL30.glGetIntegeri(GL14.GL_BLEND_DST_RGB,index-1),GL30.glGetIntegeri(GL20.GL_BLEND_EQUATION_RGB,index-1)));attachments.add(row);}
        long bytes=(long)viewport[2]*viewport[3]*16*attachments.size();facts.put("actual_target_formats_and_all_MRT_outputs",attachments);facts.put("actual_full_viewport",viewport.clone());
        if(bytes+s.pendingBytes>MAX_PENDING){facts.put("pixel_observation","pending_budget_exhausted; no pixel pass inferred");return s.measureRaster(new Read(scope,fbo,viewport,new int[0],new int[0],attachments,facts,0,0));}
        int[] before=new int[attachments.size()],after=new int[attachments.size()];var token=new Read(scope,fbo,viewport,before,after,attachments,facts,System.nanoTime(),bytes);
        try{for(int a=0;a<before.length;a++){before[a]=allocate(viewport);after[a]=allocate(viewport);read(token,a,before[a]);}}catch(Throwable e){release(token);throw e;}
        s.attempts.merge(scope.key(),1,Integer::sum);s.lastAttemptFrame.put(scope.key(),GuardianPoseSockets.frame());s.pendingBytes+=bytes;return s.measureRaster(token);
    }catch(Throwable e){s.errors.add("actual full-source GL before: "+e);return null;}}
    public static void after(Object token){if(!(token instanceof Read r))return;var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null){release(r);return;}s.endRaster(r,true);r.facts().put("original_GL_call_returned",true);if(r.scope().kind().equals("surface_projection"))s.projectionAwaiting=r;
        if(r.before().length==0)return;try{for(int a=0;a<r.after().length;a++)read(r,a,r.after()[a]);long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);require(fence!=0,"Actual source MRT readback fence");s.pending.add(new Pending(r,fence));}catch(Throwable e){s.errors.add("actual full-source GL after: "+e);release(r);s.pendingBytes-=r.bytes();}}
    public static void discard(Object token){if(token instanceof Read r){release(r);var s=ArcNativeFistsCompleteClientSegment.observer();if(s!=null){s.endRaster(r,false);s.pendingBytes-=r.bytes();s.errors.add("Actual source GL draw threw; no draw or pixel pass");}}}
    /** One requested real draw only: inspect the buffers and uniforms already bound,
     * without replaying the producer, changing the material, or replacing its draw. */
    private static Map<String,Object> particleInputs(Object pipeline,Object geometry,int instances)throws ReflectiveOperationException{
        var result=new LinkedHashMap<String,Object>();var stages=new LinkedHashMap<String,Object>();
        for(String stage:List.of("vertex","pixel")){
            Object program=call(pipeline,stage),source=call(program,"source");int id=(int)number(call(program,"program"));
            var uniforms=new LinkedHashMap<String,Object>();
            var matcher=java.util.regex.Pattern.compile("\\b(C_cb\\d+\\[\\d+\\])").matcher(String.valueOf(call(source,"originalWrapper")));
            var names=new LinkedHashSet<String>();while(matcher.find())names.add(matcher.group(1));
            for(String name:names){int location=GL20.glGetUniformLocation(id,name);if(location>=0){float[] value=new float[4];GL20.glGetUniformfv(id,location,value);uniforms.put(name,value);}}
            stages.put(stage,uniforms);
        }
        result.put("uniforms",stages);var attributes=new ArrayList<Map<String,Object>>();
        int old=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        try{
            for(Object a:(List<?>)call(geometry,"vertices")){
                var row=new LinkedHashMap<String,Object>();for(String key:List.of("semantic","sourceBuffer","components","glType","stride","offset","divisor"))row.put(key,call(a,key));
                if(number(row.get("glType"))==GL11.GL_FLOAT){
                    GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,(int)number(row.get("sourceBuffer")));
                    var values=new ArrayList<float[]>();
                    for(int i=0;i<(number(row.get("divisor"))==1?instances:4);i++){
                        float[] value=new float[(int)number(row.get("components"))];
                        GL15.glGetBufferSubData(GL15.GL_ARRAY_BUFFER,number(row.get("offset"))+i*number(row.get("stride")),value);values.add(value);
                    }
                    row.put("actual_records",values);
                }
                attributes.add(row);
            }
            Object indices=call(geometry,"indexBuffer");
            if(indices!=null&&number(call(geometry,"indexType"))==GL11.GL_UNSIGNED_SHORT){
                GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,(int)number(indices));short[] data=new short[(int)number(call(geometry,"count"))];
                GL15.glGetBufferSubData(GL15.GL_ARRAY_BUFFER,number(call(geometry,"indexOffset")),data);result.put("actual_indices",data);
            }
        }finally{GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,old);}
        result.put("attributes",attributes);
        result.put("actual_light_grid_textures",particleLightGrids((int)number(call(call(pipeline,"pixel"),"program"))));
        var renderSession=field(Class.forName(RENDER+"NativeSolarMcRenderer"),"session");
        var sceneLight=field(field(renderSession,"lights"),"sceneLight");
        result.put("actual_MC_scene_light",Map.of("last_world_level_prepare_and_upload_ns",field(sceneLight,"lastLevelPreparationNanos"),
                "max_world_level_prepare_and_upload_ns",field(sceneLight,"maxLevelPreparationNanos"),"world_level_updates",field(sceneLight,"levelUpdates")));
        return result;
    }
    /** One read of the three SH inputs bound to the inspected real particle
     * draw. Raw coefficients diagnose lighting, never appearance acceptance. */
    private static List<Map<String,Object>> particleLightGrids(int program){
        var rows=new ArrayList<Map<String,Object>>();int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE),pbo=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] names={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL12.GL_PACK_IMAGE_HEIGHT,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SKIP_ROWS,GL12.GL_PACK_SKIP_IMAGES};
        int[] previous=new int[names.length];for(int i=0;i<names.length;i++)previous[i]=GL11.glGetInteger(names[i]);
        try{
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);for(int i=0;i<names.length;i++)GL11.glPixelStorei(names[i],i==0?4:0);
            for(String sampler:List.of("C_t16_s2","C_t17_s2","C_t18_s2")){
                int location=GL20.glGetUniformLocation(program,sampler);require(location>=0,"Inspected particle actually consumes its SH sampler");
                int unit=GL20.glGetUniformi(program,location);GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);
                int texture=GL11.glGetInteger(GL12.GL_TEXTURE_BINDING_3D);require(texture!=0,"Actual SH volume is bound");
                int width=GL45.glGetTextureLevelParameteri(texture,0,GL11.GL_TEXTURE_WIDTH),height=GL45.glGetTextureLevelParameteri(texture,0,GL11.GL_TEXTURE_HEIGHT),depth=GL45.glGetTextureLevelParameteri(texture,0,GL12.GL_TEXTURE_DEPTH);
                var data=org.lwjgl.system.MemoryUtil.memAlloc(width*height*depth*16).order(ByteOrder.LITTLE_ENDIAN);
                try{
                    GL45.glGetTextureImage(texture,0,GL11.GL_RGBA,GL11.GL_FLOAT,data);
                    var path=java.nio.file.Path.of(System.getProperty("destiny2mod.arcIntegrationEvidence"),"smoke-"+sampler+"-frame-"+GuardianPoseSockets.frame()+".rgba32f");
                    try(var file=java.nio.channels.FileChannel.open(path,java.nio.file.StandardOpenOption.CREATE_NEW,java.nio.file.StandardOpenOption.WRITE)){while(data.hasRemaining())file.write(data);}
                    data.rewind();float minimum=Float.POSITIVE_INFINITY,maximum=Float.NEGATIVE_INFINITY;int nonzero=0,nonfinite=0;
                    while(data.remaining()>=4){float v=data.getFloat();if(!Float.isFinite(v)){nonfinite++;continue;}minimum=Math.min(minimum,v);maximum=Math.max(maximum,v);if(v!=0)nonzero++;}
                    rows.add(Map.of("sampler",sampler,"unit",unit,"texture",texture,"dimensions",List.of(width,height,depth),"rgba32f_little_endian",path.toString(),"minimum",minimum,"maximum",maximum,"nonzero_lanes",nonzero,"nonfinite_lanes",nonfinite));
                }finally{org.lwjgl.system.MemoryUtil.memFree(data);}
            }
        }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        finally{GL13.glActiveTexture(active);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);for(int i=0;i<names.length;i++)GL11.glPixelStorei(names[i],previous[i]);}
        return List.copyOf(rows);
    }
    /** Read only the already allocated pool iteration. ActualRendererReturn
     * below must confirm every source identity after the real GL return. The
     * copied order cannot start, select, resample or render a source Work. */
    public static void projectionBegin(Object pool,boolean emission){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null)return;try{s.projectionOrder.clear();double now=((Number)call(pool,"actualWorldSeconds")).doubleValue();for(Object stamp:(Collection<?>)call(pool,"stamps")){float age=(float)(now-((Number)field(stamp,"birth")).doubleValue()),duration=((Number)field(stamp,"duration")).floatValue();if(age<0||age>duration||((int)number(field(stamp,"type"))==6)!=emission)continue;s.projectionOrder.add(stamp);}}catch(Throwable e){s.errors.add("actual projection iteration scope: "+e);}}
    public static void projectionEnd(){var s=ArcNativeFistsCompleteClientSegment.observer();if(s!=null){if(!s.projectionOrder.isEmpty())s.errors.add("Actual projection render returned before its observed source iteration completed");s.projectionOrder.clear();}}
    public static void projectionReturned(Object stamp){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null)return;try{
        require(!s.projectionOrder.isEmpty()&&s.projectionOrder.removeFirst()==stamp,"Actual renderer returned the same allocated source stamp in observed iteration order");Object host=field(stamp,"host");long paid=number(call(host,"actualPaidCast"));if(!s.samePaid(paid))return;var token=s.projectionAwaiting;require(token!=null&&token.scope().material().equals(field(stamp,"material")),"Actual renderer-return links the immediately preceding unchanged projection draw");
        var row=new LinkedHashMap<String,Object>();for(String k:List.of("id","sequence","work","resource","material","type","birth","duration","quaternion","position","extent","sourceFlags","drawReturns"))row.put(k,field(stamp,k));row.put("actual_paid_identity",paid);row.put("actual_source_allocation",call(host,"actualSourceOwner"));row.put("actual_frame",GuardianPoseSockets.frame());token.facts().put("actual_stamp_linked",true);token.facts().put("actual_original_projection_stamp",row);s.projectionReturns.add(row);s.projectionAwaiting=null;
    }catch(Throwable e){s.errors.add("actual Work34 renderer return: "+e);}}
    /** Read the already published Draw inputs only. This never binds,
     * copies, samples, draws or synchronizes a production owner. */
    @SuppressWarnings("unchecked") private static void publishedSceneColour(Object draw,Map<String,Object> facts)throws ReflectiveOperationException {
        var resources=(Map<?,?>)call(call(draw,"pixel"),"resources");Object published=resources.get("mc:current_scene_colour_copy");
        if(published instanceof Map<?,?> map){var copy=new LinkedHashMap<String,Object>();map.forEach((k,v)->copy.put(String.valueOf(k),v));facts.put("actual_published_scene_colour_copy",Map.copyOf(copy));}
        Object key40=resources.get("40:12:texture"),key23=resources.get("frame:Pixel:t23");
        if(published==null&&key40==null&&key23==null)return;
        var bound=new LinkedHashMap<String,Object>();bound.put("both_actual_resource_keys_present",key40!=null&&key23!=null);
        bound.put("both_keys_same_actual_typed_view",key40!=null&&key40==key23);
        if(key40!=null){bound.put("key40_texture",call(call(key40,"originalBacking"),"texture"));bound.put("key40_dimension",call(key40,"dimension"));bound.put("key40_scalar_kind",call(key40,"scalarKind"));}
        if(key23!=null){bound.put("t23_texture",call(call(key23,"originalBacking"),"texture"));bound.put("t23_dimension",call(key23,"dimension"));bound.put("t23_scalar_kind",call(key23,"scalarKind"));}
        facts.put("actual_scene_colour_bound_views",Map.copyOf(bound));
    }
    private static boolean equalNumber(Object actual,long expected){return actual instanceof Number n&&n.longValue()==expected;}
    private void sceneColourBefore(Object actualPixelSource,Object actualFramebuffer,Scope scope,Map<String,Object> facts)throws ReflectiveOperationException {
        var abi=(JsonObject)call(actualPixelSource,"originalAbi");if(!abi.getAsJsonObject("resources").has("t23"))return;
        var issues=new ArrayList<String>();Object published=scope.facts().get("actual_published_scene_colour_copy");
        Object actualViews=scope.facts().get("actual_scene_colour_bound_views");
        long actualFrame=GuardianPoseSockets.frame(),serial=number(facts.get("actual_source_submit_serial"));
        var output=new ArrayList<Integer>();for(Object a:(Collection<?>)call(actualFramebuffer,"colors"))output.add((int)number(call(call(a,"actualView"),"texture")));
        Object depth=call(actualFramebuffer,"depth");Integer depthTexture=depth==null?null:(int)number(call(call(depth,"actualView"),"texture"));
        long fbo=number(call(actualFramebuffer,"framebuffer"));
        if(!(published instanceof Map<?,?> copy))issues.add("actual t23 consumer has no published current-scene copy facts");
        else{
            if(!equalNumber(copy.get("actual_frame"),actualFrame))issues.add("copy is not this actual render frame");
            if(!equalNumber(copy.get("actual_source_submit_serial"),serial))issues.add("copy is not this actual source submit serial");
            if(!equalNumber(copy.get("actual_draw_FBO"),fbo))issues.add("copy facts name a different actual draw FBO");
            Object snapshot=copy.get("actual_snapshot_texture"),source=copy.get("actual_source_colour_texture");
            if(!(snapshot instanceof Number sn)||sn.intValue()<=0)issues.add("actual snapshot texture missing");
            else{
                if(!(source instanceof Number src)||src.intValue()<=0||src.intValue()==sn.intValue())issues.add("snapshot is missing its real source or aliases that source texture");
                if(output.contains(sn.intValue())||depthTexture!=null&&depthTexture.intValue()==sn.intValue())issues.add("snapshot aliases actual output colour/depth");
                if(!(actualViews instanceof Map<?,?> views))issues.add("actual t23 typed resource views were not observed");
                else if(!Boolean.TRUE.equals(views.get("both_actual_resource_keys_present"))||!Boolean.TRUE.equals(views.get("both_keys_same_actual_typed_view"))
                        ||!equalNumber(views.get("key40_texture"),sn.intValue())||!equalNumber(views.get("t23_texture"),sn.intValue())
                        ||!"2D".equals(views.get("t23_dimension"))||!"float".equals(views.get("t23_scalar_kind")))issues.add("40:12 and actual t23 do not bind the same real float2D snapshot");
            }
            if(!output.equals(copy.get("actual_draw_colour_textures")))issues.add("published output textures differ from actual draw attachments");
            if(!Boolean.TRUE.equals(copy.get("copy_before_this_actual_GL_draw")))issues.add("copy was not published before this actual draw");
        }
        var row=new LinkedHashMap<String,Object>();row.put("actual_t23_consumer",true);row.put("actual_frame",actualFrame);row.put("actual_source_submit_serial",serial);
        row.put("actual_draw_FBO",fbo);row.put("actual_output_colour_textures",List.copyOf(output));if(depthTexture!=null)row.put("actual_output_depth_texture",depthTexture);
        row.put("source_frame_serial_and_nonalias_checks_passed",issues.isEmpty());row.put("issues",List.copyOf(issues));row.put("observer_copied_or_replayed_draw",false);
        facts.put("actual_current_scene_colour_validation",Map.copyOf(row));
        for(String issue:issues){String error="actual current-scene t23 transport: "+issue;if(!errors.contains(error))errors.add(error);}
    }
    private Map<String,Object> sceneColourResult(){
        var actual=draws.stream().filter(r->r.containsKey("actual_current_scene_colour_validation")).toList();
        long returned=actual.stream().filter(r->Boolean.TRUE.equals(r.get("original_GL_call_returned"))).count();
        boolean valid=!actual.isEmpty()&&returned==actual.size()&&actual.stream().allMatch(r->r.get("actual_current_scene_colour_validation")instanceof Map<?,?> c&&Boolean.TRUE.equals(c.get("source_frame_serial_and_nonalias_checks_passed")));
        var row=new LinkedHashMap<String,Object>();row.put("status",actual.isEmpty()?"unvisited":valid?"visited_transport_checks_passed":"visited_transport_failed_or_GL_not_returned");
        row.put("actual_t23_draw_attempts",actual.size());row.put("actual_t23_GL_returns",returned);row.put("actual_draw_receipts",actual);
        row.put("all_observed_returned_draws_matched",valid);row.put("unvisited_branch_forced",false);row.put("unvisited_is_passed",false);
        row.put("native40_12_provider_captured",false);row.put("visual_acceptance",false);return row;
    }
    @SuppressWarnings("unchecked") private static Map<String,Object> passiveWork61()throws ReflectiveOperationException {
        return (Map<String,Object>)stat("NativeFistsEquipmentSuppression","passiveSnapshot");
    }
    @SuppressWarnings("unchecked") private static int liveWork61Channels(Map<String,Object> snapshot,UUID actualOwner){
        int live=0;for(var row:(List<Map<String,Object>>)snapshot.get("actual_source_player_equipment")){
            if(!actualOwner.toString().equals(row.get("actual_player_uuid")))continue;
            for(Object value:(List<?>)row.get("actual_counter_values"))if(number(value)!=0)live++;
        }return live;
    }
    /** Called by actual callback-entry/return probes, never by replaying a Work. */
    @SuppressWarnings("unchecked") public static void work61Callback(Object unit,String stage){
        var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||s.finished||s.paid==0)return;
        try{Object actor=field(unit,"actor");if(!(actor instanceof LivingEntity living)||!living.getUUID().equals(s.owner))return;
            for(Object state:((Map<?,?>)field(Class.forName(RENDER+"NativeFistsHostFacts"),"STATES")).values()){
                Object runtime=field(state,"runtime");if(runtime==null)continue;Object paid=field(runtime,"paid");
                long identity=number(call(call(paid,"identity"),"cast"));if(!s.samePaid(identity))continue;
                for(Object phase:(Collection<?>)field(runtime,"phases"))if(((Map<?,?>)field(phase,"equipmentSuppression")).containsValue(unit)){
                    var row=new LinkedHashMap<String,Object>();row.put("actual_paid_identity",identity);row.put("actual_owner_uuid",living.getUUID().toString());
                    row.put("actual_source_allocation",call(phase,"actualSourceOwner"));row.put("actual_source_sequence",hex((int)number(call(phase,"sequence"))));
                    row.put("actual_unit_object",System.identityHashCode(unit));row.put("actual_frame",GuardianPoseSockets.frame());row.put("actual_callback_stage",stage);row.put("actual_callback_observation_ordinal",s.work61Callbacks.size()+1L);
                    row.put("actual_returned_unit_snapshot",call(unit,"snapshot"));row.put("actual_allocated_provider_passive_view",passiveWork61());row.put("callback_replayed",false);
                    s.work61Callbacks.add(Map.copyOf(row));return;
                }
            }
        }catch(Throwable e){s.errors.add("actual Work61 callback observation: "+e);}
    }
    /** A probe of the real item-render quantity's returned boolean. */
    public static void work61ItemRead(LivingEntity actor,boolean returned){
        var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||s.finished||s.paid==0||!Objects.equals(s.owner,actor.getUUID()))return;
        try{long frame=GuardianPoseSockets.frame();int level=System.identityHashCode(actor.level());String key=level+":"+frame+":"+returned+":"+s.work61Callbacks.size();
            var row=s.work61ItemReads.get(key);if(row!=null){row.put("actual_getter_return_count",number(row.get("actual_getter_return_count"))+1);return;}
            row=new LinkedHashMap<>();row.put("actual_paid_case_identity",s.paid);row.put("actual_owner_uuid",actor.getUUID().toString());row.put("actual_client_level_object",level);
            row.put("actual_frame",frame);row.put("actual_equipped_item_suppressed_return",returned);row.put("actual_getter_return_count",1L);row.put("after_actual_callback_observation_ordinal",(long)s.work61Callbacks.size());
            row.put("actual_allocated_provider_passive_view",passiveWork61());row.put("getter_or_draw_replayed",false);s.work61ItemReads.put(key,row);
        }catch(Throwable e){s.errors.add("actual Work61 item-read observation: "+e);}
    }
    @SuppressWarnings("unchecked") private Map<String,Object> work61Evidence(){
        var last=new LinkedHashMap<String,Map<String,Object>>();long firstBegin=Long.MAX_VALUE;
        for(var event:work61Callbacks){String stage=String.valueOf(event.get("actual_callback_stage"));
            if(stage.equals("begin_return"))firstBegin=Math.min(firstBegin,number(event.get("actual_callback_observation_ordinal")));
            if(!stage.endsWith("_return"))continue;
            String key=event.get("actual_source_allocation")+":"+event.get("actual_source_sequence")+":"+event.get("actual_unit_object");
            last.put(key,(Map<String,Object>)event.get("actual_returned_unit_snapshot"));
        }
        long begins=0,restores=0;boolean balanced=true,identity=true;int active=0;
        for(var unit:last.values()){
            begins+=number(unit.get("begins"));restores+=number(unit.get("restores"));
            balanced&=number(unit.get("begins"))==number(unit.get("restores"));if(Boolean.TRUE.equals(unit.get("active")))active++;
            var state=(Map<String,Object>)unit.get("actual_source_equipment_state");
            if(state.containsKey("actual_player_uuid"))identity&=owner.toString().equals(state.get("actual_player_uuid"));
        }
        long reads=0,suppressed=0;for(var row:work61ItemReads.values())if(number(row.get("after_actual_callback_observation_ordinal"))>=firstBegin){
            long count=number(row.get("actual_getter_return_count"));reads+=count;if(Boolean.TRUE.equals(row.get("actual_equipped_item_suppressed_return")))suppressed+=count;
        }
        boolean visited=begins>0;
        boolean cleanup=lastCleanup!=null&&lastCleanup.get("active_Work61_source_counter_channels")instanceof Number n&&n.intValue()==0
            &&Boolean.TRUE.equals(lastCleanup.get("Work61_final_provider_view_is_passive"));
        // The normal-END case supplies this original ending operator. Other
        // lifetimes may stop before its original predicate selects the Work.
        boolean required=caseIndex==0;
        boolean complete=cleanup&&(!required||visited)&&(!visited||balanced&&active==0&&identity&&reads>0);
        var out=new LinkedHashMap<String,Object>();out.put("original_sequence","80C3D844");out.put("original_work",69);out.put("kind",61);
        out.put("required_in_normal_END_case",required);out.put("actual_original_predicate_visited",visited);out.put("unvisited_original_predicate_passed",false);
        out.put("actual_unit_begins",begins);out.put("actual_unit_restores",restores);out.put("actual_units_still_active",active);out.put("actual_callback_balance",balanced);
        out.put("actual_same_player_identity",identity);out.put("actual_item_getter_returns_after_original_begin",reads);out.put("actual_suppressed_item_getter_returns",suppressed);
        out.put("actual_final_counter_cleanup_confirmed",cleanup);out.put("actual_callback_entry_and_return_rows",List.copyOf(work61Callbacks));
        out.put("actual_item_getter_return_rows",work61ItemReads.values().stream().map(Map::copyOf).toList());out.put("all_selected_Work61_evidence_complete",complete);
        out.put("source_duration_zero_requires_active_frame",false);out.put("native_equipment_instance_capture",false);return Map.copyOf(out);
    }
    @SuppressWarnings("unchecked") private static Map<String,Object> passiveWork65()throws ReflectiveOperationException {
        return (Map<String,Object>)stat("NativeFistsControlTagStorage","passiveSnapshot");
    }
    @SuppressWarnings("unchecked") private static int liveWork65Tags(Map<String,Object> snapshot,UUID actualOwner){
        int live=0;for(var row:(List<Map<String,Object>>)snapshot.get("actual_source_player_control"))
            if(actualOwner.toString().equals(row.get("actual_player_uuid")))live+=((Number)row.get("actual_active_row_count")).intValue();
        return live;
    }
    /** The real original65 state change already returned; no callback replay. */
    public static void work65Returned(Object unit,boolean enabled,String operation){
        var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||s.finished||s.paid==0)return;
        try{long identity=number(field(unit,"rawPaid"));Object actual=field(unit,"owner");
            if(!s.samePaid(identity)||!(actual instanceof LivingEntity actor)||!Objects.equals(actor.getUUID(),s.owner))return;
            var row=new LinkedHashMap<String,Object>();row.put("actual_paid_identity",identity);row.put("actual_owner_uuid",actor.getUUID().toString());
            row.put("actual_source_allocation",field(unit,"actualAllocation"));row.put("actual_frame",GuardianPoseSockets.frame());row.put("operation",operation);row.put("enabled",enabled);row.put("actual_change_observation_ordinal",s.work65Returns.size()+1L);
            
            @SuppressWarnings("unchecked") var snapshot=new LinkedHashMap<>((Map<String,Object>)call(unit,"snapshot"));
            var operations=new ArrayList<Map<String,Object>>();
            for(var event:s.work65Returns)if(event.get("actual_source_allocation").equals(row.get("actual_source_allocation"))){
                var previous=(Map<?,?>)event.get("actual_unit_snapshot_after_return");
                operations.add(Map.of("enabled",event.get("enabled"),"actual_raw_paid_identity",event.get("actual_paid_identity"),
                        "owner_uuid",event.get("actual_owner_uuid"),"actual_storage_after",previous.get("actual_input_tag_storage")));
            }
            operations.add(Map.of("enabled",enabled,"actual_raw_paid_identity",identity,
                    "owner_uuid",actor.getUUID().toString(),"actual_storage_after",snapshot.get("actual_input_tag_storage")));
            snapshot.put("actual_operations",List.copyOf(operations));
            row.put("actual_unit_snapshot_after_return",Map.copyOf(snapshot));row.put("actual_allocated_provider_passive_view",passiveWork65());row.put("original_change_replayed",false);
            s.work65Returns.add(Map.copyOf(row));
        }catch(Throwable e){s.errors.add("actual Work65 change-return observation: "+e);}
    }
    public static void work65InputRead(LivingEntity actor,boolean returned){
        var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||s.finished||s.paid==0||!Objects.equals(s.owner,actor.getUUID()))return;
        try{long frame=GuardianPoseSockets.frame();int level=System.identityHashCode(actor.level());
            String key=level+":"+frame+":"+returned+":"+s.work65Returns.size();var row=s.work65InputReads.get(key);
            if(row!=null){row.put("actual_input_getter_return_count",number(row.get("actual_input_getter_return_count"))+1);return;}
            row=new LinkedHashMap<>();row.put("actual_paid_case_identity",s.paid);row.put("actual_owner_uuid",actor.getUUID().toString());row.put("actual_client_level_object",level);
            row.put("actual_frame",frame);row.put("actual_input_context_present_return",returned);row.put("actual_input_getter_return_count",1L);
            row.put("after_actual_change_observation_ordinal",(long)s.work65Returns.size());row.put("actual_allocated_provider_passive_view",passiveWork65());
            row.put("input_query_replayed",false);s.work65InputReads.put(key,row);
        }catch(Throwable e){s.errors.add("actual Work65 input-return observation: "+e);}
    }
    @SuppressWarnings("unchecked") private Map<String,Object> work65Evidence(){
        var last=new LinkedHashMap<Long,Map<String,Object>>();for(var event:work65Returns)
            last.put(number(event.get("actual_source_allocation")),(Map<String,Object>)event.get("actual_unit_snapshot_after_return"));
        long starts=0,ends=0,stops=0,reads=0,presentReads=0;boolean identity=true,everHeld=false,callbacksReleased=true;
        for(var unit:last.values()){
            long begin=number(unit.get("actual_start_callbacks")),end=number(unit.get("actual_end_callbacks")),stop=number(unit.get("actual_stop_callbacks"));
            starts+=begin;ends+=end;stops+=stop;callbacksReleased&=end+stop>=begin;
            for(var op:(List<Map<String,Object>>)unit.get("actual_operations")){
                identity&=samePaid(number(op.get("actual_raw_paid_identity")))&&owner.toString().equals(op.get("owner_uuid"));
                var current=(Map<String,Object>)op.get("actual_storage_after");
                for(var tag:(List<Map<String,Object>>)current.get("actual_stored_rows"))
                    if(Boolean.TRUE.equals(op.get("enabled"))&&Boolean.TRUE.equals(tag.get("inside_actual_active_count"))&&"D337E570".equals(tag.get("name")))everHeld=true;
            }
        }
        long firstStart=Long.MAX_VALUE;for(var event:work65Returns)if(Boolean.TRUE.equals(event.get("enabled")))
            firstStart=Math.min(firstStart,number(event.get("actual_change_observation_ordinal")));
        for(var returned:work65InputReads.values())if(number(returned.get("after_actual_change_observation_ordinal"))>=firstStart){
            long count=number(returned.get("actual_input_getter_return_count"));reads+=count;
            if(Boolean.TRUE.equals(returned.get("actual_input_context_present_return")))presentReads+=count;
        }
        boolean visited=starts>0;boolean cleanup=lastCleanup!=null&&lastCleanup.get("active_Work65_source_named_tags")instanceof Number n&&n.intValue()==0
            &&Boolean.TRUE.equals(lastCleanup.get("Work65_final_provider_view_is_passive"));
        boolean complete=cleanup&&(!visited||callbacksReleased&&identity&&everHeld&&reads>0&&presentReads>0);
        var out=new LinkedHashMap<String,Object>();out.put("original_sequence","80C3D844");out.put("original_work",59);out.put("kind",65);out.put("original_name","D337E570");
        out.put("actual_original_predicate_visited",visited);out.put("unvisited_original_predicate_passed",false);out.put("actual_start_callbacks",starts);out.put("actual_end_callbacks",ends);out.put("actual_stop_callbacks",stops);
        out.put("actual_started_requests_have_original_release_callback",callbacksReleased);out.put("actual_same_paid_owner",identity);out.put("actual_original_name_was_held",everHeld);
        out.put("actual_input_storage_lookup_reads",reads);out.put("actual_input_present_returns",presentReads);out.put("actual_final_active_named_tags_zero",cleanup);
        out.put("actual_change_return_rows",List.copyOf(work65Returns));out.put("actual_input_context_getter_return_rows",work65InputReads.values().stream().map(Map::copyOf).toList());out.put("all_selected_Work65_evidence_complete",complete);out.put("inactive_native_slots_required_zero",false);
        out.put("native_complete_input_context_engine",false);out.put("MC_gameplay_authority_changed",false);return Map.copyOf(out);
    }
    private static int allocate(int[] v){int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING),id=GL15.glGenBuffers();try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,id);GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER,(long)v[2]*v[3]*8,GL15.GL_STREAM_READ);return id;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static void read(Read r,int attachment,int pbo){int oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);int[] props={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SWAP_BYTES},saved=new int[props.length];for(int i=0;i<props.length;i++)saved[i]=GL11.glGetInteger(props[i]);
        try{for(int i=0;i<props.length;i++)GL11.glPixelStorei(props[i],i==0?4:0);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,r.fbo());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0+attachment);var v=r.viewport();GL11.glReadPixels(v[0],v[1],v[2],v[3],GL11.GL_RGBA,GL30.GL_HALF_FLOAT,0L);}
        finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);GL11.glReadBuffer(oldBuffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);for(int i=0;i<props.length;i++)GL11.glPixelStorei(props[i],saved[i]);}}
    private static void release(Read r){for(int p:r.before())if(p!=0)GL15.glDeleteBuffers(p);for(int p:r.after())if(p!=0)GL15.glDeleteBuffers(p);}
    private static short[] download(int pbo,int size){int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);short[] data=new short[size];GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER,0L,data);return data;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static float half(short v){int u=v&65535,s=(u&32768)<<16,e=(u>>>10)&31,m=u&1023;if(e==0)return Math.copySign(Math.scalb((float)m,-24),(u&32768)==0?1f:-1f);return Float.intBitsToFloat(s|(e==31?0x7f800000|(m<<13):((e+112)<<23)|(m<<13)));}
    private void poll(){if(!RenderSystem.isOnRenderThread())return;for(var p:List.copyOf(pending)){int status=GL32.glClientWaitSync(p.fence(),0,0);if(status!=GL32.GL_ALREADY_SIGNALED&&status!=GL32.GL_CONDITION_SATISFIED){if(status==GL32.GL_WAIT_FAILED||System.nanoTime()-p.read().started()>10_000_000_000L){errors.add("Full-source PBO fence failed/timed out; no pixels inferred");GL32.glDeleteSync(p.fence());release(p.read());pendingBytes-=p.read().bytes();pending.remove(p);}continue;}
        try{finishRead(p.read());}catch(Throwable e){errors.add("Full-source PBO result: "+e);}finally{GL32.glDeleteSync(p.fence());release(p.read());pendingBytes-=p.read().bytes();pending.remove(p);}}}
    private void finishRead(Read r){boolean any=false;var stats=new ArrayList<Map<String,Object>>();int size=r.viewport()[2]*r.viewport()[3]*4;
        for(int a=0;a<r.before().length;a++){short[] before=download(r.before()[a],size),after=download(r.after()[a],size);long rgb=0,alpha=0,positive=0,negative=0,nonfinite=0,priorInvalid=0,createdInvalid=0,repairedInvalid=0;float minimum=0,maximum=0;
            for(int i=0;i<size;i+=4){boolean changed=false;for(int c=0;c<4;c++){float x=half(before[i+c]),y=half(after[i+c]);if(!Float.isFinite(x)||!Float.isFinite(y)){nonfinite++;if(!Float.isFinite(x))priorInvalid++;if(Float.isFinite(x))createdInvalid++;if(Float.isFinite(y))repairedInvalid++;continue;}float delta=y-x;if(c==3){if(delta!=0)alpha++;continue;}minimum=Math.min(minimum,delta);maximum=Math.max(maximum,delta);if(delta!=0){changed=true;if(delta>0)positive++;else negative++;}}if(changed)rgb++;}
            var row=new LinkedHashMap<String,Object>(r.attachments().get(a));row.put("changed_RGB_or_vector_pixels",rgb);row.put("alpha_only_deltas_not_visibility",alpha);row.put("positive_channels",positive);row.put("negative_channels",negative);row.put("minimum_signed_delta",minimum);row.put("maximum_signed_delta",maximum);row.put("nonfinite_channels",nonfinite);row.put("nonfinite_before",priorInvalid);row.put("finite_to_nonfinite",createdInvalid);row.put("nonfinite_to_finite",repairedInvalid);
            if(Boolean.TRUE.equals(r.facts().get("actual_draw_picture_requested"))){
                String name="draw-"+pixels.size()+"-"+r.scope().kind()+"-"+r.scope().material()+"-attachment-"+a;
                row.put("before_picture",saveDrawPicture(name+"-before",before,r.viewport()));
                row.put("after_picture",saveDrawPicture(name+"-after",after,r.viewport()));
                row.put("picture_encoding","actual attachment RGB clamped to [0,1], alpha omitted; not final composition or visual acceptance");
            }
            stats.add(row);any|=rgb>0&&nonfinite==0;}
        var row=new LinkedHashMap<String,Object>(r.facts());row.put("all_actual_MRT_attachment_deltas",stats);row.put("finite_nonzero_RGB_or_signed_vector_observed",any);row.put("readback","full actual viewport RGBA/HALF_FLOAT, asynchronous PBO and zero-timeout fence polling");row.put("draw_replayed",false);row.put("visual_acceptance",false);pixels.add(row);if(any)pixelChanged.add(r.scope().key());
    }
    private static String saveDrawPicture(String name,short[] rgba,int[] viewport){
        int width=viewport[2],height=viewport[3];var image=new java.awt.image.BufferedImage(width,height,java.awt.image.BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<height;y++)for(int x=0;x<width;x++){
            int at=(y*width+x)*4,rgb=0;
            for(int c=0;c<3;c++){float value=half(rgba[at+c]);int channel=Float.isFinite(value)?Math.round(Math.max(0,Math.min(1,value))*255):0;rgb=(rgb<<8)|channel;}
            image.setRGB(x,height-1-y,rgb);
        }
        var path=java.nio.file.Path.of(System.getProperty("destiny2mod.arcIntegrationEvidence"),name+".png");
        try{javax.imageio.ImageIO.write(image,"png",path.toFile());return path.toString();}
        catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
    }
    public void pcmReturned(Object stream,ByteBuffer returned){if(returned==null)return;try{Object voice=field(stream,"voice"),session=field(voice,"session"),placement=field(session,"placement"),unit=field(placement,"unit"),host=field(unit,"host");long actualPaid=number(call(host,"actualPaidCast"));UUID actualOwner=(UUID)call(host,"actualPaidOwnerUuid");if(!Objects.equals(owner,actualOwner)||!samePaid(actualPaid))return;
        Object source=field(session,"source");ByteBuffer b=returned.duplicate().order(ByteOrder.LITTLE_ENDIAN);int bytes=b.remaining(),nonzero=0;while(b.remaining()>=2)if(b.getShort()!=0)nonzero++;
        var row=new LinkedHashMap<String,Object>();row.put("actual_paid_identity",actualPaid);row.put("actual_owner_uuid",actualOwner.toString());row.put("actual_source_allocation",call(host,"actualSourceOwner"));row.put("sequence",hex((int)number(call(source,"sequence"))));row.put("work",call(source,"workIndex"));row.put("source_offset",call(source,"sourceOffset"));row.put("sound",hex((int)number(call(source,"soundTag"))));row.put("source_origin",call(source,"origin"));row.put("actual_stream",System.identityHashCode(stream));row.put("actual_voice",System.identityHashCode(voice));row.put("actual_returned_bytes",bytes);row.put("actual_nonzero_returned_samples",nonzero);row.put("actual_leaf_after_return",String.valueOf(field(voice,"currentLeaf")));row.put("stream_read_or_decode_replayed",false);row.put("audible_acceptance",false);audioQueue.add(Map.copyOf(row));
    }catch(Throwable e){audioQueue.add(Map.of("actual_PCM_observer_error",e.toString()));}}
    // Each actual action instance gets its own samples even after a long startup.
    private record SkinChannel(long actionIdentity,int action,String bone,String clip) {}
    private final Map<String,Map<String,Object>> groundRows=new LinkedHashMap<>();
    private final Map<String,Float> groundCycles=new LinkedHashMap<>();
    private long groundFrame=-1;
    private String movementInput="idle";
    public void movementInput(String name){movementInput=name;}
    public static void groundCycle(net.minecraft.world.entity.player.Player player,String clip,float time){
        var s=ArcNativeFistsCompleteClientSegment.observer();
        if(s==null||!player.getUUID().equals(s.owner)||!(clip.contains("super_fists_row_")||clip.contains("super_air_fists_row_")))return;
        long frame=GuardianPoseSockets.frame();
        if(frame!=s.groundFrame){s.groundCycles.clear();s.groundFrame=frame;}
        s.groundCycles.put(clip,time);
    }
    public static void groundSkin(net.minecraft.world.entity.player.Player player,Map<String,Object> source,String bone,dev.kosmx.playerAnim.core.util.Vec3f rot){
        var s=ArcNativeFistsCompleteClientSegment.observer();
        if(s==null||s.paid==0||!s.owner.equals(player.getUUID())||!Objects.equals(source.get("cast"),GuardianActionIdentity.cast(s.paid))
                ||s.groundFrame!=GuardianPoseSockets.frame()||s.groundCycles.isEmpty()||!Set.of("torso","leftLeg","rightLeg","leftArm","rightArm").contains(bone))return;
        var values=List.of(rot.getX(),rot.getY(),rot.getZ());
        if(!values.stream().allMatch(Float::isFinite))return;
        s.groundSkinFrame=s.groundFrame;
        String key=s.movementInput+":"+bone+":"+s.groundFrame;
        s.groundRows.putIfAbsent(key,Map.of("input",s.movementInput,"bone",bone,"locomotion_profile",source.get("locomotion_profile"),"frame",s.groundFrame,
                "paid_identity",s.paid,"source_clip_times",Map.copyOf(s.groundCycles),"returned_rotation",values,"sprinting",player.isSprinting(),"crouching",player.isCrouching(),
                "dynamic_source_layers",source.getOrDefault("dynamic_source_layers",List.of())));
    }
    private final Set<SkinChannel> sampledSkinChannels=new HashSet<>();
    private final IdentityHashMap<net.minecraft.client.model.geom.ModelPart,String> finalSkinNames=new IdentityHashMap<>();
    private final Map<String,Object> finalShoulderParts=new LinkedHashMap<>();
    private final Map<String,Object> finalGroundParts=new LinkedHashMap<>();
    private long groundSkinFrame=-1;
    private long shoulderSkinFrame=-1;
    private float shoulderSkinTime;
    public static void finalSkinTrack(net.minecraft.client.model.HumanoidModel<?> model,LivingEntity entity){
        var s=ArcNativeFistsCompleteClientSegment.observer();
        if(s==null||!Boolean.getBoolean("destiny2mod.fistsInspectFinalSkin")||!entity.getUUID().equals(s.owner))return;
        s.finalSkinNames.put(model.body,"torso");s.finalSkinNames.put(model.head,"head");
        s.finalSkinNames.put(model.leftArm,"leftArm");s.finalSkinNames.put(model.rightArm,"rightArm");
        s.finalSkinNames.put(model.leftLeg,"leftLeg");s.finalSkinNames.put(model.rightLeg,"rightLeg");
    }
    public static void finalSkinPart(net.minecraft.client.model.geom.ModelPart part,boolean drawn){
        var s=ArcNativeFistsCompleteClientSegment.observer();
        if(s==null)return;
        boolean ground=s.groundSkinFrame==GuardianPoseSockets.frame();
        if(!ground&&s.shoulderSkinFrame!=GuardianPoseSockets.frame())return;
        String name=s.finalSkinNames.get(part);if(name==null)return;
        var destination=ground?s.finalGroundParts:s.finalShoulderParts;
        String key=ground?s.paid+":"+s.groundSkinFrame+":"+name:(int)Math.floor(s.shoulderSkinTime*30)+":"+name;
        if(destination.containsKey(key))return;
        var row=new LinkedHashMap<String,Object>();
        if(ground){row.put("input",s.movementInput);row.put("source_clip_times",Map.copyOf(s.groundCycles));row.put("actual_frame",s.groundSkinFrame);}
        else{row.put("source_time",s.shoulderSkinTime);row.put("actual_frame",s.shoulderSkinFrame);}
        row.put("part",name);
        row.put("position",new float[]{part.x,part.y,part.z});row.put("rotation",new float[]{part.xRot,part.yRot,part.zRot});
        row.put("exact_joint_render_returned",drawn);
        try{
            var type=Class.forName("com.atlanticpho.destiny2mod.client.mobility.EmoteSkinParts");
            var bend=((Map<?,?>)field(type,"BENDS")).get(part);
            if(bend!=null){
                var q=(org.joml.Quaternionf)call(bend,"rotation");
                row.put("actual_joint_xyzw",new float[]{q.x(),q.y(),q.z(),q.w()});
                row.put("actual_joint_pivot",call(bend,"pivot"));
            }
            var mesh=((Map<?,?>)field(type,"MESHES")).get(part);
            if(mesh instanceof List<?> list)row.put("actual_joint_mesh_quads",list.size());
        }catch(ReflectiveOperationException error){s.errors.add("Actual final skin joint: "+error);}
        destination.put(key,row);
    }
    public static void skin(LivingEntity player,int action,long identity,String bone,String clip,float time,float weight,float[] actualRotation){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||!Objects.equals(player.getUUID(),s.owner)||!s.samePaid(identity)||!Set.of(10,11,12,13,16).contains(action))return;
        if(action==11){s.shoulderSkinFrame=GuardianPoseSockets.frame();s.shoulderSkinTime=time;}
        if(s.sampledSkinChannels.add(new SkinChannel(identity,action,bone,clip)))s.skins.add(Map.of("actual_owner_uuid",player.getUUID().toString(),"actual_identity",identity,"action",action,"bone",bone,"clip",clip,"actual_sample_time",time,"actual_weight",weight,"actual_returned_rotation",actualRotation.clone(),"actual_frame",GuardianPoseSockets.frame()));}
    public static void standingSkin(LivingEntity player,Map<String,Object> actualSource,int identity,String bone,float[] actualRotation){var s=ArcNativeFistsCompleteClientSegment.observer();if(s==null||!Objects.equals(player.getUUID(),s.owner)||!(actualSource.get("cast")instanceof Number n)||n.longValue()!=GuardianActionIdentity.cast(s.paid)||s.paid==0)return;
        if(s.sampledSkinChannels.add(new SkinChannel(n.longValue(),13,bone,"standing:"+identity)))s.skins.add(Map.of("actual_owner_uuid",player.getUUID().toString(),"kind","fists_standing","actual_identity",n.longValue(),"action",13,"bone",bone,"actual_clip_identity",identity,"actual_source",new LinkedHashMap<>(actualSource),"actual_returned_rotation",actualRotation.clone(),"actual_frame",GuardianPoseSockets.frame()));}
    private Set<String> observedSequences(){var result=new LinkedHashSet<String>();for(var snapshot:sourceSnapshots)for(var host:snapshot.getAsJsonArray("actual_host_facts")){var h=host.getAsJsonObject();if(!h.has("actual_complete_owner"))continue;var owner=h.getAsJsonObject("actual_complete_owner");if(owner.get("actual_raw_paid_identity").getAsLong()!=paid)continue;for(var p:owner.getAsJsonArray("phases"))result.add(p.getAsJsonObject().get("source_sequence").getAsString());}return result;}
    private Set<String> requiredSequences(){
        var required=new LinkedHashSet<>(List.of("80C3D860","80C3D844","80C3D86C","80C3D876","80C3D875","80C3D8AF"));
        if(caseIndex==0)required.addAll(List.of("80C3D862","80C3B92F","80C3D84D","80C3D885","80C3D899","80C3D89A","80C3D8A2"));
        if(caseIndex==4)required.addAll(List.of("80C3D863","80C3B92F","80C3D84D","80C3D889","80C3D899","80C3D89A","80C3D8A2"));
        return Set.copyOf(required);
    }
    public Map<String,Object> result(){for(Map<String,Object> row;(row=audioQueue.poll())!=null;)pcm.add(row);var sequences=observedSequences();var required=requiredSequences();var missingPhases=new LinkedHashSet<>(required);missingPhases.removeAll(sequences);
        if(!finalShoulderParts.isEmpty()&&skins.stream().noneMatch(r->r.containsKey("final_model_parts")))skins.add(Map.of("final_model_parts",new LinkedHashMap<>(finalShoulderParts)));
        var missingPixels=new ArrayList<Map<String,Object>>();for(var entry:selectedDraws.entrySet())if(!pixelChanged.contains(entry.getKey()))missingPixels.add(Map.of("actual_selected_draw",entry.getKey(),"kind",entry.getValue().kind(),"material",entry.getValue().material(),"reason","no finite nonzero RGB/vector evidence; source culling/priority/visibility is not force-overridden"));
        boolean pcmActual=pcm.stream().anyMatch(r->r.get("actual_returned_bytes")instanceof Number n&&n.intValue()>0&&r.get("actual_nonzero_returned_samples")instanceof Number z&&z.intValue()>0);
        boolean bodyColour=pixels.stream().anyMatch(r->"body".equals(r.get("kind"))&&Objects.equals(r.get("source_stage"),7)&&Boolean.TRUE.equals(r.get("finite_nonzero_RGB_or_signed_vector_observed")));
        boolean bodyVector=pixels.stream().anyMatch(r->"body".equals(r.get("kind"))&&Objects.equals(r.get("source_stage"),8)&&Boolean.TRUE.equals(r.get("finite_nonzero_RGB_or_signed_vector_observed")));
        boolean cpuLive=producerRows.stream().anyMatch(r->r.get("actual_CPU_records")instanceof Number n&&n.intValue()>0);
        boolean particlePixels=pixels.stream().anyMatch(r->"particle".equals(r.get("kind"))&&Boolean.TRUE.equals(r.get("finite_nonzero_RGB_or_signed_vector_observed")));
        var actualSkinActions=new LinkedHashSet<Integer>();for(var skin:skins)if(skin.get("action")instanceof Number n)actualSkinActions.add(n.intValue());if(!groundRows.isEmpty())actualSkinActions.add(13);
        var requiredSkinActions=caseIndex==0?Set.of(10,11,12,13,16):caseIndex==4?Set.of(10,12,13,16):caseIndex==6?Set.of(10,11,13):Set.of(10,13);var missingSkinActions=new LinkedHashSet<>(requiredSkinActions);missingSkinActions.removeAll(actualSkinActions);
        boolean pcmObserverError=pcm.stream().anyMatch(r->r.containsKey("actual_PCM_observer_error"));
        var work61=work61Evidence();var work65=work65Evidence();
        boolean heldAirPose=skins.stream().anyMatch(row->Objects.equals(row.get("action"),12)
            &&Objects.equals(row.get("clip"),"native_245048_priority_action_8b2a48bc_ad99"));
        boolean execution=cpuLive&&!draws.isEmpty()&&missingSkinActions.isEmpty()&&!pcmObserverError&&errors.isEmpty()
            &&(caseIndex!=4||heldAirPose)
            &&missingPhases.isEmpty()&&pcmActual&&lastCleanup!=null&&Boolean.TRUE.equals(lastCleanup.get("all_observed_owner_resources_released"))
            &&retiredSummary!=null&&(caseIndex!=0||!projectionReturns.isEmpty())
            &&Boolean.TRUE.equals(work61.get("all_selected_Work61_evidence_complete"))&&Boolean.TRUE.equals(work65.get("all_selected_Work65_evidence_complete"));
        boolean readbacks=particlePixels&&missingPixels.isEmpty()&&bodyColour&&bodyVector;
        var retirement=new LinkedHashMap<String,Object>();retirement.put("exact_paid_retirement_observed",retiredSummary!=null);retirement.put("actual_matching_retirement_summary",retiredSummary==null?Map.of():retiredSummary.deepCopy());retirement.put("used_for_live_resource_counts",false);retirement.put("used_for_source_execution_or_pixel_credit",false);
        var r=new LinkedHashMap<String,Object>();r.put("case",caseName);r.put("actual_paid_identity",paid);r.put("actual_S2C_host_facts",List.copyOf(facts));r.put("actual_source_owner_phase_and_tail_snapshots",List.copyOf(sourceSnapshots));r.put("required_primary_source_sequences",required);r.put("actual_source_sequences",sequences);r.put("missing_primary_sequences",missingPhases);r.put("actual_allocator_CPU_to_geometry_rows",List.copyOf(producerRows));r.put("actual_original_GL_calls",List.copyOf(draws));r.put("actual_current_scene_colour_transport",sceneColourResult());r.put("actual_final_frame_receipts",List.copyOf(frames));r.put("actual_third_person_camera_frames",List.copyOf(cameraFrames.values()));r.put("actual_all_MRT_pixel_readbacks",List.copyOf(pixels));r.put("selected_source_channels_missing_pixel_evidence",missingPixels);r.put("pixel_coverage_unit","actual selected original sequence/Work/particle/material channel; raw records retain every observed geometry draw. Source visibility is not overridden for occluded parts.");r.put("actual_CPU_live_records_observed",cpuLive);r.put("actual_particle_RGB_or_vector_pixels_observed",particlePixels);r.put("actual_skin_actions",actualSkinActions);r.put("actual_Fists_ground_skin",List.copyOf(groundRows.values()));r.put("actual_Fists_final_ground_parts",List.copyOf(finalGroundParts.values()));r.put("missing_actual_skin_actions",missingSkinActions);r.put("actual_Work34_renderer_returns",List.copyOf(projectionReturns));r.put("actual_stream_returned_PCM",List.copyOf(pcm));r.put("actual_action_skin_returns",List.copyOf(skins));r.put("extended_airborne_native_hold_skin_observed",heldAirPose);r.put("actual_screen_feedback_samples",List.copyOf(colourFeedbackRows));r.put("pixel_diagnostics_requested",Boolean.getBoolean("destiny2mod.arcNativePixelChecks"));r.put("actual_resource_cleanup",List.copyOf(cleanups));r.put("actual_paid_retirement_evidence",retirement);r.put("actual_Work61_equipment_callback_and_reader_evidence",work61);r.put("actual_Work65_input_context_and_storage_evidence",work65);r.put("same_paid_nonzero_PCM_observed",pcmActual);r.put("body_colour_observed",bodyColour);r.put("body_signed_distortion_observed",bodyVector);r.put("pending_PBO_reads",pending.size());r.put("observer_errors",List.copyOf(errors));r.put("source_execution_complete",execution);r.put("gpu_readback_diagnostic_complete",readbacks);r.put("all_selected_visual_evidence_complete",execution&&readbacks);r.put("appearance_review","pending_normal_gameplay_reference_review");r.put("unvisited_original_predicates_passed",false);r.put("visual_acceptance",false);r.put("audible_acceptance",false);return r;
    }
}
