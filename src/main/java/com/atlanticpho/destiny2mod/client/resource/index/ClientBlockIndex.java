package com.atlanticpho.destiny2mod.client.resource.index;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockModel;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.block.BlockDisplay;
import com.atlanticpho.destiny2mod.resource.pojo.BlockIndexPOJO;
import com.google.common.base.Preconditions;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringUtils;

/** 与 TACZ com.tacz.guns.client.resource.index.ClientBlockIndex 逐字一致。 */
public class ClientBlockIndex {
    private BedrockModel model;
    private ResourceLocation texture;
    private String name;
    private ItemTransforms transforms;
    private String tooltipKey;

    public static ClientBlockIndex getInstance(BlockIndexPOJO pojo) {
        ClientBlockIndex index = new ClientBlockIndex();
        ClientBlockIndex.checkIndex(pojo, index);
        BlockDisplay display = ClientBlockIndex.checkDisplay(pojo, index);
        ClientBlockIndex.checkModel(display, index);
        ClientBlockIndex.checkName(pojo, index);
        ClientBlockIndex.checkTransforms(display, index);
        return index;
    }

    private static void checkIndex(BlockIndexPOJO blockIndexPOJO, ClientBlockIndex index) {
        Preconditions.checkArgument(blockIndexPOJO != null, "index object file is empty");
        index.tooltipKey = blockIndexPOJO.getTooltip();
    }

    private static void checkName(BlockIndexPOJO blockIndexPOJO, ClientBlockIndex index) {
        index.name = blockIndexPOJO.getName();
        if (StringUtils.isBlank(index.name)) {
            index.name = "custom.tacz.error.no_name";
        }
    }

    private static BlockDisplay checkDisplay(BlockIndexPOJO pojo, ClientBlockIndex index) {
        ResourceLocation display = pojo.getDisplay();
        Preconditions.checkArgument(display != null, "index object missing display field");
        BlockDisplay blockDisplay = ClientAssetsManager.INSTANCE.getBlockDisplay(pojo.getDisplay());
        Preconditions.checkArgument(blockDisplay != null, "there is no corresponding display file");
        return blockDisplay;
    }

    private static void checkModel(BlockDisplay display, ClientBlockIndex index) {
        ResourceLocation modelLocation = display.getModelLocation();
        Preconditions.checkArgument(modelLocation != null, "display object missing model field");
        BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(modelLocation);
        Preconditions.checkArgument(modelPOJO != null, "there is no corresponding model file");
        if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
            index.model = new BedrockModel(modelPOJO, BedrockVersion.LEGACY);
        }
        if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
            index.model = new BedrockModel(modelPOJO, BedrockVersion.NEW);
        }
        Preconditions.checkArgument(index.model != null, "there is no model data in the model file");
        ResourceLocation textureLocation = display.getModelTexture();
        Preconditions.checkArgument(textureLocation != null, "missing default texture");
        index.texture = display.getModelTexture();
    }

    private static void checkTransforms(BlockDisplay display, ClientBlockIndex index) {
        Preconditions.checkArgument(display.getTransforms() != null, "missing transforms");
        index.transforms = display.getTransforms();
    }

    public BedrockModel getModel() {
        return this.model;
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    public String getName() {
        return this.name;
    }

    public ItemTransforms getTransforms() {
        return this.transforms;
    }

    public String getTooltipKey() {
        return this.tooltipKey;
    }
}
