package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.ProximityKnifeLifecyclePacket;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/** Opt-in development delay of the original validated packet object. No server
 * phase, timestamp, action duration, or release-visibility message is changed. */
final class NativeProximityKnifeLateReceiptDiagnostic {
    private static final boolean HARNESS=Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness");
    private static final int DELAY=HARNESS?Integer.getInteger("destiny2mod.proximityKnifeLateReceiptTicks",0):0;
    private static final int PHASE=ProximityKnifeLifecyclePacket.RELEASE;
    private record Key(int phase,int target,long tick) {}
    private record Pending(NativeSolarGrenadeOwner.Identity id,ProximityKnifeLifecyclePacket original,long dueOrdinal) {}
    private static final class Trace {
        final Set<Key> received=new HashSet<>();
        final List<Map<String,Object>> receipts=new ArrayList<>(),starts=new ArrayList<>(),works=new ArrayList<>();
    }
    private static final Map<NativeSolarGrenadeOwner.Identity,Trace> TRACES=new LinkedHashMap<>();
    private static final List<Pending> PENDING=new ArrayList<>();
    static boolean enabled(){
        if(DELAY<0||DELAY>40)throw new IllegalArgumentException("Bounded real-receipt delay must be 0..40 client ticks");
        return HARNESS&&DELAY>0;
    }
    private static Trace trace(NativeSolarGrenadeOwner.Identity id){
        if(!TRACES.containsKey(id)&&TRACES.size()>=64)throw new IllegalStateException("Proximity late-receipt diagnostic capacity");
        return TRACES.computeIfAbsent(id,k->new Trace());
    }
    private static float partial(){return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);}
    private static long ordinal(NativeSolarGrenadeOwner.Identity id){
        // Actual continuous ClientLevel.tickTime ordinal, not mutable world time
        // and not a render-frame counter. This API is read only for this probe.
        return ((Number)NativeSkillClientClock.diagnostic(id.owner(),id.cast(),partial()).get("simulation_tick_ordinal")).longValue();
    }
    private static Map<String,Object> packetRow(String event,NativeSolarGrenadeOwner.Identity id,ProximityKnifeLifecyclePacket p){
        var row=new LinkedHashMap<String,Object>();row.put("event",event);row.put("owner",id.owner());row.put("cast",id.cast());
        row.put("phase",p.phase());row.put("target",p.targetId());row.put("original_server_tick",p.serverTick());row.put("original_publication_tick",p.serverPublishedTick());
        row.put("original_packet_object_identity",System.identityHashCode(p));row.put("actual_client_ordinal",ordinal(id));
        row.put("mapped_server_ticks",NativeSkillClientClock.serverTicks(id.owner(),id.cast(),partial()));
        row.put("actual_world_tick",Minecraft.getInstance().level.getGameTime());row.put("requested_real_client_tick_delay",DELAY);return row;
    }
    /** Invoked only after normal production validation/binding has accepted p. */
    static boolean hold(ProximityKnifeLifecyclePacket p){
        if(!enabled()||p.phase()!=PHASE)return false;
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());
        if(!NativeSkillClientClock.bound(id.owner(),id.cast()))throw new IllegalStateException("Delay requires the real accepted CAST clock");
        var trace=trace(id);if(!trace.received.add(new Key(p.phase(),p.targetId(),p.serverTick())))return true;
        if(PENDING.size()>=128)throw new IllegalStateException("Real-receipt delay queue capacity");
        long received=ordinal(id),due=received+DELAY;
        var row=packetRow("validated_original_packet_held",id,p);row.put("due_client_ordinal",due);trace.receipts.add(row);
        PENDING.add(new Pending(id,p,due));return true;
    }
    /** Runs before this frame obtains the cast's frozen FrameTime/synchronizes.
     * Require a previous actual source frame beyond the real event timestamp;
     * otherwise a long frame could merely admit it normally inside catch-up. */
    static void deliver(Consumer<ProximityKnifeLifecyclePacket> productionAdmission){
        if(!enabled())return;
        for(var pending:List.copyOf(PENDING))if(ordinal(pending.id())>=pending.dueOrdinal()){
            var existing=NativeProximityKnifePresentation.diagnosticCasts().stream().filter(c->c.id.equals(pending.id())).findFirst().orElse(null);
            if(existing==null||existing.simulationTime<=pending.original().serverTick()/20.+1e-8)continue;
            PENDING.remove(pending);var p=pending.original();var row=packetRow("same_original_packet_delivered",pending.id(),p);
            row.put("due_client_ordinal",pending.dueOrdinal());row.put("source_simulation_before_admission",existing.simulationTime);trace(pending.id()).receipts.add(row);
            productionAdmission.accept(p); // Same immutable object, not a copied or synthetic phase.
        }
    }
    static void phaseStarted(NativeProximityKnifePresentation.Phase phase,double before,double after){
        if(!enabled()||phase.scope!=1)return;
        var row=new LinkedHashMap<String,Object>();row.put("sequence",String.format("%08X",phase.sequence));row.put("scope",phase.scope);row.put("target",phase.targetId);
        row.put("born_server_seconds",phase.born);row.put("simulation_before_start",before);row.put("simulation_after_start",after);
        row.put("actual_start_elapsed_seconds",phase.startElapsedSeconds);row.put("previous_age_seconds",phase.previousAge);
        var frame=Objects.requireNonNull(phase.cast.clockFrame);row.put("frozen_clock_frame",frame.frame());row.put("frozen_clock_server_seconds",frame.serverSeconds());
        row.put("frozen_clock_client_ordinal",frame.simulationOrdinal());row.put("actual_pose_frame",GuardianPoseSockets.frame());
        trace(phase.cast.id).starts.add(row);
    }
    static void workStarted(NativeProximityKnifePresentation.Phase phase,NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(!enabled()||phase.scope!=1)return;
        var row=new LinkedHashMap<String,Object>();row.put("sequence",String.format("%08X",phase.sequence));row.put("work",work.index());row.put("kind",work.kind());
        row.put("source_elapsed_seconds",elapsed);row.put("selected_duration_seconds",clock.selectedDuration);row.put("remaining_source_ticks",clock.remainingTicks);
        row.put("remaining_seconds",clock.remainingTicks==-1?-1:NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks));
        row.put("allocation_source_seconds",phase.cast.simulationTime);row.put("phase_born_server_seconds",phase.born);row.put("actual_pose_frame",GuardianPoseSockets.frame());
        var trace=trace(phase.cast.id);if(trace.works.size()<256)trace.works.add(row);
    }
    static Map<String,Object> snapshot(NativeSolarGrenadeOwner.Identity id){
        if(!enabled()||id==null)return Map.of();var trace=TRACES.get(id);if(trace==null)return Map.of();
        return Map.of("default_off",true,"development_diagnostic",true,"selected_real_phase",PHASE,"requested_delay_client_ticks",DELAY,
            "actual_original_packet_receipts",List.copyOf(trace.receipts),"actual_phase_starts",List.copyOf(trace.starts),"actual_work_starts",List.copyOf(trace.works));
    }
    static boolean startedInCurrentFrame(NativeSolarGrenadeOwner.Identity id){
        if(!enabled()||id==null)return false;var trace=TRACES.get(id);if(trace==null)return false;
        long frame=NativeSkillClientClock.frame(id.owner(),id.cast(),partial()).frame();
        return trace.starts.stream().anyMatch(row->((Number)row.get("frozen_clock_frame")).longValue()==frame);
    }
    static void require(NativeSolarGrenadeOwner.Identity id){
        if(!enabled())return;var trace=Objects.requireNonNull(TRACES.get(id),"No actual delayed Proximity receipt");
        var held=trace.receipts.stream().filter(r->r.get("event").equals("validated_original_packet_held")).toList();
        var delivered=trace.receipts.stream().filter(r->r.get("event").equals("same_original_packet_delivered")).toList();
        if(held.isEmpty()||delivered.size()!=held.size()||trace.starts.isEmpty())throw new IllegalStateException("Actual receipt/late phase evidence incomplete");
        for(var row:delivered){
            if(((Number)row.get("actual_client_ordinal")).longValue()<((Number)row.get("due_client_ordinal")).longValue())throw new IllegalStateException("Receipt delivered before real tick delay");
            if(held.stream().noneMatch(r->Objects.equals(r.get("original_packet_object_identity"),row.get("original_packet_object_identity"))&&Objects.equals(r.get("original_server_tick"),row.get("original_server_tick"))&&Objects.equals(r.get("original_publication_tick"),row.get("original_publication_tick"))))throw new IllegalStateException("Delivered receipt is not the original actual packet");
        }
        for(var row:trace.starts){
            double before=((Number)row.get("simulation_before_start")).doubleValue(),after=((Number)row.get("simulation_after_start")).doubleValue(),born=((Number)row.get("born_server_seconds")).doubleValue(),elapsed=((Number)row.get("actual_start_elapsed_seconds")).doubleValue();
            if(before!=after||elapsed<=0||Math.abs(elapsed-Math.max(0,before-born))>1e-5||Math.abs(elapsed-((Number)row.get("previous_age_seconds")).doubleValue())>1e-5)throw new IllegalStateException("Late Proximity phase rewound, replayed age zero, or lost its actual elapsed baseline");
        }
        if(trace.works.stream().noneMatch(row->{int kind=((Number)row.get("kind")).intValue();return(kind==4||kind==39)&&((Number)row.get("source_elapsed_seconds")).doubleValue()>0;}))throw new IllegalStateException("No actual late visible source Work consumed elapsed time");
        for(var row:trace.works)if(((Number)row.get("remaining_source_ticks")).longValue()!=-1){
            double elapsed=((Number)row.get("source_elapsed_seconds")).doubleValue(),duration=((Number)row.get("selected_duration_seconds")).doubleValue(),remaining=((Number)row.get("remaining_seconds")).doubleValue();
            if(Math.abs(remaining-Math.max(0,duration-elapsed))>1e-4)throw new IllegalStateException("Actual late source Work duration replayed instead of consuming elapsed");
        }
    }
    static void retire(NativeSolarGrenadeOwner.Identity id){PENDING.removeIf(p->p.id().equals(id));}
    static void clear(){PENDING.clear();TRACES.clear();}
    private NativeProximityKnifeLateReceiptDiagnostic(){}
}
