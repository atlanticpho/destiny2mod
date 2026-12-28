package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Test addon only: a final render-camera side view. Camera.entity and
 * Minecraft.cameraEntity remain the actual local player, preserving vanilla
 * movement input, jump and position packets. No pose/physics/control override. */
@Mixin(Camera.class)
public abstract class FeedbackMotionCameraProbe {
    // The three-argument overload is added by NeoForge, not a mapped vanilla method.
    @Shadow(remap=false) protected abstract void setRotation(float yaw,float pitch,float roll);
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow protected abstract void move(float zoom,float dy,float dx);
    @Shadow private float getMaxZoom(float distance){throw new AssertionError();}

    @Inject(method="setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",at=@At("TAIL"),require=1)
    private void feedbackContactView(BlockGetter level,Entity owner,boolean detached,boolean reversed,float partial,CallbackInfo ignored){
        var camera=(Camera)(Object)this;
        if(!GuardianMotionFeedbackSegment.contactCameraRequested(camera,owner,detached))return;
        var focus=owner.getPosition(partial).add(0,owner.getBbHeight()*.5,0);
        focus=com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver.daybreakCameraFocus(focus,partial);
        var observer=GuardianMotionFeedbackSegment.daybreakOccludedObserver(focus);
        setRotation(GuardianMotionFeedbackSegment.requestedContactCameraYaw(),0,0);
        setPosition(focus.x,focus.y,focus.z);
        float distance;
        if(observer==null){
            distance=getMaxZoom(GuardianMotionFeedbackSegment.requestedContactCameraDistance());move(-distance,0,0);
        }else{
            distance=(float)observer.distanceTo(focus);setPosition(observer.x,observer.y,observer.z);
        }
        GuardianMotionFeedbackSegment.contactCameraApplied(camera,focus,distance);
    }
}
