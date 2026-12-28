package com.atlanticpho.destiny2mod.client.render;

import java.util.Map;

/** Original rigid mechanical VS prefixes, before their owning bone transform.
 * Source colour groups and shader constants stay independent for each mesh. */
public final class NativeMechanicalDeformation {
    public static final class Mesh { public float[][] colours;
        private transient float[] groupWeights; }
    public String program;
    public float units_per_metre;
    public float[][] constants;
    public Map<String,NativeObjectChannels.Expression> expressions;
    public Map<String,Mesh> meshes;

    private record Write(int slot,NativeObjectChannels.Expression expression){}
    private transient Write[] writes;

    public void prepare(){
        writes=new Write[expressions.size()];
        int index=0;
        for(var entry:expressions.entrySet())writes[index++]=new Write(Integer.parseInt(entry.getKey()),entry.getValue());
        expressions=null;
        for(var mesh:meshes.values()){
            if(!program.equals("gated_translation"))prepareGroups(mesh);
            mesh.colours=null;
        }
    }

    private int groupCount(){return constants.length==17?3:constants.length==16?4:5;}
    private int axisSlot(int group){
        if(constants.length==17&&group==2)return 10;
        return group==4&&constants.length==19?16:0;
    }
    private int pivotSlot(int group){
        if(constants.length==17&&group==2)return 16;
        return group==4?constants.length-1:6+group*3;
    }

    // Only cb0[1] and cb0[2] are written by the per-instance program.
    // Colour ramps, axes and pivots belong to this resource generation.
    private void prepareGroups(Mesh mesh){
        int n=groupCount();
        mesh.groupWeights=new float[mesh.colours.length*n];
        for(int i=0;i<mesh.colours.length;i++){
            float red=mesh.colours[i][0],previous=0;
            for(int group=0;group<n;group++){
                if(constants.length==17&&group==2){
                    float low=Math.clamp(red*constants[13][0],0,1);
                    float high=Math.clamp((red-constants[14][0])*constants[15][0],0,1);
                    mesh.groupWeights[i*n+group]=low*(1-high);
                }else{
                    int slope=pivotSlot(group)-1;
                    float ramp=Math.clamp((red-(group==4?0:constants[slope-1][0]))*constants[slope][0],0,1);
                    mesh.groupWeights[i*n+group]=ramp*(1-previous);
                    previous=ramp;
                }
            }
        }
    }

    /** A real source-model geometry binding. Its immutable array and source
     * program share the mesh resource lifetime, independently of live inputs. */
    public static final class Binding {
        private final NativeMechanicalDeformation program;
        private final Mesh mesh;
        private final float[] vertices;
        private Binding(NativeMechanicalDeformation program,Mesh mesh,float[] vertices){this.program=program;this.mesh=mesh;this.vertices=vertices;}
        public NativeMechanicalDeformation program(){return program;}
        public float[] apply(Map<String,float[]> inputs){return program.deform(mesh,vertices,inputs);}
    }
    public Binding bind(String bone,float[] vertices){
        var mesh=meshes.get(bone);if(mesh==null)return null;
        return new Binding(this,mesh,vertices);
    }
    /** Explicit source fixture/conversion boundary. Renderers consume Binding. */
    public float[] apply(String bone,float[] vertices,Map<String,float[]> inputs){
        var binding=bind(bone,vertices);return binding==null?vertices:binding.apply(inputs);
    }
    private float[] deform(Mesh mesh,float[] vertices,Map<String,float[]> inputs){
        float[][] cb=constants.clone();
        for(var write:writes)cb[write.slot]=write.expression.evaluate(inputs);
        boolean translation=program.equals("gated_translation");
        float amount=translation?(cb[2][0]<cb[1][0]?1:0):(cb[3][0]<cb[2][0]?cb[1][0]:0);
        if(amount==0||translation&&cb[0][0]==0&&cb[0][1]==0&&cb[0][2]==0)return vertices;
        float[] out=null;
        int groups=groupCount();
        for(int i=0;i<vertices.length/8;i++){
            int at=i*8;
            if(translation){
                if(out==null)out=vertices.clone();
                out[at]+=amount*cb[0][1]*units_per_metre;
                out[at+1]-=amount*cb[0][2]*units_per_metre;
                out[at+2]-=amount*cb[0][0]*units_per_metre;
            }else{
                for(int group=0;group<groups;group++){
                    int axis=axisSlot(group),pivot=pivotSlot(group);
                    float weight=mesh.groupWeights[i*groups+group];
                    if(weight==0)continue;
                    if(out==null)out=vertices.clone();
                    double angle=2*3.14100003*weight*amount;
                    var axisVector=cb[axis];
                    double ax=axisVector[1],ay=-axisVector[2],az=-axisVector[0];
                    double inverse=1/Math.sqrt(ax*ax+ay*ay+az*az);
                    ax*=inverse;ay*=inverse;az*=inverse;
                    double c=Math.cos(angle),s=Math.sin(angle);
                    rotate(out,at,ax,ay,az,cb[pivot],c,s,units_per_metre);
                    rotate(out,at+5,ax,ay,az,null,c,s,1);
                }
                if(out!=null)normalize(out,at+5);
            }
        }
        return out==null?vertices:out;
    }

