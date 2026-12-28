package com.atlanticpho.destiny2mod.client.render;

import java.util.*;

/** Verified source VS prefix. Unknown engine leaves stay explicitly neutral.
 * Source metres -> model pixels -> the existing animated bone traversal.
 * Never edits the shared mesh/VBO, so deferred draws and other guns stay isolated.
 */
public final class NativeVertexDeformation {
    public static final class Mesh { public float[][] positions,colours; public float[] rotation_pivot; }
    public String program;
    public float[][] constants;
    public Map<String,NativeObjectChannels.Expression> expressions;
    public Map<String,float[]> neutral_inputs;
    public Map<String,Mesh> meshes;
    public float units_per_metre;

    public float[] apply(String bone,float[] vertices,Map<String,float[]> liveInputs){
        var mesh=meshes.get(bone);
        if(mesh==null||vertices.length!=mesh.positions.length*8)throw new IllegalArgumentException("Deformation vertex count");
        var inputs=new HashMap<>(neutral_inputs);inputs.putAll(liveInputs);
        var cb=constants.clone();
        for(var entry:expressions.entrySet())cb[Integer.parseInt(entry.getKey())]=entry.getValue().evaluate(inputs);
        if("axis_rotation_v1".equals(program)){
            if(cb[1][0]==0)return vertices;
            var rotation=rotation(cb);
            float[] result=vertices.clone();
            for(int at=0;at<result.length;at+=8){
                rotation.rotate(result,at,mesh.rotation_pivot);
                rotation.rotate(result,at+5,null);
            }
            return result;
        }
        float[] out=null;
        for(int i=0;i<mesh.positions.length;i++){
            int at=i*8;
            var c=mesh.colours[i];
            float x,y,z;
            if("colour_basis_v1".equals(program)){
                x=cb[2][0]*c[2]+cb[1][0]*c[1]+cb[0][0]*c[0];
                y=cb[2][1]*c[2]+cb[1][1]*c[1]+cb[0][1]*c[0];
                z=cb[2][2]*c[2]+cb[1][2]*c[1]+cb[0][2]*c[0];
            }else if("colour_x_clamp_v1".equals(program)){
                x=clamp(cb[0][0]*c[1],cb[2][0])+clamp(cb[3][0]*c[0],cb[4][0])+clamp(cb[5][0]*c[2],cb[6][0]);
                y=clamp(cb[1][0],cb[2][1])+clamp(cb[1][0],cb[4][1])+clamp(cb[1][0],cb[6][1]);
                z=clamp(cb[1][0],cb[2][2])+clamp(cb[1][0],cb[4][2])+clamp(cb[1][0],cb[6][2]);
            }else if("colour_gb_clamp_v1".equals(program)){
                // Original six-constant VS: independent G and B offsets,
                // clamped in source metres before the owning bone transform.
                x=clamp(cb[0][0],cb[3][0])+clamp(cb[2][0],cb[5][0]);
                y=clamp(cb[1][0]*c[1],cb[3][1])+clamp(cb[4][0]*c[2],cb[5][1]);
                z=clamp(cb[2][0],cb[3][2])+clamp(cb[2][0],cb[5][2]);
            }else{
                x=clamp(cb[0][0],cb[2][0])+clamp(cb[0][0],cb[4][0]);
                y=clamp(cb[1][1]*c[1],cb[2][1])+clamp(cb[3][0]*c[0],cb[4][1]);
                z=clamp(cb[0][0],cb[2][2])+clamp(cb[0][0],cb[4][2]);
            }
            // convert.vector maps (X,Y,Z)->(Y,Z,-X); Bedrock reflects local Y.
            if(x!=0||y!=0||z!=0){
                if(out==null)out=vertices.clone();
                out[at]+=y*units_per_metre;out[at+1]-=z*units_per_metre;out[at+2]-=x*units_per_metre;
            }
        }
        return out==null?vertices:out;
    }

    public float[][] applyTangents(float[][] tangents,Map<String,float[]> liveInputs){
        if(tangents==null||!"axis_rotation_v1".equals(program))return tangents;
        var inputs=new HashMap<>(neutral_inputs);inputs.putAll(liveInputs);var cb=constants.clone();
        for(var entry:expressions.entrySet())cb[Integer.parseInt(entry.getKey())]=entry.getValue().evaluate(inputs);
        if(cb[1][0]==0)return tangents;
        var result=new float[tangents.length][];
        var rotation=rotation(cb);
        for(int i=0;i<result.length;i++){result[i]=tangents[i].clone();rotation.rotate(result[i],0,null);}
        return result;
    }

    private static Rotation rotation(float[][] cb){
        // Source->local basis (Y,-Z,-X) is orientation preserving.
        double ax=cb[0][1],ay=-cb[0][2],az=-cb[0][0];double inv=1/Math.sqrt(ax*ax+ay*ay+az*az);ax*=inv;ay*=inv;az*=inv;
        double angle=2*3.14100003*cb[1][0],c=Math.cos(angle),s=Math.sin(angle);
        return new Rotation(ax,ay,az,c,s);
    }
    private record Rotation(double ax,double ay,double az,double c,double s){
        void rotate(float[] out,int at,float[] pivot){
            double x=out[at]-(pivot==null?0:pivot[0]),y=out[at+1]-(pivot==null?0:pivot[1]),z=out[at+2]-(pivot==null?0:pivot[2]);
            double dot=ax*x+ay*y+az*z;
            out[at]=(float)(x*c+(ay*z-az*y)*s+ax*dot*(1-c)+(pivot==null?0:pivot[0]));
            out[at+1]=(float)(y*c+(az*x-ax*z)*s+ay*dot*(1-c)+(pivot==null?0:pivot[1]));
            out[at+2]=(float)(z*c+(ax*y-ay*x)*s+az*dot*(1-c)+(pivot==null?0:pivot[2]));
        }
    }

    private static float clamp(float v,float limit){return Math.clamp(v,-limit,limit);}
    private static void vector(float[] v,int n){if(v==null||v.length!=n)throw new IllegalArgumentException("Vertex vector");for(float x:v)if(!Float.isFinite(x))throw new IllegalArgumentException("Vertex nonfinite");}
}
