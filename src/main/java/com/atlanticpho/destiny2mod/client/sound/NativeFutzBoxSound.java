package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

/** Source-scoped stop tail on an ordinary owned host effect channel. */
public final class NativeFutzBoxSound extends GunSoundInstance implements NativePcmEffectSound {
    private static final ArrayDeque<WeakReference<NativeFutzBoxSound>> RECENT=new ArrayDeque<>();
    public record Snapshot(String event,String owner,boolean soundManagerActive,boolean soundStopped,boolean staticPool,
                           boolean streamOpened,boolean streamClosed,long processedFrames,long bypassedFrames,long resets,
                           double sourceDistance,boolean bypass){}
    private final Entity owner;
    private final NativeFutzBoxProfile profile;
    private final NativeFutzBoxLease<NativeFutzBoxStream> lease=new NativeFutzBoxLease<>(
        failure->Destiny2Mod.LOGGER.error("Original tail decoder cleanup failed",failure));
    private volatile NativeFutzBoxStream stream;
    private volatile boolean staticPool,bypass;
    private volatile double listenerDistance;

    public NativeFutzBoxSound(Entity owner,ResourceLocation event,float volume,float pitch,int distance,NativeFutzBoxProfile profile){
        super(SoundEvent.createVariableRangeEvent(event),SoundSource.PLAYERS,volume,pitch,owner,distance,event);
        if(!profile.supports(event.toString()))throw new IllegalArgumentException("Tail event has no source effect binding");
        this.owner=owner;this.profile=profile;setLooping(false);updateDistance();
        synchronized(RECENT){while(RECENT.size()>=64)RECENT.removeFirst();RECENT.addLast(new WeakReference<>(this));}
    }
    private void updateDistance(){
        var mc=Minecraft.getInstance();
        // The original audio object's listener-owner branch returns exactly
        // zero. Other owners use actual XYZ listener distance; MC blocks are
        // the declared host spatial adapter, not a restored actor engine.
        var listener=mc.getCameraEntity();
        listenerDistance=owner==listener?0:owner.position().distanceTo(mc.gameRenderer.getMainCamera().getPosition());
        bypass=profile.bypass(listenerDistance);
    }
    @Override public void tick(){super.tick();if(isStopped())lease.cancel();else updateDistance();}
    @Override public WeighedSoundEvents resolve(SoundManager manager){
        var result=super.resolve(manager);
        if(result!=null&&this.sound!=SoundManager.EMPTY_SOUND&&this.sound!=SoundManager.INTENTIONALLY_EMPTY_SOUND){var original=this.sound;
            this.sound=new Sound(original.getLocation(),original.getVolume(),original.getPitch(),original.getWeight(),
                original.getType(),true,original.shouldPreload(),original.getAttenuationDistance());}
        return result;
    }
    @Override public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers,Sound sound,boolean loop){
        return lease.open(()->buffers.getStream(sound.getPath(),false),decoded->{
            try{
                var ready=new NativeFutzBoxStream(decoded,profile,()->bypass,lease::released);stream=ready;return ready;
            }catch(RuntimeException error){
                Destiny2Mod.LOGGER.error("Original tail PCM processing failed: {}",getRegistryName(),error);
                throw error;
            }
        }).thenApply(ready->ready);
    }
    @Override public void setStop(){lease.cancel();super.setStop();}
    public static void stopAllStreams(){NativeFutzBoxLease.stopAll();}
    @Override public void staticPoolSelected(){staticPool=true;}
    @Override public boolean staticPool(){return staticPool;}
    public NativeFutzBoxStream stream(){return stream;}
    public double listenerDistance(){return listenerDistance;}
    public boolean bypass(){return bypass;}
    /** Bounded weak evidence only; no retained entity, PCM or finished voice. */
    public static List<Snapshot> snapshots(){
        var result=new ArrayList<Snapshot>();var manager=Minecraft.getInstance().getSoundManager();
        synchronized(RECENT){
            RECENT.removeIf(ref->ref.get()==null);
            for(var ref:RECENT){var sound=ref.get();if(sound==null)continue;var pcm=sound.stream;
                result.add(new Snapshot(sound.getRegistryName().toString(),sound.owner.getUUID().toString(),manager.isActive(sound),
                    sound.isStopped(),sound.staticPool,pcm!=null,pcm!=null&&pcm.closed(),pcm==null?0:pcm.processedFrames(),
                    pcm==null?0:pcm.bypassedFrames(),pcm==null?0:pcm.resets(),sound.listenerDistance,sound.bypass));
            }
        }
        return List.copyOf(result);
    }
}
