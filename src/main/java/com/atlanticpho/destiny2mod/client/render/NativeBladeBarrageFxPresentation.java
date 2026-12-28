package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSuperGameplay;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** The selected source sequence, with accepted MC action/projectile identities.
 * MC owns damage and spawning. This host only consumes original visual works. */
public final class NativeBladeBarrageFxPresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    private static final int ACTION=0x80C38B1A,STOP=0x80C38B1B,END=0x80C38B20,FLIGHT=0x80C38B6D,CONTACT=0x80C38B7D;
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Long,BladeBarrageFxPacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<Integer,Long> TOMBSTONES=new HashMap<>();
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> SEQUENCES=new LinkedHashMap<>();
    private static final Map<String,Set<Integer>> CPU_CHANNELS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    private static final String BODY_COLOUR="80A5BE79",BODY_DISTORTION="80A5BE7E";
    static boolean enabled(){return NativeBladeBarrageFxSourceAssetPins.RUNTIME_ADMITTED;}
    static void install(NativeSolarGrenadeFactory.Resources r,NativeSolarMcMeshRenderer meshes)throws IOException {
        resources=r;
        if(!enabled())return;
        meshes.prepareBodyPass(BODY_COLOUR,7);
        meshes.prepareBodyPass(BODY_DISTORTION,8);
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        for(var v:assets.parameter("hunter_blade_fx_timeline").getAsJsonArray("sequences")){var row=v.getAsJsonObject();SEQUENCES.put(hex(row.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(row));}
        for(var data:assets.emitterDefinitions("hunter_blade_fx_emitters","hunter_blade_fx_geometry"))for(var row:data.particles()){
            String tag=row.particleTag();
            if(!CPU_CHANNELS.containsKey(tag)){var particle=assets.particle(tag);CPU_CHANNELS.put(tag,NativeBladeBarrageFlightInputs.requiredCpuChannels(assets.cpu(particle.requireSlot(0))));}
        }
        NativeBladeBarrageFlightInputs.install(assets);
        NativeBladeBarrageFxAuxiliary.lightDefinitions(assets);
    }
    static void retireSources(){SEQUENCES.clear();CPU_CHANNELS.clear();}
    /** Keep only received events for this world across lazy resource creation. */
    static Runnable preservePending(ClientLevel actual){
        if(actual==null||level!=actual)return ()->{};
        var pending=new LinkedHashMap<NativeSolarGrenadeOwner.Identity,Map<Long,BladeBarrageFxPacket>>();
        PACKETS.forEach((id,events)->pending.put(id,new LinkedHashMap<>(events)));
        var stopped=Map.copyOf(TOMBSTONES);
        return ()->{
            if(Minecraft.getInstance().level!=actual)return;
            level=actual;PACKETS.putAll(pending);TOMBSTONES.putAll(stopped);
        };
    }
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var now=Minecraft.getInstance().level;if(level!=now){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=now;}}
    public static void receive(BladeBarrageFxPacket p){
        if(!enabled())return;sync();if(level==null||p.owner()<0||p.cast()<=0||p.phase()<0||p.phase()>5||p.publishedTick()<p.serverTick()||p.deadline()<p.serverTick()||!finite(p.point())||!finite(p.direction())||!finite(p.normal()))return;
        var id=new NativeSolarGrenadeOwner.Identity(p.owner(),p.cast());if(id.cast()<=TOMBSTONES.getOrDefault(id.owner(),0L)&&!PACKETS.containsKey(id))return;
        if(p.phase()==BladeBarrageFxPacket.CAST&&!NativeSkillClientClock.bind(p.owner(),p.cast(),p.serverTick(),p.publishedTick(),NativeBladeBarrageFxPresentation.class,()->PACKETS.containsKey(id)))return;
        if(p.phase()==BladeBarrageFxPacket.STOP){observePublication(id,p.publishedTick());retire(id);return;}
        if(PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>()).putIfAbsent(key(p.phase(),p.ordinal()),p)==null){var active=CASTS.get(id);if(active!=null)active.pending.add(p);}
        observePublication(id,p.publishedTick());
    }
    private static void observePublication(NativeSolarGrenadeOwner.Identity id,long publication){
        if(!NativeSkillClientClock.bound(id.owner(),id.cast()))return;
        // RELEASE may arrive before CAST, and a repeated tracking event may
        // carry a newer publication for an already retained source event.
        for(var cached:PACKETS.getOrDefault(id,Map.of()).values())publication=Math.max(publication,cached.publishedTick());
        NativeSkillClientClock.observePublication(id.owner(),id.cast(),publication);
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id){var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);TOMBSTONES.merge(id.owner(),id.cast(),Math::max);}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();
        if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();
        for(var entry:List.copyOf(PACKETS.entrySet())){
            var accepted=entry.getValue().get(key(BladeBarrageFxPacket.CAST,-1));if(accepted==null)continue;
            var actual=level.getEntity(entry.getKey().owner());var existing=CASTS.get(entry.getKey());
            if(existing!=null&&(actual!=existing.owner||!existing.owner.isAlive()||existing.owner.isRemoved()||existing.owner.level()!=level)){retire(entry.getKey());continue;}
            if(!(actual instanceof AbstractClientPlayer owner))continue;
            if(!owner.isAlive()||owner.isRemoved()||owner.level()!=level){retire(entry.getKey());continue;}
            var c=existing;
            if(c==null){
                c=new Cast(entry.getKey(),owner,accepted);
                c.pending.addAll(entry.getValue().values());
                CASTS.put(entry.getKey(),c);
            }
            c.clockFrame=NativeSkillClientClock.frame(c.id.owner(),c.id.cast(),partial);
            double now=c.clockFrame==null?(level.getGameTime()+partial)/20.:c.clockFrame.serverSeconds();
            c.advance(now);
            // A carrier's REMOVED destroys its flight sequence, releasing
            // source-selected attached definitions through registry28. Only
            // detached source particles keep their authored CPU tails.
            // Natural retirement follows actual Work/particle drainage;
            // STOP, owner loss and level changes still clear the exact cast.
            if(c.drained())retire(c.id);
        }return List.copyOf(CASTS.values());
    }
    static List<NativeTripmineGrenadePresentation.Cast> withDamageRecipients(List<NativeTripmineGrenadePresentation.Cast> base){
        ArrayList<NativeTripmineGrenadePresentation.Cast> combined=null;
        for(var cast:CASTS.values())if(cast.recipientScene!=null){
            if(combined==null)combined=new ArrayList<>(base);
            combined.add(cast.recipientScene);
        }
        return combined==null?base:combined;
    }
    record BodyOverlay(Cast cast,int sequence,int work,int sourceStage,String material,Map<String,float[]> inputs){}
    static boolean hasActiveMcSurface(AbstractClientPlayer player){return !bodyOverlays(player).isEmpty();}
    static List<BodyOverlay> bodyOverlays(AbstractClientPlayer player){
        var out=new ArrayList<BodyOverlay>();for(var c:CASTS.values())if(c.owner==player)for(var p:c.phases)for(var row:p.materials.entrySet()){
            var inputs=p.overrideInputs(row.getValue());out.add(new BodyOverlay(c,p.sequence,row.getKey(),7,BODY_COLOUR,inputs));out.add(new BodyOverlay(c,p.sequence,row.getKey(),8,BODY_DISTORTION,inputs));
        }return out;
    }
    record HeldOverride(Map<Integer,String> replacements,Map<Integer,String> additions,Map<String,float[]> inputs){}
    static HeldOverride heldOverride(NativeSkillHeldSourceCapture.Held held,NativeBladeBarrageHeldSource.Prepared source){
        var c=CASTS.get(new NativeSolarGrenadeOwner.Identity(held.ownerId(),held.cast()));if(c==null||held.inventoryHash()!=375052471L||held.frame()!=GuardianPoseSockets.frame()||held.level()!=level)return null;
        for(var p:c.phases)if(p.sequence==ACTION&&!p.stopped&&Double.isFinite(p.fanBorn)){
            float seconds=(float)(c.simulationTime-p.fanBorn);if(seconds<0||seconds>=source.lifetime())continue;
            var values=p.channelMap();NativeSolarMcFrameBindings.scalar(values,"44:0:float",seconds/source.lifetime());NativeSolarMcFrameBindings.scalar(values,"44:1:float",1);
            return new HeldOverride(source.replacements(),source.additions(),values);
        }return null;
    }
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final AbstractClientPlayer owner;final BladeBarrageFxPacket accepted;final NativeSolarMcSpace space;
        final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();final NativeSolarWorkClock.SharedRandom random;
        final NativeBladeBarrageFxParticleScene.Batch batch;final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final List<Phase> phases=new ArrayList<>();
        final Set<Long> contactsStarted=new HashSet<>();final PriorityQueue<BladeBarrageFxPacket> pending=new PriorityQueue<>(Comparator.comparingLong(BladeBarrageFxPacket::serverTick).thenComparingInt(BladeBarrageFxPacket::phase).thenComparingInt(BladeBarrageFxPacket::ordinal));
        NativeTripmineGrenadePresentation.Cast recipientScene;
        NativeSkillClientClock.FrameTime clockFrame;double simulationTime;BladeBarrageFxPacket ended;int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,AbstractClientPlayer owner,BladeBarrageFxPacket start){this.id=id;this.owner=owner;accepted=start;space=new NativeSolarMcSpace(start.point(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));batch=new NativeBladeBarrageFxParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=start.serverTick()/20.;registry.publish(0,1,0,-1,0,null);add(ACTION,0,simulationTime,-1,-1);}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        BladeBarrageFxPacket event(int phase,int ordinal){return PACKETS.getOrDefault(id,Map.of()).get(key(phase,ordinal));}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
        NativeSolarMcSpace space(){return space;}
        List<NativeSolarMcLightFrame.Input> lights(){
            var result=new ArrayList<NativeSolarMcLightFrame.Input>();
            for(var p:phases)p.auxiliary.lights(result);
            return List.copyOf(result);
        }
        List<NativeSolarMcScreenFrame.Input> screens(){
            var result=new ArrayList<NativeSolarMcScreenFrame.Input>();
            for(var p:phases)p.auxiliary.screens(result);
            return result;
        }
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float shared){return clockFrame==null?shared:clockFrame.deltaSeconds();}
        @Override public double frameSeconds(double shared){return clockFrame==null?shared:clockFrame.serverSeconds();}

        void due(){while(!pending.isEmpty()&&pending.peek().serverTick()/20.<=simulationTime+1e-8){var p=pending.remove();switch(p.phase()){
            case BladeBarrageFxPacket.RELEASE->released(p);
            case BladeBarrageFxPacket.CONTACT->contact(p);
            case BladeBarrageFxPacket.REMOVED->removed(p);
            case BladeBarrageFxPacket.END->{if(ended==null){ended=p;for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var phase=phases.get(phaseIndex);if(phase.scope==0)phase.stop();}add(END,3,p.serverTick()/20.,-1,-1);}}
            default->{}
        }}}
        private boolean terminalFor(BladeBarrageFxPacket terminal,BladeBarrageFxPacket release){return terminal!=null&&terminal.projectile()==release.projectile()&&terminal.serverTick()>=release.serverTick()&&terminal.serverTick()/20.<=simulationTime+1e-8;}
        void released(BladeBarrageFxPacket p){
            // Tracking can deliver an already-retired carrier before RELEASE.
            // Its accepted terminal event must not recreate an attached head.
            if(!terminalFor(event(BladeBarrageFxPacket.REMOVED,p.ordinal()),p))add(FLIGHT,1,p.serverTick()/20.,p.ordinal(),p.projectile());
            var hit=event(BladeBarrageFxPacket.CONTACT,p.ordinal());if(terminalFor(hit,p))contact(hit);
        }
        void contact(BladeBarrageFxPacket p){var release=event(BladeBarrageFxPacket.RELEASE,p.ordinal());if(release==null||!terminalFor(p,release))return;for(var phase:phases)if(phase.scope==1&&phase.ordinal==p.ordinal()&&phase.projectileId==p.projectile())phase.stop();if(contactsStarted.add(key(p.ordinal(),p.projectile())))add(CONTACT,2,p.serverTick()/20.,p.ordinal(),p.projectile());}
        void removed(BladeBarrageFxPacket p){var release=event(BladeBarrageFxPacket.RELEASE,p.ordinal());if(release==null||!terminalFor(p,release))return;for(var phase:phases)if(phase.scope==1&&phase.ordinal==p.ordinal()&&phase.projectileId==p.projectile())phase.destroy();}
        void hitRecipients(BladeBarrageFxPacket contact,BladeBarrageFxPacket removed){
            if(removed.recipients().isEmpty())return;
            if(recipientScene==null)recipientScene=NativeTripmineGrenadePresentation.recipientScene(id,owner,contact.point(),simulationTime);
            recipientScene.advance(simulationTime);
            double elapsed=Math.max(0,simulationTime-contact.serverTick()/20.);
            for(var hit:removed.recipients())recipientScene.startRecipient(hit,contact.serverTick(),elapsed);
        }
        void add(int seq,int scope,double born,int ordinal,int projectile){var p=new Phase(this,seq,scope,born,nextActor++,ordinal,projectile);phases.add(p);p.timeline.start((float)Math.max(0,simulationTime-born));}
        void advance(double now){int limit=2400;due();while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;due();for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}}batch.expireStoppedTails(sourceNow());if(recipientScene!=null)recipientScene.advance(now);}
        boolean carriersRetired(){if(ended==null)return false;for(var p:PACKETS.getOrDefault(id,Map.of()).values())if(p.phase()==BladeBarrageFxPacket.RELEASE&&event(BladeBarrageFxPacket.REMOVED,p.ordinal())==null)return false;return true;}
        boolean drained(){return ended!=null&&
                (recipientScene==null||recipientScene.phases.stream().allMatch(p->p.stopped&&p.audio.idle())&&!recipientScene.batch.hasPublished())&&carriersRetired()&&batch.empty()&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released());}
        void close(){if(recipientScene!=null)recipientScene.close();for(var p:phases)p.destroy();batch.clearMcWorld();phases.clear();}
        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==null?2:viewer==owner||viewer.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){return cpuInputs(cpu,channels,dt,null,0);}
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,
                    float dt,NativeSolarSourceInputs.Bounds bounds,int flags){
                float time=(float)simulationTime;
                return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),particleChannels(cpu,channels,bounds,flags),
                        Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound locations){
                if(cpu.channelKeys().contains(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE))
                    return NativeFistsSourceBounds.current(cpu,locations,resources.math());
                return bounds(cpu,locations.birthInputs());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.isEmpty()?new float[4]:poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host {
        final Cast cast;final int sequence,scope,actorId,ordinal,projectileId;final double born;final NativeThermiteSourceTimeline timeline;
        final NativeBladeBarrageFxParticleScene scene;final NativeBladeBarrageFxAuxiliary auxiliary;final NativeSolarRoutes routes;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();final Map<Integer,NativeSolarWork4> particleWorks=new LinkedHashMap<>();final Map<Integer,NativeSolarWorkClock.State> materials=new LinkedHashMap<>();
        final NativeBladeBarrageFlightInputs flightInputs;
        final Map<Integer,Pending> pending=new LinkedHashMap<>();final Map<Integer,List<NativeSolarWork33.Pose>> terminalPoses=new HashMap<>();NativeSolarWork33.Pose ownerPose;int revision;boolean stopped,destroyed,recipientsApplied;double fanBorn=Double.NaN;
        Vec3 lastPoint,lastDirection;private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
        Phase(Cast c,int seq,int scope,double born,int actor,int ordinal,int projectile){cast=c;sequence=seq;this.scope=scope;this.born=born;actorId=actor;this.ordinal=ordinal;projectileId=projectile;flightInputs=seq==FLIGHT?new NativeBladeBarrageFlightInputs(projectile):null;scene=new NativeBladeBarrageFxParticleScene(this,c.batch);auxiliary=new NativeBladeBarrageFxAuxiliary(this);c.registry.publish(actor,actor+1L,0,0,0,null);routes=new NativeSolarRoutes(NativeBladeBarrageFxRouteSources.require(seq),new NativeSolarRoutes.Inputs(){
            @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
            @Override public int entityPoseRevision48(){return revision;}
            @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return bind(name,selector);}
            @Override public float[] actorAttachmentPosition(){return null;}
        },resources.math());timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(SEQUENCES.get(seq)),actor,this);}
        void advance(){if(stopped||cast.simulationTime+1e-8<born)return;for(var p:List.copyOf(pending.values())){pending.remove(p.work.index());start(p.work,p.clock,p.elapsed);}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();pending.clear();materials.clear();}
        /** Actual MC carrier removal bridges the recovered sequence registry28
         * destructor, distinct from its CONTACT/ordinary stop18. Source bit0
         * chooses attached releases; free particles retain their source tails. */
        void destroy(){if(destroyed)return;stop();for(var work:particleWorks.values())work.stopOriginalSlot28();destroyed=true;terminalPoses.clear();}
        List<NativeSolarWork33.Pose> mcPose(){var point=cast.owner.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));var direction=cast.owner.getLookAngle();if(scope==1||scope==2){var release=cast.event(BladeBarrageFxPacket.RELEASE,ordinal);if(release==null)return List.of();var contact=cast.event(BladeBarrageFxPacket.CONTACT,ordinal);if(contact!=null&&cast.simulationTime>=contact.serverTick()/20.){point=contact.point();direction=contact.direction();}else if(level.getEntity(projectileId) instanceof GuardianSkillProjectileEntity p&&p.castIdentity()==cast.id.cast()){point=p.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));direction=p.getDeltaMovement().lengthSqr()>1e-10?p.getDeltaMovement().normalize():release.direction();}else{point=lastPoint==null?release.point():lastPoint;direction=lastDirection==null?release.direction():lastDirection;}}lastPoint=point;lastDirection=direction;var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction);var q=d.lengthSqr()>1e-10?new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z):new Quaternionf();return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1));}
        List<NativeSolarWork33.Pose> poses(int selector){if(destroyed)return List.of();if(stopped)return terminalPoses.getOrDefault(selector,List.of());var actual=mcPose();if(actual.isEmpty())return List.of();ownerPose=actual.getFirst();revision++;var result=routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();if(!result.isEmpty())terminalPoses.put(selector,result);return result;}
        NativeSolarRoutes.Socket bind(int name,int selector){return new NativeSolarRoutes.Socket(){
            @Override public boolean componentPresent(){return scope==1?NativeBladeBarrageFxRouteSources.FLIGHT_SOCKET.rows().stream().anyMatch(r->r.name28()==name):name==0x6DFE676D||name==0xBB30B1A8||name==0x98DA9A6B;}
            @Override public boolean descriptorPresent(){return componentPresent();}
            @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){var fallback=Objects.requireNonNull(ownerPose);if(!componentPresent()||capacity<=0)return new NativeSolarRoutes.SocketSample(List.of(),fallback);if(scope==1){var local=NativeBladeBarrageFxRouteSources.FLIGHT_SOCKET.rows().stream().filter(r->r.name28()==name).findFirst().orElseThrow().local();return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(fallback,local)),null);}var socket=name==0x6DFE676D?GuardianPoseSockets.Socket.CHEST:name==0xBB30B1A8?GuardianPoseSockets.Socket.RIGHT_HAND:GuardianPoseSockets.Socket.LEFT_HAND;var viewer=Minecraft.getInstance();var view=cast.owner==viewer.getCameraEntity()&&viewer.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;if(!NativeSolarMcSockets.phaseHandBelongsToCast(cast.owner,view,socket,cast.id.cast(),141))return new NativeSolarRoutes.SocketSample(List.of(),fallback);var actual=NativeSolarMcSockets.phaseHandPose(cast.owner,view,socket,cast.space);if(actual.isEmpty())return new NativeSolarRoutes.SocketSample(List.of(),fallback);var local=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(r->r.name28()==name).findFirst().orElseThrow().local();return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(actual.get(),local)),null);}
        };}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        float[] motion(){var velocity=scope==1&&level.getEntity(projectileId)!=null?level.getEntity(projectileId).getDeltaMovement():scope==0?cast.owner.getDeltaMovement():Vec3.ZERO;var v=cast.space.vectorFromMc(velocity.scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
        NativeSolarObjectChannels.Snapshot channels(){var values=new LinkedHashMap<Integer,float[]>();values.put(0xE729F6E8,new float[]{cast.relationship(),cast.relationship(),cast.relationship(),cast.relationship()});
            float local=cast.owner==Minecraft.getInstance().player?1:0;values.put(0xDC44E70B,new float[]{local,local,local,local});
            if(scope==1){var profile=Objects.requireNonNull(NativeSuperGameplay.profile(375052471L));var entity=level.getEntity(projectileId);var release=cast.event(BladeBarrageFxPacket.RELEASE,ordinal);double speed=entity==null?profile.speed():entity.getDeltaMovement().length();float fraction=(float)Math.clamp(speed/profile.speed(),0,1);values.put(0x69420EF1,new float[]{fraction,fraction,fraction,fraction});}
            // Explicit MC phase bridge to the original mode6F0 getter port;
            // neither its original enum semantics nor native controller state is claimed.
            float active=cast.ended==null?1:0;values.put(0x8B399753,new float[]{active,active,active,active});
            if(flightInputs!=null)for(var e:flightInputs.current().entrySet())values.put(hex(e.getKey()),e.getValue());
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var e:values.entrySet())rows.add(new NativeSolarObjectChannels.Row(e.getKey(),bits(e.getValue())));return NativeSolarObjectChannels.writeOriginal(rows);}
        Map<String,float[]> channelMap(){var values=new LinkedHashMap<String,float[]>();for(var r:channels().rows())values.put(CHANNEL_HEX.toHexDigits(r.name()),new float[]{Float.intBitsToFloat(r.value().xBits()),Float.intBitsToFloat(r.value().yBits()),Float.intBitsToFloat(r.value().zBits()),Float.intBitsToFloat(r.value().wBits())});return values;}
        Map<String,float[]> overrideInputs(NativeSolarWorkClock.State clock){var values=channelMap();float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;NativeSolarMcFrameBindings.scalar(values,"44:0:float",age);NativeSolarMcFrameBindings.scalar(values,"44:1:float",1);return values;}
        @Override public float scalar(int key){return Float.intBitsToFloat(channels().query(key).orElseThrow(()->new IllegalStateException("Unprovided Blade group input "+Integer.toHexString(key))).xBits());}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        boolean sourceReady(NativeSolarWork4.Definition data){
            var actual=channels();
            for(var row:data.particles()){
                String particle=row.particleTag();
                // The original CPU declares its consumed ports. A missing
                // producer defers this Work; it never initializes that port0.
                for(int key:Objects.requireNonNull(CPU_CHANNELS.get(particle)))if(key!=0x3557489A&&actual.query(key).isEmpty())return false;
                for(int selector:row.selectors())if(poses(selector).isEmpty())return false;
            }
            return true;
        }
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==4){var data=cast.batch.sourceDefinition(sequence,work.index());if(!sourceReady(data)){pending.put(work.index(),new Pending(work,clock,elapsed));return;}var cb=callbacks.get(work.index());if(cb==null){var particleWork=cast.batch.createWork(data,clock,scene);particleWorks.put(work.index(),particleWork);cb=particleWork.callbacks();callbacks.put(work.index(),cb);}cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==23||work.kind()==33){var cb=callbacks.computeIfAbsent(work.index(),k->auxiliary.create(work,clock));cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==5&&sequence==ACTION)materials.put(work.index(),clock);
            else if(work.kind()==16&&sequence==ACTION&&work.index()==34)fanBorn=cast.simulationTime;
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==5)materials.remove(work.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==5)materials.remove(work.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){
            if(sequence==CONTACT&&scope==2&&(work.index()==0||work.index()==1)&&work.kind()==29){
                // The damage burst resolves between CONTACT and REMOVED. Work0
                // owns the related recipient response; Work1 only acknowledges damage.
                var contact=cast.event(BladeBarrageFxPacket.CONTACT,ordinal);
                var removed=cast.event(BladeBarrageFxPacket.REMOVED,ordinal);
                if(contact!=null&&removed!=null&&contact.projectile()==projectileId&&removed.projectile()==projectileId
                        &&born==contact.serverTick()/20.&&removed.serverTick()>=contact.serverTick()
                        &&cast.simulationTime+1e-8>=removed.serverTick()/20.){
                    if(work.index()==0&&!recipientsApplied){
                        recipientsApplied=true;
                        cast.hitRecipients(contact,removed);
                    }
                    clock.remainingTicks=0;
                }
            }
            var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);
        }
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
        @Override public void completed(){}
    }
    private static NativeSolarNamedGraph.Vec4 bits(float[] v){return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]));}
    private static long key(int a,int b){return Integer.toUnsignedLong(a)<<32|Integer.toUnsignedLong(b);}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeBladeBarrageFxPresentation(){}
}
