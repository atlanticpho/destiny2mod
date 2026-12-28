package com.atlanticpho.destiny2mod.resource.serialize;

import com.atlanticpho.destiny2mod.resource.index.CommonBlockIndex;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import java.util.function.Supplier;
import com.atlanticpho.destiny2mod.resource.pojo.BlockIndexPOJO;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

/** 与 TACZ com.tacz.guns.resource.serialize.CommonBlockIndexSerializer 逐字一致。 */
public class CommonBlockIndexSerializer implements JsonDeserializer<CommonBlockIndex> {
    private final Supplier<ICommonResourceProvider> provider;

    public CommonBlockIndexSerializer(Supplier<ICommonResourceProvider> provider) {
        this.provider = provider;
    }

    @Override
    public CommonBlockIndex deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        try {
            BlockIndexPOJO pojo = context.deserialize(json, BlockIndexPOJO.class);
            return CommonBlockIndex.getInstance(pojo, provider.get());
        } catch (IllegalArgumentException e) {
            throw new JsonParseException(e.getMessage());
        }
    }
}
