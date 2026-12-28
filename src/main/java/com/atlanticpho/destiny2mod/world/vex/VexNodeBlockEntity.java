package com.atlanticpho.destiny2mod.world.vex;

import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

/** Shootable, one-block encounter objective. No ticker or neighbour/chunk traversal. */
public final class VexNodeBlockEntity extends VexDeviceBlockEntity {
    private VexState.Slot slot = VexState.Slot.SINGLE;
    private final AABB bounds;
    private boolean resolving;
    public VexNodeBlockEntity(BlockPos p, BlockState state) {
        super(VexDevices.NODE_TYPE.get(), p, state);
        this.bounds = new AABB(p);
    }
    public AABB renderBounds() { return bounds; }
    public int ordinal() { return slot.ordinal(); }
    public int groupSize() { return slot.size(); }

    /** Called once by the structure author for each M2 or M5 member. S3 uses SINGLE by default. */
    public void assignTrio(UUID encounter, int index) {
        VexState.Slot next = new VexState.Slot(java.util.Objects.requireNonNull(encounter), index);
        if (slot.equals(next)) return;
        if (slot.group() != null || resolving || isRemoved() || (level != null && level.isClientSide))
            throw new IllegalStateException("Trio assignment requires a fresh server-side node");
        slot = next;
        if (level instanceof ServerLevel server) {ledger(server);sync(server);}
        else setChanged();
    }

    private static Ledger ledger(ServerLevel level){return level.getDataStorage().computeIfAbsent(Ledger.FACTORY,"destiny2mod_vex_trios");}
    @Override public void onLoad(){
        super.onLoad();
        if(slot.group()!=null && level instanceof ServerLevel server) ledger(server);
    }

    /** Call from an authoritative player projectile or an already validated server hitscan. */
    public static boolean tryHit(ServerLevel server, BlockPos pos, Player shooter) {
        if (shooter.level() != server || shooter.isSpectator() || server.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null
            || !(server.getBlockEntity(pos) instanceof VexNodeBlockEntity node)
            || node.isRemoved() || node.resolving) return false;
        node.resolving = true;
        try {
            VexState.Slot target = node.slot;
            BooleanSupplier remove = () -> server.removeBlock(pos, false);
            VexState.Hit outcome = target.group() == null ? VexState.single(remove)
                    : ledger(server).hit(target, remove);
            if (outcome == VexState.Hit.COMPLETE)
                NeoForge.EVENT_BUS.post(new Cleared(server, pos.immutable(), shooter, target.group()));
            return outcome != VexState.Hit.REJECTED;
        } finally {
            node.resolving = false;
        }
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        slot = VexState.Slot.read(tag);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        slot.write(tag);
    }

    /** Notification only. Encounter code chooses the spawn pads and wave composition. */
    public static final class Cleared extends Event {
        public final ServerLevel level;
        public final BlockPos last;
        public final Player shooter;
        public final java.util.Optional<UUID> trio;
        private Cleared(ServerLevel level, BlockPos last, Player shooter, UUID group) {
            this.level = level;
            this.last = last;
            this.shooter = shooter;
            this.trio = java.util.Optional.ofNullable(group);
        }
    }
    private static final class Ledger extends SavedData {
        static final Factory<Ledger> FACTORY = new Factory<>(() -> new Ledger(new VexState()),
                (tag, lookup) -> new Ledger(VexState.read(tag)), null);
        private final VexState progress;
        Ledger(VexState progress) { this.progress = progress; }
        VexState.Hit hit(VexState.Slot target, BooleanSupplier remove) {
            VexState.Hit hit = progress.hit(target, remove);
            if (hit != VexState.Hit.REJECTED) setDirty();
            return hit;
        }
        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
            return progress.write(tag);
        }
    }
}
