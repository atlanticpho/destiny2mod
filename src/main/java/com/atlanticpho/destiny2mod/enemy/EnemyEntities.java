package com.atlanticpho.destiny2mod.enemy;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerProjectileEntity;
import com.atlanticpho.destiny2mod.enemy.fallen.CaptainProjectileEntity;
import com.atlanticpho.destiny2mod.enemy.fallen.CaptainRound;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = Destiny2Mod.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class EnemyEntities {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Destiny2Mod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<com.atlanticpho.destiny2mod.patrol.PatrolStationEntity>> PATROL_STATION=TYPES.register("patrol_station",
        ()->EntityType.Builder.<com.atlanticpho.destiny2mod.patrol.PatrolStationEntity>of(com.atlanticpho.destiny2mod.patrol.PatrolStationEntity::new,MobCategory.MISC).sized(.7f,1.5f).clientTrackingRange(10).updateInterval(20).fireImmune().build("patrol_station"));
    public static final DeferredHolder<EntityType<?>, EntityType<FallenWalkerEntity>> FALLEN_WALKER = TYPES.register("fallen_walker",
        FallenWalkerEntity::createType);
    public static final DeferredHolder<EntityType<?>, EntityType<FallenSkiffEntity>> FALLEN_SKIFF = TYPES.register("fallen_skiff",
        () -> EntityType.Builder.of(FallenSkiffEntity::new, MobCategory.MISC)
            .sized(13.3F, 11.76F).clientTrackingRange(24).updateInterval(1).fireImmune().build("fallen_skiff"));
    public static final DeferredHolder<EntityType<?>, EntityType<CaptainProjectileEntity>> CAPTAIN_PROJECTILE=TYPES.register("captain_projectile",
        () -> EntityType.Builder.<CaptainProjectileEntity>of(CaptainProjectileEntity::new,MobCategory.MISC)
            .sized(.2f,.2f).noSave().noSummon().clientTrackingRange(0).updateInterval(Integer.MAX_VALUE).fireImmune().build("captain_projectile"));
    public static final DeferredHolder<EntityType<?>, EntityType<WalkerProjectileEntity>> WALKER_PROJECTILE = TYPES.register("walker_projectile",
        () -> EntityType.Builder.<WalkerProjectileEntity>of(WalkerProjectileEntity::new, MobCategory.MISC)
            .sized(0.2F, 0.2F).clientTrackingRange(16).updateInterval(1).fireImmune().build("walker_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.atlanticpho.destiny2mod.entity.AmmoPickupEntity>> AMMO_PICKUP = TYPES.register("ammo_pickup",
        () -> EntityType.Builder.<com.atlanticpho.destiny2mod.entity.AmmoPickupEntity>of(com.atlanticpho.destiny2mod.entity.AmmoPickupEntity::new,MobCategory.MISC)
            .sized(.45f,.3f).clientTrackingRange(8).updateInterval(3).build("ammo_pickup"));

    public static void register(IEventBus bus) {
        for(var v:com.atlanticpho.destiny2mod.enemy.fallen.FallenVariant.ALL.values())
            if(v.species().equals("captain")&&!v.melee())CaptainRound.forWeapon(v.weapon());
        TYPES.register(bus); com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.register(bus); com.atlanticpho.destiny2mod.enemy.cabal.CabalRegistry.register(bus); }
    @SubscribeEvent public static void attributes(EntityAttributeCreationEvent event) {
        event.put(FALLEN_WALKER.get(), FallenWalkerEntity.createAttributes().build());
    }
    private EnemyEntities() {}
}
