package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
/** Wrap an existing render call once; no test callback invokes a pose method. */
@Mixin(value=NativeSkillMeshRenderer.class,remap=false)
public class FeedbackMotionSuperProbe {
    @WrapOperation(method="renderContinuous",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSkillMeshRenderer;attachRoamingMotion(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/atlanticpho/destiny2mod/client/render/NativeSkillMeshAssets$Binding;Lnet/minecraft/client/player/AbstractClientPlayer;FZ)Z"))
    private static boolean observed(PoseStack pose,NativeSkillMeshAssets.Binding binding,AbstractClientPlayer player,float partial,boolean left,Operation<Boolean> original){
        boolean applied=original.call(pose,binding,player,partial,left);
        GuardianMotionFeedbackSegment.superMount(pose,binding,player,applied);return applied;
    }
    @WrapOperation(method="thirdPerson",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSkillMeshRenderer;attachSolarThirdPerson(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/atlanticpho/destiny2mod/client/render/NativeSkillMeshAssets$Binding;Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/atlanticpho/destiny2mod/client/GuardianActionClient$MotionFrame;F)Z"))
    private static boolean observedAction(PoseStack pose,NativeSkillMeshAssets.Binding binding,AbstractClientPlayer player,
            com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame frame,float partial,Operation<Boolean> original){
        boolean applied=original.call(pose,binding,player,frame,partial);
        GuardianMotionFeedbackSegment.superMount(pose,binding,player,applied);return applied;
    }
}
