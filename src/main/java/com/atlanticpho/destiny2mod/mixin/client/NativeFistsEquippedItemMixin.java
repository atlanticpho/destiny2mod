package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.NativeFistsEquipmentSuppression;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The original equipment gate suppresses the equipped item, preserving arms. */
@Mixin(ItemInHandRenderer.class)
public abstract class NativeFistsEquippedItemMixin {
    @Inject(method="renderItem",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$work61EquippedItem(LivingEntity actor,ItemStack stack,ItemDisplayContext display,
            boolean left,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci){
        if(display.firstPerson()&&NativeFistsEquipmentSuppression.actualEquippedItemsSuppressed(actor))ci.cancel();
    }
}
