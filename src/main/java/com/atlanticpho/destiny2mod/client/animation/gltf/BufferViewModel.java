package com.atlanticpho.destiny2mod.client.animation.gltf;

import java.nio.ByteBuffer;


/** 与 TACZ com.tacz.guns.api.client.animation.gltf.BufferViewModel 逐字一致。 */
public class BufferViewModel {
    private final Integer target;
    private BufferModel bufferModel;
    private int byteOffset = 0;
    private int byteLength = 0;
    private Integer byteStride;


    public BufferViewModel(Integer target) {
        this.target = target;
    }


    public ByteBuffer getBufferViewData() {
        ByteBuffer bufferData = this.bufferModel.getBufferData();
        return Buffers.createSlice(bufferData, this.getByteOffset(), this.getByteLength());
    }

    public BufferModel getBufferModel() {
        return this.bufferModel;
    }

    public void setBufferModel(BufferModel bufferModel) {
        this.bufferModel = bufferModel;
    }

    public int getByteOffset() {
        return this.byteOffset;
    }

    public void setByteOffset(int byteOffset) {
        this.byteOffset = byteOffset;
    }

    public int getByteLength() {
        return this.byteLength;
    }

    public void setByteLength(int byteLength) {
        this.byteLength = byteLength;
    }

    public Integer getByteStride() {
        return this.byteStride;
    }

    public void setByteStride(Integer byteStride) {
        this.byteStride = byteStride;
    }

    public Integer getTarget() {
        return this.target;
    }
}
