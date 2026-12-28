package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import java.util.function.DoubleSupplier;
import org.joml.Quaternionf;

/** Interpolates complete current-native compositor/IK outputs. Source clip time
 * and MC ADS charge remain independent; no render event changes combat state. */
final class NativeAimChargePoses implements ObjectAnimation.PoseSampler {
    private final ObjectAnimation[] poses;
    private final DoubleSupplier charge;
    NativeAimChargePoses(ObjectAnimation[] poses,DoubleSupplier charge){
        this.poses=poses;this.charge=charge;
    }
    @Override public ObjectAnimation.PoseSampler freeze(){double held=charge.getAsDouble();return new NativeAimChargePoses(poses,()->held);}
    @Override public float[] sample(String bone,ObjectAnimationChannel.ChannelType type,float seconds,float[] base){
        int last=poses.length-1;
        double phase=Math.clamp(charge.getAsDouble(),0,1)*last;
        int lo=(int)phase;float weight=(float)(phase-lo);
        if(weight==1)return poses[lo+1].sampleBaseChannel(bone,type,seconds);
        float[] a=poses[lo].sampleBaseChannel(bone,type,seconds);
        if(weight==0)return a;
        float[] b=poses[lo+1].sampleBaseChannel(bone,type,seconds);
        if(type==ObjectAnimationChannel.ChannelType.ROTATION){
            var q=new Quaternionf(a[0],a[1],a[2],a[3]).slerp(new Quaternionf(b[0],b[1],b[2],b[3]),weight).normalize();
            return new float[]{q.x,q.y,q.z,q.w};
        }
        var result=a.clone();for(int i=0;i<result.length;i++)result[i]+=(b[i]-a[i])*weight;return result;
    }
}
