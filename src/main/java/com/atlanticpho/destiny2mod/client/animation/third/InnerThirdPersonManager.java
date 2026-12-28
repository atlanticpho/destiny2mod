package com.atlanticpho.destiny2mod.client.animation.third;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.other.ThirdPersonManager;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.client.animation.third.InnerThirdPersonManager 一致（1.21.1 适配）。
 * 已恢复 PlayerAnimatorCompat 分支：安装了 playeranimator mod 且有第三身动画时走 playeranimator，
 * 否则走 vanilla 数学动画（playVanillaAnimation）。
 */
public class InnerThirdPersonManager {
    public static void setRotationAnglesHead(LivingEntity entityIn, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head, float limbSwingAmount) {
        if (Minecraft.getInstance().isPaused()) {
            return;
        }
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player == entityIn && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            PlayerAnimatorCompat.stopAllAnimation(entityIn, 0);
            return;
        }
        if (!(entityIn instanceof IGunOperator operator)) return;
        ItemStack mainHandItem=entityIn.getMainHandItem();
        if(IGun.getIGunOrNull(mainHandItem)==null||entityIn.getPose()==Pose.SLEEPING||entityIn.isSleeping()
                ||entityIn.isPassenger()||entityIn.getPose()==Pose.FALL_FLYING){
            PlayerAnimatorCompat.stopAllAnimation(entityIn);
            return;
        }
        if (entityIn instanceof net.minecraft.world.entity.player.Player player) {
            float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            if (com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.supports(player)
                || com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(player, partial) != null
                || com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(player, partial) != null) {
                // Native body, skin, armor and held sockets share one presentation.
                // The legacy RETURN hook must not overwrite its arms afterward,
                // including during a skill, swim or other native body transition.
                PlayerAnimatorCompat.stopAllAnimation(entityIn, 0);
                return;
            }
        }
        {
            TimelessAPI.getGunDisplay(mainHandItem).ifPresent(display -> {
                if (PlayerAnimatorCompat.hasPlayerAnimator3rd(entityIn, display)) {
                    PlayerAnimatorCompat.playAnimation(entityIn, display, entityIn.walkDist);
                } else {
                    InnerThirdPersonManager.playVanillaAnimation(entityIn, rightArm, leftArm, body, head, operator, display);
                }
            });
        }
    }

    private static void playVanillaAnimation(LivingEntity entityIn, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head, IGunOperator operator, GunDisplayInstance display) {
        String animation = display.getThirdPersonAnimation();
        float aimingProgress = operator.getSynAimingProgress();
        if (aimingProgress <= 0.0f) {
            ThirdPersonManager.getAnimation(animation).animateGunHold(entityIn, rightArm, leftArm, body, head);
        } else {
            ThirdPersonManager.getAnimation(animation).animateGunAim(entityIn, rightArm, leftArm, body, head, aimingProgress);
        }
    }
}
