package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.phys.Vec3;

/** Finite production direction checks; no fake entity, world or view state. */
public final class ThirdPersonAimDirectionCheck {
    public static void main(String[] args){
        int cases=0;
        for(float pitch:new float[]{-90,-70,-45,0,45,70,90})for(float yaw:new float[]{-180,-90,0,90,180}){
            Vec3 forward=Vec3.directionFromRotation(pitch,yaw).normalize(),right=Vec3.directionFromRotation(0,yaw+90).normalize();
            Vec3 up=right.cross(forward).normalize(),camera=NativeThirdPersonAim.cameraDirection(pitch,yaw);
            Vec3 center=NativeThirdPersonAim.rayDirection(pitch,yaw,forward);
            if(center.distanceTo(camera)>1e-6||Math.abs(camera.lengthSqr()-1)>1e-10)throw new AssertionError("Source center orientation differs");
            for(double horizontal:new double[]{-.12,0,.12})for(double vertical:new double[]{-.025,0,.025}){
                Vec3 input=forward.add(right.scale(horizontal)).add(up.scale(vertical)).normalize();
                Vec3 result=NativeThirdPersonAim.rayDirection(pitch,yaw,input);
                if(!Double.isFinite(result.lengthSqr())||Math.abs(result.lengthSqr()-1)>1e-10||Math.abs(result.dot(camera)-input.dot(forward))>1e-6)
                    throw new AssertionError("Existing fan/spread angle changed");
                cases++;
            }
        }
        Vec3 high=NativeThirdPersonAim.cameraDirection(70,0),low=NativeThirdPersonAim.cameraDirection(-70,0);
        if(high.y>=-.8||low.y<=.8)throw new AssertionError("Original high pitch orientation was clamped or inverted");
        System.out.println("THIRD_PERSON_ACTUAL_DIRECTION_PASS samples="+cases+" original_profile="+NativeThirdPersonCameraProfile.SOURCE_TAG+" source_orientation_consumed=true spread_angle_preserved=true pitch70_unclamped=true RNG_samples=0 world_clip_executed=false physical_hit_executed=false client=false visual=false");
    }
    private ThirdPersonAimDirectionCheck(){}
}
