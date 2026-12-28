package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.ability.NativeClassGameplay;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarRiftFeedback;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=NativeClassGameplay.class,remap=false)
public class FeedbackRiftGameplayProbe {
 @Inject(method="spend",at=@At("HEAD"),require=1) private static void before(ServerPlayer p,NativeClassGameplay.Profile profile,CallbackInfo ci){NativeSolarRiftFeedback.spendBegin(p,profile);}
 @Inject(method="spend",at=@At("RETURN"),require=1) private static void after(ServerPlayer p,NativeClassGameplay.Profile profile,CallbackInfo ci){NativeSolarRiftFeedback.spendReturned(p,profile);}
 @WrapOperation(method="pulse",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/combat/SourceHealing;heal(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;F)V",remap=false),require=1)
 private static void heal(LivingEntity healer,LivingEntity target,float amount,Operation<Void> original){float before=target.getHealth();original.call(healer,target,amount);NativeSolarRiftFeedback.healingReturned(healer,target,amount,before,target.getHealth());}
}
