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
import org.apache.commons.lang3.tuple.Pair;

public class PairSerializer implements JsonDeserializer<Pair<Float, Float>>, JsonSerializer<Pair<Float, Float>> {
    @Override
    public Pair<Float, Float> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json.isJsonArray()) {
            JsonArray array = json.getAsJsonArray();
            if (array.size() < 2) {
                throw new JsonSyntaxException("Expected length of the array must >= 2");
            }
            JsonElement leftElement = array.get(0);
            JsonElement rightElement = array.get(1);
            float left = GsonHelper.convertToFloat(leftElement, "(array i=0)");
            float right = GsonHelper.convertToFloat(rightElement, "(array i=1)");
            if (left > right) {
                throw new JsonSyntaxException("Expected left must <= right");
            }
            return Pair.of(left, right);
        }
        throw new JsonSyntaxException("Expected to be a Pair because it's not an array");
    }

    @Override
    public JsonElement serialize(Pair<Float, Float> src, Type typeOfSrc, JsonSerializationContext context) {
        JsonArray array = new JsonArray(2);
        array.add(new JsonPrimitive(src.getLeft()));
        array.add(new JsonPrimitive(src.getRight()));
        return array;
    }
}
