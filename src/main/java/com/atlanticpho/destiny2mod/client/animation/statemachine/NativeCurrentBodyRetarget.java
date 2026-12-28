package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** The existing source_sword_motion.retarget / Exporter.tracks proportion
 * adapter, applied once to a completed current 72-bone source pose. Native
 * control composition, rig and auxiliary IK must precede this conversion.
 * This preserves two limb segments and the same owned weapon/wrist channels. */
public final class NativeCurrentBodyRetarget {
    private static final double[][] BASIS={{0,1,0},{0,0,-1},{-1,0,0}};
    private static final String[] POSITION={"torso.position","head.position","leftArm.position","rightArm.position","leftLeg.position","rightLeg.position"};
    private static final String[] ROTATION={"torso.rotation","head.rotation","leftArm.rotation","rightArm.rotation","leftLeg.rotation","rightLeg.rotation"};
    private static final String[] JOINT_ROTATION={"torso.joint_rotation","head.joint_rotation","leftArm.joint_rotation","rightArm.joint_rotation","leftLeg.joint_rotation","rightLeg.joint_rotation"};
    private static final String[] BEND={"torso.bend","head.bend","leftArm.bend","rightArm.bend","leftLeg.bend","rightLeg.bend"};
    private static final double[] HIP={0,12,0},WAIST={0,6,0};
    private static final double[][] PIVOTS={{0,0,0},{0,0,0},{5,2,0},{-5,2,0},{1.9,12,0},{-1.9,12,0}};
    private final int[] boneIds=new int[15];
    private final double[][] bind;
    private static final double[][] INVERSE_BASIS=transpose(BASIS);
    private final double[][][] inverseRotation;
    private final double[][] locatorRotation;
    private final int weaponParent;
    private final double[] locator;

    public NativeCurrentBodyRetarget(JsonObject rigSchema,int weaponParent,double[] locatorSrt){
        var hierarchy=rigSchema.getAsJsonArray("hierarchy");var values=rigSchema.getAsJsonArray("bind");
        if(hierarchy.size()!=72||values.size()!=hierarchy.size()||weaponParent<0||weaponParent>=72||locatorSrt.length!=8)
            throw new IllegalArgumentException("Foreign current body retarget dimensions");
        bind=new double[values.size()][8];this.weaponParent=weaponParent;locator=locatorSrt.clone();finite(locator);
        locatorRotation=quaternion(locator);inverseRotation=new double[bind.length][][];
        java.util.Arrays.fill(boneIds,-1);
        for(int i=0;i<bind.length;i++){
            // Source bone names are already encoded in hierarchy order.
            switch(hierarchy.get(i).getAsJsonObject().get("hash").getAsString()){
                case "6EBAC0C7" -> boneIds[0]=i; // b_pelvis
                case "A2A652A3" -> boneIds[1]=i; // b_spine_3
                case "40D6927E" -> boneIds[2]=i; // b_head
                case "A22B23D1" -> boneIds[3]=i; // b_l_upperarm
                case "04157A89" -> boneIds[4]=i; // b_l_forearm
                case "67CB838C" -> boneIds[5]=i; // b_l_hand
                case "505F0217" -> boneIds[6]=i; // b_r_upperarm
                case "CD1D78A3" -> boneIds[7]=i; // b_r_forearm
                case "EA6B9DDE" -> boneIds[8]=i; // b_r_hand
                case "09AF5D69" -> boneIds[9]=i; // b_l_thigh
                case "1B4DB135" -> boneIds[10]=i; // b_l_calf
                case "5D508B0F" -> boneIds[11]=i; // b_l_foot
                case "8CD20F9F" -> boneIds[12]=i; // b_r_thigh
                case "3F4AD48B" -> boneIds[13]=i; // b_r_calf
                case "5DE0B9B9" -> boneIds[14]=i; // b_r_foot
            }
            var source=values.get(i).getAsJsonArray();if(source.size()!=8)throw new IllegalArgumentException("Foreign bind SRT");
            for(int k=0;k<8;k++)bind[i][k]=source.get(k).getAsDouble();finite(bind[i]);inverseRotation[i]=transpose(quaternion(bind[i]));
        }
        for(int slot:boneIds)if(slot<0)throw new IllegalArgumentException("Missing current body bone");
        if(bind[boneIds[0]][6]==0)throw new IllegalArgumentException("Zero source pelvis height");
    }

