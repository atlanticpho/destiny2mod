package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Capture one actual base geometry draw per armor piece. Dye/overlay texture
 * passes share that geometry; trim and glint retain their ordinary consumers. */
@Mixin(HumanoidArmorLayer.class)
abstract class NativeSolarArmorSurfaceCaptureMixin {
    @WrapOperation(method="renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
        at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/Model;ILnet/minecraft/resources/ResourceLocation;)V"))
    private void destiny2mod$captureSongArmor(HumanoidArmorLayer<?,?,?> renderer,PoseStack modelPose,
            MultiBufferSource originalBuffers,int modelLight,Model actualModel,int colour,ResourceLocation texture,
            Operation<Void> draw,PoseStack piecePose,MultiBufferSource pieceBuffers,LivingEntity actor,
            EquipmentSlot slot,int packedLight,HumanoidModel<?> slotModel,float swing,float amount,float partial,
            float age,float yaw,float pitch,@Share("destiny2mod$songArmorGeometry") LocalBooleanRef captured) {
        MultiBufferSource selected=captured.get()?originalBuffers:NativeSolarMcMeshCapture.armorBuffers(originalBuffers,actor);
        if(selected!=originalBuffers)captured.set(true);
        draw.call(renderer,modelPose,selected,modelLight,actualModel,colour,texture);
    }
}
