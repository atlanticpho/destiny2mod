package com.atlanticpho.destiny2mod.enemy.walker.geometry;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3d;

/** Nearest segment/OBB surface across the whole animated Walker, not a direction classifier. */
public final class WalkerHitGeometry {
    public enum Zone { BODY, LEG_0, LEG_1, LEG_2, LEG_3, LEG_4, LEG_5, CORE;
        public int legIndex() { return ordinal()>=1 && ordinal()<=6?ordinal()-1:-1; }
    }
    public enum Part { BODY, LEG_ARMOR, CORE }
    public record Hit(Zone zone, Vec3 point, Vec3 normal, double distance, double fraction, int cubeIndex) {
        public int legIndex() { return zone.legIndex(); }
        public Part part() { return zone==Zone.CORE?Part.CORE:zone==Zone.BODY?Part.BODY:Part.LEG_ARMOR; }
    }
    private static final Zone[] ZONES=Zone.values();
    private WalkerHitGeometry() {}
    public static Optional<Hit> raycast(WalkerPoseSampler.WorldPose pose,Vec3 from,Vec3 to,int brokenMask,boolean coreExposed) {
        return intersect(pose,from,to,brokenMask,coreExposed);
    }
    /** Endpoints are world coordinates; returned distance is in blocks. No world/block raycast
     * is done here. Caller must cap the segment at the nearest block and sort other entity hits.
     * A start inside a solid OBB returns fraction zero and a normal against the incoming ray.
     */
    public static Optional<Hit> intersect(WalkerPoseSampler.WorldPose pose,Vec3 from,Vec3 to,int brokenMask,boolean coreExposed) {
        Objects.requireNonNull(pose);WalkerPoseSampler.finite(from);WalkerPoseSampler.finite(to);
        Vec3 delta=to.subtract(from);double length=delta.length();if(length<=1e-12)return Optional.empty();
        double best=1+1e-10;int bestIndex=-1;Vec3 bestNormal=null;Zone bestZone=null;
        for(int bone=0;bone<pose.toBone.length;bone++) {
            AABB bounds=pose.data.boneBounds.get(bone);if(bounds==null)continue;
            Vec3 a=WalkerPoseSampler.transform(pose.toBone[bone],from,false);
            Vec3 d=WalkerPoseSampler.transform(pose.toBone[bone],delta,true);
            if(slab(a.x,a.y,a.z,d.x,d.y,d.z,bounds.minX,bounds.minY,bounds.minZ,bounds.maxX,bounds.maxY,bounds.maxZ,best)==null)continue;
            for(var cube:pose.data.boxesByBone.get(bone)) {
                int zone=cube.zone();
                if(zone>=1 && zone<=6 && (brokenMask&(1<<(zone-1)))!=0)continue;
                Matrix3d r=cube.rotation();var c=cube.center();var h=cube.half();
                double x=a.x-c.x,y=a.y-c.y,z=a.z-c.z;
                // Inverse orientation is transpose: rotate segment into this actual cube OBB.
                double ox=r.m00()*x+r.m01()*y+r.m02()*z,oy=r.m10()*x+r.m11()*y+r.m12()*z,oz=r.m20()*x+r.m21()*y+r.m22()*z;
                double dx=r.m00()*d.x+r.m01()*d.y+r.m02()*d.z,dy=r.m10()*d.x+r.m11()*d.y+r.m12()*d.z,dz=r.m20()*d.x+r.m21()*d.y+r.m22()*d.z;
                Crossing hit=slab(ox,oy,oz,dx,dy,dz,-h.x,-h.y,-h.z,h.x,h.y,h.z,best);
                if(hit==null || hit.fraction>best || hit.fraction==best && bestIndex>=0 && cube.index()>=bestIndex)continue;
                best=hit.fraction;
                Vec3 normal;
                if(hit.axis<0)normal=delta.scale(-1/length);
                else {
                    double nx=hit.axis==0?hit.sign:0,ny=hit.axis==1?hit.sign:0,nz=hit.axis==2?hit.sign:0;
                    Vec3 bindNormal=new Vec3(r.m00()*nx+r.m10()*ny+r.m20()*nz,r.m01()*nx+r.m11()*ny+r.m21()*nz,r.m02()*nx+r.m12()*ny+r.m22()*nz);
                    normal=WalkerPoseSampler.transform(pose.toWorld[bone],bindNormal,true).normalize();
                }
                Zone effective=zone==7 && !coreExposed?Zone.BODY:ZONES[zone];
                bestZone=effective;bestNormal=normal;bestIndex=cube.index();
            }
        }
        return bestIndex<0?Optional.empty():Optional.of(new Hit(bestZone,from.add(delta.scale(best)),bestNormal,length*best,best,bestIndex));
    }
    private record Crossing(double fraction,int axis,double sign) {}
    private static Crossing slab(double ox,double oy,double oz,double dx,double dy,double dz,
                                 double lx,double ly,double lz,double hx,double hy,double hz,double limit) {
        double enter=0,exit=Math.min(1,limit),sign=0;int face=-1;
        for(int axis=0;axis<3;axis++) {
            double o=axis==0?ox:axis==1?oy:oz,d=axis==0?dx:axis==1?dy:dz;
            double lo=axis==0?lx:axis==1?ly:lz,hi=axis==0?hx:axis==1?hy:hz;
            if(Math.abs(d)<1e-14) { if(o<lo || o>hi)return null;continue; }
            double a=(lo-o)/d,b=(hi-o)/d,n=-1;
            if(a>b) { double swap=a;a=b;b=swap;n=1; }
            if(a>enter) { enter=a;face=axis;sign=n; }
            exit=Math.min(exit,b);if(enter>exit)return null;
        }
        return enter<=1 && exit>=0?new Crossing(enter,face,sign):null;
    }
}
