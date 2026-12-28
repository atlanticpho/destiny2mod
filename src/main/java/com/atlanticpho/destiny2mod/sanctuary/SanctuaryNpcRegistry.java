package com.atlanticpho.destiny2mod.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Stationary NPCs. Interaction is provided by the corresponding vendor service. */
public final class SanctuaryNpcRegistry {
    private static final DeferredRegister<EntityType<?>> REGISTER =
            DeferredRegister.create(Registries.ENTITY_TYPE, Destiny2Mod.MODID);
    public static final List<String> IDS = List.of("zavala", "ikora", "cayde6", "crow",
            "banshee44", "rahool", "ada1", "shaxx", "drifter", "saint14", "saladin",
            "xur", "eva", "tess", "hawthorne", "kadi");
    public static final Map<String, DeferredHolder<EntityType<?>, EntityType<SanctuaryNpcEntity>>> TYPES;
    static {
        var types = new LinkedHashMap<String, DeferredHolder<EntityType<?>, EntityType<SanctuaryNpcEntity>>>();
        for (String id : IDS) {
            types.put(id, REGISTER.register("npc_" + id, () ->
                    EntityType.Builder.<SanctuaryNpcEntity>of(
                            (type, level) -> new SanctuaryNpcEntity(type, level, id), MobCategory.MISC)
                            .sized(0.65F, 2.0F).clientTrackingRange(12).updateInterval(20)
                            .build("npc_" + id)));
        }
        TYPES = Collections.unmodifiableMap(types);
    }
    public static void register(IEventBus bus) { REGISTER.register(bus); }
    private SanctuaryNpcRegistry() {}
}
