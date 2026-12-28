package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.google.gson.annotations.SerializedName;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/** Dequantized native reticle geometry; source depth is applied exactly once. */
public final class ReticleMesh {
    public float[][] positions;
    public float[][] uv;
    public int[][] triangles;
    @SerializedName("depth_offset") public float depthOffset;
    /** MC readability adjustment, not a recovered Destiny parameter. */
    @SerializedName("display_scale") public float displayScale = 2f;
    /** Optional MC readability floor in pixels at 720 display height. */
    @SerializedName("minimum_reference_extent") public float minimumReferenceExtent;

    /** Source shader projects x,y,z-depth, divides by w, then applies engine offset.
     * This projects the source shape; NativeReticleRenderer then supplies the
     * same-frame animated ADS offset from AdsReticleMotion.
     * GUI conversion is explicit; no weapon-specific scale or pixel size.
     */
    public float[] project(Matrix4fc projection,int width,int height) {
        if(width<=0 || height<=0 || !projection.isFinite())return null;
        float[] result=new float[positions.length*2];
        float x0=Float.POSITIVE_INFINITY,y0=x0,x1=Float.NEGATIVE_INFINITY,y1=x1;
        var clip = new Vector4f();
        for(int i=0;i<positions.length;i++) {
            var p=positions[i];projection.transform(clip.set(p[0]*displayScale,p[1]*displayScale,p[2]-depthOffset,1));
            if(!clip.isFinite() || clip.w<=0 || clip.z < -clip.w)return null;
            float x=result[i*2]=(clip.x/clip.w+1)*width*.5f;
            float y=result[i*2+1]=(1-clip.y/clip.w)*height*.5f;
            if(minimumReferenceExtent>0){
                x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);
            }
        }
        if(minimumReferenceExtent>0){
            float extent=Math.max(x1-x0,y1-y0),minimum=minimumReferenceExtent*height/720f;
            if(extent>0&&extent<minimum){
                float cx=(x0+x1)/2,cy=(y0+y1)/2,scale=minimum/extent;
                for(int i=0;i<result.length;i+=2){result[i]=cx+(result[i]-cx)*scale;result[i+1]=cy+(result[i+1]-cy)*scale;}
            }
        }
        return result;
    }
}
