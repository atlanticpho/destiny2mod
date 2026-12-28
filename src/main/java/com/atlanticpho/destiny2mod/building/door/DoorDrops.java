package com.atlanticpho.destiny2mod.building.door;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid="destiny2mod")
public final class DoorDrops {
    private static final TagKey<EntityType<?>> CABAL=TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("destiny2mod","cabal"));
    @SubscribeEvent public static void drops(LivingDropsEvent event) {
        var mob=event.getEntity();
        if (!mob.getType().is(CABAL) || !mob.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        event.getDrops().add(new ItemEntity(mob.level(),mob.getX(),mob.getY(),mob.getZ(),new ItemStack(DoorRegistry.DRIVE.get())));
    }
}
