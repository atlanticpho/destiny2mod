package com.atlanticpho.destiny2mod.api.modifier;

/** 与 TACZ com.tacz.guns.api.modifier.CacheValue 逐字一致。 */
public class CacheValue<T> {
    private T value;

    public CacheValue(T value) {
        this.value = value;
    }

    public T getValue() {
        return this.value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}
