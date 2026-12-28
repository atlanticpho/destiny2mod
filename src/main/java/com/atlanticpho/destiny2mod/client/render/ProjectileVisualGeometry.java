package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Render-only geometry. None of these helpers authorizes a hit or moves a bullet. */
public final class ProjectileVisualGeometry {
    private ProjectileVisualGeometry() {}

    public static Vec3 frameTarget(Vec3 eye,Vec3 forward,double range) {
        return eye.add(forward.normalize().scale(range));
    }

    /** The actual center ray, including this frame's camera/recoil/projection. */
    public static Vec3 frameForward(Matrix4f projection,Matrix4f view,Vec3 fallback) {
        var inverse=new Matrix4f(projection).mul(view);
        float determinant=inverse.determinant();
        if(!Float.isFinite(determinant)||Math.abs(determinant)<1e-12)return fallback.normalize();
        inverse.invert();
        var near=inverse.transformProject(new Vector3f(0,0,-1));
        var far=inverse.transformProject(new Vector3f(0,0,1));
        var direction=far.sub(near);
        if(!direction.isFinite()||direction.lengthSquared()<1e-12)return fallback.normalize();
        return new Vec3(direction.normalize());
    }

    /** Finite camera-facing strip basis, including a camera exactly on the axis. */
    public static Vec3 ribbonSide(Vec3 eye,Vec3 from,Vec3 to) {
        var ray=to.subtract(from);double length=ray.length();
        if(length==0)return new Vec3(1,0,0);
        var axis=ray.scale(1/length);
        var side=eye.subtract(from.add(to).scale(.5)).cross(axis);
        if(side.lengthSqr()<1e-8){
            var reference=Math.abs(axis.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0);
            side=reference.cross(axis);
        }
        return side.normalize();
    }

    /** Source VS angular fade; the host singularity fallback must not widen it. */
    public static float angularFade(Vec3 eye,Vec3 point,Vec3 axis,float start,float span) {
        var view=eye.subtract(point).normalize();
        double a=Math.cos(Math.toRadians(start)),b=Math.cos(Math.toRadians(start+span));
        double numerator=Math.abs(view.dot(axis.normalize()))-a;
        return b==a?(numerator>0?1:0):(float)Math.clamp(numerator/(b-a),0,1);
    }

    /** Tessellate geometry, not particle births. Preserve the 20 Hz source samples. */
    public static int subdivisions(double distance) {
        return Math.clamp((int)Math.ceil(distance/.5),1,64);
    }
}
