package com.atlanticpho.destiny2mod.client.render;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** SK2999 D5D579: mix camera poses (shortest-path nlerp), then invert.
 * Input/output use MC view matrices. No weapon-specific offsets.
 */
public final class NativeCameraPose {
    private NativeCameraPose() {}
    public static void interpolate(Matrix4f fromView, Matrix4f toView, Matrix4f result, float weight) {
        float t=Math.clamp(weight,0f,1f);
        if(t==0){result.set(fromView);return;}
        if(t==1){result.set(toView);return;}
        var from=new Matrix4f(fromView).invert();
        var to=new Matrix4f(toView).invert();
        var position=from.getTranslation(new Vector3f()).lerp(to.getTranslation(new Vector3f()),t);
        var rotation=from.getUnnormalizedRotation(new Quaternionf()).normalize()
            .nlerp(to.getUnnormalizedRotation(new Quaternionf()).normalize(),t);
        var scale=from.getScale(new Vector3f()).lerp(to.getScale(new Vector3f()),t);
        result.translationRotateScale(position,rotation,scale).invert();
    }
}
