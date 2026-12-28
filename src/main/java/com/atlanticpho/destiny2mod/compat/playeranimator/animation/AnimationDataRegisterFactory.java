package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractModifier;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import net.minecraft.client.player.AbstractClientPlayer;

/**
 * 与 TACZ com.tacz.guns.compat.playeranimator.animation.AnimationDataRegisterFactory 一致。
 * 注册 4 个动画数据槽位（lower/loop upper/once upper/rotation）。
 */
public class AnimationDataRegisterFactory {
    public static void registerData() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(net.minecraft.resources.ResourceLocation.parse("destiny2mod:emote"),120,EmoteAnimation::new);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(GuardianGaitAnimation.ID,100,GuardianGaitAnimation::new);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(GuardianLocomotionAnimation.ID,110,AnimationDataRegisterFactory::makeLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.LOWER_ANIMATION, 93, AnimationDataRegisterFactory::makeLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, 94, AnimationDataRegisterFactory::makeLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, 95, AnimationDataRegisterFactory::makeLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(PlayerAnimatorCompat.ROTATION_ANIMATION, 96, AnimationDataRegisterFactory::makeRotationLayer);
    }

    private static IAnimation makeLayer(AbstractClientPlayer player) {
        return new ModifierLayer<>();
    }

    private static IAnimation makeRotationLayer(AbstractClientPlayer player) {
        return new ModifierLayer<>(null, new AbstractModifier[]{AdjustmentYRotModifier.getModifier(player)});
    }
}
