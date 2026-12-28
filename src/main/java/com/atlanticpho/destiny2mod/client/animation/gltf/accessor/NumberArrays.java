package com.atlanticpho.destiny2mod.client.animation.gltf.accessor;

/** 与 TACZ com.tacz.guns.api.client.animation.gltf.accessor.NumberArrays 逐字一致。 */
class NumberArrays {
    private NumberArrays() {
    }

    static Number[] asNumbers(int[] array) {
        Number[] result = new Number[array.length];
        for (int i = 0; i < array.length; ++i) {
            result[i] = array[i];
        }
        return result;
    }

    static Number[] asNumbers(long[] array) {
        Number[] result = new Number[array.length];
        for (int i = 0; i < array.length; ++i) {
            result[i] = array[i];
        }
        return result;
    }

    static Number[] asNumbers(float[] array) {
        Number[] result = new Number[array.length];
        for (int i = 0; i < array.length; ++i) {
            result[i] = Float.valueOf(array[i]);
        }
        return result;
    }
}
