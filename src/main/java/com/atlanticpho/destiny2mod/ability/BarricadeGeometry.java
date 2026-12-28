package com.atlanticpho.destiny2mod.ability;
import net.minecraft.world.phys.*;
/** Shared authoritative/visual wall shape, independently testable without a world. */
public final class BarricadeGeometry {
    /** Rally cover leaves a firing notch in the middle, with raised shoulders. */
    public static double rallyHeight(double x,double width) {
        double t=Math.clamp((Math.abs(x)/(width/2)-.35)/.5,0,1);
        return .78+.27*t*t*(3-2*t);
    }
    public static final double RALLY_WIDTH=3.6;
    private static final java.util.List<AABB> RALLY=buildSlabs(RALLY_WIDTH);
    static java.util.List<AABB> rallySlabs(double width){return width==RALLY_WIDTH?RALLY:buildSlabs(width);}
    private static java.util.List<AABB> buildSlabs(double width){
        var result=new java.util.ArrayList<AABB>(72);
        double left=-width/2,height=rallyHeight(left,width);
        for(int i=1;i<=72;i++){
            double right=-width/2+width*i/72,next=rallyHeight(right,width);
            result.add(new AABB(left,0,-.02,right,Math.max(height,next),.02));
            left=right;height=next;
        }
        return java.util.List.copyOf(result);
    }
    public static java.util.Optional<Vec3> clipRally(Vec3 p,float yaw,Vec3 from,Vec3 to,double width) {
        Vec3 a=local(from,p,yaw),b=local(to,p,yaw),nearest=null;
        double best=Double.MAX_VALUE;
        for(var slab:rallySlabs(width)) {
            var hit=slab.contains(a)?java.util.Optional.of(a):slab.clip(a,b);
            if(hit.isPresent()&&a.distanceToSqr(hit.get())<best) {
                nearest=hit.get();best=a.distanceToSqr(nearest);
            }
        }
        return nearest==null?java.util.Optional.empty():java.util.Optional.of(world(nearest,p,yaw));
    }
    public static Vec3 local(Vec3 world,Vec3 origin,float yaw) {
        double a=Math.toRadians(yaw),c=Math.cos(a),s=Math.sin(a);var d=world.subtract(origin);
        return new Vec3(c*d.x+s*d.z,d.y,-s*d.x+c*d.z);
    }
    public static Vec3 world(Vec3 local,Vec3 origin,float yaw) {
        return world(local.x,local.y,local.z,origin,yaw);
    }
    static Vec3 world(double x,double y,double z,Vec3 origin,float yaw){
        double a=Math.toRadians(yaw),c=Math.cos(a),s=Math.sin(a);
        return origin.add(c*x-s*z,y,s*x+c*z);
    }
    public static AABB bounds(Vec3 p,float yaw) {return slice(p,yaw,-1.5,1.5);}
    public static AABB slice(Vec3 p,float yaw,double left,double right) {return slice(p,yaw,left,right,2);}
    public static AABB slice(Vec3 p,float yaw,double left,double right,double height) {
        double angle=Math.toRadians(yaw),c=Math.cos(angle),s=Math.sin(angle);
        double minX=Double.POSITIVE_INFINITY,maxX=Double.NEGATIVE_INFINITY;
        double minZ=Double.POSITIVE_INFINITY,maxZ=Double.NEGATIVE_INFINITY;
        for(int corner=0;corner<4;corner++){
            double x=corner<2?left:right,z=(corner&1)==0?-.02:.02;
            double worldX=p.x+(c*x-s*z),worldZ=p.z+(s*x+c*z);
            minX=Math.min(minX,worldX);maxX=Math.max(maxX,worldX);
            minZ=Math.min(minZ,worldZ);maxZ=Math.max(maxZ,worldZ);
        }
        return new AABB(minX,p.y,minZ,maxX,p.y+height,maxZ);
    }
    public static java.util.Optional<Vec3> clip(Vec3 p,float yaw,Vec3 from,Vec3 to) {return clip(p,yaw,from,to,3,2);}
    public static java.util.Optional<Vec3> clip(Vec3 p,float yaw,Vec3 from,Vec3 to,double width,double height) {
        var a=local(from,p,yaw);var b=local(to,p,yaw);var slab=new AABB(-width/2,0,-.02,width/2,height,.02);
        return (slab.contains(a)?java.util.Optional.of(a):slab.clip(a,b)).map(v->world(v,p,yaw));
    }
    public static boolean touches(Vec3 p,float yaw,AABB body,Vec3 previousCenter) {return touches(p,yaw,body,previousCenter,3,2);}
    public static boolean touches(Vec3 p,float yaw,AABB body,Vec3 previousCenter,double width,double height) {
        return touches(p,yaw,body,previousCenter,width,height,false);
    }
    static boolean touches(Vec3 p,float yaw,AABB body,Vec3 previousCenter,double width,double height,boolean rally) {
        double a=Math.toRadians(yaw),c=Math.abs(Math.cos(a)),s=Math.abs(Math.sin(a));
        double x=(c*body.getXsize()+s*body.getZsize())/2,z=(s*body.getXsize()+c*body.getZsize())/2;
        var now=local(body.getCenter(),p,yaw);
        var previous=local(previousCenter,p,yaw);
        if(rally){
            for(var slab:rallySlabs(width)){
                if(now.x<slab.minX-x&&previous.x<slab.minX-x||now.x>slab.maxX+x&&previous.x>slab.maxX+x)continue;
                var expanded=slab.inflate(x,body.getYsize()/2,z);
                if(expanded.contains(now)||expanded.clip(previous,now).isPresent())return true;
            }
            return false;
        }
        double halfBody=body.getYsize()/2,halfWidth=width/2+x,halfDepth=.02+z;
        var expanded=new AABB(-halfWidth,-halfBody,-halfDepth,halfWidth,height+halfBody,halfDepth);
        return expanded.contains(now)||expanded.clip(previous,now).isPresent();
    }
    public static AABB bounds(Vec3 p,boolean eastWest) {
        double x=eastWest?.02:1.5,z=eastWest?1.5:.02;
        return new AABB(p.x-x,p.y,p.z-z,p.x+x,p.y+2,p.z+z);
    }
    public static boolean touches(AABB wall,AABB body,Vec3 previousCenter) {
        var expanded=wall.inflate(body.getXsize()/2,body.getYsize()/2,body.getZsize()/2);
        return expanded.contains(body.getCenter())||expanded.clip(previousCenter,body.getCenter()).isPresent();
    }
    private BarricadeGeometry(){}
}
