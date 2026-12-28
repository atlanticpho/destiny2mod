package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.combat.StasisCrystalCombat;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class StasisFreezeMovementMixin {
    @Inject(method="move", at=@At("HEAD"), cancellable=true)
    private void d2$freezeMove(MoverType type,Vec3 movement,CallbackInfo ci){
        if((Object)this instanceof LivingEntity living&&(living.level().isClientSide
                ? living instanceof net.minecraft.world.entity.player.Player&&living.getPersistentData().getLong("d2_move_frozen_until")>living.level().getGameTime()
                : StasisCrystalCombat.frozen(living))){
            living.setDeltaMovement(Vec3.ZERO);living.fallDistance=0;ci.cancel();
        }
    }
}
