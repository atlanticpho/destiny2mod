package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfWitness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Test-only nested CPU scopes. No screenshots, GL state queries or GPU timers. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects",remap=false)
public abstract class HeldWeaponPerfHotPathProbe {
    @Inject(method="capture",at=@At("HEAD"),require=1)
    private static void captureBegin(CallbackInfo ci){HeldWeaponPerfWitness.scopeBegin("native_weapon_effects_capture",false);}
    @Inject(method="capture",at=@At("RETURN"),require=1)
    private static void captureEnd(CallbackInfo ci){HeldWeaponPerfWitness.scopeEnd("native_weapon_effects_capture");}
    @Inject(method="profile",at=@At("HEAD"),require=1)
    private static void profileBegin(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeBegin("native_world_effects_profile",false);}
    @Inject(method="profile",at=@At("RETURN"),require=1)
    private static void profileEnd(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeEnd("native_world_effects_profile");}
    @Inject(method="anchor",at=@At("HEAD"),require=1)
    private static void anchorBegin(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeBegin("native_weapon_effects_anchor",false);}
    @Inject(method="anchor",at=@At("RETURN"),require=1)
    private static void anchorEnd(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeEnd("native_weapon_effects_anchor");}

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash",remap=false)
    public abstract static class Flash {
        @Inject(method="enqueue",at=@At("HEAD"),require=1)
        private static void enqueueBegin(CallbackInfo ci){HeldWeaponPerfWitness.scopeBegin("native_muzzle_enqueue",false);}
        @Inject(method="enqueue",at=@At("RETURN"),require=1)
        private static void enqueueEnd(CallbackInfo ci){HeldWeaponPerfWitness.scopeEnd("native_muzzle_enqueue");}
        @Inject(method="profile",at=@At("HEAD"),require=1)
        private static void profileBegin(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeBegin("native_muzzle_profile",false);}
        @Inject(method="profile",at=@At("RETURN"),require=1)
        private static void profileEnd(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeEnd("native_muzzle_profile");}
        @Inject(method="prepare",at=@At("HEAD"),require=1)
        private static void prepareBegin(CallbackInfo ci){HeldWeaponPerfWitness.scopeBegin("native_muzzle_prepare",false);}
        @Inject(method="prepare",at=@At("RETURN"),require=1)
        private static void prepareEnd(CallbackInfo ci){HeldWeaponPerfWitness.scopeEnd("native_muzzle_prepare");}
    }

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeWeaponLayers",remap=false)
    public abstract static class Layers {
        @Inject(method="begin",at=@At("HEAD"),require=1)
        private static void begin(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeBegin("native_weapon_layers_begin",false);}
        @Inject(method="begin",at=@At("RETURN"),require=1)
        private static void end(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeEnd("native_weapon_layers_begin");}
        @Inject(method="advance",at=@At("HEAD"),require=1)
        private static void advanceBegin(CallbackInfo ci){HeldWeaponPerfWitness.scopeBegin("native_weapon_layers_advance",false);}
        @Inject(method="advance",at=@At("RETURN"),require=1)
        private static void advanceEnd(CallbackInfo ci){HeldWeaponPerfWitness.scopeEnd("native_weapon_layers_advance");}
    }

    @Mixin(targets="com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine",remap=false)
    public abstract static class Animation {
        @Inject(method="update",at=@At("HEAD"),require=1)
        private void updateBegin(CallbackInfo ci){HeldWeaponPerfWitness.scopeBegin("native_source_state_update",false);}
        @Inject(method="update",at=@At("RETURN"),require=1)
        private void updateEnd(CallbackInfo ci){HeldWeaponPerfWitness.scopeEnd("native_source_state_update");}
        @Inject(method="adsReferenceAnimation",at=@At("HEAD"),require=1)
        private void referenceBegin(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeBegin("native_source_ads_reference",false);}
        @Inject(method="adsReferenceAnimation",at=@At("RETURN"),require=1)
        private void referenceEnd(CallbackInfoReturnable<Object> ci){HeldWeaponPerfWitness.scopeEnd("native_source_ads_reference");}
    }
}
