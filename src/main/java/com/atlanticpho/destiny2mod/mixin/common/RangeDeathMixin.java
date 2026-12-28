package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.range.RangeService;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A defeated simulation is removed, without publishing the normal kill/reward event chain. */
@Mixin(LivingEntity.class)
public abstract class RangeDeathMixin {
    @Inject(method="die",at=@At("HEAD"),cancellable=true)
    private void range$defeat(DamageSource source,CallbackInfo ci){var entity=(LivingEntity)(Object)this;if(RangeService.training(entity)){entity.discard();ci.cancel();}}
}
