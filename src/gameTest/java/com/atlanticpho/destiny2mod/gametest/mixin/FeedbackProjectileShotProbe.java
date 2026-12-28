package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.entity.shooter.LivingEntityShoot;
import com.atlanticpho.destiny2mod.gametest.GuardianProjectileFeedbackFixture;
import com.atlanticpho.destiny2mod.gametest.GuardianThermalHudFeedbackFixture;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=LivingEntityShoot.class,remap=false)
public abstract class FeedbackProjectileShotProbe {
    @Shadow(remap=false) @Final private LivingEntity shooter;
    @Inject(method="shoot(Ljava/util/function/Supplier;Ljava/util/function/Supplier;J)Lcom/atlanticpho/destiny2mod/api/entity/ShootResult;",at=@At("RETURN"),require=1,remap=false)
    private void feedbackShot(CallbackInfoReturnable<ShootResult> result){
        GuardianProjectileFeedbackFixture.observedShot(shooter,result.getReturnValue());
        GuardianThermalHudFeedbackFixture.observedShot(shooter,result.getReturnValue());
    }
}
