package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeDaybreakMotionFeedback;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=NativeGuardianGroundPose.class,remap=false)
public final class FeedbackDaybreakGroundMotionProbe {
    @WrapOperation(method="base",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/animation/NativeGuardianBodySockets;snapshot(Ljava/lang/String;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;F)Ljava/util/Map;",ordinal=1),require=1)
    private static Map<String,float[]> observeSelectedTurn(String source,GuardianMotionClips.Clip clip,float time,
            Operation<Map<String,float[]>> sample,Player owner,float partial){
        var pose=sample.call(source,clip,time);
        NativeDaybreakMotionFeedback.ground(owner,source,pose);
        return pose;
    }

    @Inject(method="cycleSnapshot(Lnet/minecraft/world/entity/player/Player;FLcom/atlanticpho/destiny2mod/client/animation/NativeGuardianGroundAssets$Cycle;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;F)Ljava/util/Map;",at=@At("RETURN"))
    private static void actual(Player player,float partial,NativeGuardianGroundAssets.Cycle cycle,GuardianMotionClips.Clip clip,float time,CallbackInfoReturnable<Map<String,float[]>> cir){NativeDaybreakMotionFeedback.ground(player,cycle.clip(),cir.getReturnValue());}
}
