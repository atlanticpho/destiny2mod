package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.config.common.GunConfig;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.common.collect.Lists;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.google.gson.annotations.SerializedName;
import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.SilenceModifier 一致。
 */
public class SilenceModifier implements IAttachmentModifier<Pair<Modifier, Boolean>, Pair<Integer, Boolean>> {
    public static final String ID = GunProperties.SILENCE.name();


    @Override
    public String getId() {
        return ID;
    }

    @Override
    public JsonProperty<Pair<Modifier, Boolean>> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        Silence silence = data.getSilence();
        if (silence == null) {
            return new SilenceJsonProperty(Pair.of(new Modifier(), false));
        }
        Modifier distance = silence.getDistance();
        if (distance == null) {
            distance = new Modifier();
            distance.setAddend(silence.getDistanceAddend());
        }
        return new SilenceJsonProperty(Pair.of(distance, silence.isUseSilenceSound()));
    }

    @Override
    public CacheValue<Pair<Integer, Boolean>> initCache(ItemStack gunItem, GunData gunData) {
        int defaultDistance = GunConfig.DEFAULT_GUN_FIRE_SOUND_DISTANCE.get();
        return new CacheValue<>(Pair.of(defaultDistance, false));
    }

    @Override
    public void eval(List<Pair<Modifier, Boolean>> modifiedValues, CacheValue<Pair<Integer, Boolean>> cache) {
        ArrayList<Modifier> distanceModifiers = Lists.newArrayList();
        ArrayList<Boolean> useSilenceSoundModifiers = Lists.newArrayList();
        modifiedValues.forEach(v -> {
            distanceModifiers.add(v.left());
            useSilenceSoundModifiers.add(v.right());
        });
        Pair<Integer, Boolean> cacheValue = cache.getValue();
        double evalDistance = AttachmentPropertyManager.eval(distanceModifiers, (double) cacheValue.left().intValue());
        boolean useSilenceSound = AttachmentPropertyManager.eval(useSilenceSoundModifiers, cacheValue.right());
        cache.setValue(Pair.of((int) Math.round(evalDistance), useSilenceSound));
    }

    /** 与 TACZ SilenceModifier$SilenceJsonProperty 一致。 */
    public static class SilenceJsonProperty extends JsonProperty<Pair<Modifier, Boolean>> {
        public SilenceJsonProperty(Pair<Modifier, Boolean> value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ SilenceModifier$Data 一致。 */
    public static class Data {
        @SerializedName("silence")
        private Silence silence;

        public Silence getSilence() {
            return silence;
        }
    }

    /** 与 TACZ SilenceModifier$Silence 一致。 */
    public static class Silence {
        @SerializedName("distance")
        private Modifier distance;
        @SerializedName("distance_addend")
        private double distanceAddend;
        @SerializedName("use_silence_sound")
        private boolean useSilenceSound;

        public Modifier getDistance() {
            return distance;
        }

        public double getDistanceAddend() {
            return distanceAddend;
        }

        public boolean isUseSilenceSound() {
            return useSilenceSound;
        }
    }
}
