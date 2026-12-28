package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class ArmorEvents {
    public static void sync(ServerPlayer p){ActiumEffect.restore(p);GuardianMovementEvents.sync(p,"");NetworkHandler.sendToClientPlayer(new ArmorStatePacket(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),""),p);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)sync(p);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)sync(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)sync(p);}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void tick(PlayerTickEvent.Post e) {
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        ArmorEquipment.enforce(p);
    }
}
