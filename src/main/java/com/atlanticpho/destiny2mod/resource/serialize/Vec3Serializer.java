package com.atlanticpho.destiny2mod.resource.serialize;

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
import net.minecraft.world.phys.Vec3;

/** 读取数组前三个坐标，写出三分量向量。 */
public class Vec3Serializer implements JsonDeserializer<Vec3>, JsonSerializer<Vec3> {
    @Override
    public Vec3 deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json.isJsonArray() && json.getAsJsonArray().size() >= 3) {
            JsonArray array = json.getAsJsonArray();
            JsonElement xElement = array.get(0);
            JsonElement yElement = array.get(1);
            JsonElement zElement = array.get(2);
            double x = GsonHelper.convertToDouble(xElement, "(array i=0)");
            double y = GsonHelper.convertToDouble(yElement, "(array i=1)");
            double z = GsonHelper.convertToDouble(zElement, "(array i=2)");
            return new Vec3(x, y, z);
        }
        throw new JsonSyntaxException("Expected to be an array with at least three Vec3 components");
    }

    @Override
    public JsonElement serialize(Vec3 src, Type typeOfSrc, JsonSerializationContext context) {
        JsonArray array = new JsonArray(3);
        array.add(new JsonPrimitive(src.x()));
        array.add(new JsonPrimitive(src.y()));
        array.add(new JsonPrimitive(src.z()));
        return array;
    }
}
