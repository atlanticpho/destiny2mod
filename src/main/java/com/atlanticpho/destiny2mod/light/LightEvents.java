package com.atlanticpho.destiny2mod.light;

import com.atlanticpho.destiny2mod.network.SyncLightDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** 光等相关事件：装备变更/登录同步、击杀 Boss 解锁光等上限。 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class LightEvents {
    private record Synced(int light, int cap) {}
    private static final java.util.Map<ServerPlayer, Synced> LAST = new java.util.WeakHashMap<>();

    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) syncIfChanged(player, false);
    }

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) LAST.remove(player);
    }

    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onEquipChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        Entity killerEntity = event.getSource().getEntity();
        if (!(killerEntity instanceof ServerPlayer killer)) return;
        Entity victim = event.getEntity();
        String milestone = null;
        if (victim instanceof WitherBoss) milestone = "wither";
        else if (victim instanceof EnderDragon) milestone = "ender_dragon";
        else if (victim instanceof Warden) milestone = "warden";
        if (milestone == null) return;
        int newCap = LightConfig.milestoneCap(milestone);
        var server = killer.serverLevel().getServer();
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () -> {
            if (!event.isCanceled() && event.getEntity().isDeadOrDying() && !killer.isRemoved())
                unlock(killer, newCap);
        }));
    }

    private static void unlock(ServerPlayer killer, int newCap) {
        int current = PlayerLightData.getCap(killer);
        if (newCap > current) {
            PlayerLightData.setCap(killer, newCap);
            killer.sendSystemMessage(Component.literal("[Destiny2Mod] 光等上限已解锁提升: " + newCap));
            sync(killer);
        }
    }

    private static void sync(ServerPlayer player) {
        syncIfChanged(player, true);
    }

    private static void syncIfChanged(ServerPlayer player, boolean force) {
        int light = LightLevelCalculator.computeLightLevel(player);
        int cap = PlayerLightData.getCap(player);
        var value = new Synced(light, cap);
        var previous = LAST.put(player, value);
        if (force || !value.equals(previous)) PacketDistributor.sendToPlayer(player, new SyncLightDataPacket(light, cap));
    }
}
