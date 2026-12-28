package com.atlanticpho.destiny2mod.client.bedrock.pojo;

import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.client.resource.pojo.model.FaceItem 逐字一致。 */
public class FaceItem {
    public static final FaceItem EMPTY = FaceItem.empty();
    @SerializedName("uv")
    private float[] uv;
    @SerializedName("uv_size")
    private float[] uvSize;

    public static FaceItem single16X() {
        FaceItem face = new FaceItem();
        face.uv = new float[]{0.0f, 0.0f};
        face.uvSize = new float[]{16.0f, 16.0f};
        return face;
    }

    private static FaceItem empty() {
        FaceItem face = new FaceItem();
        face.uv = new float[]{0.0f, 0.0f};
        face.uvSize = new float[]{0.0f, 0.0f};
        return face;
    }

    public float[] getUv() {
        return this.uv;
    }

    public float[] getUvSize() {
        return this.uvSize;
    }
}
