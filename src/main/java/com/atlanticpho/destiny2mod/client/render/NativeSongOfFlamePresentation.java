package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

/** Original30359/BA4 activation actor. Its0.8s2EA3 life is independent of super
 * duration. The selected W0 and G24 retain their own source clocks and CPU tails.
 * AA39 is an explicit paid-actor MC bridge;488's native writer remains unbound. */
public final class NativeSongOfFlamePresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    private static final long ITEM=2274196884L;
    private record Start(long tick,long publication,boolean activation) {}
    private static final Map<NativeSolarGrenadeOwner.Identity,Start> STARTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    // Actual accepted events wait for their source clock and the corresponding
    // paid cast's render owner. No entity search or synthetic late START.
    private static final Map<NativeSolarGrenadeOwner.Identity,List<SongOfFlameFxPacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<Integer,Long> FINISHED=new HashMap<>();
    private static NativeThermiteSourceTimeline.Plan timelinePlan;
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeSolarWork2.Definition preparedWork;
    private static float[] channelInitial;
    private static int channelReferences;
    private static JsonObject sequence,work2,channel;
    private static ClientLevel level;
    public record FirstPersonFrame(long frame,Object level,long cast,org.joml.Matrix4f projection,
                                   org.joml.Matrix4f view,net.minecraft.world.phys.Vec3 cameraOrigin){
        public FirstPersonFrame{projection=new org.joml.Matrix4f(projection);view=new org.joml.Matrix4f(view);}
        @Override public org.joml.Matrix4f projection(){return new org.joml.Matrix4f(projection);}
        @Override public org.joml.Matrix4f view(){return new org.joml.Matrix4f(view);}
    }
    private static FirstPersonFrame firstPersonFrame;
    static boolean enabled(){return NativeSongOfFlameParticleSourceAssetPins.RUNTIME_ADMITTED;}
    /** Resource replacement keeps only events already accepted for this world;
     * source actors and GPU consumers belong to their retiring Session. */
    static Runnable preservePending(ClientLevel actual){
        sync();if(actual==null||level!=actual)return ()->{};
        var starts=new LinkedHashMap<>(STARTS);
        var packets=new LinkedHashMap<NativeSolarGrenadeOwner.Identity,List<SongOfFlameFxPacket>>();
        PACKETS.forEach((id,events)->packets.put(id,new ArrayList<>(events)));
        var finished=new HashMap<>(FINISHED);
        return ()->{
            if(Minecraft.getInstance().level!=actual)return;
            sync();STARTS.putAll(starts);PACKETS.putAll(packets);FINISHED.putAll(finished);
        };
    }
    static void install(NativeSolarGrenadeFactory.Resources r,NativeSolarMcMeshRenderer meshes)throws IOException {
        resources=r;
        NativeSongOfFlamePrimaryPhase.bindBody(meshes);
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        for(var v:assets.parameter("song_actor_timeline").getAsJsonArray("sequences")){
            var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34BA4"))sequence=row;
        }
        if(sequence==null)throw new IOException("Song30359 source sequence is absent");

        var data=assets.parameter("song_actor_work2");
        for(var v:data.getAsJsonArray("works")){var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34BA4")&&row.get("work").getAsInt()==0)work2=row;}
        for(var v:data.getAsJsonArray("channels")){var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34BA4")&&row.get("index").getAsInt()==0)channel=row;}
        channelInitial=new float[4];
        for(int i=0;i<4;i++)channelInitial[i]=Float.intBitsToFloat(channel.getAsJsonArray("initial_value_bits").get(i).getAsInt());
        channelReferences=channel.get("initial_active_references").getAsInt();
        preparedWork=NativeSolarWork2.Definition.read(HexFormat.of().parseHex(work2.get("raw112").getAsString()));
        var selected=sequence.deepCopy();var children=new JsonArray();children.add(1);children.add(24<<16);
        //Explicit MC admission of W0/G24 only. Original source rows are
        //retained in the catalog; no488 value or false full-scene claim.
        selected.getAsJsonArray("groups").get(0).getAsJsonObject().add("children",children);
        timelinePlan=new NativeThermiteSourceTimeline.Plan(selected);
        NativeSongOfFlamePaidBodySurface.install(assets.parameter("song_paid_owner_body"));
    }
    static void retireSources(){timelinePlan=null;sequence=work2=channel=null;preparedWork=null;channelInitial=null;}
    public static void clear(){for(var cast:CASTS.values())cast.close();CASTS.clear();STARTS.clear();PACKETS.clear();FINISHED.clear();resources=null;level=null;firstPersonFrame=null;}
    private static void sync(){var current=Minecraft.getInstance().level;if(current!=level){for(var cast:CASTS.values())cast.close();CASTS.clear();STARTS.clear();PACKETS.clear();FINISHED.clear();firstPersonFrame=null;level=current;}}
    public static void receive(SongOfFlameFxPacket packet){
        if(packet.phase()==SongOfFlameFxPacket.START||packet.phase()==SongOfFlameFxPacket.RESUME){
            acceptCast(packet);return;
        }
        if(packet.phase()==SongOfFlameFxPacket.STOP){stop(packet.owner(),packet.cast());return;}
        sync();var id=new NativeSolarGrenadeOwner.Identity(packet.owner(),packet.cast());
        if(level==null||!STARTS.containsKey(id))return;
        var queue=PACKETS.computeIfAbsent(id,key->new ArrayList<>());
        if(!queue.contains(packet))queue.add(packet);
    }
    private static void acceptCast(SongOfFlameFxPacket packet){
        sync();if(level==null)return;
        var id=new NativeSolarGrenadeOwner.Identity(packet.owner(),packet.cast());
        if(id.cast()<=FINISHED.getOrDefault(id.owner(),0L)&&!STARTS.containsKey(id)||!NativeSkillClientClock.bind(id.owner(),id.cast(),packet.sourceTick(),packet.publicationTick(),NativeSongOfFlamePresentation.class,()->STARTS.containsKey(id)||CASTS.containsKey(id)))return;
        NativeSkillClientClock.observePublication(id.owner(),id.cast(),packet.publicationTick());
        var previous=CASTS.get(id);
        if(previous!=null&&previous.owner!=level.getEntity(id.owner())){
            previous.close();
            CASTS.remove(id);
            STARTS.remove(id);
            PACKETS.remove(id);
        }
        STARTS.putIfAbsent(id,new Start(packet.sourceTick(),packet.publicationTick(),packet.phase()==SongOfFlameFxPacket.START));
    }
    public static void stop(int owner,long cast){sync();var id=new NativeSolarGrenadeOwner.Identity(owner,cast);STARTS.remove(id);PACKETS.remove(id);FINISHED.merge(id.owner(),id.cast(),Math::max);var active=CASTS.get(id);if(active!=null)active.stop();}
    private static boolean paid(AbstractClientPlayer owner,long cast){var actual=NativeRoamingSuperClient.state(owner);return actual!=null&&actual.inventoryHash()==ITEM&&actual.castId()==cast;}
    static boolean hasActiveMcSurface(net.minecraft.world.entity.LivingEntity entity){
        sync();if(!(entity instanceof AbstractClientPlayer owner)||entity.level()!=level||!entity.isAlive()||entity.isRemoved())return false;
        for(var cast:CASTS.values())if(cast.owner==owner&&paid(owner,cast.id.cast())&&(cast.paidOwnerBodyActive()||cast.bodyOverlay().isPresent()))return true;
        for(var id:STARTS.keySet())if(id.owner()==owner.getId()&&paid(owner,id.cast()))return true;
        for(var row:PACKETS.entrySet())if(row.getKey().owner()==owner.getId()&&paid(owner,row.getKey().cast())&&row.getValue().stream().anyMatch(p->p.phase()==SongOfFlameFxPacket.PRIMARY))return true;
        return false;
    }
    record BodyOverlay(String material,Map<String,float[]> inputs){}
    /** Actual renderHandsWithItems parent, before any item-specific transform.
     * This is the existing MC FP eye/arm-parent policy, never a guessed torso.
     * GuardianPoseSockets immediately converts it through this frame's saved
     * camera-to-world; the source particles subsequently use WORLD projection.
     * Hand projection/view are retained only for that exact capture, never read
     * later from a restored RenderSystem or used as a new world pose. */
    public static void captureFirstPersonParent(com.mojang.blaze3d.vertex.PoseStack pose,AbstractClientPlayer owner,float partial){
        sync();if(owner==null||!firstPerson(owner)||IrisGunHandCompat.skipCurrentPass(net.minecraft.world.item.ItemStack.EMPTY))return;var active=NativeRoamingSuperClient.state(owner);
        if(active==null||active.inventoryHash()!=ITEM||!STARTS.containsKey(new NativeSolarGrenadeOwner.Identity(owner.getId(),active.castId())))return;
        GuardianPoseSockets.capture(owner,GuardianPoseSockets.View.FIRST_PERSON,GuardianPoseSockets.Socket.CHEST,pose,0,0,0,partial);
        if(GuardianPoseSockets.current(owner,GuardianPoseSockets.View.FIRST_PERSON,GuardianPoseSockets.Socket.CHEST).isEmpty())return;
        firstPersonFrame=new FirstPersonFrame(GuardianPoseSockets.frame(),level,active.castId(),
            com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix(),com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix(),
            Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
    }
    static Optional<FirstPersonFrame> firstPersonFrame(long cast){var frame=firstPersonFrame;return frame!=null&&frame.level()==Minecraft.getInstance().level&&frame.cast()==cast&&frame.frame()==GuardianPoseSockets.frame()?Optional.of(frame):Optional.empty();}
    /** Read-only identity admission for the shared world's/late collector
     * keepalive. No FP actor, source timeline, pose or particle is created. */
    static Set<NativeSolarGrenadeOwner.Identity> firstPersonIds(){
        if(CASTS.isEmpty()&&STARTS.isEmpty())return Set.of();
        sync();var ids=new LinkedHashSet<NativeSolarGrenadeOwner.Identity>();
        if(level==null||resources==null)return Set.of();
        for(var id:STARTS.keySet())if(level.getEntity(id.owner()) instanceof AbstractClientPlayer owner&&firstPerson(owner)&&paid(owner,id.cast())){
            var existing=CASTS.get(id);if(existing==null||existing.hasRenderWork())ids.add(id);
        }
        for(var cast:CASTS.values())if(firstPerson(cast.owner)&&cast.hasRenderWork())ids.add(cast.id);
        return ids;
    }
    static boolean firstPersonNeedsFrame(){return !firstPersonIds().isEmpty();}
    static List<Cast> liveCasts(float partial){return liveCasts(partial,false);}
    static List<Cast> firstPersonCasts(float partial){return liveCasts(partial,true);}
    /** Only already admitted sources participate. Carrier/light time is
     * independent from30359's hand-dependent timeline, so this world sample
     * cannot consume a new FP chest Work before the actual hand pass. */
    static Collection<Cast> worldAuxiliaryCasts(float partial){
        if(CASTS.isEmpty())return List.of();
        sync();if(resources==null||level==null)return List.of();
        for(var cast:CASTS.values()){
            cast.clockFrame=NativeSkillClientClock.frame(cast.id.owner(),cast.id.cast(),partial);
            if(cast.owner.level()!=level||cast.owner.isRemoved()||!cast.owner.isAlive()||!paid(cast.owner,cast.id.cast()))cast.stop();
            cast.advanceCarriers(cast.clockFrame.serverSeconds());
        }
        return CASTS.values();
    }
    private static boolean firstPerson(AbstractClientPlayer owner){var mc=Minecraft.getInstance();return owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson();}
    private static List<Cast> liveCasts(float partial,boolean firstPerson){
        if(CASTS.isEmpty()&&STARTS.isEmpty())return List.of();
        sync();if(!enabled()||resources==null||level==null)return List.of();
        for(var row:List.copyOf(STARTS.entrySet())){
            var id=row.getKey();
            if(!(level.getEntity(id.owner()) instanceof AbstractClientPlayer owner)||!paid(owner,id.cast())||firstPerson(owner)!=firstPerson)continue;
            CASTS.computeIfAbsent(id,key->{
                var space=new NativeSolarMcSpace(owner.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
                return chest(owner,space).isEmpty()?null:new Cast(key,owner,row.getValue(),partial,space);
            });
        }
        for(var cast:List.copyOf(CASTS.values())){
            if(cast.owner.level()!=level||cast.owner.isRemoved()||!cast.owner.isAlive()){cast.close();CASTS.remove(cast.id);STARTS.remove(cast.id);PACKETS.remove(cast.id);continue;}
            if(firstPerson(cast.owner)!=firstPerson)continue;
            cast.clockFrame=NativeSkillClientClock.frame(cast.id.owner(),cast.id.cast(),partial);
            if(!paid(cast.owner,cast.id.cast()))cast.stop();
            cast.advance(cast.clockFrame.serverSeconds());
            //30359 has finished after0.8s, but later real attacks still belong
            //to this paid cast. Its one shared Batch also owns their tails.
            if(cast.stopped&&cast.batch.empty()&&cast.audioIdle()){cast.close();CASTS.remove(cast.id);STARTS.remove(cast.id);PACKETS.remove(cast.id);FINISHED.merge(cast.id.owner(),cast.id.cast(),Math::max);}
        }
        return CASTS.values().stream().filter(cast->firstPerson(cast.owner)==firstPerson&&cast.hasRenderWork()).toList();
    }
    private static Optional<NativeSolarWork33.Pose> chest(AbstractClientPlayer owner,NativeSolarMcSpace space){
        var view=firstPerson(owner)?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
        if(GuardianPoseSockets.current(owner,view,GuardianPoseSockets.Socket.CHEST).isEmpty())return Optional.empty();
        var actual=NativeSolarMcSockets.phaseHandPose(owner,view,GuardianPoseSockets.Socket.CHEST,space);
        if(actual.isEmpty())return actual;
        var source=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(row->row.name28()==0x6DFE676D&&row.poseSelector24()==11).findFirst().orElseThrow();
        return Optional.of(NativeSolarSocketMath.compose(actual.get(),source.local()));
    }
    @NativeRenderLayout.Root(catalog=NativeSongOfFlameParticleSourceAssetPins.CATALOG)
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final AbstractClientPlayer owner;final NativeSolarMcSpace space;
        final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();
        final NativeSolarWorkClock.SharedRandom random;final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final Phase phase;final NativeWarlockSuperAudio primaryAudio;
        final Map<Integer,NativeSongOfFlameCarrierPhase> carriers=new LinkedHashMap<>();
        final Set<Integer> acceptedCarriers=new HashSet<>();
        NativeSongOfFlamePrimaryPhase primary;
        boolean stopped;
        final double born;double simulationTime,carrierTime;NativeSkillClientClock.FrameTime clockFrame;
        Cast(NativeSolarGrenadeOwner.Identity id,AbstractClientPlayer owner,Start accepted,float partial,NativeSolarMcSpace space){
            this.id=id;this.owner=owner;born=accepted.tick()/20.;simulationTime=carrierTime=accepted.publication()/20.;
            this.space=space;
            random=new NativeSolarWorkClock.SharedRandom((int)(id.owner()^id.cast()));
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            clockFrame=NativeSkillClientClock.frame(id.owner(),id.cast(),partial);registry.publish(0,1,0,-1,0,null);primaryAudio=NativeWarlockSuperAudio.primary(this);
            phase=accepted.activation()?new Phase(this):null;
            if(phase!=null)phase.timeline.start(0);
        }
        int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
        NativeSolarMcSpace space(){return space;}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        List<NativeSolarMcLightFrame.Input> lights(){return carriers.values().stream().flatMap(p->p.lights().stream()).toList();}
        Optional<BodyOverlay> bodyOverlay(){return primary==null?Optional.empty():primary.overlay();}
        boolean paidOwnerBodyActive(){return !stopped&&paid(owner,id.cast());}
        Optional<NativeSongOfFlamePaidBodySurface.Frame> paidOwnerBodyFrame(NativeSongOfFlamePaidBodySurface.McSurfaceFrame actualSurface){
            if(!paidOwnerBodyActive())return Optional.empty();
            if(!owner.getUUID().equals(actualSurface.actualOwner()))throw new IllegalArgumentException("Song owner snapshot differs");
            return Optional.of(actualSurface.materialFrame());
        }
        Optional<BodyOverlay> paidOwnerBodyOverlay(NativeSongOfFlamePaidBodySurface.McSurfaceFrame actualSurface){return paidOwnerBodyFrame(actualSurface).map(actual->new BodyOverlay(actual.material(),actual.inputs()));}
        boolean audioIdle(){
            return primaryAudio.idle()&&carriers.values().stream().allMatch(child->child.audio.idle());
        }
        boolean hasRenderWork(){return !stopped&&paid(owner,id.cast())||(phase!=null&&!phase.stopped)||!batch.empty()||!audioIdle()||primary!=null&&!primary.stopped||carriers.values().stream().anyMatch(p->!p.stopped)||!PACKETS.getOrDefault(id,List.of()).isEmpty();}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public float frameDeltaSeconds(float ignored){return clockFrame.deltaSeconds();}
        @Override public double frameSeconds(double ignored){return clockFrame.serverSeconds();}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        private void acceptedEvents(){
            var queue=PACKETS.get(id);if(queue==null)return;
            for(var it=queue.iterator();it.hasNext();){
                var packet=it.next();if(packet.sourceTick()/20.>carrierTime)continue;
                it.remove();
                if(packet.phase()==SongOfFlameFxPacket.SECONDARY_RELEASE&&acceptedCarriers.add(packet.projectile())){
                    var child=new NativeSongOfFlameCarrierPhase(this,packet);carriers.put(packet.projectile(),child);child.start();
                }else if(packet.phase()==SongOfFlameFxPacket.SECONDARY_CONTACT||packet.phase()==SongOfFlameFxPacket.SECONDARY_REMOVED){
                    var child=carriers.get(packet.projectile());if(child!=null)child.terminal(packet);
                }else if(packet.phase()==SongOfFlameFxPacket.PRIMARY){
                    //One actual MC body surface has one current additional
                    //Work5. A new accepted primary replaces that window; do
                    //not draw stacked copies of the same source material.
                    if(primary!=null)primary.stop();primary=new NativeSongOfFlamePrimaryPhase(this);primary.start();
                }
            }
            if(queue.isEmpty())PACKETS.remove(id);
        }
        void advanceCarriers(double now){int limit=2400;acceptedEvents();while(carrierTime+1./60<=now&&limit-->0){carrierTime+=1./60;acceptedEvents();for(var child:carriers.values())child.advance();if(primary!=null)primary.advance();primaryAudio.frame(1f/60);}}
        void advance(double now){
            advanceCarriers(now);
            while(phase!=null&&!phase.stopped&&simulationTime+1./60<=now){simulationTime+=1./60;phase.advance();}
            if(phase==null||phase.stopped)simulationTime=Math.max(simulationTime,now);
            batch.expireStoppedTails(sourceNow());
        }
        void stop(){if(stopped)return;stopped=true;if(phase!=null)phase.destroy();for(var child:carriers.values())child.destroy();if(primary!=null)primary.stop();primaryAudio.retire();}
        void close(){stop();primaryAudio.close();for(var child:carriers.values())child.audio.close();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=new HashMap<String,Float>();for(var row:channels.rows())named.put(CHANNEL_HEX.toHexDigits(row.name()),Float.intBitsToFloat(row.value().xBits()));float time=(float)clockFrame.serverSeconds();return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
        final Cast cast;final NativeThermiteSourceTimeline timeline;final NativeSolarWarlockMeleeParticleScene scene;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final Map<Integer,NativeSolarWork4> particleWorks=new LinkedHashMap<>();
        final Map<Integer,List<NativeSolarWork33.Pose>> terminalPoses=new HashMap<>();
        private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
        final Map<Integer,Pending> pending=new LinkedHashMap<>();
        final NativeSolarWork2.Channel local;long remaining;boolean stopped,destroyed;
        Phase(Cast cast){this.cast=cast;local=new NativeSolarWork2.Channel(channelInitial,channelReferences);
            //Original2EA3/B80E30 constant0.8; B80960 converts its remainingA0.
            remaining=NativeSolarGrenadePhaseClock.toSourceTicks(Float.intBitsToFloat(0x3F4CCCCD));scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);
            timeline=new NativeThermiteSourceTimeline(timelinePlan,0,this);
        }
        void advance(){
            if(stopped)return;
            if(!pending.isEmpty()&&chest(cast.owner,cast.space).isPresent()){
                for(var it=pending.values().iterator();it.hasNext();){
                    var row=it.next();it.remove();startParticle(row.work,row.clock,row.elapsed);
                }
            }
            long dt=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
            timeline.advance(dt);remaining-=Math.min(remaining,dt);if(remaining==0)stop();
        }
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();pending.clear();remaining=0;}
        /** Actual MC owner retirement bridges the existing 10EC610/registry28
         * destructor. Ordinary phase completion above still owns its tails;
         * this does not claim a recovered Song-specific native destroy time. */
        void destroy(){if(destroyed)return;for(var work:particleWorks.values())work.stopOriginalSlot28();stop();destroyed=true;}
        @Override public Object identity(){return this;}
        @Override public int scope(){return 0;}
        @Override public int sequence(){return 0x80C34BA4;}
        @Override public int actorId(){return 0;}
        @Override public long sourceNow(){return cast.sourceNow();}
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
        @Override public float[] motion(){var p=cast.space.vectorFromMc(cast.owner.getDeltaMovement().scale(20));return new float[]{(float)p.x,(float)p.y,(float)p.z,0};}
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
            //A stopped native Work retains its already published termination
            //placement for CPU tails. This is not a new active socket capture.
            if(stopped)return terminalPoses.getOrDefault(selector,List.of());
            if(selector==1){var poses=chest(cast.owner,cast.space).map(List::of).orElse(List.of());if(!poses.isEmpty())terminalPoses.put(selector,poses);return poses;}
            if(selector!=0)throw new IllegalArgumentException("Unselected Song source route");
            float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            var position=cast.space.positionFromMc(cast.owner.getPosition(partial));
            float yaw=cast.owner.getViewYRot(partial)*Mth.DEG_TO_RAD;
            var forward=cast.space.directionFromMc(cast.owner.getViewVector(partial)).normalize();
            var left=cast.space.directionFromMc(new net.minecraft.world.phys.Vec3(Mth.cos(yaw),0,Mth.sin(yaw))).normalize();
            var q=NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(new float[]{(float)forward.x,(float)forward.y,(float)forward.z,0},new float[]{(float)left.x,(float)left.y,(float)left.z,0},resources.math());
            var poses=List.of(new NativeSolarWork33.Pose(q,new float[]{(float)position.x,(float)position.y,(float)position.z,1}));terminalPoses.put(selector,poses);return poses;
        }
        @Override public NativeSolarObjectChannels.Snapshot channels(){
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();rows.add(row(0x651F1D73,local.value));
            //Actual wrapper30359: graphBA6 property2 ->B16/A792 selector10.
            rows.add(row(0x414428AF,splat(NativeSolarWorkClock.ticksToSeconds(remaining))));
            var viewer=Minecraft.getInstance().player;float relation=viewer==null?2:viewer==cast.owner||viewer.isAlliedTo(cast.owner)?1:0;
            rows.add(row(0xE729F6E8,splat(relation)));
            //MC adapter authorized for this actual paid actor only, not a
            //recovered native AA39 writer or an exposure multiplier.
            rows.add(row(0xAA39A176,splat(!stopped&&paid(cast.owner,cast.id.cast())?1:0)));
            return NativeSolarObjectChannels.writeOriginal(rows);
        }
        @Override public float scalar(int key){
            return switch(key){
                case 0x651F1D73 -> local.value[0];
                case 0xAA39A176 -> !stopped&&paid(cast.owner,cast.id.cast())?1:0;
                case 0x414428AF -> NativeSolarWorkClock.ticksToSeconds(remaining);
                case 0xE729F6E8 -> {
                    var viewer=Minecraft.getInstance().player;
                    yield viewer==null?2:viewer==cast.owner||viewer.isAlliedTo(cast.owner)?1:0;
                }
                default -> throw new IllegalArgumentException("Unbound scalar "+key);
            };
        }
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            NativeSolarSequenceOwner.Callbacks cb;
            if(work.kind()==2){if(work.index()!=0)throw new IllegalArgumentException("Unselected Song Work2");cb=NativeSolarWork2.callbacks(preparedWork,new NativeSolarWork2.Inputs(){
                @Override public void activateOriginalSourceChannel(int index,boolean enabled){}
                @Override public NativeSolarWork2.Channel originalOwnerChannel(int index){if(index!=0)throw new IllegalArgumentException("Unowned Song local channel");return local;}
                @Override public float[] evaluateOriginal9205(float[] progress){return NativeSolarObjectExpressions.evaluate(work2.getAsJsonObject("expression"),Map.of("original_progress_input0",progress));}
            });}
            else if(work.kind()==4&&work.index()>=25&&work.index()<=29){
                if(chest(cast.owner,cast.space).isEmpty()){pending.put(work.index(),new Pending(work,clock,elapsed));return;}
                startParticle(work,clock,elapsed);return;
            }
            else throw new IllegalArgumentException("Unselected Song Work");
            callbacks.put(work.index(),cb);if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
        }
        private void startParticle(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
                var actual=particleWorks.get(work.index());
                if(actual==null){
                    actual=cast.batch.createWork(cast.batch.sourceDefinition(sequence(),work.index()),clock,scene);particleWorks.put(work.index(),actual);}
            var cb=actual.callbacks();


            callbacks.put(work.index(),cb);if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
        @Override public void completed(){}
    }
    private static float[] splat(float f){return new float[]{f,f,f,f};}
    private static NativeSolarObjectChannels.Row row(int name,float[] value){return new NativeSolarObjectChannels.Row(name,new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),Float.floatToRawIntBits(value[1]),Float.floatToRawIntBits(value[2]),Float.floatToRawIntBits(value[3])));}
    private NativeSongOfFlamePresentation(){}
}
