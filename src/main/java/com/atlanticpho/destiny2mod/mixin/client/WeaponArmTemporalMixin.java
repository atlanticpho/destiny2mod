package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.WeaponArmTemporalScope;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The two original calls run after setupAnim and the vanilla arm xRot adjustment. */
@Mixin(PlayerRenderer.class)
public abstract class WeaponArmTemporalMixin {
    @Redirect(method="renderHand",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"),require=2)
    private void destiny2mod$actualArmPart(ModelPart part,PoseStack pose,VertexConsumer vertices,int light,int overlay){
        WeaponArmTemporalScope.renderPart(part,pose,vertices,light,overlay);
    }
}
