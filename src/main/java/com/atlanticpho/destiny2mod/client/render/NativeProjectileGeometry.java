package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Render-thread scratch for one source birth, reused for the next birth.
 * World history remains immutable. Keep the former float32 opposite-vertex
 * centroid and stable descending distance order without per-quad objects.
 */
final class NativeProjectileGeometry {
    private static final int MAX_PIECES=64*32;
    private double[] vertices=new double[64*12];
    private float[] start=new float[64],end=new float[64],visible=new float[64],distance=new float[64];
    private int[] order=new int[64],merge=new int[64];
    private final Vector3f centre=new Vector3f(),opposite=new Vector3f(),origin=new Vector3f();
    private int size;
    void clear(){size=0;}
    boolean isEmpty(){return size==0;}
    int capacity(){return start.length;}
    private int next(float u0,float u1,float visibility){
        if(size==MAX_PIECES)throw new IllegalStateException("Original projectile geometry exceeds admitted slice/subdivision bound");
        if(size==start.length){
            int capacity=Math.min(MAX_PIECES,start.length*2);
            vertices=Arrays.copyOf(vertices,capacity*12);start=Arrays.copyOf(start,capacity);
            end=Arrays.copyOf(end,capacity);visible=Arrays.copyOf(visible,capacity);distance=Arrays.copyOf(distance,capacity);
            order=Arrays.copyOf(order,capacity);merge=Arrays.copyOf(merge,capacity);
        }
        start[size]=u0;end[size]=u1;visible[size]=visibility;return size++*12;
    }
    private void vertex(int at,double x,double y,double z){vertices[at]=x;vertices[at+1]=y;vertices[at+2]=z;}
    // Source strip 0,1,2,3 with UVs (+,+),(+,-),(-,+),(-,-).
    void shard(Vec3 p,Vec3 x,Vec3 y,float[] xy,float visibility){
        int at=next(0,1,visibility);
        for(int i=0;i<4;i++){
            int k=(i==0?3:i==1?2:i==2?0:1)*2;
            double u=xy[k],v=xy[k+1];
            vertex(at+i*3,p.x+x.x*u+y.x*v,p.y+x.y*u+y.y*v,p.z+x.z*u+y.z*v);
        }
    }
    // The moving atlas extends only the two corners behind the direction of travel.
    void motionQuad(Vec3 p,Vec3 along,Vec3 across,Vec3 velocity,double cos,double sin,
                    double half,double trail,float visibility){
        int at=next(0,1,visibility);
        for(int i=0;i<4;i++){
            int u=i<2?-1:1,v=i==1||i==2?-1:1;
            double a=half*(u*cos-v*sin),b=half*(v*cos+u*sin),d=a>0?0:trail;
            vertex(at+i*3,p.x+a*along.x+b*across.x-d*velocity.x,
                          p.y+a*along.y+b*across.y-d*velocity.y,
                          p.z+a*along.z+b*across.z-d*velocity.z);
        }
    }
    void billboard(Vec3 p,Vec3 x,Vec3 y,float visibility){
        int at=next(0,1,visibility);
        vertex(at,(p.x-x.x)+y.x,(p.y-x.y)+y.y,(p.z-x.z)+y.z);
        vertex(at+3,(p.x-x.x)-y.x,(p.y-x.y)-y.y,(p.z-x.z)-y.z);
        vertex(at+6,(p.x+x.x)-y.x,(p.y+x.y)-y.y,(p.z+x.z)-y.z);
        vertex(at+9,(p.x+x.x)+y.x,(p.y+x.y)+y.y,(p.z+x.z)+y.z);
    }
    /** Exact admitted80CF3118 VS: geometry5 source points, view x direction,
     * alignment^2.5 stretch, swapped corners, -.7 anchor, radians and .5 size.
     * Primitive scratch writes avoid a Vec3/array allocation for every quad.
     * A parallel view/direction has an undefined original RSQ basis; the MC
     * adapter omits that degenerate quad rather than inventing a new axis. */
    int stretched(Vec3 p,Vec3 direction,Vec3 eye,float[][] points,double angle,double scale,float strength){
        double dx=direction.x,dy=direction.y,dz=direction.z;
        double length=dx*dx+dy*dy+dz*dz;if(length<=1e-20||strength<.000001f)return 0;
        double inverse=1/Math.sqrt(length);dx*=inverse;dy*=inverse;dz*=inverse;
        double sine=Math.sin(angle),cosine=Math.cos(angle);int submitted=0;
        for(var point:points){
            double offset=point[1]*scale,px=p.x+dx*offset,py=p.y+dy*offset,pz=p.z+dz*offset;
            double vx=eye.x-px,vy=eye.y-py,vz=eye.z-pz;
            double distance=Math.sqrt(vx*vx+vy*vy+vz*vz);if(distance<=1e-10)continue;
            float visibility=(float)Math.clamp(Math.min(distance/scale*4-2,10000-distance/scale),0,1)*strength;
            if(visibility<.000001f)continue;
            inverse=1/distance;vx*=inverse;vy*=inverse;vz*=inverse;
            double sx=vy*dz-vz*dy,sy=vz*dx-vx*dz,sz=vx*dy-vy*dx;
            length=sx*sx+sy*sy+sz*sz;if(length<=1e-20)continue;
            inverse=1/Math.sqrt(length);sx*=inverse;sy*=inverse;sz*=inverse;
            double ax=sy*vz-sz*vy,ay=sz*vx-sx*vz,az=sx*vy-sy*vx;
            double size=point[2],stretch=1+Math.pow(Math.abs(dx*vx+dy*vy+dz*vz),2.5)*(size-1);
            int at=next(0,1,visibility);
            //Batch UV winding0,1,3,2 corresponds to the original four IDs.
            for(int corner=0;corner<4;corner++){
                double x=(corner==0||corner==3?1:-1)*size;
                double y=((corner<2?-1:1)-.699999988079071)*stretch;
                double rotatedX=x*cosine+y*sine,rotatedY=y*cosine-x*sine;
                double half=.5*scale;
                vertex(at+corner*3,px+(rotatedY*ax+rotatedX*sx)*half,
                    py+(rotatedY*ay+rotatedX*sy)*half,pz+(rotatedY*az+rotatedX*sz)*half);
            }
            submitted++;
        }
        return submitted;
    }
    void ribbon(Vec3 a,Vec3 b,double x,double y,double z,float u0,float u1,float visibility){
        int at=next(u0,u1,visibility);
        vertex(at,a.x-x,a.y-y,a.z-z);vertex(at+3,a.x+x,a.y+y,a.z+z);
        vertex(at+6,b.x+x,b.y+y,b.z+z);vertex(at+9,b.x-x,b.y-y,b.z-z);
    }
    void append(Matrix4f pose,NativeProjectileBatch batch,int state){
        if(size==1){batch.quad(vertices,0,start[0],end[0],visible[0],state);return;}
        // Effects selects DISTANCE_TO_ORIGIN for the whole submission. Match
        // VertexSorting's original float32 centroid and stable Float.compare.
        for(int i=0;i<size;i++){
            int at=i*12;
            pose.transformPosition((float)vertices[at],(float)vertices[at+1],(float)vertices[at+2],centre);
            pose.transformPosition((float)vertices[at+6],(float)vertices[at+7],(float)vertices[at+8],opposite);
            centre.add(opposite).mul(.5f);distance[i]=origin.distanceSquared(centre);order[i]=i;
        }
        for(int width=1;width<size;width*=2){
            for(int from=0;from<size;from+=width*2){
                int middle=Math.min(size,from+width),until=Math.min(size,from+width*2);
                int left=from,right=middle,out=from;
                while(left<middle&&right<until){
                    if(Float.compare(distance[order[left]],distance[order[right]])>=0)merge[out++]=order[left++];
                    else merge[out++]=order[right++];
                }
                while(left<middle)merge[out++]=order[left++];
                while(right<until)merge[out++]=order[right++];
            }
            var swap=order;order=merge;merge=swap;
        }
        for(int i=0;i<size;i++){int index=order[i];batch.quad(vertices,index*12,start[index],end[index],visible[index],state);}
    }
}
