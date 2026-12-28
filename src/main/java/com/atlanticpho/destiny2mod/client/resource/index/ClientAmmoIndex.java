package com.atlanticpho.destiny2mod.client.resource.index;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockAmmoModel;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoEntityDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoParticle;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoTransform;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.ShellDisplay;
import com.atlanticpho.destiny2mod.resource.pojo.AmmoIndexPOJO;
import com.atlanticpho.destiny2mod.util.ColorHex;
import com.google.common.base.Preconditions;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** 与 TACZ com.tacz.guns.client.resource.index.ClientAmmoIndex 逐字一致（1.21.1 适配 ParticleArgument）。 */
public class ClientAmmoIndex {
    private String name;
    @Nullable
    private BedrockAmmoModel ammoModel;
    @Nullable
    private ResourceLocation modelTextureLocation;
    private ResourceLocation slotTextureLocation;
    @Nullable
    private BedrockAmmoModel ammoEntityModel;
    @Nullable
    private ResourceLocation ammoEntityTextureLocation;
    @Nullable
    private BedrockAmmoModel shellModel;
    @Nullable
    private ResourceLocation shellTextureLocation;
    private int stackSize;
    @Nullable
    private AmmoParticle particle;
    private float[] tracerColor = new float[]{1.0f, 1.0f, 1.0f};
    private AmmoTransform transform;
    @Nullable
    private String tooltipKey;

    private ClientAmmoIndex() {
    }

    public static ClientAmmoIndex getInstance(AmmoIndexPOJO clientPojo) throws IllegalArgumentException {
        ClientAmmoIndex index = new ClientAmmoIndex();
        ClientAmmoIndex.checkIndex(clientPojo, index);
        AmmoDisplay display = ClientAmmoIndex.checkDisplay(clientPojo);
        ClientAmmoIndex.checkName(clientPojo, index);
        ClientAmmoIndex.checkTextureAndModel(display, index);
        ClientAmmoIndex.checkSlotTexture(display, index);
        ClientAmmoIndex.checkStackSize(clientPojo, index);
        ClientAmmoIndex.checkAmmoEntity(display, index);
        ClientAmmoIndex.checkShell(display, index);
        ClientAmmoIndex.checkParticle(display, index);
        ClientAmmoIndex.checkTracerColor(display, index);
        ClientAmmoIndex.checkTransform(display, index);
        return index;
    }

    private static void checkIndex(AmmoIndexPOJO ammoIndexPOJO, ClientAmmoIndex index) {
        Preconditions.checkArgument(ammoIndexPOJO != null, "index object file is empty");
        index.tooltipKey = ammoIndexPOJO.getTooltip();
    }

    private static void checkName(AmmoIndexPOJO ammoIndexPOJO, ClientAmmoIndex index) {
        index.name = ammoIndexPOJO.getName();
        if (StringUtils.isBlank(index.name)) {
            index.name = "custom.tacz.error.no_name";
        }
    }

    @NotNull
    private static AmmoDisplay checkDisplay(AmmoIndexPOJO ammoIndexPOJO) {
        ResourceLocation pojoDisplay = ammoIndexPOJO.getDisplay();
        Preconditions.checkArgument(pojoDisplay != null, "index object missing display field");
        AmmoDisplay display = ClientAssetsManager.INSTANCE.getAmmoDisplay(pojoDisplay);
        Preconditions.checkArgument(display != null, "there is no corresponding display file");
        return display;
    }

