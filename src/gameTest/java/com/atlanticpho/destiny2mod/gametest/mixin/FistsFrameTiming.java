package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.FistsFrameSamples;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer$Session",remap=false)
public abstract class FistsFrameTiming {
        @Inject(method="render",at=@At("HEAD")) private void start(CallbackInfo ci){FistsFrameSamples.begin("Renderer");}
        @Inject(method="render",at=@At("RETURN")) private void finish(CallbackInfo ci){FistsFrameSamples.end();}
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer$Session",remap=false)
    public static abstract class Finish {
        @Inject(method="finishFrame",at=@At("HEAD")) private void start(CallbackInfo ci){FistsFrameSamples.begin("Finish");}
        @Inject(method="finishFrame",at=@At("RETURN")) private void finish(CallbackInfo ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsStartPresentation",remap=false)
    public static abstract class FistsOwners {
        @Inject(method="liveCasts",at=@At("HEAD")) private static void start(CallbackInfoReturnable<?> ci){FistsFrameSamples.begin("FistsOwners");}
        @Inject(method="liveCasts",at=@At("RETURN")) private static void finish(CallbackInfoReturnable<?> ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsHostFacts",remap=false)
    public static abstract class FistsStep {
        @Inject(method="liveSources",at=@At("HEAD")) private static void start(CallbackInfoReturnable<?> ci){FistsFrameSamples.begin("FistsStep");}
        @Inject(method="liveSources",at=@At("RETURN")) private static void finish(CallbackInfoReturnable<?> ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsMcAudioPlayback",remap=false)
    public static abstract class Sound {
        @Inject(method="post",at=@At("HEAD")) private void start(CallbackInfoReturnable<?> ci){FistsFrameSamples.begin("Sound");}
        @Inject(method="post",at=@At("RETURN")) private void finish(CallbackInfoReturnable<?> ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
    public static abstract class DrawParticles {
        @Inject(method="renderPrepared",at=@At("HEAD")) private void start(CallbackInfoReturnable<?> ci){FistsFrameSamples.begin("DrawParticles");}
        @Inject(method="renderPrepared",at=@At("RETURN")) private void finish(CallbackInfoReturnable<?> ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
    public static abstract class PrepareParticles {
        @Inject(method="prepare(Ljava/util/List;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;FLjava/util/Set;)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleCollector$Prepared;",at=@At("HEAD")) private void start(CallbackInfoReturnable<?> ci){FistsFrameSamples.begin("PrepareParticles");}
        @Inject(method="prepare(Ljava/util/List;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;FLjava/util/Set;)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleCollector$Prepared;",at=@At("RETURN")) private void finish(CallbackInfoReturnable<?> ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsWholeOwner",remap=false)
    public static abstract class PersistentPhases {
        @Inject(method="startPersistent",at=@At("HEAD")) private void start(CallbackInfo ci){FistsFrameSamples.begin("PersistentPhases");}
        @Inject(method="startPersistent",at=@At("RETURN")) private void finish(CallbackInfo ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsCompleteBindings",remap=false)
    public static abstract class AllocationContext {
        @Inject(method="context",at=@At("HEAD")) private void start(CallbackInfoReturnable<?> ci){FistsFrameSamples.begin("AllocationContext");}
        @Inject(method="context",at=@At("RETURN")) private void finish(CallbackInfoReturnable<?> ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsWholeOwner$Phase",remap=false)
    public static abstract class PhaseEntry {
        @Inject(method="start",at=@At("HEAD")) private void start(CallbackInfo ci){FistsFrameSamples.begin("PhaseEntry");}
        @Inject(method="start",at=@At("RETURN")) private void finish(CallbackInfo ci){FistsFrameSamples.end();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRecords",remap=false)
    public static abstract class ParticleSimulation {
        @Inject(method="advance(Lcom/atlanticpho/destiny2mod/client/render/NativeSkillParticleBatch;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrame;FF)Ljava/util/List;",at=@At("HEAD")) private void start(CallbackInfoReturnable<?> ci){FistsFrameSamples.begin("ParticleSimulation");}
        @Inject(method="advance(Lcom/atlanticpho/destiny2mod/client/render/NativeSkillParticleBatch;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrame;FF)Ljava/util/List;",at=@At("RETURN")) private void finish(CallbackInfoReturnable<?> ci){FistsFrameSamples.end();}
    }
}
