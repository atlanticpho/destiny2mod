package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcSuperPresentationSmoke;
import java.nio.ByteBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcAudioPlayback$Pcm",remap=false)
public class ArcSuperPresentationPcmProbe {
    @Inject(method="read(I)Ljava/nio/ByteBuffer;",at=@At("RETURN"),remap=false)
    private void returned(int requested,CallbackInfoReturnable<ByteBuffer> result){
        ArcSuperPresentationSmoke.pcmReturned(this,result.getReturnValue());
    }
}
