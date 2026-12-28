package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Bounded actual E042 socket/MC identity check; no world, GL or source births. */
public final class GoldenShotMuzzleCheck {
    public static void main(String[] args){
        var accepted=new NativeGoldenShotMuzzle.Accepted(7,375052469L,101,202,300);
        var event=new NativeGoldenShotMuzzle.Event(7,375052469L,300);
        var capture=new NativeGoldenShotMuzzle.Capture(7,375052468L,101,202,300,187,44,true);
        require(NativeGoldenShotMuzzle.matches(accepted,event,capture,44,true),"Actual same-shot FP capture rejected");
        require(!NativeGoldenShotMuzzle.matches(accepted,event,null,44,true),"Missing capture received an origin");
        require(!NativeGoldenShotMuzzle.matches(accepted,event,capture,45,true),"Previous-frame hold admitted");
        require(!NativeGoldenShotMuzzle.matches(accepted,event,capture,44,false),"FP capture reused for TP");
        require(!NativeGoldenShotMuzzle.matches(accepted,new NativeGoldenShotMuzzle.Event(8,375052469L,300),capture,44,true),"Different owner admitted");
        require(!NativeGoldenShotMuzzle.matches(accepted,new NativeGoldenShotMuzzle.Event(7,375052468L,300),capture,44,true),"Different variant admitted");
        require(!NativeGoldenShotMuzzle.matches(accepted,new NativeGoldenShotMuzzle.Event(7,375052469L,299),capture,44,true),"Earlier accepted shot admitted");
        require(!NativeGoldenShotMuzzle.matches(accepted,event,new NativeGoldenShotMuzzle.Capture(7,375052468L,102,202,300,187,44,true),44,true),"Different paid cast admitted");
        require(!NativeGoldenShotMuzzle.matches(accepted,event,new NativeGoldenShotMuzzle.Capture(7,375052468L,101,201,300,187,44,true),44,true),"Earlier accepted-shot capture in the same frame admitted");
        require(!NativeGoldenShotMuzzle.matches(accepted,event,new NativeGoldenShotMuzzle.Capture(7,375052468L,101,202,300,186,44,true),44,true),"Static READY hold admitted");
        var origin=new Vec3(100,200,300);var space=new NativeSolarMcSpace(origin,10);
        var bone=new Matrix4f().translation(7,11,13).rotateZ((float)(Math.PI/2)).scale(2);
        Vec3 point=NativeGoldenShotMuzzle.point(bone,space);
        double x=Float.intBitsToFloat(0x3EE0E723),y=Float.intBitsToFloat(0x339A551B),z=Float.intBitsToFloat(0x3DDA1882);
        Vec3 expected=new Vec3(100+(7-2*y)/10,200+(13+2*z)/10,300-(11+2*x)/10);
        require(point.distanceToSqr(expected)<1e-12,"Original E042 point did not follow actual bone0/metric once");
        var snapshot=new NativeGoldenShotMuzzle.Snapshot(accepted,44,true,point);bone.translate(90,80,70);
        require(snapshot.point().equals(point)&&!NativeGoldenShotMuzzle.point(bone,space).equals(point),"Shot tail followed a later held transform");
        var tp=new NativeGoldenShotMuzzle.Capture(7,375052468L,101,202,300,187,45,false);
        require(NativeGoldenShotMuzzle.matches(accepted,event,tp,45,false),"Actual TP capture rejected");
        System.out.println("GOLDEN_SHOT_MUZZLE_PASS checks=13 actual_socket=80C2E042/60FECDD4 fixed_birth=true unknown_pose_supplied=false GL=false client=false");
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private GoldenShotMuzzleCheck(){}
}
