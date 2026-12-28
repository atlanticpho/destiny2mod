package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.ArcNativeFistsCompleteClientSegment;
import com.atlanticpho.destiny2mod.gametest.ArcNativeFistsCompleteObserver;
import com.atlanticpho.destiny2mod.gametest.ArcNativeRenderObserver;
import com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.nio.ByteBuffer;
import java.util.*;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Independent passive hooks for the complete paid Fists batch. Original
 * producer/draw/PCM calls execute once. No source clock or gate is sampled. */
@Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsHostFacts",remap=false)
public abstract class ArcFistsCompleteProbe {
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsStartRoutes",remap=false)
    public static abstract class StartupRoutes {
        @Inject(method="poses(I)Ljava/util/List;",at=@At("RETURN"),require=1,remap=false)
        private void observedRoutes(int selector,CallbackInfoReturnable<List<?>> result){
            com.atlanticpho.destiny2mod.gametest.ArcNativeFistsStartObserver.published(this,selector,result.getReturnValue());
            com.atlanticpho.destiny2mod.gametest.ArcNativeFistsHandObserver.published(this,selector,result.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcScreenRenderer",remap=false)
    public static abstract class CompletedScreen {
        // render contains two five-argument compositions: distortion, then the
        // transmitted radial target immediately after the 80C0D497 draw.
        @Inject(method="render",at=@At(value="INVOKE",ordinal=1,shift=At.Shift.AFTER,
                target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;compose(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Composition;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;)V"),require=1,remap=false)
        private void radial(@Coerce Object effects,@Coerce Object frame,@Coerce Object targets,@Coerce Object scene,
                            @Coerce Object distortion,@Coerce Object camera,CallbackInfoReturnable<?> ci){
            ArcNativeRenderObserver.completedCombinationRadial(effects);
        }
        @Inject(method="customPass",at=@At("RETURN"),require=1,remap=false)
        private void completed(@Coerce Object effect,String material,@Coerce Object frame,@Coerce Object targets,
                               @Coerce Object scene,@Coerce Object output,CallbackInfo ci){
            com.atlanticpho.destiny2mod.gametest.ArcNativeRenderObserver.returnedScreen(effect,material);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcLightRenderer",remap=false)
    public static abstract class CompletedLight {
        @Inject(method="raster(Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$GridResult;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcLightRenderer$Result;",
                at=@At("RETURN"),require=1,remap=false)
        private void raster(@Coerce Object grid,@Coerce Object shared,@Coerce Object targets,boolean diagnostic,CallbackInfoReturnable<?> ci){
            ArcNativeRenderObserver.completedCombinationLights(grid);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcScreenFrame",remap=false)
    public static abstract class ScreenInputs {
        @Unique private static final String collectViews="collect(Ljava/util/List;)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcScreenFrame$Frame;";
        @WrapOperation(method=collectViews,at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcScreenFrame$Input;selectedActor()I"),require=1)
        private int input(@Coerce Object input,Operation<Integer> original){
            ArcNativeRenderObserver.collectingCombinationScreen(input);return original.call(input);
        }
        @WrapOperation(method=collectViews,at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcScreenFrame;sourceLength(FFF)F",ordinal=0),require=1)
        private float cameraDistance(@Coerce Object frame,float x,float y,float z,Operation<Float> original){
            float distance=original.call(frame,x,y,z);ArcNativeRenderObserver.combinationScreenDistance(distance);return distance;
        }
        @WrapOperation(method=collectViews,at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/NativeSolarAd9eScreen;instanceWeight([FFFF)F"),require=1)
        private float weight(float[] row,float cylinder,float workWeight,float intensity,Operation<Float> original){
            float value=original.call(row,cylinder,workWeight,intensity);ArcNativeRenderObserver.combinationScreenWeight(row,cylinder,value);return value;
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.mobility.EmoteSkinParts",remap=false)
    public static abstract class FinalSkin {
        @Inject(method="track",at=@At("RETURN"),require=1,remap=false)
        private static void track(net.minecraft.client.model.HumanoidModel<?> model,@Coerce Object sample,LivingEntity entity,float partial,CallbackInfo ci){
            ArcNativeFistsCompleteObserver.finalSkinTrack(model,entity);
        }
        @Inject(method="render",at=@At("RETURN"),require=1,remap=false)
        private static void render(net.minecraft.client.model.geom.ModelPart part,com.mojang.blaze3d.vertex.PoseStack pose,
                com.mojang.blaze3d.vertex.VertexConsumer buffer,int light,int overlay,int color,CallbackInfoReturnable<Boolean> cir){
            ArcNativeFistsCompleteObserver.finalSkinPart(part,cir.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcColourFeedback",remap=false)
    public static abstract class ColourFeedback {
        @Inject(method="collect",at=@At("RETURN"),require=1,remap=false)
        private static void collected(@Coerce Object screens,List<?> feedback,@Coerce Object camera,
                @Coerce Object space,@Coerce Object settings,@Coerce Object math,CallbackInfoReturnable<?> cir){
            ArcNativeFistsCompleteObserver.colourFeedback(feedback,cir.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer$Session",remap=false)
    public static abstract class Layers {
        @Shadow(remap=false) private boolean captureLayersThisFrame;
        @Unique private boolean fistsStartupLayersCaptured;
        @Inject(method="captureDiagnosticLayer",at=@At("HEAD"),require=1,remap=false)
        private void layer(String name,@Coerce Object target,CallbackInfo ci){
            if(name.equals("01_world")&&!fistsStartupLayersCaptured
                    &&Boolean.getBoolean("destiny2mod.fistsStartupLayers")
                    &&ArcNativeFistsCompleteClientSegment.startupLayerCaptureRequested()){
                fistsStartupLayersCaptured=true;captureLayersThisFrame=true;
            }
        }
    }
    @Inject(method="receive",at=@At("RETURN"),require=1,remap=false)
    private static void fact(NativeFistsHostFactPacket packet,CallbackInfo ci){ArcNativeFistsCompleteClientSegment.received(packet);}

    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsMcAudioPlayback$Pcm",remap=false)
    public static abstract class Audio {
        @Inject(method="read",at=@At("RETURN"),require=1,remap=false)
        private void pcm(int size,CallbackInfoReturnable<ByteBuffer> cir){ArcNativeFistsCompleteClientSegment.pcmReturned(this,cir.getReturnValue());}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleCollector",remap=false)
    public static abstract class Producer {
        @Inject(method="rasters",at=@At("RETURN"),require=1,remap=false)
        private void producer(@Coerce Object work,Integer prepared,CallbackInfoReturnable<List<?>> cir){ArcNativeFistsCompleteObserver.produced(work,cir.getReturnValue());}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer",remap=false)
    public static abstract class Particle {
        @Inject(method="draw",at=@At("HEAD"),require=1,remap=false)
        private void begin(@Coerce Object draw,CallbackInfo ci){ArcNativeFistsCompleteObserver.particleBegin(draw);}
        @Inject(method="draw",at=@At("RETURN"),require=1,remap=false)
        private void end(@Coerce Object draw,CallbackInfo ci){ArcNativeFistsCompleteObserver.particleEnd();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMaterialGl",remap=false)
    public static abstract class Device {
        @Inject(method="drawArrays",at=@At("HEAD"),require=1,remap=false)
        private void arraysTarget(int vao,@Coerce Object framebuffer,int mode,int first,int count,int instances,CallbackInfo ci){ArcNativeFistsCompleteObserver.deviceTarget(this,vao,framebuffer);}
        @Inject(method="drawOriginalIndexed",at=@At("HEAD"),require=1,remap=false)
        private void indexedTarget(int vao,@Coerce Object framebuffer,int mode,int count,int type,long offset,int base,int instances,CallbackInfo ci){ArcNativeFistsCompleteObserver.deviceTarget(this,vao,framebuffer);}
        @WrapOperation(method="drawArrays",at=@At(value="INVOKE",target="Lorg/lwjgl/opengl/GL31;glDrawArraysInstanced(IIII)V",remap=false),require=1,remap=false)
        private void arrays(int mode,int first,int count,int instances,Operation<Void> original){
            var token=ArcNativeFistsCompleteObserver.before(this,false,mode,first,count,0,0,0,instances);
            try{original.call(mode,first,count,instances);}catch(Throwable e){ArcNativeFistsCompleteObserver.discard(token);throw e;}
            ArcNativeFistsCompleteObserver.after(token);
        }
        @WrapOperation(method="drawOriginalIndexed",at=@At(value="INVOKE",target="Lorg/lwjgl/opengl/GL32;glDrawElementsInstancedBaseVertex(IIIJII)V",remap=false),require=1,remap=false)
        private void indexed(int mode,int count,int type,long offset,int instances,int base,Operation<Void> original){
            var token=ArcNativeFistsCompleteObserver.before(this,true,mode,0,count,type,offset,base,instances);
            try{original.call(mode,count,type,offset,instances,base);}catch(Throwable e){ArcNativeFistsCompleteObserver.discard(token);throw e;}
            ArcNativeFistsCompleteObserver.after(token);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshRenderer",remap=false)
    public static abstract class Body {
        private static final String COLOUR="posedSurfaceSource(Lnet/minecraft/world/entity/LivingEntity;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSpace;Ljava/lang/String;Ljava/util/Map;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Z)I";
        private static final String VECTOR="posedSurfaceSourceDistortion(Lnet/minecraft/world/entity/LivingEntity;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSpace;Ljava/lang/String;Ljava/util/Map;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcSharedBindings$Frame;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets;Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;Ljava/lang/String;Z)Lcom/atlanticpho/destiny2mod/client/render/NativeSolarMcFrameTargets$Target;";
        @Inject(method=COLOUR,at=@At("HEAD"),require=1,remap=false)
        private void colour(LivingEntity target,@Coerce Object space,String material,Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,boolean fp,CallbackInfoReturnable<Integer> cir){ArcNativeFistsCompleteObserver.bodyBegin(target,material,inputs,7);}
        @Inject(method=COLOUR,at=@At("RETURN"),require=1,remap=false)
        private void colourEnd(LivingEntity target,@Coerce Object space,String material,Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,boolean fp,CallbackInfoReturnable<Integer> cir){
            ArcNativeFistsCompleteObserver.bodyEnd();
            com.atlanticpho.destiny2mod.gametest.ArcNativeRenderObserver.drawnMinorSurface(target,material,cir.getReturnValueI());
        }
        @Inject(method=VECTOR,at=@At("HEAD"),require=1,remap=false)
        private void vector(LivingEntity target,@Coerce Object space,String material,Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,String key,boolean fp,CallbackInfoReturnable<?> cir){ArcNativeFistsCompleteObserver.bodyBegin(target,material,inputs,8);}
        @Inject(method=VECTOR,at=@At("RETURN"),require=1,remap=false)
        private void vectorEnd(LivingEntity target,@Coerce Object space,String material,Map<String,float[]> inputs,@Coerce Object shared,@Coerce Object targets,@Coerce Object scene,String key,boolean fp,CallbackInfoReturnable<?> cir){ArcNativeFistsCompleteObserver.bodyEnd();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsEquipmentSuppression$Unit",remap=false)
    public static abstract class EquipmentWork61 {
        @Inject(method="begin",at=@At("HEAD"),require=1,remap=false)
        private void beginEntry(CallbackInfo ci){ArcNativeFistsCompleteObserver.work61Callback(this,"begin_before");}
        @Inject(method="begin",at=@At("RETURN"),require=1,remap=false)
        private void beginReturn(CallbackInfo ci){ArcNativeFistsCompleteObserver.work61Callback(this,"begin_return");}
        @Inject(method="restore",at=@At("HEAD"),require=1,remap=false)
        private void restoreEntry(CallbackInfo ci){ArcNativeFistsCompleteObserver.work61Callback(this,"restore_before");}
        @Inject(method="restore",at=@At("RETURN"),require=1,remap=false)
        private void restoreReturn(CallbackInfo ci){ArcNativeFistsCompleteObserver.work61Callback(this,"restore_return");}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsEquipmentSuppression",remap=false)
    public static abstract class EquipmentRead61 {
        @Inject(method="actualEquippedItemsSuppressed",at=@At("RETURN"),require=1,remap=false)
        private static void actualReadReturn(LivingEntity actor,CallbackInfoReturnable<Boolean> cir){
            if(actor!=null)ArcNativeFistsCompleteObserver.work61ItemRead(actor,cir.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsControlTagWork65$Unit",remap=false)
    public static abstract class ControlWork65 {
        @Inject(method="change(ZLjava/lang/String;Ljava/lang/Float;)V",at=@At("RETURN"),require=1,remap=false)
        private void actualChangeReturned(boolean enabled,String operation,Float elapsed,CallbackInfo ci){
            ArcNativeFistsCompleteObserver.work65Returned(this,enabled,operation);
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsControlTagStorage",remap=false)
    public static abstract class ControlInput65 {
        @Inject(method="actualFistsInputContext",at=@At("RETURN"),require=1,remap=false)
        private static void actualInputReturned(LivingEntity actor,CallbackInfoReturnable<Boolean> cir){
            if(actor!=null)ArcNativeFistsCompleteObserver.work65InputRead(actor,cir.getReturnValue());
        }
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsSurfaceProjectionRenderer",remap=false)
    public static abstract class Projection {
        @Inject(method="render",at=@At("HEAD"),require=1,remap=false)
        private void begin(@Coerce Object pool,@Coerce Object frames,@Coerce Object targets,@Coerce Object scene,boolean emission,CallbackInfo ci){ArcNativeFistsCompleteObserver.projectionBegin(pool,emission);}
        @Inject(method="render",at=@At("RETURN"),require=1,remap=false)
        private void end(@Coerce Object pool,@Coerce Object frames,@Coerce Object targets,@Coerce Object scene,boolean emission,CallbackInfo ci){ArcNativeFistsCompleteObserver.projectionEnd();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.NativeFistsSurfaceProjection$Pool",remap=false)
    public static abstract class ProjectionReturn {
        @Inject(method="actualRendererReturn",at=@At("RETURN"),require=1,remap=false)
        private void returned(@Coerce Object stamp,CallbackInfo ci){ArcNativeFistsCompleteObserver.projectionReturned(stamp);}
    }
}
