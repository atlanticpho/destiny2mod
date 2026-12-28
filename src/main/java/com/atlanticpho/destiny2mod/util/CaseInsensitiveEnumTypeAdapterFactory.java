package com.atlanticpho.destiny2mod.util;

import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 大小写不敏感的枚举反序列化适配器。
 * TACZ 数据包 JSON 的枚举值使用小写（"semi"/"auto"/"open_bolt"/"rifle"），
 * 而 Gson 内置枚举反序列化区分大小写——EnumMap key 匹配失败会 NPE。此工厂注册到 GSON 后统一解决。
 */
public class CaseInsensitiveEnumTypeAdapterFactory implements TypeAdapterFactory {
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> typeToken) {
        Class<? super T> rawType = typeToken.getRawType();
        if (!rawType.isEnum()) {
            return null;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        TypeAdapter<T> adapter = (TypeAdapter) new Adapter((Class<? extends Enum<?>>) rawType);
        return adapter;
    }

    private static class Adapter<T extends Enum<T>> extends TypeAdapter<T> {
        private final Map<String, T> nameToConstant = new HashMap<>();

        Adapter(Class<T> enumType) {
            for (T constant : enumType.getEnumConstants()) {
                String name = constant.name();
                this.nameToConstant.put(name, constant);
                this.nameToConstant.put(name.toLowerCase(Locale.ROOT), constant);
                this.nameToConstant.put(name.toUpperCase(Locale.ROOT), constant);
            }
        }

        @Override
        public void write(JsonWriter out, T value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }
            out.value(value.name());
        }

        @Override
        public T read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            String value = in.nextString();
            if (value == null) {
                return null;
            }
            T constant = this.nameToConstant.get(value);
            if (constant == null) {
                constant = this.nameToConstant.get(value.toLowerCase(Locale.ROOT));
            }
            if (constant == null) {
                throw new JsonIOException("Invalid enum constant: " + value);
            }
            return constant;
        }
    }
}
