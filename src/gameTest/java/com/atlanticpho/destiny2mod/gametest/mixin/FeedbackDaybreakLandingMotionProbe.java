package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeDaybreakMotionFeedback;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=NativeWarlockSuperMotion.class,remap=false)
public final class FeedbackDaybreakLandingMotionProbe {
    @Inject(method="fullBody",at=@At("RETURN"),require=1)
    private static void completedSwing(Player player,GuardianActionClient.MotionFrame source,CallbackInfoReturnable<GuardianActionClient.MotionFrame> result){
        NativeDaybreakMotionFeedback.swingPose(player,source,result.getReturnValue());
    }
    @Inject(method="landing(Lnet/minecraft/world/entity/player/Player;FLcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;)Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;",at=@At("RETURN"))
    private static void actual(Player player,float partial,GuardianMotionClips.Clip base,CallbackInfoReturnable<GuardianMotionClips.Clip> cir){NativeDaybreakMotionFeedback.landing(player,base,cir.getReturnValue());}
}
