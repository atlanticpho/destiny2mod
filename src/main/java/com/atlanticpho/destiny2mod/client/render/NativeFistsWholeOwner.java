package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** One real paid Fists owner and every actual phase/child allocation. The
 * original phase numbers remain source identities. The accepted MC action to
 * phase policy is explicit and does not claim native input event semantics. */
@NativeRenderLayout.Root(catalog=NativeFistsStartSourceAssetPins.CATALOG)
final class NativeFistsWholeOwner {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    /** A live allocation has reference identity. Its parent, actor and channel
     * contents are payload, never part of the runtime map/set key. */
    static final class Allocation {
        private final long id,actualContactEvent;
        private final int wrapper;
        private final LivingEntity controlledActor;
        private final Object actualParent;
        private final NativeSolarWork16.Frame independentFrame;
        private final float[] actualContactLocal;
        private final boolean actualContactTarget;
        private final double actualBirthOrdinal;
        private final Map<Integer,NativeSolarWork33.Pose> actualExternalFrames;
        Allocation(long id,int wrapper,LivingEntity controlledActor,Object actualParent,
                   NativeSolarWork16.Frame independentFrame,float[] actualContactLocal,long actualContactEvent,
                   boolean actualContactTarget,double actualBirthOrdinal,Map<Integer,NativeSolarWork33.Pose> actualExternalFrames) {
            this.controlledActor=Objects.requireNonNull(controlledActor);
            if(id<=0)throw new IllegalArgumentException();
            this.id=id;this.wrapper=wrapper;this.actualParent=actualParent;this.independentFrame=independentFrame;
            this.actualContactLocal=actualContactLocal==null?null:actualContactLocal.clone();
            this.actualContactEvent=actualContactEvent;this.actualContactTarget=actualContactTarget;
            this.actualBirthOrdinal=actualBirthOrdinal;this.actualExternalFrames=Map.copyOf(actualExternalFrames);
        }
        long id(){return id;}
        int wrapper(){return wrapper;}
        LivingEntity controlledActor(){return controlledActor;}
        Object actualParent(){return actualParent;}
        NativeSolarWork16.Frame independentFrame(){return independentFrame;}
        float[] actualContactLocal(){return actualContactLocal;}
        long actualContactEvent(){return actualContactEvent;}
        boolean actualContactTarget(){return actualContactTarget;}
        double actualBirthOrdinal(){return actualBirthOrdinal;}
        Map<Integer,NativeSolarWork33.Pose> actualExternalFrames(){return actualExternalFrames;}
    }
    /** Only real source/MC engine input adapters live here. Phase selection,
     * allocation, all visual Work dispatch and lifetimes are concrete below. */
    interface Bindings {
        NativeFistsVisualChannels.Context context(NativeFistsWholeOwner actualPaidOwner,
            Allocation actual,NativeFistsVisualChannels.Context actualParent,Map<String,float[]> creation);
        NativeSolarRoutes.Socket namedSocket(Phase actual,int originalName,int originalSelector);
        NativeFistsActionTagPredicates.ActualTags actualTags(Phase actual);
        NativeSolarDynamicParticles.OriginalTags originalTopRootTags(Phase actual);
        void prepareCameraChannels(NativeFistsWholeOwner actual);
        void actualFactsChanged(NativeFistsWholeOwner actual);
        NativeSolarSequenceOwner.Callbacks originalInputWrite2(Phase actual,NativeThermiteSourceTimeline.Work source,NativeSolarWorkClock.State actualClock);
        NativeSolarSequenceOwner.Callbacks originalInputWrite3(Phase actual,NativeThermiteSourceTimeline.Work source,NativeSolarWorkClock.State actualClock);
        void frame(NativeFistsWholeOwner actualOwner);
        void retire(NativeFistsWholeOwner actualOwner);
        Map<String,Object> snapshot(NativeFistsWholeOwner actualOwner);
    }
    @FunctionalInterface
    private interface WorkHandler {
        NativeSolarSequenceOwner.Callbacks create(Phase.Events host,NativeThermiteSourceTimeline.Work work,
                                                  NativeSolarWorkClock.State clock);
    }
    // The registry is shared by installed source sequences. Factories receive
    // their actual actor/phase only when a selected Work starts.
    private static final Map<Integer,WorkHandler> WORK_HANDLERS=Map.ofEntries(
        Map.entry(2,(e,w,c)->e.bindings().originalInputWrite2(e.phase(),w,c)),
        Map.entry(3,(e,w,c)->e.bindings().originalInputWrite3(e.phase(),w,c)),
        Map.entry(5,(e,w,c)->e.phase().body(w,c)),
        Map.entry(6,(e,w,c)->e.phase().audio.create(w,c)),
        Map.entry(13,Phase.Events::feedback),
        Map.entry(14,(e,w,c)->e.phase().shared.create(w,c)),
        Map.entry(16,(e,w,c)->e.phase().children.create(w,c)),
        Map.entry(18,(e,w,c)->e.phase().shared.create(w,c)),
        Map.entry(19,(e,w,c)->e.phase().shared.create(w,c)),
        Map.entry(21,(e,w,c)->e.phase().camera.create(w,c)),
        Map.entry(27,(e,w,c)->e.phase().existingGameplayBridge(w,c)),
        Map.entry(29,(e,w,c)->e.phase().contact.create(w,c)),
        Map.entry(30,(e,w,c)->e.phase().surface.create(w,c)),
        Map.entry(34,(e,w,c)->e.phase().projection(w,c)),
        Map.entry(38,(e,w,c)->e.phase().fxCleanup(w,c)),
        Map.entry(61,Phase.Events::equipment),
        Map.entry(65,Phase.Events::inputControl));
    static Set<Integer> supportedEventKinds(){return WORK_HANDLERS.keySet();}
    // These are executable factories of the registered source consumers, not
    // class names to preload. Preparing a source program binds its real factories.
    private static final NativeSkillInstancePlan.Component<Phase,NativeFistsActionChildren> CHILDREN=
        new NativeSkillInstancePlan.Component<>(Set.of(16),NativeFistsActionChildren::new);
    private static final NativeSkillInstancePlan.Component<Phase,NativeFistsContactChildren> CONTACT=
        new NativeSkillInstancePlan.Component<>(Set.of(29),NativeFistsContactChildren::new);
    private static final NativeSkillInstancePlan.Component<Phase,NativeFistsMcFeedback.Unit> FEEDBACK=
        new NativeSkillInstancePlan.Component<>(Set.of(13,29),NativeFistsMcFeedback.Unit::new);
    private static final NativeSkillInstancePlan.Component<Phase,NativeFistsWholeAudio.Unit> AUDIO=
        new NativeSkillInstancePlan.Component<>(Set.of(6,30),NativeFistsWholeAudio.Unit::new);
    private static final NativeSkillInstancePlan.Component<Phase,NativeFistsEquipmentRequests.Unit> EQUIPMENT=
        new NativeSkillInstancePlan.Component<>(Set.of(14,18,19),NativeFistsEquipmentRequests.Unit::new);
    private static final NativeSkillInstancePlan.Component<Phase,NativeFistsActionCamera.Unit> CAMERA=
        new NativeSkillInstancePlan.Component<>(Set.of(21),NativeFistsActionCamera.Unit::new);
    private static final NativeSkillInstancePlan.Component<Phase,NativeFistsSurfaceResponse> SURFACE=
        new NativeSkillInstancePlan.Component<>(Set.of(30),NativeFistsSurfaceResponse::new);
    static NativeSkillInstancePlan<Phase> prepareConsumers(Set<Integer> kinds,boolean startup){
        // Startup action/equipment callbacks have their own concrete owner.
        var registry=startup?List.of(CHILDREN,CONTACT,FEEDBACK,AUDIO,CAMERA,SURFACE)
            :List.of(CHILDREN,CONTACT,FEEDBACK,AUDIO,EQUIPMENT,CAMERA,SURFACE);
        return new NativeSkillInstancePlan<>(kinds,registry);
    }

