package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.combat.SourceDivinityCombat;
import com.atlanticpho.destiny2mod.entity.DivinityCageEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A piercing arrow hits a shared weakpoint and its host only once. */
@Mixin(AbstractArrow.class)
public abstract class DivinityArrowPiercingMixin {
    @WrapOperation(method={"onHitEntity", "canHitEntity"},
        at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Entity;getId()I"),require=2)
    private int logicalPiercingTarget(Entity entity,Operation<Integer> original){
        return entity instanceof DivinityCageEntity?SourceDivinityCombat.projectileTargetId(entity):original.call(entity);
    }
}
