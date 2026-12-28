package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import dev.kosmx.playerAnim.api.layered.modifier.AdjustmentModifier;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;
import java.util.function.Function;

/**
 * 与 TACZ com.tacz.guns.compat.playeranimator.animation.AdjustmentYRotModifier 一致（1.21.1 适配）。
 */
public class AdjustmentYRotModifier implements Function<String, Optional<AdjustmentModifier.PartModifier>> {
    private final Player player;

    private AdjustmentYRotModifier(Player player) {
        this.player = player;
    }

    @Override
    public Optional<AdjustmentModifier.PartModifier> apply(String partName) {
        Minecraft minecraft = Minecraft.getInstance();
        if (this.player.equals(minecraft.player) && minecraft.screen != null) {
            return Optional.empty();
        }
        if (this.player.getVehicle() != null && partName.equals("body")) {
            return Optional.empty();
        }
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        float yBodyRot = Mth.rotLerp(partialTick, this.player.yBodyRotO, this.player.yBodyRot);
        float yHeadRot = Mth.rotLerp(partialTick, this.player.yHeadRotO, this.player.yHeadRot);
        float f = Mth.rotLerp(partialTick, this.player.yRotO, this.player.getYRot());
        float deltaYaw = Mth.wrapDegrees(yHeadRot - yBodyRot);
        deltaYaw = Mth.clamp(deltaYaw, -85.0f, 85.0f);
        float headYaw = Mth.wrapDegrees(f);
        switch (partName) {
            case "body":
                if (this.player.isSleeping() || (this.player.getPose() == Pose.SWIMMING
                    && !com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(this.player))) {
                    return Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(0.0f, 0.0f, -deltaYaw * 0.017453292f), Vec3f.ZERO));
                }
                return Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(0.0f, -deltaYaw * 0.017453292f, 0.0f), Vec3f.ZERO));
            case "head":
            case "leftArm":
            case "rightArm":
                return Optional.of(new AdjustmentModifier.PartModifier(new Vec3f(headYaw * 0.017453292f, 0.0f, 0.0f), Vec3f.ZERO));
            default:
                return Optional.empty();
        }
    }

    public static AdjustmentModifier getModifier(Player player) {
        return new AdjustmentModifier(new AdjustmentYRotModifier(player));
    }
}
