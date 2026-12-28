package com.atlanticpho.destiny2mod.client.resource.pojo;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** 与 TACZ com.tacz.guns.client.resource.pojo.CommonTransformObject 逐字一致（含 Serializer）。 */
public class CommonTransformObject {
    private final Vector3f translation;
    private final Vector3f rotation;
    private final Vector3f scale;

    public CommonTransformObject() { this(null, null, null); }
    public CommonTransformObject(@Nullable Vector3f translation, @Nullable Vector3f rotation, @Nullable Vector3f scale) {
        this.translation = translation == null ? new Vector3f() : translation;
        this.rotation = rotation == null ? new Vector3f() : rotation;
        this.scale = scale == null ? new Vector3f(1) : scale;
    }

    public Vector3f getTranslation() { return translation; }
    public Vector3f getRotation() { return rotation; }
    public Vector3f getScale() { return scale; }

    @Override public boolean equals(Object other) {
        return other instanceof CommonTransformObject o && translation.equals(o.translation)
                && rotation.equals(o.rotation) && scale.equals(o.scale);
    }
    @Override public int hashCode() {
        return (31 * translation.hashCode() + rotation.hashCode()) * 31 + scale.hashCode();
    }

    public CommonTransformObject lerp(CommonTransformObject target, float alpha) {
        return new CommonTransformObject(new Vector3f(translation).lerp(target.translation, alpha),
                new Vector3f(rotation).lerp(target.rotation, alpha), new Vector3f(scale).lerp(target.scale, alpha));
    }

    /** 与 TACZ CommonTransformObject$Serializer 逐字一致。 */
    public static class Serializer implements JsonDeserializer<CommonTransformObject>, JsonSerializer<CommonTransformObject> {
        @Override
        public CommonTransformObject deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (json.isJsonObject()) {
                JsonObject jsonObject = json.getAsJsonObject();
                return new CommonTransformObject(context.deserialize(jsonObject.get("translation"), Vector3f.class),
                        context.deserialize(jsonObject.get("rotation"), Vector3f.class),
                        context.deserialize(jsonObject.get("scale"), Vector3f.class));
            }
            throw new JsonSyntaxException("Expected " + json + " to be a CommonTransformObject because it's not an object");
        }

        @Override
        public JsonElement serialize(CommonTransformObject src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            object.add("translation", context.serialize(src.translation));
            object.add("rotation", context.serialize(src.rotation));
            object.add("scale", context.serialize(src.scale));
            return object;
        }
    }
}
