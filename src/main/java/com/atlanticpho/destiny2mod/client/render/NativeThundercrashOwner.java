package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.NativeThundercrashPhasePacket;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** One accepted paid episode. Source allocations own their sequence instances;
 * replacing a flight request cannot erase independent impact and surface tails. */
@NativeRenderLayout.Root(catalog=NativeThundercrashEffects.CATALOG)
final class NativeThundercrashOwner implements NativeThundercrashPhases.Owner,NativeSolarMcParticleCollector.Source {
    final AbstractClientPlayer owner;
    final NativeSolarGrenadeFactory.Resources resources;
    final NativeThundercrashEffects source;
    final NativeFistsMcAudioPlayback.PreparedSource audioSource;
    final NativeThundercrashPhases events;
    final NativeSolarGrenadeOwner.Identity identity;
    final NativeSolarMcSpace space;
    final NativeSolarWorkClock.SharedRandom random;
    final NativeSolarWarlockMeleeParticleScene.Batch batch;
    final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();
    final NativeThundercrashAllocations allocations;
    final NativeThundercrashAllocations.Allocation root;
    final NativeSkillCastClock clock;
    final List<Phase> phases=new ArrayList<>();
    final ArrayDeque<Runnable> deferred=new ArrayDeque<>();
    final List<NativeThundercrashPhasePacket> contacts=new ArrayList<>();
    NativeThundercrashPhasePacket fact;
    Phase head;
    double age,previousAge,ordinal;
    float delta;
    boolean ended,closed;

