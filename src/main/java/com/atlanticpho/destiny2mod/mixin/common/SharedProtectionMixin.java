package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.combat.SharedProtection;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public abstract class SharedProtectionMixin {
    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="getDamageProtection",
            at=@At(value="INVOKE",target="Lnet/minecraft/world/item/enchantment/EnchantmentHelper;runIterationOnEquipment(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V"))
    private static void destiny2mod$measure(LivingEntity owner, EnchantmentHelper.EnchantmentInSlotVisitor visitor,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original,
            @com.llamalad7.mixinextras.sugar.Local org.apache.commons.lang3.mutable.MutableFloat total,
            @com.llamalad7.mixinextras.sugar.Share("general") com.llamalad7.mixinextras.sugar.ref.LocalFloatRef general) {
        if(!(owner instanceof net.minecraft.world.entity.player.Player)){original.call(owner,visitor);return;}
        EnchantmentHelper.EnchantmentInSlotVisitor measured=(enchantment,level,item)->{
            float before=total.floatValue();
            visitor.accept(enchantment,level,item);
            if(enchantment.is(net.minecraft.world.item.enchantment.Enchantments.PROTECTION))
                general.set(general.get()+total.floatValue()-before);
        };
        original.call(owner,measured);
    }

    @ModifyReturnValue(method = "getDamageProtection", at = @At("RETURN"))
    private static float destiny2mod$sharedProtection(float original, ServerLevel level, LivingEntity entity, DamageSource source,
            @com.llamalad7.mixinextras.sugar.Share("general") com.llamalad7.mixinextras.sugar.ref.LocalFloatRef general) {
        return SharedProtection.apply(level, entity, source, original, general.get());
    }
}
