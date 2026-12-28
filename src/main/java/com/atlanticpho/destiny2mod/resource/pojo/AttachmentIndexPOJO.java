package com.atlanticpho.destiny2mod.resource.pojo;

import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.resource.pojo.AttachmentIndexPOJO 逐字一致。 */
public class AttachmentIndexPOJO {
    @SerializedName("name")
    private String name;
    @SerializedName("tooltip")
    @Nullable
    private String tooltip;
    @SerializedName("display")
    private ResourceLocation display;
    @SerializedName("data")
    private ResourceLocation data;
    @SerializedName("type")
    private AttachmentType type;
    @SerializedName("sort")
    private int sort;
    @SerializedName("hidden")
    private boolean hidden = false;

    public String getName() {
        return this.name;
    }

    @Nullable
    public String getTooltip() {
        return this.tooltip;
    }

    public ResourceLocation getDisplay() {
        return this.display;
    }

    public ResourceLocation getData() {
        return this.data;
    }

    public AttachmentType getType() {
        return this.type;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public int getSort() {
        return this.sort;
    }
}
