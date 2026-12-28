package com.atlanticpho.destiny2mod.client.animation.gltf.accessor;

import java.util.logging.Logger;

/** 与 TACZ com.tacz.guns.api.client.animation.gltf.accessor.AccessorSparseUtils 逐字一致。 */
public class AccessorSparseUtils {
    private static final Logger logger = Logger.getLogger(AccessorSparseUtils.class.getName());

    private AccessorSparseUtils() {
    }

    private static int[] extractIndices(AccessorData data, int count) {
        int[] indices = new int[data.getNumElements()];
        int previous = -1;
        for (int i = 0; i < indices.length; ++i) {
            int index = switch (data) {
                case AccessorByteData bytes -> bytes.getInt(i, 0);
                case AccessorShortData shorts -> shorts.getInt(i, 0);
                case AccessorIntData ints -> ints.get(i, 0);
                default -> throw new IllegalArgumentException("Invalid sparse index type");
            };
            if (index <= previous || index >= count) throw new IllegalArgumentException("Invalid sparse index " + index);
            indices[i] = previous = index;
        }
        return indices;
    }

    public static void substituteAccessorData(AccessorData denseAccessorData, AccessorData baseAccessorData, AccessorData sparseIndicesAccessorData, AccessorData sparseValuesAccessorData) {
        int count = denseAccessorData.getNumElements();
        int components = denseAccessorData.getNumComponentsPerElement();
        if (sparseIndicesAccessorData.getNumComponentsPerElement() != 1
                || sparseIndicesAccessorData.getNumElements() > count
                || sparseValuesAccessorData.getNumElements() != sparseIndicesAccessorData.getNumElements()
                || sparseValuesAccessorData.getNumComponentsPerElement() != components
                || baseAccessorData != null && (baseAccessorData.getNumElements() != count
                || baseAccessorData.getNumComponentsPerElement() != components)) {
            throw new IllegalArgumentException("Incompatible sparse accessor dimensions");
        }
        int[] indices = extractIndices(sparseIndicesAccessorData, count);
        Class<?> componentType = denseAccessorData.getComponentType();
        if (componentType == Byte.TYPE) {
            AccessorByteData sparseValuesAccessorByteData = (AccessorByteData) sparseValuesAccessorData;
            AccessorByteData baseAccessorByteData = (AccessorByteData) baseAccessorData;
            AccessorByteData denseAccessorByteData = (AccessorByteData) denseAccessorData;
            AccessorSparseUtils.substituteByteAccessorData(denseAccessorByteData, baseAccessorByteData, indices, sparseValuesAccessorByteData);
        } else if (componentType == Short.TYPE) {
            AccessorShortData sparseValuesAccessorShortData = (AccessorShortData) sparseValuesAccessorData;
            AccessorShortData baseAccessorShortData = (AccessorShortData) baseAccessorData;
            AccessorShortData denseAccessorShortData = (AccessorShortData) denseAccessorData;
            AccessorSparseUtils.substituteShortAccessorData(denseAccessorShortData, baseAccessorShortData, indices, sparseValuesAccessorShortData);
        } else if (componentType == Integer.TYPE) {
            AccessorIntData sparseValuesAccessorIntData = (AccessorIntData) sparseValuesAccessorData;
            AccessorIntData baseAccessorIntData = (AccessorIntData) baseAccessorData;
            AccessorIntData denseAccessorIntData = (AccessorIntData) denseAccessorData;
            AccessorSparseUtils.substituteIntAccessorData(denseAccessorIntData, baseAccessorIntData, indices, sparseValuesAccessorIntData);
        } else if (componentType == Float.TYPE) {
            AccessorFloatData sparseValuesAccessorFloatData = (AccessorFloatData) sparseValuesAccessorData;
            AccessorFloatData baseAccessorFloatData = (AccessorFloatData) baseAccessorData;
            AccessorFloatData denseAccessorFloatData = (AccessorFloatData) denseAccessorData;
            AccessorSparseUtils.substituteFloatAccessorData(denseAccessorFloatData, baseAccessorFloatData, indices, sparseValuesAccessorFloatData);
        } else {
            logger.warning("Invalid component type for accessor: " + componentType);
        }
    }

