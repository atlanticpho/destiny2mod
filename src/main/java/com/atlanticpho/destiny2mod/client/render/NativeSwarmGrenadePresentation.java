package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.SwarmGrenadeLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** One paid MC Swarm cast. The source Work clocks, particles, materials and
 * routes are reused. MC supplies contact/target movement/combat and explicit inputs;
 * these interfaces do not claim the original host's complete semantics. */
public final class NativeSwarmGrenadePresentation {
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,SwarmGrenadeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=new HashMap<>();
    private static DroneGate droneGate;

    // 27D02012 consumes the scalar motion clock. Prepare input routing and spline
    // coefficients on the resource owner; only the clock varies between drones.
    interface DroneGate {
        float evaluate(float progress);

        static DroneGate prepare(JsonObject channel) {
            var inputs=channel.getAsJsonArray("inputs");
            for(var input:inputs)if(!"EDF46392".equals(input.getAsString()))
                throw new IllegalArgumentException("Unprovided selected Swarm graph input");
            byte[] code=HexFormat.of().parseHex(channel.get("bytecode").getAsString());
            List<NativeSolarNamedGraph.Vec4> constants=new ArrayList<>();
            for(var item:channel.getAsJsonArray("constants")){
                var row=item.getAsJsonArray();
                constants.add(new NativeSolarNamedGraph.Vec4(
                    Float.floatToRawIntBits(row.get(0).getAsFloat()),Float.floatToRawIntBits(row.get(1).getAsFloat()),
                    Float.floatToRawIntBits(row.get(2).getAsFloat()),Float.floatToRawIntBits(row.get(3).getAsFloat())));
            }
            // input.x -> saturate -> cubic spline -> saturate -> output.x.
            if(inputs.size()==1&&Arrays.equals(code,new byte[]{0x4a,0,0x29,0,0x2a,0x29,0,0x45,0,0x2a,0x29,0,0x4c,0})){
                float[] a=NativeSolarGraphExpressions.vector(constants.get(0));
                float[] b=NativeSolarGraphExpressions.vector(constants.get(1));
                float[] c=NativeSolarGraphExpressions.vector(constants.get(2));
                float[] d=NativeSolarGraphExpressions.vector(constants.get(3));
                float[] knots=NativeSolarGraphExpressions.vector(constants.get(4));
                return progress->{
                    float x=saturate(progress);
                    int bits=0;
                    for(int i=0;i<4;i++){
                        if((x>=knots[i])!=(i<3&&x>=knots[i+1])){
                            float value=(a[i]*x+b[i])*(x*x)+(c[i]*x+d[i]);
                            bits^=Float.floatToRawIntBits(value);
                        }
                    }
                    return saturate(Float.intBitsToFloat(bits));
                };
            }
            var rows=List.copyOf(constants);
            int size=inputs.size();
            return progress->NativeSolarGraphExpressions.evaluate(code,rows,index->{
                Objects.checkIndex(index,size);
                return new float[]{progress,progress,progress,progress};
            })[0];
        }

        private static float saturate(float x){
            return NativeSolarGraphExpressions.min(NativeSolarGraphExpressions.max(x,0f),1f);
        }
    }
    // Explicit MC player-relative choice. All spatial interfaces share it.
    static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    static boolean enabled(){return NativeSwarmSourceAssetPins.RUNTIME_ADMITTED;}

