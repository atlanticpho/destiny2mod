package com.atlanticpho.destiny2mod.client.render;

/** Flare route 1F0362 and model rows 1F0419. */
final class NativeSolarWork39LifecycleMath {
    private NativeSolarWork39LifecycleMath() {}

    static float[] matrix(NativeSolarWork33.Pose pose, float[] offset) {
        float x=pose.qx, y=pose.qy, z=pose.qz, w=pose.qw, scale=pose.scale;
        // The local offset is scaled before rotation. It uses the unnormalized quaternion.
        float ox=scale*offset[0], oy=scale*offset[1], oz=scale*offset[2];
        float dot=(oy*y+ox*x)+oz*z, weight=w*w-0.5f;
        float hx=(dot*x+weight*ox)+(oz*y-oy*z)*w;
        float hy=(dot*y+weight*oy)+(ox*z-oz*x)*w;
        float hz=(dot*z+weight*oz)+(oy*x-ox*y)*w;

        // Only the basis uses the normalized rotation from 10D33E0.
        float norm=(y*y+w*w)+(z*z+x*x);
        float factor=Float.intBitsToFloat(0x38D1B717)<norm?(1f/norm)*2f:0f;
        float sx=factor*x, sy=factor*y, sz=factor*z;
        float xx=x*sx, xy=x*sy, xz=x*sz, yy=y*sy, yz=y*sz, zz=z*sz;
        float wx=w*sx, wy=w*sy, wz=w*sz;
        return new float[]{
                (1f-(yy+zz))*scale, ((wz+xy)+0f)*scale, (0f+(xz-wy))*scale, 0f*scale,
                (0f+(xy-wz))*scale, (1f-(xx+zz))*scale, ((wx+yz)+0f)*scale, 0f*scale,
                ((wy+xz)+0f)*scale, (0f+((0f-wx)+yz))*scale, (1f-(xx+yy))*scale, 0f*scale,
                hx+hx+pose.x, hy+hy+pose.y, hz+hz+pose.z, 1f
        };
    }
}
