package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.network.ThermiteGrenadeLifecyclePacket;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.client.render.NativeThermiteParticleScene.EmitterRow;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** One real MC Thermite cast. Source particle arithmetic and Work clocks are
 * retained; MC owns sockets, ground following, combat and environmental inputs.
 * The MC choices below are not assertions about unknown Destiny host fields. */
public final class NativeThermiteGrenadePresentation {
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,ThermiteGrenadeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=Map.of();
    private static Map<Long,EmitterRow[]> emitters=Map.of();
    static boolean enabled(){return NativeThermiteSourceAssetPins.RUNTIME_ADMITTED;}

    record Prepared(Map<Integer,NativeThermiteSourceTimeline.Plan> timelines,Map<Long,EmitterRow[]> particles){}
    static void install(NativeSolarGrenadeFactory.Resources value){
        clear();
        resources=value;
        if(!enabled())return;
        var prepared=value.assets().thermite;
        sequences=prepared.timelines();
        emitters=prepared.particles();
    }
    static Prepared prepare(NativeSolarSourceAssets assets,com.google.gson.JsonObject timeline,
                            List<NativeSolarWork4.Definition> definitions)throws IOException {
        var s=new LinkedHashMap<Integer,NativeThermiteSourceTimeline.Plan>();
        for(var row:timeline.getAsJsonArray("sequences")) {
            var item=row.getAsJsonObject();s.put(hex(item.get("sequence").getAsString()),NativeThermiteSourceTimeline.thermitePlan(item));
        }
        var e=new LinkedHashMap<Long,EmitterRow[]>();
        for(var item:definitions) {
            var particles=item.particles();
            var rows=new EmitterRow[particles.size()];
            for(var p:particles)rows[p.ordinal()]=NativeThermiteParticleScene.prepareEmitter(assets,hex(p.particleTag()),p.selectors());
            e.put(key(item.sequence(),item.workIndex()),rows);
        }
        return new Prepared(Map.copyOf(s),Map.copyOf(e));
    }
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=null;resources=null;sequences=Map.of();emitters=Map.of();}
    private static void sync() {
        var actual=Minecraft.getInstance().level;
        if(level!=actual){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}
        if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());
    }
    public static void receive(ThermiteGrenadeLifecyclePacket p) {
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>5
            ||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal())
            ||!Float.isFinite(p.radius())||p.radius()<0||p.radius()>64)return;
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;
        if(!PACKETS.containsKey(id)&&PACKETS.size()>=256){var oldest=PACKETS.keySet().iterator().next();retire(oldest);}
        var phases=PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>());var old=phases.get(p.phase());
        if(old!=null&&old.serverTick()>=p.serverTick())return;
        phases.put(p.phase(),p);
        if(p.phase()==4)retire(id);
        else if(p.phase()==5) {
            var cast=CASTS.get(id);if(cast!=null)cast.finish();else retire(id);
        } else if(p.phase()==3&&!p.released())retire(id);
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id) {
        retire(id,"terminal_packet");
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason) {
        var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);

        if(level!=null){TOMBSTONES.put(id,level.getGameTime()+1240);if(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    }
    static List<Cast> liveCasts(float partial) {
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();
        if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();
        double now=(level.getGameTime()+partial)/20.0;
        for(var row:List.copyOf(PACKETS.entrySet())) {
            var id=row.getKey();var packets=row.getValue();var start=packets.get(0);
            if(start==null){
                long last=0;
                for(var p:packets.values())last=Math.max(last,p.deadline());
                if(now>last/20.0)retire(id,"missing_start");
                continue;
            }
            if(now>start.deadline()/20.0+15){retire(id,"scope_timeout");continue;}
            Entity owner=level.getEntity(id.owner());
            if(owner==null){if(CASTS.containsKey(id))retire(id,"owner_removed");continue;}
            if(!owner.isAlive()||owner.isRemoved()){retire(id,"owner_invalid");continue;}
            var c=CASTS.computeIfAbsent(id,k->new Cast(id,owner,start));c.synchronize(packets,now);c.advance(now);
            if(c.finished&&!c.batch.hasPublished()&&c.projections.isEmpty()&&c.phases.stream().allMatch(p->p.audio.idle()))retire(id,"source_tail_retired");
        }
        return List.copyOf(CASTS.values());
    }
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;
        final NativeThermiteParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
        final List<Phase> phases=new ArrayList<>();final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final Set<Integer> waveModelsSubmitted=new HashSet<>();
        final List<NativeThermiteGroundProjection.Stamp> projections=new ArrayList<>();
        int projectionBirths,projectionDraws;
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final ThermiteGrenadeLifecyclePacket accepted;
        ThermiteGrenadeLifecyclePacket release,field;boolean castDone,finished;double simulationTime,finishTime;
        int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,ThermiteGrenadeLifecyclePacket accepted) {
            this.id=id;this.owner=owner;this.accepted=accepted;
            space=new NativeSolarMcSpace(accepted.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeThermiteParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            simulationTime=accepted.serverTick()/20.0;
            registry.publish(0,1,0,-1,0,null); //Actual external MC owner; local identity only.
        }
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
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
        EmitterRow[] emitter(int sequence,int index){return Objects.requireNonNull(emitters.get(key(sequence,index)),"Actual Thermite Work4 is absent");}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        NativeSolarMcSpace space(){return space;}
        void synchronize(Map<Integer,ThermiteGrenadeLifecyclePacket> packets,double now) {
            if(finished)return;
            if(phases.isEmpty()&&!packets.containsKey(1)&&!packets.containsKey(3)) {
                add(0x80C39452,0,accepted.serverTick()/20.0);add(0x80C39453,0,accepted.serverTick()/20.0);
            }
            if(release==null&&packets.containsKey(1)) {
                release=packets.get(1);stop(0);castDone=true;
                if(!packets.containsKey(2))add(0x80C39472,1,release.serverTick()/20.0);
            }
            if(field==null&&packets.containsKey(2)) {
                field=packets.get(2);stop(1);add(0x80C394D3,2,field.serverTick()/20.0);
            }
            if(packets.containsKey(3)){stop(0);castDone=true;}
            if(field!=null&&now>=field.deadline()/20.0)finish();
            if(field==null&&release!=null&&now>release.deadline()/20.0)finish();
        }
        void add(int sequence,int scope,double born) {var p=new Phase(this,sequence,scope,born,nextActor++);phases.add(p);p.timeline.start(0);}
        void visualExit(Phase wave) {
            sourceEvent(wave,0x80C394E2,4);
        }
        void sourceEvent(Phase wave,int sequence,int scope) {
            var pose=wave.mcOwnerPoses().getFirst();
            var up=NativeSolarSpawnTransform.axes(pose.rotation()).perpendicular();
            var position=pose.positionScale();
            for(int i=0;i<3;i++)position[i]+=up[i]*(float)com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.EXIT_UP_OFFSET;
            var sourcePose=new NativeSolarWork33.Pose(NativeSolarSpawnTransform.spatialEventRotation(pose.rotation(),resources.math()),position);
            var p=new Phase(this,sequence,scope,simulationTime,nextActor++,sourcePose);phases.add(p);p.timeline.start(0);
        }
        void stop(int scope){for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);if(p.scope==scope)p.stop();}}
        void finish(){if(finished)return;finished=true;finishTime=simulationTime;for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.stop();}
            }
        void close(){for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.stop();p.audio.close();}batch.clearMcWorld();phases.clear();projections.clear();}
        void advance(double now) {
            //Fixed MC presentation substeps keep source ordering independent of
            //frame rate. This is a MOD clock policy, not an extracted engine rate.
            int limit=1200;
            while(simulationTime+1.0/60<=now&&limit-->0) {
                simulationTime+=1.0/60;
                for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance(simulationTime);}
            }
            batch.expireStoppedTails(sourceNow());
            projections.removeIf(p->simulationTime-p.born()>=p.duration());
        }
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==owner||viewer!=null&&viewer.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt) {
                var named=cpu.namedInputs(channels);
                float seconds=(level.getGameTime()+Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))/20f;
                return new NativeSolarParticleCpu.Inputs(Map.of(0,seconds,1,seconds),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses) {
                if(poses.isEmpty())return new NativeSolarSourceInputs.Bounds(0,0,0,0);
                float[] p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);
            }
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return owner==Minecraft.getInstance().player&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int a,int b){return (a&b&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host {
        final NativeSolarGrenadeAudio audio;final Cast cast;final int sequence,scope,actorId;final double born;
        final NativeThermiteSourceTimeline timeline;final NativeThermiteParticleScene scene;
        final NativeThermiteAuxiliary auxiliary;
        final NativeSolarRoutes sourceRoutes;
        final NativeSolarWork33.Pose fixedSourcePose;
        NativeSolarWork33.Pose routeOwnerPose;int routeRevision;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> particles=new LinkedHashMap<>();
        boolean stopped,visualExitCreated;int surfaceEventIndex;Vec3 wavePoint,lastProjectilePoint,lastProjectileDirection;double previousAge,waveDistance;
        Phase(Cast cast,int sequence,int scope,double born,int actorId) {
            this(cast,sequence,scope,born,actorId,null);
        }
        Phase(Cast cast,int sequence,int scope,double born,int actorId,NativeSolarWork33.Pose fixedSourcePose) {
            this.cast=cast;this.sequence=sequence;this.scope=scope;this.born=born;this.actorId=actorId;
            this.fixedSourcePose=fixedSourcePose;
            audio=new NativeSolarGrenadeAudio(cast.owner,cast.id.cast(),3969294337L,sequence,actorId,()->{var poses=poses(0);if(poses.isEmpty())return null;var point=poses.getFirst().positionScale();return cast.space.positionToMc(new Vec3(point[0],point[1],point[2]));},key->scalar(key));
            scene=new NativeThermiteParticleScene(this,cast.batch);
            auxiliary=new NativeThermiteAuxiliary(this);cast.registry.publish(actorId,actorId+1L,0,0,0,null);
            //World/projectile groups contain owner, identity, attachment and
            //kind11 axis routes. Their numeric selectors must not collapse to
            //the owner's pose. Cast socket routes still use the explicit MC
            //wrist adapter until their named skeleton binding is established.
            sourceRoutes=scope==0?null:new NativeSolarRoutes(NativeThermiteRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(routeOwnerPose);}
                @Override public int entityPoseRevision48(){return routeRevision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){throw new IllegalStateException("Unexpected world-phase skeletal route");}
                @Override public float[] actorAttachmentPosition(){return null;} //Actual MC phase has no attachment actor.
            },resources.math());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(sequence)),actorId,this);
            if(scope==3)wavePoint=cast.field.position().add(cast.field.normal().scale(com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.VISUAL_CLEARANCE));
        }
        void advance(double now) {
            audio.frame(1f/60);
            double age=Math.max(0,now-born);if(stopped||age<=previousAge)return;
            if(scope==3) {
                //Selected source2D53 uses constant sampled speed and a distance
                //limit. MC owns terrain collision and the player-relative mapping.
                if(age>com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.MAX_AGE){exit();stop();return;}
                var next=com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.step(level,cast.owner,wavePoint,cast.field.direction(),age-previousAge);
                if(next==null){exit();stop();return;}wavePoint=next;
                waveDistance+=com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.SOURCE_SPEED*(age-previousAge);
                var thresholds=com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.SURFACE_DISTANCES;
                while(surfaceEventIndex<thresholds.length&&waveDistance>=thresholds[surfaceEventIndex]) {
                    surfaceEventIndex++;cast.sourceEvent(this,0x80C394E9,5);
                }
                if(waveDistance>=com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.EXIT_DISTANCE)exit();
            }
            previousAge=age;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        }
        void stop(){if(stopped)return;stopped=true;timeline.stop();}
        private void exit(){if(visualExitCreated)return;visualExitCreated=true;cast.visualExit(this);}
        List<NativeSolarWork33.Pose> poses(int originalSelector) {
            var owner=mcOwnerPoses();if(owner.isEmpty()||sourceRoutes==null)return owner;
            routeOwnerPose=owner.getFirst();routeRevision++;
            return sourceRoutes.refreshed(originalSelector,0,25).stream()
                .filter(row->(row.flags0()&1)!=0).map(row->Objects.requireNonNull(row.pose())).toList();
        }
        private List<NativeSolarWork33.Pose> mcOwnerPoses() {
            if(fixedSourcePose!=null)return List.of(fixedSourcePose);
            Vec3 point;Vec3 direction=cast.accepted.direction();
            if(scope==3){point=wavePoint;direction=cast.field.direction();}
            //Actual2AA1 definition231=0 preserves the collision frame. MC uses
            //its projectile heading here; the source kind11 route authors the
            //separate upright eruption frame. A surface normal is not heading.
            else if(scope==2){point=cast.field.position().add(cast.field.normal().scale(com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.VISUAL_CLEARANCE));direction=cast.field.direction();}
            else if(scope==1) {
                var entity=level.getEntity(cast.release.projectileId());
                if(cast.field!=null){point=cast.field.position();direction=cast.field.direction();}
                else if(entity instanceof GuardianSkillProjectileEntity g&&g.castIdentity()==cast.id.cast()) {
                    point=entity.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
                    if(entity.getDeltaMovement().lengthSqr()>1e-8)direction=entity.getDeltaMovement().normalize();
                    lastProjectilePoint=point;lastProjectileDirection=direction;
                } else {
                    point=lastProjectilePoint==null?cast.release.position():lastProjectilePoint;
                    if(lastProjectileDirection!=null)direction=lastProjectileDirection;
                }
            } else {
                if(!(cast.owner instanceof AbstractClientPlayer player))return List.of();
                var view=cast.owner==Minecraft.getInstance().player&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                var socket=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.LEFT_HAND);
                var hand=socket.map(GuardianPoseSockets.Sample::worldPosition).or(()->NativeSolarMcSockets.phaseHandPosition(player,view,GuardianPoseSockets.Socket.LEFT_HAND));
                if(hand.isEmpty())return List.of();point=hand.get();
            }
            //This is only the MC entity's frame. Source routes above derive
            //the separate birth/reference poses from this frame.
            Vec3 p=cast.space.positionFromMc(point),d=cast.space.directionFromMc(direction).normalize();
            var q=d.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);
            return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1));
        }
        List<NativeSolarWork33.Pose> particlePoses(int originalSelector,String particle) {
            //The source CPU already authors dimensions and emission counts.
            //Do not shrink the fixed eruption or duplicate its input poses.
            return poses(originalSelector);
        }
        float[] motion(){if(scope==3&&!stopped){var d=cast.space.vectorFromMc(cast.field.direction().scale(com.atlanticpho.destiny2mod.ability.ThermiteWaveMotion.SPEED));return new float[]{(float)d.x,(float)d.y,(float)d.z,0};}return new float[4];}
        NativeSolarObjectChannels.Snapshot channels() {
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();
            rows.add(row(0xE729F6E8,cast.relationship()));rows.add(row(0x99B1D826,1));
            //MC presentation choices for charge/elapsed/lifetime. These do not
            //assign original semantic names to unresolved source leaf hashes.
            rows.add(row(0x72AC5D68,scope==0?0:1));
            rows.add(row(0xD2163A00,scope==0?.26f:1));rows.add(row(0xFF04497C,1));
            //C2EFA8 binding+4D0 ->C2EFA5 interface+760 ->C3A936
            //selector13 ->957A90. Moving=1000;953F00 selects the source
            //zero stop-tail expression, then955A40 decrements that timer.
            rows.add(row(0x414428AF,scope==3&&!stopped?1000:0));
            //OriginalC394E3 group5 imports this key. No original producer has
            //been admitted for the MOD's basic Thermite loadout. Retain the
            //source receiver's zero template; do not enable its child by tag
            //membership or call this an unconditional original value.
            rows.add(row(0x2DD6E239,0));
            return NativeSolarObjectChannels.writeOriginal(rows);
        }
        @Override public float scalar(int key) {
            if(key==0xE729F6E8)return cast.relationship();
            if(key==0x72AC5D68)return scope==0?0:1;
            //C39456 imports this value. C39452 admits [0,.5001), whereas
            //C39453 admits [.5001,FLT_MAX) and its Work4 contains the cyan
            //C32130 program. A paid MC throw is not evidence for the native
            //modifier event. Basic MC loadouts retain the zero receiver;
            //the charged/alternate producer remains unknown and unselected.
            if(key==0x3C7695DB)return 0;
            return Float.intBitsToFloat(channels().originalOp92(key).xBits());
        }
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed) {
            if(work.kind()==6){var cb=particles.computeIfAbsent(work.index(),i->audio.create(i));cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==4) {
                var existing=particles.get(work.index());
                if(existing!=null){existing.start08(work.index(),clock,elapsed);return;}

                var definition=cast.batch.sourceDefinition(sequence,work.index());
                var cb=cast.batch.createWork(definition,clock,scene).callbacks();
                //World effects precede the first-person hand pass. A missing
                //first wrist must defer this Work's allocation, not silently
                //drop the complete cast particle chain on its only start.
                if(scope==0)cb=auxiliary.awaitActualPose(cb);
                particles.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);
            } else if(work.kind()==23||work.kind()==33) {
                var cb=particles.computeIfAbsent(work.index(),ignored->auxiliary.create(work,clock));
                if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
            } else if(work.kind()==16&&scope==2)cast.add(0x80C394DC,3,cast.simulationTime);
            else if(work.kind()==34&&scope==5) {
                cast.projections.add(NativeThermiteGroundProjection.spawn(this,work.index()));cast.projectionBirths++;
            }
            else if(work.kind()==29)clock.remainingTicks=0; //MC combat has no native target queues.

        }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=particles.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=particles.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){var cb=particles.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){var cb=particles.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);}
        @Override public void completed(){}
    }
    private static NativeSolarObjectChannels.Row row(int key,float value){int bits=Float.floatToRawIntBits(value);return new NativeSolarObjectChannels.Row(key,new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits));}
    private static boolean finite(Vec3 v){return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
    private static int hex(String s){return (int)Long.parseUnsignedLong(s,16);}
    private static long key(int sequence,int work){return (Integer.toUnsignedLong(sequence)<<32)|Integer.toUnsignedLong(work);}
    private NativeThermiteGrenadePresentation(){}
}
