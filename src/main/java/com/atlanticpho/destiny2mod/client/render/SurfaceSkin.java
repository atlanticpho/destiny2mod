package com.atlanticpho.destiny2mod.client.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Bind data for a quad surface driven by a four-point displacement cage
 * or a two-frame blend. Animation and collision remain with the wearer. */
public final class SurfaceSkin {
    private final float[] rest,weights;
    private final int[] cells;
    private final byte[] winding;

    public SurfaceSkin(float[] rest,int[] cells,float[] weights){
        this.rest=rest;this.cells=cells;this.weights=weights;
        winding=new byte[rest.length/32];
        var a=new Vector3f();var b=new Vector3f();
        for(int i=0;i<rest.length;i+=32){
            edge(a,rest,i,8);edge(b,rest,i,16);
            winding[i/32]=(byte)(a.cross(b).dot(rest[i+5],rest[i+6],rest[i+7])<0?-1:1);
        }
    }
    public Output output(){return new Output();}
    public final class Output {
        private final float[] vertices=rest.clone();
        private final Vector3f a=new Vector3f(),b=new Vector3f();
        private double last=Double.NaN;
        /** Cache by the wearer's actual simulation sample, never by wall time. */
        public float[] cage(Vector3f[] delta,double sample){
            if(sample==last)return vertices;
            for(int i=0;i<vertices.length;i+=8){
                int first=cells.length==4?0:i/2;
                float x=rest[i],y=rest[i+1],z=rest[i+2];
                for(int j=0;j<4;j++){
                    var d=delta[cells[first+j]];float w=weights[i/2+j];
                    x+=w*d.x;y+=w*d.y;z+=w*d.z;
                }
                vertices[i]=x;vertices[i+1]=y;vertices[i+2]=z;
            }
            normals();last=sample;
            return vertices;
        }
        public float[] blend(Matrix4f lower,Matrix4f upper,Matrix4f inverse){
            for(int i=0;i<vertices.length;i+=8){
                a.set(rest[i],rest[i+1],rest[i+2]);b.set(a);
                a.mulPosition(lower).lerp(b.mulPosition(upper),weights[i/8]).mulPosition(inverse);
                vertices[i]=a.x;vertices[i+1]=a.y;vertices[i+2]=a.z;
            }
            normals();
            return vertices;
        }
        private void normals(){
            for(int i=0;i<vertices.length;i+=32){
                edge(a,vertices,i,8);edge(b,vertices,i,16);a.cross(b);
                boolean flat=a.lengthSquared()<1e-12f;
                if(!flat)a.normalize().mul(winding[i/32]);
                for(int k=i+5;k<i+32;k+=8){
                    if(flat)System.arraycopy(rest,k,vertices,k,3);
                    else {vertices[k]=a.x;vertices[k+1]=a.y;vertices[k+2]=a.z;}
                }
            }
        }
    }
    private static void edge(Vector3f out,float[] points,int i,int step){
        out.set(points[i+step]-points[i],points[i+step+1]-points[i+1],points[i+step+2]-points[i+2]);
    }
}
