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
 * 与 TACZ com.tacz.guns.resource.modifier.custom.AmmoSpeedModifier 一致。
 */
public class AmmoSpeedModifier implements IAttachmentModifier<Modifier, Float> {
    public static final String ID = GunProperties.AMMO_SPEED.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new BulletSpeedJsonProperty(data.getAmmoSpeed());
    }

    @Override
    public CacheValue<Float> initCache(ItemStack gunItem, GunData gunData) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        BulletData bulletData = gunData.getBulletData();
        float speed = bulletData.getSpeed();
        speed += adjust != null ? adjust.getSpeed() : 0.0f;
        return new CacheValue<>(speed);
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
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        BulletData bulletData = gunData.getBulletData();
        float speed = bulletData.getSpeed();
        speed += adjust != null ? adjust.getSpeed() : 0.0f;
        float speedModifier = cacheProperty.<Float>getCache(ID) - speed;
        double positivePercentage = Math.min((double) speed / 600.0d, 1.0d);
        double negativePercentage = Math.min((double) speedModifier / 600.0d, 1.0d);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.ammo_speed";
        String positivelyString = String.format("%dm/s \u00a7a(+%d)", Math.round(speed), Math.round(speedModifier));
        String negativelyString = String.format("%dm/s \u00a7c(%d)", Math.round(speed), Math.round(speedModifier));
        String defaultString = String.format("%dm/s", Math.round(speed));
        boolean positivelyBetter = true;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, speedModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ AmmoSpeedModifier$BulletSpeedJsonProperty 一致。 */
    public static class BulletSpeedJsonProperty extends JsonProperty<Modifier> {
        public BulletSpeedJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ AmmoSpeedModifier$Data 一致。 */
    public static class Data {
        @SerializedName("ammo_speed")
        private Modifier ammoSpeed;

        public Modifier getAmmoSpeed() {
            return this.ammoSpeed;
        }
    }
}
