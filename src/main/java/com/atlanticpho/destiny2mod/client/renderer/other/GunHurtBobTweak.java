package com.atlanticpho.destiny2mod.client.renderer.other;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/** 与 TACZ com.tacz.guns.client.renderer.other.GunHurtBobTweak 逐字一致（1.21.1 适配）。 */
public class GunHurtBobTweak {
    private static long hurtByGunTimeStamp = -1L;
    private static float lastTweakMultiplier = 0.05f;

    public static boolean onHurtBobTweak(LocalPlayer player, PoseStack matrixStack, float partialTicks) {
        if (!player.isAlive() || player.hurtDuration <= 0) return false;
        long now = System.currentTimeMillis();
        float catalyst = com.atlanticpho.destiny2mod.workshop.Catalyst.flinch(player,player.getMainHandItem(),
            player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get()), now);
        catalyst*=com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(player.getMainHandItem(),"flinch");
        catalyst*=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.flinch(player,player.getMainHandItem());

        if (now - hurtByGunTimeStamp > 500L) {
            if (catalyst >= 1 || player.hurtTime <= 0) return false;
            float t = Math.max(0, player.hurtTime - partialTicks) / player.hurtDuration;
            float tilt = Mth.sin(t * t * t * t * (float)Math.PI) * 14f * catalyst
                * net.minecraft.client.Minecraft.getInstance().options.damageTiltStrength().get().floatValue();
            float direction = player.getHurtDir();
            matrixStack.mulPose(Axis.YP.rotationDegrees(-direction));
            matrixStack.mulPose(Axis.ZP.rotationDegrees(-tilt));
            matrixStack.mulPose(Axis.YP.rotationDegrees(direction));
            return true;
        }
        float zRot = (float) player.hurtTime - partialTicks;
        if (zRot < 0.0f) {
            return true;
        }
        zRot /= (float) player.hurtDuration;
        zRot = Mth.sin(zRot * zRot * zRot * zRot * (float) Math.PI);
        float yRot = player.getHurtDir();
        matrixStack.mulPose(Axis.XP.rotationDegrees(-(yRot *= lastTweakMultiplier)));
        matrixStack.mulPose(Axis.ZP.rotationDegrees(-(zRot *= lastTweakMultiplier) * 14.0f * catalyst * net.minecraft.client.Minecraft.getInstance().options.damageTiltStrength().get().floatValue()));
        matrixStack.mulPose(Axis.XP.rotationDegrees(yRot));
        return true;
    }

    public static void markTimestamp(float tweakMultiplier) {
        hurtByGunTimeStamp = System.currentTimeMillis();
        lastTweakMultiplier = tweakMultiplier;
    }
}
