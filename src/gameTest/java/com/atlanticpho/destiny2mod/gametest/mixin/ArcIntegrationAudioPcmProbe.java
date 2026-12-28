package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcIntegrationClientSmoke;
import com.atlanticpho.destiny2mod.gametest.ArcGrenadeBatchClient;
import java.nio.ByteBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Read-only witness of buffers requested by Minecraft's real sound stream. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcAudioPlayback$Pcm",remap=false)
public abstract class ArcIntegrationAudioPcmProbe {
    @Inject(method="read",at=@At("RETURN"),remap=false)
    private void returned(int size,CallbackInfoReturnable<ByteBuffer> result){ArcIntegrationClientSmoke.pcmReturned(this,result.getReturnValue());}
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases",remap=false)
    public static class GrenadeContacts {
        @Inject(method="contact",at=@At("HEAD"),remap=false)
        private static void received(com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket event,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            com.atlanticpho.destiny2mod.gametest.ArcMinorPhotonBatch.contact(event);
            com.atlanticpho.destiny2mod.gametest.ArcGrenadeBatchClient.contact(event);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcGrenadeParticles",remap=false)
    public static class GrenadeFrames {
        @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final private com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeOwner.Identity id;
        @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final private int sequence;
        @Inject(method="renderFrame",at=@At("TAIL"),remap=false)
        private void collected(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            ArcGrenadeBatchClient.collected(id.cast(),sequence);
        }
        @Inject(method="drawFlightModel",at=@At("HEAD"),remap=false)
        private void beginFlightModel(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            ArcGrenadeBatchClient.beginFlightDraw(id.owner(),id.cast(),sequence);
        }
        @Inject(method="drawFlightModel",at=@At("RETURN"),remap=false)
        private void drewFlightModel(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            ArcGrenadeBatchClient.endFlightDraw();
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarDrawReplay",remap=false)
    public static class FlightMaterial {
        @Inject(method="submitted",at=@At("HEAD"),remap=false)
        private static void afterDeviceDraw(String material,@org.spongepowered.asm.mixin.injection.Coerce Object vertex,
                @org.spongepowered.asm.mixin.injection.Coerce Object pixel,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
            ArcGrenadeBatchClient.flightMaterialDrawn(material);
        }
    }
    @Mixin(value=net.minecraft.client.sounds.SoundEngine.class,remap=false)
    public static class Sounds {
        @Inject(method="play",at=@At("HEAD"),remap=false)
        private void scheduled(net.minecraft.client.resources.sounds.SoundInstance sound,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){ArcIntegrationClientSmoke.soundScheduled(sound);}
    }
}
