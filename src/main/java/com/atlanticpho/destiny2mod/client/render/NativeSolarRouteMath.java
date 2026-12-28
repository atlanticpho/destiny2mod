package com.atlanticpho.destiny2mod.client.render;

/** Source instruction translation; never executed by the converter. */
final class NativeSolarRouteMath {
    private NativeSolarRouteMath() {}
    private static final float THRESHOLD=Float.intBitsToFloat(0x38D1B717);
    // 10D33E0..10D3658. Scalar form of the original shuffles. Keep the
    // pairwise length reduction, reciprocal before doubling, signed zero
    // additions, and predicate at 0x38D1B717. No general matrix normalization.
    static float[][] axes(float[] q) {
        float x=q[0],y=q[1],z=q[2],w=q[3];
        float norm=(y*y+w*w)+(z*z+x*x);
        float factor=THRESHOLD<norm?(1f/norm)*2f:0f;
        float sx=factor*x,sy=factor*y,sz=factor*z;
        float xx=x*sx,xy=x*sy,xz=x*sz,yy=y*sy,yz=y*sz,zz=z*sz;
        float wx=w*sx,wy=w*sy,wz=w*sz;
        return new float[][]{
            {1f-(yy+zz), (wz+xy)+0f, 0f+(xz-wy), 0f},
            {0f+(xy-wz), 1f-(xx+zz), (wx+yz)+0f, 0f},
            {(wy+xz)+0f, 0f+((0f-wx)+yz), 1f-(xx+yy), 0f}
        };
    }

    // E269E5..E26C0E. Keep operand order, including additions of signed zero.
    static float[][] uprightAxes(float[] q) {
        float x=q[0],y=q[1],z=q[2],w=q[3];
        float norm=(y*y+w*w)+(z*z+x*x);
        float factor=THRESHOLD<norm?(1f/norm)*2f:0f;
        float sx=factor*x,sy=factor*y,sz=factor*z;
        float ax=0f+((x*sy)-(w*sz))-0f;
        float ay=1f-((x*sx+z*sz)+0f);
        float az=(w*sx+y*sz)+0f-0f;
        if (vertical(ax,ay,az)) {
            ax=1f-((0f+y*sy)+z*sz);
            ay=(x*sy+w*sz)+0f-0f;
            az=0f+(x*sz-w*sy)-0f;
        }
        return new float[][]{{0f,0f,1f,0f},{ax,ay,az,0f}};
    }

    static float[][] kind11Axes(float[] first,float[] second) {
        float[] v=vertical(second[0],second[1],second[2])?first:second;
        return new float[][]{{0f,0f,1f,0f},{v[0],v[1],v[2],0f}};
    }

    static float[][] kind12Axes(float[] first,float[] second) {
        float[] v=vertical(second[0],second[1],second[2])?first:second;
        return new float[][]{{0f,0f,-1f,0f},{0f-v[0],0f-v[1],0f-v[2],0f}};
    }

    // Horizontal lanes participate in the original dot product even when masked to zero.
    private static boolean vertical(float x,float y,float z) {
        float dot=(0f*y+0f*x)+z;
        return Math.abs(1f-Math.abs(dot))<=THRESHOLD;
    }
}
