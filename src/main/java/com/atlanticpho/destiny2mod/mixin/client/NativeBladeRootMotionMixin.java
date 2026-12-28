package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.NativeBladeRootMotionClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Current1.21.1 standard travel uses this one friction-helper SELF move. */
@Mixin(LivingEntity.class)
public abstract class NativeBladeRootMotionMixin {
    @Inject(method="travel(Lnet/minecraft/world/phys/Vec3;)V",at=@At("HEAD"))
    private void destiny2$bladeRootBegin(Vec3 input,CallbackInfo ci){if((Object)this instanceof LocalPlayer p)NativeBladeRootMotionClient.beginTravel(p);}
    @ModifyArg(method="handleRelativeFrictionAndCalculateMovement(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"),index=1)
    private Vec3 destiny2$bladeRootY(Vec3 original){return (Object)this instanceof LocalPlayer p?NativeBladeRootMotionClient.movement(p,original):original;}
    @Inject(method="travel(Lnet/minecraft/world/phys/Vec3;)V",at=@At("RETURN"))
    private void destiny2$bladeRootEnd(Vec3 input,CallbackInfo ci){if((Object)this instanceof LocalPlayer p)NativeBladeRootMotionClient.endTravel(p);}
}
