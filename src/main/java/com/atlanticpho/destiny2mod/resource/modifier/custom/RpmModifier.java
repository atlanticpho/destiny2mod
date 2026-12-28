package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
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
import java.util.Objects;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.RpmModifier 一致。
 */
public class RpmModifier implements IAttachmentModifier<Modifier, Integer> {
    public static final String ID = GunProperties.ROUNDS_PER_MINUTE.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Modifier> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        return new RpmJsonProperty(data.getRpm());
    }

    @Override
    public CacheValue<Integer> initCache(ItemStack gunItem, GunData gunData) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        int roundsPerMinute = gunData.getRoundsPerMinute(fireMode);
        return new CacheValue<>(roundsPerMinute);
    }

    @Override
    public void eval(List<Modifier> modifiers, CacheValue<Integer> cache) {
        double eval = AttachmentPropertyManager.eval(modifiers, (double) cache.getValue());
        cache.setValue(Math.clamp(Math.round(eval), 1, 1200));
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        IGun iGun = Objects.requireNonNull(IGun.getIGunOrNull(gunItem));
        FireMode fireMode = iGun.getFireMode(gunItem);
        int rpm = Math.clamp(gunData.getRoundsPerMinute(fireMode), 1, 1200);
        int rpmModifier = Math.clamp(cacheProperty.<Integer>getCache(ID),1,1200) - rpm;
        double rpmPercent = Math.min((double) rpm / 1200.0, 1.0);
        double rpmModifierPercent = Math.min((double) rpmModifier / 1200.0, 1.0);
        String titleKey = "gui.tacz.gun_refit.property_diagrams.rpm";
        String positivelyString = String.format("%drpm \u00a7a(+%d)", rpm, rpmModifier);
        String negativelyString = String.format("%drpm \u00a7c(%d)", rpm, rpmModifier);
        String defaultString = String.format("%drpm", rpm);
        boolean positivelyBetter = true;
        DiagramsData diagramsData = new DiagramsData(rpmPercent, rpmModifierPercent, (Number) rpmModifier, titleKey, positivelyString, negativelyString, defaultString, positivelyBetter);
        return Collections.singletonList(diagramsData);
    }

    @Override
    public int getDiagramsDataSize() {
        return 1;
    }

    /** 与 TACZ RpmModifier$RpmJsonProperty 一致。 */
    public static class RpmJsonProperty extends JsonProperty<Modifier> {
        public RpmJsonProperty(Modifier value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ RpmModifier$Data 一致。 */
    public static class Data {
        @SerializedName("rpm")
        private Modifier rpm;

        public Modifier getRpm() {
            return rpm;
        }
    }
}
