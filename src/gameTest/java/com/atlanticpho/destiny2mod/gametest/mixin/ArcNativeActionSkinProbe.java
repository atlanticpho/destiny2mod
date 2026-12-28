package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.animation.GuardianActionDefinitions;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation;
import com.atlanticpho.destiny2mod.gametest.ArcIntegrationClientSmoke;
import com.atlanticpho.destiny2mod.gametest.ArcMinorPhotonBatch;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Read-only observation of the ordinary action layer's actual completed
 * skin composition. Each original call executes once, with unchanged inputs. */
@Mixin(value=GuardianLocomotionAnimation.class,remap=false)
public abstract class ArcNativeActionSkinProbe {
    @Shadow(remap=false) @Final private AbstractClientPlayer player;
    @WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianActionComposition;sample(Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionDefinitions$Definition;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback$Sample;Ldev/kosmx/playerAnim/core/util/Vec3f;Z)Ldev/kosmx/playerAnim/core/util/Vec3f;"),require=1)
    private Vec3f composed(GuardianActionDefinitions.Definition definition,GuardianMotionClips.Clip clip,
            String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f incoming,
            boolean crouching,Operation<Vec3f> original){
        Vec3f result=original.call(definition,clip,bone,type,sample,incoming,crouching);
        ArcIntegrationClientSmoke.nativeActionComposed(player,definition,clip,bone,type,sample,result);
        com.atlanticpho.destiny2mod.gametest.ArcNativeStaffTravelClientSegment.bodyHandoff(player,definition.action(),clip,bone,type,sample,incoming,result);
        return result;
    }

    @WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianClipTransform;sample(Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback$Sample;Ldev/kosmx/playerAnim/core/util/Vec3f;)Ldev/kosmx/playerAnim/core/util/Vec3f;"),require=1)
    private Vec3f completedSkin(GuardianMotionClips.Clip clip,String bone,TransformType type,
            GuardianActionPlayback.Sample sample,Vec3f incoming,Operation<Vec3f> original){
        var result=original.call(clip,bone,type,sample,incoming);
        if(type==TransformType.ROTATION&&sample.active()&&sample.weight()>0)
            ArcMinorPhotonBatch.upperSkin(player,clip,bone);
        return result;
    }

    @Mixin(value=NativeGuardianSuperMotion.class,remap=false)
    public static class UpperBody {
        @Inject(method="upperBody(Lnet/minecraft/world/entity/player/Player;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;FFF)Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;",at=@At("RETURN"),require=1)
        private static void composed(Player player,GuardianMotionClips.Clip base,GuardianMotionClips.Clip source,
                float time,float weight,float partial,CallbackInfoReturnable<GuardianMotionClips.Clip> result){
            if(weight>0&&result.getReturnValue()!=base)
                ArcMinorPhotonBatch.upperComposed(player,source,result.getReturnValue());
        }
    }
}
