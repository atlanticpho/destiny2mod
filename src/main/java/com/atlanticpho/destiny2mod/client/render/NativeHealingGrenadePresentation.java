package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.HealingGrenadeLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** One paid MC Healing cast. The source Work clocks, particles, materials and
 * routes are reused. MC supplies contact/cure/pickup lifetime and explicit inputs;
 * these interfaces do not claim the original host's complete semantics. */
public final class NativeHealingGrenadePresentation {
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,HealingGrenadeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=new HashMap<>();
    private static final Map<Integer,Map<Integer,Float>> sourceInitialInputs=new HashMap<>();
    // Explicit MC player-relative choice. All spatial interfaces share it.
    static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    static boolean enabled(){return NativeHealingSourceAssetPins.RUNTIME_ADMITTED;}

    static void install(NativeSolarGrenadeFactory.Resources value)throws IOException {
        resources=value;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        var initial=assets.parameter("healing_source_initial_inputs");
        for(int scope:List.of(3,4)){
            var rows=new LinkedHashMap<Integer,Float>();
            for(var entry:initial.getAsJsonObject("scope"+scope).entrySet())
                rows.put(hex(entry.getKey()),Float.intBitsToFloat(hex(entry.getValue().getAsJsonObject().getAsJsonArray("original_bits").get(0).getAsString())));
            sourceInitialInputs.put(scope,Map.copyOf(rows));
        }
        for(var r:assets.parameter("healing_timeline").getAsJsonArray("sequences")) {
            var row=r.getAsJsonObject();int seq=hex(row.get("sequence").getAsString());
            sequences.put(seq,new NativeThermiteSourceTimeline.Plan(Phase.visibleTimeline(seq,row)));
        }
        assets.installEmitters("healing_emitters","healing_geometry");
    }
    static void retireSources(){sequences.clear();sourceInitialInputs.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}
        if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(HealingGrenadeLifecyclePacket p) {
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>6
            ||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal())
            ||!Float.isFinite(p.radius())||p.radius()<0||p.radius()>64||p.recipientId()< -1)return;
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
        final NativeHealingParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
        final List<Phase> phases=new ArrayList<>();final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final HealingGrenadeLifecyclePacket accepted;
        HealingGrenadeLifecyclePacket release,field,pickup;boolean finished;double simulationTime;int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,HealingGrenadeLifecyclePacket accepted){this.id=id;this.owner=owner;this.accepted=accepted;
            space=new NativeSolarMcSpace(accepted.position(),SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeHealingParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=accepted.serverTick()/20.0;registry.publish(0,1,0,-1,0,null);}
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
        void synchronize(Map<Integer,HealingGrenadeLifecyclePacket> packets){if(finished)return;
            if(phases.isEmpty()&&!packets.containsKey(1)&&!packets.containsKey(3)){add(0x80C3B8F4,0,accepted.serverTick()/20.0);add(0x80C3B8F5,0,accepted.serverTick()/20.0);}
            if(release==null&&packets.containsKey(1)){release=packets.get(1);stop(0);add(0x80C35DA3,1,release.serverTick()/20.0);}
            if(field==null&&release!=null&&packets.containsKey(2)){field=packets.get(2);stop(1);
                add(0x80C35DBA,2,field.serverTick()/20.0);
                add(0x80C35E52,3,field.serverTick()/20.0);add(0x80C35E53,3,field.serverTick()/20.0);}
            if(pickup==null&&packets.containsKey(6)){pickup=packets.get(6);stop(3);}
            if(packets.containsKey(3))stop(0);
            if(packets.containsKey(5))finish();
            if(field==null&&release!=null&&simulationTime>release.deadline()/20.0)finish();
        }
        void add(int seq,int scope,double born){var p=new Phase(this,seq,scope,born,nextActor++);phases.add(p);double previous=simulationTime;simulationTime=born;try{p.timeline.start(0);}finally{simulationTime=previous;}}
        void stop(int scope){for(var p:phases)if(p.scope==scope)p.stop();}
        void finish(){if(finished)return;finished=true;stop(0);stop(1);stop(3);}
        void close(){for(var p:phases){p.stop();p.audio.close();}batch.clearMcWorld();phases.clear();}
        void advance(double now){int limit=1200;while(simulationTime+1.0/60<=now&&limit-->0){simulationTime+=1.0/60;for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}}batch.expireStoppedTails(sourceNow());}
        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==owner||viewer!=null&&viewer.isAlliedTo(owner)?1:0;}
        private static final java.util.HexFormat CHANNEL_NAME=java.util.HexFormat.of().withUpperCase();
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){Map<String,Float> named=new HashMap<>();for(var r:channels.rows())named.put(CHANNEL_NAME.toHexDigits(r.name()),Float.intBitsToFloat(r.value().xBits()));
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
        final NativeThermiteSourceTimeline timeline;final NativeHealingParticleScene scene;final NativeHealingAuxiliary auxiliary;
        final NativeSolarRoutes routes;final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        NativeSolarWork33.Pose ownerPose;int revision;boolean stopped;Vec3 lastPoint,lastDirection;double previousAge;
        Phase(Cast cast,int sequence,int scope,double born,int actorId){this.cast=cast;this.sequence=sequence;this.scope=scope;this.born=born;this.actorId=actorId;
            audio=new NativeSolarGrenadeAudio(cast.owner,cast.id.cast(),1841016428L,sequence,actorId,()->{var poses=poses(0);if(poses.isEmpty())return null;var point=poses.getFirst().positionScale();return cast.space.positionToMc(new Vec3(point[0],point[1],point[2]));},key->scalar(key));
            scene=new NativeHealingParticleScene(this,cast.batch);auxiliary=new NativeHealingAuxiliary(this);cast.registry.publish(actorId,actorId+1L,0,0,0,null);
            routes=scope==0?null:new NativeSolarRoutes(NativeHealingRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){throw new IllegalStateException("Unexpected Healing world bone route");}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(sequence)),actorId,this);}
        private static JsonObject visibleTimeline(int sequence,JsonObject source){
            if(sequence!=0x80C35DBA)return source;
            var data=source.deepCopy();var root=data.getAsJsonArray("groups").get(0).getAsJsonObject();
            var children=root.getAsJsonArray("children");
            children.asList().removeIf(v->{int packed=v.getAsInt();return (packed&255)==0&&(packed>>>16==1||packed>>>16==4);});
            // These source groups contain only conditional Work16 actor factories.
            // Both A5ADA1/A5AD11 select the same visible E52/E53. MC owns the
            // actual pickup host, so no unknown D836/94 value is synthesized.
            return data;
        }
        void advance(){audio.frame(1f/60);if(stopped)return;double age=Math.max(0,cast.simulationTime-born);if(age<=previousAge)return;previousAge=age;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        List<NativeSolarWork33.Pose> poses(int selector){var mc=mcPose();if(mc.isEmpty()||routes==null)return mc;ownerPose=mc.getFirst();revision++;
            return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        private List<NativeSolarWork33.Pose> mcPose(){Vec3 point,direction=cast.accepted.direction(),contactNormal=null;
            if(scope>=2){var contact=cast.field;point=contact.position();direction=contact.direction();contactNormal=contact.normal();}
            else if(scope==1){var entity=level.getEntity(cast.release.projectileId());
                if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==1841016428L){point=g.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));direction=g.getDeltaMovement().lengthSqr()>1e-8?g.getDeltaMovement().normalize():g.getLookAngle();lastPoint=point;lastDirection=direction;}
                else {point=lastPoint!=null?lastPoint:cast.field!=null?cast.field.position():cast.release.position();if(lastDirection!=null)direction=lastDirection;}}
            else {if(!(cast.owner instanceof AbstractClientPlayer player))return List.of();var view=cast.owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                var hand=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.LEFT_HAND).map(GuardianPoseSockets.Sample::worldPosition).or(()->NativeSolarMcSockets.phaseHandPosition(player,view,GuardianPoseSockets.Socket.LEFT_HAND));if(hand.isEmpty())return List.of();point=hand.get();}
            var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);
            float[] rotation={q.x,q.y,q.z,q.w};
            // Contact Work16 indices1/2 create the common pickup with route0
            // (owner pose), identity local quaternion and unit scale. Its
            // Work10 short effect uses route3, also owner pose. Both inherit
            // the contact frame rather than the projectile's incoming tilt.
            if(scope>=2&&contactNormal!=null){var n=cast.space.directionFromMc(contactNormal);rotation=NativeFusionContactFrame.rotation(rotation,new float[]{(float)n.x,(float)n.y,(float)n.z,0},resources.math());}
            return List.of(new NativeSolarWork33.Pose(rotation,new float[]{(float)p.x,(float)p.y,(float)p.z,1}));}
        float[] motion(){
            //McParticleRecords differentiates actual routed poses after frame1.
            //Its first-frame writer needs the real projectile velocity in
            //source units/second; the world-fixed explosion starts at rest.
            if(scope==1&&cast.release!=null){
                var entity=level.getEntity(cast.release.projectileId());
                if(entity instanceof GuardianSkillProjectileEntity){var v=cast.space.vectorFromMc(entity.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
            }
            return new float[4];
        }
        NativeSolarObjectChannels.Snapshot channels(){var values=new LinkedHashMap<Integer,Float>();
            // Exact per-host source initial templates, not recovered live
            // writers. Scope3's 00130/7927 and scope4's 3557 stay distinct;
            // missing channels still fail instead of receiving generic zero.
            values.putAll(sourceInitialInputs.getOrDefault(scope,Map.of()));
            values.put(0xE729F6E8,cast.relationship());values.put(0x99B1D826,1f);
            // Explicit MC interfaces: no original referenced scene actor bit40;
            // basic loadout excludes the unknown alternate hand branch.
            values.put(0xDC44E70B,0f);values.put(0x3C7695DB,0f);values.put(0xF6F1C6C2,0f);
            values.put(0x72AC5D68,0f);values.put(0xD2163A00,0f);values.put(0x50E1F7BE,0f);values.put(0xC4C0E0DE,0f);
            values.put(0x414428AF,scope==3?(float)Math.clamp((cast.simulationTime-born)/8,0,1):0f);
            values.put(0xEE8493A1,0f);
            values.put(0x42771EB3,scope==2?1f:0f); //MC selected detonation; original variable writer unresolved.
            values.put(0x1AACA139,cast.field==null?0f:1f);values.put(0x3414B3E4,cast.field==null?0f:1f);
            float distance=cast.field==null?1f:(float)(cast.field.position().distanceTo(cast.release.position())*SOURCE_UNITS_PER_BLOCK);
            values.put(0xFF04497C,distance);values.put(0x25A3FBC0,0f);values.put(0xDCF6345E,0f);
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
            else if(w.kind()==16&&sequence==0x80C35E52&&w.index()==10)cast.add(0x80D8CC8E,4,cast.simulationTime);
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
    private NativeHealingGrenadePresentation(){}
}
