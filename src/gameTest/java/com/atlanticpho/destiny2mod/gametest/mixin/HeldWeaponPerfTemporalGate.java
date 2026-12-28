package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfWitness;
import com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** A/B bypass exists only in gameTest; no production switch or user shaderpack edits. */
@Mixin(IrisWeaponTemporalBridge.class)
public abstract class HeldWeaponPerfTemporalGate {
    @Inject(method="patchCompositeSource",at=@At("HEAD"),cancellable=true,require=1)
    private static void source(String source,CallbackInfoReturnable<String> ci){if(HeldWeaponPerfWitness.bypass()){HeldWeaponPerfWitness.bypassedPatches++;ci.setReturnValue(source);}}
    @Inject(method="capture",at=@At("HEAD"),cancellable=true,require=1)
    private static void capture(ItemStack stack,PoseStack pose,BedrockGunModel model,CallbackInfo ci){
        if(HeldWeaponPerfWitness.bypass()){HeldWeaponPerfWitness.bypassedCaptures++;ci.cancel();return;}HeldWeaponPerfWitness.scopeBegin("temporal_capture",false);
    }
    @Inject(method="capture",at=@At("RETURN"),require=1)
    private static void captured(ItemStack stack,PoseStack pose,BedrockGunModel model,CallbackInfo ci){if(!HeldWeaponPerfWitness.bypass())HeldWeaponPerfWitness.scopeEnd("temporal_capture");}
    @Inject(method="enabled",at=@At("HEAD"),cancellable=true,require=1)
    private static void enabled(CallbackInfoReturnable<Boolean> ci){if(HeldWeaponPerfWitness.bypass()){HeldWeaponPerfWitness.bypassedUniforms++;ci.setReturnValue(false);return;}HeldWeaponPerfWitness.scopeBegin("temporal_uniform",false);}
    @Inject(method="enabled",at=@At("RETURN"),require=1)
    private static void enabledEnd(CallbackInfoReturnable<Boolean> ci){if(!HeldWeaponPerfWitness.bypass())HeldWeaponPerfWitness.scopeEnd("temporal_uniform");}
}
