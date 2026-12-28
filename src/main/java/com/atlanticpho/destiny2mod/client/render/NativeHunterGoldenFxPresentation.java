package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Golden's own repeating held80C38CCC, attached to its actual captured model.
 * Source clocks, six Work4 definitions and two Work33 lights stay separate from
 * the short super-start flash and from independently owned shot/contact FX. */
final class NativeHunterGoldenFxPresentation {
    private static final Map<NativeSolarGrenadeOwner.Identity,Cast> CASTS=new LinkedHashMap<>();
    private record WorkInput(NativeSolarWork2.Definition definition,NativeSolarObjectExpressions.Program expression){}
    private record ChannelTemplate(int index,int key,float[] initial,int references){}
    private static final Map<Integer,WorkInput> WORK2=new LinkedHashMap<>();
    private static final Map<Integer,ChannelTemplate> CHANNELS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;private static NativeThermiteSourceTimeline.Plan sequence;private static ClientLevel level;
    /** Only a real recovered parent publisher may supply these optional ports.
     * A missing port gates its particle; it is never replaced with zero. */
    static BiFunction<Integer,Long,Map<String,float[]>> sourceChannelProvider;
    static boolean enabled(){return NativeHunterGoldenFxSourceAssetPins.RUNTIME_ADMITTED;}
    static void install(NativeSolarGrenadeFactory.Resources r)throws IOException {
        resources=r;
    }
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        if(!enabled())return;
        var sequences=assets.parameter("hunter_golden_fx_timeline").getAsJsonArray("sequences");
        sequence=new NativeThermiteSourceTimeline.Plan(sequences.get(0).getAsJsonObject());
        assets.installEmitters("hunter_golden_fx_emitters");
        var work2=assets.parameter("hunter_golden_fx_work2");
        for(var v:work2.getAsJsonArray("works")){var row=v.getAsJsonObject();WORK2.put(row.get("work").getAsInt(),
                new WorkInput(NativeSolarWork2.Definition.read(HexFormat.of().parseHex(row.get("raw112").getAsString())),
                        NativeSolarObjectExpressions.prepare(row.getAsJsonObject("expression"))));}
        for(var v:work2.getAsJsonArray("channels")){var row=v.getAsJsonObject();int index=row.get("index").getAsInt();
            float[] values=new float[4];
            for(int i=0;i<4;i++)values[i]=Float.intBitsToFloat(row.getAsJsonArray("initial_value_bits").get(i).getAsInt());
            CHANNELS.put(index,new ChannelTemplate(index,Integer.parseUnsignedInt(row.get("key").getAsString(),16),
                    values,row.get("initial_active_references").getAsInt()));}
        NativeHunterGoldenFxAuxiliary.lightDefinitions(assets);
        NativeHunterGoldenFxInputs.install(assets);
    }
    static void retireSources(){WORK2.clear();CHANNELS.clear();sequence=null;}
    static void clear(){for(var cast:CASTS.values())cast.close();CASTS.clear();resources=null;level=null;}
    private static void sync(){var mc=Minecraft.getInstance();
        if(level!=mc.level){for(var cast:CASTS.values())cast.close();CASTS.clear();level=mc.level;}
    }
    private static boolean firstPerson(AbstractClientPlayer owner){var mc=Minecraft.getInstance();return owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson();}
    static Set<NativeSolarGrenadeOwner.Identity> firstPersonIds(){
        if(CASTS.isEmpty())return Set.of();
        sync();if(resources==null||level==null)return Set.of();
        var result=new LinkedHashSet<NativeSolarGrenadeOwner.Identity>();
        for(var cast:CASTS.values())if(firstPerson(cast.owner))result.add(cast.id);
        return result;
    }
    static List<Cast> liveCasts(float partial){return liveCasts(partial,false);}
    static List<Cast> firstPersonCasts(float partial){return liveCasts(partial,true);}
    /** FP placements do not exist during the world pass. Consume the actual
     * same-frame held capture after hands, using the saved world camera. */
    private static List<Cast> liveCasts(float partial,boolean firstPerson){
        if(!enabled()||resources==null)return List.of();sync();var mc=Minecraft.getInstance();
        if(level==null)return List.of();
        var captures=NativeSkillHeldSourceCapture.current(firstPerson?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP);
        if(captures.isEmpty()&&CASTS.isEmpty())return List.of();
        for(var held:captures){if(!NativeHunterGoldenHeldSource.supports(held.inventoryHash())||!(level.getEntity(held.ownerId()) instanceof AbstractClientPlayer owner))continue;
            boolean fp=owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson();
            if(fp!=firstPerson||fp!=(held.view()==NativeSkillMeshAssets.View.FP))continue;
            var id=new NativeSolarGrenadeOwner.Identity(held.ownerId(),held.cast());
            var cast=CASTS.get(id);
            var space=cast==null?new NativeSolarMcSpace(held.cameraOrigin(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK):cast.space;
            var pose=NativeHunterGoldenHeldSource.fxBoneWorld(held,space);
            if(pose==null)continue;
            if(cast==null){
                NativeSkillClientClock.retain(id.owner(),id.cast(),NativeHunterGoldenFxPresentation.class,()->CASTS.containsKey(id));
                CASTS.put(id,new Cast(id,owner,held,partial,space,pose));
            }else cast.capture(held,pose);
        }
        for(var cast:List.copyOf(CASTS.values())){
            if(!cast.owner.isAlive()||cast.owner.isRemoved()||cast.owner.level()!=level){cast.close();CASTS.remove(cast.id);continue;}
            if(firstPerson(cast.owner)!=firstPerson)continue;
            cast.clockFrame=NativeSkillClientClock.frame(cast.id.owner(),cast.id.cast(),partial);
            double now=cast.clockFrame==null?(level.getGameTime()+partial)/20.:cast.clockFrame.serverSeconds();
            if(!NativeHunterGoldenHeldSource.ready(cast.id.owner(),cast.id.cast()))cast.phase.stop();
            cast.advance(now);
            if(cast.phase.stopped&&cast.batch.empty()&&cast.phase.auxiliary.released()){cast.close();CASTS.remove(cast.id);}
        }return CASTS.values().stream().filter(cast->firstPerson(cast.owner)==firstPerson).toList();
    }
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;final AbstractClientPlayer owner;final NativeSolarMcSpace space;
        final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();
        final NativeSolarWorkClock.SharedRandom random;final NativeHunterGoldenFxParticleScene.Batch batch;
        final NativeHunterGoldenFxInputs sourceInputs=new NativeHunterGoldenFxInputs();
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final Phase phase;
        NativeSkillClientClock.FrameTime clockFrame;double simulationTime;Matrix4f root;long poseFrame=-1;
        Cast(NativeSolarGrenadeOwner.Identity id,AbstractClientPlayer owner,NativeSkillHeldSourceCapture.Held held,float partial,NativeSolarMcSpace space,Matrix4f pose){
            this.id=id;this.owner=owner;this.space=space;
            random=new NativeSolarWorkClock.SharedRandom((int)(id.cast()^id.owner()));
            batch=new NativeHunterGoldenFxParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            clockFrame=NativeSkillClientClock.frame(id.owner(),id.cast(),partial);simulationTime=clockFrame==null?(level.getGameTime()+partial)/20.:clockFrame.serverSeconds();
            capture(held,pose);registry.publish(0,1,0,-1,0,null);phase=new Phase(this);phase.timeline.start(0);
        }
        void capture(NativeSkillHeldSourceCapture.Held held,Matrix4f pose){root=pose;poseFrame=held.frame();float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);var clock=NativeSkillClientClock.frame(id.owner(),id.cast(),partial);double now=clock==null?(level.getGameTime()+partial)/20.:clock.serverSeconds();sourceInputs.capture(owner,id.cast(),held.actionKind(),partial,now);}
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        int viewerActor(){return owner==Minecraft.getInstance().player?0:-1;}
        List<NativeSolarMcLightFrame.Input> lights(){return phase.auxiliary.lights();}
        List<NativeSolarMcScreenFrame.Input> screens(){return List.of();}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public float frameDeltaSeconds(float shared){return clockFrame==null?shared:clockFrame.deltaSeconds();}
        @Override public double frameSeconds(double shared){return clockFrame==null?shared:clockFrame.serverSeconds();}
        NativeSolarMcSpace space(){return space;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        void advance(double now){int remaining=2400;while(simulationTime+1./60<=now&&remaining-->0){simulationTime+=1./60;sourceInputs.advance(1f/60,simulationTime,phase.stopped);phase.advance();}batch.expireStoppedTails(sourceNow());}
        void close(){phase.stop();batch.clearMcWorld();}
        Map<String,float[]> supplied(){var values=new LinkedHashMap<String,float[]>();values.put("7BD4DFE7",sourceInputs.current());var extra=sourceChannelProvider==null?null:sourceChannelProvider.apply(id.owner(),id.cast());if(extra!=null)values.putAll(extra);return values;}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){var named=NativeSolarParticleCpu.namedRows(channels);float time=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],3);}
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
        final Cast cast;final int sequence=0x80C38CCC,scope=0,ordinal=0,actorId=0;
        final NativeThermiteSourceTimeline timeline;final NativeHunterGoldenFxParticleScene scene;final NativeHunterGoldenFxAuxiliary auxiliary;final NativeSolarRoutes routes;
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();final Map<Integer,NativeSolarWork2.Channel> localChannels=new LinkedHashMap<>();
        private record Pending(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){}
        private final Map<Integer,Pending> pending=new LinkedHashMap<>();boolean stopped;int revision;
        Phase(Cast cast){this.cast=cast;scene=new NativeHunterGoldenFxParticleScene(this,cast.batch);auxiliary=new NativeHunterGoldenFxAuxiliary(this);
            for(var row:CHANNELS.values())localChannels.put(row.index,new NativeSolarWork2.Channel(row.initial,row.references));
            routes=new NativeSolarRoutes(NativeHunterGoldenFxRouteSources.ROUTES,new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return mcPose().getFirst();}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){return socket(name);}
                @Override public float[] actorAttachmentPosition(){return null;}
            },resources.math());timeline=new NativeThermiteSourceTimeline(NativeHunterGoldenFxPresentation.sequence,actorId,this);
        }
        NativeSolarRoutes.Socket socket(int name){var rows=NativeHunterGoldenFxRouteSources.SOCKETS.rows().stream().filter(r->r.name28()==name).toList();
            return new NativeSolarRoutes.Socket(){
                @Override public boolean componentPresent(){return !rows.isEmpty();}
                @Override public boolean descriptorPresent(){return !rows.isEmpty();}
                @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){var found=new ArrayList<NativeSolarWork33.Pose>();for(var row:rows){if(found.size()>=capacity)break;if(row.poseSelector24()!=0)throw new IllegalStateException("Unadmitted Golden socket bone");found.add(NativeSolarSocketMath.compose(mcPose().getFirst(),row.local()));}return new NativeSolarRoutes.SocketSample(found,mcPose().getFirst());}
            };}
        List<NativeSolarWork33.Pose> mcPose(){if(cast.root==null||!stopped&&cast.poseFrame!=GuardianPoseSockets.frame())return List.of();var matrix=cast.root;var q=matrix.getUnnormalizedRotation(new Quaternionf()).normalize();var p=matrix.getTranslation(new Vector3f());var scale=matrix.getScale(new Vector3f());return List.of(new NativeSolarWork33.Pose(q.x,q.y,q.z,q.w, p.x,p.y,p.z,scale.x));}
        List<NativeSolarWork33.Pose> poses(int selector){if(mcPose().isEmpty())return List.of();revision++;return routes.refreshed(selector,0,25).stream().filter(p->(p.flags0()&1)!=0&&p.pose()!=null).map(NativeSolarLightView.RoutedPose::pose).toList();}
        List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return poses(selector);}
        float[] motion(){var velocity=cast.space.vectorFromMc(cast.owner.getDeltaMovement().scale(20));return new float[]{(float)velocity.x,(float)velocity.y,(float)velocity.z,0};}
        NativeSolarObjectChannels.Snapshot channels(){var rows=new ArrayList<NativeSolarObjectChannels.Row>();for(var row:CHANNELS.values())rows.add(new NativeSolarObjectChannels.Row(row.key,bits(localChannels.get(row.index).value)));for(var row:cast.supplied().entrySet()){float[] value=row.getValue();if(value==null||value.length!=4)throw new IllegalArgumentException("Actual Golden channel shape");for(float v:value)if(!Float.isFinite(v))throw new IllegalArgumentException("Nonfinite Golden channel");rows.add(new NativeSolarObjectChannels.Row(Integer.parseUnsignedInt(row.getKey(),16),bits(value)));}return NativeSolarObjectChannels.writeOriginal(rows);}
        boolean admitted(NativeThermiteSourceTimeline.Work work){var values=cast.supplied();return switch(work.index()){case 3->values.containsKey("7BD4DFE7");case 4->values.containsKey("BBE0B10F")&&values.containsKey("DB3D4788");default->true;};}
        void advance(){if(stopped)return;for(var row:List.copyOf(pending.values()))if(!mcPose().isEmpty()&&admitted(row.work)){pending.remove(row.work.index());start(row.work,row.clock,Math.max(0,row.clock.selectedDuration-NativeSolarWorkClock.ticksToSeconds(row.clock.remainingTicks)));}timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
        void stop(){if(stopped)return;stopped=true;timeline.stopAll();pending.clear();}
        @Override public float scalar(int key){return Float.intBitsToFloat(channels().query(key).orElseThrow().xBits());}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==4||work.kind()==33){if(mcPose().isEmpty()||!admitted(work)){pending.put(work.index(),new Pending(work,clock,elapsed));return;}}
            if(work.kind()==4){var cb=callbacks.get(work.index());if(cb==null){cb=cast.batch.createWork(cast.batch.sourceDefinition(sequence,work.index()),clock,scene).callbacks();callbacks.put(work.index(),cb);}cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==33){var cb=auxiliary.create(work,clock);callbacks.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);}
            else if(work.kind()==2){var data=Objects.requireNonNull(WORK2.get(work.index()));var cb=NativeSolarWork2.callbacks(data.definition,new NativeSolarWork2.Inputs(){
                @Override public void activateOriginalSourceChannel(int index,boolean enabled){}
                @Override public NativeSolarWork2.Channel originalOwnerChannel(int index){return Objects.requireNonNull(localChannels.get(index));}
                @Override public float[] evaluateOriginal9205(float[] progress){float aim=com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(cast.owner)?1:0;return data.expression.evaluate(Map.of("original_progress_input0",progress,"79FD498A",new float[]{aim,aim,aim,aim}));}
            });callbacks.put(work.index(),cb);cb.start08(work.index(),clock,elapsed);}
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){pending.remove(work.index());var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==4)cast.batch.stopMcWork(this,work.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30()&&(work.kind()==2||!mcPose().isEmpty()))cb.tick30(work.index(),clock,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(work.index(),clock,hidden);}
        @Override public void completed(){}
    }
    private static NativeSolarNamedGraph.Vec4 bits(float[] value){return new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(value[0]),Float.floatToRawIntBits(value[1]),Float.floatToRawIntBits(value[2]),Float.floatToRawIntBits(value[3]));}
    private NativeHunterGoldenFxPresentation(){}
}
