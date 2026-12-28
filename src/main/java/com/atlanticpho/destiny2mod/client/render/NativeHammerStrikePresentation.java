package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.network.HammerStrikeLifecyclePacket;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** One actual paid action, its selected20E3 scene and two related Work16
 * visible children. The conditional second source action stays unselected. */
public final class NativeHammerStrikePresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<Integer,NativeThermiteSourceTimeline.Plan> SEQUENCES=new LinkedHashMap<>();
    private static final Map<Long,JsonObject> OVERRIDES=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    public static boolean enabled(){return NativeHammerStrikeSourceAssetPins.RUNTIME_ADMITTED;}

    static void install(NativeSolarGrenadeFactory.Resources r,NativeSolarMcMeshRenderer meshes)throws IOException{
        resources=r;
        for(var row:OVERRIDES.values())meshes.prepareBodyPass(row.get("material").getAsString(),7);
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        NativeHammerStrikeRouteSources.install(assets);NativeHammerStrikeAuxiliary.screenDefinitions(assets);var timelines=new LinkedHashMap<Integer,JsonObject>();
        for(var v:assets.parameter("hammer_strike_timeline").getAsJsonArray("sequences")){var s=v.getAsJsonObject();timelines.put(hex(s.get("sequence").getAsString()),s);}timelines.forEach((seq,row)->SEQUENCES.put(seq,new NativeThermiteSourceTimeline.Plan(row)));assets.installEmitters("hammer_strike_emitters","hammer_strike_geometry");
        for(var v:assets.parameter("hammer_strike_body_overrides").getAsJsonArray("works")){var s=v.getAsJsonObject();OVERRIDES.put(key(hex(s.get("sequence").getAsString()),s.get("work").getAsInt()),s);}
    }
    static void retireSources(){SEQUENCES.clear();OVERRIDES.clear();}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();resources=null;NativeHammerStrikeClientEvents.clear();}
    static List<Cast> liveCasts(float partial){
        if(CASTS.isEmpty()&&!NativeHammerStrikeClientEvents.hasPending())return List.of();
        if(!enabled()||resources==null)return List.of();var mc=Minecraft.getInstance();
        if(mc.level==null){for(var c:CASTS.values())c.close();CASTS.clear();NativeHammerStrikeClientEvents.clear();return List.of();}
        var packets=NativeHammerStrikeClientEvents.snapshot();var invalid=new HashSet<NativeSolarGrenadeOwner.Identity>();
        for(var id:List.copyOf(CASTS.keySet())){
            var cast=CASTS.get(id);
            if(!packets.containsKey(id)){CASTS.remove(id).close();continue;}
            if(cast.owner.isRemoved()||!cast.owner.isAlive()||cast.owner.level()!=mc.level||mc.level.getEntity(id.owner())!=cast.owner){
                invalid.add(id);NativeHammerStrikeClientEvents.retire(id,"owner_removed");CASTS.remove(id).close();
            }
        }
        double now=(mc.level.getGameTime()+partial)/20.;
        for(var row:packets.entrySet()){
            if(invalid.contains(row.getKey()))continue;
            var accepted=row.getValue().get(HammerStrikeLifecyclePacket.CAST);var owner=mc.level.getEntity(row.getKey().owner());
            // A first CAST may precede entity tracking; only an already bound
            // cast above can identify removal/replacement without guessing.
            if(accepted==null||owner==null)continue;
            if(owner.isRemoved()||!owner.isAlive()){NativeHammerStrikeClientEvents.retire(row.getKey(),"owner_removed");continue;}
            var c=CASTS.computeIfAbsent(row.getKey(),k->new Cast(k,owner,accepted));c.synchronize(row.getValue());c.advance(now);
            if(c.sourceDrained()){NativeHammerStrikeClientEvents.retire(c.id,"source_tail_retired");CASTS.remove(c.id);c.close();}
        }
        return List.copyOf(CASTS.values());
    }
    static boolean hasActiveMcSurface(AbstractClientPlayer player){return enabled()&&CASTS.values().stream().anyMatch(c->c.owner==player&&c.phases.stream().anyMatch(p->!p.materials.isEmpty()));}
    record BodyOverlay(Cast cast,int sequence,int work,String material,Map<String,float[]> inputs){}
    static List<BodyOverlay> bodyOverlays(AbstractClientPlayer player){var out=new ArrayList<BodyOverlay>();for(var c:CASTS.values())if(c.owner==player)for(var p:c.phases)for(var m:p.materials.entrySet()){var row=Objects.requireNonNull(OVERRIDES.get(key(p.sequence,m.getKey())));var inputs=new LinkedHashMap<String,float[]>();for(var ch:p.channels().rows())inputs.put(CHANNEL_HEX.toHexDigits(ch.name()),new float[]{Float.intBitsToFloat(ch.value().xBits()),Float.intBitsToFloat(ch.value().yBits()),Float.intBitsToFloat(ch.value().zBits()),Float.intBitsToFloat(ch.value().wBits())});var clock=m.getValue();float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1);out.add(new BodyOverlay(c,p.sequence,m.getKey(),row.get("material").getAsString(),inputs));}return out;}
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final Entity owner;final NativeSolarMcSpace space;final HammerStrikeLifecyclePacket accepted;
        final NativeHammerStrikeParticleScene.Batch batch;final NativeSolarWorkClock.SharedRandom random;final List<Phase> phases=new ArrayList<>();
        final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();double simulationTime;HammerStrikeLifecyclePacket release,end,contact,dashEnd;int nextActor=1;boolean started;Phase pendingStart;Vec3 lastPosition,sourceTickDisplacement=Vec3.ZERO;long positionTick;
        Cast(NativeSolarGrenadeOwner.Identity id,Entity owner,HammerStrikeLifecyclePacket accepted){this.id=id;this.owner=owner;this.accepted=accepted;space=new NativeSolarMcSpace(accepted.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));batch=new NativeHammerStrikeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);simulationTime=accepted.serverTick()/20.;registry.publish(0,1,0,-1,0,null);lastPosition=owner.position();positionTick=owner.level().getGameTime();}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
        List<NativeSolarMcLightFrame.Input> lights(){return List.of();}List<NativeSolarMcScreenFrame.Input> screens(){
            var result=new ArrayList<NativeSolarMcScreenFrame.Input>();
            for(var p:phases)p.auxiliary.screens(result);
            return result;
        }
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}@Override public NativeSkillParticleBatch particles(){return batch;}NativeSolarMcSpace space(){return space;}@Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void synchronize(Map<Integer,HammerStrikeLifecyclePacket> m){release=m.get(HammerStrikeLifecyclePacket.RELEASE);contact=m.get(HammerStrikeLifecyclePacket.CONTACT);end=m.get(HammerStrikeLifecyclePacket.CAST_END);dashEnd=m.get(HammerStrikeLifecyclePacket.DASH_END);long tick=owner.level().getGameTime();if(tick!=positionTick){sourceTickDisplacement=space.directionFromMc(owner.position().subtract(lastPosition)).scale(space.unitsPerBlock());lastPosition=owner.position();positionTick=tick;}}
        void add(int seq,int scope,double born){var p=new Phase(this,seq,scope,born,nextActor++);phases.add(p);double previous=simulationTime;simulationTime=born;try{p.timeline.start(0);}finally{simulationTime=previous;}}
        boolean sourceDrained(){return started&&end!=null&&batch.empty()&&phases.stream().allMatch(p->!p.timeline.active()&&p.auxiliary.released()&&p.materials.isEmpty());}
        void close(){for(var p:phases)p.stop();batch.clearMcWorld();phases.clear();}
        void advance(double now){if(!started){if(pendingStart==null){pendingStart=new Phase(this,0x80C32D85,0,simulationTime,nextActor++);}if(pendingStart.mcPose().isEmpty()){if(end!=null&&now>=end.serverTick()/20.){pendingStart=null;started=true;}return;}started=true;phases.add(pendingStart);pendingStart.timeline.start(0);pendingStart=null;}int limit=2400;while(simulationTime+1./60<=now&&limit-->0){simulationTime+=1./60;for(int phaseIndex=0,phaseCount=phases.size();phaseIndex<phaseCount;phaseIndex++){var p=phases.get(phaseIndex);p.advance();}if(end!=null&&simulationTime>=end.serverTick()/20.)for(var p:phases)p.stop();}batch.expireStoppedTails(sourceNow());}
        float relationship(){var p=Minecraft.getInstance().player;return p==null?2:p==owner||p.isAlliedTo(owner)?1:0;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=new HashMap<String,Float>();for(var r:channels.rows())named.put(CHANNEL_HEX.toHexDigits(r.name()),Float.intBitsToFloat(r.value().xBits()));float t=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,t,1,t),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.isEmpty()?new float[4]:poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}@Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}@Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}@Override public int ownerViewClass(){return owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?1:0;}@Override public int ownerViewMask(){return 255;}@Override public boolean forceVisible(int a,int b){return(a&b&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host {
        final Cast cast;final int sequence,scope,actorId;final double born;final NativeThermiteSourceTimeline timeline;final NativeHammerStrikeParticleScene scene;final NativeHammerStrikeAuxiliary auxiliary;final NativeSolarRoutes routes;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();final Set<Integer> related=new HashSet<>();final Map<Integer,NativeSolarWorkClock.State> materials=new LinkedHashMap<>();NativeSolarWork33.Pose ownerPose;int revision;boolean stopped;
        Phase(Cast c,int seq,int scope,double born,int actor){cast=c;sequence=seq;this.scope=scope;this.born=born;actorId=actor;scene=new NativeHammerStrikeParticleScene(this,c.batch);auxiliary=new NativeHammerStrikeAuxiliary(this);c.registry.publish(actor,actor+1L,0,0,0,null);routes=new NativeSolarRoutes(NativeHammerStrikeRouteSources.require(seq),new NativeSolarRoutes.Inputs(){@Override public NativeSolarWork33.Pose ownerPose(){return Objects.requireNonNull(ownerPose);}@Override public int entityPoseRevision48(){return revision;}@Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return NativeHammerStrikeSockets.bind(Phase.this,name,selector);}@Override public float[] actorAttachmentPosition(){return null;}},resources.math());timeline=new NativeThermiteSourceTimeline(Objects.requireNonNull(SEQUENCES.get(seq)),actor,this);}
        List<NativeSolarWork33.Pose> mcPose(){return NativeHammerStrikeSockets.hand(this).map(List::of).orElse(List.of());}
        List<NativeSolarWork33.Pose> poses(int selector){var actual=mcPose();if(actual.isEmpty())return actual;ownerPose=actual.getFirst();revision++;routes.storeOriginalExternalPose(5,ownerPose);return routes.refreshed(selector,0,25).stream().filter(r->(r.flags0()&1)!=0).map(r->Objects.requireNonNull(r.pose())).toList();}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}float[] motion(){
            // Initial birth before two actual attachment samples uses this
            // MC actor's real linear velocity, in source units/second. The
            // original scene producer is unknown; later records already use
            // consecutive real attachment poses in ParticleRecords.
            var velocity=cast.space.directionFromMc(cast.owner.getDeltaMovement()).scale(cast.space.unitsPerBlock()*20);
            return new float[]{(float)velocity.x,(float)velocity.y,(float)velocity.z,0};
        }
        NativeSolarObjectChannels.Snapshot channels(){var rows=new ArrayList<NativeSolarObjectChannels.Row>();float relation=cast.relationship();int r=Float.floatToRawIntBits(relation),one=Float.floatToRawIntBits(1);rows.add(new NativeSolarObjectChannels.Row(0xE729F6E8,new NativeSolarNamedGraph.Vec4(r,r,r,r)));rows.add(new NativeSolarObjectChannels.Row(0x414428AF,new NativeSolarNamedGraph.Vec4(one,one,one,one)));var d=cast.sourceTickDisplacement;rows.add(new NativeSolarObjectChannels.Row(0x87847466,new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits((float)d.x),Float.floatToRawIntBits((float)d.y),Float.floatToRawIntBits((float)d.z),0)));return NativeSolarObjectChannels.writeOriginal(rows);}
        @Override public float scalar(int key){return Float.intBitsToFloat(channels().query(key).orElseThrow(()->new IllegalStateException("Unprovided selected Hammer Strike input "+Integer.toHexString(key))).xBits());}@Override public float selectDuration(NativeThermiteSourceTimeline.Work w,float authored){return authored;}
        void advance(){if(stopped)return;timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));if(!timeline.active())stopped=true;}void stop(){if(stopped)return;stopped=true;timeline.stopAll();materials.clear();}
        @Override public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){if(w.kind()==4){var definition=cast.batch.sourceDefinition(sequence,w.index());var cb=callbacks.computeIfAbsent(w.index(),k->cast.batch.createWork(definition,clock,scene).callbacks());cb.start08(w.index(),clock,elapsed);}else if(w.kind()==23){var cb=callbacks.computeIfAbsent(w.index(),k->auxiliary.create(w,clock));cb.start08(w.index(),clock,elapsed);}else if(w.kind()==16&&related.add(w.index())){if(sequence!=0x80C32D85)throw new IllegalStateException("Unexpected related Hammer actor");if(w.index()==3)cast.add(0x80D91E05,1,cast.simulationTime);else if(w.index()==4)cast.add(0x80D91D4E,2,cast.simulationTime);else if(w.index()!=7)throw new IllegalStateException("Unselected Hammer child");/* C37D7F is the selected related B11F effect (E456A519; source timer1.25s). Its native business host remains open; MC sprint/sweep/damage are explicit adapters, not this source query recovered. */}else if(w.kind()==5){if(!OVERRIDES.containsKey(key(sequence,w.index())))throw new IllegalStateException("Unstaged Hammer material");materials.put(w.index(),clock);}else if(w.kind()!=0&&w.kind()!=6&&w.kind()!=10&&w.kind()!=14&&w.kind()!=18&&w.kind()!=21)throw new IllegalStateException("Unselected Hammer work kind "+w.kind());}
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),clock);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materials.remove(w.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),clock);if(w.kind()==4)cast.batch.stopMcWork(this,w.index());if(w.kind()==5)materials.remove(w.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),c,dt);}@Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,boolean visible){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),c,visible);}@Override public void completed(){}
    }
    private static long key(int a,int b){return Integer.toUnsignedLong(a)<<32|Integer.toUnsignedLong(b);}private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
    private NativeHammerStrikePresentation(){}
}
