package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.render.NativeSongOfFlamePresentation;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.google.gson.*;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Reads the real paid Song's 30359/BA4 objects at existing controller ticks.
 * No event injection, phase sampling, source advancement or render call. */
public final class NativeSongFxLifecycleFeedback {
    private static final long SONG=2274196884L;
    private static final String CASE="warlock_av_song_start_record";
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String,Field> FIELDS=new HashMap<>();
    private static Path output;private static String candidate;
    private static Run current;
    private static final class Run {
        final String id;final JsonArray samples=new JsonArray(),allocations=new JsonArray();
        final Set<String> failures=new LinkedHashSet<>();
        final Set<Object> casts=Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Integer> handles=new LinkedHashSet<>(),works=new TreeSet<>(),callbacks=new TreeSet<>();
        long parent,lastTick=Long.MIN_VALUE,startTick=-1,firstCastTick=-1,naturalTick=-1,terminalTick=-1,lastRemaining=Long.MAX_VALUE;
        int owner=-1,cleanTicks,maximumBatch,maximumQueued,nextHandleAtStop=-1;boolean startSeen,terminal,stoppedObserved;
        String previous="";
        Run(String id){this.id=id;}
    }
    public static void configure(Path directory,String sha){
        output=directory.resolve("song-fx-lifecycle/receipt.json");candidate=sha;current=null;FIELDS.clear();
    }
    public static void begin(String id,long inventory){current=CASE.equals(id)&&inventory==SONG?new Run(id):null;}
    private static Object field(Object object,String name)throws ReflectiveOperationException {
        Class<?> type=object instanceof Class<?> c?c:object.getClass();String key=type.getName()+"#"+name;
        Field f=FIELDS.get(key);if(f==null){f=type.getDeclaredField(name);f.setAccessible(true);FIELDS.put(key,f);}
        return f.get(object instanceof Class<?>?null:object);
    }
    private static long number(Object object,String name)throws ReflectiveOperationException{return ((Number)field(object,name)).longValue();}
    private static Map<?,?> map(Object object,String name)throws ReflectiveOperationException{return (Map<?,?>)field(object,name);}
    private static Object owned(Map<?,?> values,Run r)throws ReflectiveOperationException {
        for(var row:values.entrySet())if(number(row.getKey(),"owner")==r.owner&&number(row.getKey(),"cast")==r.parent)return row.getValue();
        return null;
    }
    private static boolean contains(Collection<?> values,Run r)throws ReflectiveOperationException {
        for(var id:values)if(number(id,"owner")==r.owner&&number(id,"cast")==r.parent)return true;return false;
    }
    private static void require(Run r,boolean value,String failure){if(!value)r.failures.add(failure);}
    public static void tick(Minecraft mc,Snapshot server){
        var r=current;if(r==null||mc.player==null||mc.level==null||server==null||!r.id.equals(server.id()))return;
        long now=mc.level.getGameTime();if(now==r.lastTick)return;r.lastTick=now;
        var body=server.body();
        if(r.parent==0&&body!=null&&body.selectedInventory()==SONG&&body.accepted()!=null
                &&body.accepted().owner()==mc.player.getId()&&body.accepted().action()==81
                &&body.chargeNow()<body.chargeBefore()&&"SUPER".equals(body.payment())){
            r.owner=mc.player.getId();r.parent=body.accepted().identity();
        }
        if(r.parent<=0)return;
        try{
            Class<?> source=NativeSongOfFlamePresentation.class;
            require(r,field(source,"level")==mc.level,"Song30359_source_world_differs_from_actual_world");
            Object accepted=owned(map(source,"STARTS"),r),cast=owned(map(source,"CASTS"),r),queued=owned(map(source,"PACKETS"),r);
            boolean finished=contains((Collection<?>)field(source,"FINISHED"),r);
            int packets=queued instanceof Collection<?> rows?rows.size():0;r.maximumQueued=Math.max(r.maximumQueued,packets);
            if(accepted!=null){r.startSeen=true;r.startTick=number(accepted,"tick");}
            if(finished){r.terminal=true;if(r.terminalTick<0)r.terminalTick=now;}
            var row=new JsonObject();row.addProperty("client_tick",now);row.addProperty("server_tick",server.tick());
            row.addProperty("paid_parent",r.parent);row.addProperty("START_present",accepted!=null);row.addProperty("CAST_present",cast!=null);
            row.addProperty("pending_packets",packets);row.addProperty("terminal_identity_present",finished);
            String signature=(accepted!=null)+":"+(cast!=null)+":"+packets+":"+finished;
            if(cast!=null){
                if(r.firstCastTick<0)r.firstCastTick=now;r.casts.add(cast);
                require(r,r.casts.size()==1,"Song30359_actual_cast_recreated_for_same_paid_parent");
                require(r,field(cast,"owner")==mc.player,"Song30359_actual_cast_owner_differs");
                Object phase=field(cast,"phase");boolean stopped=(boolean)field(cast,"stopped"),phaseStopped=(boolean)field(phase,"stopped");
                long remaining=number(phase,"remaining");r.stoppedObserved|=stopped;
                require(r,remaining<=r.lastRemaining,"Song30359_original_lifetime_increased_or_restarted");r.lastRemaining=remaining;
                if(phaseStopped&&remaining==0&&!stopped&&r.naturalTick<0)r.naturalTick=now;
                for(Object key:map(phase,"particleWorks").keySet())r.callbacks.add(((Number)key).intValue());
                Object batch=field(cast,"batch");Map<?,?> entries=map(batch,"entries");r.maximumBatch=Math.max(r.maximumBatch,entries.size());
                int nextHandle=(int)number(batch,"nextHandle");
                if(stopped||finished){
                    if(r.nextHandleAtStop<0)r.nextHandleAtStop=nextHandle;
                    else require(r,nextHandle==r.nextHandleAtStop,"Song30359_actual_allocator_advanced_after_observed_STOP");
                }
                row.addProperty("actual_cast_object",System.identityHashCode(cast));row.addProperty("actual_phase_object",System.identityHashCode(phase));
                row.addProperty("cast_stopped",stopped);row.addProperty("phase_stopped",phaseStopped);row.addProperty("source_remaining_ticks",remaining);
                row.addProperty("phase_destroyed",(boolean)field(phase,"destroyed"));row.addProperty("batch_entries",entries.size());row.addProperty("actual_allocator_next_handle",nextHandle);
                row.addProperty("source_simulation_seconds",((Number)field(cast,"simulationTime")).doubleValue());
                int sourceHeads=0;
                for(Object entry:entries.values()){
                    Object request=field(entry,"request"),definition=field(request,"definition");
                    if((int)number(definition,"sequence")!=0x80C34BA4)continue;
                    int work=(int)number(definition,"workIndex");Object effect=field(entry,"effect");
                    int handle=(int)number(field(effect,"identity"),"poolHandle"),flags=(int)number(effect,"flagsAC");
                    if((flags&1)!=0)sourceHeads++;
                    if(r.handles.add(handle)){
                        // A first tick observation is not a birth timestamp.
                        // The allocator counter above detects actual new
                        // allocations after the first observed STOP.
                        r.works.add(work);
                        if(r.allocations.size()<16){var allocation=new JsonObject();allocation.addProperty("client_tick",now);allocation.addProperty("work",work);
                            allocation.addProperty("actual_effect_handle",handle);allocation.addProperty("particle",String.format("%08X",(int)number(effect,"particle")));
                            allocation.addProperty("published",(boolean)field(entry,"published"));allocation.addProperty("initial_birth_pending",(boolean)field(entry,"initialBirthPending"));r.allocations.add(allocation);}
                    }
                }
                row.addProperty("source_emission_heads",sourceHeads);
                if(stopped)require(r,sourceHeads==0,"Song30359_emission_head_live_after_STOP");
                signature+=":"+stopped+":"+phaseStopped+":"+remaining+":"+entries.size()+":"+sourceHeads;
            }
            var local=NativeRoamingSuperClient.state(mc.player);
            boolean released=server.superCast()!=r.parent&&(local==null||local.castId()!=r.parent);
            boolean clean=finished&&released&&accepted==null&&cast==null&&packets==0;
            r.cleanTicks=clean?r.cleanTicks+1:0;row.addProperty("server_and_client_parent_released",released);row.addProperty("consecutive_clean_ticks",r.cleanTicks);
            if(r.samples.size()<64&&(r.samples.size()<4||!signature.equals(r.previous)||clean&&r.cleanTicks<=3))r.samples.add(row);r.previous=signature;
        }catch(ReflectiveOperationException|RuntimeException failure){r.failures.add("actual_Song30359_read_failed: "+failure);}
    }
    public static JsonObject finish(String id){
        var r=current;var result=new JsonObject();result.addProperty("handled",r!=null&&r.id.equals(id));if(r==null||!r.id.equals(id))return result;
        require(r,r.parent>0,"actual_paid_Song_parent_not_observed");require(r,r.startSeen,"actual_Song30359_START_not_observed");
        require(r,r.casts.size()==1,"one_actual_Song30359_cast_not_observed");require(r,!r.handles.isEmpty(),"actual_BA4_particle_allocation_not_observed");
        require(r,r.naturalTick>=0,"original_short30359_phase_end_before_cancel_not_observed");
        require(r,r.terminal&&r.cleanTicks>=2,"same_paid_Song_terminal_and_two_clean_ticks_not_observed");
        result.addProperty("candidate_sha256",candidate);result.addProperty("case",r.id);result.addProperty("actual_owner",r.owner);result.addProperty("actual_paid_parent",r.parent);
        result.addProperty("actual_START_source_tick",r.startTick);result.addProperty("first_observed_30359_cast_tick",r.firstCastTick);
        result.addProperty("distinct_actual_cast_objects",r.casts.size());result.addProperty("original_phase_natural_end_tick",r.naturalTick);
        result.addProperty("terminal_tick",r.terminalTick);result.addProperty("cast_stopped_field_observed",r.stoppedObserved);result.addProperty("consecutive_clean_ticks",r.cleanTicks);result.addProperty("allocator_next_handle_at_first_observed_STOP",r.nextHandleAtStop);
        result.addProperty("maximum_batch_entries",r.maximumBatch);result.addProperty("maximum_queued_packets",r.maximumQueued);
        result.add("actual_source_particle_works",JSON.toJsonTree(r.works));result.add("actual_source_callback_works",JSON.toJsonTree(r.callbacks));
        result.add("actual_allocation_samples",r.allocations);result.add("actual_lifecycle_samples",r.samples);result.add("failures",JSON.toJsonTree(r.failures));
        result.addProperty("passed",r.failures.isEmpty());result.addProperty("cold_renderer_replacement_live_verified",false);
        result.addProperty("observer_injected_events_or_sampled_source",false);result.addProperty("full_persistent_body_fire_restored",false);result.addProperty("visual_acceptance",false);
        try{if(output!=null){Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(result)+"\n");}}
        catch(java.io.IOException failure){result.addProperty("artifact_write_error",failure.toString());result.addProperty("passed",false);}
        current=null;return result;
    }
    private NativeSongFxLifecycleFeedback(){}
}
