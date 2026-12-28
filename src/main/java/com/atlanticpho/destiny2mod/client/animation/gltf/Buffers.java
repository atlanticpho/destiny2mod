package com.atlanticpho.destiny2mod.client.animation.gltf;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** 与 TACZ com.tacz.guns.api.client.animation.gltf.Buffers 逐字一致。 */
public class Buffers {
    private Buffers() {
    }

    public static ByteBuffer createSlice(ByteBuffer byteBuffer) {
        if (byteBuffer == null) {
            return null;
        }
        return byteBuffer.slice().order(byteBuffer.order());
    }

    public static ByteBuffer createSlice(ByteBuffer byteBuffer, int position, int length) {
        if (byteBuffer == null) {
            return null;
        }
        return byteBuffer.slice(position, length).order(byteBuffer.order());
    }

    public static ByteBuffer create(byte[] data) {
        return Buffers.create(data, 0, data.length);
    }

    public static ByteBuffer create(byte[] data, int offset, int length) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(length);
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        byteBuffer.put(data, offset, length);
        byteBuffer.position(0);
        return byteBuffer;
    }

    public static ByteBuffer create(int size) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(size);
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        return byteBuffer;
    }
}
