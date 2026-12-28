package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Objects;

/** Current245114 D84570/41B640 with the actual Work4 location arrays.
 * MC supplies those arrays; it supplies neither an actor AABB nor an invented
 * effect radius. Native allocator/pool identities remain outside this bridge. */
final class NativeFistsSourceBounds {
    private static final float RELATIVE_MARGIN=Float.intBitsToFloat(0x3727C5AC);
    private static final float MINIMUM_MARGIN=Float.intBitsToFloat(0x3C23D70A);

    /** Owned MC creation envelope0, with the actual D84B50 source copies.
     * This does not claim original actor/compound registry classifications. */
    static int creationFlags(NativeSolarSourceAssets.Cpu cpu) {
        var raw=source(cpu);
        int flags=(raw.getInt(0x44)&8)!=0?1<<8:0;
        if(Byte.toUnsignedInt(raw.get(0x154))==6)flags|=1<<9;
        if(raw.getInt(0x108)>0)flags|=1<<4;
        return flags;
    }

    static NativeSolarSourceInputs.Bounds current(NativeSolarSourceAssets.Cpu cpu,
            NativeSolarParticleLocations.Bound actual,NativeSolarFloatMath math) {
        return current(cpu,actual,null,math);
    }
    static boolean usesDerivedEndpoints(NativeSolarParticleLocations.Source source){
        return source.geometry()==6&&(source.endpointA()>=source.initialCount()||source.endpointB()>=source.initialCount());
    }
    static boolean hasDerivedEndpoints(NativeSolarParticleLocations.Source source,NativeSolarParticleCpu.State state){
        return !usesDerivedEndpoints(source)||
                (source.endpointA()<source.initialCount()||state.originalTransform(source.endpointA())!=null)
                &&(source.endpointB()<source.initialCount()||state.originalTransform(source.endpointB())!=null);
    }
    static NativeSolarSourceInputs.Bounds current(NativeSolarSourceAssets.Cpu cpu,
            NativeSolarParticleLocations.Bound actual,NativeSolarParticleCpu.State state,NativeSolarFloatMath math) {
        Objects.requireNonNull(actual,"Actual Work4 location arrays required");
        Objects.requireNonNull(math,"Original SQRTSS binding required");
        var layout=actual.source();
        if(layout.geometry()==6) {
            // D846A4..D846FD uses the two direct physical metadata selectors,
            // not the birth span or a duplicated first endpoint.
            var first=first(actual,state,layout.endpointA());
            var second=first(actual,state,layout.endpointB());
            return include(point(first),second,math);
        }
        List<NativeSolarWork33.Pose> poses=actual.inputLocations().get(layout.birthSelector());
        if(poses.isEmpty())throw new IllegalStateException("Actual selected bounds array is absent");
        var result=point(poses.getFirst().positionScale());
        for(int i=1;i<poses.size();i++)result=include(result,poses.get(i).positionScale(),math);
        return result;
    }

    private static float[] first(NativeSolarParticleLocations.Bound actual,NativeSolarParticleCpu.State state,int slot) {
        if(slot>=actual.source().totalCount())throw new IllegalArgumentException("Original physical endpoint exceeds complete location layout");
        if(slot>=actual.inputLocations().size())
            return Objects.requireNonNull(Objects.requireNonNull(state,"Derived endpoint owner required").originalTransform(slot),"Derived endpoint has not been produced").position();
        var rows=actual.inputLocations().get(slot);
        if(rows.isEmpty())throw new IllegalStateException("Actual geometry6 endpoint is absent");
        return rows.getFirst().positionScale();
    }
    private static NativeSolarSourceInputs.Bounds point(float[] actual) {
        return new NativeSolarSourceInputs.Bounds(actual[0],actual[1],actual[2],0);
    }
    private static NativeSolarSourceInputs.Bounds include(NativeSolarSourceInputs.Bounds old,float[] point,NativeSolarFloatMath math) {
        // 41B640 ordered float32 SIMD operations; the .5 vector and W mask
        // come from current396E0/39820 immutable CRT initializers.
        float dx=old.x()-point[0],dy=old.y()-point[1],dz=old.z()-point[2];
        float square=dy*dy+dx*dx;square+=dz*dz;
        if(!(old.radius()*old.radius()<square))return old;
        float length=math.squareRoot(square),sum=length+old.radius(),half=sum*.5f;
        float margin=Math.max(sum*RELATIVE_MARGIN,MINIMUM_MARGIN);
        float x=(half*dx)/length+point[0];
        float y=(half*dy)/length+point[1];
        float z=(half*dz)/length+point[2];
        return new NativeSolarSourceInputs.Bounds(x,y,z,margin+half);
    }
    private static ByteBuffer source(NativeSolarSourceAssets.Cpu cpu) {
        var raw=Objects.requireNonNull(cpu).sourceView();
        if(raw.capacity()<0x155)throw new IllegalArgumentException("Actual current CPU header required");
        return raw;
    }
    private NativeFistsSourceBounds(){}
}
