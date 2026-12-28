package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntitySprint 一致（1.21.1 适配）。
 */
public class LivingEntitySprint {
    private final net.minecraft.world.entity.LivingEntity shooter;
    private final ShooterDataHolder data;

    public LivingEntitySprint(net.minecraft.world.entity.LivingEntity shooter, ShooterDataHolder data) {
        this.shooter = shooter;
        this.data = data;
    }

    public boolean getProcessedSprintStatus(boolean sprintStatus) {
        if (com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.replacesHeldGun(this.shooter)) {
            return sprintStatus;
        }
        IGunOperator operator = IGunOperator.fromLivingEntity(this.shooter);
        ReloadState.StateType reloadState = operator.getSynReloadState().getStateType();
        if (operator.getSynIsAiming() || (reloadState.isReloading() && !reloadState.isReloadFinishing())) {
            return false;
        }
        return sprintStatus;
    }
}
