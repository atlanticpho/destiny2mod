package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.range.RangeService;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep AI/look/attack ticks running while blocking physical displacement of stationary targets. */
@Mixin(Entity.class)
public abstract class RangeMovementMixin {
    @Inject(method="move",at=@At("HEAD"),cancellable=true)
    private void range$holdPosition(MoverType type,Vec3 delta,CallbackInfo ci){
        var entity=(Entity)(Object)this;
        if(RangeService.stationary(entity)){entity.setDeltaMovement(Vec3.ZERO);entity.fallDistance=0;ci.cancel();}
    }
}
