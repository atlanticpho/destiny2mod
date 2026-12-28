package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Complete D860 owned visual projection. Original G0..G8, including G1's
 * indefinite weapon action and G2's .6 second child/feedback/audio ancestry,
 * remain intact. G9/W31's unresolved native gameplay predicate is retained in
 * the catalog and receipt, outside this visual dispatcher. W30 is in G8.
 * No source threshold, duration, location or missing input is fabricated. */
final class NativeFistsWholeStartupScene implements NativeThermiteSourceTimeline.Host,
        NativeSolarWarlockMeleeParticleScene.Host,NativeSolarWarlockMeleeAuxiliary.Host,
        NativeSolarFlares.Owner {
    static final int SEQUENCE=0x80C3D860;
    static final Set<Integer> WORKS=Set.of(11,12,13,14,15,16,17,19,20,21,22,25,26,27,29,30);
    private static final Set<Integer> EVENT_KINDS=Set.of(6,13,16,18,19);

    /** Concrete unified Fists event consumers are supplied by the whole owner.
     * Every remaining source kind must have an implementation before birth;
     * no optional callback or placeholder success is accepted here. */
    interface Events {
        Set<Integer> supportedKinds();
        float selectDuration(NativeThermiteSourceTimeline.Work work,float authored);
        NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock);
        /** Advances existing child/feedback/audio owners at the actual source
         * time. It must not replay a Work callback or allocate a missing pose. */
        void frame(long actualSourceNow);
        boolean released();
        void endPaidOwner(String actualReason);
        void hardStop(String actualReason);
        Map<String,Object> snapshot();
    }
    private static JsonArray boundKeys;
    private static NativeThermiteSourceTimeline.Plan startupPlan;
    private static NativeSkillInstancePlan<NativeFistsWholeOwner.Phase> consumerPlan;
    static NativeSkillInstancePlan<NativeFistsWholeOwner.Phase> consumerPlan(){return consumerPlan;}
    static Set<Integer> consumerKinds(){return Objects.requireNonNull(startupPlan).workKinds();}
    static String originalBoundKey(int index){
        var keys=Objects.requireNonNull(boundKeys,"Actual Fists startup source timeline not installed");
        if(index<0||index>=keys.size())throw new IllegalArgumentException("Actual original startup bound input missing");
        return keys.get(index).getAsString();
    }
    private static NativeFistsAllocationRoutes.Prepared routeSource;

    final NativeFistsStartPresentation.Cast cast;
    private final Events events;
    private final NativeSolarGrenadeFactory.Resources resources;
    private final NativeFistsStartRoutes routes;
    private final NativeSolarWarlockMeleeParticleScene particleScene;
    private final NativeSolarWarlockMeleeAuxiliary auxiliary;
    private final NativeThermiteSourceTimeline timeline;
    private final Map<Integer,NativeSolarWork4> originals=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    final Map<Integer,Integer> actualStarts=new LinkedHashMap<>(),actualEnds=new LinkedHashMap<>(),blockedStarts=new LinkedHashMap<>();
    private final Map<Integer,Integer> allStarts=new LinkedHashMap<>(),allEnds=new LinkedHashMap<>();
    int starts,ends;boolean closed,headStopped;private String stopReason="not_stopped";

    static void install(NativeSolarSourceAssets assets)throws IOException{
        var source=assets.installationParameter("arc_fists_start_full_timeline");
        JsonObject visualSource=null;
        for(var value:source.getAsJsonArray("sequences")){
            var row=value.getAsJsonObject();
            if(row.get("sequence").getAsString().equals("80C3D860")){visualSource=row;break;}
        }
        boundKeys=visualSource.getAsJsonArray("bound_keys");
        // This installation owns the tree. Detach only the gameplay child G9.
        var children=visualSource.getAsJsonArray("groups").get(0).getAsJsonObject().getAsJsonArray("children");
        for(int i=children.size()-1;i>=0;i--)if(children.get(i).getAsInt()==(9<<16))children.remove(i);
        // Action declarations are source inventory metadata, not clock data.
        // Carry their exact authored actor/name into the callback input rather
        // than guessing an action from a current MC pose or perspective.
        var inventory=assets.installationParameter("arc_fists_start_full_inventory").getAsJsonArray("works");
        var works=visualSource.getAsJsonArray("works");
        for(int work=0;work<=3;work+=3)
            works.get(work).getAsJsonObject().add("action",inventory.get(work).getAsJsonObject().get("action"));
        startupPlan=new NativeThermiteSourceTimeline.Plan(visualSource);
        consumerPlan=NativeFistsWholeOwner.prepareConsumers(startupPlan.workKinds(),true);
        // Work4 registration is owned by the generation's action geometry pass.
        NativeFistsHandLayerSources.install(assets);
        routeSource=NativeFistsAllocationRoutes.installed(SEQUENCE);
        NativeFistsDisplaySources.install(assets);
    }
    static void clearSource(){boundKeys=null;startupPlan=null;consumerPlan=null;routeSource=null;NativeFistsHandLayerSources.clear();}
    NativeFistsWholeStartupScene(NativeFistsStartPresentation.Cast cast,NativeSolarGrenadeFactory.Resources resources,Events actualEvents){
        this.cast=Objects.requireNonNull(cast);this.resources=Objects.requireNonNull(resources);events=Objects.requireNonNull(actualEvents);
        if(!events.supportedKinds().containsAll(EVENT_KINDS))throw new IllegalStateException("Whole Fists child/feedback/audio/weapon consumers required before real birth");
        routes=new NativeFistsStartRoutes(cast,Objects.requireNonNull(routeSource));particleScene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);auxiliary=new NativeSolarWarlockMeleeAuxiliary(this);
        timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(startupPlan),cast.random.state(),this);timeline.start((float)cast.frameAge);
    }
    boolean active(){return !closed&&!headStopped&&timeline.active();}
    void advance(long delta){if(active())timeline.advance(delta);}
    /** Actual paid END releases this source owner, preserving published particle
     * CPU128 tails. Actual hard STOP clears the enclosing batch separately. */
    void endPaidOwner(String actualReason){if(closed||headStopped)return;stopReason=Objects.requireNonNull(actualReason);headStopped=true;timeline.stopAll();events.endPaidOwner(actualReason);}
    void frame(long actualSourceNow){if(!closed)events.frame(actualSourceNow);}
    void close(){if(closed)return;endPaidOwner("actual_owner_close");closed=true;events.hardStop("actual_owner_close");for(var o:originals.values())o.stopOriginalSlot28();}
    boolean released(){return headStopped&&auxiliary.released()&&events.released();}
    Map<Integer,Integer> actualRecordCounts() {
        var counts = cast.batch.publishedWorkCounts(this);
        for (int work : WORKS) counts.putIfAbsent(work, 0);
        return counts;
    }
    public Object identity(){return this;}public int scope(){return 0;}public int sequence(){return SEQUENCE;}public int actorId(){return cast.owner.getId();}public long sourceNow(){return cast.sourceNow();}
    public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}public NativeSolarGrenadeFactory.Resources resource(){return resources;}public NativeSolarMcSpace space(){return cast.space();}
    public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
    public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return routes.poses(selector);}public List<NativeSolarWork33.Pose> poses(int selector){return routes.poses(selector);}
    /** MC actual entity velocity uses blocks/tick; source particle frame motion
     * uses source units/second, like the existing full actor particle scene. */
    public float[] motion(){var v=cast.space().vectorFromMc(cast.owner.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}public int ownerViewClass(){return cast.inputs.ownerViewClass();}public int ownerViewMask(){return cast.inputs.ownerViewMask();}public int sourceWrapper(){return 0x80C310AB;}
    public float[] cameraPoint(){var v=cast.inputs.camera();return new float[]{v.x(),v.y(),v.z(),1};}
    public float scalar(int actualKey){throw new IllegalArgumentException("Unadmitted gameplay scalar "+String.format("%08X",actualKey)+"; G9 is not forced");}
    public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return EVENT_KINDS.contains(work.kind())?events.selectDuration(work,authored):authored;}
    public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        // The source seek can call start even for a completed Work. Only
        // persistent state and future events belong to a restored presentation.
        if (cast.restored() && elapsed > 0
                && (clock.remainingTicks == 0 || work.kind() == 6 || work.kind() == 13)) return;
        allStarts.merge(work.index(),1,Integer::sum);
        if(work.index()==1){NativeArcStartCameraWork.begin(cast.owner,cast.identity().cast(),SEQUENCE,1,sourceNow());return;}
        if(work.index()==2){cast.hud.start(work,clock,elapsed);return;}
        if(work.index()==28){cast.body.start(work,clock,elapsed);return;}
        if(WORKS.contains(work.index())){
            starts++;actualStarts.merge(work.index(),1,Integer::sum);
            if(!cast.admitsSourceStart(work.index())){blockedStarts.merge(work.index(),1,Integer::sum);return;}

            var original=cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,work.index()),clock,particleScene);
            originals.put(work.index(),original);var cb=original.callbacks();callbacks.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);return;
        }
        var cb=NativeFistsDisplaySources.WORKS.contains(work.index())?auxiliary.create(work,clock):EVENT_KINDS.contains(work.kind())?events.create(work,clock):null;
        if(cb==null||!cb.hasStart08())throw new IllegalStateException("Unimplemented original D860 Work callback "+work.index()+" kind"+work.kind());callbacks.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);
    }
    public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        allEnds.merge(work.index(),1,Integer::sum);
        if(work.index()==1){NativeArcStartCameraWork.end(cast.owner,cast.identity().cast(),SEQUENCE,1,sourceNow(),"original_Work21_end");return;}
        if(work.index()==2){cast.hud.end("original_Work2_end");return;}if(work.index()==28){cast.body.end("original_Work28_end");return;}
        var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);
        if(WORKS.contains(work.index())){cast.batch.stopMcWork(this,work.index());ends++;actualEnds.merge(work.index(),1,Integer::sum);}
    }
    public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        if(work.index()==1){NativeArcStartCameraWork.end(cast.owner,cast.identity().cast(),SEQUENCE,1,sourceNow(),stopReason);return;}
        if(work.index()==2){cast.hud.end(stopReason);return;}if(work.index()==28){cast.body.end(stopReason);return;}
        var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(WORKS.contains(work.index()))cast.batch.stopMcWork(this,work.index());
    }
    public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float delta){if(work.index()==1){NativeArcStartCameraWork.progress(cast.owner,cast.identity().cast(),SEQUENCE,1,sourceNow());return;}var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,delta);}
    public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
    public void completed(){}
    List<NativeSolarMcLightFrame.Input> lights(){return auxiliary.lights();}void screens(List<NativeSolarMcScreenFrame.Input> out){auxiliary.screens(out);}
    public List<NativeSolarWork39Render.Collected> flareRecords(){return auxiliary.flares();}public int nextOriginalRandom(){cast.random.originalNextUpper16();return cast.random.state();}
    Map<String,Object> snapshot(){var r=new LinkedHashMap<String,Object>();r.put("sequence","80C3D860");r.put("all_original_work_count",32);r.put("all_original_group_count",10);r.put("particle_work_set",WORKS.stream().sorted().toList());r.put("actual_all_work_starts",Map.copyOf(allStarts));r.put("actual_all_work_ends",Map.copyOf(allEnds));r.put("source_head_active",active());r.put("source_head_stopped",headStopped);r.put("stop_reason",stopReason);r.put("source_auxiliary_released",auxiliary.released());r.put("actual_event_consumers",events.snapshot());r.put("G9_original_predicate_key","405A8309");r.put("G9_original_gameplay_Work31_preserved_not_executed",true);r.put("W30_original_G8_visual_retained",true);r.put("native_creator_phase_verified",false);r.put("visual_acceptance",false);return r;}
}
