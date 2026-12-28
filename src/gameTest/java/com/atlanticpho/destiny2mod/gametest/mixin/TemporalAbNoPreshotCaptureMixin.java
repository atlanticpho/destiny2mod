package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.gametest.SourceBowCycleClientSmoke;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Development-only timing control: omit pre-release image readback/PNG writing, retain released captures. */
@Mixin(value = SourceBowCycleClientSmoke.class, remap = false)
public abstract class TemporalAbNoPreshotCaptureMixin {
    @Unique private static final AtomicBoolean destiny2mod$temporalAbPreshotWitness = new AtomicBoolean();

    @Inject(method = "capture(Lnet/minecraft/client/Minecraft;Ljava/lang/String;)V",
        at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private static void destiny2mod$temporalAbNoPreshotCapture(Minecraft mc, String suffix, CallbackInfo ci) {
        if (!suffix.startsWith("draw-")) return;
        if (destiny2mod$temporalAbPreshotWitness.compareAndSet(false, true)) {
            Destiny2Mod.LOGGER.info("[TemporalAB] skipped_pre_release_capture suffix={}; released screenshots retained, production rendering and Photon/TAA unchanged.", suffix);
        }
        ci.cancel();
    }
}
