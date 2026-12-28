package com.atlanticpho.destiny2mod.ghost;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

public final class GhostEntities {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Destiny2Mod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<GhostEntity>> GHOST = TYPES.register("ghost",
        () -> EntityType.Builder.<GhostEntity>of(GhostEntity::new, MobCategory.MISC)
            .sized(.4f, .4f).clientTrackingRange(10).updateInterval(1).noSave().fireImmune().build("ghost"));
    public static void register(IEventBus bus) { TYPES.register(bus); }
    private GhostEntities() {}
}
