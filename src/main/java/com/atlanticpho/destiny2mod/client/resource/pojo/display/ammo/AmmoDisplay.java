package com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.ammo.AmmoDisplay 逐字一致。 */
public class AmmoDisplay implements IDisplay {
    @SerializedName("model")
    private ResourceLocation modelLocation;
    @SerializedName("texture")
    private ResourceLocation modelTexture;
    @Nullable
    @SerializedName("slot")
    private ResourceLocation slotTextureLocation;
    @Nullable
    @SerializedName("entity")
    private AmmoEntityDisplay ammoEntity;
    @Nullable
    @SerializedName("shell")
    private ShellDisplay shellDisplay;
    @Nullable
    @SerializedName("particle")
    private AmmoParticle particle;
    @SerializedName("tracer_color")
    private String tracerColor = "0xFFFFFF";
    @Nullable
    @SerializedName("transform")
    private AmmoTransform transform;

    public ResourceLocation getModelLocation() {
        return this.modelLocation;
    }

    public ResourceLocation getModelTexture() {
        return this.modelTexture;
    }

    @Nullable
    public ResourceLocation getSlotTextureLocation() {
        return this.slotTextureLocation;
    }

    @Nullable
    public AmmoEntityDisplay getAmmoEntity() {
        return this.ammoEntity;
    }

    @Nullable
    public ShellDisplay getShellDisplay() {
        return this.shellDisplay;
    }

    @Nullable
    public AmmoParticle getParticle() {
        return this.particle;
    }

    public String getTracerColor() {
        return this.tracerColor;
    }

    @Nullable
    public AmmoTransform getTransform() {
        return this.transform;
    }

    @Override
    public void init() {
        if (particle != null && org.apache.commons.lang3.StringUtils.isNotBlank(particle.getName()))
            particle.setParticleOptions(com.atlanticpho.destiny2mod.util.ParticleParser.parseParticle(particle.getName()));
        // 与 TACZ 逐字一致：用 converter.idToFile()（加 textures/ 前缀 + .png）转换纹理路径。
        if (this.modelTexture != null) {
            this.modelTexture = converter.idToFile(this.modelTexture);
        }
        if (this.slotTextureLocation != null) {
            this.slotTextureLocation = converter.idToFile(this.slotTextureLocation);
        }
        if (this.ammoEntity != null && this.ammoEntity.modelTexture != null) {
            this.ammoEntity.modelTexture = converter.idToFile(this.ammoEntity.modelTexture);
        }
        if (this.shellDisplay != null && this.shellDisplay.modelTexture != null) {
            this.shellDisplay.modelTexture = converter.idToFile(this.shellDisplay.modelTexture);
        }
    }
}
