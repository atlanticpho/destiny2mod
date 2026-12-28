package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.ProximityKnifeLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Selected original knife sequences on the real paid carrier/attached lifetime.
 * Transport, source-unit conversion and explicitly named unknown-input policies
 * are MC adapters. No target response is an unconditional origin explosion. */
public final class NativeProximityKnifePresentation {
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Long,ProximityKnifeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=new LinkedHashMap<>();
    static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    static final double MC_TARGET_RESPONSE_WINDOW_SECONDS=5;
    public static boolean enabled(){return NativeProximityKnifeSourceAssetPins.RUNTIME_ADMITTED;}
    static Cast activeCast(NativeSolarGrenadeOwner.Identity id){return CASTS.get(id);}
    static List<Cast> activeCasts(){return List.copyOf(CASTS.values());}

    static void install(NativeSolarGrenadeFactory.Resources r)throws IOException{
        resources=r;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        for(var v:assets.parameter("proximity_knife_timeline").getAsJsonArray("sequences")){var s=v.getAsJsonObject();sequences.put(hex(s.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(s));}
        assets.installEmitters("proximity_knife_emitters","proximity_knife_geometry");
    }
    static void retireSources(){sequences.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    private static long packetKey(ProximityKnifeLifecyclePacket p){return Integer.toUnsignedLong(p.phase())<<32|Integer.toUnsignedLong(p.phase()==ProximityKnifeLifecyclePacket.REGION_TARGET?p.targetId():-1);}
    public static void receive(ProximityKnifeLifecyclePacket p){
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>ProximityKnifeLifecyclePacket.REGION_COMPLETED||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal()))return;
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;if(p.serverPublishedTick()<p.serverTick()||p.phase()==0&&!NativeSkillClientClock.bind(p.ownerId(),p.castIdentity(),p.serverTick(),p.serverPublishedTick(),NativeProximityKnifePresentation.class,()->PACKETS.containsKey(id)))return;
        admit(p);
    }
    private static void admit(ProximityKnifeLifecyclePacket p){
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(level==null||TOMBSTONES.containsKey(id))return;
        if(!PACKETS.containsKey(id)&&PACKETS.size()>=256)retire(PACKETS.keySet().iterator().next(),"capacity");
        var map=PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>());long key=packetKey(p);var old=map.get(key);if(old!=null&&old.serverTick()>=p.serverTick())return;map.put(key,p);
        if(p.phase()==ProximityKnifeLifecyclePacket.STOP||p.phase()==ProximityKnifeLifecyclePacket.CAST_END&&!p.released())retire(id,"transport_phase_"+p.phase());
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);if(level!=null)TOMBSTONES.put(id,level.getGameTime()+1240);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();
        if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();
        for(var row:List.copyOf(PACKETS.entrySet())){var existing=CASTS.get(row.getKey());if(existing!=null&&(!existing.owner.isAlive()||existing.owner.isRemoved()||existing.owner.level()!=level)){retire(row.getKey(),"owner_removed");continue;}var start=row.getValue().values().stream().filter(p->p.phase()==0).findFirst().orElse(null);if(start==null){
            if(row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"orphan_deadline");
            continue;
        }var clockFrame=NativeSkillClientClock.frame(row.getKey().owner(),row.getKey().cast(),partial);double now=clockFrame.serverSeconds();var owner=level.getEntity(row.getKey().owner());if(owner==null){
            if(row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"owner_deadline");
            continue;
        }
            long deadline=row.getValue().values().stream().mapToLong(ProximityKnifeLifecyclePacket::deadline).max().orElse(start.deadline());
            if(!owner.isAlive()||owner.isRemoved()||now>deadline/20.+4){retire(row.getKey(),!owner.isAlive()||owner.isRemoved()?"owner_removed":"MC_tail_watchdog");continue;}
            var c=CASTS.computeIfAbsent(row.getKey(),k->new Cast(k,owner,start));c.clockFrame=clockFrame;c.synchronize(row.getValue());c.advance(now);if(c.sourceDrained())retire(row.getKey(),"source_tail_retired");
        }return List.copyOf(CASTS.values());
    }
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;
        final NativeProximityKnifeParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
        final List<Phase> phases=new ArrayList<>();final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final ProximityKnifeLifecyclePacket accepted;ProximityKnifeLifecyclePacket release,contact,trigger,detonation;NativeSkillClientClock.FrameTime clockFrame;double simulationTime;int nextActor=1;boolean naturalEnd;
        final Set<Long> received=new HashSet<>();final PriorityQueue<ProximityKnifeLifecyclePacket> pendingEvents=new PriorityQueue<>(Comparator.comparingLong(ProximityKnifeLifecyclePacket::serverTick).thenComparingInt(ProximityKnifeLifecyclePacket::phase));
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,ProximityKnifeLifecyclePacket start){this.id=id;this.owner=owner;accepted=start;space=new NativeSolarMcSpace(start.position(),SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));batch=new NativeProximityKnifeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=start.serverTick()/20.;registry.publish(0,1,0,-1,0,null);add(0x80C33BCE,0,simulationTime,-1);}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        ProximityKnifeLifecyclePacket event(int phase){return PACKETS.getOrDefault(id,Map.of()).values().stream().filter(p->p.phase()==phase).findFirst().orElse(null);}
        int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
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
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public float frameDeltaSeconds(float shared){return Objects.requireNonNull(clockFrame).deltaSeconds();}
        @Override public double frameSeconds(double shared){return Objects.requireNonNull(clockFrame).serverSeconds();}
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void synchronize(Map<Long,ProximityKnifeLifecyclePacket> map){
            for(var p:map.values())if(received.add(packetKey(p)))pendingEvents.add(p);
        }
        void dueEvents(){
            while(!pendingEvents.isEmpty()&&pendingEvents.peek().serverTick()/20.<=simulationTime+1e-8){var p=pendingEvents.remove();
                if(p.phase()==3)contact=p;else if(p.phase()==5)trigger=p;else if(p.phase()==6)detonation=p;
                switch(p.phase()){
                    case 1->{release=p;add(0x80C3E532,1,p.serverTick()/20.,-1);}
                    case 2->{for(var phase:phases)if(phase.scope==0)phase.stop();}
                    case 6->{naturalEnd=true;for(var phase:phases)if(phase.scope<=1)phase.stop();add(0x80C3E53D,2,p.serverTick()/20.,-1);}
                    case 8->{
                        // Native3F31 selector144 has independent relation/bit7 and
                        // authority gates. The server packet admits only ordinary
                        // hostile Living recipients under the explicit MC bridge.
                        // No MC recipient means no related child at the origin.
                        var target=level.getEntity(p.targetId());if(target!=null&&target!=owner&&!target.isAlliedTo(owner)){add(0x80A5B717,3,p.serverTick()/20.,p.targetId());add(0x80A5B715,3,p.serverTick()/20.,p.targetId());}
                    }
                    default->{}
                }
            }
        }
        void add(int sequence,int scope,double born,int target){
            if(!sequences.containsKey(sequence))throw new IllegalStateException("Selected Proximity child sequence missing");
            var phase=new Phase(this,sequence,scope,born,nextActor++,target);phases.add(phase);
            // A real packet can arrive after this cast already advanced. Keep
            // the current source clock and current legal pose; start the source
            // owner at its actual elapsed age, never replay a historical pose.
            double before=simulationTime;phase.previousAge=Math.max(0,simulationTime-born);
            phase.startElapsedSeconds=(float)phase.previousAge;phase.timeline.start(phase.startElapsedSeconds);

        }
        void close(){for(var p:phases)p.stop();batch.clearMcWorld();phases.clear();}
        boolean sourceDrained(){return naturalEnd&&batch.empty()&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released());}
        void advance(double now){int limit=2400;dueEvents();while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;dueEvents();for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}}batch.expireStoppedTails(sourceNow());}
        float relationship(){var p=Minecraft.getInstance().player;return p==null?2:p==owner||p.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=NativeSolarParticleCpu.namedRows(channels);float time=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){if(poses.isEmpty())return new NativeSolarSourceInputs.Bounds(0,0,0,0);var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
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
        final Cast cast;final int sequence,scope,actorId,targetId;final double born;
        final NativeThermiteSourceTimeline timeline;final NativeProximityKnifeParticleScene scene;final NativeProximityKnifeAuxiliary auxiliary;
        final NativeSolarRoutes routes;final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        NativeSolarWork33.Pose ownerPose;NativeSolarWorkClock.State materialClock;boolean materialActive,stopped;int revision;double previousAge;float startElapsedSeconds;
        Vec3 lastPoint,lastDirection,anchorOffset,anchorNormal;float anchorYaw;
        private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
        private final Map<Integer,Pending> pending=new LinkedHashMap<>();
        Phase(Cast c,int seq,int scope,double born,int actor,int target){cast=c;sequence=seq;this.scope=scope;this.born=born;actorId=actor;targetId=target;scene=new NativeProximityKnifeParticleScene(this,c.batch);auxiliary=new NativeProximityKnifeAuxiliary(this);c.registry.publish(actor,actor+1L,0,0,0,null);
            routes=new NativeSolarRoutes(NativeProximityKnifeRouteSources.require(seq),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return NativeProximityKnifeSockets.bind(Phase.this,name,selector);}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math());timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(seq)),actor,this);}
        void advance(){if(stopped)return;double age=Math.max(0,cast.simulationTime-born);if(scope==3&&age>=MC_TARGET_RESPONSE_WINDOW_SECONDS){stop();return;}if(age<=previousAge)return;previousAge=age;if(!mcPose().isEmpty())for(var p:List.copyOf(pending.values())){pending.remove(p.work.index());start(p.work,p.clock,p.elapsed);}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        List<NativeSolarWork33.Pose> poses(int selector){var p=mcPose();if(p.isEmpty())return p;ownerPose=p.getFirst();revision++;return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        List<NativeSolarWork33.Pose> mcPose(){
            if(scope==0)return NativeProximityKnifeSockets.hand(this).map(List::of).orElse(List.of());
            if(cast.release==null)return List.of();Vec3 point,direction;
            if(scope==3){var target=level.getEntity(targetId);if(target!=null){point=target.position();direction=target.getLookAngle();lastPoint=point;lastDirection=direction;}else if(lastPoint!=null){point=lastPoint;direction=lastDirection;}else return List.of();}
            else if(cast.contact!=null&&cast.simulationTime>=cast.contact.serverTick()/20.){var packet=cast.contact;point=packet.position();direction=packet.normal().lengthSqr()>1e-8?packet.normal():packet.direction();var anchor=level.getEntity(packet.anchorId());if(anchor!=null){if(anchorOffset==null){anchorOffset=point.subtract(anchor.position());anchorNormal=direction;anchorYaw=anchor.getYRot();}float angle=(float)Math.toRadians(anchorYaw-anchor.getYRot());point=anchor.position().add(anchorOffset.yRot(angle));direction=anchorNormal.yRot(angle);}lastPoint=point;lastDirection=direction;}
            else{var entity=level.getEntity(cast.release.projectileId());if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==ProximityKnifeLifecyclePacket.INVENTORY_HASH){point=g.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));direction=g.getDeltaMovement().lengthSqr()>1e-8?g.getDeltaMovement().normalize():g.launchDirection();lastPoint=point;lastDirection=direction;}else{point=lastPoint!=null?lastPoint:cast.release.position();direction=lastDirection!=null?lastDirection:cast.release.direction();}}
            var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1));
        }
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        float[] motion(){if(cast.contact==null&&cast.release!=null){var entity=level.getEntity(cast.release.projectileId());if(entity instanceof GuardianSkillProjectileEntity){var v=cast.space.vectorFromMc(entity.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}}return new float[4];}
        java.util.Map<Integer,Float> scalarValues(){var values=new LinkedHashMap<Integer,Float>();values.put(0xE729F6E8,cast.relationship());values.put(0x44D95B59,1f);values.put(0x9E20CC5F,0f);values.put(0x0C697E26,0f);values.put(0x689896E4,0f);values.put(0x24565B70,0f);
            //69420EF1 is BDAF80's clamped target-vector length/190 (or198),
            //not a planted boolean. MC supplies actual carrier speed/max speed;
            //the native denominator writer is still an independent unknown.
            var entity=cast.release==null?null:level.getEntity(cast.release.projectileId());float motion=cast.contact!=null&&cast.simulationTime>=cast.contact.serverTick()/20.?0:entity==null?0:(float)Math.clamp(entity.getDeltaMovement().length()/1.4,0,1);values.put(0x69420EF1,motion);
            values.put(0xC4173DA8,cast.trigger==null||cast.simulationTime<cast.trigger.serverTick()/20.?0:(float)Math.clamp((cast.simulationTime-cast.trigger.serverTick()/20.)/.4,0,1));
            values.putAll(NativeProximityKnifeInputs.values(this));return values;}
        NativeSolarObjectChannels.Snapshot channels(){var values=scalarValues();var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var e:values.entrySet()){int bits=Float.floatToRawIntBits(e.getValue());rows.add(new NativeSolarObjectChannels.Row(e.getKey(),new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits)));}return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return scalarValues().getOrDefault(key,0f);}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){

            if(w.kind()==4){if(mcPose().isEmpty()){pending.put(w.index(),new Pending(w,clock,elapsed));return;}var cb=callbacks.get(w.index());if(cb==null){var definition=cast.batch.sourceDefinition(sequence,w.index());cb=cast.batch.createWork(definition,clock,scene).callbacks();callbacks.put(w.index(),cb);}cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==23||w.kind()==33||w.kind()==39){var cb=callbacks.computeIfAbsent(w.index(),k->auxiliary.create(w,clock));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==5){materialActive=true;materialClock=clock;}
            // Work29 damage runs once on the authoritative server. Source
            // audio/feedback have no fabricated visual stand-in here.
        }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){pending.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){pending.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){
            if(sequence==0x80C3E53D&&(w.index()==0||w.index()==1)&&w.kind()==29){
                // Only these two source flags10 Works await server-owned region
                // completion. Work0 owns the MC Living recipient interface;
                // Work1's native kind40000/C3A589 domain remains unmapped and
                // has no host recipients under that explicit policy. The ACK
                // completes this operation without enabling either predicate,
                // changing source flags, or truncating any particle/target tail.
                var done=cast.event(ProximityKnifeLifecyclePacket.REGION_COMPLETED);
                if(done!=null&&cast.detonation!=null&&done.serverTick()==cast.detonation.serverTick()
                        &&born==cast.detonation.serverTick()/20.&&cast.simulationTime>=done.serverTick()/20.)s.remainingTicks=0;
            }
            var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);
        }
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean visible){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,visible);}
        @Override public void completed(){}
    }
    private static long key(int seq,int work){return Integer.toUnsignedLong(seq)<<32|Integer.toUnsignedLong(work);}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeProximityKnifePresentation(){}
}
