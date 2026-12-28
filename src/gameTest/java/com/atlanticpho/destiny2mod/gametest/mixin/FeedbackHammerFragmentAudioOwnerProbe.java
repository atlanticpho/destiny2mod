package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.TitanHoSFragmentAudioFeedback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Observe the real factory RETURN; does not construct a phase or audio owner. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeTitanSuperAudio",remap=false)
public class FeedbackHammerFragmentAudioOwnerProbe {
    @Inject(method="hammer",at=@At("RETURN"))
    private static void actualOwner(@Coerce Object phase,CallbackInfoReturnable<Object> result){
        TitanHoSFragmentAudioFeedback.ownerCreated(phase,result.getReturnValue());
    }
}
