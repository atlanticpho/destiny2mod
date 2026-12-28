package com.atlanticpho.destiny2mod.client.resource.pojo.display.attachment;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.TextShow;
import com.google.common.collect.Maps;
import com.google.gson.annotations.SerializedName;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.attachment.AttachmentDisplay 逐字一致。 */
public class AttachmentDisplay implements IDisplay {
    @SerializedName("slot")
    private ResourceLocation slotTextureLocation;
    @SerializedName("model")
    private ResourceLocation model;
    @SerializedName("texture")
    private ResourceLocation texture;
    @SerializedName("lod")
    @Nullable
    private AttachmentLod attachmentLod;
    @SerializedName("adapter")
    @Nullable
    private String adapterNodeName;
    @SerializedName("show_muzzle")
    private boolean showMuzzle = false;
    @SerializedName("text_show")
    private Map<String, TextShow> textShows = Maps.newHashMap();
    @SerializedName("zoom")
    @Nullable
    private float[] zoom;
    @SerializedName("views")
    @Nullable
    private int[] views;
    @SerializedName("scope")
    private boolean isScope = false;
    @SerializedName("sight")
    private boolean isSight = false;
    @SerializedName("fov")
    private float fov = 70.0f;
    @SerializedName("views_fov")
    @Nullable
    private float[] viewsFov;
    @SerializedName("sounds")
    private Map<String, ResourceLocation> sounds = Maps.newHashMap();

    public ResourceLocation getSlotTextureLocation() {
        return this.slotTextureLocation;
    }

    public ResourceLocation getModel() {
        return this.model;
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    @Nullable
    public AttachmentLod getAttachmentLod() {
        return this.attachmentLod;
    }

    @Nullable
    public String getAdapterNodeName() {
        return this.adapterNodeName;
    }

    public boolean isShowMuzzle() {
        return this.showMuzzle;
    }

    public Map<String, TextShow> getTextShows() {
        return this.textShows;
    }

    @Nullable
    public float[] getZoom() {
        return this.zoom;
    }

    @Nullable
    public int[] getViews() {
        return this.views;
    }

    public boolean isScope() {
        return this.isScope;
    }

    public boolean isSight() {
        return this.isSight;
    }

    public float getFov() {
        return this.fov;
    }

    @Nullable
    public float[] getViewsFov() {
        return this.viewsFov;
    }

    public Map<String, ResourceLocation> getSounds() {
        return this.sounds;
    }

    @Override
    public void init() {
        // 与 TACZ 逐字一致：用 converter.idToFile()（加 textures/ 前缀 + .png）转换纹理路径。
        if (this.slotTextureLocation != null) {
            this.slotTextureLocation = converter.idToFile(this.slotTextureLocation);
        }
        if (this.texture != null) {
            this.texture = converter.idToFile(this.texture);
        }
        if (this.attachmentLod != null && this.attachmentLod.modelTexture != null) {
            this.attachmentLod.modelTexture = converter.idToFile(this.attachmentLod.modelTexture);
        }
    }
}
