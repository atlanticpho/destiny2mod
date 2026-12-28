package com.atlanticpho.destiny2mod.resource.serialize;

import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import java.util.function.Supplier;
import com.atlanticpho.destiny2mod.resource.pojo.GunIndexPOJO;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

/** 与 TACZ com.tacz.guns.resource.serialize.CommonGunIndexSerializer 逐字一致。 */
public class CommonGunIndexSerializer implements JsonDeserializer<CommonGunIndex> {
    private final Supplier<ICommonResourceProvider> provider;

    public CommonGunIndexSerializer(Supplier<ICommonResourceProvider> provider) {
        this.provider = provider;
    }

    @Override
    public CommonGunIndex deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        try {
            GunIndexPOJO pojo = context.deserialize(json, GunIndexPOJO.class);
            return CommonGunIndex.getInstance(pojo, provider.get());
        } catch (IllegalArgumentException e) {
            throw new JsonParseException(e.getMessage());
        }
    }
}
