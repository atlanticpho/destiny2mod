package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.ability.NativeBladeBarrageEvents;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver;
import com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Observe actual consumers/publishers at RETURN; never call or change either. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageFxPresentation$Cast",remap=false)
public class FeedbackBladeLifecycleProbe {
 @Inject(method="released",at=@At("RETURN"))
 private void actualRelease(BladeBarrageFxPacket packet,CallbackInfo ci){NativeSolarSixFxClientObserver.bladeReleaseReturned(this,packet);}
 @Mixin(value=NativeBladeBarrageEvents.class,remap=false)
 public static class Server {
  @Inject(method="removed",at=@At("RETURN"))
  private static void actualRemoval(GuardianSkillProjectileEntity projectile,CallbackInfo ci){NativeSolarSixFxClientObserver.bladeCarrierRemoved(projectile);}
 }
 @Mixin(targets="com.atlanticpho.destiny2mod.ability.NativeBladeBarrageFlight",remap=false)
 public static class FlightTicks {
  @Inject(method="tick",at=@At("RETURN"))
  private static void actualRenewal(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre event,CallbackInfo ci){NativeSolarSixFxClientObserver.bladeFlightTickReturned();}
 }

}
