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
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.BulletData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunFireModeAdjustData;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.KnockbackModifier 一致。
 */
public class KnockbackModifier implements IAttachmentModifier<Modifier, Float> {
    public static final String ID = GunProperties.KNOCKBACK.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new KnockbackJsonProperty(data.getKnockback());
    }

    @Override
    public CacheValue<Float> initCache(ItemStack gunItem, GunData gunData) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        BulletData bulletData = gunData.getBulletData();
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        float knockback = bulletData.getKnockback();
        knockback = adjust != null ? knockback + adjust.getKnockback() : knockback;
        return new CacheValue<>(knockback);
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
        float knockback = bulletData.getKnockback();
        knockback = adjust != null ? knockback + adjust.getKnockback() : knockback;
        float knockbackModifier = cacheProperty.<Float>getCache(ID) - knockback;
        double positivePercentage = Mth.clamp(knockback, 0.0f, 1.0f);
        double negativePercentage = Mth.clamp(knockbackModifier, -1.0f, 1.0f);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.knockback";
        String positivelyString = String.format("%.2f \u00a7a(+%.2f)", knockback, knockbackModifier);
        String negativelyString = String.format("%.2f \u00a7c(%.2f)", knockback, knockbackModifier);
        String defaultString = String.format("%.2f", knockback);
        boolean positivelyBetter = true;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, knockbackModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ KnockbackModifier$KnockbackJsonProperty 一致。 */
    public static class KnockbackJsonProperty extends JsonProperty<Modifier> {
        public KnockbackJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ KnockbackModifier$Data 一致。 */
    public static class Data {
        @SerializedName("knockback")
        private Modifier knockback;

        public Modifier getKnockback() {
            return this.knockback;
        }
    }
}
