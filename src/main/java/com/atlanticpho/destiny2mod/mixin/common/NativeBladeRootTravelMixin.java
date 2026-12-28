package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.ability.NativeBladeRootMotionServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The paid Blade source owns vertical displacement on both simulation sides. */
@Mixin(LivingEntity.class)
public abstract class NativeBladeRootTravelMixin {
    @Inject(method="travel(Lnet/minecraft/world/phys/Vec3;)V",at=@At("HEAD"))
    private void destiny2$bladeServerBegin(Vec3 input,CallbackInfo ci){
        if((Object)this instanceof ServerPlayer p)NativeBladeRootMotionServer.beginTravel(p);
    }
    @ModifyArg(method="handleRelativeFrictionAndCalculateMovement(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"),index=1)
    private Vec3 destiny2$bladeServerVertical(Vec3 original){
        return (Object)this instanceof ServerPlayer p?NativeBladeRootMotionServer.movement(p,original):original;
    }
    @Inject(method="travel(Lnet/minecraft/world/phys/Vec3;)V",at=@At("RETURN"))
    private void destiny2$bladeServerEnd(Vec3 input,CallbackInfo ci){
        if((Object)this instanceof ServerPlayer p)NativeBladeRootMotionServer.endTravel(p);
    }
}
