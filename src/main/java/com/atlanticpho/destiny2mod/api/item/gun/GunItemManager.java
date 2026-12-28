package com.atlanticpho.destiny2mod.api.item.gun;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;

/**
 * 与 TACZ com.tacz.guns.api.item.gun.GunItemManager 一致（1.21.1 适配：RegistryObject → Holder）。
 * Each gun is a distinct registered item. Unknown IDs have no generic fallback.
 */
public class GunItemManager {
    private static final Map<String, Holder<? extends Item>> GUN_ITEM_MAP = Maps.newHashMap();

    public static void registerGunItem(String itemType, Holder<? extends Item> gunItem) {
        GUN_ITEM_MAP.put(itemType, gunItem);
    }

    public static Holder<? extends Item> getGunItemRegistryObject(String itemType) {
        return GUN_ITEM_MAP.get(itemType);
    }

    public static Holder<? extends Item> forGunId(net.minecraft.resources.ResourceLocation id) {
        for (var holder : GUN_ITEM_MAP.values()) {
            if (holder.value() instanceof com.atlanticpho.destiny2mod.item.GunItem gun
                    && gun.registeredGunId().equals(id)) return holder;
        }
        return null;
    }
    public static Collection<Holder<? extends Item>> getAllGunItems() {
        return java.util.Collections.unmodifiableCollection(GUN_ITEM_MAP.values());
    }
}
