package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeGoldenPoseSourceObserver;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Actual selected ground-source RETURN; no call to a pose producer. */
@Mixin(value=NativeGuardianGroundPose.class,remap=false)
public abstract class FeedbackGoldenOriginalPoseProbe {
    @Inject(method="cycleSnapshot(Lnet/minecraft/world/entity/player/Player;FLcom/atlanticpho/destiny2mod/client/animation/NativeGuardianGroundAssets$Cycle;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;F)Ljava/util/Map;",at=@At("RETURN"),require=1)
    private static void actual(Player player,float partial,NativeGuardianGroundAssets.Cycle cycle,
                               GuardianMotionClips.Clip clip,float time,CallbackInfoReturnable<Map<String,float[]>> returned){
        NativeGoldenPoseSourceObserver.source(player,cycle,time,returned.getReturnValue());
    }
}
