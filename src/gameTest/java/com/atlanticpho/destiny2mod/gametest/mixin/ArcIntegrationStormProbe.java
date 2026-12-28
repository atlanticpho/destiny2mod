package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.ability.NativeStormsEdge;
import com.atlanticpho.destiny2mod.ability.NativeSuperGameplay;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.gametest.ArcIntegrationClientSmoke;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Observes the actual production placement decision; never changes its result. */
@Mixin(value=NativeStormsEdge.class,remap=false)
public abstract class ArcIntegrationStormProbe {
    @Inject(method="impact",at=@At("RETURN"),remap=false)
    private static void arrived(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point,
            NativeSuperGameplay.Profile profile,CallbackInfoReturnable<Boolean> result){
        if(result.getReturnValue())ArcIntegrationClientSmoke.stormImpactCompleted(projectile);
    }
    @Inject(method="destination",at=@At("RETURN"),remap=false)
    private static void placed(@Coerce Object session,GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point,
            CallbackInfoReturnable<Vec3> result){
        ArcIntegrationClientSmoke.stormDestination(projectile,direct,point,result.getReturnValue());
    }
}
