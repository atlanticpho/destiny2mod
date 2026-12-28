package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.item.GunItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cover standard component writes from commands, books and automation without touching foreign gear. */
@Mixin(ItemStack.class)
public abstract class GunEnchantmentMixin {
    @Inject(method="set(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;", at=@At("HEAD"), cancellable=true)
    private void destiny2mod$denyGunEnchantment(DataComponentType<?> type, Object value, CallbackInfoReturnable<Object> result) {
        ItemStack stack = (ItemStack)(Object)this;
        if (stack.getItem() instanceof GunItem
                && (type == DataComponents.ENCHANTMENTS || type == DataComponents.STORED_ENCHANTMENTS)) {
            result.setReturnValue(stack.remove(type));
        }
    }
}
