package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorInteraction;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Apply after vanilla centering/zoom. FP and FRONT retain their existing setup. */
@Mixin(Camera.class)
public abstract class NativeThirdPersonCameraMixin implements NativeThirdPersonCamera.Access {
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow private boolean detached;
    @Shadow private float getMaxZoom(float distance){throw new AssertionError();}
    // The roll overload is added by NeoForge, so it has no vanilla obfuscated name.
    @Shadow(remap=false) protected abstract void setRotation(float yaw,float pitch,float roll);
    @Unique public void destiny2mod$thirdPersonPosition(Vec3 position){setPosition(position);}
    @Unique public void destiny2mod$thirdPersonRotation(float yaw,float pitch,float roll){setRotation(yaw,pitch,roll);}
    @Redirect(method="setup",at=@At(value="INVOKE",target="Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    private float destiny2mod$skipReplacedZoom(Camera camera,float distance,BlockGetter level,Entity entity,
                                              boolean detached,boolean reversed,float partial){
        // The shared shoulder bridge performs its own eight full-offset probes.
        // Do not also trace the discarded centered four-block camera path.
        return SanctuaryVendorInteraction.active() || NativeThirdPersonCamera.applies(entity,detached,reversed)?0:getMaxZoom(distance);
    }
    @Inject(method="setup",at=@At("RETURN"))
    private void destiny2mod$nativeShoulderCamera(BlockGetter level,Entity entity,boolean detached,
                                                 boolean reversed,float partial,CallbackInfo callback){
        if (SanctuaryVendorInteraction.apply((Camera)(Object)this,entity,partial)) this.detached = true;
        else NativeThirdPersonCamera.apply((Camera)(Object)this,entity,detached,reversed,partial);
    }
}
