package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfWitness;
import com.atlanticpho.destiny2mod.client.render.IrisGunHandCompat;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Diagnostic only: current meshes/materials traverse the late hand stage. */
@Mixin(IrisGunHandCompat.class)
public abstract class HeldWeaponPerfLateGate {
    private static boolean diagnostic(){return HeldWeaponPerfWitness.enabled()&&Boolean.getBoolean("destiny2mod.heldWeaponPerfLateDiagnostic");}
    @Inject(method="needsSolidHand",at=@At("HEAD"),cancellable=true,require=1)
    private static void solid(ItemStack stack,CallbackInfoReturnable<Boolean> ci){if(diagnostic())ci.setReturnValue(false);}
    @Inject(method="skipCurrentPass",at=@At("HEAD"),cancellable=true,require=1)
    private static void skip(ItemStack stack,CallbackInfoReturnable<Boolean> ci){if(diagnostic())ci.setReturnValue(IrisGunHandCompat.isSolidPass());}
}
