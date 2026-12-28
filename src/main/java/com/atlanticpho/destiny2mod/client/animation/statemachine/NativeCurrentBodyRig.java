package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HexFormat;

/** Current DC9D80 Guardian body program, independently of the FP F61420 rig.
 * Descriptor references execute in authored order. All values remain source
 * object SRT: xyzw quaternion, xyz translation, uniform scale. The two context
 * inputs are source directions, never quaternions or MC Euler offsets. */
public final class NativeCurrentBodyRig {
    private static final double[] IDENTITY={0,0,0,1,0,0,0,1};
    private final double[][] bind,second,rest;
    private final int[] parents;
    private final Descriptor[] descriptors;
    private record Descriptor(byte[] raw,int bone,int chain,int operation,int propagation) {}

    private NativeCurrentBodyRig(JsonObject schema) {
        bind=read(schema.getAsJsonArray("bind"));second=read(schema.getAsJsonArray("second_reference"));
        rest=read(schema.getAsJsonArray("rest"));
        var hierarchy=schema.getAsJsonArray("hierarchy");parents=new int[hierarchy.size()];
        for(int i=0;i<parents.length;i++)parents[i]=hierarchy.get(i).getAsJsonObject().get("parent").getAsInt();
        var rows=schema.getAsJsonArray("descriptors");descriptors=new Descriptor[rows.size()];
        for(int i=0;i<rows.size();i++) {
            var row=rows.get(i).getAsJsonObject();byte[] raw=HexFormat.of().parseHex(row.get("raw").getAsString());
            int bone=shortAt(raw,44),chain=shortAt(raw,46),operation=raw[48],propagation=raw[49];
            descriptors[i]=new Descriptor(raw,bone,chain,operation,propagation);
        }
    }
    public static NativeCurrentBodyRig fromJson(JsonObject schema){return new NativeCurrentBodyRig(schema);}
    public int boneCount(){return bind.length;}
    public int parent(int bone){return parents[bone];}
    public double[] bind(int bone){return bind[bone].clone();}
    public double[][] bind(){return copy(bind);}
    public float[][] rest(){
        float[][] result=new float[rest.length][8];
        for(int i=0;i<result.length;i++)for(int j=0;j<8;j++)result[i][j]=(float)rest[i][j];
        return result;
    }
    /** Executes primary rig math once. Auxiliary jobs consume this result
     * afterwards; no bind-pose fill is supplied for an unwritten source bone. */
    public double[][] evaluate(float[][] controls,float[] directionA,float[] directionB) {
        if(controls.length!=descriptors.length||directionA.length!=4||directionB.length!=4)
            throw new IllegalArgumentException("Wrong current body/context input extent");
        double[][] result=new double[bind.length][8];for(var row:result)Arrays.fill(row,Double.NaN);System.arraycopy(IDENTITY,0,result[0],0,8);
        double[] control=new double[8];
        for(int i=0;i<descriptors.length;i++) {
            Descriptor d=descriptors[i];float[] input=controls[i];
            if(input.length!=8)throw new IllegalArgumentException("Eight current control floats required");
            for(int k=0;k<8;k++)control[k]=input[k];finite(control);
            normalize(control,4);
            if(d.operation==0)compose(reference(d.raw,4,d.bone,result,directionA,directionB),control,result[d.bone]);
            else {
                double[] ref=reference(d.raw,4,d.bone,result,directionA,directionB);
                double[] ts=translation(d.raw,24,d.bone,result,directionA,directionB);
                double[] q=multiply(ref,control);
                var row=result[d.bone];
                System.arraycopy(q,0,row,0,4);
                row[4]=ts[4]+control[4];row[5]=ts[5]+control[5];row[6]=ts[6]+control[6];row[7]=ts[7]*control[7];
            }
            // DC9D80 tests literal propagation1 only. F61420's mode0 parent
            // repair belongs to a different source evaluator.
            if(d.propagation==1&&d.chain>=0)propagate(d,result);
        }
        for(var row:result)finite(row);return result;
    }
    // Direct references are borrowed read-only. Direction overrides write their own result.
    private double[] reference(byte[] raw,int at,int bone,double[][] out,float[] directionA,float[] directionB) {
        int first=shortAt(raw,at),other=shortAt(raw,at+2),mode=raw[at+4];
        return switch(mode) {
            case 0,3 -> direct(out,first);
            case 1 -> first== -1?bind[bone]:compose(direct(out,first),compose(inverse(bind[first]),bind[bone]));
            case 2 -> out[0];
            case 4 -> compose(out[0],inverse(second[bone]));
            case 5 -> blend(direct(out,first),direct(out,other),.5);
            case 6 -> {
                var value=reference(raw,at+6,bone,out,directionA,directionB);
                float weight=floatAt(raw,at+12);int kind=raw[at+18];double[] direction=new double[3];
                if(kind==0||kind==1){var source=kind==0?directionB:directionA;for(int i=0;i<3;i++)direction[i]=source[i];}
                else if(kind==2){var target=direct(out,shortAt(raw,at+16));for(int i=0;i<3;i++)direction[i]=target[i+4]-out[bone][i+4];normalize(direction,3);}
                else throw new IllegalArgumentException("Unsupported current body direction provider "+kind);
                yield directionRotation(direction,Math.clamp(weight,0,1),value);
            }
            default -> throw new IllegalArgumentException("Unsupported current body reference "+mode);
        };
    }
    private double[] translation(byte[] raw,int at,int bone,double[][] out,float[] a,float[] b) {
        if(raw[at+4]==6)return translation(raw,at+6,bone,out,a,b);
        return reference(raw,at,bone,out,a,b);
    }
    private void propagate(Descriptor d,double[][] out) {
        double[] delta=compose(inverse(out[d.chain]),out[d.bone]),inverseBind=inverse(bind[d.chain]);
        int[] chain=new int[16];int count=0,parent=parents[d.bone];
        while(parent!=d.chain&&parent!= -1&&count<chain.length){chain[count++]=parent;parent=parents[parent];}
        for(int step=1;step<=count;step++) {
            int bone=chain[count-step];double weight=(double)step/(count+1);
            double[] part=blend(IDENTITY,delta,weight);
            double[] original=compose(inverseBind,bind[bone]);
            compose(out[d.chain],blend(original,part,weight),out[bone]);
        }
    }
    private static double[] directionRotation(double[] direction,double weight,double[] source) {
        direction[0]=1+(direction[0]-1)*weight;
        direction[1]*=weight;direction[2]*=weight;
        normalize(direction,3);
        if(direction[0]< -.9999)return new double[]{0,0,-1,0,source[4],source[5],source[6],source[7]};
        direction[0]+=1;
        normalize(direction,3);
        return new double[]{0,-direction[2],direction[1],direction[0],source[4],source[5],source[6],source[7]};
    }
    public static double[] blend(double[] a,double[] b,double weight) {
        double dot=0;for(int i=0;i<4;i++)dot+=a[i]*b[i];double sign=dot<0? -1:1;
        double[] result=new double[8];for(int i=0;i<4;i++)result[i]=a[i]+(sign*b[i]-a[i])*weight;normalize(result,4);
        for(int i=4;i<8;i++)result[i]=a[i]+(b[i]-a[i])*weight;return result;
    }
    public static double[] multiply(double[] a,double[] b) {
        return new double[]{a[3]*b[0]+b[3]*a[0]+a[1]*b[2]-a[2]*b[1],a[3]*b[1]+b[3]*a[1]+a[2]*b[0]-a[0]*b[2],
            a[3]*b[2]+b[3]*a[2]+a[0]*b[1]-a[1]*b[0],a[3]*b[3]-a[0]*b[0]-a[1]*b[1]-a[2]*b[2]};
    }
    public static double[] compose(double[] a,double[] b) {
        double[] out=new double[8];
        compose(a,b,out);
        return out;
    }
    private static void compose(double[] a,double[] b,double[] out) {
        // Read both inputs before the first store: a source row can also be the destination.
        double[] q=multiply(a,b),t=rotate(a,b[4],b[5],b[6]);
        double x=a[4]+a[7]*t[0],y=a[5]+a[7]*t[1],z=a[6]+a[7]*t[2],scale=a[7]*b[7];
        System.arraycopy(q,0,out,0,4);
        out[4]=x;out[5]=y;out[6]=z;out[7]=scale;
    }
    public static double[] inverse(double[] a) {
        double[] q={-a[0],-a[1],-a[2],a[3]},t=rotate(q,-a[4],-a[5],-a[6]);
        return new double[]{q[0],q[1],q[2],q[3],t[0]/a[7],t[1]/a[7],t[2]/a[7],1/a[7]};
    }
    public static double[] rotate(double[] q,double x,double y,double z) {
        double dot=q[0]*x+q[1]*y+q[2]*z,w=q[3],ww=w*w-.5;
        return new double[]{2*(q[0]*dot+ww*x+w*(q[1]*z-q[2]*y)),2*(q[1]*dot+ww*y+w*(q[2]*x-q[0]*z)),2*(q[2]*dot+ww*z+w*(q[0]*y-q[1]*x))};
    }
    private static void normalize(double[] q,int count){double squared=0;for(int i=0;i<count;i++)squared+=q[i]*q[i];double inverse=squared==0?0:1/Math.sqrt(squared);for(int i=0;i<count;i++)q[i]*=inverse;}
    private static double[] direct(double[][] value,int index){return index== -1?IDENTITY:value[index];}
    private static int shortAt(byte[] raw,int offset){return (short)((raw[offset]&255)|(raw[offset+1]<<8));}
    private static float floatAt(byte[] raw,int offset){return Float.intBitsToFloat((shortAt(raw,offset)&65535)|(shortAt(raw,offset+2)<<16));}
    private static double[][] read(JsonArray rows){
        double[][] result=new double[rows.size()][8];
        for(int i=0;i<result.length;i++){
            var row=rows.get(i).getAsJsonArray();
            for(int j=0;j<8;j++)result[i][j]=row.get(j).getAsDouble();
        }
        return result;
    }
    private static double[][] copy(double[][] source){double[][] result=new double[source.length][];for(int i=0;i<result.length;i++)result[i]=source[i].clone();return result;}
    private static void finite(double[] values){for(double value:values)if(!Double.isFinite(value))throw new IllegalArgumentException("Nonfinite current body rig input/output");}
}
