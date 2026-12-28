package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunFireModeAdjustData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.InaccuracyType;
import com.google.common.collect.Maps;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.InaccuracyModifier 一致。
 */
public class InaccuracyModifier implements IAttachmentModifier<Map<InaccuracyType, Modifier>, Map<InaccuracyType, Float>> {
    public static final String ID = GunProperties.INACCURACY.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getOptionalFields() {
        return "inaccuracy_addend";
    }

    @Override
    public JsonProperty<Map<InaccuracyType, Modifier>> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        Modifier modifier = data.getInaccuracy();
        if (modifier == null) {
            modifier = new Modifier();
            modifier.setAddend((double) data.getInaccuracyAddendTime());
        }
        Map<InaccuracyType, Modifier> map = Maps.newHashMap();
        for (InaccuracyType type : InaccuracyType.values()) {
            if (!type.isAim()) {
                map.put(type, modifier);
            }
        }
        return new InaccuracyJsonProperty(map);
    }

    @Override
    public CacheValue<Map<InaccuracyType, Float>> initCache(ItemStack gunItem, GunData gunData) {
        Map<InaccuracyType, Float> map = new java.util.EnumMap<>(InaccuracyType.class);
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        var adjust = gunData.getFireModeAdjustData(iGun.getFireMode(gunItem));
        float addend = adjust == null ? 0 : adjust.getOtherInaccuracy();
        for (var type : gunData.getInaccuracy().keySet()) {
            if (!type.isAim()) map.put(type,gunData.getInaccuracy(type,addend));
        }
        return new CacheValue<>(map);
    }

    @Override
    public void eval(List<Map<InaccuracyType, Modifier>> modifiedValues, CacheValue<Map<InaccuracyType, Float>> cache) {
        var modifiers = new java.util.ArrayList<Modifier>(modifiedValues.size());
        for (var entry : cache.getValue().entrySet()) {
            modifiers.clear();
            for (var changes : modifiedValues) {
                var change = changes.get(entry.getKey());
                if (change != null) modifiers.add(change);
            }
            if (!modifiers.isEmpty()) entry.setValue((float)AttachmentPropertyManager.eval(modifiers,entry.getValue().doubleValue()));
        }
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        InaccuracyType type = InaccuracyType.STAND;
        float addend = adjust != null ? adjust.getOtherInaccuracy() : 0.0f;
        float defaultInaccuracy = gunData.getInaccuracy(type, addend);
        float inaccuracyModifier = cacheProperty.<Map<InaccuracyType, Float>>getCache(ID).get(type) - defaultInaccuracy;
        double positivePercentage = Mth.clamp(defaultInaccuracy / 10.0d, 0.0d, 1.0d);
        double negativePercentage = Mth.clamp(inaccuracyModifier / 10.0d, -1.0d, 1.0d);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.inaccuracy";
        String positivelyString = String.format("%.3f \u00a7c(+%.3f)", defaultInaccuracy, inaccuracyModifier);
        String negativelyString = String.format("%.3f \u00a7a(%.3f)", defaultInaccuracy, inaccuracyModifier);
        String defaultString = String.format("%.3f", defaultInaccuracy);
        boolean positivelyBetter = false;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, inaccuracyModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ InaccuracyModifier$InaccuracyJsonProperty 一致。 */
    public static class InaccuracyJsonProperty extends JsonProperty<Map<InaccuracyType, Modifier>> {
        public InaccuracyJsonProperty(Map<InaccuracyType, Modifier> value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ InaccuracyModifier$Data 一致。 */
    public static class Data {
        @SerializedName("inaccuracy")
        private Modifier inaccuracy;
        @SerializedName("inaccuracy_addend")
        private float inaccuracyAddendTime;

        public Modifier getInaccuracy() {
            return this.inaccuracy;
        }

        public float getInaccuracyAddendTime() {
            return this.inaccuracyAddendTime;
        }
    }
}
