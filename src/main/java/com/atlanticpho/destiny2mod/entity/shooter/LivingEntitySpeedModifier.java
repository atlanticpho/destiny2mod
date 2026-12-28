package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem;
import com.atlanticpho.destiny2mod.config.sync.SyncConfig;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.modifier.custom.ExtraMovementModifier;
import com.atlanticpho.destiny2mod.resource.modifier.custom.WeightModifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MoveSpeed;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntitySpeedModifier 一致（1.21.1 适配）。
 */
public class LivingEntitySpeedModifier {
    // 1.21.1（1.20.5+）AttributeModifier id 改为 ResourceLocation；TACZ 1.20.1 用 UUID
    private static final ResourceLocation EXTRA_SPEED_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("destiny2mod", "extra_gun_speed_modifier");
    private static final ResourceLocation WEIGHT_SPEED_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("destiny2mod", "gun_speed_modifier");
    private final LivingEntity shooter;
    private final ShooterDataHolder dataHolder;

    public LivingEntitySpeedModifier(LivingEntity shooter, ShooterDataHolder dataHolder) {
        this.shooter = shooter;
        this.dataHolder = dataHolder;
    }

    public void updateSpeedModifier() {
        ItemStack mainhand = this.shooter.getMainHandItem();
        AttributeInstance attribute = this.shooter.getAttributes().getInstance(Attributes.MOVEMENT_SPEED);
        if (attribute == null) {
            return;
        }
        if (!this.shooter.isAlive()
                || com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.replacesHeldGun(this.shooter)) {
            removeGunModifiers(attribute);
            return;
        }
        if (mainhand.getItem() instanceof AbstractGunItem) {
            AttachmentCacheProperty cache = IGunOperator.fromLivingEntity(this.shooter).getCacheProperty();
            if (cache != null) {
                double weightMultiplier = SyncConfig.WEIGHT_SPEED_MULTIPLIER.get();
                Float baseWeight = cache.getCache(WeightModifier.ID);
                if (weightMultiplier > 0 && baseWeight != null) {
                    float weight = baseWeight;
                    weight = (float) (-weight * weightMultiplier);
                    AttributeModifier modifier = attribute.getModifier(WEIGHT_SPEED_MODIFIER_ID);
                    if (modifier == null || modifier.amount() != weight) {
                        attribute.removeModifier(WEIGHT_SPEED_MODIFIER_ID);
                        attribute.addTransientModifier(new AttributeModifier(WEIGHT_SPEED_MODIFIER_ID, weight, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                    }
                } else attribute.removeModifier(WEIGHT_SPEED_MODIFIER_ID);
                MoveSpeed extraMoveSpeed = cache.getCache(ExtraMovementModifier.ID);
                if (extraMoveSpeed != null) {
                    double targetSpeed = this.getTargetSpeed(extraMoveSpeed);
                    AttributeModifier modifier = attribute.getModifier(EXTRA_SPEED_MODIFIER_ID);
                    if (modifier == null || modifier.amount() != targetSpeed) {
                        attribute.removeModifier(EXTRA_SPEED_MODIFIER_ID);
                        attribute.addTransientModifier(new AttributeModifier(EXTRA_SPEED_MODIFIER_ID, targetSpeed, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                    }
                } else attribute.removeModifier(EXTRA_SPEED_MODIFIER_ID);
            } else removeGunModifiers(attribute);
        } else {
            removeGunModifiers(attribute);
        }
    }

    private static void removeGunModifiers(AttributeInstance attribute) {
        attribute.removeModifier(WEIGHT_SPEED_MODIFIER_ID);
        attribute.removeModifier(EXTRA_SPEED_MODIFIER_ID);
    }

    private double getTargetSpeed(MoveSpeed moveSpeed) {
        if (this.dataHolder.reloadStateType.isReloading()) {
            return moveSpeed.getReloadMultiplier();
        }
        if (this.dataHolder.isAiming) {
            return moveSpeed.getAimMultiplier();
        }
        return moveSpeed.getBaseMultiplier();
    }
}
