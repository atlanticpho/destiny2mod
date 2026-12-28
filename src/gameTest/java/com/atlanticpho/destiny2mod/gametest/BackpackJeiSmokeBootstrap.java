package com.atlanticpho.destiny2mod.gametest;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Keep optional JEI types out of automatic event-bus reflection in all other smoke runs. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class BackpackJeiSmokeBootstrap {
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(Boolean.getBoolean("destiny2mod.backpackJeiSmoke"))BackpackJeiSmoke.tick(event);
        if(Boolean.getBoolean("destiny2mod.backpackManagementSmoke"))BackpackManagementSmoke.tick(event);
        if(Boolean.getBoolean("destiny2mod.backpackGhostDragSmoke"))BackpackGhostDragSmoke.tick(event);
    }
}
