package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.NativeArcStaffAudio;
import com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeArrivalAudio;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.JsonObject;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** Passive evidence for two admitted single event layers. This never starts,
 * advances, consumes or replaces an audio stream, and grants no heard acceptance. */
public final class ArcNativeAudioLayerObserver {
    public static final String STAFF="arc_staff_original_Work3_audio_layer";
    public static final String STORM="storms_edge_original_Work31_audio_layer";
    private record Dispatch(String feature,int owner,long inventory,long identity,int sequence,int work,
            int playback,String phase,Double scheduledAt,Double delay,int action,String error) {}
    private record Pcm(int playback,int owner,int sequence,int work,int bytes,int nonzero,
            double playbackSeconds,String leaf,String media) {}
    private static final List<Dispatch> dispatches=new ArrayList<>();
    private static final ConcurrentLinkedQueue<Pcm> pcm=new ConcurrentLinkedQueue<>();
    private static final Set<Long> paidStaff=new LinkedHashSet<>();
    private static final ConcurrentLinkedQueue<String> errors=new ConcurrentLinkedQueue<>();
    private static Consumer<NativeArcStaffAudio.SourceEvent> priorStaff,ourStaff;
    private static Consumer<NativeStormsEdgeArrivalAudio.SourceEvent> priorStorm,ourStorm;
    private static volatile boolean running;
    private static Object field(Object object,String name)throws ReflectiveOperationException {
        for(Class<?> type=object.getClass();type!=null;type=type.getSuperclass())try{
            Field f=type.getDeclaredField(name);f.setAccessible(true);return f.get(object);
        }catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(object.getClass()+"."+name);
    }
    private static Object voices(Class<?> type)throws ReflectiveOperationException{
        Field f=type.getDeclaredField("VOICES");f.setAccessible(true);return f.get(null);
    }
    public static void begin(){
        if(running)throw new IllegalStateException("Audio layer observer already running");
        dispatches.clear();pcm.clear();paidStaff.clear();errors.clear();running=true;
        priorStaff=NativeArcStaffAudio.sourceEventProbe;ourStaff=e->{if(priorStaff!=null)priorStaff.accept(e);
            observe(STAFF,NativeArcStaffAudio.class,e.owner(),e.inventory(),e.identity(),e.sequence(),e.work(),0,e.phase(),.4,0x0D4EA3FB);};
        NativeArcStaffAudio.sourceEventProbe=ourStaff;
        priorStorm=NativeStormsEdgeArrivalAudio.sourceEventProbe;ourStorm=e->{if(priorStorm!=null)priorStorm.accept(e);
            observe(STORM,NativeStormsEdgeArrivalAudio.class,e.owner(),e.inventory(),e.identity(),e.sequence(),e.work(),e.playback(),e.phase(),.2,0x2EE23871);};
        NativeStormsEdgeArrivalAudio.sourceEventProbe=ourStorm;
    }
    public static void paidSnapshot(long inventory,long identity){
        if(running&&inventory==3769507633L&&GuardianActionIdentity.valid(identity))paidStaff.add(GuardianActionIdentity.cast(identity));
    }
    private static void observe(String feature,Class<?> type,Entity owner,long inventory,long identity,
            int sequence,int work,int playbackId,String phase,double expectedDelay,int expectedAction){
        if(!running||owner!=Minecraft.getInstance().player)return;
        Double at=null,delay=null;int action=0;String error=null;
        try{
            Object playback=null;
            for(Object voice:((Map<?,?>)voices(type)).values()){
                Object candidate=field(voice,"audio");
                if(playbackId!=0?System.identityHashCode(candidate)==playbackId:field(candidate,"owner")==owner){playback=candidate;break;}
            }
            if(playback!=null){
                playbackId=System.identityHashCode(playback);
                if(phase.equals("start")){
                    var pending=(List<?>)field(playback,"pending");
                    if(pending.size()!=1)throw new IllegalStateException("Original single action not pending exactly once: "+pending.size());
                    var scheduled=pending.getFirst();at=((Number)field(scheduled,"at")).doubleValue();
                    delay=((Number)field(field(scheduled,"time"),"delaySeconds")).doubleValue();
                    JsonObject selected=(JsonObject)field(scheduled,"action");
                    Object session=field(scheduled,"session");JsonObject nodes=(JsonObject)field(session,"nodes");
                    var definition=field(session,"source");
                    var entry=field(definition,"entryEvent");
                    String event=String.format(Locale.ROOT,"%08X",((Number)entry).intValue());
                    var actions=nodes.getAsJsonObject(event).getAsJsonArray("actions");
                    if(actions.size()!=1)throw new IllegalStateException("Original event action count changed");
                    action=Integer.parseUnsignedInt(actions.get(0).getAsString(),16);
                    if(selected!=nodes.getAsJsonObject(actions.get(0).getAsString())||action!=expectedAction
                            ||Math.abs(delay-expectedDelay)>1e-5||Math.abs(at-expectedDelay)>1e-5)
                        throw new IllegalStateException("Original selected action/delay not preserved");
                }
            }else if(phase.equals("start"))throw new IllegalStateException("Started source has no actual playback");
        }catch(ReflectiveOperationException|RuntimeException failure){error=failure.toString();errors.add(feature+": "+error);}
        dispatches.add(new Dispatch(feature,owner.getId(),inventory,identity,sequence,work,playbackId,phase,at,delay,action,error));
    }
    /** Duplicate only the actual returned buffer, after Minecraft requested it. */
    public static void pcmReturned(Object stream,ByteBuffer returned){
        if(!running||returned==null)return;
        try{
            Object voice=field(stream,"voice"),session=field(voice,"session"),playback=field(session,"this$0");
            String prefix=String.valueOf(field(playback,"eventPrefix"));
            if(!prefix.equals("native_skills.arc.staff_fists.")&&!prefix.equals("native_skills.arc.storms_edge_arrival."))return;
            var data=returned.duplicate().order(ByteOrder.LITTLE_ENDIAN);int bytes=data.remaining(),nonzero=0;
            while(data.remaining()>=2)if(data.getShort()!=0)nonzero++;
            Object source=field(session,"source");String leaf=String.valueOf(field(voice,"currentLeaf"));
            JsonObject node=((JsonObject)field(session,"nodes")).getAsJsonObject(leaf);
            String media=node==null?"":node.get("media").getAsString();
            if(pcm.size()<2048)pcm.add(new Pcm(System.identityHashCode(playback),((Entity)field(playback,"owner")).getId(),
                ((Number)field(source,"sequence")).intValue(),((Number)field(source,"workIndex")).intValue(),
                bytes,nonzero,((Number)field(playback,"now")).doubleValue(),leaf,media));
        }catch(ReflectiveOperationException|RuntimeException failure){errors.add("PCM: "+failure);}
    }
    private static Map<String,Object> result(String feature,Set<Long> actualThrows){
        var starts=dispatches.stream().filter(d->d.feature.equals(feature)&&d.phase.equals("start")).toList();
        var proofs=new ArrayList<Map<String,Object>>();var failures=new ArrayList<String>();
        if(starts.isEmpty())failures.add("No actual source dispatch");
        if(feature.equals(STORM)&&!new LinkedHashSet<>(starts.stream().map(Dispatch::identity).toList()).equals(actualThrows))
            failures.add("Original arrival starts do not match the three authoritative real F identities");
        if(feature.equals(STORM)&&starts.size()!=actualThrows.size())failures.add("Arrival dispatch count differs from actual F identities");
        if(feature.equals(STAFF)&&starts.stream().map(d->GuardianActionIdentity.cast(d.identity)).distinct().count()!=starts.size())
            failures.add("Duplicate source dispatch for the same paid cast");
        boolean audibleBytes=false;
        for(var start:starts){
            var reads=pcm.stream().filter(p->p.playback==start.playback&&p.owner==start.owner&&p.sequence==start.sequence&&p.work==start.work).toList();
            boolean paid=feature.equals(STORM)?actualThrows.contains(start.identity):paidStaff.contains(GuardianActionIdentity.cast(start.identity));
            if(!paid)failures.add("Source dispatch lacks actual paid parent "+start.identity);
            if(start.error!=null)failures.add(start.error);
            if(start.delay!=null&&reads.stream().anyMatch(p->p.playbackSeconds+1e-5<start.delay))failures.add("PCM requested before original action delay");
            String originalMedia=feature.equals(STORM)?"02338904":"380391E5";
            boolean nonzero=reads.stream().anyMatch(p->p.bytes>0&&p.nonzero>0&&p.media.equalsIgnoreCase(originalMedia));
            if(feature.equals(STORM)&&!nonzero)failures.add("Arrival lacks actual nonzero PCM "+start.identity);
            audibleBytes|=nonzero;
            proofs.add(Map.of("dispatch",start,"actual_paid_parent",paid,"matching_actual_PCM",reads,"nonzero_PCM",nonzero));
        }
        if(!audibleBytes)failures.add("No actual nonzero PCM on an admitted paid source");
        if(!errors.isEmpty())failures.addAll(errors);
        var out=new LinkedHashMap<String,Object>();out.put("case",feature);out.put("attempted",running);
        out.put("all_logic_passed",running&&failures.isEmpty());out.put("failure",failures.isEmpty()?null:failures);
        out.put("actual_source_and_PCM_proofs",proofs);out.put("source_lifecycle_events",dispatches.stream().filter(d->d.feature.equals(feature)).toList());
        out.put("paid_staff_casts",Set.copyOf(paidStaff));out.put("audible_acceptance",false);
        out.put("scope","One original unconditional action layer only; other event branches and native DSP remain unresolved");return out;
    }
    public static List<Map<String,Object>> results(Set<Long> actualThrows){return List.of(result(STAFF,actualThrows),result(STORM,actualThrows));}
    public static void close(){running=false;
        if(NativeArcStaffAudio.sourceEventProbe==ourStaff)NativeArcStaffAudio.sourceEventProbe=priorStaff;
        if(NativeStormsEdgeArrivalAudio.sourceEventProbe==ourStorm)NativeStormsEdgeArrivalAudio.sourceEventProbe=priorStorm;
    }
    private ArcNativeAudioLayerObserver(){}
}
