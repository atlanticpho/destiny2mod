package com.atlanticpho.destiny2mod.world.vex;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** A single solid pedestal. Its projected column has no secondary blocks or hitboxes. */
public final class VexConfluxBlockEntity extends VexDeviceBlockEntity {
    private int charge;
    private final AABB bounds;
    public AABB renderBounds() { return bounds; }
    public VexConfluxBlockEntity(BlockPos p, BlockState state) {
        super(VexDevices.CONFLUX_TYPE.get(), p, state);
        this.bounds = new AABB(-0.6, 0, -0.6, 1.6, 5.65, 1.6).move(p);
    }
    public int charge() { return charge; }
    public boolean charged() { return charge == 100; }
    public boolean setCharge(int percent) {
        if (!(level instanceof ServerLevel server) || isRemoved()) return false;
        int next = VexState.clamp(percent);
        if (next == charge) return false;
        charge = next;
        sync(server);
        return true;
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        charge = VexState.readCharge(tag);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        VexState.writeCharge(tag, charge);
    }
}
