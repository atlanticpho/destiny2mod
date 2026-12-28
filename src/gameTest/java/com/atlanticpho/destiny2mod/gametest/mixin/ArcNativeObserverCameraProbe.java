package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion;
import com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera;
import com.atlanticpho.destiny2mod.gametest.ArcNativePixelObserver;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Explicit validation viewpoint. Does not change an actor, original source
 * shader or its near-distance gate. One normal-view sample always precedes it. */
@Mixin(value=NativeThirdPersonCamera.class,remap=false)
public abstract class ArcNativeObserverCameraProbe {
    @Inject(method="apply",at=@At("RETURN"),require=1)
    private static void observer(Camera camera,Entity viewed,boolean detached,boolean mirrored,float partial,CallbackInfo ci){
        if(!Boolean.getBoolean("destiny2mod.arcNativeFarObserver")||!NativeThirdPersonCamera.applies(viewed,detached,mirrored))return;
        var p=Minecraft.getInstance().player;var source=NativeStormsEdgeMotion.snapshot(p);
        if(Boolean.TRUE.equals(source.get("stopped"))||!(source.get("cast") instanceof Number cast)||!ArcNativePixelObserver.farReady(cast.longValue()))return;
        float yaw=p.getViewYRot(partial);double radians=Math.toRadians(yaw);var eye=p.getEyePosition(partial);
        var access=(NativeThirdPersonCamera.Access)camera;
        access.destiny2mod$thirdPersonRotation(yaw,(float)Math.toDegrees(Math.atan2(4,12)),0);
        access.destiny2mod$thirdPersonPosition(eye.add(Math.sin(radians)*12,4,-Math.cos(radians)*12));
        ArcNativePixelObserver.farApplied(cast.longValue(),camera.getPosition());
    }
}
