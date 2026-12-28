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
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExtraDamage.DistanceDamagePair;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunFireModeAdjustData;
import com.google.common.collect.Lists;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.google.gson.annotations.SerializedName;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.DamageModifier 一致。
 */
public class DamageModifier implements IAttachmentModifier<Modifier, LinkedList<DistanceDamagePair>> {
    public static final String ID = GunProperties.DAMAGE.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new DamageJsonProperty(data.getDamage());
    }

    @Override
    public CacheValue<LinkedList<DistanceDamagePair>> initCache(ItemStack gunItem, GunData gunData) {
        return evaluate(gunItem,gunData,null);
    }

    @Override
    public CacheValue<LinkedList<DistanceDamagePair>> evaluate(ItemStack gunItem,GunData gunData,List<Modifier> values) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        BulletData bulletData = gunData.getBulletData();
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        float damageAmount = bulletData.getDamageAmount();
        ExtraDamage extraDamage = bulletData.getExtraDamage();
        float adjustDamage = adjust != null ? adjust.getDamageAmount() : 0.0f;
        LinkedList<DistanceDamagePair> damagePair = Lists.newLinkedList();
        var adjustments = extraDamage == null ? null : extraDamage.getDamageAdjust();
        double scale = SyncConfig.DAMAGE_BASE_MULTIPLIER.get();
        if (adjustments != null) {
            for (DistanceDamagePair pair : adjustments) {
                damagePair.add(adjusted(pair.getDistance(), (float) ((pair.getDamage() + adjustDamage) * scale), values));
            }
        } else {
            damagePair.add(adjusted(Float.MAX_VALUE, (float) ((damageAmount + adjustDamage) * scale), values));
        }
        return new CacheValue<>(damagePair);
    }

    private static DistanceDamagePair adjusted(float distance,float base,List<Modifier> values) {
        return new DistanceDamagePair(distance,values==null?base:(float)AttachmentPropertyManager.eval(values,base));
    }

    @Override
    public void eval(List<Modifier> modifiedValues, CacheValue<LinkedList<DistanceDamagePair>> cache) {
        cache.getValue().replaceAll(pair -> new DistanceDamagePair(pair.getDistance(),
                (float) AttachmentPropertyManager.eval(modifiedValues, pair.getDamage())));
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        LinkedList<DistanceDamagePair> damagePairs = cacheProperty.getCache(ID);
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        BulletData bulletData = gunData.getBulletData();
        GunFireModeAdjustData adjust = gunData.getFireModeAdjustData(fireMode);
        float damageAmount = bulletData.getDamageAmount();
        ExtraDamage extraDamage = bulletData.getExtraDamage();
        float adjustDamage = adjust != null ? adjust.getDamageAmount() : 0.0f;
        if (extraDamage != null && extraDamage.getDamageAdjust() != null) {
            adjustDamage += extraDamage.getDamageAdjust().get(0).getDamage();
        } else {
            adjustDamage += damageAmount;
        }
        adjustDamage = (float) (adjustDamage * SyncConfig.DAMAGE_BASE_MULTIPLIER.get());
        float damageModifier = damagePairs.get(0).getDamage() - adjustDamage;
        double positivePercentage = Math.min(adjustDamage / 100.0d, 1.0d);
        double negativePercentage = Math.min(damageModifier / 100.0d, 1.0d);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.damage";
        String positivelyString = String.format("%.2f \u00a7a(+%.2f)", adjustDamage, damageModifier);
        String negativelyString = String.format("%.2f \u00a7c(%.2f)", adjustDamage, damageModifier);
        String defaultString = String.format("%.2f", adjustDamage);
        boolean positivelyBetter = true;
        return Collections.singletonList(new DiagramsData(positivePercentage, negativePercentage, damageModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter));
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ DamageModifier$DamageJsonProperty 一致。 */
    public static class DamageJsonProperty extends JsonProperty<Modifier> {
        public DamageJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ DamageModifier$Data 一致。 */
    public static class Data {
        @SerializedName("damage")
        private Modifier damage;

        public Modifier getDamage() {
            return this.damage;
        }
    }
}
