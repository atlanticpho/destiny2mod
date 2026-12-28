package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.armor.ArmorEffects;import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ArmorEffects.class,remap=false)
public class FeedbackRiftArmorDamageProbe {
 @Inject(method="damage",at=@At("HEAD"),require=1) private static void before(LivingIncomingDamageEvent e,CallbackInfo ci){NativeSolarRiftFeedback.armorDamageBegin(e);}
 @Inject(method="damage",at=@At("RETURN"),require=1) private static void after(LivingIncomingDamageEvent e,CallbackInfo ci){NativeSolarRiftFeedback.armorDamageReturned(e);}
}
