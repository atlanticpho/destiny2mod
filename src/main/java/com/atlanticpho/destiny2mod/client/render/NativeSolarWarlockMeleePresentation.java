package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeMeleeGameplay;
import com.atlanticpho.destiny2mod.network.SolarWarlockMeleeLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Selected 20E3 action scenes. Physical MC attacks remain independently named adapters. */
public final class NativeSolarWarlockMeleePresentation {
    private static final LinkedHashMap<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<Long,SolarWarlockMeleeLifecyclePacket>> PACKETS=new LinkedHashMap<>();
    private static final Map<NativeSolarGrenadeOwner.Identity,Long> TOMBSTONES=new LinkedHashMap<>();

    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> SEQUENCES=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    private static float sourceBaseline004F;
    public static boolean enabled(){return NativeSolarWarlockMeleeSourceAssetPins.RUNTIME_ADMITTED;}

    /** Keep accepted events across the menu Session's first world-bound load.
     * Source phases/resources and diagnostic retirement history are not moved. */
    static Runnable preservePending(ClientLevel actual){
        if(actual==null||level!=actual)return ()->{};
        var pending=new LinkedHashMap<NativeSolarGrenadeOwner.Identity,Map<Long,SolarWarlockMeleeLifecyclePacket>>();
        PACKETS.forEach((id,events)->pending.put(id,new LinkedHashMap<>(events)));
        var terminal=new LinkedHashMap<NativeSolarGrenadeOwner.Identity,Long>();
        long now=actual.getGameTime();
        TOMBSTONES.forEach((id,until)->{if(until>=now)terminal.put(id,until);});
        return ()->{
            if(Minecraft.getInstance().level!=actual)return;
            level=actual;PACKETS.putAll(pending);
            long restoredNow=actual.getGameTime();
            terminal.forEach((id,until)->{if(until>=restoredNow)TOMBSTONES.put(id,until);});
        };
    }
    static void install(NativeSolarGrenadeFactory.Resources r)throws IOException{
        resources=r;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        var gate=assets.parameter("solar_warlock_melee_selection").getAsJsonObject("group4_input");var bits=gate.getAsJsonArray("source_baseline_bits");sourceBaseline004F=Float.intBitsToFloat(hex(bits.get(0).getAsString()));NativeSolarWarlockMeleeRouteSources.install(assets);
        for(var v:assets.parameter("solar_warlock_melee_timeline").getAsJsonArray("sequences")){var s=v.getAsJsonObject();SEQUENCES.put(hex(s.get("sequence").getAsString()),new NativeThermiteSourceTimeline.Plan(s));}
        assets.installEmitters("solar_warlock_melee_emitters","solar_warlock_melee_geometry");
    }
    static void retireSources(){SEQUENCES.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();resources=null;level=null;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(actual!=level){for(var c:CASTS.values())c.close();CASTS.clear();PACKETS.clear();TOMBSTONES.clear();level=actual;}if(level!=null)TOMBSTONES.entrySet().removeIf(e->e.getValue()<level.getGameTime());}
    public static void receive(SolarWarlockMeleeLifecyclePacket p){if(!enabled())return;sync();if(level==null||!SolarWarlockMeleeLifecyclePacket.owns(p.inventoryHash())||p.castIdentity()<=0||p.ownerId()<0||p.phase()<0||p.phase()>5||p.deadline()<p.serverTick()||!finite(p.position())||!finite(p.direction()))return;var id=new NativeSolarGrenadeOwner.Identity(p.ownerId(),p.castIdentity());if(TOMBSTONES.containsKey(id))return;if(p.serverPublishedTick()<p.serverTick())return;if(p.phase()==0&&!NativeSkillClientClock.bind(p.ownerId(),p.castIdentity(),p.serverTick(),p.serverPublishedTick(),NativeSolarWarlockMeleePresentation.class,()->PACKETS.containsKey(id)))return;if(!PACKETS.containsKey(id)&&PACKETS.size()>=256)retire(PACKETS.keySet().iterator().next());var m=PACKETS.computeIfAbsent(id,k->new LinkedHashMap<>());m.putIfAbsent(key(p.phase(),p.ordinal()),p);if(p.phase()==5||p.phase()==2&&!p.released())retire(id,p.phase()==5?"server_stop":"pre_release_cancel");}
    private static void retire(NativeSolarGrenadeOwner.Identity id){retire(id,"capacity");}
    private static void retire(NativeSolarGrenadeOwner.Identity id,String reason){var c=CASTS.remove(id);if(c!=null)c.close();PACKETS.remove(id);if(level!=null)TOMBSTONES.put(id,level.getGameTime()+1240);while(TOMBSTONES.size()>1024)TOMBSTONES.remove(TOMBSTONES.keySet().iterator().next());}
    static java.util.SequencedCollection<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&PACKETS.isEmpty())return List.of();if(!enabled()||resources==null)return List.of();sync();if(level==null)return List.of();for(var row:List.copyOf(PACKETS.entrySet())){var start=row.getValue().get(key(0,-1));if(start==null){
            if(row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"orphan_deadline");
            continue;
        }var clockFrame=NativeSkillClientClock.frame(row.getKey().owner(),row.getKey().cast(),partial);double now=clockFrame.serverSeconds();var existing=CASTS.get(row.getKey());if(existing!=null&&(existing.owner.isRemoved()||!existing.owner.isAlive()||existing.owner.level()!=level)){retire(row.getKey(),"owner_removed");continue;}var owner=level.getEntity(row.getKey().owner());if(owner==null){
            if(row.getValue().values().stream().allMatch(p->level.getGameTime()>p.deadline()))retire(row.getKey(),"owner_deadline");
            continue;
        }if(!owner.isAlive()||owner.isRemoved()||now>start.deadline()/20.+5){retire(row.getKey(),!owner.isAlive()||owner.isRemoved()?"owner_removed":"source_tail_watchdog");continue;}var c=CASTS.get(row.getKey());if(c==null){c=new Cast(row.getKey(),owner,start);CASTS.put(row.getKey(),c);}c.clockFrame=clockFrame;c.synchronize(row.getValue());c.advance(now);if(c.sourceDrained())retire(row.getKey(),"source_tail_retired");}return CASTS.sequencedValues();}
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;final SolarWarlockMeleeLifecyclePacket accepted;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;final List<Phase> phases=new ArrayList<>();
        final NativeSolarWarlockMeleeAudio audio;
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();NativeSkillClientClock.FrameTime clockFrame;double simulationTime;SolarWarlockMeleeLifecyclePacket release,end;int nextActor=1;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,SolarWarlockMeleeLifecyclePacket accepted){this.id=id;this.owner=owner;this.accepted=accepted;space=new NativeSolarMcSpace(accepted.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=accepted.serverTick()/20.;registry.publish(0,1,0,-1,0,null);audio=accepted.inventoryHash()==SolarWarlockMeleeLifecyclePacket.CELESTIAL?new NativeSolarWarlockMeleeAudio(this):null;add(accepted.inventoryHash()==SolarWarlockMeleeLifecyclePacket.CELESTIAL?0x80D824B7:0x80C329C9,0,simulationTime);}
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
        @Override public float frameDeltaSeconds(float ignored){return Objects.requireNonNull(clockFrame).deltaSeconds();}
        @Override public double frameSeconds(double ignored){return Objects.requireNonNull(clockFrame).serverSeconds();}
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void synchronize(Map<Long,SolarWarlockMeleeLifecyclePacket> m){if(release==null)release=m.values().stream().filter(p->p.phase()==1).min(Comparator.comparingLong(SolarWarlockMeleeLifecyclePacket::serverTick)).orElse(null);if(end==null)end=m.get(key(2,-1));}
        List<SolarWarlockMeleeLifecyclePacket> events(){return List.copyOf(PACKETS.getOrDefault(id,Map.of()).values());}
        /** Physical attacks are an explicit MC adapter. A drained source scene
         * keeps its cast association until every actual finite release has its
         * own matching authoritative retirement. No visual clock is extended. */
        boolean carriersRetired(){if(end==null)return false;if(!end.released())return release==null;var profile=Objects.requireNonNull(NativeMeleeGameplay.profile(accepted.inventoryHash()),"Missing actual Warlock MC carrier profile");var m=PACKETS.getOrDefault(id,Map.of());var released=m.values().stream().filter(p->p.phase()==1).toList();if(released.size()!=profile.projectiles()||released.stream().map(SolarWarlockMeleeLifecyclePacket::projectileId).distinct().count()!=released.size())return false;for(var p:released){var removed=m.get(key(4,p.ordinal()));if(removed==null||removed.projectileId()!=p.projectileId()||removed.serverTick()<p.serverTick())return false;}return true;}
        void add(int sequence,int scope,double born){var p=new Phase(this,sequence,scope,born,nextActor++);phases.add(p);double previous=simulationTime;simulationTime=born;try{p.timeline.start(0);}finally{simulationTime=previous;}}
        void close(){for(var p:phases)p.stop();if(audio!=null)audio.close();batch.clearMcWorld();phases.clear();}
        boolean sourceDrained(){return end!=null&&carriersRetired()&&batch.empty()&&(audio==null||audio.released())&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released());}
        void advance(double now){int limit=2400;while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;for(int i=0,n=phases.size();i<n;i++)phases.get(i).advance();if(end!=null&&simulationTime>=end.serverTick()/20.)for(var p:phases)p.stop();if(audio!=null)audio.advance(1f/60);}batch.expireStoppedTails(sourceNow());}
        float relationship(){var p=Minecraft.getInstance().player;return p==null?2:p==owner||p.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=new HashMap<String,Float>();for(var r:channels.rows())named.put(java.util.HexFormat.of().withUpperCase().toHexDigits(r.name()),Float.intBitsToFloat(r.value().xBits()));float s=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,s,1,s),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.isEmpty()?new float[4]:poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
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
        final Cast cast;final int sequence,scope,actorId;final double born;final NativeThermiteSourceTimeline timeline;final NativeSolarWarlockMeleeParticleScene scene;final NativeSolarWarlockMeleeAuxiliary auxiliary;final NativeSolarRoutes routes;final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final Set<Integer> related=new HashSet<>();NativeSolarWork33.Pose ownerPose;int revision;boolean stopped,materialActive;NativeSolarWorkClock.State materialClock;
        private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
        final Map<Integer,Pending> pending=new LinkedHashMap<>();
        Phase(Cast c,int seq,int scope,double born,int actor){cast=c;sequence=seq;this.scope=scope;this.born=born;actorId=actor;scene=new NativeSolarWarlockMeleeParticleScene(this,c.batch);auxiliary=new NativeSolarWarlockMeleeAuxiliary(this);c.registry.publish(actor,actor+1L,0,0,0,null);routes=new NativeSolarRoutes(NativeSolarWarlockMeleeRouteSources.require(seq),new NativeSolarRoutes.Inputs(){@Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}@Override public int entityPoseRevision48(){return revision;}@Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return NativeSolarWarlockMeleeSockets.bind(Phase.this,name,selector);}@Override public float[] actorAttachmentPosition(){return null;}},resources.math());timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(SEQUENCES.get(seq)),actor,this);}
        void advance(){if(stopped)return;for(var p:List.copyOf(pending.values()))if(!mcPose().isEmpty()){pending.remove(p.work.index());start(p.work,p.clock,p.elapsed);}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();}
        List<NativeSolarWork33.Pose> mcPose(){return NativeSolarWarlockMeleeSockets.hand(this).map(List::of).orElse(List.of());}
        List<NativeSolarWork33.Pose> poses(int selector){var actual=mcPose();if(actual.isEmpty())return actual;ownerPose=actual.getFirst();revision++;routes.storeOriginalExternalPose(5,ownerPose);return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        float[] motion(){
            // Initial velocity is a real MC actor sample. Later records use
            // actual pose differences; neither sample restores a native host.
            var v=cast.space.vectorFromMc(cast.owner.getDeltaMovement().scale(20));
            return new float[]{(float)v.x,(float)v.y,(float)v.z,0};
        }
        NativeSolarObjectChannels.Snapshot channels(){var values=new LinkedHashMap<Integer,Float>();values.put(0xE729F6E8,cast.relationship());
            // C3298F/875C real source baseline, initialized1649C7B/82 and
            // read16CADA0. MC supplies no16B9/498E modifier; its native live
            // admission remains open. This is not a release or view flag.
            values.put(0x004F9EC7,sourceBaseline004F);
            // Unselected G4 inputs6A1/6A687 and child355 are deliberately
            // absent. Unexpected consumption must fail rather than invent0.
            var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var e:values.entrySet()){int b=Float.floatToRawIntBits(e.getValue());rows.add(new NativeSolarObjectChannels.Row(e.getKey(),new NativeSolarNamedGraph.Vec4(b,b,b,b)));}return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return Float.intBitsToFloat(channels().query(key).orElseThrow(()->new IllegalStateException("Unprovided selected Warlock melee input "+Integer.toHexString(key))).xBits());}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){if(w.kind()==4){if(mcPose().isEmpty()){pending.put(w.index(),new Pending(w,clock,elapsed));return;}var cb=callbacks.get(w.index());if(cb==null){var definition=cast.batch.sourceDefinition(sequence,w.index());cb=cast.batch.createWork(definition,clock,scene).callbacks();callbacks.put(w.index(),cb);}cb.start08(w.index(),clock,elapsed);}else if(w.kind()==6){var cb=callbacks.computeIfAbsent(w.index(),k->Objects.requireNonNull(cast.audio,"Unselected Warlock melee audio scene").callbacks(this,w));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}else if(w.kind()==23||w.kind()==33||w.kind()==39){var cb=callbacks.computeIfAbsent(w.index(),k->auxiliary.create(w,clock));if(cb.hasStart08())cb.start08(w.index(),clock,elapsed);}else if(w.kind()==16){if(related.add(w.index()))cast.add(0x80D8FC9A,1,cast.simulationTime);}else if(w.kind()==5){materialActive=true;materialClock=clock;}else if(w.kind()!=0&&w.kind()!=2&&w.kind()!=30)throw new IllegalStateException("Unselected melee work kind "+w.kind());}
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){pending.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){pending.remove(w.index());var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),s);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materialActive=false;}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),s,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),s,hidden);}
        @Override public void completed(){}
    }
    private static long key(int a,int b){return Integer.toUnsignedLong(a)<<32|Integer.toUnsignedLong(b);}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static boolean finite(Vec3 p){return Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private NativeSolarWarlockMeleePresentation(){}
}