    static void install(NativeSolarGrenadeFactory.Resources value,DroneGate gate)throws IOException {
        resources=value;droneGate=gate;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        for(var r:assets.parameter("swarm_timeline").getAsJsonArray("sequences")) {
            var row=r.getAsJsonObject();sequences.put(hex(row.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(row));
        }
        assets.installEmitters("swarm_emitters","swarm_geometry");
    }
    static void retireSources(){sequences.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;droneGate=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}
        if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(SwarmGrenadeLifecyclePacket p) {
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>56
            ||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal())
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
        final NativeSwarmParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
        final List<Phase> phases=new ArrayList<>();final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final SwarmGrenadeLifecyclePacket accepted;
        SwarmGrenadeLifecyclePacket release,field;boolean finished;double simulationTime;int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,SwarmGrenadeLifecyclePacket accepted){this.id=id;this.owner=owner;this.accepted=accepted;
            space=new NativeSolarMcSpace(accepted.position(),SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeSwarmParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=accepted.serverTick()/20.0;registry.publish(0,1,0,-1,0,null);}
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
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void synchronize(Map<Integer,SwarmGrenadeLifecyclePacket> packets){if(finished)return;
            if(phases.isEmpty()&&!packets.containsKey(1)&&!packets.containsKey(3)){add(0x80C3B08C,0,accepted.serverTick()/20.0);add(0x80C3B095,0,accepted.serverTick()/20.0);}
            if(release==null&&packets.containsKey(1)){release=packets.get(1);stop(0);add(0x80C3B09E,1,release.serverTick()/20.0);}
            if(field==null&&release!=null&&packets.containsKey(2)){field=packets.get(2);stop(1);add(0x80C3B0D0,2,field.serverTick()/20.0);}
            for(int i=0;i<com.atlanticpho.destiny2mod.ability.NativeSwarmSourceDeployment.COUNT;i++) {
                var launch=packets.get(8+i);if(launch==null)continue;
                final int scope=3+i;
                Phase phase=null;
                for(var candidate:phases)if(candidate.scope==scope){phase=candidate;break;}
                if(phase==null){phase=add(0x80C3B0EE,scope,launch.serverTick()/20.0,launch);}
                var contact=packets.get(32+i);
                if(contact!=null){phase.boltEnd=contact;phase.stop();
                    boolean activeContact=false;
                    for(var candidate:phases)if(candidate.scope==scope+16){activeContact=true;break;}
                    if(!activeContact)add(0x80C3B0F0,scope+16,contact.serverTick()/20.0,contact);}
                var terminal=packets.get(48+i);if(terminal!=null){phase.boltEnd=terminal;phase.stop();}
                else if(simulationTime>launch.deadline()/20.0)phase.stop();
                if(phase.stopped)batch.retireFlight(phase);
            }
            if(packets.containsKey(3))stop(0);
            if(packets.containsKey(5))finish();
            if(field==null&&release!=null&&simulationTime>release.deadline()/20.0)finish();
        }
        void add(int seq,int scope,double born){add(seq,scope,born,null);}
        Phase add(int seq,int scope,double born,SwarmGrenadeLifecyclePacket child){var p=new Phase(this,seq,scope,born,nextActor++);p.bolt=child;phases.add(p);double previous=simulationTime;simulationTime=born;try{p.timeline.start(0);}finally{simulationTime=previous;}return p;}
        void stop(int scope){for(var p:phases)if(p.scope==scope)p.stop();}
        void finish(){if(finished)return;finished=true;stop(0);stop(1);for(var p:phases)if(p.targetBolt())p.stop();}
        void close(){for(var p:phases){p.stop();p.audio.close();}batch.clearMcWorld();phases.clear();}
        void advance(double now){int limit=1200;while(simulationTime+1.0/60<=now&&limit-->0){simulationTime+=1.0/60;for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}}batch.expireStoppedTails(sourceNow());}
        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==owner||viewer!=null&&viewer.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=NativeSolarParticleCpu.namedRows(channels);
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

