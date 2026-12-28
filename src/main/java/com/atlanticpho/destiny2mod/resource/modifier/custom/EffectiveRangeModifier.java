package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExtraDamage;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.EffectiveRangeModifier 一致。
 */
public class EffectiveRangeModifier implements IAttachmentModifier<Modifier, Float> {
    public static final String ID = GunProperties.EFFECTIVE_RANGE.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new EffectiveRangeJsonProperty(data.getEffectiveRange());
    }

    @Override
    public CacheValue<Float> initCache(ItemStack gunItem, GunData gunData) {
        LinkedList<ExtraDamage.DistanceDamagePair> damageAdjust = null;
        if (gunData.getBulletData().getExtraDamage() != null) {
            damageAdjust = gunData.getBulletData().getExtraDamage().getDamageAdjust();
        }
        float distance;
        if (damageAdjust != null) {
            distance = damageAdjust.get(0).getDistance();
        } else {
            distance = Float.MAX_VALUE;
        }
        return new CacheValue<>(distance);
    }

    @Override
    public void eval(List<Modifier> modifiedValues, CacheValue<Float> cache) {
        if (cache.getValue() == Float.MAX_VALUE) return;
        double eval = AttachmentPropertyManager.eval(modifiedValues, (double) cache.getValue());
        cache.setValue((float) eval);
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        float effectiveRange = cacheProperty.<Float>getCache(ID);
        LinkedList<ExtraDamage.DistanceDamagePair> damageAdjust = null;
        if (gunData.getBulletData().getExtraDamage() != null) {
            damageAdjust = gunData.getBulletData().getExtraDamage().getDamageAdjust();
        }
        float defaultRange;
        if (damageAdjust != null) {
            defaultRange = damageAdjust.get(0).getDistance();
        } else {
            return Collections.emptyList();
        }
        float effectiveRangeModifier = effectiveRange - defaultRange;
        double positivePercentage = Math.min((double) defaultRange / 100.0d, 1.0d);
        double negativePercentage = Math.min((double) effectiveRangeModifier / 100.0d, 1.0d);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.effective_range";
        String positivelyString = String.format("%.1fm \u00a7a(+%.1f)", defaultRange, effectiveRangeModifier);
        String negativelyString = String.format("%.1fm \u00a7c(%.1f)", defaultRange, effectiveRangeModifier);
        String defaultString = String.format("%.1fm", defaultRange);
        boolean positivelyBetter = true;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, effectiveRangeModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ EffectiveRangeModifier$EffectiveRangeJsonProperty 一致。 */
    public static class EffectiveRangeJsonProperty extends JsonProperty<Modifier> {
        public EffectiveRangeJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ EffectiveRangeModifier$Data 一致。 */
    public static class Data {
        @SerializedName("effective_range")
        private Modifier effectiveRange;

        public Modifier getEffectiveRange() {
            return this.effectiveRange;
        }
    }
}
