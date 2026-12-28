package com.atlanticpho.destiny2mod.compat.playeranimator;

import net.minecraft.client.player.AbstractClientPlayer;
public final class GuardianAnimationBridge {
    public static void play(AbstractClientPlayer player,String name,long start,int duration) {
        if(PlayerAnimatorCompat.isInstalled())com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.play(player,name,start,duration);
    }
    public static void stop(AbstractClientPlayer player,boolean immediate) {
        if(PlayerAnimatorCompat.isInstalled())com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.stop(player,immediate);
    }
    public static void stop(AbstractClientPlayer player) {
        if(PlayerAnimatorCompat.isInstalled())com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.stop(player);
    }
}
