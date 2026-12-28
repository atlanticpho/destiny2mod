package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfWitness;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.renderer.item.GunItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GunItemRenderer.class)
public abstract class HeldWeaponPerfThirdPersonProbe {
    private static String scope(ItemStack stack,ItemDisplayContext context){
        var player=Minecraft.getInstance().player;
        if(!HeldWeaponPerfWitness.enabled()||context!=ItemDisplayContext.THIRD_PERSON_RIGHT_HAND||player==null||stack!=player.getMainHandItem())return null;
        return IrisShadowPass.active()?"source_third_person_shadow":"source_third_person_main";
    }
    @Inject(method="renderByItem",at=@At("HEAD"),require=1)
    private void begin(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay,CallbackInfo ci){String scope=scope(stack,context);if(scope!=null)HeldWeaponPerfWitness.scopeBegin(scope,true);}
    @Inject(method="renderByItem",at=@At("RETURN"),require=1)
    private void end(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay,CallbackInfo ci){String scope=scope(stack,context);if(scope!=null)HeldWeaponPerfWitness.scopeEnd(scope);}
}
