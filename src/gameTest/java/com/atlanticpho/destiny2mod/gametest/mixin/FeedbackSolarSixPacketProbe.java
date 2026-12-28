package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** The original main-thread receiver executes once; this records its input only. */
@Mixin(targets={"com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageFxPresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeDaybreakFxPresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeHammerOfSolPresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeSongOfFlamePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeWellOfRadianceParticles",
    "com.atlanticpho.destiny2mod.client.GuardianActionClient"},remap=false)
public class FeedbackSolarSixPacketProbe {
    @Inject(method="receive",at=@At("HEAD"))
    private static void beforePacket(@Coerce Object packet,CallbackInfo ci){
        if(packet instanceof com.atlanticpho.destiny2mod.network.GuardianActionPacket action)
            com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment.daybreakNaturalStop(action,true);
    }
    @Inject(method="receive",at=@At("RETURN"))
    private static void observed(@Coerce Object packet,CallbackInfo ci){
        if(packet instanceof com.atlanticpho.destiny2mod.network.GuardianActionPacket action)
            com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment.daybreakNaturalStop(action,false);
        NativeSolarSixFxClientObserver.delivered(packet);com.atlanticpho.destiny2mod.gametest.feedback.NativeWellAuxiliaryFeedback.delivered(packet);com.atlanticpho.destiny2mod.gametest.feedback.NativeGoldenPoseSourceObserver.delivered(packet);com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarPersistentFeedback.delivered(packet);
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.GuardianActionClient",remap=false)
    public static class ActionEnd {
        @Inject(method="end",at=@At("HEAD"))
        private static void ending(net.minecraft.client.player.AbstractClientPlayer player,CallbackInfo ci){
            com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment.daybreakNaturalActionEnd(player);
        }
    }
}
