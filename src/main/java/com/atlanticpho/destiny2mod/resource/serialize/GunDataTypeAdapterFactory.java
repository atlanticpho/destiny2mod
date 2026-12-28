package com.atlanticpho.destiny2mod.resource.serialize;

import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;

/** Bind investment inputs once when the shared gun definition is decoded. */
public final class GunDataTypeAdapterFactory implements TypeAdapterFactory {
    @Override public <T> TypeAdapter<T> create(Gson gson,TypeToken<T> type) {
        if(type.getRawType()!=GunData.class)return null;
        var delegate=gson.getDelegateAdapter(this,type);
        return new TypeAdapter<>() {
            @Override public T read(JsonReader reader)throws IOException {
                var data=delegate.read(reader);
                if(data!=null)((GunData)data).prepare();
                return data;
            }
            @Override public void write(JsonWriter writer,T data)throws IOException {
                delegate.write(writer,data);
            }
        };
    }
}
