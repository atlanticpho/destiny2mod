package com.atlanticpho.destiny2mod.resource.serialize;

import com.atlanticpho.destiny2mod.resource.index.CommonAmmoIndex;
import com.atlanticpho.destiny2mod.resource.pojo.AmmoIndexPOJO;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

/** 与 TACZ com.tacz.guns.resource.serialize.CommonAmmoIndexSerializer 逐字一致。 */
public class CommonAmmoIndexSerializer implements JsonDeserializer<CommonAmmoIndex> {
    @Override
    public CommonAmmoIndex deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        try {
            AmmoIndexPOJO pojo = context.deserialize(json, AmmoIndexPOJO.class);
            return CommonAmmoIndex.getInstance(pojo);
        } catch (IllegalArgumentException e) {
            throw new JsonParseException(e.getMessage());
        }
    }
}