    /** The original tangent prefix adds each group's rotation of the ORIGINAL
     * tangent. It does not use the sequentially rotated surface normal. */
    public float[][] applyTangents(String bone,float[][] tangents,Map<String,float[]> inputs) {
        var mesh=meshes.get(bone);
        if(tangents==null||mesh==null||program.equals("gated_translation"))return tangents;
        float[][] cb=constants.clone();
        for(var write:writes)cb[write.slot]=write.expression.evaluate(inputs);
        float amount=cb[3][0]<cb[2][0]?cb[1][0]:0;if(amount==0)return tangents;
        float[][] result=new float[tangents.length][];
        var turned=new float[3];
        int groups=groupCount();
        for(int i=0;i<tangents.length;i++){
            float[] original=tangents[i],sum=original.clone();
            for(int group=0;group<groups;group++){
                int axis=axisSlot(group);
                float weight=mesh.groupWeights[i*groups+group];
                if(weight==0)continue;
                System.arraycopy(original,0,turned,0,3);
                var axisVector=cb[axis];
                double ax=axisVector[1],ay=-axisVector[2],az=-axisVector[0];
                double inverse=1/Math.sqrt(ax*ax+ay*ay+az*az);
                double angle=2*3.14100003*weight*amount;
                rotate(turned,0,ax*inverse,ay*inverse,az*inverse,null,Math.cos(angle),Math.sin(angle),1);
                for(int k=0;k<3;k++)sum[k]+=turned[k]-original[k];
            }
            normalize(sum,0);result[i]=sum;
        }
        return result;
    }

    private static void rotate(float[] out,int at,double ax,double ay,double az,float[] sourcePivot,double c,double s,float units){
        double px=sourcePivot==null?0:sourcePivot[1]*units,py=sourcePivot==null?0:-sourcePivot[2]*units,pz=sourcePivot==null?0:-sourcePivot[0]*units;
        double x=out[at]-px,y=out[at+1]-py,z=out[at+2]-pz,dot=ax*x+ay*y+az*z;
        out[at]=(float)(x*c+(ay*z-az*y)*s+ax*dot*(1-c)+px);
        out[at+1]=(float)(y*c+(az*x-ax*z)*s+ay*dot*(1-c)+py);
        out[at+2]=(float)(z*c+(ax*y-ay*x)*s+az*dot*(1-c)+pz);
    }
    private static void normalize(float[] v,int at){
        float length=(float)Math.sqrt(v[at]*v[at]+v[at+1]*v[at+1]+v[at+2]*v[at+2]);
        if(!Float.isFinite(length)||length<1e-10f)throw new IllegalArgumentException("Degenerate source mechanical direction");
        for(int k=0;k<3;k++)v[at+k]/=length;
    }

}
