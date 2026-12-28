package com.atlanticpho.destiny2mod.client.animation.gltf.accessor;

import java.nio.ByteBuffer;
import java.util.Objects;

/** 与 TACZ com.tacz.guns.api.client.animation.gltf.accessor.AbstractAccessorData 逐字一致。 */
abstract class AbstractAccessorData implements AccessorData {
    private final Class<?> componentType;
    private final ByteBuffer bufferViewByteBuffer;
    private final int byteOffset;
    private final int numElements;
    private final int numComponentsPerElement;
    private final int numBytesPerComponent;
    private final int byteStridePerElement;

    AbstractAccessorData(Class<?> componentType, ByteBuffer bufferViewByteBuffer, int byteOffset, int numElements, int numComponentsPerElement, int numBytesPerComponent, Integer byteStride) {
        Objects.requireNonNull(bufferViewByteBuffer, "The bufferViewByteBuffer is null");
        this.componentType = componentType;
        this.bufferViewByteBuffer = bufferViewByteBuffer;
        this.byteOffset = byteOffset;
        this.numElements = numElements;
        this.numComponentsPerElement = numComponentsPerElement;
        this.numBytesPerComponent = numBytesPerComponent;
        int width = Math.multiplyExact(numComponentsPerElement, numBytesPerComponent);
        this.byteStridePerElement = byteStride == null || byteStride == 0 ? width : byteStride;
        long end = numElements == 0 ? byteOffset : byteOffset + (numElements - 1L) * byteStridePerElement + width;
        if (byteOffset < 0 || numElements < 0 || width <= 0 || byteStridePerElement < width || end > bufferViewByteBuffer.limit()) {
            throw new IllegalArgumentException("Accessor outside buffer view: offset=" + byteOffset + ", end=" + end);
        }
    }

    @Override
    public final Class<?> getComponentType() {
        return this.componentType;
    }

    @Override
    public final int getNumElements() {
        return this.numElements;
    }

    @Override
    public final int getNumComponentsPerElement() {
        return this.numComponentsPerElement;
    }

    @Override
    public final int getTotalNumComponents() {
        return this.numElements * this.numComponentsPerElement;
    }

    protected final int getByteIndex(int elementIndex, int componentIndex) {
        return this.byteOffset + elementIndex * this.byteStridePerElement + componentIndex * this.numBytesPerComponent;
    }

    protected final ByteBuffer getBufferViewByteBuffer() {
        return this.bufferViewByteBuffer;
    }

    protected final int getByteStridePerElement() {
        return this.byteStridePerElement;
    }

    protected final int getNumBytesPerComponent() {
        return this.numBytesPerComponent;
    }
}
