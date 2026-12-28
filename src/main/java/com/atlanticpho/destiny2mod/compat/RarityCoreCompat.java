package com.atlanticpho.destiny2mod.compat;

/**
 * RarityCore（Yanbwe）联动。
 * 把本 mod 的枪械物品注册到 RarityCore 稀有度系统，使其 tooltip 显示
 * RarityCore 的稀有度边框/背景/颜色（RarityStyle.json 驱动）。
 *
 * 采用反射调用避免编译期硬依赖：RarityCore 未安装时安全跳过。
 * 档位映射（RarityCore 内置 1-7 档）：EXOTIC=5（金色主题）、LEGENDARY=4（紫色主题）。
 */
public final class RarityCoreCompat {
    private static final String API_CLASS = "org.yanbwe.raritycore.api.RarityCoreAPI";
    private static boolean attempted = false;
    private static boolean available = false;

    private RarityCoreCompat() {
    }

    public static boolean isAvailable() {
        if (!attempted) {
            try {
                Class.forName(API_CLASS);
                available = true;
            } catch (ClassNotFoundException e) {
                available = false;
            }
            attempted = true;
        }
        return available;
    }

    /** FMLCommonSetup 钩子：保留扩展点（当前不再注册固定 rarity，详情卡自行渲染星标）。 */
    public static void onCommonSetup(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) {
        // 不再向 RarityCore 注册固定 rarity（registerRarity / setTooltipContent）：
        // 详情卡（ClientGunTooltip）已自行渲染 TIER 星标 + 稀有度边框/底色，
        // 避免 RarityCore 在库存层再加外框与"★★★★★"行导致重复。
        // 未来如需库存快捷栏星标/底色，可改用 Item Data Matching（data/<ns>/item_data_matches/tier_N.json），
        // 通过 RarityStyle.json 抑制其 tooltip 边框，或仅利用库存层。
    }

    /** 保留探测入口；当前不向 RarityCore 注册任何枪械稀有度。 */
    public static void registerGuns() {
        // no-op
    }
}
