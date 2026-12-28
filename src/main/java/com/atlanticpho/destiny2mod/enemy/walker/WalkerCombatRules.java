package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Shared by targeting, direct hits, splash and EMP so their friendly-fire rules cannot diverge. */
public final class WalkerCombatRules {
    private WalkerCombatRules() {}

    public static boolean canDamage(@Nullable Entity owner, @Nullable UUID ownerId, String ownerTeam, LivingEntity target) {
        if (!target.isAlive() || target.isSpectator() || target instanceof FallenWalkerEntity
                || target instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenUnitEntity
                || target instanceof com.atlanticpho.destiny2mod.enemy.fallen.ShankEntity
                || target instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity
                || target == owner || target.getUUID().equals(ownerId)) return false;
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (owner != null && (owner.isAlliedTo(target) || target.isAlliedTo(owner))) return false;
        return ownerTeam.isEmpty() || target.getTeam() == null || !ownerTeam.equals(target.getTeam().getName());
    }

    public static boolean clearRay(Level level, Entity context, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, context))
                .getType() == HitResult.Type.MISS;
    }

    /** Exposure is measured from the explosion/EMP origin, never from the shooter's eyes. */
    public static boolean exposedTo(Level level, Entity context, Vec3 origin, LivingEntity target) {
        return clearRay(level, context, origin, target.getBoundingBox().getCenter())
                || clearRay(level, context, origin, target.getEyePosition());
    }
}
