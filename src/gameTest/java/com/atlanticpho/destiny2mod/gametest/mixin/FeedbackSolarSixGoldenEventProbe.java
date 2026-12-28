package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GuardianElementEffects.class,remap=false)
public class FeedbackSolarSixGoldenEventProbe {
    @Inject(method="receive",at=@At("RETURN"))
    private static void observed(int owner,long inventory,GuardianElement element,String phase,Vec3 point,Vec3 direction,
            float radius,int duration,long event,long tick,CallbackInfo ci){NativeSolarSixFxClientObserver.deliveredGolden(owner,inventory,phase,event,tick);}
}
