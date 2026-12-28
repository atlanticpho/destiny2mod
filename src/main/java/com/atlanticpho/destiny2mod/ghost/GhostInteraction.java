package com.atlanticpho.destiny2mod.ghost;

import com.atlanticpho.destiny2mod.patrol.PatrolStationEntity;
import com.atlanticpho.destiny2mod.patrol.PatrolData;
import com.atlanticpho.destiny2mod.patrol.PatrolService;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Shared aim query for the hint and server request. The packet contains no target ID. */
public final class GhostInteraction {
    public static final double REACH = 4;
    public enum Action {
        BEACON(true), COLLECT(true), DEPOSIT(true), SURVEY(false), SCAN(true), RESUME(true), REWARD(true),
        SCANNING(false), RETURN(false), ACCEPT(false), OTHER(false), ORDER(false), COMPLETE(false), UNAVAILABLE(false);
        public final boolean enabled;
        Action(boolean enabled) { this.enabled = enabled; }
        public String translationKey() { return "ghost.destiny2mod.interact." + name().toLowerCase(java.util.Locale.ROOT); }
    }
    /** A read-only view of the existing ledger, shared by the HUD and server validation. */
    public record Context(UUID site, int kind, int progress, int scanTicks, boolean scanning, boolean complete) {
        public static Context server(ServerPlayer player) {
            var task = PatrolData.get(player.serverLevel()).tasks.get(player.getUUID());
            return task == null ? null : new Context(task.site, task.kind, task.progress, task.scanTicks, task.scanning, task.complete);
        }
        public static Context client(CompoundTag state) {
            return !state.getBoolean("Active") || !state.hasUUID("Site") ? null
                : new Context(state.getUUID("Site"), state.getInt("Kind"), state.getInt("Progress"), state.getInt("ScanTicks"), state.getBoolean("Scanning"), state.getBoolean("Complete"));
        }
    }
    public static Action action(Player player, PatrolStationEntity station, Context task) {
        if (station == null || station.isRemoved() || station.siteId() == null || station.level() != player.level()
                || player.level().dimension() != Level.OVERWORLD || !player.isAlive() || player.isSpectator()) return Action.UNAVAILABLE;
        if (station.kind() == 0) return task != null && task.kind() == PatrolService.COLLECT && !task.complete()
                && task.progress() == 2 && Objects.equals(task.site(),station.siteId()) ? Action.DEPOSIT : Action.BEACON;
        if (station.kind() == 2) return task != null && task.complete() && Objects.equals(task.site(), station.siteId())
                && player.getUUID().equals(station.ownerId()) ? Action.REWARD : Action.UNAVAILABLE;
        if (station.kind() != 1 || !player.getUUID().equals(station.ownerId())) return Action.UNAVAILABLE;
        if (task == null) return Action.ACCEPT;
        if (task.kind() == 0 || !Objects.equals(task.site(), station.siteId())) return Action.OTHER;
        if (task.complete() || station.scanIndex() < task.progress()) return Action.COMPLETE;
        if (station.scanIndex() != task.progress()) return Action.ORDER;
        if (!PatrolService.inScanRange(player, station.blockPosition())) return Action.RETURN;
        if (task.kind() == PatrolService.COLLECT) return Action.COLLECT;
        if (task.kind() == PatrolService.SURVEY) return Action.SURVEY;
        if (task.scanning()) return Action.SCANNING;
        return task.scanTicks() > 0 ? Action.RESUME : Action.SCAN;
    }
    public static PatrolStationEntity target(Player player) {
        if (!player.isAlive() || player.isSpectator()) return null;
        var start = player.getEyePosition();
        var end = start.add(player.getLookAngle().scale(REACH));
        var block = player.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double closest = start.distanceToSqr(block.getLocation());
        PatrolStationEntity result = null;
        for (var station : player.level().getEntitiesOfClass(PatrolStationEntity.class, new AABB(start, end).inflate(.2),
                e -> !e.isRemoved() && (e.kind() == 0 || player.getUUID().equals(e.ownerId())))) {
            var box = station.getBoundingBox().inflate(.1);
            var hit = box.contains(start) ? java.util.Optional.of(start) : box.clip(start, end);
            if (hit.isPresent() && start.distanceToSqr(hit.get()) < closest) {
                closest = start.distanceToSqr(hit.get()); result = station;
            }
        }
        return result;
    }
    private GhostInteraction() {}
}
