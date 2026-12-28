package com.atlanticpho.destiny2mod.world.vex;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** A trio has one UUID, assigned once before the encounter starts. A single has no UUID. */
final class VexState {
    static int clamp(int v) { return Math.clamp(v, 0, 100); }
    static int readCharge(CompoundTag tag) { return clamp(tag.getInt("Charge")); }
    static void writeCharge(CompoundTag tag, int value) { tag.putInt("Charge", value); }
    record Slot(UUID group, int ordinal) {
        static final Slot SINGLE = new Slot(null, 0);
        Slot {
            if (ordinal < 0 || ordinal >= (group == null ? 1 : 3)) throw new IllegalArgumentException("slot");
        }
        int size() { return group == null ? 1 : 3; }
        void write(CompoundTag tag) {
            if (group != null) {
                tag.putUUID("Trio", group);
                tag.putInt("Slot", ordinal);
            }
        }
        static Slot read(CompoundTag tag) {
            if (!tag.contains("Trio")) return SINGLE;
            if (!tag.hasUUID("Trio") || !tag.contains("Slot", Tag.TAG_INT))
                throw new IllegalArgumentException("Incomplete VEX trio");
            return new Slot(tag.getUUID("Trio"), tag.getInt("Slot"));
        }
    }
    enum Hit { REJECTED, PARTIAL, COMPLETE }

    // World state contains only partly cleared trios. The removed block is the single-use token.
    private final Map<UUID, Integer> incomplete = new HashMap<>();
    int activeGroups() { return incomplete.size(); }
    static Hit single(BooleanSupplier remove) {
        return remove.getAsBoolean() ? Hit.COMPLETE : Hit.REJECTED;
    }
    Hit hit(Slot slot, BooleanSupplier remove) {
        UUID key = slot.group();
        if (key == null) return single(remove);
        int bit = 1 << slot.ordinal();
        if ((incomplete.getOrDefault(key, 0) & bit) != 0 || !remove.getAsBoolean()) return Hit.REJECTED;
        int next = incomplete.getOrDefault(key, 0) | bit;
        if (next == 7) {
            incomplete.remove(key);
            return Hit.COMPLETE;
        }
        incomplete.put(key, next);
        return Hit.PARTIAL;
    }
    CompoundTag write(CompoundTag root) {
        ListTag list = new ListTag();
        incomplete.forEach((key, bits) -> {
            CompoundTag row = new CompoundTag();
            row.putUUID("Group", key);
            row.putInt("Mask", bits);
            list.add(row);
        });
        root.put("Incomplete", list);
        return root;
    }
    static VexState read(CompoundTag root) {
        VexState restored = new VexState();
        ListTag list = root.getList("Incomplete", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); ++i) {
            CompoundTag row = list.getCompound(i);
            int mask = row.getInt("Mask");
            if (mask < 1 || mask >= 7 || !row.hasUUID("Group")
                    || restored.incomplete.putIfAbsent(row.getUUID("Group"), mask) != null)
                throw new IllegalArgumentException("Invalid or duplicate VEX progress entry");
        }
        return restored;
    }
}
