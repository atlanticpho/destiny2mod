package com.atlanticpho.destiny2mod.client.animation.gltf.accessor;

import java.nio.ByteBuffer;

/** 与 TACZ com.tacz.guns.api.client.animation.gltf.accessor.AccessorData 逐字一致。 */
public interface AccessorData {
    Class<?> getComponentType();

    int getNumElements();

    int getNumComponentsPerElement();

    int getTotalNumComponents();

    ByteBuffer createByteBuffer();
}
