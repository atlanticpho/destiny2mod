package com.atlanticpho.destiny2mod.perk;

import java.util.List;
import java.util.Random;
import net.minecraft.resources.ResourceLocation;

/** Server-owned loot provenance. An empty origin list uses the manufacturer's fallback. */
public record WeaponRollContext(int tier, ResourceLocation source,
                                List<ResourceLocation> origins, Random random) {
    public WeaponRollContext {
        tier = Math.clamp(tier, 1, 5);
        source = source == null ? ResourceLocation.parse("destiny2mod:unspecified") : source;
        origins = origins == null ? List.of() : origins.stream().distinct().limit(2).toList();
        java.util.Objects.requireNonNull(random);
    }
    public int candidates() { return tier == 5 ? 3 : tier >= 3 ? 2 : 1; }
}
