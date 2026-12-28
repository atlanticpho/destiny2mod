package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.AdsModifier 一致。
 */
public class AdsModifier implements IAttachmentModifier<Modifier, Float> {
    public static final String ID = GunProperties.ADS_TIME.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getOptionalFields() {
        return "ads_addend";
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        Modifier ads = data.getAds();
        if (ads == null) {
            ads = new Modifier();
            ads.setAddend(data.getAdsAddendTime());
        }
        return new AdsJsonProperty(ads);
    }

    @Override
    public CacheValue<Float> initCache(ItemStack gunItem, GunData gunData) {
        return new CacheValue<>(gunData.getAimTime());
    }

    @Override
    public void eval(List<Modifier> modifiers, CacheValue<Float> cache) {
        double eval = AttachmentPropertyManager.eval(modifiers, (double) cache.getValue());
        cache.setValue((float) eval);
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        float ads = gunData.getAimTime();
        float adsModifier = cacheProperty.<Float>getCache(ID) - ads;
        String titleKey = "gui.tacz.gun_refit.property_diagrams.ads";
        String positivelyString = String.format("%.2fs \u00a7c(+%.2f)", ads, adsModifier);
        String negativelyString = String.format("%.2fs \u00a7a(%.2f)", ads, adsModifier);
        String defaultString = String.format("%.2fs", ads);
        boolean positivelyBetter = false;
        DiagramsData diagramsData = new DiagramsData((double) ads, (double) adsModifier, (Number) adsModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter);
        return Collections.singletonList(diagramsData);
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ AdsModifier$AdsJsonProperty 一致。 */
    public static class AdsJsonProperty extends JsonProperty<Modifier> {
        public AdsJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ AdsModifier$Data 一致。 */
    public static class Data {
        @SerializedName("ads")
        private Modifier ads;
        @SerializedName("ads_addend")
        private float adsAddendTime;

        public Modifier getAds() {
            return this.ads;
        }

        public float getAdsAddendTime() {
            return this.adsAddendTime;
        }
    }
}
