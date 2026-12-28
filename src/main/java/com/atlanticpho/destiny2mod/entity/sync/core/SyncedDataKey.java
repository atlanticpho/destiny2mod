package com.atlanticpho.destiny2mod.entity.sync.core;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.apache.commons.lang3.tuple.Pair;

/** 与 TACZ com.tacz.guns.entity.sync.core.SyncedDataKey 逐字一致。 */
public record SyncedDataKey<E extends Entity, T>(Pair<ResourceLocation, ResourceLocation> pairKey, ResourceLocation id, SyncedClassKey<E> classKey, IDataSerializer<T> serializer, Supplier<T> defaultValueSupplier, boolean save, boolean persistent, SyncMode syncMode) {
    public static <E extends Entity, T> Builder<E, T> builder(SyncedClassKey<E> entityClass, IDataSerializer<T> serializer) {
        return new Builder<>(entityClass, serializer);
    }

    public void setValue(E entity, T value) {
        SyncedEntityData.instance().set(entity, this, value);
    }

    public T getValue(E entity) {
        return SyncedEntityData.instance().get(entity, this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        SyncedDataKey<?, ?> that = (SyncedDataKey<?, ?>) o;
        return Objects.equals(this.pairKey, that.pairKey);
    }

    @Override
    public int hashCode() {
        return this.pairKey.hashCode();
    }

    public enum SyncMode {
        NONE,
        TRACKING_ONLY,
        ALL
    }

    public static class Builder<E extends Entity, T> {
        private final SyncedClassKey<E> entityClass;
        private final IDataSerializer<T> serializer;
        private ResourceLocation id;
        private Supplier<T> defaultValueSupplier;
        private boolean save = false;
        private boolean persistent = false;
        private SyncMode syncMode = SyncMode.TRACKING_ONLY;

        Builder(SyncedClassKey<E> entityClass, IDataSerializer<T> serializer) {
            this.entityClass = entityClass;
            this.serializer = serializer;
        }

        public Builder<E, T> id(ResourceLocation id) {
            this.id = id;
            return this;
        }

        public Builder<E, T> defaultValueSupplier(Supplier<T> defaultValueSupplier) {
            this.defaultValueSupplier = defaultValueSupplier;
            return this;
        }

        public Builder<E, T> save() {
            this.save = true;
            return this;
        }

        public Builder<E, T> persistent() {
            this.persistent = true;
            return this;
        }

        public Builder<E, T> syncMode(SyncMode syncMode) {
            this.syncMode = syncMode;
            return this;
        }

        public SyncedDataKey<E, T> build() {
            Pair<ResourceLocation, ResourceLocation> pairKey = Pair.of(this.id, this.entityClass.id());
            return new SyncedDataKey<>(pairKey, this.id, this.entityClass, Objects.requireNonNull(this.serializer), Objects.requireNonNull(this.defaultValueSupplier), this.save, this.persistent, this.syncMode);
        }
    }
}
