package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.FireboltGrenadeLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** One paid MC Firebolt cast. The source Work clocks, particles, materials and
 * routes are reused. MC supplies contact/target movement/combat and explicit inputs;
 * these interfaces do not claim the original host's complete semantics. */
public final class NativeFireboltGrenadePresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,FireboltGrenadeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=new HashMap<>();
    // Explicit MC player-relative choice. All spatial interfaces share it.
    static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    static boolean enabled(){return NativeFireboltSourceAssetPins.RUNTIME_ADMITTED;}

    static void install(NativeSolarGrenadeFactory.Resources value)throws IOException {
        resources=value;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        for(var r:assets.parameter("firebolt_timeline").getAsJsonArray("sequences")) {
            var row=r.getAsJsonObject();sequences.put(hex(row.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(row));
        }
        assets.installEmitters("firebolt_emitters","firebolt_geometry");
    }
    static void retireSources(){sequences.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}
        if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(FireboltGrenadeLifecyclePacket p) {
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>17
            ||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal())||!finite(p.targetPoint())
            ||(p.phase()>=8&&p.phase()<=11||p.phase()==15)&&p.targetId()<0
            ||!Float.isFinite(p.radius())||p.radius()<0||p.radius()>64)return;
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;
        if(!PACKETS.containsKey(id)&&PACKETS.size()>=256)retire(PACKETS.keySet().iterator().next(),"capacity");
        var map=PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>());var old=map.get(p.phase());
        if(old!=null&&old.serverTick()>=p.serverTick())return;map.put(p.phase(),p);
        if(p.phase()==4||p.phase()==3&&!p.released())retire(id,"terminal_packet");
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);
        if(level!=null)TOMBSTONES.put(id,level.getGameTime()+1240);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();double now=(level.getGameTime()+partial)/20.0;
        for(var row:List.copyOf(PACKETS.entrySet())){var packets=row.getValue();
            var start=packets.get(0);
            if(start==null){
                long last=0;
                for(var packet:packets.values())last=Math.max(last,packet.deadline());
                if(now>last/20.0)retire(row.getKey(),"missing_start");
                continue;
            }
            if(now>start.serverTick()/20.0+18){retire(row.getKey(),"source_tail_timeout");continue;}
            var owner=level.getEntity(row.getKey().owner());
            if(owner==null){
                if(CASTS.containsKey(row.getKey()))retire(row.getKey(),"owner_removed");
                continue;
            }
            if(!owner.isAlive()||owner.isRemoved()){retire(row.getKey(),"owner_removed");continue;}
            var c=CASTS.computeIfAbsent(row.getKey(),k->new Cast(k,owner,start));c.synchronize(row.getValue());c.advance(now);
            if(c.finished&&c.phases.stream().allMatch(p->p.stopped&&p.audio.idle())&&!c.batch.hasPublished())retire(row.getKey(),"source_tail_retired");}
        return List.copyOf(CASTS.values());}

    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;
        final NativeFireboltParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
        final List<Phase> phases=new ArrayList<>();final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final FireboltGrenadeLifecyclePacket accepted;
        FireboltGrenadeLifecyclePacket release,field,detonation,burst;boolean finished;double simulationTime;int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,FireboltGrenadeLifecyclePacket accepted){this.id=id;this.owner=owner;this.accepted=accepted;
            space=new NativeSolarMcSpace(accepted.position(),SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeFireboltParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=accepted.serverTick()/20.0;registry.publish(0,1,0,-1,0,null);}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
        List<NativeSolarMcLightFrame.Input> lights(){return phases.stream().flatMap(p->p.auxiliary.lights().stream()).toList();}
        List<NativeSolarMcScreenFrame.Input> screens(){
            var out=new java.util.ArrayList<NativeSolarMcScreenFrame.Input>();
            for(var p:phases)p.auxiliary.screens(out);
            return out;
        }
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void synchronize(Map<Integer,FireboltGrenadeLifecyclePacket> packets){if(finished)return;
            if(phases.isEmpty()&&!packets.containsKey(1)&&!packets.containsKey(3)){add(0x80C34BE9,0,accepted.serverTick()/20.0);add(0x80C34BEA,0,accepted.serverTick()/20.0);}
            if(release==null&&packets.containsKey(1)){release=packets.get(1);stop(0);add(0x80C358AA,1,release.serverTick()/20.0);}
            if(field==null&&release!=null&&packets.containsKey(2)){field=packets.get(2);add(0x80C358B1,2,field.serverTick()/20.0);
                //Selected controller's typed29CC/29CF terminal14, not the
                //owner's second pattern. MC contact supplies this event bridge.
                add(0x80C358DA,6,field.serverTick()/20.0);}
            if(detonation==null&&packets.containsKey(6)){detonation=packets.get(6);}
            if(burst==null&&packets.containsKey(7)){burst=packets.get(7);}
            for(int i=0;i<FireboltGrenadeLifecyclePacket.BOLTS;i++) {
                var launch=packets.get(FireboltGrenadeLifecyclePacket.launchPhase(i));if(launch==null)continue;
                final int scope=i<3?3+i:4+i; // scope 6 belongs to the field
                Phase phase=null;
                for(var candidate:phases)if(candidate.scope==scope){phase=candidate;break;}
                if(phase==null){phase=add(0x80C36002,scope,launch.serverTick()/20.0,launch);}
                var terminal=packets.get(FireboltGrenadeLifecyclePacket.removalPhase(i));if(terminal!=null){phase.boltEnd=terminal;phase.stop();}
                else if(simulationTime>launch.deadline()/20.0)phase.stop();
            }
            if(packets.containsKey(3))stop(0);
            if(packets.containsKey(5))finish();
            if(field==null&&release!=null&&simulationTime>release.deadline()/20.0)finish();
        }
        void add(int seq,int scope,double born){add(seq,scope,born,null);}
        Phase add(int seq,int scope,double born,FireboltGrenadeLifecyclePacket bolt){var p=new Phase(this,seq,scope,born,nextActor++);p.bolt=bolt;phases.add(p);double previous=simulationTime;simulationTime=born;try{p.timeline.start(0);}finally{simulationTime=previous;}return p;}
        void stop(int scope){for(var p:phases)if(p.scope==scope)p.stop();}
        void finish(){if(finished)return;finished=true;stop(0);stop(1);for(var p:phases)if(p.targetBolt())p.stop();}
        void close(){for(var p:phases){p.stop();p.audio.close();}batch.clearMcWorld();phases.clear();}
        void advance(double now){int limit=1200;while(simulationTime+1.0/60<=now&&limit-->0){simulationTime+=1.0/60;for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}}batch.expireStoppedTails(sourceNow());}
        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==owner||viewer!=null&&viewer.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){Map<String,Float> named=new HashMap<>();for(var r:channels.rows())named.put(CHANNEL_HEX.toHexDigits(r.name()),Float.intBitsToFloat(r.value().xBits()));
                float seconds=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,seconds,1,seconds),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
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

    static final class Phase implements NativeThermiteSourceTimeline.Host,NativeGrenadeAuxiliary.Host {
        public int actorId(){return actorId;}
        @Override public double currentSeconds(){return cast.simulationTime-born;}
        public int sequence(){return sequence;}
        public NativeSolarGrenadeFactory.Resources resource(){return cast.resource();}
        public NativeSolarMcSpace space(){return cast.space;}
        public int ownerViewClass(){return cast.inputs.ownerViewClass();}
        public int ownerViewMask(){return cast.inputs.ownerViewMask();}
        final NativeSolarGrenadeAudio audio;final Cast cast;final int sequence,scope,actorId;final double born;
        final NativeThermiteSourceTimeline timeline;final NativeFireboltParticleScene scene;final NativeGrenadeAuxiliary auxiliary;
        final NativeSolarRoutes routes;final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        FireboltGrenadeLifecyclePacket bolt,boltEnd;NativeSolarWork33.Pose ownerPose,lastChildPose;int revision;boolean stopped;Vec3 lastPoint,lastDirection;double previousAge;
        net.minecraft.world.entity.LivingEntity trackedTarget;Vec3 actualTargetPoint;
        String targetReadMode="not_child";double targetSnapshotAgeTicks=-1;float targetDistance;
        Phase(Cast cast,int sequence,int scope,double born,int actorId){this.cast=cast;this.sequence=sequence;this.scope=scope;this.born=born;this.actorId=actorId;
            audio=new NativeSolarGrenadeAudio(cast.owner,cast.id.cast(),2202441959L,sequence,actorId,()->{var poses=poses(0);if(poses.isEmpty())return null;var point=poses.getFirst().positionScale();return cast.space.positionToMc(new Vec3(point[0],point[1],point[2]));},key->scalar(key));
            scene=new NativeFireboltParticleScene(this,cast.batch);auxiliary=new NativeGrenadeAuxiliary(this);cast.registry.publish(actorId,actorId+1L,0,0,0,null);
            routes=scope==0||targetBolt()?null:new NativeSolarRoutes(NativeFireboltRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){throw new IllegalStateException("Unexpected Firebolt world bone route");}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(sequence)),actorId,this);}
        boolean targetBolt(){return scope>=3&&scope!=6&&scope<=8;}
        void advance(){audio.frame(1f/60);if(stopped)return;double age=Math.max(0,cast.simulationTime-born);if(age<=previousAge)return;previousAge=age;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        public List<NativeSolarWork33.Pose> poses(int selector){var mc=mcPose();if(targetBolt())return childPoses(selector,mc);if(mc.isEmpty()||routes==null)return mc;ownerPose=mc.getFirst();revision++;
            //The response's kind13 route consumes an external pose. Publish
            //the actual MC contact frame; do not consume the offline identity
            //stored in the source cache as a runtime world location.
            if(scope==6)routes.storeOriginalExternalPose(0,ownerPose);
            return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        private List<NativeSolarWork33.Pose> mcPose(){Vec3 point,direction=cast.accepted.direction(),contactNormal=null;
            if(targetBolt()){var entity=bolt==null?null:level.getEntity(bolt.projectileId());
                point=boltEnd!=null?boltEnd.position():cast.simulationTime<=born+1e-8?bolt.position():entity!=null?entity.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)):lastPoint!=null?lastPoint:bolt!=null?bolt.position():cast.field.position();
                direction=entity!=null&&entity.getDeltaMovement().lengthSqr()>1e-8?entity.getDeltaMovement().normalize():bolt!=null?bolt.direction():cast.field.direction();lastPoint=point;lastDirection=direction;}
            else if(scope==2||scope==6){var contact=cast.field;point=contact.position();direction=contact.direction();contactNormal=contact.normal();
                if(cast.burst==null&&cast.release!=null){var entity=level.getEntity(cast.release.projectileId());if(entity!=null)point=entity.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));}}
            else if(scope==1){var entity=level.getEntity(cast.release.projectileId());
                if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==2202441959L){point=g.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));direction=g.getDeltaMovement().lengthSqr()>1e-8?g.getDeltaMovement().normalize():g.getLookAngle();lastPoint=point;lastDirection=direction;}
                else {point=lastPoint!=null?lastPoint:cast.field!=null?cast.field.position():cast.release.position();if(lastDirection!=null)direction=lastDirection;}}
            else {if(!(cast.owner instanceof AbstractClientPlayer player))return List.of();var view=cast.owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                var hand=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.LEFT_HAND).map(GuardianPoseSockets.Sample::worldPosition).or(()->NativeSolarMcSockets.phaseHandPosition(player,view,GuardianPoseSockets.Socket.LEFT_HAND));if(hand.isEmpty())return List.of();point=hand.get();}
            var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);
            float[] rotation={q.x,q.y,q.z,q.w};
            //Source 2AA1 mode0 preserves the actual projectile orientation; no normal-aligned replacement.
            return List.of(new NativeSolarWork33.Pose(rotation,new float[]{(float)p.x,(float)p.y,(float)p.z,1}));}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        /** C2FD02/2D47 B8E60 publishes selector14 -> external1. C36002's
         * actual kind14 route copies it; selector1 is its authored kind1
         * identity transform for world-space particle records. */
        private List<NativeSolarWork33.Pose> childPoses(int selector,List<NativeSolarWork33.Pose> mc) {
            if(selector==1)return List.of(new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1));
            if(selector!=0)throw new IllegalArgumentException("Unexpected actual C36002 route selector");
            if(mc.isEmpty())return mc;
            if((boltEnd!=null||cast.simulationTime>bolt.deadline()/20.0)&&lastChildPose!=null)return List.of(lastChildPose);
            var current=mc.getFirst();readChildDistance();
            if(actualTargetPoint==null){lastChildPose=current;return List.of(current);}
            var target=cast.space.positionFromMc(actualTargetPoint);var p=current.positionScale();
            float[] difference={(float)target.x-p[0],(float)target.y-p[1],(float)target.z-p[2],0};
            // B8F83..B9067 uses original actor X as the short-distance fallback.
            var forward=NativeSolarSpawnTransform.normalizedOr(difference,NativeSolarSpawnTransform.axes(current.rotation()).forward(),resources.math());
            float[] tangent={0-forward[1],forward[0],0,0};float square=tangent[0]*tangent[0]+tangent[1]*tangent[1];
            if(square<=Float.intBitsToFloat(0x322BCC76))tangent=new float[]{1,0,0,0}; //22BBA0
            float[] up={forward[1]*tangent[2]-forward[2]*tangent[1],forward[2]*tangent[0]-forward[0]*tangent[2],forward[0]*tangent[1]-forward[1]*tangent[0],0};
            var q=NativeSolarSpawnTransform.fromDirection(forward,up,resources.math());
            lastChildPose=new NativeSolarWork33.Pose(q,p);return List.of(lastChildPose);
        }
        /** FF is a target-distance getter, not the parent's release/contact
         * distance. Unknown client tracking uses a dated, bounded real server
         * snapshot. Terminal/dead target validity is the source zero branch. */
        private float readChildDistance() {
            if(bolt==null)throw new IllegalStateException("Child source started without actual launch packet");
            targetSnapshotAgeTicks=Math.max(0,cast.simulationTime*20-bolt.serverTick());actualTargetPoint=null;
            if(boltEnd!=null||cast.simulationTime>bolt.deadline()/20.0){targetReadMode="actual_child_ended";return targetDistance=0;}
            var candidate=level.getEntity(bolt.targetId());
            if(candidate instanceof net.minecraft.world.entity.LivingEntity living){trackedTarget=living;
                if(!living.isAlive()||living.isRemoved()){targetReadMode="tracked_target_invalid";return targetDistance=0;}
                actualTargetPoint=living.getBoundingBox().getCenter();targetReadMode="tracked_live_target";
            }else if(trackedTarget!=null&&(trackedTarget.getRemovalReason()==Entity.RemovalReason.KILLED||trackedTarget.getRemovalReason()==Entity.RemovalReason.DISCARDED)){
                targetReadMode="observed_target_destroyed";return targetDistance=0;
            }else {actualTargetPoint=bolt.targetPoint();targetReadMode="server_creation_snapshot_bounded_by_bolt_deadline";}
            var point=lastPoint!=null?lastPoint:bolt.position();
            return targetDistance=(float)(point.distanceTo(actualTargetPoint)*SOURCE_UNITS_PER_BLOCK);
        }
        float[] motion(){
            //McParticleRecords differentiates actual routed poses after frame1.
            //Its first-frame writer needs the real projectile velocity in
            //source units/second; the world-fixed explosion starts at rest.
            if((scope==1&&cast.release!=null)||(targetBolt()&&bolt!=null)){
                var entity=level.getEntity(targetBolt()?bolt.projectileId():cast.release.projectileId());
                if(entity instanceof GuardianSkillProjectileEntity){var v=cast.space.vectorFromMc(entity.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
            }
            return new float[4];
        }
        public NativeSolarObjectChannels.Snapshot channels(){var values=new LinkedHashMap<Integer,Float>();
            if(targetBolt()){
                int bits=Float.floatToRawIntBits(readChildDistance());
                return NativeSolarObjectChannels.writeOriginal(List.of(new NativeSolarObjectChannels.Row(0xFF04497C,new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits))));
            }
            values.put(0xE729F6E8,cast.relationship());values.put(0x99B1D826,1f);
            // Explicit MC interfaces: no original referenced scene actor bit40;
            // basic loadout excludes the unknown alternate hand branch.
            values.put(0xDC44E70B,0f);values.put(0x3C7695DB,0f);values.put(0xF6F1C6C2,0f);
            // Neutral MC parent imports for this basic prefab; their original
            // writers remain unknown, including the selected strip's72AC input.
            values.put(0x72AC5D68,0f);values.put(0xD2163A00,0f);
            //C358B8 actually consumes427 in this selected response. MC exposes
            //the active contact response, not a recovered original parent getter.
            values.put(0x42771EB3,scope==6?1f:0f);
            // C3A895's original first-target flag/height predicate is not
            // renamed to collision. MC exposes its own selected-target result.
            values.put(0x1AACA139,cast.phases.stream().anyMatch(Phase::targetBolt)?1f:0f);
            // C2FCAB+1048 -> C3A88B ->2DCC method14 BD2740:
            // requires targetCount220>0 and first target scalar104>0, then
            // broadcasts1; otherwise0. Original scalar104's writer is unknown.
            // MC supplies its actual nonempty selected-target result instead of
            // pretending every active projectile satisfies the source predicate.
            values.put(0x31786B3A,cast.phases.stream().anyMatch(Phase::targetBolt)?1f:0f);
            float distance=cast.field==null?1f:(float)(cast.field.position().distanceTo(cast.release.position())*SOURCE_UNITS_PER_BLOCK);
            values.put(0xFF04497C,distance);
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var e:values.entrySet()){int bits=Float.floatToRawIntBits(e.getValue());rows.add(new NativeSolarObjectChannels.Row(e.getKey(),new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits)));}
            return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return Float.intBitsToFloat(channels().originalOp92(key).xBits());}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){
            if(w.kind()==6){var cb=callbacks.computeIfAbsent(w.index(),i->audio.create(i));cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==4){var cb=callbacks.get(w.index());if(cb==null){
                var def=cast.batch.sourceDefinition(sequence,w.index());
                cb=cast.batch.createWork(def,clock,scene).callbacks();if(scope==0)cb=auxiliary.awaitActualPose(cb);callbacks.put(w.index(),cb);}cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==23||w.kind()==33||w.kind()==39){var cb=callbacks.computeIfAbsent(w.index(),k->auxiliary.create(w,clock));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==29)clock.remainingTicks=0; //MC combat owns target queues.
            //Work13/75 retain their clocks; their original host creation remains separate.
            }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);}
        @Override public void completed(){} //Nonblocking Works retain their own clocks after root completion.
    }
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeFireboltGrenadePresentation(){}
}
