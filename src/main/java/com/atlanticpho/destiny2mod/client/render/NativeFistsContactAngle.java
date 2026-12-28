package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.List;
import java.util.HexFormat;

/** Actual nonnull source3F29 at B94E W2+148. The current17222E4..23F8
 * reader multiplies target.weight28 by this original view-direction curve.
 * MC supplies its actual candidate view; native view-index identity is separate. */
final class NativeFistsContactAngle {
    record ActualView(float[] sourcePosition,float[] sourceForward){ActualView{if(sourcePosition.length!=4||sourceForward.length!=4)throw new IllegalArgumentException("Actual source view float4 required");sourcePosition=sourcePosition.clone();sourceForward=sourceForward.clone();}}
    private static final byte[] CODE=HexFormat.of().parseHex("4a00290042004201152a2a290045022a29004c00");
    private static final List<NativeSolarNamedGraph.Vec4> CONSTANTS=List.of(new NativeSolarNamedGraph.Vec4(0x3F000000,0x00000000,0x00000000,0x00000000),
        new NativeSolarNamedGraph.Vec4(0x3F000000,0x00000000,0x00000000,0x00000000),
        new NativeSolarNamedGraph.Vec4(0x3F2A7EA6,0x427CB2F0,0x00000000,0x00000000),
        new NativeSolarNamedGraph.Vec4(0x3F804FF4,0xC3302B22,0x00000000,0x00000000),
        new NativeSolarNamedGraph.Vec4(0x00000000,0x4322D012,0x00000000,0x00000000),
        new NativeSolarNamedGraph.Vec4(0x3D4CCCCD,0xC24346AA,0x3F800000,0x3F800000),
        new NativeSolarNamedGraph.Vec4(0x00000000,0x3F49E11A,0x3F800000,0x3F800000));
    static float factor(int sequence,int work,float[] actualQueryOrigin,ActualView actual,NativeSolarFloatMath math){
        if(sequence!=0x80C3B94E||work!=2)return 1f; // All five other source148 pointers are actually null.
        float[] p=actual.sourcePosition(),forward=actual.sourceForward();
        float[] direction=NativeSolarSpawnTransform.normalizedOr(new float[]{actualQueryOrigin[0]-p[0],actualQueryOrigin[1]-p[1],actualQueryOrigin[2]-p[2],0},forward,math);
        float dot=forward[0]*direction[0]+forward[1]*direction[1];dot+=forward[2]*direction[2];final float value=dot;
        float[] result=NativeSolarGraphExpressions.evaluate(CODE,CONSTANTS,index->{if(index!=0)throw new IllegalArgumentException("Different original3F29 input");return new float[]{value,value,value,value};});
        for(float lane:result)if(!Float.isFinite(lane))return 0f;
        return result[0];
    }
    private NativeFistsContactAngle(){}
}
