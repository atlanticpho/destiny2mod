package com.atlanticpho.destiny2mod.mixin;

import com.atlanticpho.destiny2mod.client.animation.third.InnerThirdPersonManager;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 与 TACZ com.tacz.guns.mixin.client.HumanoidModelMixin 一致：第三人称持枪手臂动画（InnerThirdPersonManager）。 */
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin<T extends LivingEntity> {

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void destiny2mod_resetEmote(T entity,float a,float b,float c,float d,float e,CallbackInfo ci){
        com.atlanticpho.destiny2mod.client.mobility.EmoteClient.resetModel((HumanoidModel<?>)(Object)this);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void destiny2mod_gunPose(T entity, float limbSwing, float limbSwingAmount,
                                     float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        HumanoidModel<T> self = (HumanoidModel<T>) (Object) this;
        InnerThirdPersonManager.setRotationAnglesHead(entity, self.rightArm, self.leftArm, self.body, self.head, limbSwingAmount);
        com.atlanticpho.destiny2mod.client.mobility.EmoteClient.applyModel(entity,self,ageInTicks-entity.tickCount);
        com.atlanticpho.destiny2mod.client.render.armor.ArmorBodyMask.track(self,entity);
    }
}
