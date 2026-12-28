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
 * 与 TACZ com.tacz.guns.resource.modifier.custom.PierceModifier 一致。
 */
public class PierceModifier implements IAttachmentModifier<Modifier, Integer> {
    public static final String ID = GunProperties.PIERCE.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new DamageJsonProperty(data.getPierce());
    }

    @Override
    public CacheValue<Integer> initCache(ItemStack gunItem, GunData gunData) {
        int pierce = gunData.getBulletData().getPierce();
        return new CacheValue<>(pierce);
    }

    @Override
    public void eval(List<Modifier> modifiedValues, CacheValue<Integer> cache) {
        double eval = AttachmentPropertyManager.eval(modifiedValues, (double) cache.getValue());
        cache.setValue(Math.round((float) eval));
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        int pierce = gunData.getBulletData().getPierce();
        int pierceModifier = cacheProperty.<Integer>getCache(ID) - pierce;
        double positivePercentage = Math.min((double) pierce / 10.0d, 1.0d);
        double negativePercentage = Math.min((double) pierceModifier / 10.0d, 1.0d);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.pierce";
        String positivelyString = String.format("%d \u00a7a(+%d)", pierce, pierceModifier);
        String negativelyString = String.format("%d \u00a7c(%d)", pierce, pierceModifier);
        String defaultString = String.format("%d", pierce);
        boolean positivelyBetter = true;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, pierceModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ PierceModifier$DamageJsonProperty 一致。 */
    public static class DamageJsonProperty extends JsonProperty<Modifier> {
        public DamageJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ PierceModifier$Data 一致。 */
    public static class Data {
        @SerializedName("pierce")
        private Modifier pierce;

        public Modifier getPierce() {
            return this.pierce;
        }
    }
}
