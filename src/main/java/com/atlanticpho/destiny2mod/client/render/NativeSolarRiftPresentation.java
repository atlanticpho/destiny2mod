package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeClassGameplay;
import com.atlanticpho.destiny2mod.ability.ArcAbilityRules;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.SolarRiftLifecyclePacket;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

/** Original selected Rift fields, admitted by an actual MC paid deployment.
 * Fixed field identity/anchor and a dedicated clock outlive action159/24. The
 * existing MC gameplay lifetime is explicit; native modifiers are not zeroed. */
public final class NativeSolarRiftPresentation {
    private record Key(UUID owner,long cast,long field){}
    private static final class Accepted {
        final SolarRiftLifecyclePacket event;
        final NativeSkillCastClock clock;
        long publication;
        Accepted(SolarRiftLifecyclePacket event,double ordinal){this.event=event;publication=event.publishedTick();
            clock=new NativeSkillCastClock(event.startedTick(),event.publishedTick(),ordinal);}
        Accepted(Accepted other){event=other.event;clock=other.clock;publication=other.publication;}
    }
    private static final Map<Key,Accepted> ACCEPTED=new LinkedHashMap<>();
    private static final LinkedHashMap<Key,FieldCast> CASTS=new LinkedHashMap<>();
    // Exact terminal identities remain terminal for this world. A tracking
    // refresh or late duplicate cannot recreate an already retired field.
    private static final Map<UUID,Long> TOMBSTONES=new HashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    static boolean enabled(){return NativeSolarRiftSourceAssetPins.RUNTIME_ADMITTED;}
    private static Key key(SolarRiftLifecyclePacket p){return new Key(p.owner(),p.castIdentity(),p.fieldEvent());}
    private static boolean sameField(SolarRiftLifecyclePacket a,SolarRiftLifecyclePacket b){
        return a.ownerId()==b.ownerId()&&a.owner().equals(b.owner())&&a.inventoryHash()==b.inventoryHash()
            &&a.castIdentity()==b.castIdentity()&&a.fieldEvent()==b.fieldEvent()&&a.startedTick()==b.startedTick()
            &&a.untilTick()==b.untilTick()&&a.anchor().equals(b.anchor());
    }
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){
        for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();TOMBSTONES.clear();level=actual;
    }}
    public static void receive(SolarRiftLifecyclePacket p){
        if(!enabled())return;sync();if(level==null)return;
        var id=key(p);if(id.cast()<=TOMBSTONES.getOrDefault(id.owner(),0L)&&!ACCEPTED.containsKey(id))return;
        var accepted=ACCEPTED.get(id);
        if(accepted!=null&&!sameField(accepted.event,p))return;
        double ordinal=NativeSkillClientClock.eventOrdinal(0);
        if(p.phase()==SolarRiftLifecyclePacket.STOP){
            if(accepted!=null)accepted.clock.observePublication(p.publishedTick(),ordinal);
            NativeArcSkillAudio.field(p);retire(id);return;
        }
        if(accepted==null){
            ACCEPTED.put(id,new Accepted(p,ordinal));
            NativeArcSkillAudio.field(p);
        }
        else if(p.publishedTick()>accepted.publication){
            accepted.clock.observePublication(p.publishedTick(),ordinal);accepted.publication=p.publishedTick();
        }
    }
    static void resumeAudio(){
        sync();if(ACCEPTED.isEmpty())return;
        double now=NativeSkillClientClock.eventOrdinal(0);
        for(var accepted:ACCEPTED.values())
            NativeArcSkillAudio.field(accepted.event,accepted.clock.elapsedTicks(now),false);
    }
    static Runnable preservePending(ClientLevel actual){
        if(actual==null||level!=actual)return ()->{};
        var pending=new LinkedHashMap<Key,Accepted>();ACCEPTED.forEach((id,e)->pending.put(id,new Accepted(e)));
        var stopped=Map.copyOf(TOMBSTONES);
        return ()->{if(Minecraft.getInstance().level!=actual)return;level=actual;ACCEPTED.putAll(pending);TOMBSTONES.putAll(stopped);};
    }
    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException {
        var restore=preservePending(Minecraft.getInstance().level);clear();restore.run();
        resources=Objects.requireNonNull(actual);if(enabled())NativeSolarRiftFieldScene.install(actual);
    }
    static void clear(){
        for(var c:CASTS.values())c.close();CASTS.clear();ACCEPTED.clear();TOMBSTONES.clear();
        NativeSolarRiftFieldScene.detach();resources=null;level=null;
    }
    private static void retire(Key id){var c=CASTS.remove(id);if(c!=null)c.close();ACCEPTED.remove(id);TOMBSTONES.merge(id.owner(),id.cast(),Math::max);}
    static java.util.SequencedCollection<FieldCast> liveCasts(float partial){
        if(CASTS.isEmpty()&&ACCEPTED.isEmpty())return List.of();
        sync();if(!enabled()||resources==null||level==null)return List.of();
        double ordinal=NativeSkillClientClock.eventOrdinal(partial);
        for(var entry:List.copyOf(ACCEPTED.entrySet())){
            var accepted=entry.getValue();var event=accepted.event;
            double elapsed=accepted.clock.elapsedTicks(ordinal);
            if(elapsed>=event.untilTick()-event.startedTick()){retire(entry.getKey());continue;}
            // Placed source actors use their own real world anchor, not the
            // currently tracked player object or its attached body clock.
            var cast=CASTS.get(entry.getKey());
            if(cast==null){cast=new FieldCast(accepted);CASTS.put(entry.getKey(),cast);}
            cast.advance((event.startedTick()+elapsed)/20.);
        }
        return CASTS.sequencedValues();
    }
    static String[] flareParameterTags(int sequence){
        if(sequence==NativeSolarRiftFieldScene.HEALING)return new String[]{"80C370B3","80C370B5","80C370B7","80C370B9","80C370BB"};
        if(sequence==NativeSolarRiftFieldScene.EMPOWERING)return new String[]{"80C370B3","80C37184","80C370B7","80C370B9","80C3711C"};
        throw new IllegalArgumentException("Unselected original Rift flare");
    }
    static NativeSolarWork39.Element[] flareElements(int sequence){
        if(sequence==NativeSolarRiftFieldScene.HEALING)return new NativeSolarWork39.Element[]{
            new NativeSolarWork39.Element(0x80C370B4,0x80C370B5,1),new NativeSolarWork39.Element(0x80C370B6,0x80C370B7,1),
            new NativeSolarWork39.Element(0x80C370B8,0x80C370B9,1),new NativeSolarWork39.Element(0x80C370BA,0x80C370BB,1)};
        if(sequence==NativeSolarRiftFieldScene.EMPOWERING)return new NativeSolarWork39.Element[]{
            new NativeSolarWork39.Element(0x80C37183,0x80C37184,1),new NativeSolarWork39.Element(0x80C37185,0x80C370B7,1),
            new NativeSolarWork39.Element(0x80C37186,0x80C370B9,1),new NativeSolarWork39.Element(0x80C37187,0x80C3711C,1)};
        throw new IllegalArgumentException("Unselected original Rift flare");
    }
    static final class FieldCast implements NativeSolarMcParticleCollector.Source {
        final NativeSolarGrenadeOwner.Identity id;
        final SolarRiftLifecyclePacket event;
        final NativeSolarMcSpace space;
        final NativeSolarActorState.Registry registry=new NativeSolarActorState.Registry();
        final NativeSolarWorkClock.SharedRandom random;
        final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();
        final NativeSolarRiftFieldScene scene;
        double simulationTime,frameTime,lastFrameTime=Double.NaN;
        float delta;
        boolean closed;
        FieldCast(Accepted accepted){
            event=accepted.event;id=new NativeSolarGrenadeOwner.Identity(event.ownerId(),event.castIdentity());
            space=new NativeSolarMcSpace(event.anchor(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            registry.publish(0,1,0,-1,0,null);registry.publish(1,2,0,-1,NativeSolarRiftFieldScene.sourceWrapper(event.inventoryHash()),null);
            random=new NativeSolarWorkClock.SharedRandom((int)(event.fieldEvent()^id.cast()));
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},id);
            simulationTime=frameTime=event.startedTick()/20.;scene=new NativeSolarRiftFieldScene(this,0);
        }
        NativeSolarGrenadeFactory.Resources resource(){return resources;}
        long inventoryHash(){return event.inventoryHash();}
        NativeSolarMcSpace space(){return space;}
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)simulationTime);}
        int viewerActor(){var viewer=Minecraft.getInstance().player;return viewer!=null&&viewer.getUUID().equals(event.owner())?0:-1;}
        float remainingSeconds(){return (float)Math.max(0,event.untilTick()/20.-simulationTime);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return id;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return frameTime;}
        List<NativeSolarMcLightFrame.Input> lights(){return scene.lights();}
        List<NativeSolarMcScreenFrame.Input> screens(){return scene.screens();}
        List<NativeSolarWork39Render.Collected> flares(){return scene.flares();}
        void advance(double now){
            frameTime=Math.max(now,Double.isNaN(lastFrameTime)?now:lastFrameTime);
            delta=Double.isNaN(lastFrameTime)?0:(float)(frameTime-lastFrameTime);lastFrameTime=frameTime;
            long step=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
            while(simulationTime+1./60<=frameTime&&scene.active()){
                simulationTime+=1./60;scene.advance(step);
            }
            if(!scene.active())simulationTime=frameTime;
            batch.expireStoppedTails(sourceNow());
        }
        void close(){if(closed)return;closed=true;scene.close();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){
                if(cpu.channelKeys().contains(NativeSolarSourceInputs.SYSTEM_CAMERA_DISTANCE))
                    throw new IllegalArgumentException("Rift distance input requires allocation bounds");
                return cpuInputs(cpu,channels,dt,null,0);
            }
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,
                    NativeSolarObjectChannels.Snapshot channels,float dt,NativeSolarSourceInputs.Bounds bounds,int flags){
                var named=particleChannels(cpu,channels,bounds,flags);
                float time=(float)simulationTime;return new NativeSolarParticleCpu.Inputs(Map.of(0,time,1,time),named,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){
                var p=poses.isEmpty()?new float[4]:poses.getFirst().positionScale();
                // Actual MC field bounds. Arc keeps its existing radius; it has no Solar gameplay profile.
                double radius=SolarRiftLifecyclePacket.arc(event.inventoryHash())?ArcAbilityRules.RIFT_RADIUS
                    :Objects.requireNonNull(NativeClassGameplay.profile(event.inventoryHash())).radius();
                return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],(float)(radius*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK));
            }
            @Override public NativeSolarSourceInputs.View camera(){var p=space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarSourceInputs.View((float)p.x,(float)p.y,(float)p.z,1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->resources.math().squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node ignored){return 0;}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int value,int mask){return(value&mask&0x78)!=0;}
        }
    }
    private NativeSolarRiftPresentation(){}
}
