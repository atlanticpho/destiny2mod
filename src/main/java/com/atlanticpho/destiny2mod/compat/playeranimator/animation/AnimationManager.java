package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunDrawEvent;
import com.atlanticpho.destiny2mod.api.event.common.GunMeleeEvent;
import com.atlanticpho.destiny2mod.api.event.common.GunReloadEvent;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.compat.playeranimator.AnimationName;
import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import net.neoforged.bus.api.SubscribeEvent;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.PlayerAssociatedAnimationData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.compat.playeranimator.animation.AnimationManager 一致（1.21.1 适配）。
 * 裁剪：TACZ 通过 Forge 事件（GunShootEvent/GunReloadEvent/GunMeleeEvent/GunDrawEvent）触发的一次性动画，
 * 本项目无 TACZ 事件系统，onXxx 保留为公开方法，由项目的开火/换弹/近战/拔枪逻辑调用。
 */
public class AnimationManager {
    public static boolean hasPlayerAnimator3rd(GunDisplayInstance display) {
        ResourceLocation playerAnimator3rd = display.getPlayerAnimator3rd();
        if (playerAnimator3rd == null) {
            return false;
        }
        return PlayerAnimatorAssetManager.get().containsKey(playerAnimator3rd);
    }

    public static boolean isFlying(AbstractClientPlayer player) {
        return player.isUnderWater() || player.getAbilities().flying;
    }

    public static void playRotationAnimation(AbstractClientPlayer player, GunDisplayInstance display) {
        ResourceLocation playerAnimator3rd = display.getPlayerAnimator3rd();
        if (playerAnimator3rd == null) {
            return;
        }
        if (!PlayerAnimatorAssetManager.get().containsKey(playerAnimator3rd)) {
            return;
        }
        PlayerAnimatorAssetManager.get().getAnimations(playerAnimator3rd, AnimationName.EMPTY).ifPresent(animation -> AnimationManager.playLoop(player, PlayerAnimatorCompat.ROTATION_ANIMATION, animation));
    }

