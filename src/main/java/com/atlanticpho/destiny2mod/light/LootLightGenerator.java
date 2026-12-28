package com.atlanticpho.destiny2mod.light;

import com.atlanticpho.destiny2mod.component.Rarity;

/**
 * 掉落光等生成器（整合设计方案 3.1.4）。
 * 按玩家光等区间取增量，再按稀有度上限比例约束。
 */
public final class LootLightGenerator {
    public static int generate(int playerLight, Rarity rarity, int lightCap) {
        long raw = playerLight + LightConfig.increment(playerLight);
        double ratio = LightConfig.rarityRatio(rarity);
        int cap = (int) (lightCap * ratio);
        if (cap < 1) cap = 1;
        return (int) Math.max(1, Math.min(raw, cap));
    }
}
