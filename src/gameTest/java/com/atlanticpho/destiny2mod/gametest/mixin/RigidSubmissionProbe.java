package com.atlanticpho.destiny2mod.gametest.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.atlanticpho.destiny2mod.client.render.SkillTargetStress;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshRenderer",remap=false)
public abstract class RigidSubmissionProbe {
 @Inject(method="rigidSource",at=@At("RETURN"))
 private void submitted(CallbackInfoReturnable<Integer> ci){if(ci.getReturnValueI()>0)SkillTargetStress.drawn();}
}
