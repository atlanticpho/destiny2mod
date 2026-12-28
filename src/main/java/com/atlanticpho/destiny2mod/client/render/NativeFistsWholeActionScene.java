package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;

/** Every owned nonstartup source sequence. One scene belongs to one real phase
 * and child allocation; paid owner identity is retained separately by the host.
 * Source kind6/tag predicates are evaluated, never pruned for a convenient case.
 */
final class NativeFistsWholeActionScene implements NativeThermiteSourceTimeline.Host,
        NativeSolarWarlockMeleeParticleScene.Host,NativeSolarWarlockMeleeAuxiliary.Host,
        NativeSolarFlares.Owner {
    private static final List<String> TIMELINE_PARAMETERS=List.of("arc_fists_all_action_timeline",
        "arc_fists_surface_impact_timeline","arc_fists_model_linked_timeline");
    private static final List<String> AUXILIARY_PARAMETERS=List.of("arc_fists_action_runtime_auxiliary",
        "arc_fists_surface_runtime_auxiliary","arc_fists_model_linked_runtime_auxiliary");
    interface ActualOwner extends NativeSolarWarlockMeleeParticleScene.Host,NativeSolarWarlockMeleeAuxiliary.Host {
        NativeSolarWarlockMeleeParticleScene.Batch batch();
        /** Actual source start age, not a replay clock; supplied once per real request. */
        float actualStartAge();
        int actualPhaseSeed();
        boolean restoreWork(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock);
        float scalar(int key);
        NativeFistsActionTagPredicates.ActualTags actualTags();
        int nextOriginalRandom();
        int originalDynamicParticle(int actualSourceIndex);
    }
    interface Events {
        float selectDuration(NativeThermiteSourceTimeline.Work source,float authored);
        NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work source,NativeSolarWorkClock.State actualClock);
        void frame(long actualSourceNow);
        void endPaidOwner(String actualReason);
        void hardStop(String actualReason);
        boolean released();
    }
    record SourceData(Map<Integer,JsonObject> sequences) {}
    private static final SourceData EMPTY=new SourceData(Map.of());
    private static volatile SourceData installed=EMPTY;
    private static Map<Integer,NativeThermiteSourceTimeline.Plan> plans=Map.of();
    private static Map<Integer,NativeSkillInstancePlan<NativeFistsWholeOwner.Phase>> consumerPlans=Map.of();
    record Prepared(SourceData sources,NativeFistsActionGeometrySources.PreparedSources geometry,Map<Integer,NativeThermiteSourceTimeline.Plan> plans,Map<Integer,NativeSkillInstancePlan<NativeFistsWholeOwner.Phase>> consumers) {}
    static Prepared prepare(NativeSolarSourceAssets assets)throws IOException {
        var prepared=prepareSources(assets);
        var geometry=NativeFistsActionGeometrySources.prepare(assets);
        assets.registerParticleModels(geometry.bindings());
        assets.registerDynamicParticles(NativeFistsActionDynamicParticleSources.source());
        for(String parameter:AUXILIARY_PARAMETERS)NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,parameter);
        int size=prepared.sequences().size();
        var plans=LinkedHashMap.<Integer,NativeThermiteSourceTimeline.Plan>newLinkedHashMap(size);
        var consumers=LinkedHashMap.<Integer,NativeSkillInstancePlan<NativeFistsWholeOwner.Phase>>newLinkedHashMap(size);
        for(var entry:prepared.sequences().entrySet()){
            var plan=new NativeThermiteSourceTimeline.Plan(entry.getValue());
            plans.put(entry.getKey(),plan);
            consumers.put(entry.getKey(),NativeFistsWholeOwner.prepareConsumers(plan.workKinds(),false));
        }
        return new Prepared(prepared,geometry,Collections.unmodifiableMap(plans),Collections.unmodifiableMap(consumers));
    }
    static void install(Prepared prepared){prepared.geometry().publish();installed=prepared.sources();plans=prepared.plans();consumerPlans=prepared.consumers();}
    static void retire(Prepared owned){if(installed==owned.sources()){installed=EMPTY;plans=Map.of();consumerPlans=Map.of();}owned.geometry().retire();}
    static SourceData prepareSources(NativeSolarSourceAssets assets)throws IOException {
        return prepareSources(assets,TIMELINE_PARAMETERS);
    }
    static SourceData prepareSources(NativeSolarSourceAssets assets,List<String> timelines)throws IOException {
        var sequences=new LinkedHashMap<Integer,JsonObject>();
        for(String parameter:timelines){
            // installationParameter gives this generation its own tree.
            var manifest=assets.installationParameter(parameter);
            for(var value:manifest.getAsJsonArray("sequences")){
                var sequence=value.getAsJsonObject();
                sequences.put(hex(sequence.get("sequence").getAsString()),sequence);
            }
        }
        return new SourceData(Collections.unmodifiableMap(sequences));
    }
    static NativeSkillInstancePlan<NativeFistsWholeOwner.Phase> consumerPlan(int sequence){return Objects.requireNonNull(consumerPlans.get(sequence));}
    static Set<Integer> consumerKinds(int sequence){return Objects.requireNonNull(plans.get(sequence)).workKinds();}
    static Set<Integer> sourceSequences(){return installed.sequences().keySet();}
    static String originalBoundKey(int sequence,int index){
        var source=Objects.requireNonNull(installed.sequences().get(sequence),"Actual Fists source timeline not installed");
        var keys=source.getAsJsonArray("bound_keys");if(index<0||index>=keys.size())throw new IllegalArgumentException("Actual original sequence bound input missing");return keys.get(index).getAsString();
    }
    /** Finite body/HUD/camera windows remain visible through an MC pose change.
     * Looping screen/particle heads are closed by their enclosing MC episode;
     * CPU particle tails and audio retain their own source lifetimes. */
    static float originalPresentationSeconds(int sequence){
        var source=Objects.requireNonNull(installed.sequences().get(sequence),"Actual Fists timeline required");
        float result=0;
        for(var value:source.getAsJsonArray("works")){
            var work=value.getAsJsonObject();int kind=work.get("kind").getAsInt();
            if(kind!=5&&kind!=14&&kind!=21)continue;
            float end=work.getAsJsonArray("configured_delay_range").get(1).getAsFloat()
                +work.getAsJsonArray("configured_duration_range").get(1).getAsFloat();
            result=Math.max(result,end);
        }
        return result;
    }
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private final ActualOwner owner;
    private final SourceData sourceData;
    private final Events events;
    private final NativeThermiteSourceTimeline timeline;
    private final NativeSolarWarlockMeleeParticleScene particleScene;
    private final NativeSolarWarlockMeleeAuxiliary auxiliary;
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    private record ParticleWork(NativeSolarWork4 original,NativeSolarWorkClock.State clock,
                                NativeSolarSequenceOwner.Callbacks callbacks) {}
    private final Map<Integer,ParticleWork> particles=new LinkedHashMap<>();
    private boolean headStopped,closed;
    private final Map<Integer,Integer> actualStarts=new LinkedHashMap<>(),actualEnds=new LinkedHashMap<>(),actualStops=new LinkedHashMap<>(),actualZeroEffectStarts=new LinkedHashMap<>();
    NativeFistsWholeActionScene(ActualOwner actualOwner,Events actualEvents) {
        this(actualOwner,actualEvents,installed,plans.get(actualOwner.sequence()));
    }
    /** A caller supplies its own prepared sequence closure. Sharing the
     * Work transport does not instantiate Fists owners, inputs or siblings. */
    NativeFistsWholeActionScene(ActualOwner actualOwner,Events actualEvents,SourceData source,NativeThermiteSourceTimeline.Plan plan) {
        owner=Objects.requireNonNull(actualOwner);events=Objects.requireNonNull(actualEvents);
        sourceData=Objects.requireNonNull(source);
        var kinds=plan.workKinds();
        particleScene=kinds.contains(4)?new NativeSolarWarlockMeleeParticleScene(this,owner.batch()):null;
        auxiliary=kinds.contains(23)||kinds.contains(33)||kinds.contains(39)?new NativeSolarWarlockMeleeAuxiliary(this):null;
        timeline=new NativeThermiteSourceTimeline(plan,owner.actualPhaseSeed(),this);timeline.start(owner.actualStartAge());
    }
    boolean active(){return !closed&&!headStopped&&timeline.active();}
    void advance(long actualDelta){if(active())timeline.advance(actualDelta);}
    void frame(long actualNow){if(!closed)events.frame(actualNow);}
    void endPaidOwner(String reason){if(closed||headStopped)return;headStopped=true;timeline.stopAll();events.endPaidOwner(reason);}
    void hardStop(String reason){if(closed)return;endPaidOwner(reason);events.hardStop(reason);for(var p:particles.values())p.original().stopOriginalSlot28();closed=true;}
    boolean released(){return (headStopped||!timeline.active())&&(auxiliary==null||auxiliary.released())&&events.released();}
    public float scalar(int key){return owner.scalar(key);}
    public boolean sourcePredicate(int group,NativeSolarSourceGroup.Predicate source,boolean finish){return NativeFistsActionTagPredicates.test(sequence(),group,source,owner.actualTags());}
    public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return w.kind()==4||w.kind()==23||w.kind()==33||w.kind()==39?authored:events.selectDuration(w,authored);}
    public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed) {
        if(!owner.restoreWork(w,clock))return;
        NativeSolarSequenceOwner.Callbacks cb;
        if(w.kind()==4) {
            // The source sequence owns one runtime40 and clock per static
            // Work. Group repetition restarts that Work's retained effect
            // chain; allocating a new wrapper here discards its weak head.
            var particle=particles.get(w.index());
            if(particle==null) {
                
                var original=owner.batch().createWork(owner.batch().sourceDefinition(sequence(),w.index()),clock,particleScene);
                particle=new ParticleWork(original,clock,original.callbacks());particles.put(w.index(),particle);
            } else if(particle.clock()!=clock)throw new IllegalStateException("Source Work4 clock changed across group repeat");
            cb=particle.callbacks();
        } else if(w.kind()==23||w.kind()==33||w.kind()==39) {
            cb=auxiliary.create(w,clock);
        } else cb=events.create(w,clock);
        if(cb==null||!cb.hasStart08())throw new IllegalStateException("Actual Fists source callback missing "+sequence()+":"+w.index());
        callbacks.put(w.index(),cb);cb.start08(w.index(),clock,elapsed);actualStarts.merge(w.index(),1,Integer::sum);
        if(w.kind()==4&&particles.get(w.index()).original().originalEffectCount()==0)actualZeroEffectStarts.merge(w.index(),1,Integer::sum);
    }
    public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){actualEnds.merge(w.index(),1,Integer::sum);var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),clock);if(w.kind()==4)owner.batch().stopMcWork(identity(),w.index());}
    public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){actualStops.merge(w.index(),1,Integer::sum);var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),clock);if(w.kind()==4)owner.batch().stopMcWork(identity(),w.index());}
    public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float delta){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),clock,delta);}
    public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),clock,hidden);}
    public void completed(){}
    Map<String,Object> snapshot(){
        var source=Objects.requireNonNull(sourceData.sequences().get(sequence()));var counts=new LinkedHashMap<Integer,Integer>();
        for(var entry:particles.entrySet())counts.put(entry.getKey(),entry.getValue().original().originalEffectCount());
        var out=new LinkedHashMap<String,Object>();out.put("source_sequence",String.format("%08X",sequence()));out.put("actual_source_allocation",scope());out.put("original_declared_Works",source.getAsJsonArray("works").size());out.put("actual_Work_START_callbacks",Map.copyOf(actualStarts));out.put("actual_Work_END_callbacks",Map.copyOf(actualEnds));out.put("actual_Work_STOP_callbacks",Map.copyOf(actualStops));out.put("actual_Work4_START_without_effect_allocations",Map.copyOf(actualZeroEffectStarts));out.put("actual_Work4_published_effect_records",counts);out.put("record_count_scope","Original linked effect allocations; not CPU live records, GL execution or visible pixels");out.put("active",active());out.put("released",released());out.put("head_stopped",headStopped);out.put("hard_closed",closed);return Map.copyOf(out);
    }
    public Object identity(){return owner.identity();}public int scope(){return owner.scope();}public int sequence(){return owner.sequence();}public int actorId(){return owner.actorId();}public int lightActorId(){return owner.lightActorId();}public long sourceNow(){return owner.sourceNow();}
    public NativeSolarMcParticleScene.Inputs inputs(){return owner.inputs();}
    public NativeSolarObjectChannels.Snapshot channels(){return owner.channels();}
    public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return owner.particlePoses(selector,particle);}
    public int originalDynamicParticle(int index){return owner.originalDynamicParticle(index);}
    public float[] motion(){return owner.motion();}public NativeSolarGrenadeFactory.Resources resource(){return owner.resource();}
    public List<NativeSolarWork33.Pose> poses(int selector){return owner.poses(selector);}public NativeSolarMcSpace space(){return owner.space();}
    public int ownerViewClass(){return owner.ownerViewClass();}public int ownerViewMask(){return owner.ownerViewMask();}public int sourceWrapper(){return owner.sourceWrapper();}
    public int nextOriginalRandom(){return owner.nextOriginalRandom();}
    List<NativeSolarMcLightFrame.Input> lights(){return auxiliary==null?List.of():auxiliary.lights();}void screens(List<NativeSolarMcScreenFrame.Input> out){if(auxiliary!=null)auxiliary.screens(out);}
    public List<NativeSolarWork39Render.Collected> flareRecords(){return auxiliary==null?List.of():auxiliary.flares();}
    Map<Integer,List<NativeSolarWork39Render.Collected>> sourceFlareGroups(){return auxiliary==null?Map.of():auxiliary.flaresByResource();}
}