    private static void substituteByteAccessorData(AccessorByteData denseAccessorData, AccessorByteData baseAccessorData, int[] indices, AccessorByteData sparseValuesAccessorData) {
        int numElements = denseAccessorData.getNumElements();
        int numComponentsPerElement = denseAccessorData.getNumComponentsPerElement();
        if (baseAccessorData != null) {
            for (int e = 0; e < numElements; ++e) {
                for (int c = 0; c < numComponentsPerElement; ++c) {
                    byte value = baseAccessorData.get(e, c);
                    denseAccessorData.set(e, c, value);
                }
            }
        }
        for (int i = 0; i < indices.length; ++i) {
            int targetElementIndex = indices[i];
            for (int c = 0; c < numComponentsPerElement; ++c) {
                byte substitution = sparseValuesAccessorData.get(i, c);
                denseAccessorData.set(targetElementIndex, c, substitution);
            }
        }
    }

    private static void substituteShortAccessorData(AccessorShortData denseAccessorData, AccessorShortData baseAccessorData, int[] indices, AccessorShortData sparseValuesAccessorData) {
        int numElements = denseAccessorData.getNumElements();
        int numComponentsPerElement = denseAccessorData.getNumComponentsPerElement();
        if (baseAccessorData != null) {
            for (int e = 0; e < numElements; ++e) {
                for (int c = 0; c < numComponentsPerElement; ++c) {
                    short value = baseAccessorData.get(e, c);
                    denseAccessorData.set(e, c, value);
                }
            }
        }
        for (int i = 0; i < indices.length; ++i) {
            int targetElementIndex = indices[i];
            for (int c = 0; c < numComponentsPerElement; ++c) {
                short substitution = sparseValuesAccessorData.get(i, c);
                denseAccessorData.set(targetElementIndex, c, substitution);
            }
        }
    }

    private static void substituteIntAccessorData(AccessorIntData denseAccessorData, AccessorIntData baseAccessorData, int[] indices, AccessorIntData sparseValuesAccessorData) {
        int numElements = denseAccessorData.getNumElements();
        int numComponentsPerElement = denseAccessorData.getNumComponentsPerElement();
        if (baseAccessorData != null) {
            for (int e = 0; e < numElements; ++e) {
                for (int c = 0; c < numComponentsPerElement; ++c) {
                    int value = baseAccessorData.get(e, c);
                    denseAccessorData.set(e, c, value);
                }
            }
        }
        for (int i = 0; i < indices.length; ++i) {
            int targetElementIndex = indices[i];
            for (int c = 0; c < numComponentsPerElement; ++c) {
                int substitution = sparseValuesAccessorData.get(i, c);
                denseAccessorData.set(targetElementIndex, c, substitution);
            }
        }
    }

    private static void substituteFloatAccessorData(AccessorFloatData denseAccessorData, AccessorFloatData baseAccessorData, int[] indices, AccessorFloatData sparseValuesAccessorData) {
        int numElements = denseAccessorData.getNumElements();
        int numComponentsPerElement = denseAccessorData.getNumComponentsPerElement();
        if (baseAccessorData != null) {
            for (int e = 0; e < numElements; ++e) {
                for (int c = 0; c < numComponentsPerElement; ++c) {
                    float value = baseAccessorData.get(e, c);
                    denseAccessorData.set(e, c, value);
                }
            }
        }
        for (int i = 0; i < indices.length; ++i) {
            int targetElementIndex = indices[i];
            for (int c = 0; c < numComponentsPerElement; ++c) {
                float substitution = sparseValuesAccessorData.get(i, c);
                denseAccessorData.set(targetElementIndex, c, substitution);
            }
        }
    }
}
