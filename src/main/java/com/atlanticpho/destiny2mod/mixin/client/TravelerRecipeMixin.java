package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.gui.GuardianBackpackScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.tiviacz.travelersbackpack.network.ClientboundUpdateRecipePacket",remap=false)
public abstract class TravelerRecipeMixin {
    @Shadow public abstract ResourceLocation id();
    @Shadow public abstract ItemStack output();

    @Inject(method="handle",at=@At("HEAD"),cancellable=true)
    private static void destiny2mod$recipe(@Coerce Object packet,IPayloadContext context,CallbackInfo ci){
        if(!(Minecraft.getInstance().screen instanceof GuardianBackpackScreen screen))return;
        // The provider's handler enqueues its own screen-specific lookup.
        // Only one screen owns this response, so dispatch it exactly once.
        ci.cancel();
        var response=(TravelerRecipeMixin)packet;
        context.enqueueWork(()->{
            var mc=Minecraft.getInstance();
            if(mc.screen==screen&&mc.player!=null&&mc.player.containerMenu==screen.getMenu())screen.travelerRecipe(response.id(),response.output());
        });
    }
}
