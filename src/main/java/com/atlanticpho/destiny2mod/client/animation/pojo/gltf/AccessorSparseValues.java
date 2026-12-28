package com.atlanticpho.destiny2mod.client.animation.pojo.gltf;

/** 与 TACZ com.tacz.guns.client.resource.pojo.animation.gltf.AccessorSparseValues 逐字一致。 */
public class AccessorSparseValues {
    private Integer bufferView;
    private Integer byteOffset;

    public Integer getBufferView() {
        return this.bufferView;
    }

    public void setBufferView(Integer bufferView) {
        if (bufferView == null) {
            throw new NullPointerException("Invalid value for bufferView: " + bufferView + ", may not be null");
        }
        this.bufferView = bufferView;
    }

    public Integer getByteOffset() {
        return this.byteOffset;
    }

    public void setByteOffset(Integer byteOffset) {
        if (byteOffset == null) {
            this.byteOffset = byteOffset;
            return;
        }
        if (byteOffset < 0) {
            throw new IllegalArgumentException("byteOffset < 0");
        }
        this.byteOffset = byteOffset;
    }

    public Integer defaultByteOffset() {
        return 0;
    }
}
