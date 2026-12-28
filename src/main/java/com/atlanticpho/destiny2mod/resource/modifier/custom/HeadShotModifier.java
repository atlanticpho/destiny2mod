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
 * 与 TACZ com.tacz.guns.resource.modifier.custom.HeadShotModifier 一致。
 */
public class HeadShotModifier implements IAttachmentModifier<Modifier, Float> {
    public static final String ID = GunProperties.HEADSHOT_MULTIPLIER.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new HeadShotJsonProperty(data.getHeadShot());
    }

    @Override
    public CacheValue<Float> initCache(ItemStack gunItem, GunData gunData) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        BulletData bulletData = gunData.getBulletData();
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        ExtraDamage extraDamage = bulletData.getExtraDamage();
        float headShotMultiplier = extraDamage != null ? extraDamage.getHeadShotMultiplier() : 0.0f;
        headShotMultiplier += adjust != null ? adjust.getHeadShotMultiplier() : 0.0f;
        headShotMultiplier = (float) (headShotMultiplier * SyncConfig.HEAD_SHOT_BASE_MULTIPLIER.get());
        return new CacheValue<>(headShotMultiplier);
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
        float headShotMultiplier = extraDamage != null ? extraDamage.getHeadShotMultiplier() : 0.0f;
        headShotMultiplier += adjust != null ? adjust.getHeadShotMultiplier() : 0.0f;
        headShotMultiplier = (float) (headShotMultiplier * SyncConfig.HEAD_SHOT_BASE_MULTIPLIER.get());
        float headShotModifier = cacheProperty.<Float>getCache(ID) - headShotMultiplier;
        double positivePercentage = Mth.clamp(headShotMultiplier / 10.0d, 0.0d, 1.0d);
        double negativePercentage = Mth.clamp(headShotModifier / 10.0d, -1.0d, 1.0d);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.head_shot";
        String positivelyString = String.format("x%.1f \u00a7a(+%.1f)", headShotMultiplier, headShotModifier);
        String negativelyString = String.format("x%.1f \u00a7c(%.1f)", headShotMultiplier, headShotModifier);
        String defaultString = String.format("x%.1f", headShotMultiplier);
        boolean positivelyBetter = true;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, headShotModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ HeadShotModifier$HeadShotJsonProperty 一致。 */
    public static class HeadShotJsonProperty extends JsonProperty<Modifier> {
        public HeadShotJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ HeadShotModifier$Data 一致。 */
    public static class Data {
        @SerializedName("head_shot")
        private Modifier headShot;

        public Modifier getHeadShot() {
            return this.headShot;
        }
    }
}
