package com.atlanticpho.destiny2mod.ghost;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.patrol.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class GhostService {
    private static final Map<UUID, GhostEntity> ACTIVE = new HashMap<>();
    private static final Map<UUID, long[]> REQUEST_TIMES = new HashMap<>();
    public static GhostEntity current(ServerPlayer player) {
        var ghost = ACTIVE.get(player.getUUID());
        return ghost != null && !ghost.isRemoved() && ghost.level() == player.level() ? ghost : null;
    }
    public static void request(ServerPlayer player, int action) {
        if (action < 0 || action > GhostRequest.RECALL || !player.isAlive() || player.isSpectator()
                || player.containerMenu != player.inventoryMenu) return;
        // Combat cancellation is idempotent and must work during summon debounce.
        // Never use TOGGLE here: a delayed duplicate could summon another Ghost.
        if (action == GhostRequest.RECALL) {
            var ghost = current(player);
            if (ghost != null && ghost.phase() != GhostEntity.RECALLING) {
                PatrolService.pauseScan(player); ghost.recall();
            }
            return;
        }
        long now = player.serverLevel().getServer().overworld().getGameTime();
        var times = REQUEST_TIMES.computeIfAbsent(player.getUUID(), id -> new long[]{Long.MIN_VALUE, Long.MIN_VALUE});
        if (times[action] != Long.MIN_VALUE && now - times[action] < GhostEntity.TRANSITION_TICKS) return;
        times[action] = now;
        if (action == GhostRequest.TOGGLE) {
            var ghost = current(player);
            if (ghost == null) summon(player);
            else if (ghost.phase() != GhostEntity.RECALLING) { PatrolService.pauseScan(player); ghost.recall(); }
        } else {
            var target = GhostInteraction.target(player);
            if (target != null) {
                var actionState = GhostInteraction.action(player, target, GhostInteraction.Context.server(player));
                if (actionState.enabled) PatrolService.interact(player, target);
                else player.displayClientMessage(net.minecraft.network.chat.Component.translatable(actionState.translationKey()), true);
            } else if (!com.atlanticpho.destiny2mod.mobility.MobilityService.interactParked(player) && current(player) != null)
                com.atlanticpho.destiny2mod.mobility.MobilityService.request(player,new com.atlanticpho.destiny2mod.mobility.MobilityRequest(com.atlanticpho.destiny2mod.mobility.MobilityRequest.SUMMON,0,0,false));
        }
    }
    public static GhostEntity summon(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return null;
        com.atlanticpho.destiny2mod.mobility.EmoteService.cancel(player);
        var old = current(player);
        if (old != null && old.phase() != GhostEntity.RECALLING) return old;
        if (old != null) old.discard();
        var ghost = new GhostEntity(GhostEntities.GHOST.get(), player.level());
        ghost.configure(player.getUUID()); ghost.setPos(followPosition(player));
        if (!player.serverLevel().addFreshEntity(ghost)) return null;
        ACTIVE.put(player.getUUID(), ghost); return ghost;
    }
    public static Vec3 followPosition(ServerPlayer player) {
        double yaw = Math.toRadians(player.getYRot());
        var eye = player.getEyePosition();
        var desired = eye.add(Math.cos(yaw) * .48 - Math.sin(yaw) * .8, -.32, Math.sin(yaw) * .48 + Math.cos(yaw) * .8);
        var hit = player.level().clip(new ClipContext(eye, desired, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS ? desired : hit.getLocation().subtract(desired.subtract(eye).normalize().scale(.2));
    }
    /** Only reads the existing patrol ledger; animation never awards progress or rewards. */
    public static void update(ServerPlayer player, GhostEntity ghost) {
        if (ghost.phase() == GhostEntity.RECALLING) return;
        var data = PatrolData.get(player.serverLevel());
        var task = data.tasks.get(player.getUUID());
        var site = task == null ? null : data.sites.get(task.site);
        Vec3 destination;
        if (task != null && site != null && task.kind == 1 && task.scanning && !task.complete
                && player.level().dimension() == Level.OVERWORLD) {
            var target = task.progress == 0 ? site.first() : site.second();
            boolean near = PatrolService.inScanRange(player, target);
            ghost.updateScan(near ? GhostEntity.SCANNING : GhostEntity.PAUSED, target, task.scanTicks);
            if (near) {
                var center = Vec3.atCenterOf(target);
                destination = center.add(0,.8,0).add(player.position().subtract(center).multiply(1,0,1).normalize().scale(.8));
            } else destination = followPosition(player);
        } else {
            ghost.updateScan(GhostEntity.IDLE, null, 0);
            destination = followPosition(player);
        }
        // Follow promptly after teleportation; otherwise soften server-side motion.
        ghost.setPos(ghost.distanceToSqr(destination) > 16 ? destination : ghost.position().lerp(destination, .4));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next(); var ghost = entry.getValue();
            var owner = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (owner == null || !owner.isAlive() || owner.isSpectator() || owner.level() != ghost.level() || ghost.isRemoved()) {
                if (owner != null) PatrolService.pauseScan(owner);
                ghost.discard(); iterator.remove();
            } else update(owner, ghost);
        }
    }
    public static void clear(ServerPlayer player) {
        var ghost = ACTIVE.remove(player.getUUID()); if (ghost != null) ghost.discard();
        REQUEST_TIMES.remove(player.getUUID()); PatrolService.pauseScan(player);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { if (e.getEntity() instanceof ServerPlayer p) clear(p); }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) clear(p); }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) clear(p); }
    @SubscribeEvent(priority = EventPriority.LOWEST) public static void death(LivingDeathEvent e) {
        if (!e.isCanceled() && e.getEntity() instanceof ServerPlayer p) clear(p);
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent e) { ACTIVE.clear(); REQUEST_TIMES.clear(); }
    private GhostService() {}
}
