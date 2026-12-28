package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.DaybreakFxPacket;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import com.atlanticpho.destiny2mod.ability.BarricadeEntity;
import org.joml.Quaternionf;

/** Own original carrier/contact scenes. MC physical events admit the scenes;
 * source gates, Work clocks, CPU records, meshes and shaders remain original. */
public final class NativeDaybreakFxPresentation {
    private static final int ACTIVATION=0x80C348B1,FLIGHT=0x80C35CE3,CONTACT=0x80C35CE6,IMPACT=0x80C35D14;
    static final Map<NativeSolarGrenadeOwner.Identity,Map<Long,DaybreakFxPacket>> PACKETS=new LinkedHashMap<>();
    static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<Integer,Long> RETIRED=new HashMap<>();
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> SEQUENCES=new LinkedHashMap<>();
    private static final Map<Integer,NativeSolarRoutes.Definition> ROUTES=new LinkedHashMap<>();
    private static NativeFistsActionCamera.Prepared activationView;
    private static NativeDaybreakHeldLight.Source heldLightSource;
    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    private static final Map<Integer,NativeSolarMcFlareRenderer.Definition> FLARE_MATERIALS=new HashMap<>();
    static NativeSolarMcFlareRenderer.Definition flareDefinition(int sequence){return FLARE_MATERIALS.get(sequence);}
    private static NativeFistsMcFeedback.SourceSet feedbackSources;
    private static NativeFistsWork13.Definition activationFeedback;
    static boolean enabled(){return NativeDaybreakFxSourceAssetPins.RUNTIME_ADMITTED;}
    private static void registerFlares(NativeSolarSourceAssets assets,JsonArray rows)throws IOException {
        for(var value:rows){
            var row=value.getAsJsonObject();if(row.get("kind").getAsInt()!=39)continue;
            var definition=NativeSolarFlareSources.register(assets,row,true);
            var other=FLARE_MATERIALS.putIfAbsent(hex(row.get("sequence").getAsString()),definition);
            if(other!=null&&!other.equals(definition))throw new IOException("Distinct flare resources require separate Daybreak phase ownership");
        }
    }
    private static long key(int phase,int entity){return Integer.toUnsignedLong(phase)<<32|Integer.toUnsignedLong(entity);}
    static void install(NativeSolarGrenadeFactory.Resources actual,NativeDaybreakHeldLight.Source heldSource)throws IOException {
        resources=actual;heldLightSource=heldSource;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        var actorFeedback=assets.parameter("daybreak_fx_feedback");
        feedbackSources=NativeFistsMcFeedback.SourceSet.prepare(actorFeedback);
        activationFeedback=NativeFistsWork13.prepare(actorFeedback.getAsJsonArray("callers").get(0).getAsJsonObject());
        for(var value:assets.parameter("daybreak_fx_timeline").getAsJsonArray("sequences")){
            var row=value.getAsJsonObject();
            SEQUENCES.put(hex(row.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(row));
        }
        activationView=prepareCamera(assets.parameter("daybreak_fx_activation_camera"));
        assets.installEmitters("daybreak_fx_emitters","daybreak_fx_geometry");
        for(var value:assets.parameter("daybreak_fx_routes").getAsJsonArray("sequences")){
            var route=NativeSolarRoutes.read(value.getAsJsonObject());
            ROUTES.put(route.sequence(),route);
        }
        registerFlares(assets,assets.parameter("daybreak_fx_auxiliary").getAsJsonArray("works"));
    }
    static void retireSources(){SEQUENCES.clear();ROUTES.clear();FLARE_MATERIALS.clear();feedbackSources=null;activationFeedback=null;activationView=null;}
    static NativeFistsActionCamera.Prepared prepareCamera(JsonObject source) throws IOException {
        var track=com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.prepareTrack(source);
        var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
        for(var value:source.getAsJsonArray("fov_constants")){
            var row=value.getAsJsonArray();
            constants.add(new NativeSolarNamedGraph.Vec4((int)row.get(0).getAsLong(),(int)row.get(1).getAsLong(),
                    (int)row.get(2).getAsLong(),(int)row.get(3).getAsLong()));
        }
        byte[] code=HexFormat.of().parseHex(source.get("fov_program").getAsString());
        // This source's program reads only its constant bank; evaluate at reload.
        float degrees=NativeSolarGraphExpressions.evaluate(code,constants,
                index->{throw new IllegalArgumentException("Daybreak startup FOV requested external input "+index);})[0];
        if(!Float.isFinite(degrees))throw new IOException("Nonfinite Daybreak startup lens");
        return new NativeFistsActionCamera.Prepared(source,
                pitch->com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.sample(track,pitch),
                (time,input)->degrees,DaybreakFxPacket.INVENTORY);
    }
    /** Pending releases and STOPs belong to the world, not its GL resources. */
    static Runnable preservePending(ClientLevel actual){
        if(actual==null||level!=actual)return ()->{};
        var pending=new LinkedHashMap<NativeSolarGrenadeOwner.Identity,Map<Long,DaybreakFxPacket>>();
        PACKETS.forEach((id,events)->pending.put(id,new LinkedHashMap<>(events)));
        var stopped=Map.copyOf(RETIRED);
        return ()->{
            if(Minecraft.getInstance().level!=actual)return;
            level=actual;PACKETS.putAll(pending);RETIRED.putAll(stopped);
        };
    }
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();RETIRED.clear();resources=null;level=null;heldLightSource=null;}
    private static void sync(){var current=Minecraft.getInstance().level;if(current!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();RETIRED.clear();level=current;}}
    public static void receive(DaybreakFxPacket p){
        if(!enabled())return;sync();if(level==null||p.owner()<0||p.cast()<=0||p.projectile()<0&&p.phase()<=DaybreakFxPacket.REMOVED||p.phase()<0||p.phase()>DaybreakFxPacket.ACTIVATION||p.publishedTick()<p.serverTick()||p.deadline()<p.serverTick()||!finite(p.point())||!finite(p.direction())||!finite(p.normal())||!Float.isFinite(p.parentTargetDistance())||p.parentTargetDistance()<0)return;
        var id=new NativeSolarGrenadeOwner.Identity(p.owner(),p.cast());if(id.cast()<=RETIRED.getOrDefault(id.owner(),0L)&&!PACKETS.containsKey(id))return;
        if(p.phase()==DaybreakFxPacket.STOP){retire(id);return;}
        if(NativeSkillClientClock.bound(p.owner(),p.cast()))NativeSkillClientClock.observePublication(p.owner(),p.cast(),p.publishedTick());
        PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>()).putIfAbsent(key(p.phase(),p.projectile()),p);
    }
    private static void releaseLocal(NativeSolarGrenadeOwner.Identity id){
        var cast=CASTS.remove(id);
        if(cast!=null)cast.close();
        PACKETS.remove(id);
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id){releaseLocal(id);RETIRED.merge(id.owner(),id.cast(),Math::max);}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();
        if(resources==null||!enabled())return List.of();sync();if(level==null)return List.of();
        for(var entry:List.copyOf(PACKETS.entrySet())){
            var first=entry.getValue().values().stream().filter(p->p.phase()==DaybreakFxPacket.ACTIVATION||p.phase()==DaybreakFxPacket.RELEASE).min(Comparator.comparingLong(DaybreakFxPacket::serverTick)).orElse(null);
            if(first==null||!(level.getEntity(entry.getKey().owner()) instanceof AbstractClientPlayer owner)){
                if(entry.getValue().values().stream().allMatch(p->p.deadline()<level.getGameTime())){retire(entry.getKey());continue;}
                if(CASTS.containsKey(entry.getKey()))releaseLocal(entry.getKey());
                continue;
            }
            if(!owner.isAlive()||owner.isRemoved()){retire(entry.getKey());continue;}
            var c=CASTS.get(entry.getKey());
            if(c==null||c.owner!=owner){
                if(c!=null)c.close();
                c=new Cast(entry.getKey(),owner,first);
                CASTS.put(entry.getKey(),c);
            }
            c.clockFrame=NativeSkillClientClock.bound(c.id.owner(),c.id.cast())?NativeSkillClientClock.frame(c.id.owner(),c.id.cast(),partial):null;
            double now=c.clockFrame==null?(level.getGameTime()+partial)/20.:c.clockFrame.serverSeconds();c.synchronize(entry.getValue());c.advance(now,partial);
            if(c.drained())retire(c.id);
        }
        return List.copyOf(CASTS.values());
    }
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final AbstractClientPlayer owner;final NativeSolarMcSpace space;
        final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();final NativeSolarWorkClock.SharedRandom random;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final List<Phase> phases=new ArrayList<>();
        final Set<Long> received=new HashSet<>();final PriorityQueue<DaybreakFxPacket> pending=new PriorityQueue<>(Comparator.comparingLong(DaybreakFxPacket::serverTick).thenComparingInt(DaybreakFxPacket::phase).thenComparingInt(DaybreakFxPacket::projectile));
        NativeSkillClientClock.FrameTime clockFrame;double simulationTime,frameTime,lastFrame=Double.NaN;float delta,renderPartial;int nextActor=1;
        NativeDaybreakHeldLight heldLight;
        NativeSolarSuperSustain sustain;
        Cast(NativeSolarGrenadeOwner.Identity id,AbstractClientPlayer owner,DaybreakFxPacket first){this.id=id;this.owner=owner;space=new NativeSolarMcSpace(first.point(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.owner()^id.cast()));batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=first.serverTick()/20.;registry.publish(0,1,0,-1,0,null);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return frameTime;}
        NativeSolarMcSpace space(){return space;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
        List<NativeSolarMcLightFrame.Input> lights(){
            var inputs=new ArrayList<NativeSolarMcLightFrame.Input>();
            for(var phase:phases)inputs.addAll(phase.auxiliary.lights());
            if(heldLight!=null)inputs.addAll(heldLight.lights());
            return inputs;
        }
        List<NativeSolarMcScreenFrame.Input> screens(){
            var out=new java.util.ArrayList<NativeSolarMcScreenFrame.Input>();
            for(var p:phases)p.auxiliary.screens(out);
            return out;
        }
        DaybreakFxPacket event(int phase,int entity){return PACKETS.getOrDefault(id,Map.of()).get(key(phase,entity));}
        void synchronize(Map<Long,DaybreakFxPacket> packets){for(var p:packets.values()){
                if((p.phase()==DaybreakFxPacket.CONTACT||p.phase()==DaybreakFxPacket.REMOVED)&&!packets.containsKey(key(DaybreakFxPacket.RELEASE,p.projectile())))continue;
                if(received.add(key(p.phase(),p.projectile())))pending.add(p);
            }}
        void due(){while(!pending.isEmpty()&&pending.peek().serverTick()/20.<=simulationTime+1e-8){var p=pending.remove();switch(p.phase()){
            case DaybreakFxPacket.ACTIVATION->{
                sustain=new NativeSolarSuperSustain(owner,id.cast(),DaybreakFxPacket.INVENTORY,ACTIVATION);
                add(ACTIVATION,-1,p.serverTick()/20.,0x80A5A9D4);
            }
            case DaybreakFxPacket.END->{if(sustain!=null)sustain.end();for(var phase:phases)if(phase.sequence==ACTIVATION)phase.stop();}
            case DaybreakFxPacket.RELEASE->add(FLIGHT,p.projectile(),p.serverTick()/20.,0);
            case DaybreakFxPacket.CONTACT->{for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var phase=phases.get(phaseIndex);if(phase.sequence==FLIGHT&&phase.projectile==p.projectile())phase.stop();}add(CONTACT,p.projectile(),p.serverTick()/20.,0);}
            case DaybreakFxPacket.REMOVED->{for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var phase=phases.get(phaseIndex);if(phase.sequence==FLIGHT&&phase.projectile==p.projectile())phase.stop();}}
            default->{} // REGION_COMPLETED is sampled by the original contact gate.
        }}}
        void add(int seq,int projectile,double born,int wrapper){var p=new Phase(this,seq,projectile,born,nextActor++,wrapper);phases.add(p);p.timeline.start(0);}
        void advance(double now,float partial){
            renderPartial=partial;frameTime=Math.max(now,Double.isNaN(lastFrame)?now:lastFrame);
            delta=Double.isNaN(lastFrame)?0:(float)(frameTime-lastFrame);lastFrame=frameTime;
            due();
            if(NativeDaybreakHeldLight.ownsSword(this)){
                if(heldLight==null)heldLight=new NativeDaybreakHeldLight(this,resources,heldLightSource);
                heldLight.updateSocket();
            }else if(heldLight!=null){
                heldLight.close();heldLight=null;
            }
            while(simulationTime+1./60<=frameTime){
                simulationTime+=1./60;due();
                for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}
                if(sustain!=null)sustain.frame(relationship());
                if(heldLight!=null)heldLight.advance();
            }
            batch.expireStoppedTails(sourceNow());
        }
        boolean drained(){if(sustain!=null&&!sustain.idle()||heldLight!=null||event(DaybreakFxPacket.END,-1)==null||!pending.isEmpty()||!batch.empty()||phases.stream().anyMatch(p->!p.stopped||!p.auxiliary.released()||!p.audio.idle()||p.feedback!=null&&!p.feedback.released()))return false;return PACKETS.getOrDefault(id,Map.of()).values().stream().filter(p->p.phase()==DaybreakFxPacket.RELEASE).allMatch(p->event(DaybreakFxPacket.REMOVED,p.projectile())!=null);}
        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==null?2:viewer==owner||viewer.isAlliedTo(owner)?1:0;}
        void close(){if(sustain!=null)sustain.close();if(heldLight!=null){heldLight.close();heldLight=null;}for(var p:phases){p.stop();p.audio.close();if(p.feedback!=null)p.feedback.hardStop("Daybreak owner released");}batch.clearMcWorld();}
        final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){
                return cpuInputs(cpu,channels,dt,null,0);
            }
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,
                    float dt,NativeSolarSourceInputs.Bounds actualBounds,int flags){
                float time=(float)simulationTime;
                return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),particleChannels(cpu,channels,actualBounds,flags),
                        Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound locations){
                if(cpu.channelKeys().contains(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE))
                    return NativeFistsSourceBounds.current(cpu,locations,resources.math());
                return bounds(cpu,locations.birthInputs());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],0);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node child){return 0;}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int v,int m){return(v&m&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host,NativeSolarWarlockMeleeAuxiliary.Host,NativeFistsActionCamera.Host,NativeFistsMcFeedback.RecipientProvider {
        final Cast cast;final int sequence,projectile,actorId,wrapper;final double born;final NativeThermiteSourceTimeline timeline;
        final NativeSolarRoutes routes;final NativeSolarWarlockMeleeParticleScene scene;final NativeSolarWarlockMeleeAuxiliary auxiliary;final NativeWarlockSuperAudio audio;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();final Map<Integer,List<NativeSolarWork33.Pose>> terminal=new HashMap<>();
        final Map<Integer,NativeFistsBodyMaterialStack.Unit> bodyMaterials=new LinkedHashMap<>();
        NativeFistsMcFeedback.Unit feedback;
        float[] flightRotation;
        NativeSolarWork33.Pose ownerPose;Vec3 lastPoint,lastDirection;int revision;float travelled;boolean stopped,motionStopped,childAdmitted,regionGateObserved;
        Phase(Cast c,int sequence,int projectile,double born,int actorId,int wrapper){cast=c;this.sequence=sequence;this.projectile=projectile;this.born=born;this.actorId=actorId;this.wrapper=wrapper==0?sequence==FLIGHT?0x80A5AA5C:0x80A5ADBA:wrapper;c.registry.publish(actorId,actorId+1L,0,0,0,null);
            ownerPose=actualPose();audio=NativeWarlockSuperAudio.daybreak(c.owner,c.id.cast(),sequence,actorId,()->lastPoint);routes=new NativeSolarRoutes(Objects.requireNonNull(ROUTES.get(sequence)),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return ownerPose;}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public float[] actorAttachmentPosition(){return null;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){
                    if(sequence==ACTIVATION)return activationSocket(name);
                    return new NativeSolarRoutes.Socket(){
                    // This original carrier has no819C component. Preserve the
                    // real missing-named-socket result and its fallback pose.
                    @Override public boolean componentPresent(){return false;}
                    @Override public boolean descriptorPresent(){return false;}
                    @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){return new NativeSolarRoutes.SocketSample(List.of(),ownerPose);}
                };}
            },resources.math());scene=new NativeSolarWarlockMeleeParticleScene(this,c.batch);auxiliary=new NativeSolarWarlockMeleeAuxiliary(this);timeline=new NativeThermiteSourceTimeline(SEQUENCES.get(sequence),actorId,this);
        }
        private NativeSolarRoutes.Socket activationSocket(int name){
            var guardianSocket=name==0x6DFE676D?GuardianPoseSockets.Socket.CHEST:
                    name==0xBB30B1A8?GuardianPoseSockets.Socket.RIGHT_HAND:null;
            var source=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream()
                    .filter(row->row.name28()==name&&(guardianSocket!=GuardianPoseSockets.Socket.CHEST||row.poseSelector24()==11))
                    .toList();
            return new NativeSolarRoutes.Socket(){
                private GuardianPoseSockets.View view(){var mc=Minecraft.getInstance();return mc.getCameraEntity()==cast.owner&&mc.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;}
                public boolean componentPresent(){return guardianSocket!=null;}
                public boolean descriptorPresent(){return !source.isEmpty();}
                public boolean availableForMcRefresh(){
                    var kind=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(cast.owner);
                    return guardianSocket!=null&&NativeSolarMcSockets.phaseHandBelongsToCast(cast.owner,view(),guardianSocket,cast.id.cast(),kind);
                }
                public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    var pose=NativeSolarMcSockets.phaseHandPose(cast.owner,view(),guardianSocket,cast.space);
                    if(pose.isEmpty()||capacity==0)return new NativeSolarRoutes.SocketSample(List.of(),ownerPose);
                    var result=new ArrayList<NativeSolarWork33.Pose>();
                    for(var row:source){if(result.size()==capacity)break;result.add(NativeSolarSocketMath.compose(pose.get(),row.local()));}
                    return new NativeSolarRoutes.SocketSample(result,ownerPose);
                }
            };
        }
        void advance(){audio.frame(1f/60);if(feedback!=null)feedback.frame(sourceNow());if(stopped)return;if(sequence==IMPACT){travelled+=Math.abs(13f*(1f/60));actualPose();if(motionStopped){stop();return;}}if(sequence==CONTACT&&childAdmitted&&cast.phases.stream().filter(p->p.sequence==IMPACT&&p.projectile==projectile).allMatch(p->p.stopped)){stop();return;}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(sequence==CONTACT&&regionGateObserved&&!childAdmitted){stop();return;}if(!timeline.active())stopped=true;}
        void stop(){audio.retire();if(feedback!=null)feedback.endPaidOwner("Daybreak activation ended");if(stopped)return;for(int selector=0;selector<ROUTES.get(sequence).groups().size();selector++)poses(selector);timeline.stopAll();stopped=true;}
        NativeSolarWork33.Pose actualPose(){
            if(sequence==ACTIVATION){
                float partial=cast.renderPartial;
                var point=cast.owner.getPosition(partial);
                float yaw=net.minecraft.util.Mth.rotLerp(partial,cast.owner.yBodyRotO,cast.owner.yBodyRot);
                var direction=new Vec3(-Math.sin(Math.toRadians(yaw)),0,Math.cos(Math.toRadians(yaw)));
                var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction);
                var q=new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);
                lastPoint=point;lastDirection=direction;
                return new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1);
            }
            var release=Objects.requireNonNull(cast.event(DaybreakFxPacket.RELEASE,projectile));var contact=cast.event(DaybreakFxPacket.CONTACT,projectile);Vec3 point,direction;
            if(contact!=null&&contact.serverTick()/20.<=cast.simulationTime+1e-8){point=contact.point();direction=contact.direction();
                if(sequence==IMPACT){
                    // Explicit MC contact-plane heading. The original owner
                    // then advances its own constant13 speed and10/5 limit.
                    var normal=contact.normal().normalize();var tangent=direction.subtract(normal.scale(direction.dot(normal)));
                    if(tangent.lengthSqr()>1e-10)direction=tangent.normalize();
                    double range=wrapper==0x80C304CB?10:5,travel=Math.min(range,travelled);
                    var end=point.add(direction.scale(travel/NativeSkillMetric.SOURCE_UNITS_PER_BLOCK));
                    var from=lastPoint==null?point:lastPoint;
                    boolean previouslyStopped=motionStopped;
                    if(!motionStopped&&end.distanceToSqr(from)>1e-12){
                        var hit=level.clip(new ClipContext(from,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,cast.owner));
                        var barrier=BarricadeEntity.trace(level,from,hit.getType()==HitResult.Type.MISS?end:hit.getLocation());
                        if(barrier!=null){end=barrier.getLocation();motionStopped=true;}
                        else if(hit.getType()!=HitResult.Type.MISS){end=hit.getLocation();motionStopped=true;}
                    }
                    point=previouslyStopped&&lastPoint!=null?lastPoint:end;
                    if(travel>=range)motionStopped=true;
                }
            }
            else if(level.getEntity(projectile)instanceof GuardianSkillProjectileEntity p&&p.inventoryHash()==DaybreakFxPacket.INVENTORY&&p.castIdentity()==cast.id.cast()&&p.getOwner()!=null&&p.getOwner().getId()==cast.id.owner()){// Each 60 Hz source step samples its own point on the observed MC tick.
                float partial=Math.clamp((float)(cast.renderPartial-(cast.frameTime-cast.simulationTime)*20.0),0f,1f);
                point=p.getPosition(partial);
                var motion=p.getDeltaMovement();
                direction=motion.lengthSqr()>1e-10?motion.normalize():lastDirection!=null?lastDirection:release.direction();}
            else{point=lastPoint==null?release.point():lastPoint;direction=lastDirection==null?release.direction():lastDirection;}
            var p=cast.space.positionFromMc(point);
            var d=cast.space.directionFromMc(direction);
            float[] rotation;
            if(sequence==FLIGHT){
                if(flightRotation==null||!direction.equals(lastDirection))
                    flightRotation=NativeSolarSpawnTransform.fromProjectileDirection(new float[]{(float)d.x,(float)d.y,(float)d.z,0},resources.math());
                rotation=flightRotation;
            }else{
                var q=d.lengthSqr()>1e-10?new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z):new Quaternionf();
                rotation=new float[]{q.x,q.y,q.z,q.w};
            }
            lastPoint=point;lastDirection=direction;
            return new NativeSolarWork33.Pose(rotation,new float[]{(float)p.x,(float)p.y,(float)p.z,1});
        }
        @Override public List<NativeSolarWork33.Pose> poses(int selector){if(stopped)return terminal.getOrDefault(selector,List.of());ownerPose=actualPose();revision++;var result=routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0).map(p->Objects.requireNonNull(p.pose())).toList();terminal.put(selector,result);return result;}
        @Override public Object identity(){return this;}
        @Override public int scope(){return sequence==ACTIVATION?3:sequence==FLIGHT?0:sequence==CONTACT?1:2;}
        @Override public int sequence(){return sequence;}
        @Override public int actorId(){return sequence==ACTIVATION?0:actorId;}
        @Override public long sourceNow(){return cast.sourceNow();}
        @Override public long actualPaidCast(){return cast.id.cast();}
        @Override public long actualSourceOwner(){return Integer.toUnsignedLong(actorId);}
        @Override public List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition definition){
            var viewer=Minecraft.getInstance().player;
            if(viewer!=cast.owner||viewer==null)return List.of();
            int target=viewer.getId();
            return List.of(new NativeFistsWork13.Recipient(target,target,target,actualPose().positionScale(),new float[4]));
        }
        @Override public boolean actualLocalRecipient(NativeFistsWork13.Recipient recipient){
            var player=Minecraft.getInstance().player;return player!=null&&recipient.recipientActor()==player.getId();
        }
        @Override public NativeSolarWork33.Pose actualLocalRecipientPose(){
            float partial=cast.renderPartial;var actor=cast.owner;
            var f=space().directionFromMc(actor.getViewVector(partial));double yaw=Math.toRadians(actor.getViewYRot(partial));
            var left=space().directionFromMc(new Vec3(Math.cos(yaw),0,Math.sin(yaw)));var p=space().positionFromMc(actor.getPosition(partial));
            var q=NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(new float[]{(float)f.x,(float)f.y,(float)f.z,0},
                    new float[]{(float)left.x,(float)left.y,(float)left.z,0},math());
            return new NativeSolarWork33.Pose(q,new float[]{(float)p.x,(float)p.y,(float)p.z,1});
        }
        @Override public NativeSolarFloatMath math(){return resources.math();}
        @Override public int nextOriginalRandomState(){cast.random.originalNextUpper16();return cast.random.state();}
        @Override public NativeSolarChildFeedbackClock.Vector actualRecipientPlaneNormal(){
            return new NativeSolarChildFeedbackClock.Vector(0,0,1);
        }
        @Override public NativeSolarChildFeedbackClock.Vector actualRecipientForward(){
            var look=Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector();
            var d=space().directionFromMc(new Vec3(look.x(),look.y(),look.z()));
            return new NativeSolarChildFeedbackClock.Vector((float)d.x,(float)d.y,(float)d.z);
        }
        @Override public AbstractClientPlayer actualPaidCameraOwner(){
            return sequence==ACTIVATION&&cast.owner==Minecraft.getInstance().player?cast.owner:null;
        }
        @Override public void prepareCameraChannels(){} // W1's compiled FOV program has no frame inputs.
        @Override public float[] currentBoundInput(int index){
            throw new IllegalArgumentException("Daybreak activation camera and feedback programs have no bound inputs");
        }
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
        @Override public NativeSolarGrenadeFactory.Resources resource(){return resources;}
        @Override public NativeSolarMcSpace space(){return cast.space;}
        @Override public int ownerViewClass(){return 0;}
        @Override public int ownerViewMask(){return 255;}
        @Override public int sourceWrapper(){return wrapper;}
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        @Override public float[] motion(){var entity=sequence==ACTIVATION?cast.owner:sequence==FLIGHT?level.getEntity(projectile):null;var velocity=entity==null?Vec3.ZERO:entity.getDeltaMovement().scale(20);if(sequence==IMPACT&&!motionStopped&&lastDirection!=null)velocity=lastDirection.scale(13/NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);var d=cast.space.vectorFromMc(velocity);return new float[]{(float)d.x,(float)d.y,(float)d.z,0};}
        @Override public NativeSolarObjectChannels.Snapshot channels(){var values=new ArrayList<NativeSolarObjectChannels.Row>();values.add(row(0xE729F6E8,cast.relationship()));values.add(row(0xDC44E70B,cast.owner==Minecraft.getInstance().player?1:0));
            if(sequence==ACTIVATION){
                // Native selector24 exports airborne on the controlled actor. MC supplies its live support state.
                values.add(row(0x6A68789F,cast.owner.onGround()?0:1));
                return NativeSolarObjectChannels.writeOriginal(values);
            }
            var release=cast.event(DaybreakFxPacket.RELEASE,projectile);var contact=cast.event(DaybreakFxPacket.CONTACT,projectile);float elapsed=(float)Math.max(0,(contact==null?cast.simulationTime:contact.serverTick()/20.)-release.serverTick()/20.);values.add(row(0x0179D3CE,elapsed));
            var done=cast.event(DaybreakFxPacket.REGION_COMPLETED,projectile);values.add(row(0xD953C5CC,contact!=null&&done!=null&&done.serverTick()>=contact.serverTick()&&cast.simulationTime+1e-8>=done.serverTick()/20.?1:0));
            // Own304CA/BA binding+488 ->2D53 interface520 ->C3A936
            // selector13/957A90. Source953F00 selects own zero stop tail.
            if(sequence==IMPACT)values.add(row(0x414428AF,!stopped&&!motionStopped?1000:0));
            if(sequence==IMPACT){
                var removed=cast.event(DaybreakFxPacket.REMOVED,projectile);
                values.add(row(0xFF04497C,NativeDaybreakParentInputs.targetDistance(cast.simulationTime,
                    contact==null?0:contact.parentTargetDistance(),removed==null?null:removed.serverTick()/20.)));
            }
            return NativeSolarObjectChannels.writeOriginal(values);
        }
        @Override public float scalar(int key){float value=Float.intBitsToFloat(channels().query(key).orElseThrow(()->new IllegalStateException("Unprovided Daybreak source gate "+Integer.toHexString(key))).xBits());if(sequence==CONTACT&&key==0xD953C5CC&&value>=.9998999834060669f)regionGateObserved=true;return value;}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(sequence==ACTIVATION&&work.kind()==21){
                var camera=new NativeFistsActionCamera.Unit(this,(s,i)->activationView);
                var cb=camera.create(work,clock);
                callbacks.put(work.index(),cb);
                cb.start08(work.index(),clock,elapsed);
                return;
            }
            if(work.kind()==16&&sequence==CONTACT&&(work.index()==2||work.index()==3)){childAdmitted=true;cast.add(IMPACT,projectile,cast.simulationTime,work.index()==2?0x80C304CB:0x80C304BD);return;}
            if(work.kind()==13&&sequence==ACTIVATION&&work.index()==activationFeedback.work()){
                // Recipient selector1 resolves to the local controlled actor. Remote viewers have no receipt.
                if(cast.owner!=Minecraft.getInstance().player)return;
                feedback=new NativeFistsMcFeedback.Unit(this,feedbackSources);
                var callback=new NativeFistsWork13(activationFeedback,feedback).callbacks();
                callbacks.put(work.index(),callback);callback.start08(work.index(),clock,elapsed);return;
            }
            if(work.kind()==5&&sequence==ACTIVATION){
                var material=resources.assets().daybreakBodyMaterial(work.index());
                var body=new NativeFistsBodyMaterialStack.Unit(cast.id.cast(),material);
                var target=new NativeFistsBodyMaterialStack.Target(cast.owner,cast.owner,cast.space,
                        "Daybreak:"+cast.id.cast(),"80C348B1 source actor FF",material.origin(),false);
                body.start(target,clock);
                bodyMaterials.put(work.index(),body);
                return;
            }
            if(work.kind()==4){var data=cast.batch.sourceDefinition(sequence,work.index());
                // The impact child inherits its actual carrier's exported
                // target distance. A different scene still needs its own port.
                for(var v:data.particles())if("80C35D10".equals(v.particleTag())&&channels().query(0xFF04497C).isEmpty())return;
                var cb=callbacks.get(work.index());if(cb==null){cb=cast.batch.createWork(data,clock,scene).callbacks();callbacks.put(work.index(),cb);}cb.start08(work.index(),clock,elapsed);
            }else if(work.kind()==6){var cb=callbacks.computeIfAbsent(work.index(),index->audio.create(work.index()));cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==23||work.kind()==33||work.kind()==39){var cb=callbacks.computeIfAbsent(work.index(),index->auxiliary.create(work,clock));cb.start08(work.index(),clock,elapsed);}
            // Work29 uses the already returned MC damage event; Work0 remains
            // an original wait declaration rather than a visual substitution.
        }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var body=bodyMaterials.get(w.index());if(body!=null)body.end("source_work_end");var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var body=bodyMaterials.get(w.index());if(body!=null)body.end("source_work_stop");var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);}
        @Override public void completed(){}
    }
    private static NativeSolarObjectChannels.Row row(int key,float v){int b=Float.floatToRawIntBits(v);return new NativeSolarObjectChannels.Row(key,new NativeSolarNamedGraph.Vec4(b,b,b,b));}
    private static int hex(String v){return Integer.parseUnsignedInt(v,16);}
    private static boolean finite(Vec3 v){return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
    private NativeDaybreakFxPresentation(){}
}
