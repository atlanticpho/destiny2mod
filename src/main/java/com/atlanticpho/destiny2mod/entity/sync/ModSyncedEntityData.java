package com.atlanticpho.destiny2mod.entity.sync;

import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.entity.sync.core.Serializers;
import com.atlanticpho.destiny2mod.entity.sync.core.SyncedClassKey;
import com.atlanticpho.destiny2mod.entity.sync.core.SyncedDataKey;
import com.atlanticpho.destiny2mod.entity.sync.core.SyncedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** 与 TACZ com.tacz.guns.entity.sync.ModSyncedEntityData 逐字一致（1.21.1 适配 fromNamespaceAndPath）。 */
public class ModSyncedEntityData {
    public static final SyncedDataKey<LivingEntity, Long> SHOOT_COOL_DOWN_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, Serializers.LONG).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "shoot_cool_down")).defaultValueSupplier(() -> -1L).syncMode(SyncedDataKey.SyncMode.ALL).build();
    public static final SyncedDataKey<LivingEntity, Long> MELEE_COOL_DOWN_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, Serializers.LONG).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "melee_cool_down")).defaultValueSupplier(() -> -1L).syncMode(SyncedDataKey.SyncMode.ALL).build();
    public static final SyncedDataKey<LivingEntity, ReloadState> RELOAD_STATE_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, ModSerializers.RELOAD_STATE).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "reload_state")).defaultValueSupplier(ReloadState::new).syncMode(SyncedDataKey.SyncMode.ALL).build();
    public static final SyncedDataKey<LivingEntity, Float> AIMING_PROGRESS_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, Serializers.FLOAT).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "aiming_progress")).defaultValueSupplier(() -> 0.0f).syncMode(SyncedDataKey.SyncMode.ALL).build();
    public static final SyncedDataKey<LivingEntity, Long> DRAW_COOL_DOWN_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, Serializers.LONG).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "draw_cool_down")).defaultValueSupplier(() -> -1L).syncMode(SyncedDataKey.SyncMode.ALL).build();
    public static final SyncedDataKey<LivingEntity, Boolean> IS_AIMING_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, Serializers.BOOLEAN).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "is_aiming")).defaultValueSupplier(() -> false).syncMode(SyncedDataKey.SyncMode.ALL).build();
    public static final SyncedDataKey<LivingEntity, Float> SPRINT_TIME_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, Serializers.FLOAT).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "sprint_time")).defaultValueSupplier(() -> 0.0f).syncMode(SyncedDataKey.SyncMode.ALL).build();
    public static final SyncedDataKey<LivingEntity, Boolean> IS_BOLTING_KEY = SyncedDataKey.builder(SyncedClassKey.LIVING_ENTITY, Serializers.BOOLEAN).id(ResourceLocation.fromNamespaceAndPath("destiny2mod", "is_bolting")).defaultValueSupplier(() -> false).syncMode(SyncedDataKey.SyncMode.ALL).build();

    public static void init() {
        ModSyncedEntityData.registerEntityData(SHOOT_COOL_DOWN_KEY);
        ModSyncedEntityData.registerEntityData(MELEE_COOL_DOWN_KEY);
        ModSyncedEntityData.registerEntityData(RELOAD_STATE_KEY);
        ModSyncedEntityData.registerEntityData(AIMING_PROGRESS_KEY);
        ModSyncedEntityData.registerEntityData(DRAW_COOL_DOWN_KEY);
        ModSyncedEntityData.registerEntityData(IS_AIMING_KEY);
        ModSyncedEntityData.registerEntityData(SPRINT_TIME_KEY);
        ModSyncedEntityData.registerEntityData(IS_BOLTING_KEY);
    }

    private static void registerEntityData(SyncedDataKey<? extends Entity, ?> dataKey) {
        SyncedEntityData.instance().registerDataKey(dataKey);
    }
}