    public Map<String,float[]> map(double[][] sourceObjects,boolean sourceWrists){
        if(sourceObjects.length!=bind.length)throw new IllegalArgumentException("Wrong current body pose length");
        for(double[] value:sourceObjects){if(value.length!=8)throw new IllegalArgumentException("Wrong source SRT width");finite(value);}
        int pelvis=boneIds[0],chest=boneIds[1],head=boneIds[2];
        double[][] pelvisR=mapped(sourceObjects,pelvis),chestR=mapped(sourceObjects,chest);
        double unit=12/bind[pelvis][6];
        double[] root=sourceObjects[0],p=sourceObjects[pelvis],rest=bind[pelvis];
        double[] hip={(p[5]-root[5]-rest[5])*unit+HIP[0],-(p[6]-rest[6])*unit+HIP[1],-(p[4]-root[4]-rest[4])*unit+HIP[2]};
        float[] torso=new float[3];
        double[] waist=new double[3];
        for(int i=0;i<3;i++){
            double origin=hip[i]-dot(pelvisR[i],HIP[0],HIP[1],HIP[2]);
            torso[i]=(float)origin;
            waist[i]=origin+dot(pelvisR[i],WAIST[0],WAIST[1],WAIST[2]);
        }
        var result=LinkedHashMap.<String,float[]>newLinkedHashMap(sourceWrists?27:25);
        result.put(POSITION[0],torso);
        result.put(ROTATION[0],angles(pelvisR));
        putJoint(result,0,relative(pelvisR,chestR));
        result.put(POSITION[1],pivotPosition(1,waist,chestR,WAIST));
        result.put(ROTATION[1],angles(mapped(sourceObjects,head)));
        double[][] lowerR=null;
        for(int i=0;i<4;i++){
            int a=boneIds[3*i+3],b=boneIds[3*i+4],c=boneIds[3*i+5],part=i+2;
            var upper=align(mapped(sourceObjects,a),sourceObjects[a],sourceObjects[b]);
            var lower=align(mapped(sourceObjects,b),sourceObjects[b],sourceObjects[c]);
            var joint=relative(upper,lower);
            result.put(POSITION[part],i<2?pivotPosition(part,waist,chestR,WAIST):pivotPosition(part,hip,pelvisR,HIP));
            result.put(ROTATION[part],angles(upper));
            putJoint(result,part,joint);
            if(i==1)lowerR=postMultiply(upper,joint);
        }
        double[] parent=sourceObjects[weaponParent],hand=sourceObjects[boneIds[8]];
        double[][] nativeR=quaternion(parent);
        double sx=parent[4]+dot(nativeR[0],locator[4],locator[5],locator[6])*parent[7];
        double sy=parent[5]+dot(nativeR[1],locator[4],locator[5],locator[6])*parent[7];
        double sz=parent[6]+dot(nativeR[2],locator[4],locator[5],locator[6])*parent[7];
        double[][] socketR=postMultiply(nativeR,locatorRotation);
        double[][] weapon=relative(lowerR,BASIS);
        result.put("weapon.rotation",angles(postMultiply(postMultiply(weapon,socketR),INVERSE_BASIS)));
        result.put("weapon.position",offset(lowerR,sx-hand[4],sy-hand[5],sz-hand[6]));
        result.put("body.bend",new float[3]);
        if(sourceWrists){
            var left=sourceObjects[boneIds[5]];
            result.put("weapon.left_wrist_position",offset(lowerR,left[4]-hand[4],left[5]-hand[5],left[6]-hand[6]));
            result.put("weapon.wrist_source_contract",new float[]{1,16,8});
        }
        return result;
    }

