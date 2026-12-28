package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorCreationFlags;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarComponentRoot;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedInputSources;
import com.atlanticpho.destiny2mod.ability.NativeSolarPhysicsCreation;
import com.atlanticpho.destiny2mod.network.SolarGrenadeLifecyclePacket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Complete cast-owned MC construction path. Assets, source math and renderer
 * admission are installed together; the packet receiver alone never draws an
 * effect. Source graphs/Works are not substituted by fixed particle loops. */
final class NativeSolarGrenadeFactory implements AutoCloseable {
    record Resources(NativeSolarSourceAssets assets,NativeSolarFloatMath math,
                     NativeSolarOriginalMath originalMath,NativeSolarMcFlareRenderer flares,
                     NativeSolarMcAuxScenes.Batch auxiliaries) {
        Resources { Objects.requireNonNull(assets);Objects.requireNonNull(math);Objects.requireNonNull(originalMath);
            Objects.requireNonNull(flares);Objects.requireNonNull(auxiliaries); }
    }
    /** MC policy: one block is one source meter; bounded CPU jobs share the
     * 20-Hz world clock. These numbers are MOD settings, not native globals. */
    private static final NativeSolarSequenceOwner.Settings MC_SEQUENCE_SETTINGS=new NativeSolarSequenceOwner.Settings(100,true);
    private static final NativeSolarWork29Queues.Settings MC_TARGET_SETTINGS=new NativeSolarWork29Queues.Settings(1024,0,256);
    private static NativeSolarGrenadeFactory installed;
    private final Resources resources;
    private final LinkedHashMap<NativeSolarGrenadeOwner.Identity,Cast> casts=new LinkedHashMap<>();
    private ClientLevel level;
    private NativeSolarGrenadeFactory(Resources resources) { this.resources=resources; }
    static void installComplete(Resources resources) throws IOException {
        if(installed!=null)installed.close();installed=new NativeSolarGrenadeFactory(Objects.requireNonNull(resources));
    }
    static void installParticleDefinitions(NativeSolarSourceAssets assets)throws IOException {
        assets.registerParticleWorks(NativeSolarWork4Sources.SOURCES.values());
        for(int sequence:NativeSolarWork4Sources.SOURCES.keySet())
            assets.registerDynamicParticles(NativeSolarDynamicParticleSources.require(sequence));
        for(var value:assets.installationScene("particleGeometry").getAsJsonArray("meshes")){
            var row=value.getAsJsonObject();assets.registerParticleModel(row.get("particle").getAsString(),row.getAsJsonObject("source_mesh_contract").get("model").getAsString());
        }
    }
    static void beforeMcTick(ClientLevel level,List<NativeSolarGrenadeOwner.Snapshot> snapshots) {
        if(installed!=null)installed.synchronize(level,snapshots);
    }
    static java.util.SequencedCollection<Cast> liveCasts() { return installed==null?List.of():installed.casts.sequencedValues(); }
    static void uninstallComplete() {
        var previous=installed;installed=null;if(previous!=null)previous.close();
    }
    private void synchronize(ClientLevel actualLevel,List<NativeSolarGrenadeOwner.Snapshot> snapshots) {
        if(level!=actualLevel) { for(var cast:casts.values())cast.close();casts.clear();level=actualLevel; }
        if(level==null)return;
        Set<NativeSolarGrenadeOwner.Identity> live=new HashSet<>();
        for(var snapshot:snapshots) {
            live.add(snapshot.identity());var cast=casts.get(snapshot.identity());
            if(cast==null) {
                var owner=level.getEntity(snapshot.identity().owner());
                if(owner==null||snapshot.cast()==null)continue; //Wait for actual tracked owner/accepted creation metadata.
                cast=new Cast(snapshot,owner);casts.put(snapshot.identity(),cast);
            }
            cast.synchronize(snapshot);
        }
        for(var it=casts.entrySet().iterator();it.hasNext();) {
            var entry=it.next();
            if(live.contains(entry.getKey()))continue;
            var cast=entry.getValue();
            it.remove();
            cast.close();
        }
    }
    @Override public void close() { for(var cast:casts.values())cast.close();casts.clear(); }

