package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.PhotonHandTemporalPatch;
import java.util.concurrent.atomic.AtomicBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Development-only ablation: use Photon's original composite source together with the writer bypass. */
@Mixin(value = PhotonHandTemporalPatch.class, remap = false)
public abstract class TemporalAbNativePhotonConsumerMixin {
    @Unique private static final AtomicBoolean destiny2mod$temporalAbConsumerWitness = new AtomicBoolean();

    @Inject(method = "patch(Ljava/lang/String;)Ljava/lang/String;", at = @At("HEAD"),
        cancellable = true, require = 1, remap = false)
    private static void destiny2mod$temporalAbNativePhotonConsumer(String source,
            CallbackInfoReturnable<String> ci) {
        if (destiny2mod$temporalAbConsumerWitness.compareAndSet(false, true)) {
            Destiny2Mod.LOGGER.info("[TemporalAB] Actual composite source bypass entered; original source returned byte-for-byte. Development ablation only; Photon/TAA settings unchanged.");
        }
        ci.setReturnValue(source);
    }
}
