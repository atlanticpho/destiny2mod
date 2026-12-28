package com.atlanticpho.destiny2mod.client.render;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/** The current source AA250 and 9F7BD0 top-down field views. Coordinates are
 * source Z-up units in the actual common cast space, not Minecraft blocks. */
final class NativeSolarWorldFieldProjection {
    record View(Matrix4f view,Matrix4f projection,float[] mapping) {
        Matrix4fc viewMatrix(){return view;}
        Matrix4fc projectionMatrix(){return projection;}
        @Override public Matrix4f view(){return new Matrix4f(view);}
        @Override public Matrix4f projection(){return new Matrix4f(projection);}
        @Override public float[] mapping(){return mapping.clone();}
    }

    static View force(float[] eye,Matrix4f sourceInverseView,NativeSolarOriginalMath math){
        float x=-sourceInverseView.m20(),y=-sourceInverseView.m21();
        float square=y*y+x*x;
        // AA250 calls 9B12A0. 39670 initializes its runtime tolerance
        // from21A4550; the cold image's zero at3034920 is not that value.
        // The accepted branch uses SQRTPS and DIVPS, not RSQRTPS.
        if(square<=Float.intBitsToFloat(0x38d1b717)){x=1f;y=0f;}
        else{float inverse=1f/math.squareRoot(square);x*=inverse;y*=inverse;}
        return view(eye,eye[0]+8f*x,eye[1]+8f*y,8f);
    }

    static View water(float[] eye,Matrix4fc sourceInverseView,NativeSolarOriginalMath math){
        float x=-sourceInverseView.m20(),y=-sourceInverseView.m21();
        float square=y*y+x*x,estimate=math.reciprocalSqrtEstimate(square);
        float halfSquare=.5f*square;
        float correction=estimate*estimate;correction*=halfSquare;
        float inverse=.5f-correction;inverse*=estimate;inverse+=estimate;
        if(Float.isNaN(inverse))inverse=estimate;
        // 9F7BD0 masks positive infinity before applying the 9.5-unit lead.
        if(inverse==Float.POSITIVE_INFINITY){x=0f;y=0f;}
        else{x*=inverse;y*=inverse;}
        return view(eye,eye[0]+9.5f*x,eye[1]+9.5f*y,10f);
    }

    private static View view(float[] eye,float x,float y,float halfSpan){
        float z=eye[2]+20f;
        var view=new Matrix4f().lookAt(x,y,z,x,y,z-1f,1,0,0);
        // 29A8D0 -> 299D10 retains these exact source clip distances.
        var projection=new Matrix4f().ortho(-halfSpan,halfSpan,-halfSpan,halfSpan,
                Float.intBitsToFloat(0x3e19999a),Float.intBitsToFloat(0x475ac000),true);
        float inverseSpan=1f/(halfSpan+halfSpan);
        return new View(view,projection,new float[]{x+halfSpan,y+halfSpan,inverseSpan,inverseSpan});
    }
    private NativeSolarWorldFieldProjection(){}
}
