package com.atlanticpho.destiny2mod.ability;

import java.util.*;
import net.minecraft.world.phys.*;

/** MC finite oriented-cylinder versus actual AABB, after broadphase. Clipping the box
 * to the axial slab and projecting its convex hull gives its minimum radial distance.
 * This is a deterministic host collider, not a claim to reproduce Havok internals. */
public final class NativeBurningMaulCylinder {
    public record Frame(Vec3 origin,Vec3 axis,Vec3 radialX,Vec3 radialY){}
    public record Sample(Vec3 point,double radialBlocks){}
    private record Projected(double x,double y,Vec3 point){}
    public static AABB bounds(Frame f,double radius,double length,double split){
        Vec3 center=f.origin().add(f.axis().scale(length*(.5-split)));Vec3 a=f.axis();
        double half=length*.5;
        double x=Math.abs(a.x)*half+radius*Math.sqrt(Math.max(0,1-a.x*a.x));
        double y=Math.abs(a.y)*half+radius*Math.sqrt(Math.max(0,1-a.y*a.y));
        double z=Math.abs(a.z)*half+radius*Math.sqrt(Math.max(0,1-a.z*a.z));
        return new AABB(center.x-x,center.y-y,center.z-z,center.x+x,center.y+y,center.z+z);
    }
    public static Sample sample(Frame f,double radius,double length,double split,AABB box){
        if(!(radius>0)||!(length>0)||split<0||split>1)throw new IllegalArgumentException("Finite positive cylinder required");
        Vec3[] corners=new Vec3[8];double[] axial=new double[8];var points=new ArrayList<Projected>();
        double low=-length*split,high=length*(1-split);
        for(int i=0;i<8;i++){
            Vec3 p=new Vec3((i&1)==0?box.minX:box.maxX,(i&2)==0?box.minY:box.maxY,(i&4)==0?box.minZ:box.maxZ);
            corners[i]=p;axial[i]=relativeDot(p,f.origin(),f.axis());
            if(axial[i]>=low-1e-10&&axial[i]<=high+1e-10)points.add(project(f,p));
        }
        for(int i=0;i<8;i++)for(int bit=1;bit<=4;bit<<=1)if((i&bit)==0){
            int j=i|bit;double delta=axial[j]-axial[i];if(Math.abs(delta)<1e-15)continue;
            for(int face=0;face<2;face++){
                double cap=face==0?low:high;
                double t=(cap-axial[i])/delta;
                if(t>=0&&t<=1)points.add(project(f,corners[i].lerp(corners[j],t)));
            }
        }
        if(points.isEmpty())return null;
        points.sort((a,b)->{
            int x=Double.compare(a.x,b.x);
            return x!=0?x:Double.compare(a.y,b.y);
        });
        // Compact ordered projections in place. Both hull walks use this prefix.
        int unique=1;
        for(int i=1;i<points.size();i++){
            var p=points.get(i);var last=points.get(unique-1);
            if(Math.abs(p.x-last.x)>1e-10||Math.abs(p.y-last.y)>1e-10)points.set(unique++,p);
        }
        var hull=new ArrayList<Projected>(unique+1);
        for(int i=0;i<unique;i++){
            var p=points.get(i);
            while(hull.size()>1&&cross(hull.get(hull.size()-2),hull.getLast(),p)<=1e-12)hull.removeLast();
            hull.add(p);
        }
        int lower=hull.size();
        for(int i=unique-2;i>=0;i--){var p=points.get(i);while(hull.size()>lower&&cross(hull.get(hull.size()-2),hull.getLast(),p)<=1e-12)hull.removeLast();hull.add(p);}
        if(hull.size()>1)hull.removeLast();
        Vec3 closest=null;double best=Double.POSITIVE_INFINITY;
        if(hull.size()>=3){
            Projected a=hull.getFirst();
            for(int i=1;i+1<hull.size();i++){
                Projected b=hull.get(i),c=hull.get(i+1);double area=cross(a,b,c);
                if(Math.abs(area)<1e-20)continue;
                double wa=(b.x*c.y-b.y*c.x)/area,wb=(c.x*a.y-c.y*a.x)/area,wc=(a.x*b.y-a.y*b.x)/area;
                if(wa>=-1e-10&&wb>=-1e-10&&wc>=-1e-10){closest=a.point.scale(wa).add(b.point.scale(wb)).add(c.point.scale(wc));best=0;break;}
            }
        }
        if(closest==null)for(int i=0;i<hull.size();i++){
            Projected a=hull.get(i),b=hull.get((i+1)%hull.size());double dx=b.x-a.x,dy=b.y-a.y,length2=dx*dx+dy*dy;
            double t=length2>1e-24?Math.clamp(-(a.x*dx+a.y*dy)/length2,0d,1d):0;
            double x=a.x+dx*t,y=a.y+dy*t,d=x*x+y*y;
            if(d<best){best=d;closest=a.point.lerp(b.point,t);}
        }
        if(closest==null||best>radius*radius+1e-10)return null;
        return new Sample(closest,Math.sqrt(Math.max(0,best)));
    }
    private static double relativeDot(Vec3 p,Vec3 origin,Vec3 axis){
        return (p.x-origin.x)*axis.x+(p.y-origin.y)*axis.y+(p.z-origin.z)*axis.z;
    }
    private static Projected project(Frame frame,Vec3 point){
        return new Projected(relativeDot(point,frame.origin(),frame.radialX()),relativeDot(point,frame.origin(),frame.radialY()),point);
    }
    private static double cross(Projected a,Projected b,Projected c){return (b.x-a.x)*(c.y-a.y)-(b.y-a.y)*(c.x-a.x);}
    private NativeBurningMaulCylinder(){}
}