    private static float[] pivotPosition(int part,double[] base,double[][] rotation,double[] center){
        double[] pivot=PIVOTS[part];
        double x=pivot[0]-center[0],y=pivot[1]-center[1],z=pivot[2]-center[2];
        var position=new float[3];
        for(int i=0;i<3;i++)position[i]=(float)(base[i]+dot(rotation[i],x,y,z)-pivot[i]);
        return position;
    }
    private static void putJoint(Map<String,float[]> result,int part,double[][] joint){
        result.put(JOINT_ROTATION[part],angles(joint));
        result.put(BEND[part],new float[]{(float)Math.toDegrees(Math.atan2(joint[0][1],joint[2][1])),
            (float)Math.toDegrees(Math.acos(Math.clamp(joint[1][1],-1,1))),0});
    }
    private static float[] offset(double[][] lower,double x,double y,double z){
        double dx=y*16,dy=-z*16,dz=-x*16;
        float[] out=new float[3];
        for(int i=0;i<3;i++)out[i]=(float)(0.0+lower[0][i]*dx+lower[1][i]*dy+lower[2][i]*dz);
        return out;
    }
    private double[][] mapped(double[][] pose,int index){
        var r=quaternion(pose[index]);
        // Left-multiply by the source basis one column at a time.
        for(int i=0;i<3;i++){
            double x=r[0][i],y=r[1][i],z=r[2][i];
            r[0][i]=dot(BASIS[0],x,y,z);
            r[1][i]=dot(BASIS[1],x,y,z);
            r[2][i]=dot(BASIS[2],x,y,z);
        }
        return postMultiply(postMultiply(r,inverseRotation[index]),INVERSE_BASIS);
    }
    // Each reference is the fresh frame of just this limb segment.
    private static double[][] align(double[][] reference,double[] start,double[] end){
        double y0=end[5]-start[5],y1=-(end[6]-start[6]),y2=-(end[4]-start[4]);
        double scale=inverseLength(y0,y1,y2);
        y0*=scale;y1*=scale;y2*=scale;
        double projection=reference[0][0]*y0+reference[1][0]*y1+reference[2][0]*y2;
        double x0=reference[0][0]-y0*projection,x1=reference[1][0]-y1*projection,x2=reference[2][0]-y2*projection;
        if(Math.sqrt(x0*x0+x1*x1+x2*x2)<1e-6){
            projection=reference[0][2]*y0+reference[1][2]*y1+reference[2][2]*y2;
            x0=reference[0][2]-y0*projection;x1=reference[1][2]-y1*projection;x2=reference[2][2]-y2*projection;
        }
        scale=inverseLength(x0,x1,x2);
        x0*=scale;x1*=scale;x2*=scale;
        reference[0][0]=x0;reference[0][1]=y0;reference[0][2]=x1*y2-x2*y1;
        reference[1][0]=x1;reference[1][1]=y1;reference[1][2]=x2*y0-x0*y2;
        reference[2][0]=x2;reference[2][1]=y2;reference[2][2]=x0*y1-x1*y0;
        return reference;
    }
    private static double[][] quaternion(double[] q){
        double n=Math.sqrt(q[0]*q[0]+q[1]*q[1]+q[2]*q[2]+q[3]*q[3]);
        if(!(n>0))throw new IllegalArgumentException("Zero source orientation");
        double x=q[0]/n,y=q[1]/n,z=q[2]/n,w=q[3]/n;
        return new double[][]{{1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)},
            {2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)},
            {2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)}};
    }
    private static float[] angles(double[][] r){
        double sy=Math.clamp(-r[2][0],-1,1),cy=Math.hypot(r[0][0],r[1][0]);
        double x=cy>1e-8?Math.atan2(r[2][1],r[2][2]):Math.atan2(-r[1][2],r[1][1]);
        double y=Math.atan2(sy,cy),z=cy>1e-8?Math.atan2(r[1][0],r[0][0]):0;
        return new float[]{(float)Math.toDegrees(x),(float)Math.toDegrees(y),(float)Math.toDegrees(z)};
    }
    private static double dot(double[] row,double x,double y,double z){
        return 0.0+row[0]*x+row[1]*y+row[2]*z;
    }
    // Transpose(a) * b, without materializing the transpose.
    private static double[][] relative(double[][] a,double[][] b){
        double[][] out=new double[3][3];
        for(int i=0;i<3;i++)for(int j=0;j<3;j++)for(int k=0;k<3;k++)out[i][j]+=a[k][i]*b[k][j];
        return out;
    }
    // Only local sample matrices are passed as the left operand.
    private static double[][] postMultiply(double[][] a,double[][] b){
        for(double[] row:a){
            double x=dot(row,b[0][0],b[1][0],b[2][0]);
            double y=dot(row,b[0][1],b[1][1],b[2][1]);
            double z=dot(row,b[0][2],b[1][2],b[2][2]);
            row[0]=x;row[1]=y;row[2]=z;
        }
        return a;
    }
    private static double[][] transpose(double[][] a){double[][] out=new double[3][3];for(int i=0;i<3;i++)for(int j=0;j<3;j++)out[i][j]=a[j][i];return out;}
    private static double inverseLength(double x,double y,double z){
        double n=Math.sqrt(x*x+y*y+z*z);
        if(!(n>0))throw new IllegalArgumentException("Zero source limb length");
        return 1/n;
    }
    private static void finite(double[] a){for(double v:a)if(!Double.isFinite(v))throw new IllegalArgumentException("Nonfinite source body transform");}
}
