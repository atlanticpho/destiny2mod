package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Select body actions before world passes and finish skill composition after the hand pass. */
@Mixin(GameRenderer.class)
abstract class NativeSolarFinishFrameMixin {
    @Inject(method="renderLevel",at=@At("HEAD"))
    private void destiny2mod$beginWorldFrame(DeltaTracker tracker,CallbackInfo ci){NativeSolarMcRenderer.beginWorldFrame(tracker.getGameTimeDeltaPartialTick(false));}
    @Inject(method="renderLevel",at=@At("RETURN"))
    private void destiny2mod$finishSolarFrame(DeltaTracker tracker,CallbackInfo ci){NativeSolarMcRenderer.finishFrame();}
}
