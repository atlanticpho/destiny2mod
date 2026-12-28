package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfWitness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Test-only GPU timestamps around the actual Iris fullscreen draw.
 * Iris 1.8.14 constructs Pass.name from ProgramSource.getName(), then passes
 * it unchanged to renderAll's second GLDebug.pushGroup call inside its loop.
 * Observe that existing argument rather than querying GL state or guessing
 * which program is bound. No source/pass/rendering argument is changed.
 */
@Pseudo
@Mixin(targets="net.irisshaders.iris.pipeline.CompositeRenderer",remap=false)
public abstract class HeldWeaponPerfCompositeProbe {
    @Unique private String destiny2mod$heldPerfScope;

    @Inject(method="renderAll",at=@At("HEAD"),require=1)
    private void destiny2mod$resetObservedPass(CallbackInfo ci) {
        destiny2mod$heldPerfScope=null;
    }

    @ModifyArg(method="renderAll",at=@At(value="INVOKE",
        target="Lnet/irisshaders/iris/gl/GLDebug;pushGroup(ILjava/lang/String;)V",ordinal=1),
        index=1,require=1)
    private String destiny2mod$observeSourceProgramName(String name) {
        destiny2mod$heldPerfScope=HeldWeaponPerfWitness.enabled()?switch(name) {
            // The actual installed Photon's wrappers include d3_ao,
            // d4_deferred_shading and c4_taa_exposure respectively.
            // Keep real source-program names in output for auditing.
            case "deferred3" -> "iris_fullscreen_deferred3";
            case "deferred4" -> "iris_fullscreen_deferred4";
            case "composite4" -> "iris_fullscreen_composite4";
            default -> null;
        }:null;
        return name;
    }

    @Inject(method="renderAll",at=@At(value="INVOKE",
        target="Lnet/irisshaders/iris/pathways/FullScreenQuadRenderer;renderQuad()V"),require=1)
    private void destiny2mod$beginFullscreenGpu(CallbackInfo ci) {
        if(destiny2mod$heldPerfScope!=null)
            HeldWeaponPerfWitness.scopeBegin(destiny2mod$heldPerfScope,true);
    }

    @Inject(method="renderAll",at=@At(value="INVOKE",
        target="Lnet/irisshaders/iris/pathways/FullScreenQuadRenderer;renderQuad()V",shift=At.Shift.AFTER),require=1)
    private void destiny2mod$endFullscreenGpu(CallbackInfo ci) {
        if(destiny2mod$heldPerfScope!=null)
            HeldWeaponPerfWitness.scopeEnd(destiny2mod$heldPerfScope);
    }
}
