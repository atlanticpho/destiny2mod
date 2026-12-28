package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback;
import com.atlanticpho.destiny2mod.gametest.feedback.TitanHoSFragmentAudioFeedback;
import java.nio.ByteBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only the real AudioStream.read return is counted. Does not call read again,
 * change the returned buffer, or submit any sound. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcAudioPlayback$Pcm",remap=false)
public class FeedbackSmallSkillAudioPcmProbe {
    @Unique private NativeSmallSkillAudioFeedback.ReadHead destiny2mod$audioReadHead;
    @Unique private NativeSmallSkillAudioFeedback.ReadHead destiny2mod$hammerReadHead;
    @Inject(method="read(I)Ljava/nio/ByteBuffer;",at=@At("HEAD"))
    private void beforeRead(int size,CallbackInfoReturnable<ByteBuffer> cir){destiny2mod$audioReadHead=NativeSmallSkillAudioFeedback.pcmBeginning(this);destiny2mod$hammerReadHead=TitanHoSFragmentAudioFeedback.pcmBeginning(this);}
    @Inject(method="read(I)Ljava/nio/ByteBuffer;",at=@At("RETURN"))
    private void returnedRead(int size,CallbackInfoReturnable<ByteBuffer> cir){NativeSmallSkillAudioFeedback.pcmReturned(this,cir.getReturnValue(),destiny2mod$audioReadHead);TitanHoSFragmentAudioFeedback.pcmReturned(this,cir.getReturnValue(),destiny2mod$hammerReadHead);}
}
