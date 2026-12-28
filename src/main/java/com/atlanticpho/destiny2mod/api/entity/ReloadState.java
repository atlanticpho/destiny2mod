package com.atlanticpho.destiny2mod.api.entity;

/** 与 TACZ com.tacz.guns.api.entity.ReloadState 逐字一致。 */
public class ReloadState {
    public static final int NOT_RELOADING_COUNTDOWN = -1;
    protected StateType stateType;
    protected long countDown;

    public ReloadState() {
        this.stateType = StateType.NOT_RELOADING;
        this.countDown = -1L;
    }

    public ReloadState(ReloadState src) {
        this.stateType = src.stateType;
        this.countDown = src.countDown;
    }

    public StateType getStateType() {
        return this.stateType;
    }

    public void setStateType(StateType stateType) {
        this.stateType = stateType;
    }

    public long getCountDown() {
        if (this.stateType == StateType.NOT_RELOADING) {
            return -1L;
        }
        return this.countDown;
    }

    public void setCountDown(long countDown) {
        this.countDown = countDown;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof ReloadState) {
            ReloadState reloadState = (ReloadState) o;
            return reloadState.stateType.equals(this.stateType) && reloadState.countDown == this.countDown;
        }
        return false;
    }

    /** 与 TACZ ReloadState$StateType 逐字一致。 */
    public enum StateType {
        NOT_RELOADING,
        EMPTY_RELOAD_FEEDING,
        EMPTY_RELOAD_FINISHING,
        TACTICAL_RELOAD_FEEDING,
        TACTICAL_RELOAD_FINISHING;

        public boolean isReloadingEmpty() {
            return this == EMPTY_RELOAD_FEEDING || this == EMPTY_RELOAD_FINISHING;
        }

        public boolean isReloadingTactical() {
            return this == TACTICAL_RELOAD_FEEDING || this == TACTICAL_RELOAD_FINISHING;
        }

        public boolean isReloading() {
            return this.isReloadingEmpty() || this.isReloadingTactical();
        }

        public boolean isReloadFinishing() {
            return this == EMPTY_RELOAD_FINISHING || this == TACTICAL_RELOAD_FINISHING;
        }
    }
}