    private static long nextAllocation=1;
    private static synchronized long allocateId(){
        if(nextAllocation==Long.MAX_VALUE)
            throw new IllegalStateException("Actual Fists allocation identity exhausted");
        return nextAllocation++;
    }
    private static final Map<Integer,List<Integer>> CHILD_SEQUENCES=Map.ofEntries(
        Map.entry(0x80C333BE,List.of(0x80C3B94E)),Map.entry(0x80C333C2,List.of(0x80C3D8C8)),
        Map.entry(0x80C3C9C8,List.of()),Map.entry(0x80C36ABE,List.of(0x80C32119)),
        Map.entry(0x80C34555,List.of(0x80C3B954)),Map.entry(0x80C34F00,List.of(0x80C3B9B0)),
        Map.entry(0x80C34559,List.of(0x80C3D8A2)),
        Map.entry(0x80C3A12C,List.of(0x80A5BA8A)),Map.entry(0x80C3A390,List.of(0x80A5B63E,0x80A5B634)),
        Map.entry(0x80C2EB2D,List.of(0x80A5B63E,0x80C3A509)),Map.entry(0x80C3A128,List.of(0x80A5BA8C,0x80A5BA87)));
    private record GameplaySource27(int work,int offset,int component) {}
    private static final Map<Integer,GameplaySource27> GAMEPLAY_27=Map.of(
        0x80C3D863,new GameplaySource27(2,8448,0x80C37E60),
        0x80C3D889,new GameplaySource27(1,6544,0x80C37E60),
        0x80A5BA8A,new GameplaySource27(0,3008,0x80C3A12A));
    final NativeFistsStartPresentation.Cast paid;
    final NativeSolarGrenadeFactory.Resources resources;
    final NativeFistsHostFacts.Fact paidStart;
    final Bindings bindings;
    final NativeFistsSlamAirborneDuration.State slamAirborne;
    private long pendingHeavyIdentity;
    final NativeFistsAbilityStateQuantity.State abilityState;
    final NativeFistsBodyMaterialInputs.State bodyInputs;
    final Allocation rootAllocation;
    final NativeFistsVisualChannels.Context rootContext;
    final List<Phase> phases=new ArrayList<>();
    final List<NativeFistsHostFacts.Fact> contacts=new ArrayList<>();
    private final Map<Integer,Allocation> attachedModels=new LinkedHashMap<>();
    private final Map<Allocation,NativeFistsMcModelLifecycle> modelLifecycles=new LinkedHashMap<>();
    private final Map<Allocation,NativeFistsVisualChannels.Context> modelContexts=new LinkedHashMap<>();
    private final Set<Allocation> retiredAllocations=Collections.newSetFromMap(new IdentityHashMap<>());
    final Phase startup;
    private long lastFrame=Long.MIN_VALUE;
    private final NativeSkillCastClock globalClock;
    private double globalAge;
    private long actualMetadataSequence;
    private final Set<Long> actualContactSequences=new HashSet<>();
    private boolean ended,stopped,retired,constructing=true,persistentStarted;
    private final List<Runnable> deferred=new ArrayList<>();

