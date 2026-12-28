package com.atlanticpho.destiny2mod.api.entity;

/** 与 TACZ com.tacz.guns.api.entity.KnockBackModifier 逐字一致。 */
public interface KnockBackModifier {
    void resetKnockBackStrength();

    double getKnockBackStrength();

    void setKnockBackStrength(double var1);
}