    NativeThundercrashOwner(AbstractClientPlayer owner,NativeThundercrashPhases events,
            NativeSolarGrenadeFactory.Resources resources,NativeThundercrashEffects source,
            NativeFistsMcAudioPlayback.PreparedSource audioSource,NativeSkillCastClock acceptedClock){
        this.owner=owner;this.events=events;this.resources=resources;this.source=source;this.audioSource=audioSource;
        fact=events.latest();ordinal=ordinal();
        events.restoreContactActivation(source.activationTimes.get(NativeThundercrashPhases.startSequence(fact.rootBody())));
        identity=new NativeSolarGrenadeOwner.Identity(owner.getId(),fact.paidIdentity());
        space=new NativeSolarMcSpace(fact.origin(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        random=new NativeSolarWorkClock.SharedRandom((int)(fact.paidIdentity()^fact.rootStart()));
        batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),this::random,identity);
        clock=acceptedClock;
        previousAge=age=clock.elapsedTicks(ordinal)/20.0;
        playerFrame();
        allocations=new NativeThundercrashAllocations(fact.paidIdentity(),source,resources.math(),new NativeThundercrashAllocations.Inputs(){
            public NativeFistsVisualChannels.Context playerNamespace(Object actor){return actor instanceof AbstractClientPlayer player?NativeFistsPlayerParentChannels.actualPlayerContext(player):null;}
            public float[] read(NativeThundercrashAllocations.Allocation allocation,String key){return input(allocation,key);}
        });
        root=allocations.create(0x80C2FFFC,owner,null,null,Map.of(),false,Map.of(),ordinal,GuardianPoseSockets.frame());
        registry.publish(owner.getId(),root.id,0,-1,root.wrapper,null);
    }
    private static float partial(){return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);}
    private static double ordinal(){return NativeSkillClientClock.eventOrdinal(partial());}
    private void playerFrame(){NativeFistsPlayerParentChannels.actualWorldFrame(partial(),resources.math(),(x,y,z)->NativeFistsWholeParticleInputs.sourceLength(resources.math(),x,y,z));}
    private int random(){random.originalNextUpper16();return random.state();}
    private static float[] vector(Vec3 v,float w){return new float[]{(float)v.x,(float)v.y,(float)v.z,w};}
    private static float[] splat(float v){return new float[]{v,v,v,v};}
    private float[] input(NativeThundercrashAllocations.Allocation allocation,String key){
        var actor=(LivingEntity)allocation.actor;
        if(allocation.independentFrame!=null){
            if(key.equals("A7A7FE43")){var p=allocation.independentFrame.positionAndScale().clone();p[3]=1;return p;}
            if(key.equals("98553192"))return NativeSolarSpawnTransform.rotate(allocation.independentFrame.quaternion(),new float[]{1,0,0,0});
            if(key.equals("D3583E54"))return splat(NativeFistsBodyMaterialInputs.originalActorUniqueId(Math.toIntExact(allocation.id)));
        }
        if(allocation==root){
            if(key.equals("8B399753"))return splat(events.sourceAbilityState());
            // DE87 selector11 ->20A3E0 reads owner+700, reset by 205CB0
            // when the selected ability's Work19 activation is accepted.
            if(key.equals("1161C1AC"))return splat(events.sourceStateSeconds(age));
            if(key.equals("5033FF29"))return splat(ended?0:(float)Math.max(0,1-age*20/ThundercrashRules.DURATION));
            if(key.equals("4CCB1AAA"))return splat(com.atlanticpho.destiny2mod.client.animation.NativeThundercrashMotion.collisionPrediction(owner,identity.cast()));
        }
        if(actor.isRemoved()||actor.level()!=owner.level())return null;
        var mc=Minecraft.getInstance();
        return switch(key){
            case "A7A7FE43" -> vector(space.positionFromMc(actor.getPosition(partial())),1);
            case "98553192" -> vector(space.directionFromMc(actor.getViewVector(partial())),0);
            case "B2EBA402" -> splat(actor.isCrouching()?1:0);
            case "DC44E70B" -> splat(owner==mc.player?1:0);
            case "8A4DE2D7" -> splat(actor==mc.player?1:0);
            case "BBE0B10F" -> splat(actor.isInvisible()?1:0);
            case "6A68789F" -> splat(actor.onGround()?0:1);
            case "D3583E54" -> splat(NativeFistsBodyMaterialInputs.originalActorUniqueId(actor.getId()));
            case "5C6FEDF6","23BADD53" -> {
                float speed=NativeFistsNamedSemanticInputs.mcEntityPhysics(actor,(x,y,z)->NativeFistsWholeParticleInputs.sourceLength(resources.math(),x,y,z)).sourceLinearSpeed();
                yield splat(key.equals("23BADD53")?Math.clamp(speed/20,0,1):speed);
            }
            case "E729F6E8" -> mc.player==null?null:NativeFistsFactionRelationship.sample(actor,mc.player).vector();
            default -> null; // Actual unbound engine namespace; source handles its own miss.
        };
    }
    void advance(){
        if(closed)return;ordinal=ordinal();previousAge=age;age=clock.elapsedTicks(ordinal)/20.;delta=(float)Math.max(0,age-previousAge);
        playerFrame();allocations.frame(GuardianPoseSockets.frame(),ordinal);events.drain(this);drain();
        for(int index=0;index<phases.size();){
            var phase=phases.get(index);
            if(phase.closed){index++;continue;}
            if(phase.allocation.expired())index=retire(phase.allocation,"original_allocation_timer",index);
            else {phase.advance();index++;}
        }
        drain();batch.expireStoppedTails(sourceNow());
    }
    private void drain(){while(!deferred.isEmpty()&&!closed)deferred.removeFirst().run();}
    public void state(NativeThundercrashPhasePacket next){fact=next;allocations.factsChanged();}
    public void begin(int sequence,NativeThundercrashPhasePacket event,boolean restored){
        var phase=new Phase(root,sequence,event.actionIdentity(),event.eventSequence(),event.phaseStart(),event.publishedTick(),restored);
        head=phase;phases.add(phase);phase.start();
    }
    public void endHead(String reason){if(head!=null)head.end(reason);head=null;}
    public void contact(NativeThundercrashPhasePacket event){contacts.add(event);for(int i=0;i<phases.size();i++){var p=phases.get(i);if(p.contact!=null)p.contact.changed();}}
    public void endPaidOwner(){ended=true;allocations.factsChanged();}
    public void stop(){close();}
    void close(){if(closed)return;closed=true;ended=true;events.discard();deferred.clear();for(int i=0;i<phases.size();i++)phases.get(i).stop("actual_paid_STOP");phases.clear();deferred.clear();head=null;batch.clearMcWorld();allocations.close();com.atlanticpho.destiny2mod.client.animation.NativeThundercrashMotion.releasePhysics(owner,identity.cast());}
    private int retire(NativeThundercrashAllocations.Allocation allocation,String reason,int cursor){
        if(allocation.retired())return cursor+1;
        int originalIndex=-1,removedBefore=0;for(var it=phases.iterator();it.hasNext();){
            originalIndex++;var phase=it.next();
            if(phase.allocation!=allocation)continue;
            if(originalIndex<cursor)removedBefore++;it.remove();if(head==phase)head=null;
            phase.stop(reason);
        }
        allocations.retire(allocation);return cursor-removedBefore;
    }
    private void child(Phase parent,int wrapper,LivingEntity actor,NativeSolarWork16.Frame frame,Map<Integer,NativeSolarWork33.Pose> external,boolean contact,Map<String,float[]> creation){
        if(closed||parent.closed)return;
        var allocation=allocations.create(wrapper,actor,parent.allocation,frame,external,contact,creation,ordinal,GuardianPoseSockets.frame());
        registry.publish(lightActor(allocation),allocation.id,0,lightActor(parent.allocation),wrapper,null,actor.getId());
        for(int sequence:source.wrapperSequences.get(wrapper)){
            var phase=new Phase(allocation,sequence,parent.action,parent.event,fact.publishedTick(),fact.publishedTick(),false);
            phases.add(phase);phase.start();
        }
    }
    boolean released(){return closed||ended&&batch.empty()&&phases.stream().allMatch(Phase::finished)
        &&NativeFistsHostFacts.surfacePool().stamps().stream().noneMatch(s->s.host.actualPaidOwner()==this);}
    private int lightActor(NativeThundercrashAllocations.Allocation allocation){return allocation==root?owner.getId():Math.toIntExact(-1-allocation.id);}
    public NativeSolarGrenadeOwner.Identity identity(){return identity;}
    public NativeSkillParticleBatch particles(){return batch;}
    public void refreshParticlePlacements(){batch.refreshPlacements();}
    public float frameDeltaSeconds(float unused){return delta;}
    public double frameSeconds(double unused){return fact.rootStart()/20.+age;}
    NativeSolarMcSpace space(){return space;}
    long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)age);}
    List<NativeSolarMcLightFrame.Input> lights(){return phases.stream().flatMap(p->p.scene.lights().stream()).toList();}
    List<NativeSolarMcScreenFrame.Input> screens(){
            var out=new java.util.ArrayList<NativeSolarMcScreenFrame.Input>();
            for(var p:phases)p.scene.screens(out);
            return out;
        }
    List<NativeSolarFlares.Owner> flares(){return List.copyOf(phases);}
    Map<String,Object> snapshot(){
        var out=new LinkedHashMap<String,Object>();out.put("paid",identity.cast());out.put("owner",owner.getId());out.put("phase",fact.phase());
        out.put("consumed_event",events.consumedSequence());out.put("root_body",fact.rootBody());out.put("body",fact.body());out.put("source_seconds",age);
        out.put("source_ability_state",events.sourceAbilityState());out.put("source_state_seconds",events.sourceStateSeconds(age));
        out.put("allocations",allocations.snapshot());out.put("sequences",phases.stream().map(p->p.scene.snapshot()).toList());
        out.put("consumers",phases.stream().map(Phase::consumerSnapshot).toList());out.put("ended",ended);out.put("released",released());out.put("visual_acceptance",false);return out;
    }

    final class Phase implements NativeFistsWholeActionScene.ActualOwner,NativeFistsWholeParticleInputs.Host,
            NativeFistsActionChildren.Host,NativeSolarRoutes.Inputs,NativeFistsEquipmentRequests.Host,
            NativeFistsWholeAudio.Host,NativeFistsActionCamera.Host,NativeFistsMcFeedback.RecipientProvider,
            NativeFistsSurfaceProjection.ActualHost,NativeFistsSurfaceResponse.Host,NativeFistsWholeActionScene.Events,NativeSolarFlares.Owner {
        final NativeThundercrashAllocations.Allocation allocation;
        final int sequence;final long action,event;
        final double birthAge;
        final double restoreAge;
        final NativeFistsAllocationRoutes routes;
        final NativeFistsWholeParticleInputs inputs;
        final NativeFistsActionChildren children;
        final NativeThundercrashContacts contact;
        final NativeFistsWholeAudio.Unit audio;
        final NativeFistsEquipmentRequests.Unit equipment;
        final NativeFistsActionCamera.Unit camera;
        final NativeFistsMcFeedback.Unit feedback;
        final NativeFistsSurfaceResponse surface;
        final NativeFistsSurfaceDynamicSources.Allocation dynamic;
        final NativeFistsSurfaceSequenceSettings.State settings;
        final List<NativeFistsWholeStartupEvents.OwnedConsumer> consumers=new ArrayList<>();
        final List<NativeFistsBodyMaterialStack.Unit> bodies=new ArrayList<>();
        final List<NativeFistsSurfaceProjection.Unit> projections=new ArrayList<>();
        final List<NativeFistsWork13> feedbackWorks=new ArrayList<>();
        NativeFistsWholeActionScene scene;
        double age;boolean ended,closed;int activationCount;double activationAge=-1;
        Phase(NativeThundercrashAllocations.Allocation allocation,int sequence,long action,long event,long started,long published,boolean restored){
            this.allocation=allocation;this.sequence=sequence;this.action=action;this.event=event;
            // Restoring a flight packet must replay its root from the paid
            // start, not replay the casting sequence from the flight timestamp.
            birthAge=allocation==root?(source.activationRequests.stream().anyMatch(k->k.sequence()==sequence)?0:(started-fact.rootStart())/20.):NativeThundercrashOwner.this.age;
            restoreAge=restored?Math.max(0,NativeThundercrashOwner.this.age-birthAge):0;
            routes=new NativeFistsAllocationRoutes(source.allocationRoutes.get(sequence),this,math());
            allocation.externalFrames.forEach(routes::publishOriginalExternal);inputs=new NativeFistsWholeParticleInputs(this);
            var kinds=source.timelines.get(sequence).workKinds();
            children=kinds.contains(16)?own(new NativeFistsActionChildren(this,(s,w)->source.children.get(new NativeThundercrashEffects.Key(s,w)),ref->Objects.requireNonNull(source.childReferences.get(ref.hash64())))):null;
            audio=kinds.contains(6)||kinds.contains(30)?own(new NativeFistsWholeAudio.Unit(this,(s,w)->source.audioWorks.get(new NativeThundercrashEffects.Key(s,w)),audioSource)):null;
            equipment=kinds.contains(14)||kinds.contains(18)?own(new NativeFistsEquipmentRequests.Unit(this,source.equipment)):null;
            camera=kinds.contains(21)?own(new NativeFistsActionCamera.Unit(this,(s,w)->source.cameras.get(new NativeThundercrashEffects.Key(s,w)))):null;
            feedback=kinds.contains(13)||kinds.contains(29)?own(new NativeFistsMcFeedback.Unit(this,(tag,schema)->source.feedbackDefinitions.get(tag))):null;
            contact=kinds.contains(29)?new NativeThundercrashContacts(this):null;
            var surfaceDefinitions=new LinkedHashMap<Integer,NativeFistsSurfaceResponse.Definition>();source.surfaces.forEach((k,v)->{if(k.sequence()==sequence)surfaceDefinitions.put(k.work(),v);});
            surface=kinds.contains(30)?new NativeFistsSurfaceResponse(this,surfaceDefinitions):null;
            var conditions=source.conditions.get(sequence);
            var storage=conditions==null?null:new NativeFistsTopRootConditionStorage.State(this,conditions);
            dynamic=source.dynamicParticles.containsKey(sequence)?new NativeFistsSurfaceDynamicSources.Allocation(source.dynamicParticles.get(sequence),()->storage):null;
            settings=source.sequenceSettings.containsKey(sequence)?new NativeFistsSurfaceSequenceSettings.State(allocation,source.sequenceSettings.get(sequence)):null;
        }
        Map<String,Object> consumerSnapshot(){
            var out=new LinkedHashMap<String,Object>();out.put("sequence",String.format("%08X",sequence));out.put("allocation",allocation.id);
            out.put("consumers",consumers.stream().map(NativeFistsWholeStartupEvents.OwnedConsumer::snapshot).toList());
            out.put("selected_ability_activation_count",activationCount);out.put("selected_ability_activation_seconds",activationAge);
            out.put("contact",contact==null?Map.of():contact.snapshot());out.put("body_materials",bodies.stream().map(NativeFistsBodyMaterialStack.Unit::snapshot).toList());
            out.put("ended",ended);out.put("closed",closed);return out;
        }
        private <T extends NativeFistsWholeStartupEvents.OwnedConsumer>T own(T consumer){consumers.add(consumer);return consumer;}
        NativeThundercrashOwner owner(){return NativeThundercrashOwner.this;}
        void contactChild(int wrapper,LivingEntity target,Map<String,float[]> namespace){deferred.add(()->child(this,wrapper,target,null,Map.of(),true,namespace));}
        void start(){scene=new NativeFistsWholeActionScene(this,this,source.scenes,source.timelines.get(sequence));}
        void advance(){if(closed)return;double target=Math.max(0,NativeThundercrashOwner.this.age-birthAge);while(age+NativeThundercrashEffects.STEP_SECONDS<=target&&scene.active()){age+=NativeThundercrashEffects.STEP_SECONDS;scene.advance(NativeSolarGrenadePhaseClock.toSourceTicks((float)NativeThundercrashEffects.STEP_SECONDS));}if(!scene.active()&&!ended)end("source_sequence_completed");scene.frame(sourceNow());}
        void end(String reason){if(ended)return;ended=true;scene.endPaidOwner(reason);for(var unit:bodies)unit.end(reason);}
        void stop(String reason){if(closed)return;closed=true;scene.hardStop(reason);if(surface!=null)surface.hardStop(reason);if(contact!=null)contact.close();for(var unit:projections)unit.disposeOriginal28();for(var unit:bodies)unit.end(reason);}
        public boolean released(){return closed||ended&&consumers.stream().allMatch(NativeFistsWholeStartupEvents.OwnedConsumer::released)&&(surface==null||surface.released())&&bodies.stream().noneMatch(NativeFistsBodyMaterialStack.Unit::active);}
        boolean finished(){return closed||released()&&scene.released();}
        public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return w.kind()==6?audio.selectDuration(w,authored):authored;}
        public NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
            var key=new NativeThundercrashEffects.Key(sequence,work.index());
            return switch(work.kind()){
                case 2,3 -> allocation.setter(sequence,work);
                case 5 -> body(key,clock);
                case 6 -> audio.create(work,clock);
                case 13 -> {var unit=new NativeFistsWork13(source.feedbackWorks.get(key),feedback);feedbackWorks.add(unit);yield unit.callbacks();}
                case 14,18 -> equipment.create(work,clock);
                case 19 -> {
                    if(allocation!=root||!source.activationRequests.contains(key))throw new IllegalArgumentException("Work19 has no bound paid Thundercrash recipient");
                    yield new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->{
                        if(events.activateSelectedAbility(birthAge+age)){
                            activationCount++;activationAge=birthAge+age;allocations.factsChanged();
                        }
                    },null,null,null,null);
                }
                case 16 -> children.create(work,clock);
                case 21 -> camera.create(work,clock);
                case 29 -> contact.create(work,clock);
                case 30 -> surface.create(work,clock);
                case 34 -> {var unit=new NativeFistsSurfaceProjection.Unit(this,NativeFistsHostFacts.surfacePool(),work.index(),source.projections);projections.add(unit);yield unit.callbacks();}
                case 38 -> new NativeSolarSequenceOwner.Callbacks(null,(i,s,e)->deferred.add(()->retire(allocation,"source_Work38",0)),null,null,null,null);
                case 61 -> new NativeFistsEquipmentSuppression.Unit(sequence,work,actualControlledSourceActor(),source.equipmentMasks.get(key)).callbacks();
                default -> throw new IllegalArgumentException("Missing actual Thundercrash Work consumer: "+work.kind());
            };
        }
        private NativeSolarSequenceOwner.Callbacks body(NativeThundercrashEffects.Key key,NativeSolarWorkClock.State clock){
            var definition=source.bodies.get(key);var unit=new NativeFistsBodyMaterialStack.Unit(identity.cast(),definition);bodies.add(unit);
            var actor=actualControlledSourceActor();
            var target=new NativeFistsBodyMaterialStack.Target(actor,actor,space,"Thundercrash:"+identity.cast()+":"+allocation.id,
                "wrapper:"+Integer.toUnsignedString(allocation.wrapper,16),allocation.contactTarget?NativeFistsBodyMaterialStack.SourceOrigin.WORK29_CREATED_WRAPPER:NativeFistsBodyMaterialStack.SourceOrigin.ROOT_CONTROLLED_ACTOR,false);
            var required=Set.copyOf(definition.requiredKeys());
            return new NativeSolarSequenceOwner.Callbacks(null,(i,s,e)->unit.start(target,clock,()->allocation.context.requested(required)),(i,s)->unit.end("source_Work5_END"),(i,s)->unit.end("source_Work5_STOP"),null,null);
        }
        public void frame(long now){for(var c:consumers)c.frame(now);}
        public void endPaidOwner(String reason){for(var c:consumers)c.endPaidOwner(reason);}
        public void hardStop(String reason){for(var w:feedbackWorks)w.hardStop();for(var c:consumers)c.hardStop(reason);}
        public boolean restoreWork(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){double remaining=Math.max(0,restoreAge-age);return remaining==0||switch(work.kind()){case 13->false;case 4,6,23,33,39->clock.remainingTicks==NativeSolarWorkClock.INDEFINITE||NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)>remaining;default->true;};}
        public float applyBodyRequest(int action,boolean hold,float elapsed){var clip=NativeSequenceAnimations.sourceAction(119041298L,action);GuardianActionClient.thundercrashBodyRequest(owner,this.action,clip,hold,elapsed);return com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get(clip.clip()).lastKeyTick()/20;}
        public Object identity(){return this;}public Object actualAllocation(){return allocation;}public Object actualPaidOwner(){return NativeThundercrashOwner.this;}
        public List<NativeSolarWork39Render.Collected> flareRecords(){return scene.flareRecords();}
        public Map<Integer,List<NativeSolarWork39Render.Collected>> flareGroups(){return scene.sourceFlareGroups();}
        public int scope(){return Math.toIntExact(allocation.id);}public int sequence(){return sequence;}public int sourceSequence(){return sequence;}public int sourceWrapper(){return allocation.wrapper;}
        public int actorId(){return actualControlledSourceActor().getId();}public LivingEntity actualControlledSourceActor(){return (LivingEntity)allocation.actor;}
        public int lightActorId(){return lightActor(allocation);}
        public LivingEntity actualEquipmentOwner(){return actualControlledSourceActor();}public LivingEntity actualSelectedActor(){return actualControlledSourceActor();}
        public long actualSourceOwner(){return allocation.id;}public long actualSequenceAllocation(){return allocation.id;}public long actualPaidCast(){return identity.cast();}public long actualCauseEvent(){return event;}
        public UUID actualPaidOwnerUuid(){return owner.getUUID();}public long sourceNow(){return NativeThundercrashOwner.this.sourceNow();}
        public String actualSourceContext(){return allocation.context.actualAllocationContext()+"/"+Integer.toUnsignedString(sequence,16);}
        public NativeSolarGrenadeFactory.Resources resource(){return resources;}public NativeSolarWarlockMeleeParticleScene.Batch batch(){return batch;}
        public NativeSolarMcSpace space(){return space;}public NativeSolarFloatMath math(){return resources.math();}public NativeSolarMcParticleScene.Inputs inputs(){return inputs;}
        public float actualStartAge(){return 0;}public int actualPhaseSeed(){return random();}public int nextOriginalRandom(){return random();}public int nextOriginalRandomState(){return random();}public NativeSolarWorkClock.SharedRandom actualSharedRandom(){return random;}
        public float scalar(int key){return allocation.context.scalar(String.format("%08X",key));}
        public float[] currentBoundInput(int index){return allocation.value(source.scenes.sequences().get(sequence).getAsJsonArray("bound_keys").get(index).getAsString());}
        public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.strictLazy(k->{float[] v=allocation.value(String.format("%08X",k));return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]));});}
        public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return routes.particlePoses(selector);}public List<NativeSolarWork33.Pose> poses(int selector){return routes.poses(selector);}public List<NativeSolarWork33.Pose> actualSourceFrames(int selector){return routes.poses(selector);}
        public float[] motion(){return vector(space.vectorFromMc(actualControlledSourceActor().getDeltaMovement().scale(20)),0);}
        public int ownerViewClass(){return actualControlledSourceActor()==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}public int ownerViewMask(){return 255;}public boolean forceVisible(int value,int mask){return (value&mask&0x78)!=0;}
        public Map<String,Float> actualNamedInputs(NativeSolarSourceAssets.Cpu cpu){var values=new LinkedHashMap<String,Float>();for(var key:cpu.channelKeys())if(!key.equals("3557489A"))values.put(key,allocation.context.scalar(key));return values;}
        public Map<Integer,float[]> actualSceneVectors(NativeSolarSourceAssets.Cpu cpu){return Map.of(135,NativeSolarMcFrameBindings.sceneVector135());}
        public NativeFistsActionTagPredicates.ActualTags actualTags(){throw new IllegalStateException("No native actor tag predicate admitted by selected Thundercrash closure");}
        public int originalDynamicParticle(int index){return Objects.requireNonNull(dynamic).originalParticle(index);}
        public NativeSolarWork33.Pose ownerPose(){return actualSelectedActorFrame();}
        public NativeSolarWork33.Pose actualSelectedActorFrame(){var frame=allocation.independentFrame==null?targetFrame(actualControlledSourceActor()):allocation.independentFrame;return new NativeSolarWork33.Pose(frame.quaternion(),frame.positionAndScale());}
        NativeSolarWork16.Frame targetFrame(LivingEntity entity){var pose=NativeSolarMcActorGraphBridge.actualMcEntityPose().actualSourcePose(entity,partial(),space);double yaw=Math.toRadians(entity.getViewYRot(partial()));var left=space.directionFromMc(new Vec3(Math.cos(yaw),0,Math.sin(yaw))).normalize();return new NativeSolarWork16.Frame(NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(vector(pose.forward().normalize(),0),vector(left,0),math()),vector(pose.position(),1));}
        public int entityPoseRevision48(){return Math.toIntExact(GuardianPoseSockets.frame());}
        public float[] actorAttachmentPosition(){var a=actualControlledSourceActor();return a.getVehicle()==null?null:vector(space.positionFromMc(a.getVehicle().getPassengerRidingPosition(a)),1);}
        public NativeSolarRoutes.Socket bindSocket(int name,int selector){return socket(this,name,selector);}
        public void allocateActualChild(NativeFistsActionChildren.Request request){deferred.add(()->child(this,request.originalWrapper(),request.actualControlledSourceActor(),request.creationKind()==0?null:request.actualSourceFrame(),Map.of(),false,request.actualCreationNamespace()));}
        public void allocateActualSurfaceChild(int wrapper,NativeSolarWork16.Frame frame,Map<Integer,NativeSolarWork33.Pose> external,Map<String,float[]> names,Map<String,Object> receipt){child(this,wrapper,actualControlledSourceActor(),frame,external,false,names);}
        public void enqueueActualSurfaceCreator(Runnable request){deferred.add(request);}public boolean actualAllocationRetired(){return closed||NativeThundercrashOwner.this.closed||allocation.retired();}public NativeFistsWholeAudio.Unit audio(){return audio;}
        public NativeSolarWork33.Pose originalPose(int selector){return routes.poses(selector).getFirst();}public boolean sourceSequence380EqualsOne(){return Objects.requireNonNull(settings).sourceSequence380EqualsOne();}public float[] actualMaterialChannel(int key){return allocation.value(String.format("%08X",key));}
        public AbstractClientPlayer actualPaidCameraOwner(){return allocation.actor instanceof AbstractClientPlayer p?p:null;}public void prepareCameraChannels(){playerFrame();allocation.context.beginFrame(GuardianPoseSockets.frame());}
        public List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition source){var player=Minecraft.getInstance().player;return player==null||allocation.actor!=player?List.of():List.of(new NativeFistsWork13.Recipient(actorId(),player.getId(),player.getId(),actualSelectedActorFrame().positionScale(),new float[4]));}
        public boolean actualLocalRecipient(NativeFistsWork13.Recipient recipient){var player=Minecraft.getInstance().player;return player!=null&&recipient.recipientActor()==player.getId();}
        public NativeSolarWork33.Pose actualLocalRecipientPose(){var frame=targetFrame(Minecraft.getInstance().player);return new NativeSolarWork33.Pose(frame.quaternion(),frame.positionAndScale());}
        public NativeSolarChildFeedbackClock.Vector actualRecipientPlaneNormal(){return new NativeSolarChildFeedbackClock.Vector(0,0,1);}
        public NativeSolarChildFeedbackClock.Vector actualRecipientForward(){var v=Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector();var actual=space.directionFromMc(new Vec3(v.x(),v.y(),v.z()));return new NativeSolarChildFeedbackClock.Vector((float)actual.x,(float)actual.y,(float)actual.z);}
    }
    private NativeSolarRoutes.Socket socket(Phase phase,int name,int selector){
        if(selector!=0)throw new IllegalArgumentException("Unadmitted Thundercrash source socket selector");
        var actor=phase.actualControlledSourceActor();
        var player=phase.allocation.independentFrame==null&&actor instanceof AbstractClientPlayer p?p:null;
        var rows=player==null?List.<NativeSolarSockets.Row>of():NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r->r.name28()==name).toList();
        return new NativeSolarRoutes.Socket(){
            public boolean componentPresent(){return !actor.isRemoved()&&actor.level()==owner.level();}public boolean descriptorPresent(){return true;}
            private GuardianPoseSockets.View view(){return player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;}
            public boolean availableForMcRefresh(){return componentPresent()&&(rows.isEmpty()||rows.stream().allMatch(r->NativeSolarMcSockets.matchesCurrentDraw(player,view(),role(r.poseSelector24()))));}
            public NativeSolarRoutes.SocketSample sample(int count,int mode){
                if(!componentPresent()||count<=0)return new NativeSolarRoutes.SocketSample(List.of(),null);
                if(name==NativeSolarSockets.EMPTY_NAME)return new NativeSolarRoutes.SocketSample(List.of(phase.ownerPose()),null);
                if(rows.isEmpty())return new NativeSolarRoutes.SocketSample(List.of(),phase.ownerPose());
                if(!availableForMcRefresh())return new NativeSolarRoutes.SocketSample(List.of(),null);
                var poses=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows){if(poses.size()==count)break;if(row.condition20()!=0)throw new IllegalStateException("Unbound source model condition");var pose=NativeSolarMcSockets.phaseHandPoseSnapshot(player,view(),role(row.poseSelector24()),space).orElseThrow();poses.add(NativeSolarSocketMath.compose(pose.pose(),row.local()));}return new NativeSolarRoutes.SocketSample(poses,null);
            }
        };
    }
    private static GuardianPoseSockets.Socket role(int original){return switch(original){case 9->GuardianPoseSockets.Socket.LEFT_FOOT;case 10->GuardianPoseSockets.Socket.RIGHT_FOOT;case 11->GuardianPoseSockets.Socket.CHEST;case 12->GuardianPoseSockets.Socket.LEFT_SHOULDER;case 14->GuardianPoseSockets.Socket.RIGHT_SHOULDER;case 18->GuardianPoseSockets.Socket.HEAD;case 21->GuardianPoseSockets.Socket.LEFT_HAND;case 22->GuardianPoseSockets.Socket.RIGHT_HAND;default->throw new IllegalArgumentException("Unbound source body role");};}
}
