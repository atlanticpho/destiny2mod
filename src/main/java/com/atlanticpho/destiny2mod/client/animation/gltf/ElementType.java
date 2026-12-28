package com.atlanticpho.destiny2mod.client.animation.gltf;

/** 与 TACZ com.tacz.guns.api.client.animation.gltf.ElementType 逐字一致。 */
public enum ElementType {
    SCALAR(1),
    VEC2(2),
    VEC3(3),
    VEC4(4),
    MAT2(4),
    MAT3(9),
    MAT4(16);

    private final int numComponents;

    ElementType(int numComponents) {
        this.numComponents = numComponents;
    }

    public static ElementType forString(String string) {
        return ElementType.valueOf(string);
    }

    public int getNumComponents() {
        return this.numComponents;
    }
}
