package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import net.minecraft.world.damagesource.DamageSource;import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public class FeedbackRiftDamageResultProbe {
 @Inject(method="hurt",at=@At("HEAD"),require=1) private void before(DamageSource source,float amount,CallbackInfoReturnable<Boolean> ci){NativeSolarRiftFeedback.hurtBegin((LivingEntity)(Object)this,source);}
 @Inject(method="hurt",at=@At("RETURN"),require=1) private void after(DamageSource source,float amount,CallbackInfoReturnable<Boolean> ci){NativeSolarRiftFeedback.hurtReturned((LivingEntity)(Object)this,source,ci.getReturnValue());}
}
