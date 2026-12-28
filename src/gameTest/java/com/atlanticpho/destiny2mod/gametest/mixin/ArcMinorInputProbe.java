package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcMinorPhotonBatch;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Actual accepted publications and individual phase owners. No injected gameplay or draw. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.GuardianActionClient",remap=false)
public abstract class ArcMinorInputProbe {
    @Inject(method="receive",at=@At("HEAD"))
    private static void action(GuardianActionPacket p,CallbackInfo ci){ArcMinorPhotonBatch.action(p);}
    @Mixin(targets="com.atlanticpho.destiny2mod.client.NativeArcAbilityAudioClient",remap=false)
    public static class Paid {
        @Inject(method="receive",at=@At("HEAD"))
        private static void paid(NativeArcAbilityAudioPacket p,CallbackInfo ci){ArcMinorPhotonBatch.paid(p.ownerId(),p.castId(),p.inventoryHash(),p.phase(),p.publishedTick());}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases",remap=false)
    public static class Hits {
        @Inject(method="chainHit",at=@At("HEAD"))
        private static void chain(ChainLightningHitPacket p,CallbackInfo ci){ArcMinorPhotonBatch.chain(p);}
        @Inject(method="discharge",at=@At("HEAD"))
        private static void wave(BallLightningWavePacket p,CallbackInfo ci){ArcMinorPhotonBatch.wave(p);}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio",remap=false)
    public static class Placed {
        @Inject(method="placedWork",at=@At("HEAD"))
        private static void placing(long inventory,int sequence,int work,Entity owner,long cast,net.minecraft.world.phys.Vec3 anchor,int occurrence,CallbackInfo ci){
            ArcMinorPhotonBatch.placing(inventory,sequence,work,owner,cast);
        }
        @Inject(method="placedWork",at=@At("RETURN"))
        private static void ended(CallbackInfo ci){ArcMinorPhotonBatch.endPlacement();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcAudioPlayback",remap=false)
    public static class Playback {
        @Inject(method="playOneShot",at=@At("RETURN"))
        private void played(CallbackInfo ci){ArcMinorPhotonBatch.placedPlayback(this);}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
    public static class Geometry {
        @Inject(method="rasters",at=@At("RETURN"))
        private void prepared(@org.spongepowered.asm.mixin.injection.Coerce Object work,Integer buffer,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<java.util.List<?>> ci){
            com.atlanticpho.destiny2mod.gametest.ArcNativeRenderObserver.preparedMinorGeometry(work,ci.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
    public static class Draw {
        @Inject(method="draw(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleRenderer$Draw;)V",at=@At("RETURN"))
        private void drew(@org.spongepowered.asm.mixin.injection.Coerce Object draw,CallbackInfo ci){
            com.atlanticpho.destiny2mod.gametest.ArcNativeRenderObserver.actualMinorDraw(draw);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeBarricadePresentation",remap=false)
    public static class Barricade {
        @Inject(method="receive",at=@At("HEAD"))
        private static void received(com.atlanticpho.destiny2mod.client.render.NativeBarricadePresentation.Event wall,CallbackInfo ci){
            ArcMinorPhotonBatch.placedBarricade(wall);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases$Phase",remap=false)
    public static class Started {
        @Shadow @Final private Entity owner;
        @Shadow @Final private long inventory,paid;
        @Inject(method="start(F)V",at=@At("RETURN"))
        private void started(float age,CallbackInfo ci){ArcMinorPhotonBatch.started(owner,paid,inventory,this);}
    }
}