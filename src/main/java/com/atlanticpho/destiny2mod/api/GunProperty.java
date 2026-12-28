package com.atlanticpho.destiny2mod.api;

import com.google.gson.reflect.TypeToken;

/** 与 TACZ com.tacz.guns.api.GunProperty 逐字一致。 */
public record GunProperty<T>(String name, Class<T> type, java.lang.reflect.Type genericType) {
    public GunProperty(String name,Class<T> type){this(name,type,type);}
    public static <T> GunProperty<T> of(String name, Class<T> type) {
        return new GunProperty<>(name, type);
    }

    @SuppressWarnings("unchecked")
    public static <T> GunProperty<T> of(String name, TypeToken<T> type) {
        return new GunProperty<T>(name, (Class<T>) type.getRawType(), type.getType());
    }
}
