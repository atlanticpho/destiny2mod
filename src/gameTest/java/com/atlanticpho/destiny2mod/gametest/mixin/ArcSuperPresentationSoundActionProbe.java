package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcSuperPresentationSmoke;
import com.google.gson.JsonObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcAudioPlayback",remap=false)
public class ArcSuperPresentationSoundActionProbe {
    @Inject(method="playOneShot",at=@At("RETURN"),require=1)
    private void submitted(@Coerce Object source,@Coerce Object placement,@Coerce Object inputs,CallbackInfo ci){
        ArcSuperPresentationSmoke.soundSubmitted(this,source);
    }
    @Inject(method="action",at=@At("HEAD"),remap=false)
    private void observedAction(@Coerce Object session,JsonObject action,@Coerce Object timing,CallbackInfo ci){
        ArcSuperPresentationSmoke.soundAction(this,session,action,timing);
    }
}
