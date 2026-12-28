package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.WeightModifier 一致。
 */
public class WeightModifier implements IAttachmentModifier<Modifier, Float> {
    public static final String ID = GunProperties.WEIGHT.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getOptionalFields() {
        return "weight";
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        Modifier weight = data.getWeightModifier();
        if (weight == null) {
            weight = new Modifier();
            weight.setAddend(data.getWeightAddend());
        }
        return new WeightJsonProperty(weight);
    }

    @Override
    public CacheValue<Float> initCache(ItemStack gunItem, GunData gunData) {
        return new CacheValue<>(gunData.getWeight());
    }

    @Override
    public void eval(List<Modifier> modifiers, CacheValue<Float> cache) {
        double eval = AttachmentPropertyManager.eval(modifiers, (double) cache.getValue());
        cache.setValue((float) eval);
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        float weight = gunData.getWeight();
        float weightModifier = cacheProperty.<Float>getCache(ID) - weight;
        double positivePercentage = Math.min(weight / 20.0d, 1.0d);
        double negativePercentage = Math.min(weightModifier / 20.0d, 1.0d);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.weight";
        String positivelyString = String.format("%.2fkg \u00a7c(+%.2f)", weight, weightModifier);
        String negativelyString = String.format("%.2fkg \u00a7a(%.2f)", weight, weightModifier);
        String defaultString = String.format("%.2fkg", weight);
        boolean positivelyBetter = false;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, weightModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ WeightModifier$WeightJsonProperty 一致。 */
    public static class WeightJsonProperty extends JsonProperty<Modifier> {
        public WeightJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ WeightModifier$Data 一致。 */
    public static class Data {
        @SerializedName("weight")
        private Modifier weightModifier;
        @SerializedName("weight_addend")
        private float weightAddend;

        public Modifier getWeightModifier() {
            return this.weightModifier;
        }

        public float getWeightAddend() {
            return this.weightAddend;
        }
    }
}
