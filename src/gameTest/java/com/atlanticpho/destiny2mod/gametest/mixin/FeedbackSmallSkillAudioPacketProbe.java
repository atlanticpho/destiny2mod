package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.NativeSmallSkillAudioFeedback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Real production receiver RETURN, without a substitute receive call. */
@Mixin(targets={"com.atlanticpho.destiny2mod.client.render.NativeSolarWarlockMeleePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeFusionGrenadePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeIncendiaryGrenadePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeHealingGrenadePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeTripmineGrenadePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeSwarmGrenadePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeFireboltGrenadePresentation",
    "com.atlanticpho.destiny2mod.client.render.NativeThermiteGrenadePresentation"},remap=false)
public class FeedbackSmallSkillAudioPacketProbe {
    @Inject(method="receive",at=@At("RETURN"))
    private static void delivered(@Coerce Object packet,CallbackInfo ci){NativeSmallSkillAudioFeedback.delivered(packet);}
}
