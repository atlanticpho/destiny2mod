package com.atlanticpho.destiny2mod.loot;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;

/** Chest materials also use the pyramid presentation, even when the payload is a vanilla item.
 * Inherits saved stack/components, ownership, physics, merging, expiry and pickup events. */
public final class LootItemEntity extends ItemEntity {
    public LootItemEntity(EntityType<? extends LootItemEntity> type,Level level){super(type,level);}
}
