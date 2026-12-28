package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HexFormat;

/** Current Guardian default chains: 16E0850 -> 1080EA0/22F9A0 -> 9E57A0.
 * Inputs and outputs are original object-space SRT. This admission is for the
 * recovered body stacks with no authored 519D60 requests or external weights;
 * weapon target collection is a separate source contract. */
public final class NativeCurrentBodyAuxiliary {
    private static final double EPSILON=9.99999905104687e-9;
    
    private final int[] parents;
    private final Chain[] chains;
    private record Chain(int root,int middle,int end,int axis,double[] upper,double[] lower) {}

    private NativeCurrentBodyAuxiliary(JsonObject schema,NativeCurrentBodyRig rig) {
        var bind=rig.bind();parents=new int[rig.boneCount()];
        for(int i=0;i<parents.length;i++)parents[i]=rig.parent(i);
        int[] axis=new int[parents.length];
        for(var value:schema.getAsJsonArray("descriptors")) {
            var row=value.getAsJsonObject();byte[] raw=HexFormat.of().parseHex(row.get("raw").getAsString());
            axis[row.get("bone").getAsInt()]=Byte.toUnsignedInt(raw[50]);
        }
        var result=new ArrayList<Chain>();
        for(var value:schema.getAsJsonArray("default_auxiliary_rows")) {
            byte[] raw=HexFormat.of().parseHex(value.getAsString());
            var bytes=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
            // The paired zero influence rows do not add a second chain solve.
            if(bytes.getFloat(0x48)==0)continue;
            int root=bytes.getShort(0),end=bytes.getShort(2);
            if(root<0||end<0||root>=parents.length||end>=parents.length
                ||parents[end]<0||parents[parents[end]]!=root||axis[end]<1||axis[end]>6)
                throw new IllegalArgumentException("Unrecovered current body chain");
            result.add(new Chain(root,parents[end],end,axis[end],compose(inverse(bind[root]),bind[parents[end]]),compose(inverse(bind[parents[end]]),bind[end])));
        }
        chains=result.toArray(Chain[]::new);
    }
    public static NativeCurrentBodyAuxiliary fromJson(JsonObject schema){return fromJson(schema,NativeCurrentBodyRig.fromJson(schema));}
    public static NativeCurrentBodyAuxiliary fromJson(JsonObject schema,NativeCurrentBodyRig rig){
        return new NativeCurrentBodyAuxiliary(schema,rig);
    }
    public double[][] evaluate(double[][] primary){return evaluate(primary,-1);}
    public double[][] evaluate(double[][] primary,int preservedWeaponBone) {
        if(primary.length!=parents.length||preservedWeaponBone< -1||preservedWeaponBone>=parents.length)
            throw new IllegalArgumentException("Wrong current auxiliary input extent");
        double[][] output=copy(primary);
        for(var chain:chains)solve(primary,output,chain,preservedWeaponBone);
        return output;
    }
    private void solve(double[][] primary,double[][] output,Chain chain,int preserved) {
        int a=chain.root,b=chain.middle,c=chain.end;
        double[][] before=output.clone();
        // 16E0850 rebuilds the intermediate chain from the skeleton reference,
        // keeping each original output scale. A primary-only elbow is not an
        // already completed joint and must not supply this reference.
        output[b]=compose(output[a],chain.upper);output[b][7]=before[b][7];
        output[c]=compose(output[b],chain.lower);output[c][7]=before[c][7];
        double[] origin=position(output[a]),joint=position(output[b]),tip=position(output[c]);
        double[] target=position(primary[c]),upper=subtract(joint,origin),lower=subtract(tip,joint);
        double first=length(upper),second=length(lower);
        if(first<=EPSILON||second<=EPSILON)return;
        double[] aim=subtract(target,origin);double requested=length(aim);
        double distance=Math.clamp(requested,Math.abs(first-second),first+second);
        double[] direction=unit(aim);
        // Descriptor axis is a plane normal. Treating it as the elbow target
        // changes both the original bend plane and forearm roll.
        double[] localAxis=new double[3];localAxis[(chain.axis-1)%3]=chain.axis<=3? -1:1;
        double[] normal=NativeCurrentBodyRig.rotate(output[a],localAxis[0],localAxis[1],localAxis[2]);
        double[] side=unit(cross(normal,direction));
        double along=distance==0?0:(first*first-second*second+distance*distance)/(2*distance);
        double height=Math.sqrt(Math.max(0,first*first-along*along));
        double[] nextJoint=add(origin,add(scale(direction,along),scale(side,height)));
        double[] nextTip=add(origin,scale(direction,distance));
        output[a]=rotation(output[a],NativeCurrentBodyRig.multiply(between(upper,subtract(nextJoint,origin),normal),output[a]));
        output[b]=rotation(output[b],NativeCurrentBodyRig.multiply(between(lower,subtract(nextTip,nextJoint),normal),output[b]));
        setPosition(output[b],nextJoint);setPosition(output[c],nextTip);
        for(int i=0;i<4;i++)output[c][i]=primary[c][i];
        // Source dependency updates multiply on the right in object SRT. A
        // conventional left-side hierarchy delta visibly breaks twist bones.
        boolean[] changed=new boolean[parents.length];changed[a]=changed[b]=changed[c]=true;
        for(int bone=1;bone<parents.length;bone++) {
            if(changed[bone]||bone==preserved)continue;
            int parent=parents[bone];
            if(parent>=0&&changed[parent]) {
                output[bone]=compose(compose(before[bone],inverse(before[parent])),output[parent]);
                changed[bone]=true;
            }
        }
    }
    private static double[] between(double[] from,double[] to,double[] plane) {
        double[] a=unit(from),b=unit(to),xyz=cross(a,b);
        double w=1+dot(a,b),squared=dot(xyz,xyz)+w*w;
        if(squared<=EPSILON*EPSILON){xyz=unit(plane);return new double[]{xyz[0],xyz[1],xyz[2],0};}
        double factor=1/Math.sqrt(squared);return new double[]{xyz[0]*factor,xyz[1]*factor,xyz[2]*factor,w*factor};
    }
    private static double[] rotation(double[] value,double[] q){double[] out=value.clone();double norm=0;for(int i=0;i<4;i++)norm+=q[i]*q[i];double factor=norm==0?0:1/Math.sqrt(norm);for(int i=0;i<4;i++)out[i]=q[i]*factor;return out;}
    private static double[] compose(double[] a,double[] b){return NativeCurrentBodyRig.compose(a,b);}
    private static double[] inverse(double[] a){return NativeCurrentBodyRig.inverse(a);}
    private static double[] position(double[] value){return new double[]{value[4],value[5],value[6]};}
    private static void setPosition(double[] value,double[] xyz){System.arraycopy(xyz,0,value,4,3);}
    private static double[] add(double[] a,double[] b){return new double[]{a[0]+b[0],a[1]+b[1],a[2]+b[2]};}
    private static double[] subtract(double[] a,double[] b){return new double[]{a[0]-b[0],a[1]-b[1],a[2]-b[2]};}
    private static double[] scale(double[] a,double weight){return new double[]{a[0]*weight,a[1]*weight,a[2]*weight};}
    private static double dot(double[] a,double[] b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
    private static double length(double[] a){return Math.sqrt(dot(a,a));}
    private static double[] unit(double[] a){double n=length(a);return n==0?new double[3]:scale(a,1/n);}
    private static double[] cross(double[] a,double[] b){return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
    private static double[][] copy(double[][] value){double[][] out=new double[value.length][];for(int i=0;i<value.length;i++){if(value[i].length!=8)throw new IllegalArgumentException("Eight source SRT components required");out[i]=value[i].clone();for(double v:out[i])if(!Double.isFinite(v))throw new IllegalArgumentException("Nonfinite current auxiliary input");}return out;}
}
