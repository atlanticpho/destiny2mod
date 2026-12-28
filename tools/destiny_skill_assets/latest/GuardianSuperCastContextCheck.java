package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.GuardianSuperCastPacket;
import io.netty.buffer.Unpooled;

/** Uses the actual wire codec and identity predicate without a client/world. */
public final class GuardianSuperCastContextCheck {
    public static void main(String[] args){
        var accepted=new GuardianSuperCastPacket(4,375052469L,144,0x200000004L,1024,28);
        var buffer=Unpooled.buffer();
        try{GuardianSuperCastPacket.STREAM_CODEC.encode(buffer,accepted);
            if(!accepted.equals(GuardianSuperCastPacket.STREAM_CODEC.decode(buffer))||buffer.isReadable())throw new AssertionError("actual accepted metadata codec");
        }finally{buffer.release();}
        int checked=0;
        for(float elapsed:new float[]{-1,0,0.5f,27.999f,28,29,Float.NaN,Float.POSITIVE_INFINITY}){
            boolean expected=Float.isFinite(elapsed)&&elapsed>=0&&elapsed<28;
            if(NativeSuperCastContext.matches(accepted,144,accepted.identity(),1024,28,elapsed)!=expected)throw new AssertionError("actual window "+elapsed);checked++;
            if(NativeSuperCastContext.matches(accepted,143,accepted.identity(),1024,28,elapsed)
                ||NativeSuperCastContext.matches(accepted,144,accepted.identity()+1,1024,28,elapsed)
                ||NativeSuperCastContext.matches(accepted,144,accepted.identity(),1025,28,elapsed)
                ||NativeSuperCastContext.matches(accepted,144,accepted.identity(),1024,29,elapsed))throw new AssertionError("another action inherited this super");checked+=4;
        }
        System.out.println("SUPER_CAST_CONTEXT_PASS wire=true actual_identity_window_cases="+checked+" client=false action_created=false");
    }
}
