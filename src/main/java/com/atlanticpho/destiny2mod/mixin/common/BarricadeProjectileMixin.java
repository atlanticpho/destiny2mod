package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.ability.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.Optional;

/** Keep vanilla candidate ordering, but use the actual rotated plane for barrier hits. */
@Mixin(ProjectileUtil.class)
public class BarricadeProjectileMixin {
    // A bare name selects the first overload. Moving arrows and throwable
    // projectiles use the Level/float overload, so bind both ray consumers.
    @WrapOperation(method={
        "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
        "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;"
    },at=@At(value="INVOKE",target="Lnet/minecraft/world/phys/AABB;clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Ljava/util/Optional;"),require=2)
    private static Optional<Vec3> clip(AABB box,Vec3 from,Vec3 to,Operation<Optional<Vec3>> original,@Local(ordinal=2) Entity candidate) {
        if(candidate instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity cage)
            return com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.clipSphere(from,to,cage.center(),cage.radius());
        if(candidate instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker)
            return com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.trace(walker,from,to).map(com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerHitGeometry.Hit::point);
        if(candidate instanceof net.minecraft.world.entity.LivingEntity living&&com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.active(living))
            return candidate.getBoundingBox().clip(from,to);
        return candidate instanceof BarricadeEntity wall?wall.clip(from,to):original.call(box,from,to);
    }
    @WrapOperation(method="getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",at=@At(value="INVOKE",target="Lnet/minecraft/world/phys/AABB;contains(Lnet/minecraft/world/phys/Vec3;)Z"),require=1)
    private static boolean contains(AABB box,Vec3 point,Operation<Boolean> original,@Local(ordinal=2) Entity candidate) {
        if(candidate instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity cage)
            return point.distanceToSqr(cage.center())<=cage.radius()*cage.radius();
        if(candidate instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker)
            return com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.trace(walker,point,point.add(.000001,0,0)).filter(h->h.fraction()==0).isPresent();
        if(candidate instanceof net.minecraft.world.entity.LivingEntity living&&com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.active(living))
            return candidate.getBoundingBox().contains(point);
        return candidate instanceof BarricadeEntity wall?wall.clip(point,point).isPresent():original.call(box,point);
    }
}
