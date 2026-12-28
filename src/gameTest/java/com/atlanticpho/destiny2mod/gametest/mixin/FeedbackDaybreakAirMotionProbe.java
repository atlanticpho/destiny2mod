package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeDaybreakMotionFeedback;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeWarlockSuperClosureFeedback;
import com.atlanticpho.destiny2mod.gametest.feedback.WarlockGlideExitFeedback;
import com.atlanticpho.destiny2mod.gametest.feedback.WarlockSmallAbilityFeedback;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=NativeGuardianAirPose.class,remap=false)
public final class FeedbackDaybreakAirMotionProbe {
    /** Observe the real sparse cast -> cached connected air pose operation.
     * The normal renderer still executes the original composition exactly once. */
    @WrapOperation(method="presentation(Lnet/minecraft/world/entity/player/Player;F)Lcom/atlanticpho/destiny2mod/client/mobility/EmoteClient$Sample;",
        at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/animation/NativeGuardianSuperMotion;upperBody(Lnet/minecraft/world/entity/player/Player;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;FFF)Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;"))
    private static GuardianMotionClips.Clip blinkComposition(Player player,GuardianMotionClips.Clip base,GuardianMotionClips.Clip source,
        float time,float weight,float partial,Operation<GuardianMotionClips.Clip> original){
        var result=original.call(player,base,source,time,weight,partial);
        WarlockSmallAbilityFeedback.composed(player,source,result,time,weight,partial);return result;
    }
    @Inject(method="sample(Lnet/minecraft/world/entity/player/Player;FLcom/atlanticpho/destiny2mod/client/animation/NativeGuardianAirAssets$Source;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;F)Ljava/util/Map;",at=@At("RETURN"))
    private static void actual(Player player,float partial,NativeGuardianAirAssets.Source source,GuardianMotionClips.Clip clip,float time,CallbackInfoReturnable<Map<String,float[]>> cir){NativeDaybreakMotionFeedback.air(player,source,clip,time,cir.getReturnValue());WarlockGlideExitFeedback.air(player,source,clip,time,cir.getReturnValue());NativeWarlockSuperClosureFeedback.air(player,source,clip,time,cir.getReturnValue());}
    @Inject(method="actionFrame(Lnet/minecraft/world/entity/player/Player;F)Lcom/atlanticpho/destiny2mod/client/GuardianActionClient$MotionFrame;",at=@At("HEAD"))
    private static void actionBegin(Player player,float partial,CallbackInfoReturnable<GuardianActionClient.MotionFrame> cir){NativeDaybreakMotionFeedback.airBegin(player,"actionFrame");WarlockGlideExitFeedback.airBegin(player,"actionFrame");NativeWarlockSuperClosureFeedback.airBegin(player,"actionFrame");}
    @Inject(method="actionFrame(Lnet/minecraft/world/entity/player/Player;F)Lcom/atlanticpho/destiny2mod/client/GuardianActionClient$MotionFrame;",at=@At("RETURN"))
    private static void actionReturn(Player player,float partial,CallbackInfoReturnable<GuardianActionClient.MotionFrame> cir){var actual=cir.getReturnValue();NativeDaybreakMotionFeedback.airReturn(player,"actionFrame",actual==null?null:actual.clip());WarlockGlideExitFeedback.airReturn(player,"actionFrame",actual==null?null:actual.clip());NativeWarlockSuperClosureFeedback.airReturn(player,"actionFrame",actual==null?null:actual.clip());}
    @Inject(method="base(Lnet/minecraft/world/entity/player/Player;F)Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;",at=@At("HEAD"))
    private static void baseBegin(Player player,float partial,CallbackInfoReturnable<GuardianMotionClips.Clip> cir){NativeDaybreakMotionFeedback.airBegin(player,"base");WarlockGlideExitFeedback.airBegin(player,"base");NativeWarlockSuperClosureFeedback.airBegin(player,"base");}
    @Inject(method="base(Lnet/minecraft/world/entity/player/Player;F)Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;",at=@At("RETURN"))
    private static void baseReturn(Player player,float partial,CallbackInfoReturnable<GuardianMotionClips.Clip> cir){NativeDaybreakMotionFeedback.airReturn(player,"base",cir.getReturnValue());WarlockGlideExitFeedback.airReturn(player,"base",cir.getReturnValue());NativeWarlockSuperClosureFeedback.airReturn(player,"base",cir.getReturnValue());}

    @Mixin(value=GuardianLocomotionAnimation.class,remap=false)
    public static abstract class Skin {
        @Shadow @Final private AbstractClientPlayer player;
        // Bytecode 64 calls GuardianClipTransform.sample with airborne.clip() and airborne.sample();
        // bytecode 67 returns its value. Earlier returns handle a removed level or a BEND.
        @Inject(method="get3DTransform",at=@At(value="RETURN",ordinal=2),require=1)
        private void airborneSkin(String bone,TransformType type,float partial,Vec3f incoming,CallbackInfoReturnable<Vec3f> cir,
                @Local(ordinal=0) GuardianActionClient.MotionFrame airborne){
            NativeDaybreakMotionFeedback.airSkinReturned(player,bone,type,partial,cir.getReturnValue(),airborne);
        }
        @Inject(method="get3DTransform",at=@At("TAIL"),require=1)
        private void composedSkin(String bone,TransformType type,float partial,Vec3f incoming,CallbackInfoReturnable<Vec3f> cir){
            NativeDaybreakMotionFeedback.actionCompositionReturned(player,bone,type);
        }
    }
}
