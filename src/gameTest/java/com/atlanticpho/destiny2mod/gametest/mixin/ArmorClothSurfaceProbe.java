package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorClothRenderer;
import com.atlanticpho.destiny2mod.gametest.ArmorClothSmoke;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=ArmorClothRenderer.class,remap=false)
public class ArmorClothSurfaceProbe {
    @Inject(method="deform",at=@At("RETURN"))
    private static void capture(ArmorClothRenderer.Frame frame,ArmorSlot slot,ArmorArtAssets.Art art,ArmorArtAssets.Batch batch,
                                PoseStack pose,CallbackInfoReturnable<float[]> result){
        if(frame!=null&&!batch.cloth().isEmpty())ArmorClothSmoke.surface(art,batch,result.getReturnValue());
    }
}
