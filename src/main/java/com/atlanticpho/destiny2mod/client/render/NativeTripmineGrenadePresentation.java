package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.TripmineGrenadeLifecyclePacket;
import com.atlanticpho.destiny2mod.network.TripmineRecipientPacket;
import com.atlanticpho.destiny2mod.network.GuardianDamageReceipt;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** One paid MC Tripmine cast. The source Work clocks, particles, materials and
 * routes are reused. MC supplies contact/armed/detonation lifetime and explicit inputs;
 * these interfaces do not claim the original host's complete semantics. */
public final class NativeTripmineGrenadePresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    private static final Set<Integer> SEQUENCES=Set.of(0x80C38F64,0x80C38F69,0x80C38F6C,0x80C38F73,0x80C44B68,0x80C44B8B,0x80C3106B,0x80C3109E);
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,TripmineGrenadeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Integer,TripmineRecipientPacket>> RECIPIENTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> sequences=new HashMap<>();
    record Emitter(NativeSolarSourceAssets.Particle source,NativeSolarSourceAssets.Cpu cpu,
                   int[] selectors,int flags,int geometry,long tail,boolean needsImport){}
    private static final Map<Long,Emitter[]> emitters=new HashMap<>();
    private static final Map<Integer,Map<Integer,Float>> sourceInitialInputs=new HashMap<>();
    // Explicit MC player-relative choice. All spatial interfaces share it.
    static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    static boolean enabled(){return NativeTripmineSourceAssetPins.RUNTIME_ADMITTED;}
    static List<Cast> activeCasts(){return List.copyOf(CASTS.values());}

    static void install(NativeSolarGrenadeFactory.Resources value)throws IOException {
        resources=value;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        var imports=NativeTripmineRequiredInputs.install(assets);
        var ownerInput=assets.parameter("tripmine_source_policy").getAsJsonObject("DC44E70B");
        if(!ownerInput.get("producer_verified_current_source").getAsBoolean()
            ||!ownerInput.get("business_meaning").getAsString().equals("DAMAGE_OWNER_IS_LOCAL_PLAYER")
            ||!ownerInput.get("MC_adapter").getAsString().equals("ACTUAL_CAST_OWNER_UUID_EQUALS_CLIENT_PLAYER_UUID"))
            throw new IOException("Tripmine damage-owner identity producer is not verified");
        for(var r:assets.parameter("tripmine_timeline").getAsJsonArray("sequences")) {
            var row=r.getAsJsonObject();int id=hex(row.get("sequence").getAsString());
            if(SEQUENCES.contains(id))sequences.put(id,new NativeThermiteSourceTimeline.Plan(
                id==NativeTripmineHeadBinding.SEQUENCE?NativeTripmineHeadBinding.runtimeTimeline(row):row));
        }
        for(var r:assets.emitterDefinitions("tripmine_emitters","tripmine_geometry")) {
            var particles=r.particles();
            var definitions=new Emitter[particles.size()];
            for(int i=0;i<definitions.length;i++){
                var particle=particles.get(i);
                String tag=particle.particleTag();
                var source=assets.particle(tag);var cpu=assets.cpu(source.requireSlot(0));
                var header=cpu.sourceView();
                var selectors=particle.selectors();
                definitions[particle.ordinal()]=new Emitter(source,cpu,selectors,header.getInt(0x44),Byte.toUnsignedInt(header.get(0x154)),
                        NativeSolarGrenadePhaseClock.toSourceTicks(header.getFloat(0x128)),imports.contains(tag));
            }
            emitters.put(key(r.sequence(),r.workIndex()),definitions);
        }
    }
    static void retireSources(){sequences.clear();emitters.clear();sourceInitialInputs.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();RECIPIENTS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();RECIPIENTS.clear();TOMBSTONES.clear();level=actual;}
        if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(TripmineGrenadeLifecyclePacket p) {
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>8
            ||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction())||!finite(p.normal())
            ||!Float.isFinite(p.radius())||p.radius()<0||p.radius()>64||p.armingTicks()<0||p.armingTicks()>1200)return;
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;
        if(!PACKETS.containsKey(id)&&PACKETS.size()>=256)retire(PACKETS.keySet().iterator().next(),"capacity");
        var map=PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>());var old=map.get(p.phase());
        if(old!=null&&old.serverTick()>=p.serverTick())return;map.put(p.phase(),p);
        // Receipt time is not source event time. Even a terminal packet waits
        // for this cast's source simulation to reach its authoritative tick.
    }
    /** Authoritative real Guardian recipient; no target category is inferred from LivingEntity. */
    public static void receiveRecipient(TripmineRecipientPacket p){
        if(!enabled())return;sync();if(level==null||p.castIdentity()<=0||p.ownerId()<0||p.targetId()<0||p.ownerId()==p.targetId()
            ||p.serverTick()<0||p.targetUuid()==null||p.guardianClass()<0||p.guardianClass()>=com.atlanticpho.destiny2mod.armor.GuardianClass.values().length
            ||!Float.isFinite(p.healthBefore())||!Float.isFinite(p.healthAfter())||!Float.isFinite(p.maximumHealth())||p.maximumHealth()<=0
            ||!Float.isFinite(p.shieldBefore())||!Float.isFinite(p.shieldAfter())||!Float.isFinite(p.overshieldBefore())||!Float.isFinite(p.overshieldAfter())
            ||!(p.healthBefore()>p.healthAfter()||p.shieldBefore()>p.shieldAfter()||p.overshieldBefore()>p.overshieldAfter()))return;
        var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;
        if(!RECIPIENTS.containsKey(id)&&RECIPIENTS.size()>=256)RECIPIENTS.remove(RECIPIENTS.keySet().iterator().next());
        RECIPIENTS.computeIfAbsent(id,k->new LinkedHashMap<>()).putIfAbsent(p.targetId(),p);
    }
    /** Pre-capture requests do not advance any source clock or admit events.
     * A validated pending real recipient can therefore supply the first body's
     * actual mesh before the end-of-frame scene.advance creates its Work5. */
    static boolean wantsPendingRecipient(AbstractClientPlayer target){
        var mc=Minecraft.getInstance();if(!enabled()||resources==null||target==null||mc.level==null||level!=mc.level
            ||target.level()!=level||level.getEntity(target.getId())!=target||target.isRemoved()||!target.isAlive())return false;
        for(var row:RECIPIENTS.entrySet()){
            var id=row.getKey();if(TOMBSTONES.containsKey(id))continue;
            var packets=PACKETS.get(id);var accepted=packets==null?null:packets.get(0);if(accepted==null)continue;
            var owner=level.getEntity(id.owner());if(owner==null||owner.level()!=level||owner.isRemoved()||!owner.isAlive())continue;
            var p=row.getValue().get(target.getId());if(p==null||!p.targetUuid().equals(target.getUUID())
                ||p.ownerId()!=id.owner()||p.castIdentity()!=id.cast()||p.serverTick()<accepted.serverTick())continue;
            var c=CASTS.get(id);if(c!=null&&(c.terminalReason!=null||c.simulationTime-p.serverTick()/20.>=NativeTripmineRecipientInputs.MC_RESPONSE_SECONDS))continue;
            return true;
        }
        return false;
    }
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);RECIPIENTS.remove(id);
        if(level!=null)TOMBSTONES.put(id,level.getGameTime()+1240);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    /** Negative means the authoritative event is still in this source clock's future. */
    static double recipientAdmissionAge(long serverTick,double actualSimulation){
        double elapsed=actualSimulation-serverTick/20.;return elapsed< -1e-7?-1:Math.max(0,elapsed);
    }
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty()&&RECIPIENTS.isEmpty())return List.of();if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();double now=(level.getGameTime()+partial)/20.0;
        RECIPIENTS.entrySet().removeIf(row->!PACKETS.containsKey(row.getKey())
                && now>row.getValue().values().iterator().next().serverTick()/20.0+NativeTripmineRecipientInputs.MC_RESPONSE_SECONDS);
        for(var row:List.copyOf(PACKETS.entrySet())){var packets=row.getValue();
            var start=packets.get(0);
            if(start==null){
                long last=0;
                for(var packet:packets.values())last=Math.max(last,packet.deadline());
                if(now>last/20.0)retire(row.getKey(),"missing_start");
                continue;
            }
            if(now>start.serverTick()/20.0+28){retire(row.getKey(),"source_tail_timeout");continue;}
            var owner=level.getEntity(row.getKey().owner());
            if(owner==null){
                if(CASTS.containsKey(row.getKey()))retire(row.getKey(),"owner_removed");
                continue;
            }
            if(!owner.isAlive()||owner.isRemoved()){retire(row.getKey(),"owner_removed");continue;}
            var c=CASTS.computeIfAbsent(row.getKey(),k->new Cast(k,owner,start));c.synchronize(row.getValue());c.synchronizeRecipients(RECIPIENTS.getOrDefault(row.getKey(),Map.of()));c.advance(now);
            if(c.terminalReason!=null){retire(row.getKey(),c.terminalReason);continue;}
            if(c.finished&&c.phases.stream().allMatch(p->p.stopped&&p.audio.idle())&&!c.batch.hasPublished())retire(row.getKey(),"source_tail_retired");}
        return List.copyOf(CASTS.values());}

    static Cast recipientScene(NativeSolarGrenadeOwner.Identity id,Entity owner,Vec3 origin,double now){
        sync();
        return new Cast(id,owner,null,origin,now);
    }

    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;
        final NativeTripmineParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;
        final List<Phase> phases=new ArrayList<>();final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final TripmineGrenadeLifecyclePacket accepted;
        private final PriorityQueue<TripmineGrenadeLifecyclePacket> sourceEvents=new PriorityQueue<>(Comparator
            .comparingLong(TripmineGrenadeLifecyclePacket::serverTick).thenComparingInt(p->phasePriority(p.phase())));
        private final Map<Integer,TripmineGrenadeLifecyclePacket> scheduled=new HashMap<>();
        private final Set<Integer> applied=new HashSet<>();
        final PriorityQueue<TripmineRecipientPacket> recipientEvents=new PriorityQueue<>(Comparator.comparingLong(TripmineRecipientPacket::serverTick).thenComparingInt(TripmineRecipientPacket::targetId));
        final Set<Integer> receivedRecipients=new HashSet<>();
        String terminalReason;
        TripmineGrenadeLifecyclePacket release,field,armed,trigger,detonation;boolean finished;double simulationTime;int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,TripmineGrenadeLifecyclePacket accepted){
            this(id,owner,accepted,accepted.position(),accepted.serverTick()/20.);
        }
        private Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,TripmineGrenadeLifecyclePacket accepted,Vec3 origin,double now){
            this.id=id;this.owner=owner;this.accepted=accepted;
            space=new NativeSolarMcSpace(origin,SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeTripmineParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=now;registry.publish(0,1,0,-1,0,null);}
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
        Emitter emitter(NativeSolarWork4.SpawnRequest request){return emitters.get(key(request.definition().sequence(),request.workIndex()))[request.row().ordinal()];}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void synchronize(Map<Integer,TripmineGrenadeLifecyclePacket> packets){
            for(var packet:packets.values())if(!applied.contains(packet.phase())){
                if((packet.phase()==2||packet.phase()==7||packet.phase()==8)&&!packets.containsKey(1))continue;
                if((packet.phase()==7||packet.phase()==8)&&!packets.containsKey(2))continue;
                var previous=scheduled.get(packet.phase());
                if(previous==null||previous.serverTick()<packet.serverTick()){
                    scheduled.put(packet.phase(),packet);sourceEvents.add(packet);
                }
            }
            admitSourceEvents();
        }
        void synchronizeRecipients(Map<Integer,TripmineRecipientPacket> packets){for(var p:packets.values())if(receivedRecipients.add(p.targetId()))recipientEvents.add(p);admitRecipients();}
        private void admitRecipients(){while(!recipientEvents.isEmpty()){
            var p=recipientEvents.peek();double elapsed=recipientAdmissionAge(p.serverTick(),simulationTime);if(elapsed<0||detonation==null)return;recipientEvents.remove();
            if(p.serverTick()!=detonation.serverTick())throw new IllegalStateException("Tripmine recipient crossed its actual independent damage tick");
            startRecipient(p.damage(),p.serverTick(),elapsed);
        }}
        void startRecipient(GuardianDamageReceipt damage,long tick,double elapsed){
            var phase=new Phase(this,0x80C3106B,5,tick/20.,nextActor++,new NativeTripmineRecipientInputs(damage));phases.add(phase);
            phase.recipient.initializeElapsed(elapsed);phase.previousAge=elapsed;
            // This is an explicit MC response lease, separate from the source's
            // repeating groups and its still-unprovided native component expiry.
            if(elapsed>=NativeTripmineRecipientInputs.MC_RESPONSE_SECONDS){phase.stopped=true;phase.recipientStopReason="MC_response_expired_before_receipt";}
            else phase.timeline.start((float)elapsed);
            // Same accepted Guardian response, separate original auto-start
            // component. Its source clocks and per-CPU tails are independent.
            var head=new Phase(this,NativeTripmineHeadBinding.SEQUENCE,6,tick/20.,nextActor++,new NativeTripmineRecipientInputs(damage));phases.add(head);
            head.recipient.initializeElapsed(elapsed);head.previousAge=elapsed;
            if(elapsed>=NativeTripmineRecipientInputs.MC_RESPONSE_SECONDS){head.stopped=true;head.recipientStopReason="MC_response_expired_before_receipt";}
            else head.timeline.start((float)elapsed);

        }
        private static int phasePriority(int phase){return switch(phase){
            case 0->0;case 1->1;case 2->2;case 7->3;case 6->4;case 8->5;case 3->6;case 5->7;case 4->8;
            default->throw new IllegalArgumentException("Unknown Tripmine source phase");};}
        private void admitSourceEvents(){
            while(!sourceEvents.isEmpty()&&sourceEvents.peek().serverTick()/20.0<=simulationTime+1e-7){
                var packet=sourceEvents.remove();if(scheduled.get(packet.phase())!=packet)continue;
                scheduled.remove(packet.phase());if(!applied.add(packet.phase()))continue;

                switch(packet.phase()){
                    case 0->{if(!finished){add(0x80C38F64,0,packet.serverTick()/20.0);add(0x80C38F69,0,packet.serverTick()/20.0);}}
                    case 1->{release=packet;stop(0);add(0x80C38F6C,1,packet.serverTick()/20.0);}
                    case 2->field=packet;
                    case 7->{armed=packet;add(0x80C44B8B,4,packet.serverTick()/20.0);}
                    case 6->trigger=packet;
                    case 8->{detonation=packet;
                        // MC timing adapter: consume this grenade's own original
                        // C44B68 burst once at its actual damage event. Native
                        // BDE040 starts C3C3FA/C44B68 at the earlier trigger;
                        // that source fact is not a recovered MC host schedule.
                        // Keep the source Works/curves/lifetimes unchanged and
                        // leave C44B8B on its independent armed/trigger clock.
                        add(0x80C44B68,3,packet.serverTick()/20.0);
                        add(0x80C38F73,2,packet.serverTick()/20.0);}
                    case 3->{stop(0);if(!packet.released())terminalReason="terminal_packet";}
                    case 5->finish();
                    case 4->terminalReason="terminal_packet";
                    default->throw new IllegalStateException("Unknown queued Tripmine phase");
                }
                if(terminalReason!=null)return;
            }
        }
        void add(int seq,int scope,double born){var p=new Phase(this,seq,scope,born,nextActor++);phases.add(p);double previous=simulationTime;simulationTime=born;try{p.timeline.start(0);}finally{simulationTime=previous;}}
        void stop(int scope){for(var p:phases)if(p.scope==scope)p.stop();}
        // Natural field retirement must drain the damage burst/controller tails.
        void finish(){if(finished)return;finished=true;stop(0);stop(1);stop(4);}
        void close(){for(var p:phases){p.stop();p.audio.close();}batch.clearMcWorld();phases.clear();sourceEvents.clear();scheduled.clear();recipientEvents.clear();receivedRecipients.clear();}
        void advance(double now){int limit=1200;while(terminalReason==null&&simulationTime+1.0/60<=now&&limit-->0){
                simulationTime+=1.0/60;admitSourceEvents();admitRecipients();if(terminalReason!=null)break;for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}}
            if(field==null&&release!=null&&simulationTime>release.deadline()/20.0)finish();
            batch.expireStoppedTails(sourceNow());}

        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==null?2:viewer==owner||viewer.isAlliedTo(owner)?1:0;}
        float damageOwnerIsLocalPlayer(){
            var viewer=Minecraft.getInstance().player;
            // 557190 compares the source damage-owner identity (+0xC) with
            // 550AC0's current-client identity via the qword comparator 8DACF0.
            // 1612590 stores that result as actor+0x40 bit0; BD3120/851E80
            // publish it as DC44. MC supplies its actual UUID identity here.
            // Camera type, camera entity and ally relation do not select it.
            return viewer!=null&&owner.getUUID().equals(viewer.getUUID())?1f:0f;
        }
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){Map<String,Float> named=new HashMap<>();for(var r:channels.rows())named.put(CHANNEL_HEX.toHexDigits(r.name()),Float.intBitsToFloat(r.value().xBits()));
                float seconds=(float)simulationTime;
                Map<Integer,Float> clocks=new HashMap<>(Map.of(0,seconds,1,seconds));
                // Selected C44B7B alone reads host4 through wander for UV.xy.
                // MC supplies its live texture animation clock. The original
                // host4 producer is unresolved; this is no generic fallback.
                if(cpu.sourceSha256().equals("aa54820c6203bbf0110afb21ac4d5478880792d28cfa1405dee95f0c12149bad"))clocks.put(4,seconds);
                return new NativeSolarParticleCpu.Inputs(clocks,named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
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
        final NativeThermiteSourceTimeline timeline;final NativeTripmineParticleScene scene;final NativeTripmineAuxiliary auxiliary;
        final NativeTripmineRecipientInputs recipient;
        final NativeTripmineRecipientGraph recipientGraph;
        final NativeSolarRoutes routes;final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final Map<String,String> requiredInputUnavailable=new LinkedHashMap<>();
        NativeSolarWork33.Pose ownerPose;NativeSolarWorkClock.State materialClock;boolean materialActive;int revision;boolean stopped;Vec3 lastPoint,lastDirection;double previousAge;NativeSolarWork33.Pose lastRecipientPose;String recipientStopReason;
        Phase(Cast cast,int sequence,int scope,double born,int actorId){this(cast,sequence,scope,born,actorId,null);}
        Phase(Cast cast,int sequence,int scope,double born,int actorId,NativeTripmineRecipientInputs recipient){this.cast=cast;this.sequence=sequence;this.scope=scope;this.born=born;this.actorId=actorId;this.recipient=recipient;
            recipientGraph=recipient!=null&&scope==5?new NativeTripmineRecipientGraph(actorId+1L):null;
            audio=new NativeSolarGrenadeAudio(cast.owner,cast.id.cast(),2946990961L,sequence,actorId,()->{var poses=poses(0);if(poses.isEmpty())return null;var point=poses.getFirst().positionScale();return cast.space.positionToMc(new Vec3(point[0],point[1],point[2]));},key->scalar(key));
            scene=new NativeTripmineParticleScene(this,cast.batch);auxiliary=new NativeTripmineAuxiliary(this);cast.registry.publish(actorId,actorId+1L,0,0,0,null);
            routes=scope==0||scope==6?null:new NativeSolarRoutes(scope==5?NativeSolarRouteSources.require(sequence):NativeTripmineRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){if(scope==5)return NativeTripmineRecipientSockets.bind(Phase.this,name,selector);throw new IllegalStateException("Unexpected Tripmine world bone route");}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math());
            timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(sequences.get(sequence)),actorId,this);}
        void advance(){audio.frame(1f/60);if(stopped)return;if(recipient!=null){var target=level.getEntity(recipient.packet().targetId());if((target==null&&lastRecipientPose!=null)||target!=null&&(!target.getUUID().equals(recipient.packet().targetUuid())||!target.isAlive()||target.isRemoved()||target.level()!=level)){recipientStopReason="actual_target_removed_or_level_lost";stop();return;}}double age=Math.max(0,cast.simulationTime-born);if(age<=previousAge)return;previousAge=age;if(recipient!=null){if(age+1e-7>=NativeTripmineRecipientInputs.MC_RESPONSE_SECONDS){recipientStopReason="MC_single_response_window_elapsed";stop();return;}recipient.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(recipientGraph!=null)recipientGraph.advanceOriginalRetainedImport();}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        List<NativeSolarWork33.Pose> poses(int selector){if(scope==6)return NativeTripmineHeadBinding.poses(this,selector);var mc=mcPose();if(mc.isEmpty()||routes==null)return mc;ownerPose=mc.getFirst();revision++;
            return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        List<NativeSolarWork33.Pose> mcPose(){
            if(recipient!=null){var target=level.getEntity(recipient.packet().targetId());if(!(target instanceof AbstractClientPlayer)||!target.getUUID().equals(recipient.packet().targetUuid())||!target.isAlive()||target.isRemoved())return lastRecipientPose==null?List.of():List.of(lastRecipientPose);
                float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);var point=cast.space.positionFromMc(target.getPosition(partial));var direction=cast.space.directionFromMc(Vec3.directionFromRotation(0,target.getYRot())).normalize();var q=new Quaternionf().rotationTo(1,0,0,(float)direction.x,(float)direction.y,(float)direction.z);
                lastRecipientPose=new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)point.x,(float)point.y,(float)point.z,1);return List.of(lastRecipientPose);}
            Vec3 point,direction=cast.accepted.direction(),contactNormal=null;
            if(scope>=2||scope==1&&cast.field!=null){var contact=cast.field;point=contact.position();direction=contact.direction();contactNormal=contact.normal();}
            else if(scope==1){var entity=level.getEntity(cast.release.projectileId());
                if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==2946990961L){point=g.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));direction=g.getDeltaMovement().lengthSqr()>1e-8?g.getDeltaMovement().normalize():g.getLookAngle();lastPoint=point;lastDirection=direction;}
                else {point=lastPoint!=null?lastPoint:cast.field!=null?cast.field.position():cast.release.position();if(lastDirection!=null)direction=lastDirection;}}
            else {if(!(cast.owner instanceof AbstractClientPlayer player))return List.of();var view=cast.owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                var hand=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.LEFT_HAND).map(GuardianPoseSockets.Sample::worldPosition).or(()->NativeSolarMcSockets.phaseHandPosition(player,view,GuardianPoseSockets.Socket.LEFT_HAND));if(hand.isEmpty())return List.of();point=hand.get();}
            var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()<1e-9?new Quaternionf():new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);
            float[] rotation={q.x,q.y,q.z,q.w};
            // MC carrier points into its support surface. The authored kind10/11
            // routes turn the cone outwards; the model body extends along -X.
            // The earlier outward carrier doubled that route reversal.
            if((scope>=2||scope==1&&cast.field!=null)&&contactNormal!=null){var n=cast.space.directionFromMc(contactNormal);var contactRotation=new Quaternionf().rotationTo(1,0,0,(float)-n.x,(float)-n.y,(float)-n.z);rotation=new float[]{contactRotation.x,contactRotation.y,contactRotation.z,contactRotation.w};}
            return List.of(new NativeSolarWork33.Pose(rotation,new float[]{(float)p.x,(float)p.y,(float)p.z,1}));}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        float[] motion(){
            //McParticleRecords differentiates actual routed poses after frame1.
            //Its first-frame writer needs the real projectile velocity in
            //source units/second; the world-fixed explosion starts at rest.
            if(recipient!=null){var target=level.getEntity(recipient.packet().targetId());if(target==null)return new float[4];var v=cast.space.vectorFromMc(target.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
            if(scope==1&&cast.release!=null){
                var entity=level.getEntity(cast.release.projectileId());
                if(entity instanceof GuardianSkillProjectileEntity){var v=cast.space.vectorFromMc(entity.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
            }
            return new float[4];
        }
        NativeSolarObjectChannels.Snapshot channels(){var values=new LinkedHashMap<Integer,Float>();
            if(recipient!=null){values.putAll(recipient.values(cast,recipient.packet().targetId()));var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var e:values.entrySet()){int bits=Float.floatToRawIntBits(e.getValue());rows.add(new NativeSolarObjectChannels.Row(e.getKey(),new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits)));}
                if(recipientGraph!=null)rows.add(new NativeSolarObjectChannels.Row(NativeTripmineRecipientGraph.KEY,recipientGraph.currentOriginalImport()));
                return NativeSolarObjectChannels.writeOriginal(rows);}
            // Explicit MC lifecycle adapters. The native producer contracts of
            // FCE/1AAC/FF are retained as unresolved, not inferred from templates.
            values.put(0xE729F6E8,cast.relationship());values.put(0x99B1D826,1f);
            // C38F6D channel14: bytecode42004C00, constant float4(1).
            // This is an evaluated source constant, not an unknown input default.
            values.put(0x1AA7B881,1f);
            // The original color program consumes the independently verified
            // damage-owner identity. Preserve its authored lerps and colors.
            values.put(0xDC44E70B,cast.damageOwnerIsLocalPlayer());values.put(0x3C7695DB,0f);values.put(0xF6F1C6C2,0f);
            values.put(0x72AC5D68,0f);values.put(0xD2163A00,0f);values.put(0x50E1F7BE,0f);values.put(0xC4C0E0DE,0f);
            // Actual2DCC getters13/14 read snapshot104/108 and104>0.
            // BDE040 starts this clock with the selected burst payload;
            // BE0F80 advances104 until .7second expiry delivers the damage controller.
            double elapsed=cast.trigger==null?0:Math.max(0,cast.simulationTime-cast.trigger.serverTick()/20.0);
            values.put(0x31786B3A,com.atlanticpho.destiny2mod.ability.NativeTripmineSourcePolicy.elapsedStarted(elapsed)?1f:0f);
            values.put(0xC4173DA8,com.atlanticpho.destiny2mod.ability.NativeTripmineSourcePolicy.elapsedRatio(elapsed));
            values.put(0xFCE565B9,cast.field==null?0f:1f);
            values.put(0x1AACA139,cast.field==null?0f:1f);
            values.put(0x69420EF1,scope==1&&cast.field==null?1f:0f);
            values.put(0xFF04497C,cast.field==null?1f:(float)(cast.field.position().distanceTo(cast.release.position())*SOURCE_UNITS_PER_BLOCK));
            values.put(0x25A3FBC0,0f);values.put(0xDCF6345E,0f);
            values.put(0x414428AF,scope==1?(float)Math.clamp((cast.simulationTime-born)/20,0,1):0f);
            //9EAFCBCF is unavailable; no relationship/zero substitute is published.
            values.put(0x23F78DB7,cast.field==null?0f:1f);values.put(0xD3583E54,cast.detonation==null?0f:1f);
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var e:values.entrySet()){int bits=Float.floatToRawIntBits(e.getValue());rows.add(new NativeSolarObjectChannels.Row(e.getKey(),new NativeSolarNamedGraph.Vec4(bits,bits,bits,bits)));}
            return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){var snapshot=channels();
            if(key==NativeTripmineRequiredInputs.UNAVAILABLE_KEY)return Float.intBitsToFloat(snapshot.query(key).orElseThrow(()->new IllegalStateException("REQUIRED_INPUT_UNAVAILABLE:9EAFCBCF")).xBits());
            return Float.intBitsToFloat(snapshot.originalOp92(key).xBits());}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){
            if(w.kind()==6){var cb=callbacks.computeIfAbsent(w.index(),i->audio.create(i));cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==4){var cb=callbacks.get(w.index());if(cb==null){
                var def=cast.batch.sourceDefinition(sequence,w.index());
                cb=cast.batch.createWork(def,clock,scene).callbacks();if(scope==0)cb=auxiliary.awaitActualPose(cb);else if(scope==5)cb=auxiliary.awaitActualPose(cb,1);else if(scope==6)cb=auxiliary.awaitActualPose(cb,0);callbacks.put(w.index(),cb);}cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==23||w.kind()==33||w.kind()==39){var cb=callbacks.computeIfAbsent(w.index(),k->auxiliary.create(w,clock));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}
            else if(w.kind()==5){if(sequence==0x80C3106B&&NativeTripmineRequiredInputs.rejectMaterial(this))return;materialActive=true;materialClock=clock;}
            else if(w.kind()==29)clock.remainingTicks=0; //MC combat owns target queues.
            //Work13/75 retain their clocks; their original host creation remains separate.
            }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);}
        @Override public void completed(){} //Nonblocking Works retain their own clocks after root completion.
    }
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeTripmineGrenadePresentation(){}
}
