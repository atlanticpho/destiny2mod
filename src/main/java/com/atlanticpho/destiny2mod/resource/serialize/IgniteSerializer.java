package com.atlanticpho.destiny2mod.resource.serialize;

import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Ignite;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import net.minecraft.util.GsonHelper;

public class IgniteSerializer implements JsonDeserializer<Ignite> {
    @Override
    public Ignite deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json.isJsonObject()) {
            JsonObject jsonObject = json.getAsJsonObject();
            if (jsonObject.has("ignite")) {
                boolean ignite = GsonHelper.getAsBoolean(jsonObject, "ignite");
                return new Ignite(ignite);
            }
            boolean igniteEntity = GsonHelper.getAsBoolean(jsonObject, "entity", false);
            boolean igniteBlock = GsonHelper.getAsBoolean(jsonObject, "block", false);
            return new Ignite(igniteEntity, igniteBlock);
        }
        throw new JsonSyntaxException("Expected to be a Ignite object");
    }
}
