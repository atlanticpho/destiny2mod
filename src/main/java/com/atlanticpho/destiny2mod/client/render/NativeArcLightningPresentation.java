package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.ArcLightningImpactPacket;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
/** All nine direct impact particle requests of 80A5BB7C. Paid MC first-landed pulse creation, fixed world placement and metric are explicit adapters. */
public final class NativeArcLightningPresentation {
    private record Key(UUID owner,long cast){}
    private static final class Accepted {
        final Key key;final ArcLightningImpactPacket event;final NativeSkillCastClock clock;
        String reason="active";int starts,ends;
        Accepted(Key key,ArcLightningImpactPacket p,double ordinal){this.key=key;event=p;clock=new NativeSkillCastClock(p.serverTick(),p.publicationTick(),ordinal);}
    }
    // Only the network identity survives retirement. Keep duplicate suppression out of the frame loop.
    private static Set<Key> retired=new HashSet<>();
    private static Map<PulseGrenadeEntity,Boolean> covered=new WeakHashMap<>();
    private static final Map<Key,Accepted> ACCEPTED=new LinkedHashMap<>();
    private static final Map<Accepted,Cast> CASTS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;private static ClientLevel level;
    static boolean enabled(){return NativeArcLightningSourceAssetPins.RUNTIME_ADMITTED;}
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();retired=new HashSet<>();covered=new WeakHashMap<>();level=actual;}}
    public static void receive(ArcLightningImpactPacket p){if(!enabled())return;sync();if(level==null)return;var key=new Key(p.ownerUuid(),p.castIdentity());if(retired.contains(key))return;var old=ACCEPTED.get(key);
        if(level.getEntity(p.projectileId()) instanceof PulseGrenadeEntity carrier&&carrier.getUUID().equals(p.projectileUuid()))covered.put(carrier,true);
        double ordinal=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if(old!=null){if(p.stopped())retire(key);else old.clock.observePublication(p.publicationTick(),ordinal);return;}
        var accepted=new Accepted(key,p,ordinal);ACCEPTED.put(key,accepted);if(p.stopped()){retire(key);}
    }
    static Runnable preservePending(ClientLevel actual){if(actual==null||level!=actual)return()->{};var saved=new LinkedHashMap<>(ACCEPTED);var done=retired;var attached=covered;return()->{if(Minecraft.getInstance().level==actual){level=actual;ACCEPTED.putAll(saved);retired=done;covered=attached;}};}
    static void install(NativeSolarGrenadeFactory.Resources value)throws IOException{var restore=preservePending(Minecraft.getInstance().level);clear();restore.run();resources=Objects.requireNonNull(value);}
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();retired=new HashSet<>();covered=new WeakHashMap<>();resources=null;level=null;}
    private static void retire(Key key){var c=CASTS.remove(ACCEPTED.remove(key));if(c!=null)c.close();retired.add(key);}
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
            if(owner==null)continue;
            if(!owner.getUUID().equals(a.key.owner())||!owner.isAlive()||owner.isRemoved()){retire(a.key);continue;}
            var c=CASTS.computeIfAbsent(a,Cast::new);c.advance(a.clock.elapsedTicks(ordinal)/20.);a.starts=c.scene.particleStarts;a.ends=c.scene.particleEnds;
            if(c.scene.finished())retire(a.key);
        }return List.copyOf(CASTS.values());
    }
    public static List<Map<String,Object>> snapshot(){sync();var out=new ArrayList<Map<String,Object>>();for(var a:ACCEPTED.values()){
        var r=new LinkedHashMap<String,Object>();r.put("owner",a.event.ownerId());r.put("owner_uuid",a.key.owner().toString());r.put("cast",a.key.cast());r.put("inventory_hash",ArcLightningImpactPacket.INVENTORY_HASH);r.put("birth_tick",a.event.serverTick());r.put("publication_tick",a.event.publicationTick());r.put("projectile",a.event.projectileId());r.put("projectile_uuid",a.event.projectileUuid().toString());r.put("sequence","80A5BB7C");r.put("source_works",List.of(0,1,2,3,4,5,6,7,8));r.put("starts",a.starts);r.put("ends",a.ends);r.put("elapsed_ticks",a.clock.lastElapsedTicks());r.put("stopped",false);r.put("reason",a.reason);r.put("visual_acceptance",false);out.add(r);
    }return List.copyOf(out);}
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final Accepted accepted;final NativeSolarGrenadeOwner.Identity id;final NativeSolarMcSpace space;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeArcGrenadePhases.Phase scene;
        double simulationAge,frameAge,lastFrame=Double.NaN;float delta;boolean closed;
        Cast(Accepted a){
            accepted=a;id=new NativeSolarGrenadeOwner.Identity(a.event.ownerId(),a.event.castIdentity());
            scene=NativeArcGrenadePhases.detonation(level.getEntity(a.event.ownerId()),ArcLightningImpactPacket.INVENTORY_HASH,
                    a.event.castIdentity(),a.event.position());
            space=scene.particles.space;batch=scene.particles.batch;
        }
        NativeSolarMcSpace space(){return space;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationAge);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return accepted.event.serverTick()/20.+frameAge;}
        void advance(double age){frameAge=Math.max(age,Double.isNaN(lastFrame)?age:lastFrame);delta=Double.isNaN(lastFrame)?0:(float)(frameAge-lastFrame);lastFrame=frameAge;long step=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);while(simulationAge+1./60<=frameAge&&!scene.finished()){simulationAge+=1./60;scene.advance(step);}if(scene.finished())simulationAge=frameAge;scene.advanceAudio(delta);batch.expireStoppedTails(sourceNow());}
        void close(){if(closed)return;closed=true;scene.close();batch.clearMcWorld();}
    }
    private NativeArcLightningPresentation(){}
}
