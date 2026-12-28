package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.PhotonWeaponMotionPatch;
import java.util.concurrent.atomic.AtomicBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Development-only ablation: leave the original paired shaders intact, with Photon/TAA enabled. */
@Mixin(value = PhotonWeaponMotionPatch.class, remap = false)
public abstract class TemporalAbNoOwnedWriterMixin {
    @Unique private static final AtomicBoolean destiny2mod$temporalAbWriterWitness = new AtomicBoolean();

    @Inject(method = "patch(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Lcom/atlanticpho/destiny2mod/client/render/PhotonWeaponMotionPatch$Pair;",
        at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private static void destiny2mod$temporalAbNoOwnedWriter(String vertex, String geometry,
            String control, String evaluation, String fragment, boolean skinStorage,
            CallbackInfoReturnable<PhotonWeaponMotionPatch.Pair> ci) {
        if (destiny2mod$temporalAbWriterWitness.compareAndSet(false, true)) {
            Destiny2Mod.LOGGER.info("[TemporalAB] Actual six-argument paired writer bypass entered; original vertex/fragment returned, patched=false. Development ablation only; Photon/TAA settings unchanged.");
        }
        ci.setReturnValue(new PhotonWeaponMotionPatch.Pair(vertex, fragment, false));
    }
}
