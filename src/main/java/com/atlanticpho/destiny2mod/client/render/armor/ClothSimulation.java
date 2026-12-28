package com.atlanticpho.destiny2mod.client.render.armor;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import java.util.*;

/** Shared-node cloth lattice. Physics runs in world axes relative to the player to retain precision. */
public final class ClothSimulation {
    public record Capsule(Vector3f a,Vector3f b,float radius,float dx,float dy,float dz,float squared) {
        public Capsule(Vector3f a,Vector3f b,float radius){this(a,b,radius,b.x-a.x,b.y-a.y,b.z-a.z,b.distanceSquared(a));}
    }
    private record Link(int a,int b,float length,float stiffness) {}
    private final int rows,cols;private final boolean robe;private final Vector3f[] rest,points,previous,targets,predicted;
    private final List<Link> links=new ArrayList<>();
    private Matrix4f lastFrame;
    private double time=Double.NaN;private float accumulator;
    public ClothSimulation(int rows,int cols,boolean closed,List<Vector3f> rest) {
        this.rows=rows;this.cols=cols;this.robe=closed;this.rest=rest.stream().map(Vector3f::new).toArray(Vector3f[]::new);
        points=new Vector3f[rest.size()];previous=new Vector3f[rest.size()];
        for(int i=0;i<points.length;i++){points[i]=new Vector3f();previous[i]=new Vector3f();}
        targets=new Vector3f[points.length];predicted=new Vector3f[points.length];
        for(int i=0;i<points.length;i++){targets[i]=new Vector3f();predicted[i]=new Vector3f();}
        for(int r=0;r<rows;r++)for(int c=0;c<cols;c++) {
            int i=r*cols+c,next=r*cols+(c+1)%cols;
            if(r>0&&(c+1<cols||closed))add(i,next,1);
            if(r+1<rows){add(i,i+cols,1);if(c+1<cols||closed){add(i,next+cols,.5f);add(next,i+cols,.5f);}}
            if(r+2<rows)add(i,i+2*cols,.65f);
        }
    }
    private void add(int a,int b,float stiffness){links.add(new Link(a,b,rest[a].distance(rest[b]),stiffness));}
    public Vector3f[] positions(){return points;}
    public void update(double now,Vector3f originDelta,Matrix4f frame,List<Capsule> capsules,Vector3f wind,boolean grounded) {
        double elapsed=now-time;
        if(!Double.isFinite(time)||elapsed<0||elapsed>.4||originDelta.lengthSquared()>16) {reset(now,frame);return;}
        if(elapsed<1e-6)return; // Shadow/outline passes must not integrate physics twice.
        time=now;
        for(int i=0;i<points.length;i++){points[i].sub(originDelta);previous[i].sub(originDelta);}
        lastFrame.m30(lastFrame.m30()-originDelta.x).m31(lastFrame.m31()-originDelta.y).m32(lastFrame.m32()-originDelta.z);
        // Thick garments mostly follow the wearer; retain only a small inertial lag.
        Matrix4f follow=new Matrix4f(frame).mul(new Matrix4f(lastFrame).invert());
        float carry=robe?.72f:.48f; // Fraction of this frame's incremental transform, not a time-scaled force.
        var scratch=new Vector3f();
        for(int i=cols;i<points.length;i++) {
            points[i].lerp(scratch.set(points[i]).mulPosition(follow),carry);
            previous[i].lerp(scratch.set(previous[i]).mulPosition(follow),carry);
        }
        accumulator+=Math.min((float)elapsed,.1f);
        final float step=1f/60;

        int count=Math.min(6,(int)(accumulator/step));accumulator-=count*step;
        if(count==0){pin(frame);lastFrame.set(frame);return;}
        var q0=lastFrame.getUnnormalizedRotation(new Quaternionf());var q1=frame.getUnnormalizedRotation(new Quaternionf());
        var t0=lastFrame.getTranslation(new Vector3f());var t1=frame.getTranslation(new Vector3f());
        var s0=lastFrame.getScale(new Vector3f());var s1=frame.getScale(new Vector3f());
        float scale=s1.length()/(float)Math.sqrt(3);
        var rotation=new Quaternionf();var translation=new Vector3f();var scaling=new Vector3f();
        var current=new Matrix4f();var acceleration=new Vector3f(wind).add(0,-3,0);
        for(int sub=0;sub<count;sub++) {
            float mix=(sub+1f)/count;
            current.translationRotateScale(translation.set(t0).lerp(t1,mix),rotation.set(q0).slerp(q1,mix),scaling.set(s0).lerp(s1,mix));
            for(int i=0;i<rest.length;i++)targets[i].set(rest[i]).mulPosition(current);

            for(int i=cols;i<points.length;i++) {
                var p=points[i];var target=targets[i];
                var velocity=scratch.set(p).sub(previous[i]).mul(robe?.75f:.85f);
                if(velocity.lengthSquared()>.035f*.035f)velocity.normalize(.035f);
                previous[i].set(p);
                p.add(velocity).fma(step*step,acceleration).fma(step*step*(robe?55:38),scratch.set(target).sub(p));
                predicted[i].set(p);
            }
            for(int pass=0;pass<12;pass++) {
                for(int i=0;i<cols;i++)points[i].set(targets[i]);
                for(var link:links) {
                    var pa=points[link.a];var pb=points[link.b];float dx=pb.x-pa.x,dy=pb.y-pa.y,dz=pb.z-pa.z;
                    float length=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);if(length<1e-6)continue;
                    float a=link.a<cols?0:1,b=link.b<cols?0:1,total=a+b;
                    float correction=(length-link.length*scale)/length*link.stiffness/total;dx*=correction;dy*=correction;dz*=correction;
                    if(a!=0)pa.add(dx,dy,dz);if(b!=0)pb.sub(dx,dy,dz);
                }
                for(int i=cols;i<points.length;i++) {
                    Vector3f p=points[i];var target=targets[i];var offset=scratch.set(p).sub(target);
                    float along=(float)(i/cols)/(rows-1);
                    float max=(robe?.10f+.16f*along:.12f+.25f*along)*scale;
                    if(offset.lengthSquared()>max*max)p.set(target).add(offset.normalize(max));
                    for(var capsule:capsules)collide(p,capsule);
                    if(grounded&&p.y<.025f)p.y=.025f;
                }
            }
            // Projection resolves penetration/length, not an impulse that should launch the cloth next step.
            for(int i=cols;i<points.length;i++)previous[i].add(scratch.set(points[i]).sub(predicted[i]));
            pin(current);
        }
        lastFrame.set(frame);
    }
    public void reset(double now,Matrix4f frame){time=now;accumulator=0;lastFrame=new Matrix4f(frame);for(int i=0;i<points.length;i++){points[i].set(rest[i]).mulPosition(frame);previous[i].set(points[i]);}}
    private void pin(Matrix4f frame){for(int i=0;i<cols;i++){points[i].set(rest[i]).mulPosition(frame);previous[i].set(points[i]);}}
    public static void collide(Vector3f point,Capsule cap) {
        float x=cap.dx,y=cap.dy,z=cap.dz,denominator=cap.squared;
        float t=denominator<1e-8?0:Math.clamp(((point.x-cap.a.x)*x+(point.y-cap.a.y)*y+(point.z-cap.a.z)*z)/denominator,0,1);
        float cx=cap.a.x+t*x,cy=cap.a.y+t*y,cz=cap.a.z+t*z,dx=point.x-cx,dy=point.y-cy,dz=point.z-cz;
        float length=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);
        if(length<cap.radius){if(length<1e-6){dx=dy=0;dz=1;}else{dx/=length;dy/=length;dz/=length;}point.set(cx+cap.radius*dx,cy+cap.radius*dy,cz+cap.radius*dz);}
    }
}
