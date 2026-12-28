package com.atlanticpho.destiny2mod.entity.sync.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * 与 TACZ com.tacz.guns.entity.sync.core.DataHolderCapabilityProvider 一致。
 * NeoForge queries providers on every getCapability; the entity attachment owns
 * the live holder. It is neither serialized nor copied into a replacement entity.
 */
public class DataHolderCapabilityProvider {
    public static final EntityCapability<DataHolder, Void> CAPABILITY =
        EntityCapability.createVoid(ResourceLocation.fromNamespaceAndPath("destiny2mod", "data_holder"), DataHolder.class);

    public static void registerCapability(RegisterCapabilitiesEvent event) {
        event.registerEntity(CAPABILITY, net.minecraft.world.entity.EntityType.PLAYER,
            (entity, ctx) -> entity.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SYNC_DATA));
    }

    public static DataHolder getDataHolder(Entity entity) {
        return entity.getCapability(CAPABILITY);
    }
}
