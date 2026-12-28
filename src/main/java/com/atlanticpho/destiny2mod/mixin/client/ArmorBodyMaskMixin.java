package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.armor.ArmorBodyMask;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ModelPart.class,priority=2000)
public class ArmorBodyMaskMixin {
    @Inject(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$mask(PoseStack pose,VertexConsumer buffer,int light,int overlay,int color,CallbackInfo ci) {
        if(ArmorBodyMask.hidden(this)){ci.cancel();return;}
        if(com.atlanticpho.destiny2mod.client.mobility.EmoteSkinParts.render((ModelPart)(Object)this,pose,buffer,light,overlay,color))ci.cancel();
    }
}