    @NativeRenderLayout.Root(instanceMethods=true)
    final class Cast implements NativeSolarMcChildScene.Assemblies,NativeSolarSequenceAssembly.Scene,NativeSolarMcParticleCollector.Source,NativeSolarMcActorGraphBridge.PoseOwner,AutoCloseable {
        private final NativeSolarGrenadeOwner.Identity identity;
        private final Entity mcOwner;
        private final NativeSolarMcSpace space;
        private final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();
        private final NativeSolarMcChildScene childScene;
        private final NativeSolarActorScene actors;
        private final NativeSolarMcTargetScene targets;
        private final NativeSolarWorkClock.SharedRandom random;
        private final NativeSolarWork29Queues targetQueues;
        private final NativeSolarMcAudioPlayback audio;
        private final NativeSolarMcParticleScene.Batch particles;
        private final NativeSolarMcModelOverrides modelOverrides;
        private final NativeSolarMcComponentEffects components;
        private final NativeSolarMcChildTargets childTargets;
        private final Map<Integer,NativeSolarSequenceAssembly> assemblies=new LinkedHashMap<>();
        private final Map<Integer,NativeSolarMcSequenceScene> executionScenes=new HashMap<>();
        private final Map<Integer,NativeSolarAd9eScreen.Lifetime> lifetimes=new LinkedHashMap<>();
        private final Map<Integer,NativeSolarComponentGetters.AbilityState> abilityStates=new HashMap<>();
        private final Map<Integer,Integer> persistent=new LinkedHashMap<>();
        private final Set<Integer> pendingRetire=new java.util.LinkedHashSet<>();
        private final java.util.function.IntConsumer retireOwner=pendingRetire::add;
        private final java.util.function.LongSupplier clock=this::sourceNow;
        private NativeSolarChildFactory factory;
        private NativeSolarGrenadeOwner.Snapshot snapshot;
        private NativeSolarChildActors.Node casting,projectile,field;
        private NativeSolarGrenadeOwner.Scope publishingScope=NativeSolarGrenadeOwner.Scope.RELATED;
        private boolean publishingRoot,closed;
        private long previousTick=Long.MIN_VALUE;
        private NativeSolarNamedGraph.CreationContext pendingPrimary;
        private Vec3 externalPosition,externalDirection;
        private int externalRevision;
        private int persistentHandle=1;
        private final int player;

