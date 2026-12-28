package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeMeleeGameplay;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.HunterSolarKnifeLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Three selected item chains. Action, carrier, contact and tail clocks belong
 * to one paid cast; equal source resources do not enable other item branches. */
public final class NativeHunterSolarKnifePresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    record Profile(long inventoryHash,int sequence,String model,int sockets,boolean weighted,boolean trick){}
    static Profile profile(long hash){
        if(hash==4016776974L)return new Profile(hash,0x80C33F49,"80C33F25",0x80C3781F,false,false);
        if(hash==4016776975L)return new Profile(hash,0x80C3DCE4,"80C33F25",0x80C3781F,true,false);
        if(hash==4016776972L)return new Profile(hash,0x80C3DCFD,"80C3DCEE",0x80C34E29,false,true);
        throw new IllegalArgumentException("Unselected Hunter Solar Knife item");
    }
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Long,HunterSolarKnifeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> SEQUENCES=new LinkedHashMap<>();
    private record Channel(int sequence,int index,float[] initial,int references) {
        NativeSolarWork2.Channel create(){return new NativeSolarWork2.Channel(initial,references);}
    }
    private record Work2(int sequence,int key,NativeSolarWork2.Definition definition,JsonObject expression) {}
    private static final Map<Long,Work2> WORK2=new LinkedHashMap<>();
    private static final Map<Long,Channel> CHANNELS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    public static boolean enabled(){return NativeHunterSolarKnifeSourceAssetPins.RUNTIME_ADMITTED;}
    static Cast activeCast(NativeSolarGrenadeOwner.Identity id){return CASTS.get(id);}
    static List<Cast> activeCasts(){return List.copyOf(CASTS.values());}

    static void install(NativeSolarGrenadeFactory.Resources r)throws IOException{
        resources=r;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        for(var v:assets.parameter("hunter_solar_knife_timeline").getAsJsonArray("sequences")){var row=v.getAsJsonObject();SEQUENCES.put(hex(row.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(row));}
        assets.installEmitters("hunter_solar_knife_emitters","hunter_solar_knife_geometry");
        var work2=assets.parameter("hunter_solar_knife_work2");
        for(var v:work2.getAsJsonArray("channels")){
            var row=v.getAsJsonObject();
            int sequence=hex(row.get("sequence").getAsString()),index=row.get("index").getAsInt();
            float[] initial=new float[4];
            var bits=row.getAsJsonArray("initial_value_bits");
            for(int lane=0;lane<4;lane++)initial[lane]=Float.intBitsToFloat(bits.get(lane).getAsInt());
            CHANNELS.put(key(sequence,index),new Channel(sequence,index,initial,row.get("initial_active_references").getAsInt()));
        }
        for(var v:work2.getAsJsonArray("works")){
            var row=v.getAsJsonObject();
            int sequence=hex(row.get("sequence").getAsString()),index=row.get("work").getAsInt();
            var definition=NativeSolarWork2.Definition.read(HexFormat.of().parseHex(row.get("raw112").getAsString()));
            if(definition.targetIndex28()!=row.get("target").getAsInt()||!CHANNELS.containsKey(key(sequence,definition.targetIndex28())))
                throw new IOException("Invalid knife work channel "+index);
            WORK2.put(key(sequence,index),new Work2(sequence,hex(row.get("key").getAsString()),definition,row.getAsJsonObject("expression")));
        }
    }
    static void retireSources(){SEQUENCES.clear();WORK2.clear();CHANNELS.clear();}
    static void clear(){for(var cast:CASTS.values())cast.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var cast:CASTS.values())cast.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(HunterSolarKnifeLifecyclePacket packet){if(!enabled())return;sync();if(level==null||!HunterSolarKnifeLifecyclePacket.owns(packet.inventoryHash())||packet.castIdentity()<=0||packet.ownerId()<0||packet.phase()<0||packet.phase()>5||packet.deadline()<packet.serverTick()||!finite(packet.position())||!finite(packet.direction()))return;var id=new NativeSolarGrenadeOwner.Identity(packet.ownerId(),packet.castIdentity());if(TOMBSTONES.containsKey(id))return;if(packet.inventoryHash()==HunterSolarKnifeLifecyclePacket.LIGHTWEIGHT&&(packet.serverPublishedTick()<packet.serverTick()||packet.phase()==0&&!NativeSkillClientClock.bind(packet.ownerId(),packet.castIdentity(),packet.serverTick(),packet.serverPublishedTick(),NativeHunterSolarKnifePresentation.class,()->PACKETS.containsKey(id))))return;if(!PACKETS.containsKey(id)&&PACKETS.size()>=256)retire(PACKETS.keySet().iterator().next(),"capacity");if(PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>()).putIfAbsent(key(packet.phase(),packet.ordinal()),packet)==null){var active=CASTS.get(id);if(active!=null)active.pendingEvents.add(packet);}if(packet.phase()==5||packet.phase()==2&&!packet.released())retire(id,packet.phase()==5?"server_stop":"pre_release_cancel");}
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var cast=CASTS.remove(id);if(cast!=null)cast.close();PACKETS.remove(id);if(level!=null)TOMBSTONES.put(id,level.getGameTime()+1240);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();double worldNow=(level.getGameTime()+partial)/20.;for(var row:List.copyOf(PACKETS.entrySet())){var existing=CASTS.get(row.getKey());if(existing!=null&&(!existing.owner.isAlive()||existing.owner.isRemoved()||existing.owner.level()!=level)){retire(row.getKey(),"owner_removed");continue;}var accepted=row.getValue().get(key(0,-1));if(accepted==null){
            if(row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"orphan_deadline");
            continue;
        }var clockFrame=accepted.inventoryHash()==HunterSolarKnifeLifecyclePacket.LIGHTWEIGHT?NativeSkillClientClock.frame(row.getKey().owner(),row.getKey().cast(),partial):null;double now=clockFrame==null?worldNow:clockFrame.serverSeconds();var owner=level.getEntity(row.getKey().owner());if(owner==null){
            if(row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"owner_deadline");
            continue;
        }long deadline=row.getValue().values().stream().mapToLong(HunterSolarKnifeLifecyclePacket::deadline).max().orElse(accepted.deadline());if(!owner.isAlive()||owner.isRemoved()||now>deadline/20.+4){retire(row.getKey(),!owner.isAlive()||owner.isRemoved()?"owner_removed":"MC_tail_watchdog");continue;}var cast=CASTS.computeIfAbsent(row.getKey(),k->{var created=new Cast(k,owner,accepted);created.pendingEvents.addAll(row.getValue().values());return created;});cast.clockFrame=clockFrame;cast.advance(now);if(cast.sourceDrained())retire(row.getKey(),"source_tail_retired");}return List.copyOf(CASTS.values());}
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;final HunterSolarKnifeLifecyclePacket accepted;final Profile profile;
        final NativeHunterSolarKnifeParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;final List<Phase> phases=new ArrayList<>();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final PriorityQueue<HunterSolarKnifeLifecyclePacket> pendingEvents=new PriorityQueue<>(Comparator.comparingLong(HunterSolarKnifeLifecyclePacket::serverTick).thenComparingInt(HunterSolarKnifeLifecyclePacket::phase).thenComparingInt(HunterSolarKnifeLifecyclePacket::ordinal));NativeSkillClientClock.FrameTime clockFrame;double simulationTime;HunterSolarKnifeLifecyclePacket end;int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,HunterSolarKnifeLifecyclePacket start){this.id=id;this.owner=owner;accepted=start;profile=profile(start.inventoryHash());space=new NativeSolarMcSpace(start.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));batch=new NativeHunterSolarKnifeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=start.serverTick()/20.;registry.publish(0,1,0,-1,0,null);add(0x80C33BCE,0,simulationTime,-1,-1);}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        HunterSolarKnifeLifecyclePacket event(int phase,int ordinal){return PACKETS.getOrDefault(id,Map.of()).get(key(phase,ordinal));}
        List<HunterSolarKnifeLifecyclePacket> events(){return List.copyOf(PACKETS.getOrDefault(id,Map.of()).values());}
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
        @Override public float frameDeltaSeconds(float shared){return clockFrame==null?shared:clockFrame.deltaSeconds();}
        @Override public double frameSeconds(double shared){return clockFrame==null?shared:clockFrame.serverSeconds();}
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}

        void dueEvents(){while(!pendingEvents.isEmpty()&&pendingEvents.peek().serverTick()/20.<=simulationTime+1e-8){var packet=pendingEvents.remove();switch(packet.phase()){
                case 1->add(profile.sequence(),1,packet.serverTick()/20.,packet.ordinal(),packet.projectileId());
                case 2->{end=packet;for(var phase:phases)if(phase.scope==0)phase.stop();}
                case 3->{for(var phase:phases)if(phase.scope==1&&phase.ordinal==packet.ordinal())phase.stop();add(0x80C33F50,2,packet.serverTick()/20.,packet.ordinal(),packet.projectileId());}
                case 4->{for(var phase:phases)if(phase.scope==1&&phase.ordinal==packet.ordinal())phase.stop();}
                default->{}
            }}
        }
        void add(int sequence,int scope,double born,int ordinal,int projectile){var phase=new Phase(this,sequence,scope,born,nextActor++,ordinal,projectile);phases.add(phase);phase.startElapsedSeconds=(float)Math.max(0,simulationTime-born);phase.timeline.start(phase.startElapsedSeconds);}
        void close(){for(var phase:phases)phase.stop();batch.clearMcWorld();phases.clear();}
        /** A contact stops its visual phase before physical removal publishes
         * phase4. Keep the cast association until the actual finite MC releases
         * each have that authoritative matching retirement; source loops/tails
         * retain their own clocks. A cancelled unreleased action creates none. */
        boolean carriersRetired(){if(end==null)return false;if(!end.released())return event(1,0)==null;var adapter=Objects.requireNonNull(NativeMeleeGameplay.profile(accepted.inventoryHash()),"Missing actual Hunter MC carrier profile");var released=events().stream().filter(p->p.phase()==1).toList();if(released.size()!=adapter.projectiles()||released.stream().map(HunterSolarKnifeLifecyclePacket::projectileId).distinct().count()!=released.size())return false;for(var p:released){var removed=event(4,p.ordinal());if(removed==null||removed.projectileId()!=p.projectileId()||removed.serverTick()<p.serverTick()||simulationTime+1e-8<removed.serverTick()/20.)return false;}return true;}
        boolean sourceDrained(){return end!=null&&carriersRetired()&&phases.stream().filter(p->p.scope==1).allMatch(p->p.stopped)&&batch.empty()&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released());}
        void advance(double now){int limit=2400;dueEvents();while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;dueEvents();for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var phase=phases.get(phaseIndex);phase.advance();}}batch.expireStoppedTails(sourceNow());}
        float relationship(){var viewer=Minecraft.getInstance().player;return viewer==null?2:viewer==owner||viewer.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=new HashMap<String,Float>();for(var row:channels.rows())named.put(CHANNEL_HEX.toHexDigits(row.name()),Float.intBitsToFloat(row.value().xBits()));float time=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.isEmpty()?new float[4]:poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host {
        final Cast cast;final int sequence,scope,actorId,ordinal,projectileId;final double born;
        final NativeThermiteSourceTimeline timeline;final NativeHunterSolarKnifeParticleScene scene;final NativeHunterSolarKnifeAuxiliary auxiliary;final NativeSolarRoutes routes;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();final Map<Integer,NativeSolarWork2.Channel> localChannels=new LinkedHashMap<>();
        NativeSolarWork33.Pose ownerPose;int revision;boolean stopped,materialActive,velocityObserved;float startElapsedSeconds;NativeSolarWorkClock.State materialClock;Vec3 lastPoint,lastDirection,lastVelocity;
        private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
        private final Map<Integer,Pending> pending=new LinkedHashMap<>();
        Phase(Cast cast,int sequence,int scope,double born,int actor,int ordinal,int projectile){this.cast=cast;this.sequence=sequence;this.scope=scope;this.born=born;actorId=actor;this.ordinal=ordinal;projectileId=projectile;scene=new NativeHunterSolarKnifeParticleScene(this,cast.batch);auxiliary=new NativeHunterSolarKnifeAuxiliary(this);cast.registry.publish(actor,actor+1L,0,0,0,null);
            for(var row:CHANNELS.values())if(row.sequence()==sequence)localChannels.put(row.index(),row.create());
            routes=new NativeSolarRoutes(NativeHunterSolarKnifeRouteSources.require(sequence),new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return NativeHunterSolarKnifeSockets.bind(Phase.this,name,selector);}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math());timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(SEQUENCES.get(sequence)),actor,this);}
        void advance(){if(stopped||cast.simulationTime+1e-8<born)return;if(!pending.isEmpty()&&!mcPose().isEmpty())for(var row:List.copyOf(pending.values())){pending.remove(row.work.index());start(row.work,row.clock,Math.max(row.elapsed,row.clock.selectedDuration-NativeSolarWorkClock.ticksToSeconds(row.clock.remainingTicks)));}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        List<NativeSolarWork33.Pose> poses(int selector){var actual=mcPose();if(actual.isEmpty())return actual;ownerPose=actual.getFirst();revision++;return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        List<NativeSolarWork33.Pose> mcPose(){if(scope==0)return NativeHunterSolarKnifeSockets.hand(this).map(List::of).orElse(List.of());var release=cast.event(1,ordinal);if(release==null)return List.of();var contact=cast.event(3,ordinal);Vec3 point,direction;
            if(contact!=null&&cast.simulationTime>=contact.serverTick()/20.){point=contact.position();direction=contact.direction();}
            else{var entity=level.getEntity(projectileId);if(entity instanceof GuardianSkillProjectileEntity p&&p.inventoryHash()==cast.accepted.inventoryHash()){point=p.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));var velocity=actualVelocity();direction=velocity.lengthSqr()>1e-10?velocity.normalize():release.direction();}else{point=lastPoint!=null?lastPoint:release.position();direction=lastDirection!=null?lastDirection:release.direction();}}
            lastPoint=point;lastDirection=direction;var p=cast.space.positionFromMc(point);var d=cast.space.directionFromMc(direction).normalize();var q=d.lengthSqr()>1e-10?new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z):new Quaternionf();return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1));}
        Vec3 actualVelocity(){var contact=cast.event(3,ordinal);if(scope!=1||stopped||contact!=null&&cast.simulationTime>=contact.serverTick()/20.)return Vec3.ZERO;var entity=level.getEntity(projectileId);if(entity!=null){var value=entity.getDeltaMovement();if(value.lengthSqr()>1e-10){velocityObserved=true;lastVelocity=value;return value;}if(velocityObserved)return value;}var release=cast.event(1,ordinal);var profile=NativeMeleeGameplay.profile(cast.accepted.inventoryHash());return release!=null&&profile!=null?release.direction().scale(profile.speed()):Vec3.ZERO;}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        float[] motion(){var value=cast.space.vectorFromMc(actualVelocity().scale(20));return new float[]{(float)value.x,(float)value.y,(float)value.z,0};}
        NativeSolarObjectChannels.Snapshot channels(){var rows=new ArrayList<NativeSolarObjectChannels.Row>();var values=new LinkedHashMap<Integer,Float>();values.put(0xE729F6E8,cast.relationship());
            // Flight uses its own proven875C constructor/reset baseline.
            // MC does not deliver the conditional46CF/479 event. The cast's
            // separate parent import remains unknown under explicit MC0.
            values.put(0x19C4F9C0,scope==1?NativeHunterSolarKnifeHeldSource.inputs().flightBaseline(this):0f);
            values.put(0x9E20CC5F,cast.profile.trick()?1f:0f);values.put(0x0C697E26,cast.profile.weighted()?1f:0f);values.put(0x689896E4,0f);values.put(0x24565B70,0f);
            //A5B72C:15/851E80 reads the actual player-pool local flag. MC
            //bridges its own local owner explicitly, without native tokens.
            //This is independent of the original Work2 channel5572C77E.
            values.put(0xDC44E70B,cast.owner==Minecraft.getInstance().player?1f:0f);
            // C3A88D:16/BD3740 reads the original controller target list and
            // flags. A flying MC carrier has no recorded contact recipient;
            // zero here is that explicit MC empty-list bridge. Contact stops
            // this phase rather than inventing the original target flag1.
            values.put(0xFCE565B9,0f);
            var profile=NativeMeleeGameplay.profile(cast.accepted.inventoryHash());float speed=profile==null||profile.speed()<=0?0:(float)Math.clamp(actualVelocity().length()/profile.speed(),0,1);values.put(0x69420EF1,speed); // Actual MC vector/max-speed interface to the original normalizer, not a generic flight boolean.
            for(var row:WORK2.values())if(row.sequence()==sequence){
                var channel=localChannels.get(row.definition().targetIndex28());
                if(channel!=null)rows.add(new NativeSolarObjectChannels.Row(row.key(),bits(channel.value)));
            }
            for(var row:values.entrySet()){int b=Float.floatToRawIntBits(row.getValue());rows.add(new NativeSolarObjectChannels.Row(row.getKey(),new NativeSolarNamedGraph.Vec4(b,b,b,b)));}NativeHunterSolarKnifeHeldSource.inputs().append(this,rows);return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return Float.intBitsToFloat(channels().query(key).orElseThrow(()->new IllegalStateException("Unprovided selected Hunter Knife group input "+Integer.toHexString(key))).xBits());}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==4){if(mcPose().isEmpty()){pending.put(work.index(),new Pending(work,clock,elapsed));return;}var cb=callbacks.get(work.index());if(cb==null){var def=cast.batch.sourceDefinition(sequence,work.index());cb=cast.batch.createWork(def,clock,scene).callbacks();callbacks.put(work.index(),cb);}cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==33||work.kind()==23||work.kind()==39){var cb=callbacks.computeIfAbsent(work.index(),k->auxiliary.create(work,clock));if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==5){materialActive=true;materialClock=clock;}
            else if(work.kind()==2){
                var data=Objects.requireNonNull(WORK2.get(key(sequence,work.index())));
                var cb=NativeSolarWork2.callbacks(data.definition(),new NativeSolarWork2.Inputs(){
                    @Override public void activateOriginalSourceChannel(int index,boolean enabled){}
                    @Override public NativeSolarWork2.Channel originalOwnerChannel(int index){return Objects.requireNonNull(localChannels.get(index));}
                    @Override public float[] evaluateOriginal9205(float[] progress){
                        return NativeSolarObjectExpressions.evaluate(data.expression(),Map.of("original_progress_input0",progress));
                    }
                });
                callbacks.put(work.index(),cb);
                cb.start08(work.index(),clock,elapsed);
            }
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==5)materialActive=false;}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==5)materialActive=false;}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
        @Override public void completed(){}
    }
    private static NativeSolarNamedGraph.Vec4 bits(float[] value){return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),Float.floatToRawIntBits(value[1]),Float.floatToRawIntBits(value[2]),Float.floatToRawIntBits(value[3]));}
    private static long key(int a,int b){return Integer.toUnsignedLong(a)<<32|Integer.toUnsignedLong(b);}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static boolean finite(Vec3 value){return Double.isFinite(value.x)&&Double.isFinite(value.y)&&Double.isFinite(value.z);}
    private NativeHunterSolarKnifePresentation(){}
}
