package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.EmoteAnimation;
import com.atlanticpho.destiny2mod.gametest.ArcIntegrationClientSmoke;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Observe actual skin transforms, with one unchanged original invocation. */
@Mixin(value=EmoteAnimation.class,remap=false)
public abstract class ArcNativeSkinProbe {
    @Shadow(remap=false) @Final private AbstractClientPlayer player;
    @WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianClipTransform;sample(Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback$Sample;Ldev/kosmx/playerAnim/core/util/Vec3f;)Ldev/kosmx/playerAnim/core/util/Vec3f;"))
    private Vec3f consumed(GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f incoming,Operation<Vec3f> original){
        var result=original.call(clip,bone,type,sample,incoming);
        ArcIntegrationClientSmoke.nativeSkinConsumed(player,clip,bone,type,result);
        return result;
    }
    @Mixin(value=com.atlanticpho.destiny2mod.client.GuardianActionClient.class,remap=false)
    public static class Action {
        @org.spongepowered.asm.mixin.injection.Inject(method="motionFrame",at=@At("RETURN"),require=1)
        private static void returned(net.minecraft.world.entity.LivingEntity entity,float partial,
                org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame> cir){
            ArcIntegrationClientSmoke.nativeMotionReturned(entity,cir.getReturnValue());
        }
    }
    @Mixin(value=com.atlanticpho.destiny2mod.client.mobility.EmoteFacing.class,remap=false)
    public static class Facing {
        @org.spongepowered.asm.mixin.injection.Inject(method="render",at=@At("HEAD"),require=1)
        private static void before(net.minecraft.world.entity.player.Player p,float yaw,Runnable draw,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.atlanticpho.destiny2mod.gametest.ArcNativeStaffTravelClientSegment.facingEnter(p,yaw);}
        @org.spongepowered.asm.mixin.injection.Inject(method="render",at=@At("RETURN"),require=1)
        private static void after(net.minecraft.world.entity.player.Player p,float yaw,Runnable draw,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){com.atlanticpho.destiny2mod.gametest.ArcNativeStaffTravelClientSegment.facingExit(p);}
    }
    @Mixin(value=com.atlanticpho.destiny2mod.client.animation.NativeArcStaffTravelMotion.class,remap=false)
    public static class StaffTravelFacing {
        @org.spongepowered.asm.mixin.injection.Inject(method="facingYaw",at=@At("RETURN"),require=1)
        private static void returned(net.minecraft.world.entity.player.Player p,float partial,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> ci){com.atlanticpho.destiny2mod.gametest.ArcNativeStaffTravelClientSegment.facingGateReturned(p,partial,ci.getReturnValue());}
    }
    @Mixin(value={com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.class,
                  com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianGaitAnimation.class},remap=false)
    public static class MovementSkin {
        @org.spongepowered.asm.mixin.Unique private com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame arcMovementFrame;
        @org.spongepowered.asm.mixin.Unique private long arcMovementCast;

        @WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/animation/NativeGuardianAirPose;actionFrame(Lnet/minecraft/world/entity/player/Player;F)Lcom/atlanticpho/destiny2mod/client/GuardianActionClient$MotionFrame;"),require=1)
        private com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame movement(net.minecraft.world.entity.player.Player owner,float partial,Operation<com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame> original){
            var frame=original.call(owner,partial);
            arcMovementFrame=frame!=null&&com.atlanticpho.destiny2mod.gametest.ArcMinorPhotonBatch.observing()
                    &&owner==net.minecraft.client.Minecraft.getInstance().player?frame:null;
            arcMovementCast=arcMovementFrame==null?0:com.atlanticpho.destiny2mod.client.GuardianActionClient.airMovementInstance(owner);
            return frame;
        }
        @WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianClipTransform;sample(Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback$Sample;Ldev/kosmx/playerAnim/core/util/Vec3f;)Ldev/kosmx/playerAnim/core/util/Vec3f;"),require=1)
        private Vec3f movementSkin(GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f incoming,Operation<Vec3f> original){
            var result=original.call(clip,bone,type,sample,incoming);
            var frame=arcMovementFrame;arcMovementFrame=null;
            if(frame!=null&&frame.clip()==clip&&frame.sample()==sample&&sample.active()&&sample.weight()>0
                    &&type==TransformType.ROTATION&&arcMovementCast>0)
                com.atlanticpho.destiny2mod.gametest.ArcMinorPhotonBatch.movementSkin(arcMovementCast,frame.definition().clip(),bone);
            return result;
        }
    }
    @Mixin(value=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.class,remap=false)
    public static class FistsCycles {
        @org.spongepowered.asm.mixin.injection.Inject(method="cyclePose",at=@At("RETURN"),require=1)
        private static void sampled(net.minecraft.world.entity.player.Player player,float partial,
                com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundAssets.Cycle cycle,
                GuardianMotionClips.Clip clip,float time,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<java.util.Map<String,float[]>> result){
            com.atlanticpho.destiny2mod.gametest.ArcNativeFistsCompleteObserver.groundCycle(player,cycle.clip(),time);
        }
    }
    @Mixin(value=com.atlanticpho.destiny2mod.client.animation.NativeGuardianAirPose.class,remap=false)
    public static class FistsAir {
        @org.spongepowered.asm.mixin.injection.Inject(method="pose",at=@At("RETURN"),require=1)
        private static void sampled(net.minecraft.world.entity.player.Player player,float partial,
                com.atlanticpho.destiny2mod.client.animation.NativeGuardianAirAssets.Source source,float time,
                org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<java.util.Map<String,float[]>> result){
            if(source!=null&&result.getReturnValue()!=null)com.atlanticpho.destiny2mod.gametest.ArcNativeFistsCompleteObserver.groundCycle(player,source.clip(),time);
        }
    }
}