        Cast(NativeSolarGrenadeOwner.Snapshot initial,Entity actualOwner) {
            snapshot=initial;identity=initial.identity();mcOwner=actualOwner;
            externalPosition=mcOwner.position();externalDirection=mcOwner.getLookAngle();
            space=new NativeSolarMcSpace(initial.cast().position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            random=new NativeSolarWorkClock.SharedRandom((int)(identity.cast()^(identity.cast()>>>32)^mcOwner.getUUID().hashCode()));
            childScene=new NativeSolarMcChildScene(level,mcOwner,space,registry,this);
            actors=new NativeSolarActorScene(childScene.children(),space,resources.math());childScene.bindActors(actors);
            var playerIdentity=childScene.allocateOriginalIdentity();player=playerIdentity.sourceId();
            registry.publish(player,playerIdentity.allocation(),0,-1,0,null); //Explicit MC external entity, no invented9779 component.
            var externalRoot=new NativeSolarComponentRoot(0);
            actors.bindOriginalExternalEntity(player,new NativeSolarActorScene.ExternalEntity() {
                @Override public NativeSolarWork33.Pose originalPose() { return pose(mcOwner.position(),mcOwner.getLookAngle()); }
                @Override public int originalRevision48() { return externalRevision; }
                @Override public int originalMainOwner4C() { return player; }
                @Override public NativeSolarComponentRoot originalComponentRoot(int owner) {
                    if(owner!=player)throw new IllegalArgumentException("MC external component owner differs");return externalRoot;
                }
            });
            childScene.bindMcExternal(player,mcOwner,this,externalRevision,
                    new NativeSolarMcChildScene.TargetPolicy(Set.of(),false,mcOwner.isSpectator()));
            actors.storeOriginalAttachmentQuery(player,new NativeSolarActorScene.Attachment(-1,null,childScene.originalEntityPoseProvider(player)));
            actors.storeOriginalSocketCache3(player,null);
            if(mcOwner instanceof AbstractClientPlayer clientPlayer)actors.mcSockets().bindPlayer(player,clientPlayer);
            childScene.acceptedServerCast(player);actors.captureOriginalCamera(Minecraft.getInstance().gameRenderer.getMainCamera());
            targets=new NativeSolarMcTargetScene(actors,childScene,level,mcOwner,clock,resources.math());
            targets.publishExisting(player,mcOwner);
            targetQueues=new NativeSolarWork29Queues(MC_TARGET_SETTINGS,MC_TARGET_SETTINGS,targets.inputs());
            audio=new NativeSolarMcAudioPlayback(actors,mcOwner,random.state());
            particles=new NativeSolarMcParticleScene.Batch(resources.assets(),random::originalNextUpper16,identity);
            modelOverrides=new NativeSolarMcModelOverrides(actors);
            components=new NativeSolarMcComponentEffects(actors,targets,modelOverrides,resources.math());
            childTargets=new NativeSolarMcChildTargets(actors,targets,childScene,resources.math(),random,
                    this::publishTargetContinuation,retireOwner);
        }
        @Override public NativeSolarMcActorGraphBridge.Pose actualSourcePose(Entity carrier,float partial,NativeSolarMcActorGraphBridge.Space s){
            return new NativeSolarMcActorGraphBridge.Pose(s.positionFromMc(carrier.position()),
                    s.vectorFromMc(carrier.getDeltaMovement().scale(20)),s.directionFromMc(carrier.getLookAngle()),
                    s.directionFromMc(new Vec3(0,1,0)));
        }
        NativeSolarActorScene actors(){return actors;}
        NativeSolarMcSpace space(){return space;}
        NativeSolarActorState.Registry registry(){return registry;}
        int viewerActor(){return mcOwner==Minecraft.getInstance().getCameraEntity()?player:-1;}
        boolean owns(NativeSolarChildActors.Node node){return assemblies.containsKey(node.actor().sourceId())&&assemblies.get(node.actor().sourceId()).originalNode()==node;}
        List<NativeSolarChildActors.Node> originalNodes(){return assemblies.values().stream().map(NativeSolarSequenceAssembly::originalNode).toList();}
        @Override public NativeSolarMcParticleScene.Batch particles(){return particles;}
        NativeSolarMcModelOverrides modelOverrides(){return modelOverrides;}
        NativeSolarMcTargetScene targets(){return targets;}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return identity;}
        NativeSolarSequenceAssembly originalAssembly(NativeSolarChildActors.Node node) {
            if(!owns(node))throw new IllegalArgumentException("Source component owner belongs to another cast");
            return assemblies.get(node.actor().sourceId());
        }
        private long sourceNow(){return NativeSolarMcClock.sourceTicks(level.getGameTime());}
        private float sourceSeconds(){return NativeSolarMcClock.seconds(level.getGameTime());}
        @NativeRenderLayout.FrameEntry
        void synchronize(NativeSolarGrenadeOwner.Snapshot current) {
            if(closed)return;snapshot=current;
            if(!externalPosition.equals(mcOwner.position())||!externalDirection.equals(mcOwner.getLookAngle())) {
                externalPosition=mcOwner.position();externalDirection=mcOwner.getLookAngle();externalRevision++;
            }
            actors.captureOriginalCamera(Minecraft.getInstance().gameRenderer.getMainCamera());targets.frame();
            boolean animationEnded=current.castEnded()||current.cast().deadline()<=level.getGameTime();
            if(casting==null)casting=publishRoot(0x80A5A74D,current.cast(),null,
                    animationEnded?NativeSolarGrenadeOwner.Scope.RELATED:NativeSolarGrenadeOwner.Scope.CAST);
            if(current.release()!=null&&pendingPrimary==null) {
                //Metadata can precede Entity tracking. Capture the accepted
                //primary inputs now, while the cast scope is still linked;
                //later entity publication copies them without resampling.
                pendingPrimary=new NativeSolarNamedGraph.CreationContext();
                NativeSolarNamedInputSources.appendOriginalPrimaryCreation(pendingPrimary,casting.graphOwner().graph());
            }
            if(current.release()!=null&&projectile==null&&current.field()==null&&current.projectileTracked())
                projectile=publishRoot(0x80A5A77F,current.release(),casting,NativeSolarGrenadeOwner.Scope.PROJECTILE);
            if(current.field()!=null&&field==null) {
                if(projectile==null)projectile=publishRoot(0x80A5A77F,current.release(),casting,NativeSolarGrenadeOwner.Scope.RELATED);
                field=publishRoot(0x80A5A7BD,current.field(),projectile,NativeSolarGrenadeOwner.Scope.FIELD);
            }
            if(casting!=null&&!casting.actor().retired()) {
                var state=abilityStates.get(casting.actor().sourceId());
                if(state!=null)state.storeOriginal2C0(animationEnded?0.0f:1.0f);
            }
            if(projectile!=null&&!projectile.actor().retired()&&current.projectileTracked()) {
                var actual=level.getEntity(current.release().projectileId());
                storePose(projectile,current.currentProjectilePoint(),actual.getLookAngle(),current.currentProjectileVelocity().scale(20));
            }
            long tick=level.getGameTime();
            if(previousTick!=Long.MIN_VALUE&&tick>previousTick) {
                long delta=NativeSolarMcClock.sourceTicks(tick-previousTick);
                // The actual Work16-created C304 body advances before its
                // graph/sequence jobs sample this same frame's pose and contacts.
                childTargets.frame(delta,sourceNow());
                for(var assembly:List.copyOf(assemblies.values())) {
                    var node=assembly.originalNode();
                    if(node.actor().retired())continue;
                    for(var component:node.sourceComponents())if(component.definitionSchema()==0x80803564)
                        node.advanceOriginalLifetime(component.tag(),delta);
                }
                for(var entry:List.copyOf(lifetimes.entrySet())) {
                    var action=entry.getValue().tick(delta);
                    var node=childScene.children().findOriginal(entry.getKey());
                    if(node!=null)node.graphOwner().bridge().activateOriginalPort(
                            new NativeSolarMcActorGraphBridge.SourcePort(0x80C3576D,592,3120,0x80C3A792,10,0x414428AF),true);
                    if(action==NativeSolarAd9eScreen.LifetimeAction.BEGIN_ORIGINAL_DESTRUCTION)pendingRetire.add(entry.getKey());
                }
                //Same shared queue budget is reset once for the entire cast.
                targetQueues.storeOriginalProcessed0(false,0);targetQueues.storeOriginalProcessed0(true,0);
                components.frame(delta,sourceNow());
                targetQueues.pumpOriginalShared(false,sourceNow());targetQueues.pumpOriginalShared(true,sourceNow());
                audio.frame(NativeSolarMcClock.seconds(tick-previousTick));
            }
            previousTick=Math.max(previousTick,tick);
            for(int owner:List.copyOf(pendingRetire)) {
                pendingRetire.remove(owner);var node=childScene.children().findOriginal(owner);
                if(node!=null)childScene.children().retireOriginalActor(owner);
            }
        }
        @Override public void refreshParticlePlacements() {
            //MC owns frame scheduling. The source placement callback is
            //separate from its Work clocks; sample it after actual MC poses
            //and sequence jobs, immediately before particle collection.
            for(var assembly:List.copyOf(assemblies.values()))if(!assembly.originalNode().actor().retired())
                for(var execution:assembly.originalSequences())execution.works().placementOriginalSlot50();
        }
        @NativeRenderLayout.FrameEntry
        private NativeSolarChildActors.Node publishRoot(int wrapper,SolarGrenadeLifecyclePacket phase,
                NativeSolarChildActors.Node from,NativeSolarGrenadeOwner.Scope scope) {
            if(phase==null)throw new IllegalStateException("Original phase creation metadata is absent");
            var definition=NativeSolarChildActorSources.source(wrapper);
            var request=NativeSolarChildActors.Prepared.fromOriginalCd2dc0(definition,mcOwner,
                    frame(phase.position(),phase.direction()),NativeSolarActorCreationFlags.original1458320(0,definition.definitionFlags94()),
                    NativeSolarActorCreationFlags.original144acc0());
            request.ownership(player);request.relationActor20(player);
            if(from!=null) {
                if(wrapper==0x80A5A77F)request.creation95b99().copyOriginalFrom(Objects.requireNonNull(pendingPrimary));
                else if(wrapper==0x80A5A7BD)NativeSolarNamedInputSources.appendOriginalPendingCreation(request.creation95b99(),from.graphOwner().graph());
            }
            publishingRoot=true;publishingScope=scope;
            NativeSolarChildActors.Node node;
            try { node=childScene.publishAcceptedRoot(request,player); }
            finally { publishingRoot=false;publishingScope=NativeSolarGrenadeOwner.Scope.RELATED; }
            if(node==null)throw new IllegalStateException("Accepted MC grenade root was rejected by its source admission");
            if(wrapper==0x80A5A74D&&scope==NativeSolarGrenadeOwner.Scope.CAST||wrapper==0x80A5A77F&&scope==NativeSolarGrenadeOwner.Scope.PROJECTILE)
                for(var execution:assemblies.get(node.actor().sourceId()).originalSequences())
                    execution.activation().originalStart10ECC40(NativeSolarMcClock.seconds(Math.max(0,level.getGameTime()-phase.serverTick())));
            return node;
        }
        private void publishTargetContinuation(NativeSolarMcChildTargets.Continuation continuation) {
            var from=continuation.originalOwner();
            if(!owns(from)||from.actor().retired())throw new IllegalArgumentException("C304 continuation belongs to another or retired cast");
            var definition=NativeSolarChildActorSources.source(continuation.wrapper());
            var request=NativeSolarChildActors.Prepared.fromOriginalCd2dc0(definition,mcOwner,
                    continuation.frame(),NativeSolarActorCreationFlags.original1458320(0,definition.definitionFlags94()),
                    NativeSolarActorCreationFlags.original144acc0());
            request.ownership(from.actor().sourceId());request.relationActor20(from.originalEntity2C());
            // BE4500's DB8C0 copies the already sampled owner95B99 rows.
            // C3293C has no authored creation import; do not resample A77F's
            // unrelated five pass-through keys or manufacture a namespace link.
            request.creation95b99().copyOriginalFrom(continuation.creation());
            boolean priorRoot=publishingRoot;var priorScope=publishingScope;
            publishingRoot=true;publishingScope=NativeSolarGrenadeOwner.Scope.RELATED;
            try {
                if(childScene.publishAcceptedRoot(request,from.originalEntity2C())==null)
                    throw new IllegalStateException("Accepted C304 pending continuation was rejected");
            } finally {publishingRoot=priorRoot;publishingScope=priorScope;}
        }
        @NativeRenderLayout.FrameEntry
        @Override public void assembleOriginalComponents(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
            childTargets.bind(node,request);
            bindProperties(node);
            // MC cast snapshot supplies the authored variant parameter before the initial
            // property stage. Creation inputs forward 42771EB3 to 35726 -> 3576B -> 357D9.
            if(node.actor().wrapperTag()==0x80A5A74D&&snapshot.cast().touchOfFlame())
                node.graphOwner().properties().originalParameter(0x80A5A672,1200)
                    .storeOriginal20(new NativeSolarNamedGraph.Vec4(0x3F800000,0,0,0));
            List<NativeSolarSockets.Model> socketModels=new ArrayList<>();
            for(var component:node.sourceComponents())if(component.tag()==0x80C3D36E||component.tag()==0x80C372BE)
                socketModels.add(actors.publishOriginalSocketModel(component.tag(),node.actor().sourceId(),node.originalEntity2C(),
                        childScene.originalEntityPoseProvider(node.originalEntity2C()),socketModels));
            actors.storeOriginalSocketCache3(node.originalEntity2C(),socketModels.isEmpty()?null:socketModels.getFirst());
            if(node.actor().wrapperTag()==0x80A5A74D&&mcOwner instanceof AbstractClientPlayer playerModel)
                actors.mcSockets().bindPlayer(node.originalEntity2C(),playerModel);
            //Route construction immediately binds sockets. Publish this
            //entity's actual model/query result before constructing sequences.
            var assembly=new NativeSolarSequenceAssembly(node,actors,random,resources.math(),resources.originalMath(),
                    MC_SEQUENCE_SETTINGS,targetQueues,persistentPool,this);
            assemblies.put(node.actor().sourceId(),assembly);
            if(publishingRoot&&factory!=null)
                factory.bindOriginalRelation(node.originalEntity2C(),List.of(node.actor().sourceId()),List.of(),List.of());
            targets.publishOwned(node);
            components.bindMcOwner(node);
            for(var component:node.sourceComponents())if(component.definitionSchema()==0x80806D8F)
                modelOverrides.bindMcModel(node.originalEntity2C(),node.actor().sourceId(),component.tag());
        }
        @Override public void initializeOriginalComponents(NativeSolarChildActors.Node node,NativeSolarChildActors.Prepared request) {
            var assembly=Objects.requireNonNull(assemblies.get(node.actor().sourceId()));
            childScene.children().initializeOriginalGraph(node.actor().sourceId());

            NativeSolarGrenadeOwner.attachOriginalAssembly(identity,publishingRoot?publishingScope:NativeSolarGrenadeOwner.Scope.RELATED,
                    assembly,childScene.children());
            var tags=registry.tags977A(node.originalEntity2C());
            for(var execution:assembly.originalSequences()) {
                int sequence=execution.activation().source().sequence();
                assembly.initializeOriginal6D92(sequence,bit->tags!=null&&mergedTag(tags,bit));
                int[] names=NativeSolarSequenceSources.objectNames();
                assembly.initializeOriginal6E14(sequence,new NativeSolarObjectChannels.Buffer(node.graphOwner().graph(),names,
                        Arrays.asList(null,null,null,null))); //14actual owned wrappers have compiled6713 querymiss.
                execution.routes().bindOriginalAudioOwner(new NativeSolarAudioPlacement.WeakOwner(player,registry.require(player).allocation()),null);
                assembly.initializeOriginal9479(sequence);
                NativeSolarGrenadeOwner.enableOriginalSequence(identity,node.actor().allocation(),sequence,true);
            }
            if(node.actor().wrapperTag()==0x80A5AD9E) {
                var lifetime=lifetimes.get(node.actor().sourceId());
                lifetime.initialize(x(node.graphOwner().graph(),0x8FB45D39),x(node.graphOwner().graph(),0x42771EB3));
                if(snapshot.field()!=null) {
                        long original=lifetime.remainingA0;
                        //The Solar-specific FIELD packet carries the actual
                        //MC gameplay end. The generic FX event includes transport
                        //grace and must not be used as the active lifetime.
                        //Keep source named inputs and remaining-life curves;
                        //only their MC-owned deadline is adapted here.
                        lifetime.remainingA0=NativeSolarMcClock.sourceTicks(Math.max(0,snapshot.field().deadline()-level.getGameTime()));
                        lifetime.nonpositiveInitialization=lifetime.remainingA0==0;

                }
                if(lifetime.initialAction()!=NativeSolarAd9eScreen.LifetimeAction.NONE)pendingRetire.add(node.actor().sourceId());
            }
        }
        @Override public void retireOriginalComponents(NativeSolarChildActors.Node node) {
            var assembly=assemblies.remove(node.actor().sourceId());
            if(assembly!=null)for(var execution:assembly.originalSequences())execution.destroyOriginal10Ec610();
            lifetimes.remove(node.actor().sourceId());abilityStates.remove(node.actor().sourceId());modelOverrides.retireMcOwner(node.actor().sourceId());
            executionScenes.remove(node.actor().sourceId());
            childTargets.retire(node.actor().sourceId());
            components.retireMcOwner(node.actor().sourceId());
        }
        @NativeRenderLayout.FrameEntry
        private void bindProperties(NativeSolarChildActors.Node node) {
            var properties=node.graphOwner().properties();
            properties.bindOriginalTeamQueries(new NativeSolarComponentGetters.TeamQueries() {
                @Override public int actualLocalPlayer(){return Minecraft.getInstance().player==null?-1:player;}
                @Override public int original848090(int entity){return entity;}
                @Override public int originalPlayerEntity4(int ignored){return player;}
                @Override public int originalCD0F70(int entity){return entity;}
                @Override public int original1650210(int owner,int local){
                    //Actual1650239 ->165028B returns1 for equal teams;
                    //the relation-table false branch returns0, invalid teams2.
                    //MC used to map self0/other2, selecting the hostile colour
                    //sphere on the caster. Keep MC team eligibility explicit.
                    var viewer=Minecraft.getInstance().player;
                    return viewer==null?2:mcOwner==viewer||mcOwner.isAlliedTo(viewer)?1:0;
                }
            });
            properties.bindOriginalPlayerRecords(()->List.of(new NativeSolarComponentGetters.PlayerRecord(registry.require(player).allocation(),
                    mcOwner==Minecraft.getInstance().player?1:0)),port->registry.require(player).allocation()); //Explicit MC player-token adapter.
            for(var row:NativeSolarGraphPropertySources.ports(node.actor().wrapperTag()).values()) {
                if(row.hasDefault()||row.runtimeSchema()==0x808032A9||row.runtimeSchema()==0x808040FF||row.runtimeSchema()==0x8080816E||row.runtimeSchema()==0x80804003)continue;
                var port=row.port();
                if(row.originalGetter()==0xB049B0||row.originalGetter()==0xB05580) {
                    if(abilityStates.containsKey(node.actor().sourceId()))continue;
                    //Ordinary MC cast is active1/mode0. These are host semantics,
                    //not inferred2C0/6F0 defaults; all current owned GPU/CPU direct
                    //consumers of this pair/five exports were audited absent.
                    var state=new NativeSolarComponentGetters.AbilityState(snapshot.castEnded()||snapshot.cast().deadline()<=level.getGameTime()?0:1,0,true);
                    state.bind(properties,port.componentResource(),port.runtimeOffset());abilityStates.put(node.actor().sourceId(),state);
                } else if(row.originalGetter()==0x6646F0)properties.bindOriginalComponentGetter(port.componentResource(),port.runtimeOffset(),row.originalGetter(),
                        NativeSolarComponentGetters.original6646F0(()->new NativeSolarComponentGetters.ResolvedPhase(
                            NativeSolarMcClock.seconds(Math.max(0,(snapshot.release()==null?level.getGameTime():snapshot.release().serverTick())-snapshot.cast().serverTick())))));
                else if(row.originalGetter()==0xBDE350)properties.bindOriginalComponentGetter(port.componentResource(),port.runtimeOffset(),row.originalGetter(),
                        NativeSolarComponentGetters.originalBDE350(List::of)); //MC projectile has no pre-impact D2 targetrecord; FIELD is authoritative.
                else if(row.originalGetter()==0x26EE10)properties.bindOriginalComponentGetter(port.componentResource(),port.runtimeOffset(),row.originalGetter(),()->{
                    var physics=(NativeSolarPhysicsCreation.State)node.component(port.componentResource());
                    float[] velocity=physics.flags288!=0?new float[4]:physics.linear1A0.clone();velocity[3]=0;
                    return new NativeSolarMcActorGraphBridge.Sample(NativeSolarGraphExpressions.raw(velocity),physics.flags288==0&&physics.moving290);
                });
                else if(row.originalGetter()==0xB80960) {
                    if(node.actor().wrapperTag()==0x80A5AD9E) {
                        var lifetime=new NativeSolarAd9eScreen.Lifetime();lifetimes.put(node.actor().sourceId(),lifetime);
                        properties.bindOriginalComponentGetter(port.componentResource(),port.runtimeOffset(),row.originalGetter(),NativeSolarMcActorGraphBridge.originalRemainingLifeGetter(lifetime));
                    } else properties.bindOriginalComponentGetter(port.componentResource(),port.runtimeOffset(),row.originalGetter(),()->{
                        var lifetime=node.effect(port.componentResource());return new NativeSolarMcActorGraphBridge.Sample(
                            NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(NativeSolarWorkClock.ticksToSeconds(lifetime.remainingSourceTicks()))),lifetime.active());
                    });
                } else throw new IllegalStateException("Unassembled owned source getter "+Integer.toHexString(row.originalGetter()));
            }
        }
        @Override public NativeSolarSequenceLifecycle.Scene originalLifecycleScene(NativeSolarChildActors.Node node,int sequence) {
            int id=node.actor().sourceId();
            var scene=executionScenes.get(id);
            if(scene==null){
                scene=new NativeSolarMcSequenceScene(identity,node,actors,childScene,retireOwner);
                executionScenes.put(id,scene);
            }
            return scene;
        }
        @Override public Supplier<List<NativeSolarSequenceLifecycle.Listener>> originalCompletionListeners(NativeSolarChildActors.Node node,int sequence) {
            return List::of; //MC has no additional native16CB190 observers; source343/3A8 termination still runs.
        }
        @Override public NativeSolarSequenceExecution.Scene originalExecutionScene(NativeSolarChildActors.Node node,int sequence,NativeSolarActorScene.Sequence routes) {
            return (NativeSolarMcSequenceScene)originalLifecycleScene(node,sequence);
        }
        @Override public NativeSolarSequenceAssembly.Creation originalCreation9479(NativeSolarChildActors.Node node,int sequence) {
            return new NativeSolarSequenceAssembly.Creation(0,NativeSolarChildActorSources.source(node.actor().wrapperTag()).definitionByte92(),0,true,null);
        }
        @Override public NativeSolarTypedWorkFactory.Services originalWorkServices(NativeSolarChildActors.Node node,int sequence,
                NativeSolarActorScene.Sequence routes,Supplier<NativeSolarSequenceActivation> activation,
                Supplier<NativeSolarTypedWorkFactory> works,NativeSolarDynamicParticles dynamic) {
            var bound=NativeSolarSequenceGraphBindings.bind(node.actor().wrapperTag(),sequence,node.actor().allocation(),
                    Map.of(node.graphOwner().graph().source().resourceTag(),node.graphOwner().graph()));
            var childSequence=new NativeSolarChildFactory.Sequence(node,routes,bound);
            if(factory==null) { factory=new NativeSolarChildFactory(actors,childScene.authority(),childScene.admission(),targets.spatial(),resources.math(),childScene,childSequence);targets.bindFactory(factory); }
            var children=factory.forOriginalSequence(childSequence);
            var targetScene=new NativeSolarWork29Scene(factory,actors,childSequence,targets.inputs(),targets.spatial(),resources.math(),
                    targets.runtime(node,routes),targets.recipients(),components::original172c6b0);
            var auxiliary=new NativeSolarMcAuxScenes(node,routes,actors,activation,works,()->mcOwner.isInvisible(),resources.auxiliaries());
            var flare=new NativeSolarMcWork39Scene(node,routes,works,resources.flares().batch());
            var owned=components.forSequence(node,routes,(NativeSolarMcSequenceScene)originalLifecycleScene(node,sequence));
            return new NativeSolarTypedWorkFactory.Services() {
                @Override public NativeSolarOwnedWorkFactory.Scene originalOwnedWorkScene(){return owned;}
                @Override public NativeSolarWork6.Scene originalAudioScene(NativeSolarWork6.Definition source){return routes.originalAudioScene();}
                @Override public NativeSolarWork6.Playback originalAudioPlayback(){return audio;}
                @Override public NativeSolarWork16.Scene originalActorCreationScene(){return children;}
                @Override public NativeSolarWork16.Owner originalCreationOwner(NativeSolarWork16.Definition source){
                    var value=activation.get();return new NativeSolarWork16.Owner(node.actor().sourceId(),node.originalEntity2C(),routes.originalSelectedEntity(),
                            player,(node.graphOwner().originalSequenceLifecycle(sequence).originalFlags382()&0x100)!=0,false,false,
                            value.originalPublication340(),value.originalPublication341());
                }
                @Override public NativeSolarWork23.Scene originalScreenScene(NativeSolarWork23.Definition source){return auxiliary.screen(source);}
                @Override public NativeSolarWork29.Scene originalTargetScene(NativeSolarWork29Dispatch.Work source){return targetScene;}
                @Override public NativeSolarWork33.Scene originalLightScene(NativeSolarWork33.Definition source){return auxiliary.light();}
                @Override public NativeSolarWork75.Scene originalLocalEventScene(NativeSolarWork75.Definition source){return targets.localEvents(node,routes);}
                @Override public NativeSolarWork39Lifecycle.Scene originalLensFlareScene(NativeSolarWork39Lifecycle.Definition source){return flare;}
            };
        }
        @Override public NativeSolarTypedWorkFactory.AdditionalKinds originalParticleFactory(NativeSolarChildActors.Node node,int sequence,
                NativeSolarActorScene.Sequence routes,Supplier<NativeSolarSequenceActivation> activation,NativeSolarDynamicParticles dynamic) {
            var scene=new NativeSolarMcParticleScene(node,routes,activation,dynamic,particles,clock,new ParticleInputs());
            return new NativeSolarWork4Factory(particles.effects(),(definition,owner)->scene);
        }
        private final class ParticleInputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,NativeSolarObjectChannels.Snapshot channels,float delta) {
                //MC clock policy: both declared animation clock slots receive
                //unpaused world seconds. In particular, slot0 feeds authored
                //fraction(time*frequency) phase curves. The original engine's
                //slot0 clock epoch/domain is not claimed to be reconstructed.
                float mcClock=sourceSeconds();
                return new NativeSolarParticleCpu.Inputs(Map.of(0,mcClock,1,mcClock),source.namedInputs(channels),Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> poses) {
                if(poses.isEmpty())return new NativeSolarSourceInputs.Bounds(0,0,0,0);
                float[] p=poses.getFirst().positionScale();float radius=NativeSkillMetric.sourceUnits(snapshot.field()==null?(float)mcOwner.getBbWidth():snapshot.field().radius());
                for(var pose:poses){float[] q=pose.positionScale();radius=Math.max(radius,resources.math().squareRoot((q[0]-p[0])*(q[0]-p[0])+(q[1]-p[1])*(q[1]-p[1])+(q[2]-p[2])*(q[2]-p[2])));}
                return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],radius); //Explicit MC culling sphere, shared with its actor placement.
            }
            @Override public NativeSolarSourceInputs.View camera(){float[] p=actors.originalCameraPoint();return new NativeSolarSourceInputs.View(p[0],p[1],p[2],1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds actualBounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu source,NativeSolarChildActors.Node node){return 0;} //GPU/CPU source bit19 is resolved inside actual Work4 allocation.
            @Override public int ownerViewClass(){return mcOwner==Minecraft.getInstance().player&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int viewClass,int mask){return (viewClass&mask&0x78)!=0;}
        }
        private final NativeSolarSequenceLifecycle.PersistentOwnerPool persistentPool=new NativeSolarSequenceLifecycle.PersistentOwnerPool() {
            @Override public boolean original293CA0Full(){return persistent.size()>=1024;}
            @Override public int original294280Allocate(int owner){int handle=persistentHandle++;persistent.put(handle,owner);return handle;}
            @Override public void original294000Release(int handle){persistent.remove(handle);}
        };
        private NativeSolarWork33.Pose pose(Vec3 point,Vec3 direction) {
            var frame=frame(point,direction);return new NativeSolarWork33.Pose(frame.quaternion(),frame.positionAndScale());
        }
        private NativeSolarWork16.Frame frame(Vec3 point,Vec3 direction) {
            Vec3 p=space.positionFromMc(point),f=space.directionFromMc(direction).normalize();
            var q=f.lengthSqr()==0?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)f.x,(float)f.y,(float)f.z);
            return new NativeSolarWork16.Frame(new float[]{q.x,q.y,q.z,q.w},new float[]{(float)p.x,(float)p.y,(float)p.z,1});
        }
        private void storePose(NativeSolarChildActors.Node node,Vec3 point,Vec3 forward,Vec3 velocityPerSecond) {
            var next=frame(point,forward);node.storeOriginalPose(next,space.vectorFromMc(velocityPerSecond));node.storeOriginalPoseRevision48(node.originalPoseRevision48()+1);
        }
        @Override public void close() {
            if(closed)return;closed=true;
            for(var assembly:List.copyOf(assemblies.values()))for(var sequence:assembly.originalSequences())sequence.destroyOriginal10Ec610();
            for(var assembly:List.copyOf(assemblies.values()))if(!assembly.originalNode().actor().retired())childScene.children().retireOriginalActor(assembly.originalNode().actor().sourceId());
            assemblies.clear();childTargets.close();particles.clearMcWorld();audio.close();targets.close();modelOverrides.clear();persistent.clear();
        }
    }
    private static boolean mergedTag(NativeSolarActorState.TagComponent tags,int bit) {
        int word=bit>>>5,mask=1<<(bit&31);return ((tags.runtime30()[word]|tags.runtime68()[word]|tags.definition68()[word])&mask)!=0;
    }
    private static float x(NativeSolarNamedGraph graph,int key){return Float.intBitsToFloat(graph.currentByKey(key).xBits());}
}
