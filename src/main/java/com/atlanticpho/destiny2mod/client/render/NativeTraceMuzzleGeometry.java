package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.world.phys.Vec3;

/** Camera-dependent original trace VS expansion, in source world metres. */
public final class NativeTraceMuzzleGeometry {
    private NativeTraceMuzzleGeometry() {}
    public static Vec3[] vertices(int mode,float[] sample,Vec3 origin,Vec3 direction,Vec3 camera){
        var axis=direction.normalize();var delta=camera.subtract(origin);
        var side=delta.cross(axis);if(delta.lengthSqr()<1e-12||side.lengthSqr()<1e-12)return new Vec3[0];
        var view=delta.normalize();side=side.normalize();var second=mode==2?side.cross(view):axis;
        double length=mode==2?sample[14]+Math.pow(Math.abs(view.dot(axis)),2.5)*(sample[15]-sample[14]):sample[14];
        double cosine=Math.cos(sample[2]),sine=Math.sin(sample[2]);var result=new Vec3[4];int i=0;
        for(var corner:new int[][]{{-1,1},{-1,-1},{1,-1},{1,1}}){
            double u=corner[1]*sample[13],v=(corner[0]+sample[16])*length;
            result[i++]=origin.add(side.scale(sample[1]*(u*cosine+v*sine))).add(second.scale(sample[1]*(v*cosine-u*sine)));
        }
        return result;
    }
}
