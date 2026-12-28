package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.common.collect.Lists;
import com.google.gson.annotations.SerializedName;
import java.util.LinkedList;
import org.jetbrains.annotations.Nullable;

/** 距离表缺失、显式 null 或空列表都表示采用基础伤害。 */
public class ExtraDamage {
    @SerializedName("armor_ignore")
    private float armorIgnore = 0.0f;
    @SerializedName("head_shot_multiplier")
    private float headShotMultiplier = 1.0f;
    @SerializedName("damage_adjust")
    private LinkedList<DistanceDamagePair> damageAdjust = Lists.newLinkedList();

    public float getArmorIgnore() {
        return this.armorIgnore;
    }

    public float getHeadShotMultiplier() {
        return this.headShotMultiplier;
    }

    @Nullable
    public LinkedList<DistanceDamagePair> getDamageAdjust() {
        return this.damageAdjust == null || this.damageAdjust.isEmpty() ? null : this.damageAdjust;
    }

    /** 与 TACZ ExtraDamage$DistanceDamagePair 逐字一致。 */
    public static class DistanceDamagePair {
        @SerializedName("distance")
        private float distance;
        @SerializedName("damage")
        private float damage;

        public DistanceDamagePair(float distance, float damage) {
            this.distance = distance;
            this.damage = damage;
        }

        public float getDistance() {
            return this.distance;
        }

        public float getDamage() {
            return this.damage;
        }
    }
}
