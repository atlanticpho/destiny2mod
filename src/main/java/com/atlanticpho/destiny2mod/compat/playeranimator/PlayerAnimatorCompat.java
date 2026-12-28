package com.atlanticpho.destiny2mod.compat.playeranimator;

import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.AnimationDataRegisterFactory;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.AnimationManager;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.PlayerAnimatorAssetManager;
import com.atlanticpho.destiny2mod.compat.playeranimator.animation.PlayerAnimatorLoader;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

import java.io.File;
import java.util.function.Consumer;
import java.util.zip.ZipFile;

/**
 * 与 TACZ com.tacz.guns.compat.playeranimator.PlayerAnimatorCompat 一致（1.21.1 适配）。
 * 运行时未安装 playeranimator mod 时 INSTALLED 为 false，全部方法 no-op。
 */
public class PlayerAnimatorCompat {
    public static ResourceLocation LOWER_ANIMATION;
    public static ResourceLocation LOOP_UPPER_ANIMATION;
    public static ResourceLocation ONCE_UPPER_ANIMATION;
    public static ResourceLocation ROTATION_ANIMATION;
    private static final String MOD_ID = "playeranimator";
    private static boolean INSTALLED;

    static {
        LOWER_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "lower_animation");
        LOOP_UPPER_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "loop_upper_animation");
        ONCE_UPPER_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "once_upper_animation");
        ROTATION_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "rotation");
        INSTALLED = false;
    }

    public static void init() {
        INSTALLED = ModList.get().isLoaded(MOD_ID);
        if (isInstalled()) {
            AnimationDataRegisterFactory.registerData();
            NeoForge.EVENT_BUS.register(new AnimationManager());
        }
    }

    public static boolean loadAnimationFromZip(ZipFile zipFile, String entryName) {
        if (isInstalled()) {
            return PlayerAnimatorLoader.load(zipFile, entryName);
        }
        return false;
    }

    public static void loadAnimationFromFile(File file) {
        if (isInstalled()) {
            PlayerAnimatorLoader.load(file);
        }
    }

    public static void clearAllAnimationCache() {
        if (isInstalled()) {
            PlayerAnimatorAssetManager.get().clearAll();
        }
    }

    public static boolean hasPlayerAnimator3rd(LivingEntity entity, GunDisplayInstance display) {
        if (isInstalled() && entity instanceof AbstractClientPlayer) {
            return AnimationManager.hasPlayerAnimator3rd(display);
        }
        return false;
    }

    public static void stopAllAnimation(LivingEntity entity) {
        if (isInstalled() && entity instanceof AbstractClientPlayer player) {
            AnimationManager.stopAllAnimation(player);
        }
    }

    public static void stopAllAnimation(LivingEntity entity, int fadeDuration) {
        if (isInstalled() && entity instanceof AbstractClientPlayer player) {
            AnimationManager.stopAllAnimation(player, fadeDuration);
        }
    }

    public static void playAnimation(LivingEntity entity, GunDisplayInstance display, float walkDist) {
        if (isInstalled() && entity instanceof AbstractClientPlayer player) {
            AnimationManager.playLowerAnimation(player, display, walkDist);
            AnimationManager.playLoopUpperAnimation(player, display, walkDist);
            AnimationManager.playRotationAnimation(player, display);
        }
    }

    public static boolean isInstalled() {
        return INSTALLED;
    }

    /** One-shot weapon presentation still owns its arms until native weapon layers are ported. */
    public static boolean weaponTransientActive(AbstractClientPlayer player) {
        if(!isInstalled())return false;
        Object animation=dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAssociatedData(player).get(ONCE_UPPER_ANIMATION);
        return animation instanceof dev.kosmx.playerAnim.api.layered.IAnimation active&&active.isActive();
    }

    public static void registerReloadListener(Consumer<PreparableReloadListener> register) {
        if (isInstalled()) {
            register.accept(PlayerAnimatorAssetManager.get());
        }
    }
}
