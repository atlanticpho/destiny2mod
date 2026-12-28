package com.atlanticpho.destiny2mod.api.client.other;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

/** 与 TACZ com.tacz.guns.api.client.other.IThirdPersonAnimation 逐字一致。 */
public interface IThirdPersonAnimation {
    void animateGunHold(LivingEntity entity, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head);

    void animateGunAim(LivingEntity entity, ModelPart rightArm, ModelPart leftArm, ModelPart body, ModelPart head, float aimProgress);
}
