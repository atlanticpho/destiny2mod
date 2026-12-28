package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Exact actual wrapper identities; no event subscriber and no playback call. */
@Mixin(targets={"com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio",
    "com.atlanticpho.destiny2mod.client.render.NativeSolarWarlockMeleeAudio"},remap=false)
public class FeedbackSmallSkillAudioOwnerProbe {
    @Inject(method="<init>",at=@At("RETURN"))
    private void ownerCreated(CallbackInfo ci){NativeSmallSkillAudioFeedback.ownerCreated(this);}
    @Inject(method="close",at=@At("RETURN"))
    private void ownerClosed(CallbackInfo ci){NativeSmallSkillAudioFeedback.ownerClosed(this);}
    @Inject(method="close",at=@At("HEAD"))
    private void ownerClosing(CallbackInfo ci){NativeSmallSkillAudioFeedback.ownerClosing(this);}
}
