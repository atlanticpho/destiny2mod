package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.ArcboltLifecyclePacket;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
/** Original primary W5/7. The real MC carrier supplies placement/lifetime; native creator and chain remain unresolved. */
public final class NativeArcboltPresentation {
    private record Key(UUID owner,long cast){}
    private static final class Accepted {
        final Key key;ArcboltLifecyclePacket release,terminal;NativeSkillCastClock clock;
        String reason="awaiting_release";int starts,ends,stops;
        Accepted(Key key){this.key=key;}
    }
    // Only the network identity survives retirement. Keep duplicate suppression out of the frame loop.
    private static Map<UUID,Long> retired=new HashMap<>();
    private static final Map<Key,Accepted> ACCEPTED=new LinkedHashMap<>();
    private static final Map<Accepted,Cast> CASTS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    static boolean enabled(){return NativeArcboltSourceAssetPins.RUNTIME_ADMITTED;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();retired=new HashMap<>();level=actual;}}
    public static void receive(ArcboltLifecyclePacket p){if(!enabled())return;sync();if(level==null)return;var key=new Key(p.ownerUuid(),p.castIdentity());if(key.cast()<=retired.getOrDefault(key.owner(),0L)&&!ACCEPTED.containsKey(key))return;var a=ACCEPTED.computeIfAbsent(key,Accepted::new);
        if(a.release!=null&&(!a.release.projectileUuid().equals(p.projectileUuid())||a.release.projectileId()!=p.projectileId()))return;
        double ordinal=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if(p.phase()==ArcboltLifecyclePacket.STOP){a.terminal=p;retire(key);return;}
        if(p.phase()==ArcboltLifecyclePacket.RELEASE){if(a.release==null){a.release=p;a.clock=new NativeSkillCastClock(p.birthTick(),p.publicationTick(),ordinal);a.reason="active_primary";}else a.clock.observePublication(p.publicationTick(),ordinal);}
        else {if(a.terminal==null||p.publicationTick()>=a.terminal.publicationTick())a.terminal=p;}
    }
    static Runnable preservePending(ClientLevel actual){if(actual==null||level!=actual)return()->{};var saved=new LinkedHashMap<>(ACCEPTED);var done=retired;return()->{if(Minecraft.getInstance().level==actual){level=actual;ACCEPTED.putAll(saved);retired=done;}};}
    static void install(NativeSolarGrenadeFactory.Resources value)throws IOException{var restore=preservePending(Minecraft.getInstance().level);clear();restore.run();resources=Objects.requireNonNull(value);}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();retired=new HashMap<>();resources=null;level=null;}
    private static void retire(Key key){var c=CASTS.remove(ACCEPTED.remove(key));if(c!=null)c.close();retired.merge(key.owner(),key.cast(),Math::max);}
    static boolean hasPendingOrLive(){
        return !ACCEPTED.isEmpty();
    }
    static List<Cast> liveCasts(float partial){
        if(!hasPendingOrLive())return List.of();sync();if(!enabled()||resources==null||level==null)return List.of();double ordinal=NativeSkillClientClock.eventOrdinal(partial);
        for(var a:List.copyOf(ACCEPTED.values())){var owner=a.release==null?null:level.getEntity(a.release.ownerId());
            if(owner==null){
                if(CASTS.containsKey(a)||a.terminal!=null&&level.getGameTime()-a.terminal.publicationTick()>com.atlanticpho.destiny2mod.ability.NativeArcboltEvents.TRACKING_TAIL)retire(a.key);
                continue;
            }
            if(!owner.getUUID().equals(a.key.owner())||!owner.isAlive()||owner.isRemoved()){retire(a.key);continue;}
            var c=CASTS.computeIfAbsent(a,Cast::new);c.advance(a.clock.elapsedTicks(ordinal)/20.,partial);a.starts=c.scene.starts;a.ends=c.scene.ends;a.stops=c.scene.stops;
            if(!c.scene.active()&&c.batch.empty())retire(a.key);
        }return List.copyOf(CASTS.values());
    }
    public static List<Map<String,Object>> snapshot(){sync();var out=new ArrayList<Map<String,Object>>();for(var a:ACCEPTED.values()){
        var r=new LinkedHashMap<String,Object>();r.put("owner_uuid",a.key.owner().toString());r.put("cast",a.key.cast());r.put("release",a.release);r.put("terminal",a.terminal);r.put("sequence","80C35902");r.put("source_works",List.of(5,7));r.put("starts",a.starts);r.put("ends",a.ends);r.put("stops",a.stops);r.put("elapsed_ticks",a.clock==null?0:a.clock.lastElapsedTicks());r.put("stopped",false);r.put("reason",a.reason);r.put("native_creator_phase_verified",false);r.put("complete_chain",false);r.put("visual_acceptance",false);out.add(r);
    }return List.copyOf(out);}
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final Accepted accepted;final NativeSolarGrenadeOwner.Identity id;final NativeSolarMcSpace space;
        final NativeSolarWorkClock.SharedRandom random;final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final NativeArcboltScene scene;
        double simulationAge,frameAge,lastFrame=Double.NaN;float delta,partial;boolean closed,emissionStopped;Vec3 lastPoint,lastVelocity;
        Cast(Accepted a){accepted=a;id=new NativeSolarGrenadeOwner.Identity(a.release.ownerId(),a.release.castIdentity());space=new NativeSolarMcSpace(a.release.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);lastPoint=a.release.position();lastVelocity=a.release.velocity();random=new NativeSolarWorkClock.SharedRandom((int)(a.release.castIdentity()^a.release.birthTick()));batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);scene=new NativeArcboltScene(this);}
        NativeSolarMcSpace space(){return space;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationAge);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return accepted.release.birthTick()/20.+frameAge;}
        List<NativeSolarWork33.Pose> primaryPose(){
            var terminal=accepted.terminal;if(terminal!=null){lastPoint=terminal.position();lastVelocity=Vec3.ZERO;}
            else {var entity=level.getEntity(accepted.release.projectileId());if(entity instanceof GuardianSkillProjectileEntity carrier&&carrier.getUUID().equals(accepted.release.projectileUuid())&&carrier.inventoryHash()==ArcboltLifecyclePacket.INVENTORY_HASH&&carrier.castIdentity()==accepted.key.cast()){lastPoint=carrier.getPosition(partial);lastVelocity=carrier.getDeltaMovement();}}
            var p=space.positionFromMc(lastPoint);return List.of(new NativeSolarWork33.Pose(0,0,0,1, (float)p.x,(float)p.y,(float)p.z,1));
        }
        float[] motion(){var v=space.vectorFromMc(lastVelocity.scale(20));return new float[]{(float)v.x,(float)v.y,(float)v.z,0};}
        void advance(double age,float partial){this.partial=partial;frameAge=Math.max(age,Double.isNaN(lastFrame)?age:lastFrame);delta=Double.isNaN(lastFrame)?0:(float)(frameAge-lastFrame);lastFrame=frameAge;
            double carrierEnd=accepted.terminal==null?Double.POSITIVE_INFINITY:(accepted.terminal.publicationTick()-accepted.release.birthTick())/20.;
            long step=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
            while(simulationAge+1./60<=frameAge&&scene.active()){
                if(simulationAge>=carrierEnd){scene.endCarrier();emissionStopped=true;break;}
                simulationAge+=1./60;scene.advance(step);
            }
            if(!scene.active())simulationAge=frameAge;batch.expireStoppedTails(sourceNow());
        }
        void close(){if(closed)return;closed=true;scene.close();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){return new NativeSolarParticleCpu.Inputs(Map.of(),Map.of(),Map.of(),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],0);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    private NativeArcboltPresentation(){}
}
