package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.config.sync.SyncConfig;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.BulletData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExtraDamage;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunFireModeAdjustData;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.ArmorIgnoreModifier 一致。
 */
public class ArmorIgnoreModifier implements IAttachmentModifier<Modifier, Float> {
    public static final String ID = GunProperties.ARMOR_IGNORE.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new ArmorIgnoreJsonProperty(data.getArmorIgnore());
    }

    @Override
    public CacheValue<Float> initCache(ItemStack gunItem, GunData gunData) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        BulletData bulletData = gunData.getBulletData();
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        ExtraDamage extraDamage = bulletData.getExtraDamage();
        float armorIgnore = extraDamage != null ? extraDamage.getArmorIgnore() : 0.0f;
        armorIgnore += adjust != null ? adjust.getArmorIgnore() : 0.0f;
        armorIgnore = (float) (armorIgnore * SyncConfig.ARMOR_IGNORE_BASE_MULTIPLIER.get());
        return new CacheValue<>(armorIgnore);
    }

    @Override
    public void eval(List<Modifier> modifiedValues, CacheValue<Float> cache) {
        double eval = AttachmentPropertyManager.eval(modifiedValues, (double) cache.getValue());
        cache.setValue((float) eval);
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        BulletData bulletData = gunData.getBulletData();
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        ExtraDamage extraDamage = bulletData.getExtraDamage();
        float armorIgnore = extraDamage != null ? extraDamage.getArmorIgnore() : 0.0f;
        armorIgnore += adjust != null ? adjust.getArmorIgnore() : 0.0f;
        armorIgnore = (float) (armorIgnore * SyncConfig.ARMOR_IGNORE_BASE_MULTIPLIER.get());
        float armorIgnoreModifier = cacheProperty.<Float>getCache(ID) - armorIgnore;
        double positivePercentage = Mth.clamp(armorIgnore, 0.0f, 1.0f);
        double negativePercentage = Mth.clamp(armorIgnoreModifier, -1.0f, 1.0f);
        armorIgnore *= 100.0f;
        armorIgnoreModifier *= 100.0f;
        String titleKey = "gui.tacz.gun_refit.property_diagrams.armor_ignore";
        String positivelyString = String.format("%.1f%% \u00a7a(+%.1f%%)", armorIgnore, armorIgnoreModifier);
        String negativelyString = String.format("%.1f%% \u00a7c(%.1f%%)", armorIgnore, armorIgnoreModifier);
        String defaultString = String.format("%.1f%%", armorIgnore);
        boolean positivelyBetter = true;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, armorIgnoreModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ ArmorIgnoreModifier$ArmorIgnoreJsonProperty 一致。 */
    public static class ArmorIgnoreJsonProperty extends JsonProperty<Modifier> {
        public ArmorIgnoreJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ ArmorIgnoreModifier$Data 一致。 */
    public static class Data {
        @SerializedName("armor_ignore")
        private Modifier armorIgnore;

        public Modifier getArmorIgnore() {
            return this.armorIgnore;
        }
    }
}
