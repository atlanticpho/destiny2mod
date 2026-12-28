package com.atlanticpho.destiny2mod.gametest.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.atlanticpho.destiny2mod.client.render.SkillTargetStress;
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeBarricadeRigidRenderer",remap=false)
public abstract class BarricadePassProbe {
 @Inject(method="surface",at=@At("HEAD"))
 private static void enter(@Coerce Object cast,@Coerce Object mesh,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,CallbackInfo ci){SkillTargetStress.enter(2,cast);}
 @Inject(method="surface",at=@At("RETURN"))
 private static void exit(CallbackInfo ci){SkillTargetStress.exit();}
}
