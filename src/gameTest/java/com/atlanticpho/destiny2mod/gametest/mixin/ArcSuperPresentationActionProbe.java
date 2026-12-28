package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.gametest.ArcSuperPresentationSmoke;
import com.atlanticpho.destiny2mod.gametest.WarlockBodyMaterialObservation;
import com.atlanticpho.destiny2mod.gametest.ChaosBeamEndpointObservation;
import com.atlanticpho.destiny2mod.network.ChaosReachBeamStartPacket;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Mixin(value=GuardianActionClient.class,remap=false)
public class ArcSuperPresentationActionProbe {
    @Inject(method="receive",at=@At("HEAD"),remap=false)
    private static void before(GuardianActionPacket packet,CallbackInfo ci){
        ArcSuperPresentationSmoke.actionPacket(packet,false);
    }
    @Inject(method="receive",at=@At("RETURN"),remap=false)
    private static void after(GuardianActionPacket packet,CallbackInfo ci){
        ArcSuperPresentationSmoke.actionPacket(packet,true);
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
    public static class Rasters {
        @Inject(method="rasters",at=@At("RETURN"))
        private void collected(@Coerce Object work,Integer prepared,CallbackInfoReturnable<List<?>> ci){
            ArcSuperPresentationSmoke.effectRasters(work,ci.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
    public static class Submitted {
        @Inject(method="draw",at=@At("HEAD"))
        private void counted(@Coerce Object draw,CallbackInfo ci){ArcSuperPresentationSmoke.beginDistanceQuery(draw);}
        @Inject(method="draw",at=@At("RETURN"))
        private void submitted(@Coerce Object draw,CallbackInfo ci){ArcSuperPresentationSmoke.effectDraw(draw);}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcScreenRenderer",remap=false)
    public static class Screen {
        @Inject(method="render",at=@At("HEAD"))
        private void begin(@Coerce Object effects,@Coerce Object frame,@Coerce Object targets,@Coerce Object scene,@Coerce Object distortion,@Coerce Object camera,CallbackInfoReturnable<Object> ci){
            ArcSuperPresentationSmoke.screenBegin(effects);
        }
        @Inject(method="render",at=@At("RETURN"))
        private void end(CallbackInfoReturnable<Object> ci){ArcSuperPresentationSmoke.screenEnd();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcSourcePass",remap=false)
    public static class PostPass {
        @Inject(method="draw",at=@At("RETURN"))
        private void drawn(String material,@Coerce Object frame,@Coerce Object targets,@Coerce Object output,java.util.Map<?,?> scalars,java.util.Map<?,?> resources,int defaults,int override,CallbackInfo ci){
            ArcSuperPresentationSmoke.completedScreenPass(material);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcLightRenderer",remap=false)
    public static class Lights {
        @Inject(method="raster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$Result;",at=@At("HEAD"))
        private void begin(@Coerce Object prepared,@Coerce Object shared,@Coerce Object targets,boolean legacy,CallbackInfoReturnable<Object> ci){
            ArcSuperPresentationSmoke.chaosLightFrame(prepared);
        }
        // The production call is immediately after the submitted full-screen light draw.
        @Inject(method="recordRasterFrameRow4",at=@At("HEAD"))
        private static void draw(String material,@Coerce Object pixel,boolean rough,int texture,CallbackInfo ci){
            ArcSuperPresentationSmoke.chaosLightDraw(material);
        }
    }

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcFlareRenderer",remap=false)
    public static class FlareFrame {
        @Inject(method="frameRecords",at=@At("HEAD"))
        private void begin(@Coerce Object camera,float seconds,float exposure,@Coerce Object normal,@Coerce Object query,@Coerce Object auxiliary,List<?> records,CallbackInfo ci){ArcSuperPresentationSmoke.flareBegin(this,camera,records);}
        @Inject(method="frameRecords",at=@At("RETURN"))
        private void end(@Coerce Object camera,float seconds,float exposure,@Coerce Object normal,@Coerce Object query,@Coerce Object auxiliary,List<?> records,CallbackInfo ci){ArcSuperPresentationSmoke.flareEnd(this);}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarWork39Gl",remap=false)
    public static class FlareDraw {
        @Inject(method="draw",at=@At("RETURN"))
        private void drawn(@Coerce Object mesh,@Coerce Object draw,CallbackInfo ci){ArcSuperPresentationSmoke.flareDraw(mesh,draw);}
    }

    @Mixin(targets="com.atlanticpho.destiny2mod.ability.NativeRoamingSupers",remap=false)
    public static class EndpointRay {
        private static final String RAY="ray(Lcom/atlanticpho/destiny2mod/ability/NativeRoamingSupers$Cast;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;DD)Lcom/atlanticpho/destiny2mod/ability/NativeRoamingSupers$Ray;";
        @Inject(method="beam",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/ability/NativeRoamingSupers;"+RAY))
        private static void before(@Coerce Object cast,long serverTick,CallbackInfo ci){ChaosBeamEndpointObservation.armRay(cast);}
        @Inject(method="beam",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/ability/NativeRoamingSupers;damage(Lcom/atlanticpho/destiny2mod/ability/NativeRoamingSupers$Cast;Lnet/minecraft/world/entity/LivingEntity;FZ)Z"))
        private static void dealingDamage(@Coerce Object cast,long serverTick,CallbackInfo ci){ChaosBeamEndpointObservation.damage(cast,serverTick);}
        @Inject(method=RAY,at=@At("RETURN"))
        private static void ray(@Coerce Object cast,Vec3 origin,Vec3 direction,double distance,double inflation,CallbackInfoReturnable<Object> ci){
            ChaosBeamEndpointObservation.rayResult(cast,origin,direction,ci.getReturnValue());
        }
    }
    @Mixin(value=ChaosReachBeamStartPacket.class,remap=false)
    public static class EndpointPacket {
        @Inject(method="handle",at=@At("HEAD"))
        private static void received(ChaosReachBeamStartPacket packet,IPayloadContext ctx,CallbackInfo ci){ChaosBeamEndpointObservation.packet(packet);}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases$Phase",remap=false)
    public static class EndpointChild {
        private static final String WORK="start(Lcom/atlanticpho/destiny2mod/client/render/NativeThermiteSourceTimeline$Work;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarWorkClock$State;F)V";
        @Inject(method="start(F)V",at=@At("HEAD"))
        private void child(float age,CallbackInfo ci){ChaosBeamEndpointObservation.start(this,age);}
        @Inject(method="start(F)V",at=@At("RETURN"))
        private void groundStarted(float age,CallbackInfo ci){ArcSuperPresentationSmoke.gatheringPhaseStarted(this);}
        @Inject(method=WORK,at=@At("HEAD"))
        private void begin(@Coerce Object work,@Coerce Object clock,float elapsed,CallbackInfo ci){
            ChaosBeamEndpointObservation.work(this,work,clock,elapsed,false);
        }
        @Inject(method=WORK,at=@At("RETURN"))
        private void end(@Coerce Object work,@Coerce Object clock,float elapsed,CallbackInfo ci){
            ChaosBeamEndpointObservation.work(this,work,clock,elapsed,true);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsBodyMaterialStack$Overlay",remap=false)
    public static class BodyOverlay {
        @Inject(method="inputs",at=@At("RETURN"),require=1)
        private void sampled(CallbackInfoReturnable<java.util.Map<String,float[]>> ci){
            WarlockBodyMaterialObservation.inputs(this,ci.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshRenderer",remap=false)
    public static class BodyMesh {
        private static final String COLOUR="posedSurfaceSource(Lnet/minecraft/world/entity/LivingEntity;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSpace;Ljava/lang/String;Ljava/util/Map;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Z)I";
        @Inject(method=COLOUR,at=@At("RETURN"),require=1)
        private void submitted(net.minecraft.world.entity.LivingEntity target,@Coerce Object space,String material,
                java.util.Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,
                boolean firstPerson,CallbackInfoReturnable<Integer> ci){
            WarlockBodyMaterialObservation.submitted(target,material,inputs,firstPerson,ci.getReturnValueI());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeArcWarlockBodyEffect",remap=false)
    public static class WarlockWorks {
        @Inject(method="stormPhase",at=@At("RETURN"),require=1)
        private static void phase(net.minecraft.client.player.AbstractClientPlayer owner,
                com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket packet,CallbackInfo ci){
            ArcSuperPresentationSmoke.stormPhaseReceived(packet);
        }
        @Inject(method="beamFrame",at=@At("RETURN"),require=1)
        private static void ray(ChaosReachBeamStartPacket frame,CallbackInfo ci){WarlockBodyMaterialObservation.ray(frame);}
        @Inject(method="close",at=@At("RETURN"),require=1)
        private void closed(CallbackInfo ci){WarlockBodyMaterialObservation.closed(this);}
        @Inject(method="observe",at=@At("RETURN"))
        private void surface(double age,float partial,CallbackInfo ci){ArcSuperPresentationSmoke.warlockSurface(this);}
        @Inject(method="start",at=@At("HEAD"))
        private void started(@Coerce Object work,@Coerce Object clock,float elapsed,CallbackInfo ci){ArcSuperPresentationSmoke.warlockWork(this,work,clock,"start");}
        @Inject(method="end",at=@At("HEAD"))
        private void ended(@Coerce Object work,@Coerce Object clock,CallbackInfo ci){ArcSuperPresentationSmoke.warlockWork(this,work,clock,"end");}
        @Inject(method="stop",at=@At("HEAD"))
        private void stopped(@Coerce Object work,@Coerce Object clock,CallbackInfo ci){ArcSuperPresentationSmoke.warlockWork(this,work,clock,"stop");}
    }
}
