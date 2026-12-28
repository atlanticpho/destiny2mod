package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.ThrowingHammerLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Exact Throwing Hammer entity sequences on one paid MC projectile lifetime.
 * MC transport/collision/energy parameters remain explicitly independent. */
public final class NativeThrowingHammerPresentation {
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,ThrowingHammerLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=new LinkedHashMap<>();
    static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    public static boolean enabled(){return NativeThrowingHammerSourceAssetPins.RUNTIME_ADMITTED;}

    static Cast heldSourceCast(int owner,long identity){
        var cast=CASTS.get(new NativeSolarGrenadeOwner.Identity(owner,identity));
        return cast!=null&&cast.release==null&&!cast.naturalEnd?cast:null;
    }

    static void install(NativeSolarGrenadeFactory.Resources r)throws IOException{
        resources=r;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        NativeThrowingHammerInputs.install(assets);NativeThrowingHammerSockets.install(assets);
        for(var v:assets.parameter("throwing_hammer_timeline").getAsJsonArray("sequences")){var s=v.getAsJsonObject();sequences.put(hex(s.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(s));}
        assets.installEmitters("throwing_hammer_emitters","throwing_hammer_geometry");
    }
    static void retireSources(){sequences.clear();NativeThrowingHammerSockets.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}
        if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(ThrowingHammerLifecyclePacket p){
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>9||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal()))return;
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;
        if(!PACKETS.containsKey(id)&&PACKETS.size()>=256)retire(PACKETS.keySet().iterator().next());
        var m=PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>());var old=m.get(p.phase());if(old!=null&&old.serverTick()>=p.serverTick())return;m.put(p.phase(),p);
        if(p.phase()==ThrowingHammerLifecyclePacket.STOP||p.phase()==ThrowingHammerLifecyclePacket.RECOVERED||p.phase()==ThrowingHammerLifecyclePacket.CAST_END&&!p.released())retire(id,"transport_phase_"+p.phase());
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id){retire(id,"capacity");}
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);if(level!=null)TOMBSTONES.put(id,level.getGameTime()+1240);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();
        if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();double now=(level.getGameTime()+partial)/20.;
        for(var row:List.copyOf(PACKETS.entrySet())){var start=row.getValue().get(0);
            long deadline=0;
            for(var packet:row.getValue().values())deadline=Math.max(deadline,packet.deadline());
            if(now>deadline/20.+2){retire(row.getKey(),"source_tail_watchdog");continue;}
            if(start==null)continue;
            var existing=CASTS.get(row.getKey());if(existing!=null&&(existing.owner.isRemoved()||!existing.owner.isAlive()||existing.owner.level()!=level)){retire(row.getKey(),"owner_removed");continue;}var owner=level.getEntity(row.getKey().owner());if(owner==null)continue;
            if(!owner.isAlive()||owner.isRemoved()){retire(row.getKey(),"owner_removed");continue;}
            var c=CASTS.computeIfAbsent(row.getKey(),k->new Cast(k,owner,start));c.synchronize(row.getValue());c.advance(now);
            if(c.sourceDrained())retire(row.getKey(),"source_tail_retired");
        }
        return List.copyOf(CASTS.values());
    }
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;
        final NativeThrowingHammerParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
        final List<Phase> phases=new ArrayList<>();final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final ThrowingHammerLifecyclePacket accepted;
        final NativeThrowingHammerInputs.Policy policy=new NativeThrowingHammerInputs.Policy(NativeThrowingHammerInputs.Intensity.UNMODIFIED,NativeThrowingHammerInputs.MarkerGate.REMAIN_WHILE_AVAILABLE,NativeThrowingHammerInputs.TerminalOffset.NORMALIZED_BURST_AGE,NativeThrowingHammerInputs.ModelHeat.REST_AGE_NORMALIZED);
        ThrowingHammerLifecyclePacket release,contact;double simulationTime;int nextActor=1;boolean naturalEnd;
        final Set<Integer> received=new HashSet<>();
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,ThrowingHammerLifecyclePacket start){this.id=id;this.owner=owner;accepted=start;
            space=new NativeSolarMcSpace(start.position(),SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeThrowingHammerParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=start.serverTick()/20.;registry.publish(0,1,0,-1,0,null);
            add(0x80D91C60,0,simulationTime);}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        ThrowingHammerLifecyclePacket event(int phase){return PACKETS.getOrDefault(id,Map.of()).get(phase);}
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
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void synchronize(Map<Integer,ThrowingHammerLifecyclePacket> m){
            // Store actual timestamps before seeking; a late replay must not
            // make a later contact true at the original release instant.
            if(contact==null&&m.containsKey(2))contact=m.get(2);
            if(release==null&&m.containsKey(1)){release=m.get(1);for(var p:phases)if(p.scope==0)p.stop();add(0x80C34281,1,release.serverTick()/20.);add(0x80C34286,1,release.serverTick()/20.);}
            if(m.containsKey(3)&&received.add(3))for(var p:phases)if(p.scope==0)p.stop();
            if(contact!=null&&received.add(2))add(0x80C3429C,2,contact.serverTick()/20.);
            if(m.containsKey(6)&&received.add(6))add(0x80D91881,3,m.get(6).serverTick()/20.);
            if(m.containsKey(7)&&received.add(7))add(0x80C34299,4,m.get(7).serverTick()/20.);
            if(m.containsKey(9)&&received.add(9)){naturalEnd=true;
                // Actual MC carrier termination also ends the related marker
                // head. Its constant active-state gate is not a fabricated
                // live parent producer; every emitted CPU tail remains owned.
                for(var p:phases)if(p.scope<=3)p.stop();}
        }
        void add(int seq,int scope,double born){if(!sequences.containsKey(seq))throw new IllegalStateException("Selected Hammer child sequence missing");
            var p=new Phase(this,seq,scope,born,nextActor++);phases.add(p);double previous=simulationTime;simulationTime=born;try{p.timeline.start(0);}finally{simulationTime=previous;}}
        void close(){for(var p:phases)p.stop();batch.clearMcWorld();phases.clear();}
        boolean sourceDrained(){return naturalEnd&&batch.empty()&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released());}
        void advance(double now){int limit=2400;while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;for(int i=0,count=phases.size();i<count;i++)phases.get(i).advance();}batch.expireStoppedTails(sourceNow());}
        float relationship(){var p=Minecraft.getInstance().player;return p==null?2:p==owner||p.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=NativeSolarParticleCpu.namedRows(channels);
                float s=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,s,1,s),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){if(poses.isEmpty())return new NativeSolarSourceInputs.Bounds(0,0,0,0);var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int a,int b){return (a&b&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host {
        final Cast cast;final int sequence,scope,actorId;final double born;
        final NativeThermiteSourceTimeline timeline;final NativeThrowingHammerParticleScene scene;final NativeThrowingHammerAuxiliary auxiliary;
        final NativeSolarRoutes routes;final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        NativeSolarWork33.Pose ownerPose;NativeSolarWorkClock.State materialClock;boolean materialActive,stopped;int revision;double previousAge;Vec3 lastPoint,lastDirection;
        private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
        private final Map<Integer,Pending> pending=new LinkedHashMap<>();
        Phase(Cast c,int seq,int scope,double born,int actor){cast=c;sequence=seq;this.scope=scope;this.born=born;actorId=actor;
            scene=new NativeThrowingHammerParticleScene(this,c.batch);auxiliary=new NativeThrowingHammerAuxiliary(this);c.registry.publish(actor,actor+1L,0,0,0,null);
            routes=new NativeSolarRoutes(NativeThrowingHammerRouteSources.require(seq),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return NativeThrowingHammerSockets.bind(Phase.this,name,selector);}
                @Override public float[] actorAttachmentPosition(){return null;}
                @Override public NativeSolarWork33.Pose sceneInterfacePose(int mode){
                    if(mode!=0)throw new IllegalStateException("Unselected scene-interface mode1 mutable position bridge");
                    var camera=Minecraft.getInstance().gameRenderer.getMainCamera();var q=camera.rotation();var p=cast.space.positionFromMc(camera.getPosition());
                    return new NativeSolarWork33.Pose(q.x,-q.z,q.y,q.w, (float)p.x,(float)p.y,(float)p.z,1);
                }
            },resources.math());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(seq)),actor,this);}
        void advance(){if(stopped)return;double age=Math.max(0,cast.simulationTime-born);if(age<=previousAge)return;previousAge=age;
            if(!mcPose().isEmpty())for(var p:List.copyOf(pending.values())){pending.remove(p.work.index());start(p.work,p.clock,p.elapsed);}
            timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        List<NativeSolarWork33.Pose> poses(int selector){var p=mcPose();if(p.isEmpty())return p;ownerPose=p.getFirst();revision++;
            return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        List<NativeSolarWork33.Pose> mcPose(){
            if(scope==0)return NativeThrowingHammerSockets.hand(this).map(List::of).orElse(List.of());
            if(cast.release==null)return List.of();var entity=level.getEntity(cast.release.projectileId());Vec3 point,direction;
            // Contact particles remain at the real first impact. The pickup
            // marker belongs to the moving carrier; terminal effects belong
            // to the later authoritative terminal event, not that old wall.
            var terminal=scope==4?cast.event(ThrowingHammerLifecyclePacket.TERMINAL_BURST):null;
            if(scope==2&&cast.contact!=null){point=cast.contact.position();direction=cast.contact.direction();}
            else if(terminal!=null){point=terminal.position();direction=terminal.direction();}
            else if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==ThrowingHammerLifecyclePacket.INVENTORY_HASH){point=g.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));direction=g.getDeltaMovement().lengthSqr()>1e-8?g.getDeltaMovement().normalize():g.getLookAngle();lastPoint=point;lastDirection=direction;}
            else {point=lastPoint!=null?lastPoint:cast.contact!=null?cast.contact.position():cast.release.position();direction=lastDirection!=null?lastDirection:cast.release.direction();}
            var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);
            return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1));}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        float[] motion(){if(scope==0){var v=cast.space.vectorFromMc(cast.owner.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}if(cast.release!=null){var e=level.getEntity(cast.release.projectileId());if(e instanceof GuardianSkillProjectileEntity){var v=cast.space.vectorFromMc(e.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}}return new float[4];}
        java.util.Map<Integer,Float> scalarValues(){var values=new LinkedHashMap<Integer,Float>();values.put(0xE729F6E8,cast.relationship());
            // Actual2DCC21 is the contact accumulator, not a planted boolean.
            values.put(0x3FCE5733,cast.contact==null||cast.simulationTime<cast.contact.serverTick()/20.?0f:1f);
            // Additional source inputs are installed by the selected policy;
            // this declaration is deliberately not a generic zero provider.
            values.putAll(NativeThrowingHammerInputs.values(this));return values;}
        NativeSolarObjectChannels.Snapshot channels(){var values=scalarValues();
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var e:values.entrySet()){int bits=Float.floatToRawIntBits(e.getValue());rows.add(new NativeSolarObjectChannels.Row(e.getKey(),new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits)));}
            return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return scalarValues().getOrDefault(key,0f);}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){
            if(w.kind()==4){if(mcPose().isEmpty()){pending.put(w.index(),new Pending(w,clock,elapsed));return;}var cb=callbacks.get(w.index());if(cb==null){
                var def=cast.batch.sourceDefinition(sequence,w.index());
                cb=cast.batch.createWork(def,clock,scene).callbacks();callbacks.put(w.index(),cb);}cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==23||w.kind()==33||w.kind()==39){var cb=callbacks.computeIfAbsent(w.index(),k->auxiliary.create(w,clock));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==5){materialActive=true;materialClock=clock;}
            else NativeThrowingHammerInputs.workStarted(this,w,clock);
        }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){pending.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){pending.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){
            if(sequence==0x80C34299&&w.index()==7&&w.kind()==29){
                // This original Work29 has flags10 and therefore an indefinite
                // clock. MC owns its business operation on the server; its real
                // same-cast phase8 packet completes this client work after the
                // actual event tick. This is an explicit MC completion bridge,
                // not a recovered native asynchronous query/end implementation.
                var done=cast.event(ThrowingHammerLifecyclePacket.TERMINAL_DAMAGE);
                if(done!=null&&cast.simulationTime>=done.serverTick()/20.)s.remainingTicks=0;
            }
            var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);
        }
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean h){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,h);}
        @Override public void completed(){}
    }
    private static long key(int seq,int work){return Integer.toUnsignedLong(seq)<<32|Integer.toUnsignedLong(work);}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeThrowingHammerPresentation(){}
}
