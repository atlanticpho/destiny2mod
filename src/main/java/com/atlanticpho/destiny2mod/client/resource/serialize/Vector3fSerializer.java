package com.atlanticpho.destiny2mod.client.resource.serialize;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import net.minecraft.util.GsonHelper;
import org.joml.Vector3f;

/** 与 TACZ com.tacz.guns.client.resource.serialize.Vector3fSerializer 逐字一致。 */
public class Vector3fSerializer implements JsonDeserializer<Vector3f>, JsonSerializer<Vector3f> {
    @Override
    public Vector3f deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json.isJsonArray()) {
            JsonArray array = json.getAsJsonArray();
            JsonElement xElement = array.get(0);
            JsonElement yElement = array.get(1);
            JsonElement zElement = array.get(2);
            float x = GsonHelper.convertToFloat(xElement, "(array i=0)");
            float y = GsonHelper.convertToFloat(yElement, "(array i=1)");
            float z = GsonHelper.convertToFloat(zElement, "(array i=2)");
            return new Vector3f(x, y, z);
        }
        throw new JsonSyntaxException("Expected " + json + " to be a Vector3f because it's not an array");
    }

    @Override
    public JsonElement serialize(Vector3f src, Type typeOfSrc, JsonSerializationContext context) {
        JsonArray array = new JsonArray(3);
        array.add(new JsonPrimitive(src.x()));
        array.add(new JsonPrimitive(src.y()));
        array.add(new JsonPrimitive(src.z()));
        return array;
    }
}
