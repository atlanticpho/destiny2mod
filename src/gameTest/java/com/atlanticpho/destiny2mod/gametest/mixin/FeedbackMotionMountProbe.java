package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets;
import com.atlanticpho.destiny2mod.client.animation.SourceSwordPose;
import com.atlanticpho.destiny2mod.client.animation.GuardianPoseComposition;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value={NativeGuardianBodySockets.class,SourceSwordPose.class,GuardianPoseComposition.class},remap=false)
public class FeedbackMotionMountProbe implements GuardianMotionFeedbackSegment.NativeSwordProbeInstalled {
    // Each exact signature belongs to one declared target. There are no
    // cross-target @Shadow fields or remapped application field names.
    @Inject(method="heldRoot(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;Lorg/joml/Vector3f;Z)Z",at=@At("RETURN"),require=0)
    private static void observed(PoseStack pose,ItemStack stack,Vector3f scale,boolean left,CallbackInfoReturnable<Boolean> ci){
        GuardianMotionFeedbackSegment.mount(pose,stack,ci.getReturnValueZ());
    }
    @Inject(method="heldRoot(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;)Z",at=@At("RETURN"),require=0)
    private static void observedSword(PoseStack pose,ItemStack stack,CallbackInfoReturnable<Boolean> ci){
        GuardianMotionFeedbackSegment.swordMount(pose,stack,ci.getReturnValueZ());
    }
    @Inject(method="weaponDelta(Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;FFZ)Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;",at=@At("RETURN"),require=0)
    private static void observedDelta(GuardianMotionClips.Clip base,GuardianMotionClips.Clip action,GuardianMotionClips.Clip reference,
        float time,float weight,boolean shot,CallbackInfoReturnable<GuardianMotionClips.Clip> ci){
        GuardianMotionFeedbackSegment.swordWeaponDelta(action,ci.getReturnValue(),time,weight);
    }
}
