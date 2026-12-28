package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.ArcPulseImpactPacket;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
/** All four direct particle Works of 80C38922, including the global-clock layers.
 * Paid MC first-landed creation, fixed world placement and metric are explicit adapters. */
public final class NativeArcPulsePresentation {
    private record Key(UUID owner,long cast){}
    private static final class Accepted {
        final List<com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket> pendingHits=new ArrayList<>();
        final Key key;final ArcPulseImpactPacket event;final NativeSkillCastClock clock;
        long fieldEndTick=Long.MAX_VALUE;String reason="active";int starts,ends,childStarts,childEnds;boolean directDrained;
        Accepted(Key key,ArcPulseImpactPacket p,double ordinal){this.key=key;event=p;clock=new NativeSkillCastClock(p.serverTick(),p.publicationTick(),ordinal);}
    }
    // Only the network identity survives retirement. Keep duplicate suppression out of the frame loop.
    private static Map<UUID,Long> retired=new HashMap<>();
    private static Map<PulseGrenadeEntity,Boolean> covered=new WeakHashMap<>();
    private static final Map<Key,Accepted> ACCEPTED=new LinkedHashMap<>();
    private static final Map<Accepted,Cast> CASTS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    static com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math(){return Objects.requireNonNull(resources).math();}
    static boolean enabled(){return NativeArcPulseSourceAssetPins.RUNTIME_ADMITTED;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();retired=new HashMap<>();covered=new WeakHashMap<>();level=actual;}}
    public static void receive(ArcPulseImpactPacket p){if(!enabled())return;sync();if(level==null)return;var key=new Key(p.ownerUuid(),p.castIdentity());var old=ACCEPTED.get(key);if(old==null&&key.cast()<=retired.getOrDefault(key.owner(),0L))return;
        if(level.getEntity(p.projectileId()) instanceof PulseGrenadeEntity carrier&&carrier.getUUID().equals(p.projectileUuid()))covered.put(carrier,true);
        double ordinal=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if(old!=null){
            if(p.lifecycle()==ArcPulseImpactPacket.FIELD_ENDED)
                old.fieldEndTick=Math.min(old.fieldEndTick,p.publicationTick());
            if(p.stopped())retire(key);
            else old.clock.observePublication(p.publicationTick(),ordinal);
            return;
        }
        var accepted=new Accepted(key,p,ordinal);ACCEPTED.put(key,accepted);if(p.lifecycle()!=ArcPulseImpactPacket.CREATED){retire(key);}
    }
    static Runnable preservePending(ClientLevel actual){if(actual==null||level!=actual)return()->{};var saved=new LinkedHashMap<>(ACCEPTED);var done=retired;var attached=covered;return()->{if(Minecraft.getInstance().level==actual){level=actual;ACCEPTED.putAll(saved);retired=done;covered=attached;}};}
    static void install(NativeSolarGrenadeFactory.Resources value)throws IOException{var restore=preservePending(Minecraft.getInstance().level);clear();restore.run();resources=Objects.requireNonNull(value);}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();retired=new HashMap<>();covered=new WeakHashMap<>();resources=null;level=null;}
    private static void retire(Key key){var c=CASTS.remove(ACCEPTED.remove(key));if(c!=null)c.close();retired.merge(key.owner(),key.cast(),Math::max);}
    static boolean receiveHit(com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket hit){
        if(hit.inventory()!=ArcPulseImpactPacket.INVENTORY_HASH)return false;
        sync();var key=new Key(hit.ownerUuid(),hit.paid());var accepted=ACCEPTED.get(key);
        if(accepted==null)return false;
        var cast=CASTS.get(accepted);
            if(cast!=null&&cast.child!=null)cast.child.selected(hit);else accepted.pendingHits.add(hit);
        return true;
    }
    public static boolean replaces(PulseGrenadeEntity carrier){sync();if(!enabled()||!carrier.detonated())return false;
        if(covered.containsKey(carrier))return true;
        for(var a:ACCEPTED.values())if(a.event.projectileId()==carrier.getId()&&a.event.projectileUuid().equals(carrier.getUUID())){
            covered.put(carrier,true);return true;
        }
        return false;}
    static boolean hasPendingOrLive(){
        return !ACCEPTED.isEmpty();
    }
    static List<Cast> liveCasts(float partial){
        if(!hasPendingOrLive())return List.of();sync();if(!enabled()||resources==null||level==null)return List.of();double ordinal=NativeSkillClientClock.eventOrdinal(partial);
        for(var a:List.copyOf(ACCEPTED.values())){var owner=level.getEntity(a.event.ownerId());
            if(owner==null){if(CASTS.containsKey(a)||a.fieldEndTick!=Long.MAX_VALUE)retire(a.key);continue;}
            if(!owner.getUUID().equals(a.key.owner())||!owner.isAlive()||owner.isRemoved()){retire(a.key);continue;}
            var c=CASTS.computeIfAbsent(a,Cast::new);c.advance(a.clock.elapsedTicks(ordinal)/20.);a.starts=c.scene.starts;a.ends=c.scene.ends;
            a.directDrained=!c.scene.active()&&c.batch.empty();
            if(c.child!=null){a.childStarts=c.child.particleStarts;a.childEnds=c.child.particleEnds;}
            if(a.fieldEndTick!=Long.MAX_VALUE&&a.directDrained&&c.child!=null&&c.child.finished())retire(a.key);
        }return List.copyOf(CASTS.values());
    }
    public static List<Map<String,Object>> snapshot(){sync();var out=new ArrayList<Map<String,Object>>();for(var a:ACCEPTED.values()){
        var r=new LinkedHashMap<String,Object>();r.put("owner",a.event.ownerId());r.put("owner_uuid",a.key.owner().toString());r.put("cast",a.key.cast());r.put("inventory_hash",ArcPulseImpactPacket.INVENTORY_HASH);r.put("birth_tick",a.event.serverTick());r.put("publication_tick",a.event.publicationTick());r.put("projectile",a.event.projectileId());r.put("projectile_uuid",a.event.projectileUuid().toString());r.put("sequence","80C38922");r.put("source_works",List.of(1,2,3,4));r.put("starts",a.starts);r.put("ends",a.ends);r.put("direct_records_drained",a.directDrained);r.put("child_particle_starts",a.childStarts);r.put("child_particle_ends",a.childEnds);
        if(a.fieldEndTick!=Long.MAX_VALUE)r.put("field_end_tick",a.fieldEndTick);
        r.put("elapsed_ticks",a.clock.lastElapsedTicks());r.put("stopped",false);r.put("reason",a.reason);r.put("native_creator_phase_verified",false);r.put("full_original_Pulse_skill",false);r.put("source_repeated_for_MC_damage_pulses",false);r.put("visual_acceptance",false);out.add(r);
    }return List.copyOf(out);}
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final Accepted accepted;final NativeSolarGrenadeOwner.Identity id;final NativeSolarMcSpace space;
        final NativeSolarWorkClock.SharedRandom random;final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final NativeArcPulseScene scene;
        NativeArcGrenadePhases.Phase child;
        double simulationAge,frameAge,lastFrame=Double.NaN;float delta;boolean closed;
        Cast(Accepted a){accepted=a;id=new NativeSolarGrenadeOwner.Identity(a.event.ownerId(),a.event.castIdentity());space=new NativeSolarMcSpace(a.event.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);random=new NativeSolarWorkClock.SharedRandom((int)(a.event.castIdentity()^a.event.serverTick()));batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);scene=new NativeArcPulseScene(this);}
        void createChild(int work){
            var event=accepted.event;
            var owner=Objects.requireNonNull(level.getEntity(event.ownerId()));
            float observedAge=Math.max(0,event.publicationTick()-event.serverTick())/20f;
            child=NativeArcGrenadePhases.createImpactChild(owner,ArcPulseImpactPacket.INVENTORY_HASH,event.castIdentity(),
                    event.position(),NativeArcPulseScene.SEQUENCE,work,observedAge);
            accepted.pendingHits.forEach(child::selected);accepted.pendingHits.clear();
        }
        NativeSolarMcSpace space(){return space;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationAge);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return accepted.event.serverTick()/20.+frameAge;}
        void advance(double age){frameAge=Math.max(age,Double.isNaN(lastFrame)?age:lastFrame);delta=Double.isNaN(lastFrame)?0:(float)(frameAge-lastFrame);lastFrame=frameAge;long step=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);while(simulationAge+1./60<=frameAge&&(scene.active()||child!=null&&!child.finished())){
                simulationAge+=1./60;
                if(scene.active())scene.advance(step);
                if(child!=null){
                    if(accepted.fieldEndTick!=Long.MAX_VALUE&&simulationAge>=(accepted.fieldEndTick-accepted.event.serverTick())/20.0)child.stop();
                    child.advance(step);
                }
            }
            if(child!=null)child.advanceAudio(delta);
            if(!scene.active()&&(child==null||child.finished()))simulationAge=frameAge;batch.expireStoppedTails(sourceNow());}
        void close(){if(closed)return;closed=true;scene.close();if(child!=null)child.close();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){return new NativeSolarParticleCpu.Inputs(NativeFistsSourceHostScalars.mcWorld(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)).scalars(),Map.of(),Map.of(),resources.math());}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){return new NativeSolarSourceInputs.Bounds(0,0,0,0);}
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    private NativeArcPulsePresentation(){}
}
