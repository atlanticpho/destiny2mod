package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import net.minecraft.client.player.LocalPlayer;

/**
 * 与 TACZ com.tacz.guns.client.gameplay.LocalPlayerSprint 一致（1.21.1 适配）。
 */
public class LocalPlayerSprint {
    private final LocalPlayerDataHolder data;
    private final LocalPlayer player;
    public static boolean stopSprint;

    public LocalPlayerSprint(LocalPlayerDataHolder data, LocalPlayer player) {
        this.data = data;
        this.player = player;
    }

    public boolean getProcessedSprintStatus(boolean sprintStatus) {
        if (com.atlanticpho.destiny2mod.client.SuperClient.active(this.player)) {
            return sprintStatus;
        }
        IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
        ReloadState.StateType reloadState = operator.getSynReloadState().getStateType();
        if (operator.getSynIsAiming()) {
            return false;
        }
        if (reloadState.isReloading()) {
            if (!reloadState.isReloadFinishing()) {
                return false;
            }
        }
        if (stopSprint) {
            return false;
        }
        return sprintStatus;
    }
}
