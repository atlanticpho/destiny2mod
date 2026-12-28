package com.atlanticpho.destiny2mod.resource.serialize;

import com.atlanticpho.destiny2mod.resource.index.CommonAttachmentIndex;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import java.util.function.Supplier;
import com.atlanticpho.destiny2mod.resource.pojo.AttachmentIndexPOJO;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

/** 与 TACZ com.tacz.guns.resource.serialize.CommonAttachmentIndexSerializer 逐字一致。 */
public class CommonAttachmentIndexSerializer implements JsonDeserializer<CommonAttachmentIndex> {
    private final Supplier<ICommonResourceProvider> provider;

    public CommonAttachmentIndexSerializer(Supplier<ICommonResourceProvider> provider) {
        this.provider = provider;
    }

    @Override
    public CommonAttachmentIndex deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        try {
            AttachmentIndexPOJO pojo = context.deserialize(json, AttachmentIndexPOJO.class);
            return CommonAttachmentIndex.getInstance(pojo, provider.get());
        } catch (IllegalArgumentException e) {
            throw new JsonParseException(e.getMessage());
        }
    }
}