    NativeFistsWholeOwner(NativeFistsStartPresentation.Cast actualPaid,
            NativeSolarGrenadeFactory.Resources actualResources,NativeFistsHostFacts.Fact actualPaidStart,
            Bindings actualBindings,List<NativeFistsHostFacts.Fact> alreadyReceived,
            NativeFistsAbilityStateQuantity.State actualLifecycle){
        paid=Objects.requireNonNull(actualPaid);
        resources=Objects.requireNonNull(actualResources);
        paidStart=Objects.requireNonNull(actualPaidStart);
        bindings=Objects.requireNonNull(actualBindings);
        var p=paidStart.packet();
        if(p.kind()!=NativeFistsHostFactPacket.PAID_START
                ||p.paidIdentity()!=paid.identity().cast()
                ||!p.ownerUuid().equals(paid.owner.getUUID()))
            throw new IllegalArgumentException("Same real paid Fists start required");
        abilityState=Objects.requireNonNull(actualLifecycle);
        abilityState.requireActualEpisode(paid.owner.level(),paid.owner.getUUID(),paid.owner.getId(),paid.identity().cast());
        bodyInputs=new NativeFistsBodyMaterialInputs.State(paid.owner,paid.identity().cast(),abilityState);
        slamAirborne=new NativeFistsSlamAirborneDuration.State(paidStart.packet());
        actualMetadataSequence=paidStart.packet().eventSequence();
        for(var actual:alreadyReceived){
            var input=actual.packet();
            if(input.paidIdentity()!=p.paidIdentity()||!input.ownerUuid().equals(p.ownerUuid()))
                throw new IllegalArgumentException("Preconstruction inputs crossed paid source ownership");
            if(input.eventSequence()>actualMetadataSequence){
                slamAirborne.actualFact(input,actual.receivedOrdinal());
                actualMetadataSequence=input.eventSequence();
            }
            if(input.kind()==NativeFistsHostFactPacket.CONTACT&&actualContactSequences.add(input.eventSequence()))
                contacts.add(actual);
        }
        globalClock=paidStart.newClock();
        globalAge=globalClock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial()))/20.0;
        rootAllocation=new Allocation(allocateId(),0x80C310AB,paid.owner,null,null,null,0,false,paidStart.receivedOrdinal(),Map.of());
        rootContext=bindings.context(this,rootAllocation,null,Map.of());
        rootContext.beginFrame(GuardianPoseSockets.frame());
        startup=new Phase(rootAllocation,rootContext,0x80C3D860,paidStart,true,false);
        phases.add(startup);
        constructing=false;
        flushDeferred();
    }
    void startPersistent(){
        if(stopped||ended||persistentStarted)return;
        persistentStarted=true;
        for(int sequence:new int[]{0x80C3D844,0x80C32113,0x80C32114})
            startPhase(rootAllocation,rootContext,sequence,paidStart,false,false);
        createAttachedModels();
        modelPhase(NativeFistsMcModelLifecycle.ACTIONS,0x80C3D86C,paidStart,1,false);
        modelPhase(NativeFistsMcModelLifecycle.ACTIONS,0x80C3D876,paidStart,1,false);
    }
    private void createAttachedModels(){
        // Source3505 slots8/2/4 are separate source actors, not view classes.
        // Their MC episodes receive the concrete events below independently.
        for(int wrapper:NativeFistsMcModelLifecycle.WRAPPERS){
            var actual=new Allocation(allocateId(),wrapper,paid.owner,rootAllocation,null,null,0,false,paidStart.receivedOrdinal(),Map.of());
            registerLightActor(actual);
            modelLifecycles.put(actual,new NativeFistsMcModelLifecycle(wrapper,actual.id(),paidStart));
            attachedModels.put(wrapper,actual);
            var context=bindings.context(this,actual,rootContext,Map.of());
            context.beginFrame(GuardianPoseSockets.frame());modelContexts.put(actual,context);
        }
    }
    private void modelPhase(int wrapper,int sequence,NativeFistsHostFacts.Fact actual,int state,boolean eventClock){
        var allocation=Objects.requireNonNull(attachedModels.get(wrapper),"Actual attached Fists actor required");
        var lifecycle=modelLifecycles.get(allocation);
        boolean sameEmptyIdle=sequence==0x80C3D875&&lifecycle.sequence()==sequence;
        lifecycle.update(actual,state,sequence,eventClock,"actual_MC_Fists_source_phase_selection");
        bindings.actualFactsChanged(this);
        if(sameEmptyIdle)return;
        var phase=startPhase(allocation,modelContexts.get(allocation),sequence,actual,false,false);
        // These are source FX episodes, separate from the foreground MC pose.
        // In particular D899's authored five-second body is not cut by idle13.
        if(sequence!=0x80C3D86C&&sequence!=0x80C3D875&&sequence!=0x80C3D8AF)
            phase.mcPresentationHeadSeconds=Math.max(actual.packet().actionDuration()/20.0,
                NativeFistsWholeActionScene.originalPresentationSeconds(sequence));
    }
    float[] mcModelInput(Allocation actual,String key,float partial){
        var state=modelLifecycles.get(actual);
        return state==null?null:state.read(key,NativeSkillClientClock.eventOrdinal(partial));
    }
    boolean mcAllocationRetired(Allocation actual){return stopped||retired||retiredAllocations.contains(actual);}
    private void refreshReleasedAllocations(){
        var candidates=new LinkedHashSet<Allocation>();for(var phase:phases)candidates.add(phase.allocation);
        candidates.addAll(modelLifecycles.keySet());
        boolean changed=false;
        for(var actual:candidates){
            if(actual==rootAllocation||retiredAllocations.contains(actual))continue;
            var model=modelLifecycles.get(actual);if(model!=null&&!model.terminal())continue;
            if(!paid.batch.emptyScope(Math.toIntExact(actual.id())))continue;
            boolean released=true;
            for(var phase:phases)if(phase.allocation==actual&&((phase.contact!=null&&phase.contact.hasOpenContacts())||!phase.released())){
                released=false;break;
            }
            if(released){
                retiredAllocations.add(actual);if(model!=null)model.retire();changed=true;
            }
        }
        phases.removeIf(phase->{
            if(phase.contact!=null&&phase.contact.hasOpenContacts())return false;
            if(!retiredAllocations.contains(phase.allocation)){
                // A paid actor or attached model outlives its individual heads.
                if(phase.allocation!=rootAllocation&&!modelLifecycles.containsKey(phase.allocation))return false;
                if(!phase.ended||!phase.projections.isEmpty()||!phase.released())return false;
                if(!paid.batch.emptyScope(Math.toIntExact(phase.allocation.id())))return false;
            }
            if(phase.camera!=null)phase.camera.retire();
            if(phase.audio!=null)phase.audio.retire();
            return true;
        });
        if(changed)bindings.actualFactsChanged(this);
    }
    boolean actualPaidEnded(){return ended;}
    boolean actualHardStopped(){return stopped;}
    void actualLifecycleChanged(){bindings.actualFactsChanged(this);}
    void fact(NativeFistsHostFacts.Fact actual){
        var p=actual.packet();
        if(p.paidIdentity()!=paid.identity().cast()||!p.ownerUuid().equals(paid.owner.getUUID()))
            throw new IllegalArgumentException("Crossed actual paid owner");
        if(p.eventSequence()>actualMetadataSequence){
            slamAirborne.actualFact(p,actual.receivedOrdinal());
            actualMetadataSequence=p.eventSequence();
            bindings.actualFactsChanged(this);
        }
        if(p.kind()==NativeFistsHostFactPacket.CONTACT){
            if(actualContactSequences.add(p.eventSequence()))contacts.add(actual);
            for(var phase:List.copyOf(phases))if(phase.contact!=null)phase.contact.actualConfirmedContactsChanged();
            flushDeferred();
            return;
        }
        if (p.kind() == NativeFistsHostFactPacket.AFTERSHOCK) return;
        if(p.kind()==NativeFistsHostFactPacket.NATURAL_END){naturalEnd(actual);return;}
        if(p.kind()==NativeFistsHostFactPacket.HARD_STOP){hardStop("actual_server_STOP");return;}
        if(ended||stopped)return;
        if(p.kind()==NativeFistsHostFactPacket.STARTUP_IMPACT){
            modelPhase(NativeFistsMcModelLifecycle.SCREEN,0x80C3D8AF,actual,1,true);
        }else if(p.kind()==NativeFistsHostFactPacket.LAUNCHED){
            var helper=attachedModels.get(NativeFistsMcModelLifecycle.LAUNCH_HELPER);
            modelLifecycles.get(helper).update(actual,1,0,true,"actual_server_slam_LAUNCHED");
            bindings.actualFactsChanged(this);
            if(pendingHeavyIdentity==p.actionIdentity()){
                pendingHeavyIdentity=0;
                if(p.airborneAtRequest())startPhase(rootAllocation,rootContext,0x80C3D863,actual,false,true);
            }
        }
        if(p.kind()==NativeFistsHostFactPacket.ACTION){
            // D862 requests the jumping ground slam, D863 the airborne slam.
            // The light dash belongs to the melee route, not either slam head.
            if(p.mcAction()==11||p.mcAction()==12){
                endAttackHeads("actual_next_accepted_MC_action");
                pendingHeavyIdentity=p.mcAction()==12&&p.airborneAtRequest()?p.actionIdentity():0;
                // D863's ground-contact finish predicate must not consume an
                // unlaunched ground request. Its flight episode starts on the
                // real LAUNCHED fact, with an independent event-local clock.
                if(p.mcAction()==12&&!p.airborneAtRequest())startPhase(rootAllocation,rootContext,0x80C3D862,actual,false,true);
                int sequence=p.mcAction()==12?NativeFistsMcModelLifecycle.heavySequence(p.airborneAtRequest()):0;
                if(sequence!=0)modelPhase(NativeFistsMcModelLifecycle.ACTIONS,sequence,actual,2,false);
                else modelLifecycles.get(attachedModels.get(NativeFistsMcModelLifecycle.ACTIONS)).update(actual,2,0,false,"actual_MC_light_melee_has_no_slam_head");
            }else if(p.mcAction()==13){
                pendingHeavyIdentity=0;
                endAttackHeads("actual_MC_attack_finished");
                modelPhase(NativeFistsMcModelLifecycle.ACTIONS,0x80C3D875,actual,2,false);
                modelLifecycles.get(attachedModels.get(NativeFistsMcModelLifecycle.LAUNCH_HELPER)).update(actual,0,0,false,"actual_MC_idle_finished_launch_episode");
            }
            // The startup screen owns its impact clock. Neither an attack nor
            // the periodic idle publication restarts that screen episode.
            bindings.actualFactsChanged(this);
        }else if(p.kind()==NativeFistsHostFactPacket.LANDED){
            pendingHeavyIdentity=0;
            endAttackHeads("actual_MC_slam_landed");
            // Real launched->onGround authority, not a client animation frame.
            startPhase(rootAllocation,rootContext,0x80C3B92F,actual,false,true);
            modelPhase(NativeFistsMcModelLifecycle.ACTIONS,NativeFistsMcModelLifecycle.landingSequence(p.airborneAtRequest()),actual,2,true);
            modelLifecycles.get(attachedModels.get(NativeFistsMcModelLifecycle.LAUNCH_HELPER)).update(actual,2,0,true,"actual_server_slam_LANDED");
            bindings.actualFactsChanged(this);
        }
    }
    private void endAttackHeads(String reason){
        for(var phase:List.copyOf(phases))if(phase.attackHead){
            phase.endContact(reason);
            phase.endHead(reason);
        }
    }
    private void naturalEnd(NativeFistsHostFacts.Fact actual){
        if(ended||stopped)return;
        ended=true;
        for(var entry:modelLifecycles.entrySet())entry.getValue().end(actual,
            entry.getKey().wrapper()==NativeFistsMcModelLifecycle.ACTIONS?0x80C3D89A:0);
        bindings.actualFactsChanged(this);
        bindings.frame(this);
        Phase end=startPhase(rootAllocation,rootContext,0x80C3D84D,actual,false,false);
        var actionModel=attachedModels.get(NativeFistsMcModelLifecycle.ACTIONS);
        Phase modelEnd=actionModel==null?null:startPhase(actionModel,modelContexts.get(actionModel),0x80C3D89A,
            NativeFistsHostFacts.Fact.childNow(actual,actionModel.id()),false,false);
        if(modelEnd!=null)modelEnd.mcPresentationHeadSeconds=NativeFistsWholeActionScene.originalPresentationSeconds(0x80C3D89A);
        for(var p:List.copyOf(phases))if(p!=end&&p!=modelEnd){
            p.endContact("actual_paid_END");
            p.endHead("actual_paid_END");
        }
    }
    private Phase startPhase(Allocation allocation,NativeFistsVisualChannels.Context context,int sequence,NativeFistsHostFacts.Fact source,boolean isStartup,boolean attackHead){
        var phase=new Phase(allocation,context,sequence,source,isStartup,attackHead);
        phases.add(phase);
        phase.start();
        flushDeferred();
        return phase;
    }
    private void flushDeferred(){
        if(constructing)return;
        while(!deferred.isEmpty()){
            var next=List.copyOf(deferred);
            deferred.clear();
            for(var operation:next)operation.run();
        }
    }
    void frame(float partial){
        if(stopped||retired)return;
        long frame=GuardianPoseSockets.frame();
        if(lastFrame==frame)return;
        lastFrame=frame;
        globalAge=globalClock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial))/20.0;
        rootContext.beginFrame(frame);
        for(var phase:List.copyOf(phases))phase.context.beginFrame(frame);
        bindings.frame(this);
        for(var phase:List.copyOf(phases))if(!phase.isStartup)phase.advance(partial);
        flushDeferred();
        refreshReleasedAllocations();
    }
    void expireActualAllocation(Allocation actual,String reason){
        for(var phase:List.copyOf(phases))if(phase.allocation==actual){
            phase.endContact(reason);
            phase.endHead(reason);
        }
    }
    void hardStop(String reason){
        if(stopped)return;
        abilityState.actualMcStop(reason, paid.owner.level() == Minecraft.getInstance().level
            ? NativeSkillClientClock.eventOrdinal(partial()) : paidStart.receivedOrdinal());
        actualLifecycleChanged();
        stopped=true;
        ended=true;
        for(var model:modelLifecycles.values())model.stop();
        for(var p:List.copyOf(phases))p.hardStop(reason);
        deferred.clear();
    }
    boolean released(){return (ended||stopped)&&phases.stream().allMatch(Phase::released)&&paid.batch.empty();}
    void retire(){
        if(retired)return;
        if(!released())throw new IllegalStateException("Cannot retire a Fists owner before its source tails drain");
        for(var phase:phases){
            if(phase.camera!=null)phase.camera.retire();
            if(phase.audio!=null)phase.audio.retire();
        }
        bindings.retire(this);
        retired=true;
    }
    List<NativeSolarMcLightFrame.Input> lights(){
        var out=new ArrayList<NativeSolarMcLightFrame.Input>();
        for(var p:phases)if(p.scene!=null)out.addAll(p.scene.lights());
        return out;
    }
    void screens(List<NativeSolarMcScreenFrame.Input> out){
        for(var p:phases)if(p.scene!=null)p.scene.screens(out);
    }
    List<NativeSolarFlares.Owner> flareOwners(){return phases.stream().filter(p->p.scene!=null).map(p->(NativeSolarFlares.Owner)p.scene).toList();}
    Map<String,Object> snapshot(){
        var out=new LinkedHashMap<String,Object>();
        out.put("actual_raw_paid_identity",paid.identity().cast());
        out.put("actual_owner_uuid",paid.owner.getUUID().toString());
        out.put("actual_input_bindings",bindings.snapshot(this));
        out.put("actual_slam_airborne",slamAirborne.snapshot(partial()));
        out.put("actual_ability_lifecycle",abilityState.snapshot());
        out.put("MC_attached_model_lifecycles",modelLifecycles.values().stream().map(s->s.snapshot(NativeSkillClientClock.eventOrdinal(partial()))).toList());
        out.put("phases",phases.stream().map(Phase::snapshot).toList());
        out.put("MC_phase_policy","light11->shared Seismic Strike body selection; ground12->D862; airborne12 after real launch->D863; real_landed->B92F; actual_END->D84D");
        out.put("MC_model_phase_policy","slot8: paidSTART->D86C+D876, groundHeavy12->D885, airHeavy12->D889, realLANDED->D899, idle13->D875, END->D89A; slot2: realLAUNCHED/LANDED helper; slot4: realSTARTUP_IMPACT->D8AF; Work16->own source child");
        out.put("native_action_event_semantics_verified",false);
        out.put("visual_acceptance",false);
        out.put("ended",ended);
        out.put("stopped",stopped);
        out.put("released",released());
        return Map.copyOf(out);
    }

    private void child(Phase parent,NativeFistsActionChildren.Request request){
        if(stopped)return;
        var actual=new Allocation(allocateId(),request.originalWrapper(),request.actualControlledSourceActor(),parent.allocation,
            request.creationKind()==2?request.actualSourceFrame():null,null,0,false,NativeSkillClientClock.eventOrdinal(partial()),Map.of());
        allocateChildren(parent,actual,request.actualCreationNamespace(),parent.fact,"actual_Work16_start");
    }
    private void contactChild(Phase parent,NativeFistsContactChildren.Request request){
        if(stopped)return;
        var actual=new Allocation(allocateId(),request.originalWrapper(),request.actualContactTarget(),parent.allocation,null,
            request.originalWork27LocalImpact(),request.actualEventSequence(),true,NativeSkillClientClock.eventOrdinal(partial()),Map.of());
        allocateChildren(parent,actual,request.actualCreationNamespace(),parent.fact,"actual_Work29_confirmed_contact");
    }
    // A child's source identity is separate from its controlled Minecraft entity.
    // Keep the cast's ancestry available until its last light tail has drained.
    private void registerLightActor(Allocation actual) {
        var parent = (Allocation) actual.actualParent();
        paid.registry.publish(lightActorId(actual), actual.id(), 0, lightActorId(parent), actual.wrapper(), null,
            actual.controlledActor().getId());
    }

    private int lightActorId(Allocation actual) {
        return actual == rootAllocation ? paid.owner.getId() : Math.toIntExact(-1 - actual.id());
    }

    private void allocateChildren(Phase parent,Allocation allocation,Map<String,float[]> namespace,NativeFistsHostFacts.Fact source,String creator){
        double catchUpSeconds = parent.restoredSecondsRemaining();
        Runnable allocationOperation=()->{
            if(stopped)return;
            var originalSequences=NativeFistsSurfaceSources.ownsWrapper(allocation.wrapper())
                ?NativeFistsSurfaceSources.sequences(allocation.wrapper())
                :Objects.requireNonNull(CHILD_SEQUENCES.get(allocation.wrapper()),"Unclosed actual Fists child wrapper");
            registerLightActor(allocation);
            var context=bindings.context(this,allocation,parent.context,namespace);
            context.beginFrame(GuardianPoseSockets.frame());
            // A new actual allocation begins now, independent of the older
            // parent's start age. No historical child frames are backfilled.
            var born=NativeFistsHostFacts.Fact.childNow(source,allocation.id(),catchUpSeconds*20);
            for(int seq:originalSequences)startPhase(allocation,context,seq,born,false,false);
        };
        deferred.add(allocationOperation);
    }

    private void surfaceChild(Phase parent,int wrapper,NativeSolarWork16.Frame frame,Map<Integer,NativeSolarWork33.Pose> external,Map<String,float[]> namespace,Map<String,Object> receipt){
        var actual=new Allocation(allocateId(),wrapper,parent.allocation.controlledActor(),parent.allocation,frame,null,0,false,NativeSkillClientClock.eventOrdinal(partial()),external);
        allocateChildren(parent,actual,namespace,parent.fact,"actual_Work30_selected_surface_creator");
    }
    private void retireActualFxAllocation(Allocation actual,String reason){
        if(actual==rootAllocation)throw new IllegalStateException("Source FX cleanup cannot destroy the actual paid player");
        for(var phase:List.copyOf(phases))if(phase.allocation==actual)phase.hardStop(reason);
        retiredAllocations.add(actual);var model=modelLifecycles.get(actual);if(model!=null)model.stop();
        bindings.actualFactsChanged(this);
    }

    /** One source sequence allocation: callbacks and their lifetime stay with
     * the same context. Host methods below only adapt actual MC inputs. */
    final class Phase implements NativeFistsWholeActionScene.ActualOwner,NativeFistsWholeParticleInputs.Host,
            NativeFistsActionChildren.Host,NativeFistsContactChildren.Host,NativeFistsMcFeedback.RecipientProvider,
            NativeSolarRoutes.Inputs,NativeFistsEquipmentRequests.Host,NativeFistsWholeAudio.Host,NativeFistsActionCamera.Host,NativeFistsSurfaceProjection.ActualHost,NativeFistsSurfaceResponse.Host {
        final Allocation allocation;
        final NativeFistsVisualChannels.Context context;
        final int sequence;
        final NativeFistsHostFacts.Fact fact;
        final boolean isStartup,attackHead;
        double mcPresentationHeadSeconds=Double.NaN;
        final NativeFistsAllocationRoutes routes;final NativeFistsWholeParticleInputs inputs;
        final List<NativeFistsWholeStartupEvents.OwnedConsumer> consumers=new ArrayList<>();
        final Set<Integer> consumerKinds;
        final NativeFistsWholeAudio.Unit audio;final NativeFistsEquipmentRequests.Unit shared;
        final NativeFistsActionChildren children;final NativeFistsContactChildren contact;
        final NativeFistsMcFeedback.Unit feedback;final NativeFistsActionCamera.Unit camera;
        final NativeFistsSurfaceResponse surface;final NativeFistsSurfaceDynamicSources.Allocation dynamic;
        final NativeFistsTopRootConditionStorage.State conditionStorage;
        final Map<Integer,NativeFistsSurfaceProjection.Unit> projections=new LinkedHashMap<>();
        NativeFistsSurfaceSequenceSettings.State sequenceSettings;
        private void disposeActualProjectionSlots(){
            for(var unit:projections.values())unit.disposeOriginal28();
        }
        final Map<Integer,NativeFistsWork13> work13=new LinkedHashMap<>();
        final Map<Integer,NativeFistsBodyMaterialStack.Unit> bodies=new LinkedHashMap<>();
        final List<Map<String,Object>> business=new ArrayList<>();
        final Map<Integer,NativeFistsEquipmentSuppression.Unit> equipmentSuppression=new LinkedHashMap<>();
        final Map<Integer,NativeFistsControlTagWork65.Unit> controlTags=new LinkedHashMap<>();
        final Map<Integer,int[]> gameplay27Callbacks=new LinkedHashMap<>();
        NativeFistsWholeActionScene scene;
        NativeSkillCastClock clock;
        double age,lastAge,restoreAge;
        float delta;
        boolean ended,closed;
        Phase(Allocation a,NativeFistsVisualChannels.Context c,int seq,NativeFistsHostFacts.Fact f,boolean startup,boolean attack){
            allocation=a;
            context=c;
            sequence=seq;
            fact=f;
            isStartup=startup;
            attackHead=attack;
            clock=f.newClock();
            // A new MC-owned sequence is initialized before advancing its
            // observed age. Seeking a fresh parallel tree during construction
            // lets synchronously rejected children notify an unfinished parent
            // count. Keep the source scheduler intact and consume elapsed time
            // through the same updates used by an already-running instance.
            age=isStartup?paid.frameAge:0;
            lastAge=age;
            routes=new NativeFistsAllocationRoutes(sequence,this,math());
            allocation.actualExternalFrames().forEach(routes::publishOriginalExternal);
            inputs=new NativeFistsWholeParticleInputs(this);
            // A phase owns only consumers declared by its prepared source program.
            // In particular, a particle-only child must not register audio,
            // feedback or camera owners for the first time while it is spawned.
            consumerKinds=isStartup?NativeFistsWholeStartupScene.consumerKinds():NativeFistsWholeActionScene.consumerKinds(sequence);
            var prepared=isStartup?NativeFistsWholeStartupScene.consumerPlan():NativeFistsWholeActionScene.consumerPlan(sequence);
            var instances=prepared.bind(this);
            children=own(instances.get(CHILDREN));contact=instances.get(CONTACT);
            feedback=own(instances.get(FEEDBACK));audio=own(instances.get(AUDIO));
            shared=own(instances.get(EQUIPMENT));camera=own(instances.get(CAMERA));surface=instances.get(SURFACE);
            conditionStorage=Set.of(0x80C3D844,0x80D8DD44,0x80D8DD75,0x80D8DDCA,0x80D8DDF2).contains(sequence)
                ?NativeFistsTopRootConditionStorage.allocate(this,sequence):null;
            dynamic=NativeFistsSurfaceDynamicSources.create(sequence,()->bindings.originalTopRootTags(this));
        }
        private <T extends NativeFistsWholeStartupEvents.OwnedConsumer> T own(T consumer){if(consumer!=null)consumers.add(consumer);return consumer;}
        private boolean consumersReleased(){for(var consumer:consumers)if(!consumer.released())return false;return surface==null||surface.released();}
        private void endContact(String reason){if(contact!=null)contact.endActualContactScope(reason);}
        void start(){
            if(isStartup)return;
            restoreAge=fact.restored()?clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial()))/20.0:0;
            constructing=true;
            try{scene=new NativeFistsWholeActionScene(this,new Events());}
            finally{constructing=false;}
            advance(partial());
        }
        double restoredSecondsRemaining() {
            return Math.max(0, restoreAge - age);
        }

        public boolean restoreWork(NativeThermiteSourceTimeline.Work work, NativeSolarWorkClock.State workClock) {
            double historical = restoredSecondsRemaining();
            if (historical == 0) return true;
            return switch (work.kind()) {
                case 13 -> false;
                case 4, 6, 23, 33, 39 -> workClock.remainingTicks == NativeSolarWorkClock.INDEFINITE
                    || NativeSolarWorkClock.ticksToSeconds(workClock.remainingTicks) > historical;
                default -> true;
            };
        }

        void advance(float partial){
            if(closed||scene==null)return;
            double target=clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial))/20.0;
            delta=(float)Math.max(0,target-lastAge);
            lastAge=target;
            double headTarget=Double.isNaN(mcPresentationHeadSeconds)?target:Math.min(target,mcPresentationHeadSeconds);
            while(age+1.0/60<=headTarget&&scene.active()){
                age+=1.0/60;
                scene.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
            }
            if(!ended&&!Double.isNaN(mcPresentationHeadSeconds)&&target>=mcPresentationHeadSeconds)
                endHead("MC_source_presentation_window_completed");
            if(!scene.active()){
                age=target;
                if(!ended)endHead("MC_completed_source_phase_scope");
            }
            scene.frame(sourceNow());
        }
        void endHead(String reason){
            if(ended)return;
            ended=true;
            if(scene!=null)scene.endPaidOwner(reason);
            else{
                for(var consumer:consumers)consumer.endPaidOwner(reason);
            }
            for(var body:bodies.values())body.end(reason);
        }
        void hardStop(String reason){
            if(closed)return;
            endContact(reason);
            if(surface!=null)surface.hardStop(reason);
            disposeActualProjectionSlots();
            endHead(reason);
            closed=true;
            if(scene!=null)scene.hardStop(reason);
            else for(var consumer:consumers)consumer.hardStop(reason);
        }
        boolean released(){
            return closed||(ended||scene!=null&&!scene.active())
                &&(isStartup?paid.scene.released()&&consumersReleased():scene==null?consumersReleased():scene.released())
                &&bodies.values().stream().noneMatch(NativeFistsBodyMaterialStack.Unit::active);
        }
        Map<String,Object> snapshot(){
            var out=new LinkedHashMap<String,Object>();
            out.put("actual_allocation",allocation.id());
            out.put("source_work_kinds",consumerKinds);
            out.put("owned_phase_consumers",consumers.size()+(contact==null?0:1)+(surface==null?0:1));
            out.put("source_sequence",HEX.toHexDigits(sequence));
            out.put("actual_action_identity",fact.packet().actionIdentity());
            out.put("source_now",sourceNow());
            out.put("MC_presentation_head_seconds",Double.isNaN(mcPresentationHeadSeconds)?"source_or_paid_episode":mcPresentationHeadSeconds);
            out.put("actual_source_scene",isStartup?paid.scene.snapshot():scene==null?Map.of("not_started",true):scene.snapshot());
            out.put("released",released());
            out.put("context",context.snapshot());
            if(children!=null)out.put("children",children.snapshot());
            if(contact!=null)out.put("contacts",contact.snapshot());
            if(audio!=null)out.put("audio",audio.snapshot());
            if(feedback!=null)out.put("feedback",feedback.snapshot());
            if(shared!=null)out.put("HUD_equipment",shared.snapshot());
            if(camera!=null)out.put("camera",camera.snapshot());
            out.put("body_works",bodies.values().stream().map(NativeFistsBodyMaterialStack.Unit::snapshot).toList());
            if(surface!=null)out.put("surface",surface.snapshot());
            out.put("actual_toproot_condition_storage",conditionStorage==null
                ?Map.of("surface_dynamic_condition_storage_not_consumed",true):conditionStorage.snapshot());
            out.put("dynamic_initializer",dynamic==null
                ?Map.of("original_surface_dynamic_component",false):dynamic.snapshot());
            out.put("projection_work_units",projections.values().stream().map(NativeFistsSurfaceProjection.Unit::snapshot).toList());
            out.put("actual_sequence_settings",sequenceSettings==null
                ?Map.of("source8172_was_not_consumed",true):sequenceSettings.snapshot());
            out.put("source_equipment_suppression",equipmentSuppression.values().stream().map(NativeFistsEquipmentSuppression.Unit::snapshot).toList());
            out.put("source_input_control_tags",controlTags.values().stream().map(NativeFistsControlTagWork65.Unit::snapshot).toList());
            out.put("source_gameplay_authority_callbacks",gameplay27Callbacks.entrySet().stream().map(e->Map.of(
                "source_work",e.getKey(),"kind",27,"actual_start_callbacks",e.getValue()[0],
                "actual_end_callbacks",e.getValue()[1],"actual_stop_callbacks",e.getValue()[2])).toList());
            out.put("business_boundaries",List.copyOf(business));
            out.put("ended",ended);
            out.put("closed",closed);
            return out;
        }
        /** The registered factories are also the declared supported Work set. */
        final class Events implements NativeFistsWholeActionScene.Events {
            Phase phase(){return Phase.this;}
            Bindings bindings(){return NativeFistsWholeOwner.this.bindings;}
            public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return w.kind()==6?audio.selectDuration(w,authored):authored;}
            public NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
                var handler=WORK_HANDLERS.get(work.kind());
                if(handler==null)throw new IllegalArgumentException("Unimplemented Fists Work kind "+work.kind());
                return Objects.requireNonNull(handler.create(this,work,clock),"Fists Work handler did not bind its callbacks");
            }
            private NativeSolarSequenceOwner.Callbacks feedback(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
                var original=new NativeFistsWork13(NativeFistsWork13.require(sequence,work.index()),Phase.this.feedback);
                work13.put(work.index(),original);
                return original.callbacks();
            }
            private NativeSolarSequenceOwner.Callbacks equipment(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
                var unit=new NativeFistsEquipmentSuppression.Unit(sequence,work,allocation.controlledActor());
                equipmentSuppression.put(work.index(),unit);
                return unit.callbacks();
            }
            private NativeSolarSequenceOwner.Callbacks inputControl(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
                var unit=new NativeFistsControlTagWork65.Unit(sequence,work,clock,allocation.controlledActor(),allocation.id(),paid.identity().cast());
                controlTags.put(work.index(),unit);
                return unit.callbacks();
            }
            public void frame(long now){
                for(var consumer:consumers)consumer.frame(now);
            }
            public void endPaidOwner(String reason){
                for(var consumer:consumers)consumer.endPaidOwner(reason);
            }
            public void hardStop(String reason){
                for(var w:work13.values())w.hardStop();
                for(var consumer:consumers)consumer.hardStop(reason);
            }
            public boolean released(){return consumersReleased();}
        }
        private NativeSolarSequenceOwner.Callbacks projection(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
            if(sequenceSettings==null)sequenceSettings=NativeFistsSurfaceSequenceSettings.copyForAllocation(allocation,sequence);
            var unit=new NativeFistsSurfaceProjection.Unit(this,NativeFistsHostFacts.surfacePool(),work.index());
            projections.put(work.index(),unit);
            return unit.callbacks();
        }
        private NativeSolarSequenceOwner.Callbacks fxCleanup(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
            return new NativeSolarSequenceOwner.Callbacks(null,(i,s,e)->{
                business.add(Map.of("kind",38,"work",i,"actual_FX_allocation",allocation.id(),
                    "MC_cleanup_target","this FX allocation only","native_weak_owner_gate_and_provider_teardown_executed",false));
                deferred.add(()->retireActualFxAllocation(allocation,"original_Work38_retired_FX_allocation"));
            },null,null,null,null);
        }
        private NativeSolarSequenceOwner.Callbacks body(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){
            var original=NativeFistsBodyMaterialSources.definition(sequence,w.index());
            var unit=new NativeFistsBodyMaterialStack.Unit(paid.identity().cast(),original);
            bodies.put(w.index(),unit);
            var required=new LinkedHashSet<String>();
            required.addAll(original.requiredKeys());
            var target=new NativeFistsBodyMaterialStack.Target(
                allocation.controlledActor(),allocation.controlledActor(),space(),
                allocation.actualContactTarget()?"contact:"+allocation.id()
                    :allocation==rootAllocation?"paid-root:"+paid.owner.getUUID()+":"+GuardianActionIdentity.cast(paid.identity().cast())
                    :"model-allocation:"+allocation.id(),
                "wrapper:"+Integer.toUnsignedString(allocation.wrapper(),16)+"/seq:"+Integer.toUnsignedString(sequence,16),
                allocation.actualContactTarget()?NativeFistsBodyMaterialStack.SourceOrigin.WORK29_CREATED_WRAPPER
                    :allocation==rootAllocation?NativeFistsBodyMaterialStack.SourceOrigin.ROOT_CONTROLLED_ACTOR
                    :NativeFistsBodyMaterialStack.SourceOrigin.MC_MODEL_LINKED_CONTROLLED_ACTOR,false);
            return new NativeSolarSequenceOwner.Callbacks(null,
                (i,s,e)->unit.start(target,c,()->context.requested(required)),
                (i,s)->unit.end("original_Work5_end"),(i,s)->unit.end("original_Work5_stop"),null,null);
        }
        private NativeSolarSequenceOwner.Callbacks existingGameplayBridge(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){
            // These exact source Work27 targets have no authored31DE
            // feedback, sequence, particle, material or surface-response link.
            // Their native physics/damage formulas are not replayed on a client.
            var source=GAMEPLAY_27.get(sequence);
            if(w.kind()!=27||source==null||source.work()!=w.index()||source.offset()!=w.source().get("offset").getAsInt())
                throw new IllegalArgumentException("Unimplemented actual Fists source callback "+w.kind());
            return new NativeSolarSequenceOwner.Callbacks(null,(i,s,e)->recordGameplay27(w,"START",e),
                (i,s)->recordGameplay27(w,"END",null),(i,s)->recordGameplay27(w,"STOP",null),null,null);
        }
        private void recordGameplay27(NativeThermiteSourceTimeline.Work w,String operation,Float elapsed){
            var counts=gameplay27Callbacks.computeIfAbsent(w.index(),ignored->new int[3]);
            counts[operation.equals("START")?0:operation.equals("END")?1:2]++;
            var row=new LinkedHashMap<String,Object>();
            row.put("work",w.index());
            row.put("kind",27);
            row.put("operation",operation);
            row.put("source_component",HEX.toHexDigits(GAMEPLAY_27.get(sequence).component()));
            row.put("source_feedback_count",0);
            row.put("actual_sequence_allocation",allocation.id());
            row.put("actual_raw_paid_identity",paid.identity().cast());
            row.put("actual_action_identity",fact.packet().actionIdentity());
            row.put("actual_frame",GuardianPoseSockets.frame());
            if(elapsed!=null)row.put("actual_source_elapsed",elapsed);
            row.put("MC_gameplay_owner","existing authoritative FistsAbilities launch/landingblast/aftershock and actual S2C action/contact/lifetime");
            row.put("native_component_payload_formula_reconstructed",false);
            row.put("client_repeated_damage_or_movement",false);
            business.add(Map.copyOf(row));
        }
        // Actual input adapters. A bound index always resolves in this phase.
        NativeFistsWholeOwner owner(){return NativeFistsWholeOwner.this;}
        public UUID actualPaidOwnerUuid(){return paid.owner.getUUID();}
        public void prepareCameraChannels(){bindings.prepareCameraChannels(owner());}
        public long actualCauseEvent(){return fact.packet().eventSequence();}
        public NativeFistsWholeAudio.Unit audio(){return audio;}
        public void enqueueActualSurfaceCreator(Runnable actual){deferred.add(actual);}
        public boolean actualAllocationRetired(){return stopped||closed;}
        public void allocateActualSurfaceChild(int wrapper,NativeSolarWork16.Frame frame,
                Map<Integer,NativeSolarWork33.Pose> external,Map<String,float[]> namespace,Map<String,Object> receipt){
            surfaceChild(this,wrapper,frame,external,namespace,receipt);
        }
        public Object actualPaidOwner(){return paid;}
        public NativeSolarWork33.Pose originalPose(int selector){
            var actual=routes.poses(selector);
            if(actual.size()!=1)throw new IllegalStateException("Actual Work34 source pose count differs");
            return actual.getFirst();
        }
        public boolean sourceSequence380EqualsOne(){return Objects.requireNonNull(sequenceSettings,"Actual9479 source storage missing").sourceSequence380EqualsOne();}
        public float[] actualMaterialChannel(int key){return context.value(HEX.toHexDigits(key));}
        public int originalDynamicParticle(int index){return dynamic==null?NativeFistsActionDynamicParticleSources.contextIndependentParticle(sequence,index):dynamic.originalParticle(index);}
        // Original Work21 start 17120E0 -> D13DB0 looks up 2BF5 on
        // its sequence owner's actor. A contact child does not inherit the
        // caster's camera simply because it belongs to that paid cast.
        public AbstractClientPlayer actualPaidCameraOwner(){return allocation.controlledActor() instanceof AbstractClientPlayer player?player:null;}
        public Object identity(){return this;}
        public int scope(){return Math.toIntExact(allocation.id());}
        public int sequence(){return sequence;}
        public int actorId(){return allocation.controlledActor().getId();}
        public int lightActorId(){return NativeFistsWholeOwner.this.lightActorId(allocation);}
        public long sourceNow(){return paid.sourceNow();}
        public NativeSolarMcParticleScene.Inputs inputs(){return inputs;}
        public NativeSolarGrenadeFactory.Resources resource(){return resources;}
        public NativeSolarWarlockMeleeParticleScene.Batch batch(){return paid.batch;}
        public float actualStartAge(){return(float)age;}
        public int actualPhaseSeed(){return nextOriginalRandom();}
        public int nextOriginalRandom(){
            paid.random.originalNextUpper16();
            return paid.random.state();
        }
        public NativeSolarWorkClock.SharedRandom actualSharedRandom(){return paid.random;}
        public Object actualAllocation(){return allocation;}
        public LivingEntity actualControlledSourceActor(){return allocation.controlledActor();}
        public NativeSolarMcSpace space(){return paid.space();}
        public NativeSolarFloatMath math(){return resources.math();}
        public float scalar(int key){return context.scalar(HEX.toHexDigits(key));}
        public float[] currentBoundInput(int index){
            String key=isStartup?NativeFistsWholeStartupScene.originalBoundKey(index)
                :NativeFistsWholeActionScene.originalBoundKey(sequence,index);
            return context.value(key);
        }
        public NativeSolarObjectChannels.Snapshot channels(){
            return NativeSolarObjectChannels.strictLazy(k->{
                float[] v=context.value(HEX.toHexDigits(k));
                return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),
                    Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]));
            });
        }
        public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return routes.particlePoses(selector);}
        public List<NativeSolarWork33.Pose> poses(int selector){return routes.poses(selector);}
        public List<NativeSolarWork33.Pose> actualSourceFrames(int selector){return routes.poses(selector);}
        public NativeFistsActionTagPredicates.ActualTags actualTags(){return bindings.actualTags(this);}
        public float[] motion(){
            var v=space().vectorFromMc(allocation.controlledActor().getDeltaMovement().scale(20));
            return vector(v,0);
        }
        public int ownerViewClass(){
            return allocation.controlledActor()==Minecraft.getInstance().getCameraEntity()
                &&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;
        }
        public int ownerViewMask(){return 255;}
        public boolean forceVisible(int a,int b){return(a&b&0x78)!=0;}
        public int sourceWrapper(){return allocation.wrapper();}
        public Map<String,Float> actualNamedInputs(NativeSolarSourceAssets.Cpu cpu){
            var out=new LinkedHashMap<String,Float>();
            for(String key:cpu.channelKeys())if(!key.equals("3557489A"))out.put(key,context.scalar(key));
            return out;
        }
        /** Source index135/E6AEB9EC is the sole scene-vector read among all
         * selected Fists CPU programs. Reuse the existing source facility:
         * MC has no native player/settings object, so10A7570 takes its exact
         * absent-object branch. The original B971 RGB gradient remains live;
         * no native setting name/value or unknown scene entry is invented. */
        public Map<Integer,float[]> actualSceneVectors(NativeSolarSourceAssets.Cpu cpu){return Map.of(135,NativeSolarMcFrameBindings.sceneVector135());}
        public NativeSolarWork33.Pose ownerPose(){return actualSelectedActorFrame();}
        public NativeSolarWork33.Pose actualSelectedActorFrame(){
            if(allocation.independentFrame()!=null){
                var f=allocation.independentFrame();
                return new NativeSolarWork33.Pose(f.quaternion(),f.positionAndScale());
            }
            var actual=actualTargetFrame(allocation.controlledActor());
            return new NativeSolarWork33.Pose(actual.quaternion(),actual.positionAndScale());
        }
        public NativeSolarWork16.Frame actualTargetFrame(LivingEntity entity){
            float p=partial();
            var actual=NativeSolarMcActorGraphBridge.actualMcEntityPose().actualSourcePose(entity,p,space());
            float yaw=entity.getViewYRot(p)*Mth.DEG_TO_RAD;
            Vec3 left=space().directionFromMc(new Vec3(Mth.cos(yaw),0,Mth.sin(yaw))).normalize();
            float[] q=NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(
                vector(actual.forward().normalize(),0),vector(left,0),math());
            return new NativeSolarWork16.Frame(q,vector(actual.position(),1));
        }
        public NativeFistsContactAngle.ActualView actualContactView(LivingEntity target){
            var mc=Minecraft.getInstance();
            Vec3 position,forward;
            if(target==mc.getCameraEntity()){
                var camera=mc.gameRenderer.getMainCamera();
                position=camera.getPosition();
                var look=camera.getLookVector();
                forward=new Vec3(look.x(),look.y(),look.z());
            }else{
                position=target.getEyePosition(partial());
                forward=target.getViewVector(partial());
            }
            return new NativeFistsContactAngle.ActualView(vector(space().positionFromMc(position),1),vector(space().directionFromMc(forward),0));
        }
        public int entityPoseRevision48(){return Math.toIntExact(GuardianPoseSockets.frame());}
        public NativeSolarRoutes.Socket bindSocket(int name,int selector){
            if(name==NativeSolarSockets.EMPTY_NAME&&selector==0)return new NativeSolarRoutes.Socket(){
                public boolean componentPresent(){return !allocation.controlledActor().isRemoved();}
                public boolean descriptorPresent(){return componentPresent();}
                public NativeSolarRoutes.SocketSample sample(int count,int mode){
                    return new NativeSolarRoutes.SocketSample(count>0?List.of(ownerPose()):List.of(),null);
                }
            };
            return Objects.requireNonNull(bindings.namedSocket(this,name,selector),"Actual source named socket binding required");
        }
        public float[] actorAttachmentPosition(){
            var actor=allocation.controlledActor();
            var v=actor.getVehicle();
            return v==null?null:vector(space().positionFromMc(v.getPassengerRidingPosition(actor)),1);
        }
        public NativeSolarWork33.Pose sceneInterfacePose(int mode){throw new IllegalStateException("Source route5 actual scene interface not yet bound in Fists allocation "+allocation.id());}
        public void allocateActualChild(NativeFistsActionChildren.Request actual){child(this,actual);}
        public void allocateActualContactChild(NativeFistsContactChildren.Request actual){contactChild(this,actual);}
        public List<NativeFistsContactChildren.Contact> actualConfirmedContacts(){
            var out=new ArrayList<NativeFistsContactChildren.Contact>();
            for(var f:contacts){
                var p=f.packet();
                if(p.actionIdentity()!=fact.packet().actionIdentity())continue;
                LivingEntity target=f.actualTarget();
                if(target==null){
                    var level=Minecraft.getInstance().level;
                    var entity=level==null?null:level.getEntity(p.targetId());
                    if(entity instanceof LivingEntity living&&living.getUUID().equals(p.targetUuid()))target=living;
                }
                if(target!=null)out.add(new NativeFistsContactChildren.Contact(p,target));
            }
            return out;
        }
        public long actualContactSourceTick(NativeFistsHostFactPacket actual){
            if(actual.kind()!=NativeFistsHostFactPacket.CONTACT||actual.paidIdentity()!=paid.identity().cast()
                ||actual.serverTick()<paidStart.packet().actionStart())throw new IllegalArgumentException("Actual same-paid CONTACT clock required");
            return NativeSolarGrenadePhaseClock.toSourceTicks((actual.serverTick()-paidStart.packet().actionStart())/20f);
        }
        public float[] actualLocalContactFeedbackPoint(){
            var mc=Minecraft.getInstance();if(mc.level==null)return null;
            return vector(space().positionFromMc(mc.gameRenderer.getMainCamera().getPosition()),1);
        }
        public float actualGlobalSourceSeconds(){
            var mc=Minecraft.getInstance();
            if(mc.level==null)throw new IllegalStateException("Actual source world clock required");
            return(float)(((mc.level.getGameTime()+partial())/20.0)%28800.0);
        }
        public void enqueueActualContactFeedback(NativeFistsContactChildren.Feedback actual){
            var mc=Minecraft.getInstance();
            if(mc.player==null)return;
            float[] o=actual.sourceOrigin(),p=actual.actualViewPoint();
            float[] direction=NativeSolarSpawnTransform.normalizedOr(new float[]{p[0]-o[0],p[1]-o[1],p[2]-o[2],0},new float[]{0,0,1,0},math());
            var source=NativeFistsContactSources.require(actual.sequence(),actual.work());
            var original=new NativeFistsMcFeedback.Source(actual.sequence(),actual.work(),source.originalOffset()+0x1D8,actual.sourceResource(),NativeFistsMcFeedback.OriginKind.WORK29_ACTUAL_CONTEXT);
            var recipient=new NativeFistsWork13.Recipient(allocation.controlledActor().getId(),mc.player.getId(),mc.player.getId(),o,direction);
            feedback.enqueue(new NativeFistsMcFeedback.OriginalRequest(original,actualSourceOwner(),actualPaidCast(),recipient,actual.original13Scalars(),actual.actualOptionalContextPose()));
        }
        public long actualSourceOwner(){return allocation.id();}
        public long actualPaidCast(){return paid.identity().cast();}
        public List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition source){
            var mc=Minecraft.getInstance();
            // Actor-directed feedback belongs to that actor's player. Selector0
            // is a native relationship lookup, not a broadcast to this camera.
            // Work29's separately tested spatial recipients are handled above.
            if(mc.player==null||allocation.controlledActor()!=mc.player)return List.of();
            float[] origin=actualSelectedActorFrame().positionScale();
            return List.of(new NativeFistsWork13.Recipient(
                allocation.controlledActor().getId(),mc.player.getId(),mc.player.getId(),origin,new float[4]));
        }
        public boolean actualLocalRecipient(NativeFistsWork13.Recipient r){var mc=Minecraft.getInstance();return mc.player!=null&&r.recipientActor()==mc.player.getId();}
        public NativeSolarWork33.Pose actualLocalRecipientPose(){
            var mc=Minecraft.getInstance();
            if(mc.player==null)throw new IllegalStateException("Actual local feedback player required");
            var f=actualTargetFrame(mc.player);
            return new NativeSolarWork33.Pose(f.quaternion(),f.positionAndScale());
        }
        public NativeSolarChildFeedbackClock.Vector actualRecipientPlaneNormal(){return new NativeSolarChildFeedbackClock.Vector(0,0,1);}
        public NativeSolarChildFeedbackClock.Vector actualRecipientForward(){
            var a=Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector();
            var v=space().directionFromMc(new Vec3(a.x(),a.y(),a.z()));
            return new NativeSolarChildFeedbackClock.Vector((float)v.x,(float)v.y,(float)v.z);
        }
        public int nextOriginalRandomState(){return nextOriginalRandom();}
        public float applyBodyRequest(int sourceAction,boolean holdLast,float elapsedSeconds){
            var source=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.sourceAction(119041299L,sourceAction);
            var clip=com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get(source.clip());
            if(allocation==rootAllocation&&attackHead)
                com.atlanticpho.destiny2mod.client.GuardianActionClient.fistsBodyRequest(
                        paid.owner,fact.packet().actionIdentity(),source,holdLast,elapsedSeconds);
            return clip.lastKeyTick()/20;
        }
        public LivingEntity actualEquipmentOwner(){return allocation.controlledActor();}
        public net.minecraft.world.entity.Entity actualSelectedActor(){return allocation.controlledActor();}
        public long actualSequenceAllocation(){return allocation.id();}
        public int sourceSequence(){return sequence;}
        public String actualSourceContext(){return context.actualAllocationContext()+"/"+Integer.toUnsignedString(sequence,16);}
    }
    private static float partial(){return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);}
    private static float[] vector(Vec3 v,float w){return new float[]{(float)v.x,(float)v.y,(float)v.z,w};}
}
