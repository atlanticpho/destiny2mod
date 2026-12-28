package com.atlanticpho.destiny2mod.entity.sync;

import com.atlanticpho.destiny2mod.entity.sync.core.DataHolderCapabilityProvider;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Newly tracking viewers need the current ADS/reload state even when it is clean. */
@EventBusSubscriber(modid="destiny2mod")
public final class GunTrackingSnapshot {
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer viewer)) return;
        var holder=DataHolderCapabilityProvider.getDataHolder(event.getTarget());
        if (holder==null) return;
        var entries=holder.gatherAll();
        if (!entries.isEmpty()) NetworkHandler.sendToClientPlayer(
            new ServerMessageUpdateEntityData(event.getTarget().getId(),entries),viewer);
    }
    private GunTrackingSnapshot() {}
}
