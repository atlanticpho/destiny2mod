package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Golden's two-segment display arm follows its original FP gun root.
 * Source gun placement is an input, never the result of an MC palm offset.
 * Shoulder, segment lengths and the source elbow plane/twist are retained.
 * This is an explicit MC skin adapter, not a recovered native actor IK input.
 */
final class NativeHunterGoldenFpPose {
    record Placement(NativeGuardianFPAssets.Pose arm,Vector3f root,Quaternionf rotation,
                     Vector3f grip,boolean reachable) {}

    static Placement place(NativeGuardianFPAssets.Pose source,Vector3f socketOffsetBlocks,
                           Quaternionf socketRotation,Vector3f gripInRootBlocks) {
        var upper=new Quaternionf(source.upper());var lower=new Quaternionf(upper).mul(source.elbow());
        var shoulder=new Vector3f(source.shoulder()).div(16);
        var elbow=upper.transform(new Vector3f(0,source.upperLength()/16,0)).add(shoulder);
        var wrist=lower.transform(new Vector3f(0,source.lowerLength()/16,0)).add(elbow);
        var root=lower.transform(new Vector3f(socketOffsetBlocks)).add(wrist);
        var rotation=new Quaternionf(lower).mul(socketRotation);
        var grip=rotation.transform(new Vector3f(gripInRootBlocks)).add(root);
        var delta=new Vector3f(grip).sub(shoulder).mul(16);float distance=delta.length();
        float a=source.upperLength(),b=source.lowerLength()*1.25f;
        if(!delta.isFinite()||!Float.isFinite(distance)||distance<1e-6f
                ||distance> a+b+1e-4f||distance<Math.abs(a-b)-1e-4f)
            return new Placement(source,root,rotation,grip,false);
        var direction=delta.div(distance);
        var pole=upper.transform(new Vector3f(0,1,0));pole.fma(-pole.dot(direction),direction);
        if(pole.lengthSquared()<1e-10f){
            pole=upper.transform(new Vector3f(0,0,1));pole.fma(-pole.dot(direction),direction);
            if(pole.lengthSquared()<1e-10f){pole=upper.transform(new Vector3f(1,0,0));pole.fma(-pole.dot(direction),direction);}
        }
        pole.normalize();
        float reach=Math.clamp(distance,Math.abs(a-b)+1e-5f,a+b-1e-5f);
        float along=(a*a-b*b+reach*reach)/(2*reach);
        float height=(float)Math.sqrt(Math.max(0,a*a-along*along));
        var u=new Vector3f(direction).mul(along).fma(height,pole);
        var l=new Vector3f(direction).mul(reach).sub(u);
        var fittedUpper=align(upper,u);var fittedLower=align(lower,l);
        var handWorld=new Quaternionf(lower).mul(source.wrist());
        var fitted=new NativeGuardianFPAssets.Pose(new Vector3f(source.shoulder()),fittedUpper,
            new Quaternionf(fittedUpper).invert().mul(fittedLower),a,source.lowerLength(),
            new Quaternionf(fittedLower).invert().mul(handWorld));
        return new Placement(fitted,root,rotation,grip,true);
    }
    private static Quaternionf align(Quaternionf source,Vector3f direction){
        var y=new Vector3f(direction).normalize();var z=source.transform(new Vector3f(0,0,1));
        z.fma(-z.dot(y),y);
        if(z.lengthSquared()<1e-10f){z=source.transform(new Vector3f(1,0,0));z.fma(-z.dot(y),y);}
        z.normalize();var x=new Vector3f(y).cross(z).normalize();z.set(x).cross(y).normalize();
        return new Quaternionf().setFromNormalized(new Matrix3f(x,y,z));
    }
    private NativeHunterGoldenFpPose(){}
}
