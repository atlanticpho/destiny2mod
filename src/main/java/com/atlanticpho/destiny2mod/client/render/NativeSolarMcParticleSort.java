package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Comparator;
import java.util.function.ToIntFunction;

/** The owned source key, with an explicit MC visibility input and ordering.
 * 212C60 copies visible-record distance to view-record14; 212F90 subtracts
 * CPU130; B218D0 quantizes the result and stores CPU151 in bits26..27.
 * MC supplies distance to its actual bounds center and stable far-to-near
 * transparency ordering. Native scene culling and sorting pools are not
 * dependencies of a grenade. Equal keys keep publication order.
 */
final class NativeSolarMcParticleSort {
    static int key(byte[] originalCpu,NativeSolarSourceInputs.Bounds bounds,float[] eye,
                   NativeSolarOriginalMath math) {
        return key(ByteBuffer.wrap(originalCpu).order(ByteOrder.LITTLE_ENDIAN),bounds,eye,math);
    }
    static int key(ByteBuffer source,NativeSolarSourceInputs.Bounds bounds,float[] eye,
                   NativeSolarOriginalMath math) {
        if(source.limit()<0x152||eye.length<3||bounds==null||math==null)
            throw new IllegalArgumentException("Actual particle bounds, camera and source key fields required");
        // Every one of the105 owned CPU definitions selects the actual scene
        // distance branch. A newly owned fixed-distance branch must be explicit.
        if(Byte.toUnsignedInt(source.get(0xe2))!=0xff)
            throw new IllegalArgumentException("Unowned source fixed sort-distance selector");
        float x=bounds.x()-eye[0],y=bounds.y()-eye[1],z=bounds.z()-eye[2];
        float distance=math.squareRoot(x*x+y*y+z*z);
        float value=distance-source.getFloat(0x130);
        if(!Float.isFinite(value))throw new IllegalArgumentException("Finite actual particle sort distance required");
        if(value<0)value=0;
        if(value>=65535)value=65535;
        int quantized=(int)(value*1024.0f);
        return (quantized&0x03ffffff)|((source.get(0x151)&3)<<26);
    }
    static <T> Comparator<T> backToFront(ToIntFunction<T> key) {
        return (left,right)->Integer.compareUnsigned(key.applyAsInt(right),key.applyAsInt(left));
    }
    private NativeSolarMcParticleSort(){}
}
