package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.EmoteAnimation;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianGaitAnimation;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Observe the existing native skin consumer, executing its original operation
 * once. A held-root/armor cache alone cannot satisfy this witness. */
@Mixin(value={GuardianGaitAnimation.class,GuardianLocomotionAnimation.class,EmoteAnimation.class},remap=false)
public abstract class FeedbackMotionBodyConsumerProbe implements GuardianMotionFeedbackSegment.NativeSkinProbeInstalled {
    @Shadow(remap=false) @Final private AbstractClientPlayer player;

    @WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianClipTransform;sample(Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback$Sample;Ldev/kosmx/playerAnim/core/util/Vec3f;)Ldev/kosmx/playerAnim/core/util/Vec3f;"))
    private Vec3f observed(GuardianMotionClips.Clip clip,String bone,TransformType type,
                          GuardianActionPlayback.Sample sample,Vec3f incoming,Operation<Vec3f> original){
        Vec3f result=original.call(clip,bone,type,sample,incoming);
        GuardianMotionFeedbackSegment.bodyConsumed(player,clip,bone,type,sample,result);
        return result;
    }
}
