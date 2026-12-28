package com.atlanticpho.destiny2mod.resource.index;

import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import com.atlanticpho.destiny2mod.resource.pojo.AttachmentIndexPOJO;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData;
import com.google.common.base.Preconditions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 与 TACZ com.tacz.guns.resource.index.CommonAttachmentIndex 逐字一致。 */
public class CommonAttachmentIndex {
    private AttachmentData data;
    private AttachmentType type;
    private AttachmentIndexPOJO pojo;
    private int sort;

    private CommonAttachmentIndex() {
    }

    public static CommonAttachmentIndex getInstance(AttachmentIndexPOJO attachmentIndexPOJO) throws IllegalArgumentException {
        return getInstance(attachmentIndexPOJO, CommonAssetsManager.get());
    }

    public static CommonAttachmentIndex getInstance(AttachmentIndexPOJO attachmentIndexPOJO, ICommonResourceProvider provider) throws IllegalArgumentException {
        CommonAttachmentIndex index = new CommonAttachmentIndex();
        index.pojo = attachmentIndexPOJO;
        CommonAttachmentIndex.checkIndex(attachmentIndexPOJO, index);
        CommonAttachmentIndex.checkData(attachmentIndexPOJO, index, provider);
        return index;
    }

    private static void checkIndex(AttachmentIndexPOJO attachmentIndexPOJO, CommonAttachmentIndex index) {
        Preconditions.checkArgument(attachmentIndexPOJO != null, "index object file is empty");
        Preconditions.checkArgument(attachmentIndexPOJO.getType() != null, "attachment type must be nonnull.");
        index.type = attachmentIndexPOJO.getType();
        index.sort = Mth.clamp(attachmentIndexPOJO.getSort(), 0, 65536);
    }

    private static void checkData(AttachmentIndexPOJO attachmentIndexPOJO, CommonAttachmentIndex index, ICommonResourceProvider provider) {
        ResourceLocation pojoData = attachmentIndexPOJO.getData();
        Preconditions.checkArgument(pojoData != null, "index object missing pojoData field");
        AttachmentData data = provider.getAttachmentData(pojoData);
        Preconditions.checkArgument(data != null, "there is no corresponding data file");
        index.data = data;
    }

    public AttachmentData getData() {
        return this.data;
    }

    public AttachmentType getType() {
        return this.type;
    }

    public AttachmentIndexPOJO getPojo() {
        return this.pojo;
    }

    public int getSort() {
        return this.sort;
    }
}