    static final class Phase implements NativeThermiteSourceTimeline.Host {
        final NativeSolarGrenadeAudio audio;final Cast cast;final int sequence,scope,actorId;final double born;
        final NativeThermiteSourceTimeline timeline;final NativeSwarmParticleScene scene;final NativeSwarmAuxiliary auxiliary;
        final NativeSolarRoutes routes;final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        SwarmGrenadeLifecyclePacket bolt,boltEnd;NativeSolarWork33.Pose ownerPose;int revision;boolean stopped;Vec3 lastPoint,lastDirection;double previousAge;
        Phase(Cast cast,int sequence,int scope,double born,int actorId){this.cast=cast;this.sequence=sequence;this.scope=scope;this.born=born;this.actorId=actorId;
            audio=new NativeSolarGrenadeAudio(cast.owner,cast.id.cast(),3199702642L,sequence,actorId,()->{var poses=poses(0);if(poses.isEmpty())return null;var point=poses.getFirst().positionScale();return cast.space.positionToMc(new Vec3(point[0],point[1],point[2]));},key->scalar(key));
            scene=new NativeSwarmParticleScene(this,cast.batch);auxiliary=new NativeSwarmAuxiliary(this);cast.registry.publish(actorId,actorId+1L,0,0,0,null);
            routes=scope==0?null:new NativeSolarRoutes(NativeSwarmRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){throw new IllegalStateException("Unexpected Swarm world bone route");}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(sequence)),actorId,this);}
        boolean targetBolt(){return scope>=3&&scope<12;}
        boolean droneContact(){return scope>=19&&scope<28;}
        void advance(){audio.frame(1f/60);if(stopped)return;double age=Math.max(0,cast.simulationTime-born);if(age<=previousAge)return;previousAge=age;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        List<NativeSolarWork33.Pose> poses(int selector){var mc=mcPose();if(mc.isEmpty()||routes==null)return mc;ownerPose=mc.getFirst();revision++;
            return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        List<NativeSolarWork33.Pose> mcPose(){Vec3 point,direction=cast.accepted.direction(),contactNormal=null;
            if(targetBolt()){var entity=bolt==null?null:level.getEntity(bolt.projectileId());
                point=boltEnd!=null?boltEnd.position():entity!=null?entity.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)):lastPoint!=null?lastPoint:bolt!=null?bolt.position():cast.field.position();
                direction=entity!=null&&entity.getDeltaMovement().lengthSqr()>1e-8?entity.getDeltaMovement().normalize():bolt!=null?bolt.direction():cast.field.direction();lastPoint=point;lastDirection=direction;}
            else if(droneContact()){point=bolt.position();direction=bolt.direction();contactNormal=bolt.normal();}
            else if(scope==2){var contact=cast.field;point=contact.position();direction=contact.direction();contactNormal=contact.normal();}
            else if(scope==1){var entity=level.getEntity(cast.release.projectileId());
                // The authoritative contact may arrive before entity movement/removal.
                // Its tail follows that point, never a stale pre-contact hand position.
                if(cast.field!=null){point=cast.field.position();direction=cast.field.direction();lastPoint=point;lastDirection=direction;}
                else if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==3199702642L){point=g.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));direction=g.getDeltaMovement().lengthSqr()>1e-8?g.getDeltaMovement().normalize():g.getLookAngle();lastPoint=point;lastDirection=direction;}
                else {point=lastPoint!=null?lastPoint:cast.field!=null?cast.field.position():cast.release.position();if(lastDirection!=null)direction=lastDirection;}}
            else {if(!(cast.owner instanceof AbstractClientPlayer player))return List.of();var view=cast.owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                var hand=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.LEFT_HAND).map(GuardianPoseSockets.Sample::worldPosition).or(()->NativeSolarMcSockets.phaseHandPosition(player,view,GuardianPoseSockets.Socket.LEFT_HAND));if(hand.isEmpty())return List.of();point=hand.get();}
            var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);
            float[] rotation={q.x,q.y,q.z,q.w};
            //Source 2AA1 mode0 preserves the actual projectile orientation; no normal-aligned replacement.
            return List.of(new NativeSolarWork33.Pose(rotation,new float[]{(float)p.x,(float)p.y,(float)p.z,1}));}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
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
        Map<Integer,Float> scalarValues(){var values=new LinkedHashMap<Integer,Float>();
            values.put(0xE729F6E8,cast.relationship());values.put(0x99B1D826,1f);
            // Explicit MC interfaces: no original referenced scene actor bit40;
            // basic loadout excludes the unknown alternate hand branch.
            values.put(0xDC44E70B,0f);values.put(0x3C7695DB,0f);
            // Neutral MC parent imports for this basic prefab; their original
            // writers remain unknown, including the selected strip's72AC input.
            values.put(0x72AC5D68,0f);values.put(0xD2163A00,0f);
            // Explicit MC contact state for this lifecycle interface. The
            // original C3A895 producer/predicate is not renamed to collision.
            values.put(0x1AACA139,scope==1&&cast.field!=null||droneContact()?1f:0f);
            // Getter B8CE0 reads active160; B8365/BB01D add the actual step.
            // Use the real server motion clock, including its retained value
            // after target loss, then execute the original27D program.
            var drone=targetBolt()?level.getEntity(bolt.projectileId()):null;
            float progress=drone instanceof GuardianSkillProjectileEntity g?g.swarmActiveSeconds():0;
            values.put(0xEDF46392,progress);values.put(0x27D02012,droneGate.evaluate(progress));
            float distance=cast.field==null?1f:(float)(cast.field.position().distanceTo(cast.release.position())*SOURCE_UNITS_PER_BLOCK);
            values.put(0xFF04497C,distance);
            return values;
        }
        NativeSolarObjectChannels.Snapshot channels(){var values=scalarValues();
            var rows=new ArrayList<NativeSolarObjectChannels.Row>(values.size());for(var e:values.entrySet()){int bits=Float.floatToRawIntBits(e.getValue());rows.add(new NativeSolarObjectChannels.Row(e.getKey(),new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits)));}
            return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return scalarValues().getOrDefault(key,0f);}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){
            //MC owns actual server children; do not spawn duplicate source actors.
            if(w.kind()==16){clock.remainingTicks=0;return;}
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
    private NativeSwarmGrenadePresentation(){}
}
