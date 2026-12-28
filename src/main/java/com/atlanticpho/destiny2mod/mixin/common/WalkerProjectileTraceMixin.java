package com.atlanticpho.destiny2mod.mixin.common;

import java.util.function.Predicate;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Include animated limbs outside the smaller vanilla movement/collision box. */
@Mixin(ProjectileUtil.class)
public final class WalkerProjectileTraceMixin {
    @Inject(method="getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;",
        at=@At("HEAD"),cancellable=true)
    private static void walkerHit(Level level,Entity projectile,Vec3 from,Vec3 to,AABB search,Predicate<Entity> predicate,float margin,
                                   CallbackInfoReturnable<EntityHitResult> cir) {
        // Default SCALE=2; keep room for animated limbs and interrupted pose blends.
        var walkers=level.getEntitiesOfClass(FallenWalkerEntity.class,search.inflate(16),w->w!=projectile&&predicate.test(w));
        if(walkers.isEmpty())return;
        // This vanilla overload returns EntityHitResult(entity), losing the entry
        // point. A body's origin can lie behind a limb while its surface is in
        // front. Re-evaluate the original candidates by surface distance, and
        // discard any coarse-box Walker result through an actual geometry gap.
        var candidates=level.getEntities(projectile,search,predicate);
        for(var walker:walkers)if(!walker.getBoundingBox().intersects(search))candidates.add(walker);
        net.minecraft.world.entity.Entity nearest=null;Vec3 contact=null;
        double best=from.distanceToSqr(to)+1e-8;
        for(var candidate:candidates) {
            java.util.Optional<Vec3> hit;
            if(candidate instanceof FallenWalkerEntity walker)
                hit=WalkerCombatHits.trace(walker,from,to).map(com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerHitGeometry.Hit::point);
            else if(candidate instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity wall)hit=wall.clip(from,to);
            else if(candidate instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity cage)
                hit=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.clipSphere(from,to,cage.center(),cage.radius());
            else if(candidate instanceof net.minecraft.world.entity.LivingEntity living&&com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.active(living))
                hit=candidate.getBoundingBox().clip(from,to);
            else hit=candidate.getBoundingBox().inflate(margin).clip(from,to);
            if(hit.isPresent()) {
                double distance=from.distanceToSqr(hit.get());
                if(distance<best){best=distance;nearest=candidate;contact=hit.get();}
            }
        }
        cir.setReturnValue(nearest==null?null:new EntityHitResult(nearest,contact));
    }
}
