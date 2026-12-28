package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.NativeBladeRootMotionClient;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeBladeCompletionFeedback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Read the actual accepted argument and completed consumer. No move/sample call. */
@Mixin(value=NativeBladeRootMotionClient.class,remap=false)
public class FeedbackBladeRootStepProbe {
    @Inject(method="movement",at=@At("RETURN"))
    private static void actualArgument(LocalPlayer player,Vec3 original,CallbackInfoReturnable<Vec3> ci){
        NativeBladeCompletionFeedback.localMoveArgument(player,original,ci.getReturnValue());
    }
    @Inject(method="endTravel",at=@At("RETURN"))
    private static void actualCompleted(LocalPlayer player,CallbackInfo ci){
        NativeBladeCompletionFeedback.localRootMoveReturned(player);
    }
}
