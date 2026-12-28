package com.atlanticpho.destiny2mod.gametest;

import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/** Only explicitly tagged development fixtures; ordinary/user entities remain. */
final class NativeSolarDiagnosticFixtureCleanup {
    static final Set<String> TAGS=Set.of("solar_warlock_melee_fixture","hunter_solar_knife_fixture",
        "proximity_knife_fixture","proximity_knife_construct_fixture","hammer_fixture","hammer_strike_fixture",
        "tripmine_fixture","incendiary_fixture","solar_full_fixture","firebolt_fixture","fusion_fixture",
        "thermite_fixture","swarm_fixture","healing_fixture","barricade_fixture","tripmine_construct_fixture",
        "fusion_construct_fixture","incendiary_construct_fixture","native_metric_extra_fixture","burning_maul_fixture");
    static void clear(ServerLevel level,AABB bounds){
        for(var entity:level.getEntities((Entity)null,bounds,e->!(e instanceof Player)&&e.getTags().stream().anyMatch(TAGS::contains)))
            entity.discard();
    }
    private NativeSolarDiagnosticFixtureCleanup(){}
}
