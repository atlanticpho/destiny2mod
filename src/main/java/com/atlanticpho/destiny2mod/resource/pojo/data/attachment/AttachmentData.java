package com.atlanticpho.destiny2mod.resource.pojo.data.attachment;

import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.google.common.collect.Maps;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import java.util.Map;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.resource.pojo.data.attachment.AttachmentData 逐字一致。 */
public class AttachmentData {
    @Expose(serialize = false, deserialize = false)
    private final transient Map<String, JsonProperty<?>> modifier = Maps.newHashMap();
    @SerializedName("weight")
    private float weight = 0.0f;
    @SerializedName("extended_mag_level")
    private int extendedMagLevel = 0;
    @SerializedName("melee")
    @Nullable
    private MeleeData meleeData = null;
    @SerializedName("zoom")
    @Nullable
    private ZoomData zoomData = null;

    public float getWeight() {
        return this.weight;
    }

    @Nullable
    public ZoomData getZoomData() {
        return this.zoomData;
    }

    public int getExtendedMagLevel() {
        return this.extendedMagLevel;
    }

    @Nullable
    public MeleeData getMeleeData() {
        return this.meleeData;
    }

    public void addModifier(String id, JsonProperty<?> jsonProperty) {
        if(com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager.getModifiers().containsKey(id))
            this.modifier.put(id, jsonProperty);
    }

    public Map<String, JsonProperty<?>> getModifier() {
        return java.util.Collections.unmodifiableMap(this.modifier);
    }
}
