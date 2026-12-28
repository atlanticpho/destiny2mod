package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.GuardianSocketFrames.Point;
import java.util.Optional;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/** Pure homogeneous projection bridge. It aligns screen endpoints; it supplies no world depth. */
public final class GuardianProjection {
    private static final float EPSILON=1e-5f;

    public static boolean sameFrame(long worldFrame,long socketFrame,long currentFrame) {
        return currentFrame>=0&&worldFrame==currentFrame&&socketFrame==currentFrame;
    }
    public static Optional<Matrix4f> inverse(Matrix4fc matrix) {
        return Optional.ofNullable(inverted(matrix));
    }
    private static Matrix4f inverted(Matrix4fc matrix) {
        if(matrix==null||!matrix.isFinite()||Math.abs(matrix.determinant())<1e-8f)return null;
        var inverse=new Matrix4f(matrix).invert();
        return inverse.isFinite()?inverse:null;
    }
    private static Vector4f vector(Point p) { return new Vector4f((float)p.x(),(float)p.y(),(float)p.z(),1); }
    private static boolean visibleDepth(Vector4f clip) {
        // Keep offscreen X/Y valid: the renderer clips the beam at the sides of the viewport.
        return clip.isFinite()&&clip.w>EPSILON&&clip.z>-clip.w+EPSILON&&clip.z<=clip.w;
    }
    public static boolean inFrontOfNearPlane(Point cameraPoint,Matrix4fc projection) {
        return cameraPoint!=null&&cameraPoint.finite()&&cameraPoint.z()<-EPSILON
            &&projection!=null&&projection.isFinite()&&visibleDepth(vector(cameraPoint).mul(projection));
    }

    /**
     * Ph^-1 * Pw * V * worldRelative, followed by the homogeneous divide.
     * Pw is the captured full world projection (including bob), Ph is the active hand projection.
     */
    public static Optional<Point> worldEndpointInHandProjection(Point worldRelative,Matrix4fc worldView,
                                                               Matrix4fc worldProjection,Matrix4fc handProjection) {
        if(worldRelative==null||!worldRelative.finite()||worldView==null||!worldView.isFinite()
            ||Math.abs(worldView.determinant())<1e-8f||worldProjection==null||!worldProjection.isFinite()
            ||Math.abs(worldProjection.determinant())<1e-8f)return Optional.empty();
        var inverseHand=inverse(handProjection);if(inverseHand.isEmpty())return Optional.empty();
        var camera=vector(worldRelative).mul(worldView);
        if(!camera.isFinite()||camera.w<=EPSILON||camera.z>=-EPSILON)return Optional.empty();
        var clip=camera.mul(worldProjection);
        if(!visibleDepth(clip))return Optional.empty();
        var hand=clip.mul(inverseHand.get());
        if(!hand.isFinite()||hand.w<=EPSILON)return Optional.empty();
        Point result=new Point(hand.x/hand.w,hand.y/hand.w,hand.z/hand.w);
        return inFrontOfNearPlane(result,handProjection)?Optional.of(result):Optional.empty();
    }
    // Render-pass snapshot. Capture mutable event matrices immediately, but only
    // invert on the first socket that uses them. Cache invalid results too.
    private final Matrix4f captured=new Matrix4f();
    private Optional<Matrix4fc> resolved;
    public GuardianProjection() {}
    public boolean capture(Matrix4fc matrix){
        captured.set(matrix);
        resolved=null;
        return captured.isFinite();
    }
    public Optional<Matrix4fc> currentInverse(){
        if(resolved==null)resolved=Optional.ofNullable(inverted(captured));
        return resolved;
    }
}
