package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Only reads the real final player model; never samples a source pose. */
@Mixin(PlayerRenderer.class)
public class FeedbackMotionPlayerProbe {
    @Inject(method="render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("RETURN"))
    private void observed(AbstractClientPlayer player,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci){
        GuardianMotionFeedbackSegment.player(player,((PlayerRenderer)(Object)this).getModel(),partial);
    }
    /** No target method is invoked by these observers; both run only on normal RETURN. */
    @Mixin(targets="com.atlanticpho.destiny2mod.client.mobility.NativeHunterGoldenThirdPersonHands",remap=false)
    public static abstract class GoldenHands {
        @Shadow @Final private static java.util.Map<net.minecraft.client.model.geom.ModelPart,?> STATES;
        @Shadow @Final private static java.util.Map<net.minecraft.client.model.geom.ModelPart,?> MESHES;
        @Inject(method="track(Lnet/minecraft/client/model/HumanoidModel;Lcom/atlanticpho/destiny2mod/client/mobility/EmoteClient$Sample;Lnet/minecraft/world/entity/LivingEntity;)V",at=@At("RETURN"),require=1)
        private static void tracked(net.minecraft.client.model.HumanoidModel<?> model,
                com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample sample,net.minecraft.world.entity.LivingEntity owner,CallbackInfo ignored){
            GuardianMotionFeedbackSegment.goldenTPTrack(model,sample,owner,STATES);
        }
        @Inject(method="render(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)Z",at=@At("RETURN"),require=1)
        private static void rendered(net.minecraft.client.model.geom.ModelPart part,PoseStack pose,
                com.mojang.blaze3d.vertex.VertexConsumer vertices,int light,int overlay,int color,CallbackInfoReturnable<Boolean> result){
            GuardianMotionFeedbackSegment.goldenTPRendered(part,pose,result.getReturnValueZ(),STATES.get(part),MESHES.get(part));
        }
        @Inject(method="actualPalmPixels(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/model/geom/ModelPart;)Lorg/joml/Vector3f;",at=@At("RETURN"),require=1)
        private static void palmReturned(AbstractClientPlayer actor,net.minecraft.client.model.geom.ModelPart part,CallbackInfoReturnable<org.joml.Vector3f> result){
            GuardianMotionFeedbackSegment.goldenTPPalmReturned(actor,part,result.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.mobility.NativeBladeBarrageThirdPersonHands",remap=false)
    public static abstract class BladeHands {
        @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="track",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/GuardianActionClient;motionFrame(Lnet/minecraft/world/entity/LivingEntity;F)Lcom/atlanticpho/destiny2mod/client/GuardianActionClient$MotionFrame;",remap=false),require=1,remap=false)
        private static com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame frameConsumed(net.minecraft.world.entity.LivingEntity owner,float partial,com.llamalad7.mixinextras.injector.wrapoperation.Operation<com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame> original){
            var frame=original.call(owner,partial);
            GuardianMotionFeedbackSegment.bladeTPFrameConsumed(owner,partial,frame);
            return frame;
        }
        @Shadow @Final private static java.util.Map<net.minecraft.client.model.geom.ModelPart,?> STATES;
        @Inject(method="track(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/LivingEntity;F)V",at=@At("RETURN"),require=1)
        private static void tracked(net.minecraft.client.model.HumanoidModel<?> model,net.minecraft.world.entity.LivingEntity owner,float partial,CallbackInfo ignored){
            GuardianMotionFeedbackSegment.bladeTPTrack(model,owner,partial,STATES);
        }
        @Inject(method="render(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)Z",at=@At("RETURN"),require=1)
        private static void rendered(net.minecraft.client.model.geom.ModelPart part,PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer vertices,int light,int overlay,int color,CallbackInfoReturnable<Boolean> result){
            GuardianMotionFeedbackSegment.bladeTPRendered(part,pose,result.getReturnValueZ(),STATES.get(part));
        }
    }
    /** The actual waist/knee map and its normal surface RETURN, never a re-sampled pose. */
    @Mixin(targets="com.atlanticpho.destiny2mod.client.mobility.EmoteSkinParts",remap=false)
    public static abstract class SkinParts {
        @Shadow @Final private static java.util.Map<net.minecraft.client.model.geom.ModelPart,?> BENDS;
        @Shadow @Final private static java.util.Map<net.minecraft.client.model.geom.ModelPart,?> MESHES;
        @Inject(method="track(Lnet/minecraft/client/model/HumanoidModel;Lcom/atlanticpho/destiny2mod/client/mobility/EmoteClient$Sample;Lnet/minecraft/world/entity/LivingEntity;F)V",at=@At("RETURN"),require=1)
        private static void tracked(net.minecraft.client.model.HumanoidModel<?> model,
                com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample sample,
                net.minecraft.world.entity.LivingEntity owner,float partial,CallbackInfo ignored){
            com.atlanticpho.destiny2mod.gametest.feedback.NativeBladeCompletionFeedback.hingesTracked(model,sample,owner,partial,BENDS);
        }
        @Inject(method="render(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)Z",at=@At("RETURN"),require=1)
        private static void rendered(net.minecraft.client.model.geom.ModelPart part,PoseStack pose,
                com.mojang.blaze3d.vertex.VertexConsumer vertices,int light,int overlay,int color,CallbackInfoReturnable<Boolean> result){
            com.atlanticpho.destiny2mod.gametest.feedback.NativeBladeCompletionFeedback.hingeRendered(part,pose,result.getReturnValueZ(),BENDS.get(part),MESHES.get(part));
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianGaitAnimation",remap=false)
    public static abstract class HunterGait {
        @Shadow @Final private AbstractClientPlayer player;
        @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="get3DTransform",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianClipTransform;sample(Lcom/atlanticpho/destiny2mod/client/animation/GuardianMotionClips$Clip;Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;Lcom/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback$Sample;Ldev/kosmx/playerAnim/core/util/Vec3f;)Ldev/kosmx/playerAnim/core/util/Vec3f;",remap=false),require=1,remap=false)
        private dev.kosmx.playerAnim.core.util.Vec3f consumed(com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.Clip clip,String bone,dev.kosmx.playerAnim.api.TransformType type,com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample sample,dev.kosmx.playerAnim.core.util.Vec3f incoming,com.llamalad7.mixinextras.injector.wrapoperation.Operation<dev.kosmx.playerAnim.core.util.Vec3f> original){
            var result=original.call(clip,bone,type,sample,incoming);
            GuardianMotionFeedbackSegment.hunterGaitConsumed(player,clip,bone,type,sample,incoming,result);
            return result;
        }
    }
    /** Each original ordinary skin render call runs once; observe only its normal return. */
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer",remap=false)
    public static abstract class GoldenFPSkin {
        @Shadow @Final private static java.util.Map<Integer,?> SKIN;
        @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="draw",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",remap=false),require=1,remap=false)
        private static void submitted(net.minecraft.client.model.geom.ModelPart part,PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer vertices,int light,int overlay,int color,
                com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original,
                @com.llamalad7.mixinextras.sugar.Local(argsOnly=true) net.neoforged.neoforge.client.event.RenderHandEvent event,
                @com.llamalad7.mixinextras.sugar.Local(argsOnly=true) com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets.Pose value){
            original.call(part,pose,vertices,light,overlay,color);
            GuardianMotionFeedbackSegment.goldenFPModelPartReturned(event,pose,part,SKIN,value,light,overlay,color);
        }
    }
}
