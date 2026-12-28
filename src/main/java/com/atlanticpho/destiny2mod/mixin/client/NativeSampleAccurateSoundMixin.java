package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.sound.NativePcmEffectSound;
import com.atlanticpho.destiny2mod.client.sound.NativeFutzBoxSound;
import com.atlanticpho.destiny2mod.client.sound.NativeSoundStartQueue;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.audio.Library;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
public abstract class NativeSampleAccurateSoundMixin implements NativePcmEffectSound.ChannelRequests {

    @Shadow private boolean loaded;


    @Shadow @Final private ChannelAccess channelAccess;
    @Unique private final NativeSoundStartQueue<SoundInstance,ChannelAccess.ChannelHandle> destiny2mod$starts=new NativeSoundStartQueue<>();

    @Override public boolean destiny2mod$hasPendingStart(SoundInstance sound){
        return destiny2mod$starts.hasRequest(sound);
    }

    /** The normal engine still resolves the event, runs hooks, owns its maps,
     * streams and category volume. It enters play only with its real native
     * PCM channel ready, so its join never blocks the render thread. */
    @Inject(method="play",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$acquirePcmChannel(SoundInstance sound,CallbackInfo ci){
        if(!loaded||!(sound instanceof NativePcmEffectSound)||destiny2mod$starts.ready(sound))return;
        destiny2mod$starts.submit(sound,()->channelAccess.createHandle(Library.Pool.STATIC),Minecraft.getInstance()::execute,
            actual->loaded&&actual.canPlaySound()&&(!(actual instanceof TickableSoundInstance ticking)||!ticking.isStopped()),
            actual->((SoundEngine)(Object)this).play(actual),
            handle->handle.execute(channel->{
                // A never-played OpenAL source stays INITIAL on stop. Unlink it
                // on the channel executor before returning it to the library.
                ((ChannelAccessAccessor)channelAccess).destiny2mod$channels().remove(handle);
                handle.release();
            }),
            (actual,error)->Destiny2Mod.LOGGER.error("Native PCM channel allocation failed for {}",actual.getLocation(),error));
        ci.cancel();
    }
    @Inject(method="stopAll",at=@At("HEAD"))
    private void destiny2mod$closeTailDecoders(CallbackInfo ci){destiny2mod$starts.clear();NativeFutzBoxSound.stopAllStreams();}
    @Inject(method="stop(Lnet/minecraft/client/resources/sounds/SoundInstance;)V",at=@At("HEAD"))
    private void destiny2mod$stopTailDecoder(SoundInstance instance,CallbackInfo ci){
        destiny2mod$starts.cancel(instance);
        if(instance instanceof NativeFutzBoxSound tail)tail.setStop();
    }
    @Inject(method="stop(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/sounds/SoundSource;)V",at=@At("HEAD"))
    private void destiny2mod$cancelPendingCategory(ResourceLocation name,SoundSource category,CallbackInfo ci){
        destiny2mod$starts.cancelMatching(sound->(name==null||name.equals(sound.getLocation()))&&(category==null||category==sound.getSource()));
    }
    /** Queue PCM on an ordinary effect source; do not consume one of the
     * host's few music streaming sources for each player's weapon. */
    @Redirect(method="play",at=@At(value="INVOKE",target="Lnet/minecraft/client/sounds/ChannelAccess;createHandle(Lcom/mojang/blaze3d/audio/Library$Pool;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<ChannelAccess.ChannelHandle> destiny2mod$playlistPool(ChannelAccess access,Library.Pool pool,SoundInstance instance){
        var prepared=destiny2mod$starts.take(instance);
        if(prepared!=null){((NativePcmEffectSound)instance).staticPoolSelected();return prepared;}
        if(instance instanceof NativePcmEffectSound pcm){pcm.staticPoolSelected();pool=Library.Pool.STATIC;}
        return access.createHandle(pool);
    }
}
