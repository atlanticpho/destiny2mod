package com.atlanticpho.destiny2mod.client.sound;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

/** Uses the normal host sound/category/attenuation/channel lifecycle. */
public final class NativeSampleAccurateSound extends GunSoundInstance implements NativePcmEffectSound {
    private final NativeSampleAccurateStream stream;
    private volatile boolean staticPool;
    NativeSampleAccurateSound(Entity entity,ResourceLocation first,float volume,float pitch,float gain,
                              NativeSampleAccurateStream.Playlist playlist,NativeSoundGrainSelector selector,long seed){
        super(SoundEvent.createVariableRangeEvent(first),SoundSource.PLAYERS,volume,pitch,entity,96,first);
        sourceGain(gain);setLooping(false);
        var random=RandomSource.create(seed);
        stream=new NativeSampleAccurateStream(playlist,selector,first.toString(),random::nextDouble);
    }
    @Override public WeighedSoundEvents resolve(SoundManager manager){
        var result=super.resolve(manager);
        if(result!=null&&this.sound!=SoundManager.EMPTY_SOUND&&this.sound!=SoundManager.INTENTIONALLY_EMPTY_SOUND){var original=this.sound;
            this.sound=new Sound(original.getLocation(),original.getVolume(),original.getPitch(),original.getWeight(),
                original.getType(),true,original.shouldPreload(),original.getAttenuationDistance());}
        return result;
    }
    @Override public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers,Sound sound,boolean loop){
        return CompletableFuture.completedFuture(stream);
    }
    @Override public void setStop(){stream.close();super.setStop();}
    @Override public void staticPoolSelected(){staticPool=true;}
    @Override public boolean staticPool(){return staticPool;}
    public NativeSampleAccurateStream stream(){return stream;}
}
