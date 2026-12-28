package com.atlanticpho.destiny2mod.entity.sync.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;

/** 与 TACZ com.tacz.guns.entity.sync.core.DataHolder 对齐同步接口。 */
public class DataHolder {
    public Map<SyncedDataKey<?, ?>, DataEntry<?, ?>> dataMap = new HashMap<>();
    private boolean dirty = false;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <E extends Entity, T> boolean set(E entity, SyncedDataKey<?, ?> key, T value) {
        DataEntry entry = this.dataMap.computeIfAbsent(key, DataEntry::new);
        if (!java.util.Objects.equals(entry.getValue(), value)) {
            boolean dirty = !entity.level().isClientSide && entry.getKey().syncMode() != SyncedDataKey.SyncMode.NONE;
            entry.setValue(value, dirty);
            this.dirty |= dirty;
            return true;
        }
        return false;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <E extends Entity, T> T get(SyncedDataKey<E, T> key) {
        return (T) this.dataMap.computeIfAbsent(key, DataEntry::new).getValue();
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void clean() {
        this.dirty = false;
        this.dataMap.forEach((key, entry) -> entry.clean());
    }

    public List<DataEntry<?, ?>> gatherDirty() {
        var entries = new ArrayList<DataEntry<?, ?>>();
        for (var entry : dataMap.values()) {
            if (entry.isDirty() && entry.getKey().syncMode() != SyncedDataKey.SyncMode.NONE) entries.add(entry);
        }
        return entries;
    }

    public List<DataEntry<?, ?>> gatherAll() {
        var entries = new ArrayList<DataEntry<?, ?>>();
        for (var entry : dataMap.values()) {
            if (entry.getKey().syncMode() != SyncedDataKey.SyncMode.NONE) entries.add(entry);
        }
        return entries;
    }
}
