package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
/** One actual generic-body composition call, not a second pose query. */
@Mixin(value=GuardianLocomotionAnimation.class,remap=false)
public abstract class FeedbackMotionWarlockBodyConsumerProbe implements GuardianMotionFeedbackSegment.WarlockBodyProbeInstalled {
    @Shadow(remap=false) @Final private AbstractClientPlayer player;
    @WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianActionComposition;sample(Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionDefinitions$Definition;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback$Sample;Ldev/kosmx/playerAnim/core/util/Vec3f;Z)Ldev/kosmx/playerAnim/core/util/Vec3f;"))
    private Vec3f observed(GuardianActionDefinitions.Definition definition,GuardianMotionClips.Clip clip,String bone,TransformType type,
        GuardianActionPlayback.Sample sample,Vec3f incoming,boolean crouching,Operation<Vec3f> original,@Local(argsOnly=true) float tickDelta){
        var result=original.call(definition,clip,bone,type,sample,incoming,crouching);
        GuardianMotionFeedbackSegment.warlockBodyComposed(player,definition,clip,bone,type,sample,result,tickDelta);return result;
    }
}
