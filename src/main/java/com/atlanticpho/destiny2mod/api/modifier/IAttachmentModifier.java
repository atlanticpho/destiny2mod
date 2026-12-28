package com.atlanticpho.destiny2mod.api.modifier;

import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.api.modifier.IAttachmentModifier 逐字一致（去 @OnlyIn）。 */
public interface IAttachmentModifier<T, K> {
    String getId();

    default String getOptionalFields() {
        return "";
    }

    JsonProperty<T> readJson(String json);

    CacheValue<K> initCache(ItemStack gunItem, GunData gunData);

    void eval(List<T> modifiers, CacheValue<K> cache);

    /** Build the final instance value directly when a modifier can combine both steps. */
    default CacheValue<K> evaluate(ItemStack gunItem,GunData gunData,List<T> values) {
        var value=initCache(gunItem,gunData);
        if(values!=null)eval(values,value);
        return value;
    }

    default List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        return Collections.emptyList();
    }

    default int getDiagramsDataSize() {
        return 0;
    }

    /** 与 TACZ IAttachmentModifier$DiagramsData 逐字一致。 */
    record DiagramsData(double defaultPercent, double modifierPercent, Number modifier, String titleKey,
                        String positivelyString, String negativeString, String defaultString, boolean positivelyBetter) {
    }
}
