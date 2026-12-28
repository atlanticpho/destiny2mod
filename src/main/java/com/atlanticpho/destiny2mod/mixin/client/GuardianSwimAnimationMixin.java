package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Rendering-only query: does not change the pose, collision box or real swim state. */
@Mixin(LivingEntity.class)
public abstract class GuardianSwimAnimationMixin {
    @Inject(method = "getSwimAmount", at = @At("RETURN"), cancellable = true)
    private void destiny2mod_slidePose(float partialTick, CallbackInfoReturnable<Float> callback) {
        if ((Object)this instanceof AbstractClientPlayer player && GuardianActionClient.suppressSwimAnimation(player))
            callback.setReturnValue(0f);
    }
}
