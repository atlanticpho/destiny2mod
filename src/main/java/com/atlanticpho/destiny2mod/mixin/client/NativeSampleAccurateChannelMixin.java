package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.sound.NativeSampleAccurateStream;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.sounds.AudioStream;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Channel.class)
public abstract class NativeSampleAccurateChannelMixin {
    @Shadow private AudioStream stream;
    @Shadow private int streamingBufferSize;
    @Shadow @Final private int source;
    @Inject(method="removeProcessedBuffers",at=@At("RETURN"))
    private void destiny2mod$completed(CallbackInfoReturnable<Integer> result){
        if(stream instanceof NativeSampleAccurateStream playlist)
            playlist.processed((long)result.getReturnValue()*streamingBufferSize);
    }
    @Inject(method="updateStream",at=@At("TAIL"))
    private void destiny2mod$playing(CallbackInfo ignored){
        if(stream instanceof NativeSampleAccurateStream playlist){
            int state=AL10.alGetSourcei(source,AL10.AL_SOURCE_STATE);
            playlist.channelState(state==AL10.AL_PLAYING,state==AL10.AL_STOPPED,AL10.alGetSourcei(source,AL10.AL_BUFFERS_QUEUED));
        }
    }
}
