package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.render.NativeBeamEffects;
import com.atlanticpho.destiny2mod.gametest.SourceProjectilePerfWitness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(NativeBeamEffects.class)
public abstract class SourceProjectilePerfBeamProbe {
    @Inject(method="render",at=@At("HEAD"),require=1)private static void start(CallbackInfo ci){SourceProjectilePerfWitness.begin("beam");}
    @Inject(method="render",at=@At("RETURN"),require=1)private static void end(CallbackInfo ci){SourceProjectilePerfWitness.end("beam");}
}
