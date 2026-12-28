package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.DaybreakFxPacket;
import io.netty.buffer.Unpooled;
import net.minecraft.world.phys.Vec3;

/** Finite producer-boundary check; does not start a client or advance a scene. */
public final class DaybreakParentInputCheck {
    public static void main(String[] args){
        check(NativeDaybreakParentInputs.targetDistance(10,0,null)==0,"No actual steering target must retain the original zero");
        check(NativeDaybreakParentInputs.targetDistance(10,7.25f,11.)==7.25f,"Live parent must preserve the measured source distance");
        check(NativeDaybreakParentInputs.targetDistance(11,7.25f,11.)==0,"Actual parent unlink must restore the original child zero");
        check(NativeDaybreakParentInputs.targetDistance(20,7.25f,11.)==0,"Retired parent must not leak a cached distance");
        for(float distance:new float[]{0,7.25f,Float.intBitsToFloat(0x3F123456)}){
            var packet=new DaybreakFxPacket(DaybreakFxPacket.CONTACT,3,41,17,100,101,200,
                new Vec3(1,2,3),new Vec3(.25,.5,.75),new Vec3(0,1,0),distance);
            var buffer=Unpooled.buffer();
            try{
                DaybreakFxPacket.STREAM_CODEC.encode(buffer,packet);
                var decoded=DaybreakFxPacket.STREAM_CODEC.decode(buffer);
                check(packet.equals(decoded)&&!buffer.isReadable(),"CONTACT scalar codec must preserve the actual event and exact float bits");
                check(Float.floatToRawIntBits(decoded.parentTargetDistance())==Float.floatToRawIntBits(distance),"CONTACT source float changed in transport");
                check(packet.publishedAt(102).parentTargetDistance()==distance,"Tracking replay must preserve original source distance");
            }finally{buffer.release();}
        }
        System.out.println("DAYBREAK_PARENT_INPUT_PASS: original-zero, live-contact, target-loss-zero, actual-parent-unlink, CONTACT codec and replay");
    }
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private DaybreakParentInputCheck(){}
}
