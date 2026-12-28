package com.atlanticpho.destiny2mod.client.animation;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Golden MC upper-skin connection only. Original shoulder cap and new elbow
 * are exact endpoints; the original lower surface, gun and UVs are untouched. */
public final class NativeHunterGoldenUpperBridge {
    public static Matrix4f capFrame(Quaternionf originalUpper,Vector3f shoulderShift,
                                    Quaternionf currentUpper,Vector3f actualScale){
        return new Matrix4f().rotate(currentUpper).scale(actualScale).invert()
            .translate(new Vector3f(shoulderShift).negate()).rotate(originalUpper).scale(actualScale);
    }
    public static Vector3f position(Vector3f original,float capY,Matrix4f capFrame,Matrix4f elbowFrame){
        return position(original,capY,capFrame,elbowFrame,new Vector3f(),new Vector3f());
    }
    public static Vector3f position(Vector3f original,float capY,Matrix4f capFrame,Matrix4f elbowFrame,Vector3f dest,Vector3f secondary){
        float weight=Math.clamp((original.y-capY)/(4-capY),0,1);
        elbowFrame.transformPosition(secondary.set(original));
        return capFrame.transformPosition(dest.set(original)).lerp(secondary,weight);
    }
    private NativeHunterGoldenUpperBridge(){}
}
