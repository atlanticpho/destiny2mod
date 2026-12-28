package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.api.item.IGun;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 与 TACZ com.tacz.guns.mixin.client.ItemInHandLayerMixin 逐字一致（1.21.1 适配方法描述符）。 */
@Mixin(value=ItemInHandLayer.class,priority=900)
public class ItemInHandLayerMixin {
    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="renderArmWithItem",
        at=@At(value="INVOKE",target="Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void destiny2$ownedPalm(net.minecraft.client.model.ArmedModel model,HumanoidArm arm,PoseStack pose,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly=true) LivingEntity entity,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly=true) ItemStack stack){
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        if(entity instanceof net.minecraft.world.entity.player.Player player
            &&model instanceof net.minecraft.client.model.PlayerModel<?> skin
            &&com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance.same(stack,player.getMainHandItem())
            &&com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets.ownsPalm(player)
            &&com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(player,partial)!=null){
            // PlayerModel.translateToHand adds a half-pixel slim-arm item offset.
            // Owned grips target the visible articulated palm, whose skin/socket
            // path uses the unshifted ModelPart. Keep those frames identical.
            if(!com.atlanticpho.destiny2mod.client.SuperClient.active(player)
                &&com.atlanticpho.destiny2mod.client.animation.NativeGuardianBowPose.enabled(stack))skin.leftArm.translateAndRotate(pose);
            else if(arm==HumanoidArm.RIGHT)skin.rightArm.translateAndRotate(pose);
            else {original.call(model,arm,pose);return;}
            return;
        }
        original.call(model,arm,pose);
    }
    @com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V")
    private void destiny2$heldContext(PoseStack pose,MultiBufferSource buffer,int light,LivingEntity player,
            float swing,float amount,float partial,float age,float yaw,float pitch,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original) {
        if(player instanceof net.minecraft.world.entity.player.Player carrier
                &&com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.renderHeld(carrier,partial,pose,buffer))return;
        if(player.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity
            ||player instanceof net.minecraft.world.entity.player.Player p&&com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(p,partial)!=null
                &&!com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.active(p))return;
        try(var context=com.atlanticpho.destiny2mod.client.render.HeldWeaponRenderContext.begin(player,partial)) {
            original.call(pose,buffer,light,player,swing,amount,partial,age,yaw,pitch);
        }
    }
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"))
    private void guardianPartial(PoseStack pose,MultiBufferSource buffer,int light,LivingEntity player,float swing,float amount,float partial,float age,float yaw,float pitch,CallbackInfo ci) {
        com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge.prepare(player,partial);
    }
    @Inject(method = "renderArmWithItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(value="INVOKE",target="Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;",ordinal=0))
    private void guardianCastJoint(LivingEntity player,ItemStack stack,ItemDisplayContext context,HumanoidArm arm,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci) {
        if(player instanceof net.minecraft.world.entity.player.Player owner
            &&com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance.same(stack,owner.getMainHandItem())
            &&com.atlanticpho.destiny2mod.client.animation.NativeGuardianBowPose.nativeLeftPalm(owner,
                Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)))arm=HumanoidArm.LEFT;
        com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge.correctHeldJoint(pose,player,arm);
    }


    @Inject(method = "renderArmWithItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void renderArmWithItemHead(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext pDisplayContext, HumanoidArm arm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if(com.atlanticpho.destiny2mod.client.GuardianActionClient.hideHeld(livingEntity)){ci.cancel();return;}
        if(com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.hideHeld(livingEntity,
            Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))){ci.cancel();return;}
        // 不再置 isSelf=true：本层走 ItemRenderer.renderStatic（恒定位姿），火光会钉死在空间中
        // 形成第二团（另一根枪管位置的）火光。火光仅由第一人称 RenderHandEvent 路径
        // （FirstPersonRenderGunEvent 的 isSelf 窗口）产生。
        if (IGun.mainHandHoldGun(livingEntity)
            &&!com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance.same(itemStack,livingEntity.getMainHandItem())) {
            ci.cancel();
            return;
        }
        // 第一人称下本地玩家的身体层仍可能被渲染（玩家动画/护甲等路径）。这一层用的是
        // ItemRenderer.renderStatic 的**固定物品位姿**，会把整把枪连同其所有装饰件再画一遍到
        // 世界里的错误位置——即玩家看到的「第二把枪 / 悬空黑色枪影」。
        // 第一人称的枪只应由 RenderHandEvent（FirstPersonRenderGunEvent）绘制。
        if (livingEntity == Minecraft.getInstance().player
            && Minecraft.getInstance().options.getCameraType().isFirstPerson()
            && IGun.getIGunOrNull(itemStack) != null) {
            ci.cancel();
        }
    }
}
