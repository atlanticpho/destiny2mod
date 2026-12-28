package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.renderer.item.GunItemRenderer;
import com.atlanticpho.destiny2mod.gametest.SourceSwordRenderWitness;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GunItemRenderer.class)
public class SourceSwordRenderItemProbe {
    @Inject(method="renderByItem",at=@At("HEAD"))
    private void begin(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay,CallbackInfo ci){SourceSwordRenderWitness.beginItem(stack,context);}
    @Inject(method="renderByItem",at=@At("RETURN"))
    private void end(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay,CallbackInfo ci){SourceSwordRenderWitness.endItem();}
}
