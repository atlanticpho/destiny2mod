package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/** Original BDCA particle subtree. START's paid server timestamp is an explicit
 * MC clock adapter; the original action108 zero offset is not inferred. */
final class NativeWellBdcaScene extends NativeWellOfRadianceParticles.Cast {
    static final int SEQUENCE=0x80C3BDCA;
    private static final Set<Integer> WORKS=Set.of(2,3,5,6,9,13,14,15,16,18,20,21,22,23,24);
    private static NativeSolarGrenadeFactory.Resources resources;
    private static NativeThermiteSourceTimeline.Plan timelinePlan;
    private static NativeSolarRoutes.Definition routeSource;
    private record Part(String material,int stage){}
    private record Body(NativeHudCurve curve,List<Part> parts){}
    private static final Map<Integer,Body> BODY=new LinkedHashMap<>();
    private static final Map<Integer,NativeSolarWork33.Pose> LOCALS=new LinkedHashMap<>();
    static void install(NativeSolarGrenadeFactory.Resources actual,NativeSolarMcMeshRenderer meshes)throws IOException {
        resources=actual;
        for(var body:BODY.values())for(var part:body.parts())meshes.prepareBodyPass(part.material(),part.stage());
    }
    /** Same pure source-reader path used by the offline resource preflight. */
    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        LOCALS.clear();
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"well_bdca_auxiliary");
        BODY.clear();var body=assets.parameter("well_bdca_body_overlays");
        for(var value:body.getAsJsonArray("works")){
            var row=value.getAsJsonObject();int index=row.get("work").getAsInt();
            var parts=new ArrayList<Part>();
            for(var part:row.getAsJsonArray("materials")){
                var binding=part.getAsJsonObject();
                parts.add(new Part(binding.get("material").getAsString(),binding.get("stage").getAsInt()));
            }
            BODY.put(index,new Body(new NativeHudCurve(row.getAsJsonObject("strength").getAsJsonObject("expression")),List.copyOf(parts)));
        }
        var timelineSource=assets.parameter("well_bdca_particles_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        timelinePlan=new NativeThermiteSourceTimeline.Plan(timelineSource);
        assets.installEmitters("well_bdca_emitters","well_bdca_geometry");
        var sockets=assets.parameter("well_bdca_sockets");
        for(var value:sockets.getAsJsonArray("rows")){
            var row=value.getAsJsonObject();int name=hex(row.get("name").getAsString()),selector=row.get("pose_selector").getAsInt();
            NativeSolarSockets.Row source=null;
            for(var r:NativeSolarSocketSources.require(0x80C3ACBF).rows())if(r.name28()==name&&r.poseSelector24()==selector){source=r;break;}
            if(source==null)throw new java.util.NoSuchElementException("No value present");
            LOCALS.put(name,source.local());
        }
        var data=assets.parameter("well_bdca_routes").getAsJsonArray("sequences").get(0).getAsJsonObject();
        var groups=new ArrayList<NativeSolarRoutes.Group>();
        for(var value:data.getAsJsonArray("groups")){var row=value.getAsJsonObject();var f=row.getAsJsonArray("fields");groups.add(new NativeSolarRoutes.Group(row.get("offset").getAsInt(),f.get(0).getAsInt(),f.get(1).getAsInt(),f.get(2).getAsInt(),f.get(3).getAsInt(),f.get(4).getAsInt()));}
        var routes=new ArrayList<NativeSolarRoutes.Route>();
        for(var value:data.getAsJsonArray("routes")){var row=value.getAsJsonObject();routes.add(new NativeSolarRoutes.Route(row.get("offset").getAsInt(),row.get("kind").getAsInt(),row.get("start").getAsInt(),row.get("count").getAsInt(),row.get("flags").getAsInt(),hex(row.get("name").getAsString()),row.get("actor").getAsInt()));}
        var flags=new ArrayList<Integer>();for(var f:data.getAsJsonArray("flags"))flags.add(f.getAsInt());
        routeSource=new NativeSolarRoutes.Definition(SEQUENCE,groups,routes,poses(data.getAsJsonArray("poses")),flags,poses(data.getAsJsonArray("external")));
    }
    static void detach(){resources=null;}
    static void clearSource(){timelinePlan=null;routeSource=null;LOCALS.clear();BODY.clear();}
    final NativeSolarGrenadeOwner.Identity id;
    final AbstractClientPlayer owner;
    final NativeSolarMcSpace space;
    final NativeSolarWorkClock.SharedRandom random;
    final NativeSolarWarlockMeleeParticleScene.Batch batch;
    final com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry registry=new com.atlanticpho.destiny2mod.ability.NativeSolarActorState.Registry();
    final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
    final Phase phase;
    double simulationTime,frameTime,lastFrameTime=Double.NaN;
    float delta;
    boolean ended;
    NativeWellBdcaScene(NativeSolarGrenadeOwner.Identity id,AbstractClientPlayer owner,
            com.atlanticpho.destiny2mod.network.WellOfRadianceFxPacket start){
        this.id=id;this.owner=owner;space=new NativeSolarMcSpace(start.point(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        random=new NativeSolarWorkClock.SharedRandom((int)(id.owner()^id.cast()));
        batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
        registry.publish(1,2,0,0,0x80C2F62B,null);
        simulationTime=start.acceptedStart()/20.;phase=new Phase(this);phase.timeline.start(0);
    }
    @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
    @Override public NativeSkillParticleBatch particles(){return batch;}
    @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
    @Override public float frameDeltaSeconds(float ignored){return delta;}
    @Override public double frameSeconds(double ignored){return frameTime;}
    @Override NativeSolarMcSpace space(){return space;}
    long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
    @Override void advance(double now){
        if(!Double.isFinite(now))throw new IllegalArgumentException("Actual paid Well source time required");
        frameTime=Math.max(now,Double.isNaN(lastFrameTime)?now:lastFrameTime);
        delta=Double.isNaN(lastFrameTime)?0:(float)(frameTime-lastFrameTime);lastFrameTime=frameTime;
        while(simulationTime+1./60<=frameTime&&phase.timeline.active()){
            simulationTime+=1./60;phase.timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        }
        if(!phase.timeline.active())simulationTime=frameTime;
        batch.expireStoppedTails(sourceNow());
    }
    int viewerActor(){return owner==Minecraft.getInstance().player?1:0;}
    List<NativeSolarMcLightFrame.Input> lights(){return phase.auxiliary.lights();}
    List<NativeSolarMcScreenFrame.Input> screens(){return phase.auxiliary.screens();}
    record BodyOverlay(NativeWellBdcaScene cast,int work,int sourceStage,String material,Map<String,float[]> inputs){}
    List<BodyOverlay> bodyOverlays(){
        var result=new ArrayList<BodyOverlay>();
        for(var entry:phase.materialClocks.entrySet()){
            var source=Objects.requireNonNull(BODY.get(entry.getKey()));var clock=entry.getValue();
            float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;
            var inputs=new LinkedHashMap<String,float[]>();NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);
            float strength=source.curve().evaluateScalar(age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",strength);
            for(var part:source.parts())result.add(new BodyOverlay(this,entry.getKey(),part.stage(),part.material(),inputs));
        }
        return result;
    }
    boolean hasBodySurface(){return !phase.materialClocks.isEmpty();}
    boolean drained(){return !phase.timeline.active()&&batch.empty()&&phase.auxiliary.released();}
    @Override void close(){phase.timeline.stopAll();batch.clearMcWorld();}
    private final class Inputs implements NativeSolarMcParticleScene.Inputs {
        @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){
            return cpuInputs(cpu,channels,dt,null,0);
        }
        @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,
                float dt,NativeSolarSourceInputs.Bounds bounds,int flags){
            float time=(float)simulationTime;
            return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),particleChannels(cpu,channels,bounds,flags),
                    Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());
        }
        @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound locations){
            if(cpu.channelKeys().contains(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE))
                return NativeFistsSourceBounds.current(cpu,locations,resources.math());
            return bounds(cpu,locations.birthInputs());
        }
        @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],0);}
        @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
        @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
        @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
        @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node child){return 0;}
        @Override public int ownerViewClass(){return 0;}
        @Override public int ownerViewMask(){return 255;}
        @Override public boolean forceVisible(int a,int b){return(a&b&0x78)!=0;}
    }
    static final class Phase implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
        final NativeWellBdcaScene cast;
        final NativeSolarRoutes routes;
        final NativeSolarWarlockMeleeParticleScene scene;
        final NativeSolarWarlockMeleeAuxiliary auxiliary;
        final NativeThermiteSourceTimeline timeline;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        final Map<Integer,List<NativeSolarWork33.Pose>> terminal=new HashMap<>();
        private static final NativeSolarObjectChannels.Snapshot CHANNELS=NativeSolarObjectChannels.writeOriginal(List.of());
        final Set<Integer> started=new LinkedHashSet<>();
        final Set<Integer> auxiliaryStarted=new LinkedHashSet<>();
        final Map<Integer,NativeSolarWorkClock.State> materialClocks=new LinkedHashMap<>();
        NativeSolarWork33.Pose ownerPose;int revision;
        Phase(NativeWellBdcaScene cast){this.cast=cast;ownerPose=actualOwner();
            routes=new NativeSolarRoutes(routeSource,new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return ownerPose;}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public float[] actorAttachmentPosition(){return null;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){
                    if(selector!=0||!LOCALS.containsKey(name))throw new IllegalArgumentException("Unprovided Well BDCA named socket");
                    return new NativeSolarRoutes.Socket(){
                        @Override public boolean componentPresent(){return !cast.owner.isRemoved();}
                        @Override public boolean descriptorPresent(){return true;}
                        @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){
                            var view=cast.owner==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                            var socket=name==0x6DFE676D?GuardianPoseSockets.Socket.CHEST:GuardianPoseSockets.Socket.RIGHT_HAND;
                            if(capacity<=0||GuardianPoseSockets.current(cast.owner,view,socket).isEmpty())return new NativeSolarRoutes.SocketSample(List.of(),ownerPose);
                            var pose=NativeSolarMcSockets.phaseHandPose(cast.owner,view,socket,cast.space);
                            return new NativeSolarRoutes.SocketSample(pose.map(p->List.of(NativeSolarSocketMath.compose(p,LOCALS.get(name)))).orElse(List.of()),ownerPose);
                        }
                    };
                }
            },resources.math());scene=new NativeSolarWarlockMeleeParticleScene(this,cast.batch);
            auxiliary=new NativeSolarWarlockMeleeAuxiliary(new NativeSolarWarlockMeleeAuxiliary.Host(){
                @Override public NativeSolarGrenadeFactory.Resources resource(){return resources;}
                @Override public int sequence(){return SEQUENCE;}
                @Override public int actorId(){return 1;}
                @Override public long sourceNow(){return cast.sourceNow();}
                @Override public List<NativeSolarWork33.Pose> poses(int selector){return particlePoses(selector,"");}
                @Override public NativeSolarLightView.RoutedPose screenPlacement(int selector,int mode){
                    ownerPose=actualOwner();
                    revision++;
                    return routes.screenPlacement(selector,mode);
                }
                @Override public NativeSolarObjectChannels.Snapshot channels(){return Phase.this.channels();}
                @Override public NativeSolarMcSpace space(){return cast.space;}
                @Override public int ownerViewClass(){return cast.inputs.ownerViewClass();}
                @Override public int ownerViewMask(){return cast.inputs.ownerViewMask();}
                @Override public int sourceWrapper(){return 0x80C2F62B;}
            });
            timeline=new NativeThermiteSourceTimeline(timelinePlan,cast.random.state(),this);
        }
        NativeSolarWork33.Pose actualOwner(){
            float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            var position=cast.space.positionFromMc(cast.owner.getPosition(partial));
            float yaw=Mth.rotLerp(partial,cast.owner.yBodyRotO,cast.owner.yBodyRot);
            var direction=cast.space.directionFromMc(new net.minecraft.world.phys.Vec3(-Math.sin(Math.toRadians(yaw)),0,Math.cos(Math.toRadians(yaw))));
            var q=new Quaternionf().rotationTo(1,0,0,(float)direction.x,(float)direction.y,(float)direction.z);
            return new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, (float)position.x,(float)position.y,(float)position.z,1);
        }
        @Override public Object identity(){return this;}
        @Override public int scope(){return 1;}
        @Override public int sequence(){return SEQUENCE;}
        @Override public int actorId(){return 1;}
        @Override public long sourceNow(){return cast.sourceNow();}
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return cast.inputs;}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return CHANNELS;}
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){
            ownerPose=actualOwner();revision++;
            var result=routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0).map(p->Objects.requireNonNull(p.pose())).toList();
            if(!result.isEmpty())terminal.put(selector,result);
            return result;
        }
        @Override public float[] motion(){var v=cast.space.vectorFromMc(cast.owner.getDeltaMovement().scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
        @Override public float scalar(int key){throw new IllegalArgumentException("Unprovided original Well BDCA channel "+Integer.toHexString(key));}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float duration){return duration;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==5){if(!BODY.containsKey(work.index()))throw new IllegalArgumentException("Unselected Well body work");materialClocks.put(work.index(),clock);return;}
            if(work.kind()==23||work.kind()==33){auxiliaryStarted.add(work.index());var cb=callbacks.computeIfAbsent(work.index(),key->auxiliary.create(work,clock));cb.start08(work.index(),clock,elapsed);return;}
            if(work.kind()!=4)throw new IllegalArgumentException("Unselected Well BDCA callback "+work.kind());
            started.add(work.index());
            var cb=callbacks.computeIfAbsent(work.index(),key->
                    cast.batch.createWork(cast.batch.sourceDefinition(SEQUENCE,key),clock,scene).callbacks());
            cb.start08(work.index(),clock,elapsed);
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),state);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==5)materialClocks.remove(work.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),state);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());if(work.kind()==5)materialClocks.remove(work.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),state,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),state,hidden);}
        @Override public void completed(){}
    }
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    private static List<NativeSolarWork33.Pose> poses(JsonArray values){var result=new ArrayList<NativeSolarWork33.Pose>();for(var value:values){var bits=value.getAsJsonArray();float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat((int)bits.get(i).getAsLong());p[i]=Float.intBitsToFloat((int)bits.get(i+4).getAsLong());}result.add(new NativeSolarWork33.Pose(q,p));}return result;}
}
