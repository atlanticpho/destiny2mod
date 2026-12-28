package com.atlanticpho.destiny2mod.resource.modifier.custom;

import com.atlanticpho.destiny2mod.api.GunProperties;
import com.atlanticpho.destiny2mod.api.modifier.CacheValue;
import com.atlanticpho.destiny2mod.api.modifier.IAttachmentModifier;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.api.modifier.ParameterizedCachePair;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentCacheProperty;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.Modifier;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunRecoil;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunRecoilKeyFrame;
import com.google.common.collect.Lists;
import com.google.gson.annotations.SerializedName;
import it.unimi.dsi.fastutil.Pair;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.resource.modifier.custom.RecoilModifier 一致。
 */
public class RecoilModifier implements IAttachmentModifier<Pair<Modifier, Modifier>, ParameterizedCachePair<Float, Float>> {
    public static final String ID = GunProperties.RECOIL.name();

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getOptionalFields() {
        return "recoil_modifier";
    }

    @Override
    public JsonProperty<Pair<Modifier, Modifier>> readJson(String json) {
        Data data = CommonAssetsManager.GSON.fromJson(json, Data.class);
        NewRecoilData newRecoilData = data.newRecoilData;
        OldRecoilData oldRecoilData = data.oldRecoilData;
        if (newRecoilData == null && oldRecoilData != null) {
            Modifier pitch = new Modifier();
            Modifier yaw = new Modifier();
            pitch.setPercent((double) oldRecoilData.getPitch());
            yaw.setPercent((double) oldRecoilData.getYaw());
            return new RecoilJsonProperty(Pair.of(pitch, yaw));
        }
        return new RecoilJsonProperty(Pair.of(newRecoilData.getPitch(), newRecoilData.getYaw()));
    }

    @Override
    public CacheValue<ParameterizedCachePair<Float, Float>> initCache(ItemStack gunItem, GunData gunData) {
        GunRecoil recoil = gunData.getRecoil();
        if (recoil == null) {
            return new CacheValue<>(ParameterizedCachePair.of(0.0f, 0.0f));
        }
        float pitch = getMaxInGunRecoilKeyFrame(recoil.getPitch());
        float yaw = getMaxInGunRecoilKeyFrame(recoil.getYaw());
        return new CacheValue<>(ParameterizedCachePair.of(pitch, yaw));
    }

    @Override
    public void eval(List<Pair<Modifier, Modifier>> modifiedValues, CacheValue<ParameterizedCachePair<Float, Float>> cache) {
        List<Modifier> modifiersLeft = Lists.newArrayList();
        List<Modifier> modifiersRight = Lists.newArrayList();
        for (Pair<Modifier, Modifier> value : modifiedValues) {
            modifiersRight.add(value.left());
            modifiersLeft.add(value.right());
        }
        cache.setValue(ParameterizedCachePair.of(modifiersRight, modifiersLeft, cache.getValue().left().getDefaultValue(), cache.getValue().right().getDefaultValue()));
    }

    @Override
    public List<DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
        ParameterizedCachePair<Float, Float> cache = cacheProperty.getCache(ID);
        GunRecoil recoil = gunData.getRecoil();
        double pitch = cache.left().getDefaultValue();
        double pitchModifier = cache.left().eval(getMaxInGunRecoilKeyFrame(recoil.getPitch())) - pitch;
        double positivePercentage = Math.min(pitch / 5.0d, 1.0d);
        double negativePercentage = Math.min(pitchModifier / 5.0d, 1.0d);
        String pitchTitle = "gui.tacz.gun_refit.property_diagrams.pitch";
        String pitchPositively = String.format("%.2f \u00a7c(+%.2f)", pitch, pitchModifier);
        String pitchNegatively = String.format("%.2f \u00a7a(%.2f)", pitch, pitchModifier);
        String pitchDefault = String.format("%.2f", pitch);
        double yaw = cache.right().getDefaultValue();
        double yawModifier = cache.right().eval(getMaxInGunRecoilKeyFrame(recoil.getYaw())) - yaw;
        double yawPositivePercentage = Math.min(yaw / 5.0d, 1.0d);
        double yawNegativePercentage = Math.min(yawModifier / 5.0d, 1.0d);
        String yawTitle = "gui.tacz.gun_refit.property_diagrams.yaw";
        String yawPositively = String.format("%.2f \u00a7c(+%.2f)", yaw, yawModifier);
        String yawNegatively = String.format("%.2f \u00a7a(%.2f)", yaw, yawModifier);
        String yawDefault = String.format("%.2f", yaw);
        boolean positivelyBetter = false;
        DiagramsData pitchData = new DiagramsData(positivePercentage, negativePercentage, pitchModifier, pitchTitle, pitchPositively, pitchNegatively, pitchDefault, positivelyBetter);
        DiagramsData yawData = new DiagramsData(yawPositivePercentage, yawNegativePercentage, yawModifier, yawTitle, yawPositively, yawNegatively, yawDefault, positivelyBetter);
        return List.of(pitchData, yawData);
    }

    @Override
    public int getDiagramsDataSize() {
        return 2;
    }

    private static float getMaxInGunRecoilKeyFrame(GunRecoilKeyFrame[] keyFrames) {
        if (keyFrames == null || keyFrames.length == 0) {
            return 0.0f;
        }
        float[] value = keyFrames[0].getValue();
        float absPitch = Math.abs(value[0]);
        float absYaw = Math.abs(value[1]);
        return Math.max(absPitch, absYaw);
    }

    /** 与 TACZ RecoilModifier$RecoilJsonProperty 一致。 */
    public static class RecoilJsonProperty extends JsonProperty<Pair<Modifier, Modifier>> {
        public RecoilJsonProperty(Pair<Modifier, Modifier> value) {
            super(value);
        }

        @Override
        public void initComponents() {
        }
    }

    /** 与 TACZ RecoilModifier$Data 一致。 */
    public static class Data {
        @SerializedName("recoil")
        private NewRecoilData newRecoilData;
        @SerializedName("recoil_modifier")
        private OldRecoilData oldRecoilData;

        public NewRecoilData getNewRecoilData() {
            return this.newRecoilData;
        }

        public OldRecoilData getOldRecoilData() {
            return this.oldRecoilData;
        }
    }

    /** 与 TACZ RecoilModifier$NewRecoilData 一致。 */
    public static class NewRecoilData {
        @SerializedName("pitch")
        private Modifier pitch;
        @SerializedName("yaw")
        private Modifier yaw;

        public Modifier getPitch() {
            return this.pitch;
        }

        public Modifier getYaw() {
            return this.yaw;
        }
    }

    /** 与 TACZ RecoilModifier$OldRecoilData 一致。 */
    public static class OldRecoilData {
        @SerializedName("pitch")
        private float pitch;
        @SerializedName("yaw")
        private float yaw;

        public float getPitch() {
            return this.pitch;
        }

        public float getYaw() {
            return this.yaw;
        }
    }
}
