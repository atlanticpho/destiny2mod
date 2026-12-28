package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.StormsEdgeArrivalPacket;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** Original Storm arrival actor emitter groups, independently clocked from the recast
 * budget and body pose. An actual paid arrival admits these original emitters;
 * native actor creation and world placement remain explicit MC adapters. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeStormsEdgeParticlePresentation {
    private record Key(UUID owner,long session,long cast){}
    private static final class Accepted {
        final Key key;final NativeSolarMcSpace space;final Player owner;final StormsEdgeArrivalPacket event;final NativeSkillCastClock clock;
        final Set<Integer> startedWorks=new LinkedHashSet<>();
        boolean stopped,naturalEnd;String reason="active";int starts,ends,work8Starts,work8Ends,frames,records,missingChestFrames,missingSocket2Frames;
        Accepted(Key key,Player owner,StormsEdgeArrivalPacket event,double ordinal){this.key=key;this.owner=owner;this.event=event;space=new NativeSolarMcSpace(new Vec3(event.x(),event.y(),event.z()),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);clock=new NativeSkillCastClock(event.serverTick(),event.publishedTick(),ordinal);}
    }
    private static final Map<UUID,Key> LAST=new java.util.HashMap<>();
    private static final Map<Key,Accepted> ACCEPTED=new LinkedHashMap<>();
    private static final Map<Key,Cast> CASTS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    private static NativeSolarWork33.Pose chestLocal,palmLocal;
    static boolean enabled(){return NativeStormsEdgeParticleSourceAssetPins.RUNTIME_ADMITTED;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){for(var cast:CASTS.values())cast.close();CASTS.clear();ACCEPTED.clear();LAST.clear();level=actual;}}
    public static void receive(StormsEdgeArrivalPacket event){
        if(!enabled())return;sync();if(level==null||!(level.getEntity(event.ownerId())instanceof Player owner))return;
        var key=new Key(owner.getUUID(),event.sessionId(),event.castIdentity());var old=ACCEPTED.get(key);
        if(old!=null&&old.owner!=owner){retire(key,"owner_untracked");ACCEPTED.remove(key);old=null;}
        if(old!=null){if(event.naturalEnd())old.naturalEnd=true;else if(event.stopped())retire(key,"arrival_cancel");return;}
        // Source arrival IDs are monotonic for this owner in this world. A late
        // old START cannot recreate a previously rendered or cancelled burst.
        var last=LAST.get(key.owner());
        if(last!=null&&(last.session()>key.session()||last.session()==key.session()&&last.cast()>=key.cast()))return;
        LAST.put(key.owner(),key);
        if(event.stopped())return;
        var accepted=new Accepted(key,owner,event,NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
        ACCEPTED.put(key,accepted);
    }
    static Runnable preservePending(ClientLevel actual){
        if(actual==null||level!=actual)return()->{};
        var saved=new LinkedHashMap<>(ACCEPTED);var last=Map.copyOf(LAST);
        return()->{if(Minecraft.getInstance().level==actual){level=actual;ACCEPTED.putAll(saved);LAST.putAll(last);}};
    }
    static void install(NativeSolarGrenadeFactory.Resources actual,NativeStormsEdgeParticleScene.Prepared prepared){
        var restore=preservePending(Minecraft.getInstance().level);clear();restore.run();resources=Objects.requireNonNull(actual);
        if(enabled()){NativeStormsEdgeParticleScene.install(prepared);chestLocal=prepared.chest();palmLocal=prepared.palm();}
    }
    static void clear(){for(var cast:CASTS.values())cast.close();CASTS.clear();ACCEPTED.clear();LAST.clear();NativeStormsEdgeParticleScene.clear();NativeStormsEdgeSocketSource.clear();resources=null;level=null;chestLocal=palmLocal=null;}
    private static void retire(Key key,String reason){
        ACCEPTED.remove(key);
        closeCast(key);
    }
    private static void closeCast(Key key){
        var cast=CASTS.remove(key);
        if(cast!=null)cast.close();
    }
    static boolean hasPendingOrLive(){return !ACCEPTED.isEmpty();}
    static List<Cast> liveCasts(float partial){
        if(!hasPendingOrLive())return List.of();
        sync();if(!enabled()||resources==null||level==null)return List.of();
        double ordinal=NativeSkillClientClock.eventOrdinal(partial);
        for(var it=ACCEPTED.values().iterator();it.hasNext();){
            var accepted=it.next();
            
            double elapsed=accepted.clock.elapsedTicks(ordinal);
            // This selected MC actor host ends with the complete received
            // source body clock, not early when the server expiry arrives.
            if((accepted.naturalEnd||accepted.event.tracking())&&elapsed>=com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.SOURCE_END_TICKS){
                {it.remove();closeCast(accepted.key);}continue;
            }
            var entity=level.getEntity(accepted.event.ownerId());
            if(!(entity instanceof Player owner)||owner!=accepted.owner||!owner.isAlive()||owner.isRemoved()||owner.isSpectator()){
                {it.remove();closeCast(accepted.key);}continue;
            }
            // A native named socket cannot be replaced by the fixed actor origin.
            // The receipt clock keeps advancing while a real TP draw is absent.
            var cast=CASTS.get(accepted.key);
            if(cast==null){
                if(sourceChest(accepted)==null){accepted.missingChestFrames++;continue;}
                if(sourceSocket2(accepted)==null){accepted.missingSocket2Frames++;continue;}
                cast=new Cast(accepted);CASTS.put(accepted.key,cast);
            }
            cast.advance(elapsed/20.);
            accepted.starts=cast.scene.starts;accepted.ends=cast.scene.ends;
            accepted.work8Starts=cast.scene.work8Starts;accepted.work8Ends=cast.scene.work8Ends;
            if(!cast.scene.active()&&cast.batch.empty()){it.remove();closeCast(accepted.key);}
        }
        return List.copyOf(CASTS.values());
    }
    /** Actual collector consumption, not a synthetic sample or visual pass. */
    public static Map<String,Object> snapshot(Player owner){
        sync();var values=ACCEPTED.values().stream().filter(a->a.key.owner().equals(owner.getUUID())).toList();
        if(values.isEmpty())return Map.of("received",false);
        var a=values.getLast();var out=new LinkedHashMap<String,Object>();
        out.put("received",true);out.put("session",a.key.session());out.put("cast",a.key.cast());out.put("arrival_tick",a.event.serverTick());
        out.put("source_sequence","80C34AF5");out.put("source_work",3);out.put("particle","80C34A99");out.put("program","80C34A94");out.put("material","80C34A95");
        out.put("source_reader_version","245048");out.put("source_resource_version","245114");out.put("current245114_reader_verified",false);
        out.put("source_category",7);out.put("missing_current_TP_chest_frames",a.missingChestFrames);
        out.put("selected_source_works",new TreeSet<>(NativeStormsEdgeParticleScene.selectedWorks()));
        out.put("started_source_works",List.copyOf(a.startedWorks));out.put("near_source_work",8);out.put("near_particle","80C34AB7");
        out.put("near_program","80C34AB3");out.put("near_material","80C34AB6");out.put("near_source_geometry",1);
        out.put("near_source_mesh","80D8A0B6");out.put("near_source_work_starts",a.work8Starts);out.put("near_source_work_ends",a.work8Ends);
        out.put("missing_current_TP_socket2_frames",a.missingSocket2Frames);out.put("source_socket2",NativeStormsEdgeSocketSource.snapshot(owner));
        out.put("source_work_starts",a.starts);out.put("source_work_ends",a.ends);out.put("placement_refreshes",a.frames);out.put("effect_entries_on_refresh",a.records);
        out.put("stopped",a.stopped);out.put("reason",a.reason);out.put("visual_acceptance",false);return out;
    }
    private static NativeSolarWork33.Pose sourceChest(Accepted accepted){
        return sourceBody(accepted,GuardianPoseSockets.Socket.CHEST,chestLocal);
    }
    private static NativeSolarWork33.Pose sourceBody(Accepted accepted,GuardianPoseSockets.Socket socket,NativeSolarWork33.Pose local){
        if(level==null||!(level.getEntity(accepted.event.ownerId()) instanceof net.minecraft.client.player.AbstractClientPlayer owner)
                ||!owner.getUUID().equals(accepted.key.owner())||owner.isRemoved()||!owner.isAlive())return null;
        var view=GuardianPoseSockets.View.THIRD_PERSON;
        long frame=GuardianPoseSockets.frame();
        var draw=GuardianPoseSockets.current(owner,view,socket);
        if(draw.isEmpty()||draw.get().frame()!=frame||!NativeSolarMcSockets.matchesCurrentDraw(owner,view,socket))return null;
        if(!com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.ownsCompletedFrame(
                owner,accepted.key.session(),accepted.key.cast(),frame))return null;
        var event=accepted.event;
        var space=accepted.space;
        return NativeSolarMcSockets.phaseHandPose(owner,view,socket,space)
                .map(pose->NativeSolarSocketMath.compose(pose,local)).orElse(null);
    }
    private static NativeSolarWork33.Pose sourceSocket2(Accepted accepted){
        if(level==null||!(level.getEntity(accepted.event.ownerId()) instanceof net.minecraft.client.player.AbstractClientPlayer owner)
                ||!owner.getUUID().equals(accepted.key.owner())||owner.isRemoved()||!owner.isAlive())return null;
        var e=accepted.event;
        return NativeStormsEdgeSocketSource.currentPose(owner,accepted.key.session(),accepted.key.cast(),
            accepted.space);
    }
    static final class Cast implements NativeSolarMcParticleCollector.SequenceSource {
        final Accepted accepted;
        final NativeSolarGrenadeOwner.Identity id;
        final NativeSolarMcSpace space;
        final List<NativeSolarWork33.Pose> originPoses,axisPoses;
        final NativeSolarWorkClock.SharedRandom random;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final NativeStormsEdgeParticleScene scene;
        double simulationAge,frameAge,lastFrameAge=Double.NaN;
        float delta;boolean closed;
        Cast(Accepted accepted){
            this.accepted=accepted;var event=accepted.event;id=new NativeSolarGrenadeOwner.Identity(event.ownerId(),event.castIdentity());
            space=accepted.space;
            // Actor root remains at arrival even while the owner moves away.
            var facing=space.directionFromMc(Vec3.directionFromRotation(0,event.yaw()));
            float[] q=NativeSolarSpawnTransform.fromDirection(new float[]{(float)facing.x,(float)facing.y,(float)facing.z,0},
                    new float[]{0,0,1,0},resources.math());
            float[] origin={0,0,0,1};
            originPoses=List.of(new NativeSolarWork33.Pose(q,origin));
            var axes=NativeSolarRouteMath.axes(q);
            var selected=NativeSolarRouteMath.kind11Axes(axes[0],axes[1]);
            axisPoses=List.of(new NativeSolarWork33.Pose(NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(
                    selected[0],selected[1],resources.math()),origin));
            random=new NativeSolarWorkClock.SharedRandom((int)(event.sessionId()^event.castIdentity()));
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            scene=new NativeStormsEdgeParticleScene(this);
        }
        NativeSolarMcSpace space(){return space;}

        @Override public int sequence(){return NativeStormsEdgeParticleScene.SEQUENCE;}
        void recordStart(int index){accepted.startedWorks.add(index);}
        List<NativeSolarWork33.Pose> palmPoses(){
            var actual=sourceBody(accepted,GuardianPoseSockets.Socket.RIGHT_PALM,palmLocal);
            return actual==null?List.of():List.of(actual);
        }
        List<NativeSolarWork33.Pose> chestPoses(){
            var actual=sourceChest(accepted);return actual==null?List.of():List.of(actual);
        }
        List<NativeSolarWork33.Pose> socket2Poses(){var actual=sourceSocket2(accepted);return actual==null?List.of():List.of(actual);}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationAge);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();accepted.frames++;accepted.records+=batch.publishedEntries();}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return accepted.event.serverTick()/20.+frameAge;}
        void advance(double age){
            frameAge=Math.max(age,Double.isNaN(lastFrameAge)?age:lastFrameAge);delta=Double.isNaN(lastFrameAge)?0:(float)(frameAge-lastFrameAge);lastFrameAge=frameAge;
            long step=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
            while(simulationAge+1./60<=frameAge&&scene.active()){simulationAge+=1./60;scene.advance(step);}
            if(!scene.active())simulationAge=frameAge;
            batch.expireStoppedTails(sourceNow());
        }
        void close(){if(closed)return;closed=true;scene.close();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){
                // W2 reads both host clocks. W8 and both delayed pairs read host1.
                // Neither input resets when another actor or recast starts.
                var clock=NativeFistsSourceHostScalars.mcWorld(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
                return new NativeSolarParticleCpu.Inputs(clock.scalars(),Map.of(),Map.of(),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){
                // The selected MC arrival host is a point at the authoritative
                // anchor. The shared allocator replaces this initial bound with
                // bounds sampled from the original emitted records each frame.
                return new NativeSolarSourceInputs.Bounds(0,0,0,0);
            }
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private NativeStormsEdgeParticlePresentation(){}
}