    public static void playLowerAnimation(AbstractClientPlayer player, GunDisplayInstance display, float walkDist) {
        if (isPlayerLie(player)) {
            return;
        }
        if (player.getVehicle() != null) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.RIDE_LOWER);
            return;
        }
        if (isFlying(player)) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.HOLD_LOWER);
            return;
        }
        if (player.isSprinting()) {
            if (player.getPose() == Pose.CROUCHING) {
                playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.CROUCH_WALK_LOWER);
            } else {
                playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.RUN_LOWER);
            }
            return;
        }
        if (walkDist > 0.05d) {
            if (player.getPose() == Pose.CROUCHING) {
                playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.CROUCH_WALK_LOWER);
            } else {
                playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.WALK_LOWER);
            }
            return;
        }
        if (player.getPose() == Pose.CROUCHING) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.CROUCH_LOWER);
        } else {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, AnimationName.HOLD_LOWER);
        }
    }

    public static void playLoopUpperAnimation(AbstractClientPlayer player, GunDisplayInstance display, float walkDist) {
        IGunOperator operator = IGunOperator.fromLivingEntity(player);
        float aimingProgress = operator.getSynAimingProgress();
        if (aimingProgress <= 0.0f) {
            if (isFlying(player)) {
                if (player.isSprinting()) {
                    if (isPlayerLie(player)) {
                        playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.LIE_MOVE);
                    } else if (player.getPose() == Pose.CROUCHING) {
                        playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.CROUCH_WALK_UPPER);
                    } else {
                        playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.RUN_UPPER);
                    }
                }
                return;
            }
            if (walkDist > 0.05d) {
                if (isPlayerLie(player)) {
                    playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.LIE_MOVE);
                } else if (player.getPose() == Pose.CROUCHING) {
                    playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.CROUCH_WALK_UPPER);
                } else {
                    playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.WALK_UPPER);
                }
                return;
            }
            if (isPlayerLie(player)) {
                playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.LIE);
            } else {
                playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.HOLD_UPPER);
            }
        } else {
            if (isPlayerLie(player)) {
                if (!isFlying(player) && walkDist > 0.05d) {
                    playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.LIE_MOVE);
                } else {
                    playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.LIE_AIM);
                }
            } else {
                playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, AnimationName.AIM_UPPER);
            }
        }
    }

    public static void playLoopAnimation(AbstractClientPlayer player, GunDisplayInstance display, ResourceLocation animationId, String animationName) {
        ResourceLocation playerAnimator3rd = display.getPlayerAnimator3rd();
        if (playerAnimator3rd == null) {
            return;
        }
        if (!PlayerAnimatorAssetManager.get().containsKey(playerAnimator3rd)) {
            return;
        }
        PlayerAnimatorAssetManager.get().getAnimations(playerAnimator3rd, animationName).ifPresent(animation -> AnimationManager.playLoop(player, animationId, animation));
    }

    public static void playOnceAnimation(AbstractClientPlayer player, GunDisplayInstance display, ResourceLocation animationId, String animationName) {
        ResourceLocation playerAnimator3rd = display.getPlayerAnimator3rd();
        if (playerAnimator3rd == null) {
            return;
        }
        if (!PlayerAnimatorAssetManager.get().containsKey(playerAnimator3rd)) {
            return;
        }
        PlayerAnimatorAssetManager.get().getAnimations(playerAnimator3rd, animationName).ifPresent(animation -> AnimationManager.playOnce(player, animationId, animation));
    }

    public static void stopAllAnimation(AbstractClientPlayer player) {
        stopAllAnimation(player, 8);
    }

    public static void stopAllAnimation(AbstractClientPlayer player, int fadeDuration) {
        stopAnimation(player, PlayerAnimatorCompat.LOWER_ANIMATION, fadeDuration);
        stopAnimation(player, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, fadeDuration);
        stopAnimation(player, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, fadeDuration);
        stopAnimation(player, PlayerAnimatorCompat.ROTATION_ANIMATION, fadeDuration);
    }

    private static void stopAnimation(AbstractClientPlayer player, ResourceLocation animationId, int fadeDuration) {
        PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) data.get(animationId);
        if (layer != null && layer.isActive()) {
            layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fadeDuration, Ease.INOUTSINE), null);
        }
    }

    private static boolean isPlayerLie(AbstractClientPlayer player) {
        return player.isSleeping() || (player.getPose() == Pose.SWIMMING
            && !com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(player));
    }

    // ===== 一次性动画（与 TACZ 一致：通过 Forge/NeoForge 事件总线监听） =====

    @SubscribeEvent
    public void onFire(GunShootEvent event) {
        if(com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(event.getGunItemStack())!=null)return;
        playFire(event.getShooter(),event.getGunItemStack(),event.getLogicalSide());
    }

    @SubscribeEvent
    public void onSourceRocketFire(com.atlanticpho.destiny2mod.api.event.common.GunFireEvent event){
        if(com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(event.getGunItemStack())==null)return;
        playFire(event.getShooter(),event.getGunItemStack(),event.getLogicalSide());
    }

    private void playFire(net.minecraft.world.entity.LivingEntity shooter,ItemStack gunItemStack,net.neoforged.fml.LogicalSide side){
        if (side.isServer()) {
            return;
        }
        if (!(shooter instanceof AbstractClientPlayer player)) {
            return;
        }
        if (Minecraft.getInstance().player == player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }
        IGun iGun = IGun.getIGunOrNull(gunItemStack);
        if (iGun == null) {
            return;
        }
        TimelessAPI.getGunDisplay(gunItemStack).ifPresent(display -> {
            IGunOperator operator = IGunOperator.fromLivingEntity(player);
            float aimingProgress = operator.getSynAimingProgress();
            if (aimingProgress <= 0) {
                if (isPlayerLie(player)) {
                    playOnceAnimation(player, display, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, AnimationName.LIE_NORMAL_FIRE);
                } else {
                    playOnceAnimation(player, display, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, AnimationName.NORMAL_FIRE_UPPER);
                }
            } else {
                if (isPlayerLie(player)) {
                    playOnceAnimation(player, display, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, AnimationName.LIE_AIM_FIRE);
                } else {
                    playOnceAnimation(player, display, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, AnimationName.AIM_FIRE_UPPER);
                }
            }
        });
    }

    @SubscribeEvent
    public void onReload(GunReloadEvent event) {
        if (event.getLogicalSide().isServer()) {
            return;
        }
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        if (Minecraft.getInstance().player == player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }
        ItemStack gunItemStack = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(gunItemStack);
        if (iGun == null) {
            return;
        }
        TimelessAPI.getGunDisplay(gunItemStack).ifPresent(display -> {
            if (isPlayerLie(player)) {
                playOnceAnimation(player, display, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, AnimationName.LIE_RELOAD);
            } else {
                playOnceAnimation(player, display, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, AnimationName.RELOAD_UPPER);
            }
        });
    }

    @SubscribeEvent
    public void onMelee(GunMeleeEvent event) {
        if (event.getLogicalSide().isServer()) {
            return;
        }
        if (!(event.getShooter() instanceof AbstractClientPlayer player)) {
            return;
        }
        if (Minecraft.getInstance().player == player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }
        ItemStack gunItemStack = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(gunItemStack);
        if (iGun == null) {
            return;
        }
        int random = player.getRandom().nextInt(3);
        String animationName = switch (random) {
            case 0 -> AnimationName.MELEE_UPPER;
            case 1 -> AnimationName.MELEE_2_UPPER;
            default -> AnimationName.MELEE_3_UPPER;
        };
        TimelessAPI.getGunDisplay(gunItemStack).ifPresent(display -> playOnceAnimation(player, display, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, animationName));
    }

    @SubscribeEvent
    public void onDraw(GunDrawEvent event) {
        if (event.getLogicalSide().isServer()) {
            return;
        }
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        if (Minecraft.getInstance().player == player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }
        if (event.getCurrentGunItem().getItem() instanceof IGun && event.getPreviousGunItem().getItem() instanceof IGun) {
            stopAnimation(player, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, 8);
            stopAnimation(player, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, 8);
        }
    }

    // ===== 内部播放辅助 =====

    private static void playLoop(AbstractClientPlayer player, ResourceLocation animationId, KeyframeAnimation animation) {
        PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) data.get(animationId);
        if (layer == null) {
            return;
        }
        IAnimation current = layer.getAnimation();
        if (current instanceof KeyframeAnimationPlayer active && active.isActive() && active.getData() == animation) return;
        layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(8, Ease.INOUTSINE), new KeyframeAnimationPlayer(animation));
    }

    private static void playOnce(AbstractClientPlayer player, ResourceLocation animationId, KeyframeAnimation animation) {
        PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) data.get(animationId);
        if (layer == null) {
            return;
        }
        IAnimation current = layer.getAnimation();
        if (current == null || !current.isActive()) {
            layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(8, Ease.INOUTSINE), new KeyframeAnimationPlayer(animation));
        }
    }
}
