package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.combat.StasisCrystalCombat;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suspend the AI/travel portion, retaining base ticks and saved NoAI state. */
@Mixin(Mob.class)
public abstract class StasisFreezeAiMixin {
    @Inject(method="aiStep", at=@At("HEAD"), cancellable=true)
    private void d2$freezeAi(CallbackInfo ci){
        var mob=(Mob)(Object)this;
        if(!mob.level().isClientSide&&StasisCrystalCombat.frozen(mob))ci.cancel();
    }
}