    private static void checkTextureAndModel(AmmoDisplay display, ClientAmmoIndex index) {
        ResourceLocation modelLocation = display.getModelLocation();
        if (modelLocation == null) {
            return;
        }
        BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(modelLocation);
        Preconditions.checkArgument(modelPOJO != null, "there is no corresponding model file");
        index.modelTextureLocation = display.getModelTexture();
        if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
            index.ammoModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.LEGACY);
        }
        if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
            index.ammoModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.NEW);
        }
    }

    private static void checkSlotTexture(AmmoDisplay display, ClientAmmoIndex index) {
        index.slotTextureLocation = Objects.requireNonNullElseGet(display.getSlotTextureLocation(), MissingTextureAtlasSprite::getLocation);
    }

    private static void checkAmmoEntity(AmmoDisplay display, ClientAmmoIndex index) {
        AmmoEntityDisplay ammoEntity = display.getAmmoEntity();
        if (ammoEntity != null && ammoEntity.getModelLocation() != null && ammoEntity.getModelTexture() != null) {
            index.ammoEntityTextureLocation = ammoEntity.getModelTexture();
            ResourceLocation modelLocation = ammoEntity.getModelLocation();
            BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(modelLocation);
            if (modelPOJO == null) {
                return;
            }
            if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
                index.ammoEntityModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.LEGACY);
            }
            if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
                index.ammoEntityModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.NEW);
            }
        }
    }

    private static void checkShell(AmmoDisplay display, ClientAmmoIndex index) {
        ShellDisplay shellDisplay = display.getShellDisplay();
        if (shellDisplay != null && shellDisplay.getModelLocation() != null && shellDisplay.getModelTexture() != null) {
            index.shellTextureLocation = shellDisplay.getModelTexture();
            ResourceLocation modelLocation = shellDisplay.getModelLocation();
            BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(modelLocation);
            if (modelPOJO == null) {
                return;
            }
            if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
                index.shellModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.LEGACY);
            }
            if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
                index.shellModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.NEW);
            }
        }
    }

    private static void checkParticle(AmmoDisplay display, ClientAmmoIndex index) {
        if (display.getParticle() != null) {
            AmmoParticle particle = display.getParticle();
            String name = particle.getName();
            if (StringUtils.isNotBlank(name)) {

                Preconditions.checkArgument(particle.getCount() > 0, "particle count must be greater than 0");
                Preconditions.checkArgument(particle.getLifeTime() > 0, "particle life time must be greater than 0");
                index.particle = particle;
            }
        }
    }

    private static void checkTracerColor(AmmoDisplay display, ClientAmmoIndex index) {
        String tracerColorText = display.getTracerColor();
        if (StringUtils.isNotBlank(tracerColorText)) {
            index.tracerColor = ColorHex.colorTextToRbgFloatArray(tracerColorText);
        }
    }

    private static void checkTransform(AmmoDisplay display, ClientAmmoIndex index) {
        AmmoTransform readTransform = display.getTransform();
        index.transform = readTransform == null || readTransform.getScale() == null ? AmmoTransform.getDefault() : display.getTransform();
    }

    private static void checkStackSize(AmmoIndexPOJO clientPojo, ClientAmmoIndex index) {
        index.stackSize = Math.max(clientPojo.getStackSize(), 1);
    }

    public String getName() {
        return this.name;
    }

    @Nullable
    public String getTooltipKey() {
        return this.tooltipKey;
    }

    @Nullable
    public BedrockAmmoModel getAmmoModel() {
        return this.ammoModel;
    }

    @Nullable
    public ResourceLocation getModelTextureLocation() {
        return this.modelTextureLocation;
    }

    public ResourceLocation getSlotTextureLocation() {
        return this.slotTextureLocation;
    }

    public int getStackSize() {
        return this.stackSize;
    }

    @Nullable
    public BedrockAmmoModel getAmmoEntityModel() {
        return this.ammoEntityModel;
    }

    @Nullable
    public ResourceLocation getAmmoEntityTextureLocation() {
        return this.ammoEntityTextureLocation;
    }

    @Nullable
    public BedrockAmmoModel getShellModel() {
        return this.shellModel;
    }

    @Nullable
    public ResourceLocation getShellTextureLocation() {
        return this.shellTextureLocation;
    }

    @Nullable
    public AmmoParticle getParticle() {
        return this.particle;
    }

    public float[] getTracerColor() {
        return this.tracerColor;
    }

    public AmmoTransform getTransform() {
        return this.transform;
    }
}
