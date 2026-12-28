package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** Golden's original common C38C62/C38C69 activation subtree. Accepted action144
 * owns the MC start clock. The original particle resources, serial wait and
 * Work lifetimes remain separate from the later held actor and its READY. */
final class NativeHunterGoldenActivationPresentation {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    private static final int SEQUENCE=0x80C38C62;
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private static final Map<Integer,Long> SEEN=new HashMap<>();
    private static final Map<Integer,Set<Integer>> CPU_INPUTS=new LinkedHashMap<>();
    private static final Set<Integer> ADMITTED=new LinkedHashSet<>();
    private static final Set<Integer> AUXILIARY_WORKS=new LinkedHashSet<>();
    private static JsonObject flareSource;
    private static NativeSolarMcFlareRenderer.Definition flareDefinition;
    static NativeSolarMcFlareRenderer.Definition flareDefinition(){return flareDefinition;}
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeThermiteSourceTimeline.Plan timelineSource;
    private static NativeSolarRoutes.Definition routeSource;
    private static ClientLevel level;

    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException {
        resources=actual;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        loadSource(assets);
    }
    static void retireSources(){CPU_INPUTS.clear();ADMITTED.clear();AUXILIARY_WORKS.clear();flareSource=null;flareDefinition=null;timelineSource=null;routeSource=null;}
    /** Resource-only path also used by the source-reader preflight. */
    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        CPU_INPUTS.clear();ADMITTED.clear();AUXILIARY_WORKS.clear();flareSource=null;
        var admission=assets.parameter("hunter_golden_activation_admission");
        for(var value:admission.getAsJsonArray("admitted")){
            var row=value.getAsJsonObject();if(hex(row.get("sequence").getAsString())==SEQUENCE)ADMITTED.add(row.get("work").getAsInt());
        }
        for(var value:assets.parameter("hunter_golden_activation_auxiliary").getAsJsonArray("works")){
            var row=value.getAsJsonObject();if(hex(row.get("sequence").getAsString())!=SEQUENCE)continue;
            int index=row.get("work").getAsInt(),kind=row.get("kind").getAsInt();
            AUXILIARY_WORKS.add(index);if(kind==39)flareSource=row;
        }
        timelineSource=new NativeThermiteSourceTimeline.Plan(find(assets.parameter("hunter_golden_activation_timeline")));
        for(var row:assets.emitterDefinitions("hunter_golden_activation_emitters",(seq,work)->seq==SEQUENCE&&ADMITTED.contains(work),"hunter_golden_activation_geometry")){
            int index=row.workIndex();
            var required=new LinkedHashSet<Integer>();
            for(var particle:row.particles()){
                var definition=assets.particle(particle.particleTag());
                required.addAll(NativeBladeBarrageFlightInputs.requiredCpuChannels(assets.cpu(definition.requireSlot(0))));
            }
            CPU_INPUTS.put(index,Set.copyOf(required));
        }
        var source=find(assets.parameter("hunter_golden_activation_routes"));
        var groups=new ArrayList<NativeSolarRoutes.Group>();
        for(var value:source.getAsJsonArray("groups")){var row=value.getAsJsonObject();var f=row.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(row.get("offset").getAsInt(),f.get(0).getAsInt(),f.get(1).getAsInt(),f.get(2).getAsInt(),f.get(3).getAsInt(),f.get(4).getAsInt()));}
        var routes=new ArrayList<NativeSolarRoutes.Route>();
        for(var value:source.getAsJsonArray("routes")){var row=value.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(row.get("offset").getAsInt(),row.get("kind").getAsInt(),row.get("start").getAsInt(),row.get("count").getAsInt(),row.get("flags").getAsInt(),hex(row.get("name").getAsString()),row.get("actor").getAsInt()));}
        var flags=new ArrayList<Integer>();for(var value:source.getAsJsonArray("flags"))flags.add(value.getAsInt());
        routeSource=new NativeSolarRoutes.Definition(SEQUENCE,groups,routes,poses(source.getAsJsonArray("poses")),flags,poses(source.getAsJsonArray("external")));
        flareDefinition=assets.registerFlare(flareParameterTags(),flareElements());
    }
    private static JsonObject find(JsonObject source){for(var value:source.getAsJsonArray("sequences")){var row=value.getAsJsonObject();if(hex(row.get("sequence").getAsString())==SEQUENCE)return row;}throw new IllegalArgumentException("Golden own activation sequence missing");}
    static void clear(){for(var cast:CASTS.values())cast.close();CASTS.clear();SEEN.clear();resources=null;level=null;}
    static String[] flareParameterTags(){var rows=flareSource.getAsJsonArray("elements");var result=new String[rows.size()+1];result[0]=flareSource.get("main_parameters").getAsString();for(int i=0;i<rows.size();i++)result[i+1]=rows.get(i).getAsJsonObject().get("parameters").getAsString();return result;}
    static NativeSolarWork39.Element[] flareElements(){var rows=flareSource.getAsJsonArray("elements");var result=new NativeSolarWork39.Element[rows.size()];for(int i=0;i<rows.size();i++){var row=rows.get(i).getAsJsonObject();result[i]=new NativeSolarWork39.Element(hex(row.get("material").getAsString()),hex(row.get("parameters").getAsString()),row.get("flags").getAsInt());}return result;}
    private static boolean firstPerson(AbstractClientPlayer owner){var mc=Minecraft.getInstance();return owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson();}
    static Set<NativeSolarGrenadeOwner.Identity> firstPersonIds(){
        if(CASTS.isEmpty())return Set.of();var ids=new LinkedHashSet<NativeSolarGrenadeOwner.Identity>();for(var cast:CASTS.values())if(firstPerson(cast.owner))ids.add(cast.id);return ids;}
    static List<Cast> liveCasts(float partial){return liveCasts(partial,false);}
    static List<Cast> firstPersonCasts(float partial){return liveCasts(partial,true);}
    /** FP startup routes consume the actual hand publication after hands,
     * matching the existing Golden held path. No early fake capture is made. */
    private static List<Cast> liveCasts(float partial,boolean firstPerson){
        var mc=Minecraft.getInstance();if(resources==null)return List.of();
        if(level!=mc.level){for(var cast:CASTS.values())cast.close();CASTS.clear();SEEN.clear();level=mc.level;}
        if(level==null)return List.of();
        var actors=GuardianActionClient.actors(144);
        if(actors.isEmpty()&&CASTS.isEmpty())return List.of();
        for(var player:actors){
            if(GuardianActionClient.actionKind(player)!=144||!player.isAlive()||player.isRemoved())continue;
            long accepted=GuardianActionClient.actionInstance(player);
            if(!GuardianActionIdentity.valid(accepted)||!NativeSkillClientClock.bound(player.getId(),accepted))continue;
            var id=new NativeSolarGrenadeOwner.Identity(player.getId(),accepted);
            if(accepted<=SEEN.getOrDefault(id.owner(),0L))continue;
            float age=GuardianActionClient.actionTime(player,partial);
            if(!Float.isFinite(age)||age<0)continue;
            double now=NativeSkillClientClock.serverTicks(id.owner(),id.cast(),partial)/20.;
            NativeSkillClientClock.retain(id.owner(),id.cast(),NativeHunterGoldenActivationPresentation.class,()->CASTS.containsKey(id));
            CASTS.put(id,new Cast(id,player,now-age/20.));
            SEEN.put(id.owner(),accepted);
        }
        for(var cast:List.copyOf(CASTS.values())){
            if(!cast.owner.isAlive()||cast.owner.isRemoved()||cast.owner.level()!=level||level.getEntity(cast.id.owner())!=cast.owner){cast.close();CASTS.remove(cast.id);continue;}
            if(firstPerson(cast.owner)!=firstPerson)continue;
            cast.clockFrame=NativeSkillClientClock.frame(cast.id.owner(),cast.id.cast(),partial);
            if(cast.clockFrame==null)continue;
            cast.advance(cast.clockFrame.serverSeconds());
            if(!cast.phase.timeline.active()&&cast.batch.empty()&&cast.phase.auxiliary.released()){cast.close();CASTS.remove(cast.id);}
        }
        return CASTS.values().stream().filter(cast->firstPerson(cast.owner)==firstPerson).toList();
    }

    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final AbstractClientPlayer owner;final NativeSolarMcSpace space;
        final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();
        final NativeSolarWorkClock.SharedRandom random;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final Phase phase;
        NativeSkillClientClock.FrameTime clockFrame;double simulationTime;
        Cast(NativeSolarGrenadeOwner.Identity id,AbstractClientPlayer owner,double acceptedStart){
            this.id=id;this.owner=owner;space=new NativeSolarMcSpace(owner.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            random=new NativeSolarWorkClock.SharedRandom((int)(id.owner()^id.cast()));
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            simulationTime=acceptedStart;registry.publish(1,2,0,-1,0,null);phase=new Phase(this);phase.timeline.start(0);
        }
        NativeSolarMcSpace space(){return space;}
        int viewerActor(){return owner==Minecraft.getInstance().player?1:-1;}
        List<NativeSolarMcLightFrame.Input> lights(){return phase.auxiliary.lights();}
        List<NativeSolarMcScreenFrame.Input> screens(){return phase.auxiliary.screens();}
        List<NativeSolarWork39Render.Collected> flares(){return phase.auxiliary.flares();}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float shared){return clockFrame==null?0:clockFrame.deltaSeconds();}
        @Override public double frameSeconds(double shared){return clockFrame==null?simulationTime:clockFrame.serverSeconds();}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        void advance(double now){
            int remaining=2400;
            while(simulationTime+1./60<=now&&phase.timeline.active()&&remaining-->0){simulationTime+=1./60;phase.advance();}
            if(!phase.timeline.active())simulationTime=Math.max(simulationTime,now);
            batch.expireStoppedTails(sourceNow());
        }
        void close(){phase.destroy();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=new HashMap<String,Float>();for(var row:channels.rows())named.put(CHANNEL_HEX.toHexDigits(row.name()),Float.intBitsToFloat(row.value().xBits()));float now=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,now,1,now),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){var mc=Minecraft.getInstance();return owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson()?1:0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return (value&mask&0x78)!=0;}
        }
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
        final Cast cast;final NativeSolarRoutes routes;final NativeSolarWarlockMeleeParticleScene scene;final NativeThermiteSourceTimeline timeline;
        final NativeSolarWarlockMeleeAuxiliary auxiliary;
        final Map<Integer,NativeSolarWork4> works=new LinkedHashMap<>();
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> auxiliaryCallbacks=new LinkedHashMap<>();
        final Map<Integer,Pending> pending=new LinkedHashMap<>();
        final Map<Integer,List<NativeSolarWork33.Pose>> terminal=new LinkedHashMap<>();
        NativeSolarWork33.Pose ownerPose;int revision;boolean destroyed;
        private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){}
        Phase(Cast cast){this.cast=cast;ownerPose=ownerPose();
            routes=new NativeSolarRoutes(routeSource,new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return Phase.this.ownerPose;}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public float[] actorAttachmentPosition(){return null;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return socket(name,selector);}
            },resources.math());scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);
            auxiliary=new NativeSolarWarlockMeleeAuxiliary(new NativeSolarWarlockMeleeAuxiliary.Host(){
                @Override public NativeSolarGrenadeFactory.Resources resource(){return resources;}
                @Override public int sequence(){return SEQUENCE;}
                @Override public int actorId(){return Phase.this.actorId();}
                @Override public long sourceNow(){return cast.sourceNow();}
                @Override public List<NativeSolarWork33.Pose> poses(int selector){return particlePoses(selector,"");}
                @Override public NativeSolarObjectChannels.Snapshot channels(){return Phase.this.channels();}
                @Override public NativeSolarMcSpace space(){return cast.space;}
                @Override public int ownerViewClass(){return cast.inputs.ownerViewClass();}
                @Override public int ownerViewMask(){return cast.inputs.ownerViewMask();}
                @Override public int sourceWrapper(){return SEQUENCE;}
            });
            timeline=new NativeThermiteSourceTimeline(timelineSource,cast.random.state(),this);
        }
        void advance(){for(var entry:List.copyOf(pending.values()))if(ready(entry.work.index())){pending.remove(entry.work.index());start(entry.work,entry.clock,Math.max(0,entry.clock.selectedDuration-NativeSolarWorkClock.ticksToSeconds(entry.clock.remainingTicks)));}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
        void destroy(){if(destroyed)return;timeline.stopAll();pending.clear();for(var work:works.values())work.stopOriginalSlot28();destroyed=true;}
        NativeSolarWork33.Pose ownerPose(){float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);var p=cast.space.positionFromMc(cast.owner.getPosition(partial));float yaw=Mth.rotLerp(partial,cast.owner.yBodyRotO,cast.owner.yBodyRot);var d=cast.space.directionFromMc(new Vec3(-Math.sin(Math.toRadians(yaw)),0,Math.cos(Math.toRadians(yaw))));var q=new Quaternionf().rotationTo(1,0,0,(float)d.x,(float)d.y,(float)d.z);return new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)p.x,(float)p.y,(float)p.z,1);}
        NativeSolarRoutes.Socket socket(int name,int selector){
            // C3ACBF pose0 is the source root; 11/22 use the already rendered
            // MC torso/right-hand adapter. The unprovided CD887E07 joint stays
            // absent. The native local SRT is always retained.
            var matches=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(row->row.name28()==name&&row.condition20()==0).toList();
            boolean supported=selector==0&&(name==0x973771A3||name==0x6DFE676D||name==0xBB30B1A8)&&matches.size()==1;
            return new NativeSolarRoutes.Socket(){
                @Override public boolean componentPresent(){return !cast.owner.isRemoved();}
                @Override public boolean descriptorPresent(){return supported;}
                @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                    if(!supported||capacity<=0)return socketSample(Phase.this.ownerPose,List.of());
                    var local=matches.getFirst().local();
                    if(name==0x973771A3)return new NativeSolarRoutes.SocketSample(List.of(NativeSolarSocketMath.compose(Phase.this.ownerPose,local)),null);
                    var mc=Minecraft.getInstance();var view=cast.owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                    var socket=name==0x6DFE676D?GuardianPoseSockets.Socket.CHEST:GuardianPoseSockets.Socket.RIGHT_HAND;
                    if(!NativeSolarMcSockets.phaseHandBelongsToCast(cast.owner,view,socket,cast.id.cast(),144))return socketSample(Phase.this.ownerPose,List.of());
                    var actual=NativeSolarMcSockets.phaseHandPose(cast.owner,view,socket,cast.space);
                    return socketSample(Phase.this.ownerPose,actual.map(p->List.of(NativeSolarSocketMath.compose(p,local))).orElse(List.of()));
                }
            };
        }
        boolean ready(int index){if(!ADMITTED.contains(index))return false;var channels=channels();for(int key:CPU_INPUTS.get(index))if(channels.query(key).isEmpty())return false;for(var value:cast.batch.sourceDefinition(SEQUENCE,index).particles())for(int selector:value.selectors())if(particlePoses(selector,"").isEmpty())return false;return true;}
        @Override public Object identity(){return this;}
        @Override public int scope(){return 0;}
        @Override public int sequence(){return SEQUENCE;}
        @Override public int actorId(){return 1;}
        @Override public long sourceNow(){return cast.sourceNow();}
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
        private NativeSolarObjectChannels.Snapshot channels;
        private double physicsSampleTick = Double.NaN;

        @Override public NativeSolarObjectChannels.Snapshot channels() {
            if (physicsSampleTick != cast.owner.tickCount) {
                // 5C6FEDF6 samples the controlled body's measured linear speed.
                var owner = cast.owner;
                float x = (float) NativeSkillMetric.sourceUnits((owner.getX() - owner.xo) * 20.0);
                float y = (float) NativeSkillMetric.sourceUnits((owner.getZ() - owner.zo) * 20.0);
                float z = (float) NativeSkillMetric.sourceUnits((owner.getY() - owner.yo) * 20.0);
                float speed = resources.math().squareRoot(x*x + y*y + z*z);
                var value = com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(speed));
                channels = NativeSolarObjectChannels.writeOriginal(List.of(new NativeSolarObjectChannels.Row(0x5C6FEDF6,value)));
                physicsSampleTick = owner.tickCount;
            }
            return channels;
        }
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){if(!timeline.active())return terminal.getOrDefault(selector,List.of());ownerPose=ownerPose();revision++;var result=routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0&&p.pose()!=null).map(NativeSolarLightView.RoutedPose::pose).toList();if(!result.isEmpty())terminal.put(selector,result);return result;}
        @Override public float[] motion(){var v=cast.space.vectorFromMc(cast.owner.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
        @Override public float scalar(int key){throw new IllegalArgumentException("Unknown Golden activation input "+Integer.toHexString(key));}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==0)return;
            if(AUXILIARY_WORKS.contains(work.index())){
                var callback=auxiliaryCallbacks.computeIfAbsent(work.index(),index->auxiliary.create(work,clock));
                callback.start08(work.index(),clock,elapsed);return;
            }
            if(work.kind()!=4)throw new IllegalArgumentException("Unadmitted Golden startup Work kind");
            if(!ready(work.index())){pending.put(work.index(),new Pending(work,clock));return;}
            var state=works.computeIfAbsent(work.index(),index->{return cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,index),clock,scene);});
            state.callbacks().start08(work.index(),clock,elapsed);
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var state=works.get(work.index());if(state!=null)state.callbacks().end10(work.index(),clock);var cb=auxiliaryCallbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var state=works.get(work.index());if(state!=null)state.callbacks().stop18(work.index(),clock);var cb=auxiliaryCallbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var state=works.get(work.index());if(state!=null&&state.callbacks().hasTick30())state.callbacks().tick30(work.index(),clock,dt);var cb=auxiliaryCallbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var state=works.get(work.index());if(state!=null)state.callbacks().visibility48(work.index(),clock,hidden);var cb=auxiliaryCallbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
        @Override public void completed(){}
    }
    /** B9EAF0's FEEDF00D branch calls B9D2B0 to write the real socket
     * owner's pose, then returns zero. E2608D copies that invalid cache pose
     * and E26140 clears bit0. This never supplies a valid root as a hand. */
    static NativeSolarRoutes.SocketSample socketSample(NativeSolarWork33.Pose actualOwner,List<NativeSolarWork33.Pose> actualSockets){return new NativeSolarRoutes.SocketSample(actualSockets,Objects.requireNonNull(actualOwner));}
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static List<NativeSolarWork33.Pose> poses(JsonArray values){var result=new ArrayList<NativeSolarWork33.Pose>();for(var value:values){var bits=value.getAsJsonArray();float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat((int)bits.get(i).getAsLong());p[i]=Float.intBitsToFloat((int)bits.get(i+4).getAsLong());}result.add(new NativeSolarWork33.Pose(q,p));}return result;}
    private NativeHunterGoldenActivationPresentation(){}
}
