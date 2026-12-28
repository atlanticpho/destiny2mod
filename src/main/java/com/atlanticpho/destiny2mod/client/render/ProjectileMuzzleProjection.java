package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.GuardianProjection;
import java.util.Optional;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** The rendered hand and projectile use different projection matrices. */
public final class ProjectileMuzzleProjection {
    private final GuardianProjection projection=new GuardianProjection(),view=new GuardianProjection();

    public boolean capture(Matrix4fc worldProjection,Matrix4fc worldView) {
        boolean finite=projection.capture(worldProjection);
        return view.capture(worldView)&&finite;
    }
    public Optional<Matrix4fc> inverseView(){return view.currentInverse();}
    public Optional<Vector3f> worldOffset(Matrix4fc handCamera,Matrix4fc handProjection){
        return project(handCamera,handProjection,projection.currentInverse(),inverseView());
    }

    /** Match screen X/Y while retaining physical hand-camera depth, then undo world view. */
    public static Optional<Vector3f> worldOffset(Matrix4fc modelToHandCamera,Matrix4fc handProjection,
                                                Matrix4fc worldProjection,Matrix4fc worldView) {
        return project(modelToHandCamera,handProjection,GuardianProjection.inverse(worldProjection),GuardianProjection.inverse(worldView));
    }

    private static Optional<Vector3f> project(Matrix4fc modelToHandCamera,Matrix4fc handProjection,
            Optional<? extends Matrix4fc> inverseProjection,Optional<? extends Matrix4fc> inverseView) {
        if(modelToHandCamera==null || handProjection==null || !modelToHandCamera.isFinite() || !handProjection.isFinite())
            return Optional.empty();
        if(inverseProjection.isEmpty() || inverseView.isEmpty())return Optional.empty();
        var camera=new Vector4f(0,0,0,1).mul(modelToHandCamera);
        if(!camera.isFinite()||camera.w<=1e-5f||camera.z/camera.w>=-.05f)return Optional.empty();
        var clip=new Vector4f(camera).mul(handProjection);
        if(!clip.isFinite() || clip.w<=1e-5f || clip.z<=-clip.w || clip.z>clip.w)return Optional.empty();
        // Hand rendering can compress the depth range. Transferring its NDC Z into
        // the world's projection collapses a 1.8-block barrel to ~0.11 blocks.
        // Unproject two points along the screen ray and intersect the measured
        // camera-depth plane; this also supports bob/roll and asymmetric lenses.
        float x=clip.x/clip.w,y=clip.y/clip.w,depth=camera.z/camera.w;
        var near=new Vector4f(x,y,-.5f,1).mul(inverseProjection.get());
        var far=new Vector4f(x,y,.5f,1).mul(inverseProjection.get());
        if(!near.isFinite()||!far.isFinite()||Math.abs(near.w)<1e-5f||Math.abs(far.w)<1e-5f)return Optional.empty();
        near.div(near.w);far.div(far.w);
        float dz=far.z-near.z;
        if(Math.abs(dz)<1e-7f)return Optional.empty();
        float t=(depth-near.z)/dz;
        var world=new Vector4f(near.x+(far.x-near.x)*t,near.y+(far.y-near.y)*t,depth,1).mul(inverseView.get());
        if(!world.isFinite() || world.w<=1e-5f)return Optional.empty();
        return Optional.of(new Vector3f(world.x/world.w,world.y/world.w,world.z/world.w));
    }
}
