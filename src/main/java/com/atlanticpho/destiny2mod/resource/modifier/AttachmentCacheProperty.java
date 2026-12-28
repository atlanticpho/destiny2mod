package com.atlanticpho.destiny2mod.resource.modifier;

import com.atlanticpho.destiny2mod.api.GunProperty;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.util.AttachmentDataUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.resource.modifier.AttachmentCacheProperty 逐字一致（去 @ApiStatus）。 */
public class AttachmentCacheProperty {
    public static final AttachmentCacheProperty EMPTY = new AttachmentCacheProperty();
    private final Map<String, CacheValue<?>> cacheValues = Maps.newHashMap();

    public void eval(ItemStack gunItem, GunData gunData) {
        Map<String, IAttachmentModifier<?, ?>> modifiers = AttachmentPropertyManager.getModifiers();
        Map<String,List<Object>> changes = Maps.newHashMap();
        AttachmentDataUtils.getAllAttachmentData(gunItem, gunData, data -> data.getModifier().forEach((id, value) -> {
            if (modifiers.containsKey(id)) changes.computeIfAbsent(id, k -> Lists.newArrayList()).add(value.getValue());
        }));
        modifiers.forEach((id, modifier) ->
            cacheValues.put(id, ((IAttachmentModifier)modifier).evaluate(gunItem,gunData,changes.get(id))));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T> T getCache(String id) {
        return (T) ((CacheValue) this.cacheValues.get(id)).getValue();
    }

    public <T> T getCache(GunProperty<T> key) {
        return key.type().cast(this.cacheValues.get(key.name()).getValue());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T> void setCache(GunProperty<T> key, T value) {
        if (!key.type().isInstance(value)) {
            throw new IllegalArgumentException("Gun cache type mismatch, needs %s, found %s".formatted(key.type().getSimpleName(), value.getClass().getSimpleName()));
        }
        ((CacheValue) this.cacheValues.get(key.name())).setValue(value);
    }
}
