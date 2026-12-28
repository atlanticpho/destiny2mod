package com.atlanticpho.destiny2mod.enemy.fallen;

import org.joml.Quaternionf;

/** Per-entity visual continuity. An interrupted transition starts from its
 * currently displayed pose, never from the unblended predecessor clip.
 * Observation time also gives late animation packets a visible transition. */
public final class FallenPoseMixer {
    private String clip="";
    private long start=Long.MIN_VALUE;
    private double changedAt;
    private float[][] current,origin;
    private int duration;
    private float[][] primary,secondary;

    /** Entity-owned scratch. Keep the displayed pose intact when a transition interrupts another. */
    float[][] sampleCaptain(String next,long nextStart,double clock,FallenAssets.Clip source,double elapsed,
                            int bones,int blendTicks,boolean attached){
        boolean changed=!next.equals(clip)||nextStart!=start;
        if(primary==null)primary=new float[bones][6];
        float[][] target=primary;
        if((changed?current:origin)==primary){
            if(secondary==null)secondary=new float[bones][6];
            target=secondary;
        }
        source.sampleInto(elapsed,target);
        if(attached){reset();return target;}
        return sample(next,nextStart,clock,target,blendTicks,target);
    }

    public void reset(){clip="";start=Long.MIN_VALUE;current=origin=null;}

    public float[][] sample(String next,long nextStart,double clock,float[][] target,int blendTicks) {
        return sample(next,nextStart,clock,target,blendTicks,null);
    }

    private float[][] sample(String next,long nextStart,double clock,float[][] target,int blendTicks,float[][] reuse) {
        if(!next.equals(clip)||nextStart!=start) {
            origin=current;clip=next;start=nextStart;changedAt=clock;duration=Math.max(1,blendTicks);
        }
        double t=Math.clamp((clock-changedAt)/duration,0,1);
        float weight=(float)(t*t*(3-2*t));
        if(origin==null||t>=1) {origin=null;current=target;return current;}
        var out=reuse==null?new float[target.length][6]:reuse;
        var q=new Quaternionf();var other=new Quaternionf();
        for(int i=0;i<target.length;i++) {
            var a=origin[i];var b=target[i];
            for(int k=0;k<3;k++)out[i][k]=a[k]+(b[k]-a[k])*weight;
            q.rotationZYX(a[5],a[4],a[3]);
            q.slerp(other.rotationZYX(b[5],b[4],b[3]),weight);
            eulerZYX(q,out[i]);
        }
        current=out;return out;
    }

    /** Inverse of rotationZYX(z,y,x). JOML 1.10.5's getEulerAnglesZYX
     * returns an incorrect X angle even for (.5,.6,.7); do not use it here. */
    private static void eulerZYX(Quaternionf q,float[] out) {
        double norm=Math.sqrt(q.x*q.x+q.y*q.y+q.z*q.z+q.w*q.w);
        double x=q.x/norm,y=q.y/norm,z=q.z/norm,w=q.w/norm;
        double sy=Math.clamp(2*(w*y-z*x),-1,1);
        if(Math.abs(sy)>1-1e-8) {
            out[3]=(float)(2*Math.atan2(x,w));out[4]=(float)Math.copySign(Math.PI/2,sy);out[5]=0;
        } else {
            out[3]=(float)Math.atan2(2*(w*x+y*z),1-2*(x*x+y*y));
            out[4]=(float)Math.asin(sy);
            out[5]=(float)Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z));
        }
    }
}
