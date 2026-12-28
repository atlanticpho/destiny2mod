package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

/** Native constant Staff Works5/6/7/8/12 under the actual ArcClass paid-activity host.
 * One allocation per paid F survives attack publications. Native actor
 * creation/start/stop timing is not claimed by this MC lifecycle bridge. */
public final class NativeArcStaffEnergyPresentation {
    private record Key(UUID owner,long cast){}
    private static final Map<Key,Cast> CASTS=new LinkedHashMap<>();
    private static NativeSolarGrenadeFactory.Resources resources;
    private static ClientLevel level;
    public static void receive(AbstractClientPlayer owner,com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket packet){
        NativeArcStaffEnergySource.receive(owner,packet);
    }
    static void install(NativeSolarGrenadeFactory.Resources actual)throws IOException{
        clear();resources=Objects.requireNonNull(actual);level=Minecraft.getInstance().level;
    }
    static void clear(){for(var c:CASTS.values())c.close();CASTS.clear();resources=null;level=null;}
    static Cast heldMaterialCast(NativeSkillHeldSourceCapture.Held held){
        for(var c:CASTS.values())if(c.owner.getId()==held.ownerId()&&c.key.cast()==held.cast()&&c.owner.level()==held.level())return c;
        return null;
    }
    static List<Cast> liveCasts(float partial){
        var mc=Minecraft.getInstance();
        if(level!=mc.level){for(var c:CASTS.values())c.close();CASTS.clear();level=mc.level;}
        if(resources==null||level==null||!NativeArcStaffEnergySourceAssetPins.RUNTIME_ADMITTED)return List.of();
        var owners=NativeArcStaffEnergySource.owners();
        if(owners.isEmpty()&&CASTS.isEmpty())return List.of();
        double ordinal=NativeSkillClientClock.eventOrdinal(partial);
        for(var owner:owners){
            if(owner.level()!=level)continue;
            long paid=NativeArcStaffEnergySource.paidCast(owner);
            if(paid==0)continue;
            var key=new Key(owner.getUUID(),paid);
            var c=CASTS.get(key);
            if(c==null){
                c=new Cast(key,owner,ordinal);CASTS.put(key,c);
            }
            // Missing current TP submission leaves the source locations empty:
            // births stop, existing records age/drain, allocation/clock persist.
            if(c!=null)c.advance(ordinal);
        }
        for(var it=CASTS.values().iterator();it.hasNext();){
            var cast=it.next();
            if(NativeArcStaffEnergySource.paidCast(cast.owner)!=cast.key.cast()){cast.close();it.remove();}
        }
        return List.copyOf(CASTS.values());
    }

    @NativeRenderLayout.Root(catalog=NativeArcStaffEnergySourceAssetPins.CATALOG)
    static final class Cast implements NativeSolarMcParticleCollector.Source {
        final Key key;final AbstractClientPlayer owner;final double firstOrdinal;
        final NativeSolarMcSpace space;final NativeSolarGrenadeOwner.Identity identity;
        final NativeSolarWorkClock.SharedRandom random;final NativeSolarWarlockMeleeParticleScene.Batch batch;
        final NativeSolarMcParticleScene.Inputs inputs=new Inputs();final NativeArcStaffEnergyScene scene;
        // Local material input storage starts with the authored graph value.
        // Successful action outputs belong to the player, surviving paid casts.
        final float[] cameraWeight=NativeArcStaffHeldSource.initialCameraWeight();
        private final float[] invisibility=new float[4],workAge=new float[4],workStrength=new float[4];
        private final Map<String,float[]> surfaceInputs=Map.of("49F1B2CB",cameraWeight,"BBE0B10F",invisibility,"44:0:float",workAge,"44:1:float",workStrength);
        double age,lastOrdinal;float delta;boolean closed;
        Cast(Key key,AbstractClientPlayer owner,double ordinal){
            this.key=key;this.owner=owner;lastOrdinal=ordinal;
            age=NativeArcStaffEnergySource.ageTicks(owner,ordinal)/20.;
            firstOrdinal=ordinal-age*20;
            space=new NativeSolarMcSpace(owner.position(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            identity=new NativeSolarGrenadeOwner.Identity(owner.getId(),key.cast());random=new NativeSolarWorkClock.SharedRandom((int)key.cast());
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.assets(),()->{random.originalNextUpper16();return random.state();},identity);
            scene=new NativeArcStaffEnergyScene(this);
        }
        NativeSolarMcSpace space(){return space;}
        Map<String,float[]> materialInputs(){
            var clock=scene.heldMaterialClock();
            float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;
            Arrays.fill(workAge,age);Arrays.fill(workStrength,NativeArcStaffHeldSource.materialStrength());
            Arrays.fill(invisibility,owner.isInvisible()?1:0);
            return surfaceInputs;
        }
        Map<String,float[]> bodyInputs(){
            float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            var root=space.positionFromMc(owner.getPosition(partial));var aim=space.directionFromMc(owner.getViewVector(partial));
            var values=new LinkedHashMap<String,float[]>();
            values.put("A7A7FE43",new float[]{(float)root.x,(float)root.y,(float)root.z,1});
            values.put("98553192",new float[]{(float)aim.x,(float)aim.y,(float)aim.z,0});
            NativeSolarMcFrameBindings.scalar(values,"B2EBA402",owner.isCrouching()?1:0);
            NativeSolarMcFrameBindings.scalar(values,"BBE0B10F",owner.isInvisible()?1:0);
            NativeSolarMcFrameBindings.scalar(values,"5033FF29",SuperClient.remaining(owner)/(float)com.atlanticpho.destiny2mod.ability.ArcClassAbilities.DURATION);
            return values;
        }
        long sourceNow(){return NativeSolarGrenadePhaseClock.toSourceTicks((float)age);}
        List<NativeSolarWork33.Pose> socket(int selector){var p=NativeArcStaffEnergySource.socket(owner,key.cast(),selector,space);return p==null?List.of():List.of(p);}
        @Override public NativeSolarGrenadeOwner.Identity identity(){return identity;}
        @Override public NativeSkillParticleBatch particles(){return batch;}
        @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        @Override public float frameDeltaSeconds(float ignored){return delta;}
        @Override public double frameSeconds(double ignored){return level.getGameTime()/20.+Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)/20.;}
        void advance(double ordinal){
            com.atlanticpho.destiny2mod.client.GuardianActionClient.namedOutput(owner,"49F1B2CB",
                Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),cameraWeight);
            double next=Math.max(lastOrdinal,ordinal);delta=(float)((next-lastOrdinal)/20.);lastOrdinal=next;age=(next-firstOrdinal)/20.;
            scene.advance(NativeSolarGrenadePhaseClock.toSourceTicks(delta));batch.expireStoppedTails(sourceNow());
        }
        void close(){if(closed)return;closed=true;scene.close();batch.clearMcWorld();}
        private final class Inputs implements NativeSolarMcParticleScene.Inputs {
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot channels,float dt){
                // Exact selected2E/35/47 ASTs have no host_scalar or named channel.
                return new NativeSolarParticleCpu.Inputs(Map.of(),Map.of(),Map.of(),resources.math());
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){
                var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],0);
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
    private NativeArcStaffEnergyPresentation(){}
}
