package com.atlanticpho.destiny2mod.resource.pojo.data.gun;

import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.resource.pojo.data.gun.Ignite 逐字一致。 */
public class Ignite {
    @SerializedName("entity")
    private boolean igniteEntity = false;
    @SerializedName("block")
    private boolean igniteBlock = false;

    public Ignite(boolean igniteEntity, boolean igniteBlock) {
        this.igniteEntity = igniteEntity;
        this.igniteBlock = igniteBlock;
    }

    public Ignite(boolean ignite) {
        this(ignite, ignite);
    }

    public boolean isIgniteEntity() {
        return this.igniteEntity;
    }

    public boolean isIgniteBlock() {
        return this.igniteBlock;
    }
}
